package com.mobile.automation.pages.common;

import com.mobile.automation.config.Platform;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;

public class WalletPage extends BasePage {

  private final Platform platform;

  public WalletPage(AppiumDriver driver, Platform platform) {
    super(driver);
    this.platform = platform;
  }

  public void assertWalletEntryVisible() {
    By walletHeading =
        platform == Platform.ANDROID
            ? AppiumBy.androidUIAutomator(
                "new UiSelector().textMatches(\"(?i).*(wallet|balance|payment method).*\")")
            : AppiumBy.iOSNsPredicateString("label MATCHES[c] '.*(wallet|balance|payment).*'");
    if (WaitHelper.isVisibleWithin(driver, walletHeading, Duration.ofSeconds(5))) {
      return;
    }
    By drawerWallet =
        platform == Platform.ANDROID
            ? AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"com.bynfor.dev:id/listTitle\").text(\"Wallet\")")
            : AppiumBy.iOSNsPredicateString("label == 'Wallet'");
    Assertions.assertTrue(
        WaitHelper.isVisibleWithin(driver, drawerWallet, Duration.ofSeconds(10)),
        "Expected wallet or payment area");
  }
}