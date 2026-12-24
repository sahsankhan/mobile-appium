// credentialsId: "Operr_Jenkins"
// Paste into Jenkins job → Pipeline script. Branch: main.
// CASES = one MOB-RR ID per line (e.g. MOB-RR-031). Empty = full MAVEN_PROFILE suite.
// SEND_CHAT = post Cucumber report on manual builds; timer builds always post.
pipeline {
    agent any

    options {
        timeout(time: 180, unit: 'MINUTES')
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '20'))
        disableConcurrentBuilds()
    }

    parameters {
        booleanParam(
            name: 'SEND_CHAT',
            defaultValue: false,
            description: 'Post report to Bynfor chat on manual builds. Timer builds always post.'
        )
        choice(
            name: 'MAVEN_PROFILE',
            choices: [
                'android-smoke',
                'qa-account-onboarding',
                'qa-mobile-native',
                'qa-buyer-purchase',
                'qa-referrals-distributor',
                'qa-offers',
                'qa-ahsna-commerce',
                'regression',
            ],
            description: 'Used when CASES is empty. Maven -P profile for Android Cucumber tags.'
        )
        text(
            name: 'CASES',
            defaultValue: '',
            description: 'One MOB-RR case id per line (e.g. MOB-RR-009). Leave empty to run the full MAVEN_PROFILE suite.'
        )
    }

    environment {
        APP_DIR = 'BynforMobileAutomation'
        APPIUM_PORT = '4723'
        AVD_NAME = 'bynfor-ci'
        ANDROID_UDID = 'emulator-5554'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out mobile automation...'

                checkout scmGit(
                    branches: [[name: 'main']],
                    extensions: [
                        [$class: 'RelativeTargetDirectory', relativeTargetDir: "${env.APP_DIR}"]
                    ],
                    userRemoteConfigs: [
                        [
                            credentialsId: 'Operr_Jenkins',
                            url: 'https://github.com/Operr-Group-Inc/bynfor-v3-mobile-automation.git'
                        ]
                    ]
                )
            }
        }

        stage('Prepare agent') {
            steps {
                echo 'JDK, Maven, adb, config.properties...'

                sh '''
                    set -e
                    cd "$APP_DIR"

                    java -version
                    mvn -version
                    node -v

                    if [ -z "${ANDROID_HOME:-}" ] || [ ! -d "$ANDROID_HOME" ]; then
                        echo "ANDROID_HOME must point to Android SDK on this Jenkins agent (one-time install)."
                        exit 1
                    fi
                    export ANDROID_SDK_ROOT="$ANDROID_HOME"
                    export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$PATH"
                    command -v adb
                    adb devices -l
                '''

                script {
                    try {
                        withCredentials([file(credentialsId: 'bynfor-mobile-config-properties', variable: 'CFG')]) {
                            sh '''
                                cp "$CFG" "$APP_DIR/src/test/resources/config/config.properties"
                            '''
                        }
                    } catch (ignored) {
                        echo 'No bynfor-mobile-config-properties — using example (set Secret file credential on Jenkins)'
                        sh '''
                            CFG="$APP_DIR/src/test/resources/config/config.properties"
                            EX="$APP_DIR/src/test/resources/config/config.properties.example"
                            if [ ! -f "$CFG" ]; then cp "$EX" "$CFG"; fi
                        '''
                    }
                }
            }
        }

        stage('Start emulator') {
            steps {
                echo 'Starting Android emulator (virtual phone) — APK from config path is installed by Appium...'

                sh '''
                    set -e
                    cd "$APP_DIR"
                    chmod +x scripts/ci-start-emulator.sh
                    SERIAL=$(scripts/ci-start-emulator.sh | tail -1)
                    echo "ANDROID_UDID=$SERIAL" > emulator.env
                    echo "Using emulator serial $SERIAL"
                '''
            }
        }

        stage('Start Appium') {
            steps {
                echo 'Appium 2.19 on port 4723...'

                sh '''
                    set -e
                    cd "$APP_DIR"

                    if curl -sf "http://127.0.0.1:${APPIUM_PORT}/status" >/dev/null 2>&1; then
                        echo "Appium already listening on ${APPIUM_PORT}"
                    else
                        nohup npx --yes appium@2.19.0 --port "${APPIUM_PORT}" > appium.log 2>&1 &
                        sleep 20
                        curl -sf "http://127.0.0.1:${APPIUM_PORT}/status"
                    fi
                '''
            }
        }

        stage('Run Cucumber (Maven)') {
            steps {
                echo 'Running Appium + Cucumber tests...'

                withEnv([
                    "CASES=${params.CASES}",
                    "MAVEN_PROFILE=${params.MAVEN_PROFILE}",
                ]) {
                    sh '''#!/bin/bash
                        set -e
                        cd "$APP_DIR"
                        export ANDROID_SDK_ROOT="$ANDROID_HOME"
                        if [ -f emulator.env ]; then . ./emulator.env; fi
                        UDID="${ANDROID_UDID:-emulator-5554}"

                        PROFILE="${MAVEN_PROFILE:-android-smoke}"
                        CASES_TEXT="$(printf '%s' "${CASES:-}" | tr -d '\\r')"

                        set +e
                        if [ -z "$(printf '%s' "$CASES_TEXT" | tr -d '[:space:]')" ]; then
                            echo "Full suite: mvn clean test -P${PROFILE} -Dandroid.udid=${UDID}"
                            mvn -B clean test -P"${PROFILE}" -Dandroid.udid="${UDID}"
                            MVN_RC=$?
                        else
                            TAGS=""
                            while IFS= read -r line || [ -n "$line" ]; do
                                line=$(printf '%s' "$line" | sed 's/^[[:space:]]*//;s/[[:space:]]*$//')
                                [ -z "$line" ] && continue
                                case "$line" in
                                    @*) id="$line" ;;
                                    MOB-RR-*) id="@$line" ;;
                                    *) id="@MOB-RR-$line" ;;
                                esac
                                if [ -z "$TAGS" ]; then TAGS="$id"; else TAGS="$TAGS or $id"; fi
                            done <<< "$CASES_TEXT"
                            FILTER="@android and ($TAGS)"
                            echo "Filtered: -Dcucumber.filter.tags=$FILTER"
                            mvn -B clean test -Pandroid -Dandroid.udid="${UDID}" -Dcucumber.filter.tags="$FILTER"
                            MVN_RC=$?
                        fi
                        set -e

                        if [ "$MVN_RC" -ne 0 ]; then
                            echo "Maven exited with $MVN_RC"
                            exit "$MVN_RC"
                        fi
                    '''
                }
            }
        }

        stage('Publish Report') {
            steps {
                echo 'Publishing Cucumber + Surefire...'

                junit allowEmptyResults: true, testResults: "${env.APP_DIR}/target/surefire-reports/*.xml"

                publishHTML(target: [
                    reportDir: "${env.APP_DIR}/target/cucumber-reports",
                    reportFiles: 'cucumber.html',
                    reportName: 'Cucumber Report',
                    allowMissing: true,
                    keepAll: true,
                    alwaysLinkToLastBuild: true
                ])
            }
        }
    }

    post {
        always {
            echo 'Send QA report to chat (scheduled or SEND_CHAT=true)...'

            script {
                def scheduled = !currentBuild.getBuildCauses('hudson.triggers.TimerTrigger$TimerTriggerCause').isEmpty()
                if (scheduled || params.SEND_CHAT) {
                    withCredentials([usernamePassword(
                        credentialsId: 'bynfor-chat-report',
                        usernameVariable: 'BYNFOR_CHAT_USERNAME',
                        passwordVariable: 'BYNFOR_CHAT_PASSWORD'
                    )]) {
                        sh '''
                            set -e
                            REPORT="$APP_DIR/target/cucumber-reports/cucumber.html"
                            if [ ! -f "$REPORT" ]; then
                                echo "No Cucumber HTML at $REPORT — skip chat"
                                exit 0
                            fi
                            # Option A: mobile repo script (add when ready)
                            if [ -f "$APP_DIR/scripts/post_report_to_chat.py" ]; then
                                python3 "$APP_DIR/scripts/post_report_to_chat.py" "$REPORT"
                            # Option B: reuse web automation poster from sibling checkout
                            elif [ -f "BynforAutomation/scripts/post_report_to_chat.py" ]; then
                                python3 BynforAutomation/scripts/post_report_to_chat.py "$REPORT"
                            else
                                echo "No post_report_to_chat.py found — copy from bynfor-v3-automation or add under mobile scripts/"
                            fi
                        '''
                    }
                }
            }

            publishHTML(target: [
                reportDir: "${env.APP_DIR}/target/cucumber-reports",
                reportFiles: 'cucumber.html',
                reportName: 'Cucumber Report',
                allowMissing: true,
                keepAll: true,
                alwaysLinkToLastBuild: true
            ])

            archiveArtifacts(
                artifacts: "${env.APP_DIR}/target/cucumber-reports/**,${env.APP_DIR}/target/screenshots/**,${env.APP_DIR}/target/surefire-reports/**,${env.APP_DIR}/appium.log,${env.APP_DIR}/emulator.log",
                fingerprint: true,
                allowEmptyArchive: true
            )
        }

        cleanup {
            sh '''
                pkill -f "appium.*${APPIUM_PORT}" || true
                adb emu kill || true
                pkill -f "qemu-system" || true
            '''
        }
    }
}