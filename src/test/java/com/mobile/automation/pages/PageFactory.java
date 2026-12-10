package com.mobile.automation.pages;

import com.mobile.automation.config.DriverManager;
import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.common.AccountProfilePage;
import com.mobile.automation.pages.common.AppShellPage;
import com.mobile.automation.pages.common.DrawerPage;
import com.mobile.automation.pages.common.ForgotCredentialsPage;
import com.mobile.automation.pages.common.HomePage;
import com.mobile.automation.pages.common.LoginPage;
import com.mobile.automation.pages.common.LogoutDialogPage;
import com.mobile.automation.pages.common.PostRegistrationWelcomePage;
import com.mobile.automation.pages.common.RegisterPage;
import com.mobile.automation.pages.common.SettingsPage;
import com.mobile.automation.pages.common.MyListingPage;
import com.mobile.automation.pages.common.StoreInformationPage;
import com.mobile.automation.pages.common.SystemAlertPage;
import io.appium.java_client.AppiumDriver;

public final class PageFactory {

  private PageFactory() {}

  private static AppiumDriver driver() {
    return DriverManager.getDriver();
  }

  private static Platform platform() {
    return TestConfig.getPlatform();
  }

  public static AppShellPage appShellPage() {
    return new AppShellPage(driver(), platform());
  }

  public static LoginPage loginPage() {
    return new LoginPage(driver(), platform());
  }

  public static RegisterPage registerPage() {
    return new RegisterPage(driver(), platform());
  }

  public static ForgotCredentialsPage forgotCredentialsPage() {
    return new ForgotCredentialsPage(driver(), platform());
  }

  public static PostRegistrationWelcomePage postRegistrationWelcomePage() {
    return new PostRegistrationWelcomePage(driver(), platform());
  }

  public static HomePage homePage() {
    return new HomePage(driver(), platform());
  }

  public static DrawerPage drawerPage() {
    return new DrawerPage(driver(), platform());
  }

  public static SettingsPage settingsPage() {
    return new SettingsPage(driver(), platform());
  }

  public static LogoutDialogPage logoutDialogPage() {
    return new LogoutDialogPage(driver(), platform());
  }

  public static AccountProfilePage accountProfilePage() {
    return new AccountProfilePage(driver(), platform());
  }

  public static StoreInformationPage storeInformationPage() {
    return new StoreInformationPage(driver(), platform());
  }

  public static MyListingPage myListingPage() {
    return new MyListingPage(driver(), platform());
  }

  public static SystemAlertPage systemAlertPage() {
    return new SystemAlertPage(driver(), platform());
  }
}