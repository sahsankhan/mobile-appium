// credentialsId: "Operr_Jenkins"
// Paste into Jenkins job → Pipeline script. Branch: main.
// CASES = one MOB-RR ID per line (e.g. MOB-RR-031). Empty = full MAVEN_PROFILE suite.
// SEND_CHAT = post Cucumber report on manual builds; timer builds always post.
pipeline {
    // Must match Labels on Built-In Node (controller). Do not use operr-qateam-jenkins.
    agent { label 'android-ci' }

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
        // Built-In Node paths from a previous successful Prepare (jenkins user PATH is empty by default)
        ANDROID_HOME = '/opt/android-sdk'
        ANDROID_SDK_ROOT = '/opt/android-sdk'
        PATH = "/opt/node22/bin:/opt/android-sdk/emulator:/opt/android-sdk/platform-tools:/opt/android-sdk/cmdline-tools/latest/bin:${env.PATH}"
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

                    echo "PATH=$PATH"
                    echo "ANDROID_HOME=$ANDROID_HOME"
                    java -version
                    mvn -version
                    node -v

                    if [ ! -d "$ANDROID_HOME" ]; then
                        echo "ANDROID_HOME=$ANDROID_HOME does not exist on this node."
                        exit 1
                    fi
                    command -v adb
                    adb devices -l

                    if command -v tesseract >/dev/null 2>&1; then
                        tesseract --version | head -n 1
                    else
                        echo "WARN: tesseract not on PATH — register CAPTCHA OCR will fail."
                        echo "DevOps: apt-get install -y tesseract-ocr  (and keep test.user.email + test.user.password in bynfor-mobile-config-properties)"
                    fi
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

                    // APK via Jenkins UI (no SSH). Leave config as android.app.path=apps/app-dev (2).apk
                    withCredentials([file(credentialsId: 'bynfor-mobile-apk', variable: 'APK')]) {
                        sh '''
                            mkdir -p "$APP_DIR/apps"
                            cp "$APK" "$APP_DIR/apps/app-dev (2).apk"
                            chmod 644 "$APP_DIR/apps/app-dev (2).apk"
                            ls -l "$APP_DIR/apps"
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
                    bash -x scripts/ci-start-emulator.sh
                    cat emulator.env
                '''
            }
        }

        stage('Start Appium') {
            steps {
                echo 'Appium 2.19 on port 4723...'

                sh '''#!/bin/bash
                    # Only fail if Appium never becomes ready. Never fail on "already installed".
                    set -e
                    APPIUM_DIR="${WORKSPACE}/appium-runtime"
                    export APPIUM_HOME="${APPIUM_DIR}/.appium-home"
                    mkdir -p "$APPIUM_DIR" "$APPIUM_HOME"
                    cd "$APPIUM_DIR"

                    if curl -sf "http://127.0.0.1:${APPIUM_PORT}/status" >/dev/null 2>&1; then
                        echo "Appium already listening on ${APPIUM_PORT}"
                        exit 0
                    fi

                    rm -rf "$HOME/.npm/_npx" || true

                    if [ ! -x node_modules/.bin/appium ]; then
                      echo "Installing Appium 2.19.0 in ${APPIUM_DIR}..."
                      npm init -y >/dev/null 2>&1 || true
                      npm install --no-fund --no-audit appium@2.19.0
                    else
                      echo "Appium binary already present — skip npm install"
                    fi

                    set +e
                    ./node_modules/.bin/appium driver install uiautomator2@3.10.0
                    echo "driver install finished (already-installed is OK)"
                    set -e

                    nohup ./node_modules/.bin/appium --port "${APPIUM_PORT}" --log-timestamp > "${WORKSPACE}/${APP_DIR}/appium.log" 2>&1 &
                    echo "Waiting for Appium on :${APPIUM_PORT}..."
                    i=0
                    until curl -sf "http://127.0.0.1:${APPIUM_PORT}/status" >/dev/null 2>&1; do
                      i=$((i + 5))
                      if [ "$i" -ge 180 ]; then
                        echo "Appium did not respond. log:"
                        tail -80 "${WORKSPACE}/${APP_DIR}/appium.log" || true
                        exit 1
                      fi
                      echo "t=${i}s still waiting for Appium..."
                      sleep 5
                    done
                    echo "Appium is up."
                    set +e
                    ./node_modules/.bin/appium driver list --installed
                    set -e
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
                        # Maven 3.6.0 + JDK 16+ needs --add-opens (Guice/cglib). Prefer JDK 17 over 25.
                        for d in /usr/lib/jvm/java-17-openjdk-amd64 /usr/lib/jvm/jdk-17 /opt/jdk-17 /usr/lib/jvm/java-17-oracle; do
                          if [ -x "$d/bin/java" ]; then export JAVA_HOME="$d"; break; fi
                        done
                        if [ -n "${JAVA_HOME:-}" ]; then export PATH="${JAVA_HOME}/bin:${PATH}"; fi
                        export MAVEN_OPTS="--add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.lang.invoke=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.util.concurrent=ALL-UNNAMED ${MAVEN_OPTS:-}"
                        # Jenkins system Maven is 3.6.0; compiler plugin 3.13 needs 3.6.3+. Use a local 3.9.9.
                        MVN_HOME="${WORKSPACE}/apache-maven-3.9.9"
                        if [ ! -x "$MVN_HOME/bin/mvn" ]; then
                          echo "Downloading Maven 3.9.9 into workspace..."
                          curl -fsSL -o /tmp/apache-maven.tgz \
                            "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.tar.gz" \
                            || curl -fsSL -o /tmp/apache-maven.tgz \
                            "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.tar.gz"
                          tar -xzf /tmp/apache-maven.tgz -C "$WORKSPACE"
                        fi
                        export PATH="$MVN_HOME/bin:$PATH"
                        echo "JAVA_HOME=${JAVA_HOME:-unset}"
                        echo "MAVEN_OPTS=$MAVEN_OPTS"
                        java -version
                        mvn -version
                        if [ -f emulator.env ]; then . ./emulator.env; fi
                        UDID="${ANDROID_UDID:-emulator-5554}"

                        PROFILE="${MAVEN_PROFILE:-android-smoke}"
                        CASES_TEXT="$(printf '%s' "${CASES:-}" | tr -d '\\r')"

                        set +e
                        if [ -z "$(printf '%s' "$CASES_TEXT" | tr -d '[:space:]')" ]; then
                            if [ "$PROFILE" = "regression" ]; then
                                echo "Android regression: mvn clean test -Pandroid -Dcucumber.filter.tags=@android and @regression -Dandroid.udid=${UDID}"
                                mvn -B clean test -Pandroid -Dandroid.udid="${UDID}" -Dcucumber.filter.tags="@android and @regression"
                            else
                                echo "Full suite: mvn clean test -Pandroid -P${PROFILE} -Dandroid.udid=${UDID}"
                                mvn -B clean test -Pandroid -P"${PROFILE}" -Dandroid.udid="${UDID}"
                            fi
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