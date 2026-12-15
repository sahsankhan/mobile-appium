package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import com.mobile.automation.utils.AndroidDeviceShell;
import com.mobile.automation.utils.AndroidPermissionHelper;
import com.mobile.automation.utils.WaitHelper;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;

/** Android Execution — Mobile Native (MOB-RR-129+). */
public class QaMobileNativeStepDefinitions {

  @When("I terminate and relaunch the Bynfor application")
  public void iTerminateAndRelaunchTheBynforApplication() {
    PageFactory.appShellPage().terminateAndRelaunch();
  }

  @When("I send the Bynfor application to the background for {int} seconds")
  public void iSendTheBynforApplicationToTheBackgroundForSeconds(int seconds) {
    PageFactory.appShellPage().sendAppToBackgroundForSeconds(seconds);
  }

  @Then("critical Bynfor login controls should be visible and usable")
  public void criticalBynforLoginControlsShouldBeVisibleAndUsable() {
    PageFactory.loginPage().assertCriticalAuthControlsVisible();
  }

  @When("I browse each primary bottom navigation tab")
  public void iBrowseEachPrimaryBottomNavigationTab() {
    var home = PageFactory.homePage();
    home.waitForHomeScreen();
    home.dismissMomentRewardBannerIfPresent();
    home.waitForBottomNavigationBar();
    home.openBottomTabAccount();
    home.waitForBottomTabSelected("Account");
    home.openBottomTabMoments();
    home.waitForBottomTabSelected("Moments");
    home.openBottomTabLiveChat();
    home.waitForBottomTabSelected("Live Chat");
    home.openBottomTabHome();
    home.waitForHomeScreen();
  }

  @Then("the bottom navigation bar should remain available")
  public void theBottomNavigationBarShouldRemainAvailable() {
    PageFactory.homePage().waitForBottomNavigationBar();
  }

  @Given("Android camera permission is denied for the Bynfor app")
  public void androidCameraPermissionIsDeniedForTheBynforApp() {
    AndroidPermissionHelper.denyCamera();
  }

  @Given("Android camera permission is granted for the Bynfor app")
  public void androidCameraPermissionIsGrantedForTheBynforApp() {
    AndroidPermissionHelper.grantCamera();
  }

  @When("I request to update the store picture on store information")
  public void iRequestToUpdateTheStorePictureOnStoreInformation() {
    PageFactory.storeInformationPage().tapUpdateStorePicture();
  }

  @Then("an Android permission prompt or media picker should appear")
  public void anAndroidPermissionPromptOrMediaPickerShouldAppear() {
    AppiumDriver driver = com.mobile.automation.config.DriverManager.getDriver();
    By anyPicker =
        AppiumBy.androidUIAutomator(
            "new UiSelector().textContains(\"permission\")");
    By chooser =
        AppiumBy.androidUIAutomator(
            "new UiSelector().textContains(\"Choose\")");
    boolean ok =
        WaitHelper.isVisibleWithin(driver, anyPicker, Duration.ofSeconds(5))
            || WaitHelper.isVisibleWithin(driver, chooser, Duration.ofSeconds(5))
            || WaitHelper.isVisibleWithin(
                driver,
                AppiumBy.xpath(
                    "//*[contains(@text,'While using') or contains(@text,'Photos')]"),
                Duration.ofSeconds(5));
    Assertions.assertTrue(
        ok, "Expected camera permission dialog or media chooser after store picture tap");
  }

  @Given("Android microphone permission is denied for the Bynfor app")
  public void androidMicrophonePermissionIsDeniedForTheBynforApp() {
    AndroidPermissionHelper.denyMicrophone();
  }

  @When("I open the Live Chat tab and return to home")
  public void iOpenTheLiveChatTabAndReturnToHome() {
    var home = PageFactory.homePage();
    home.waitForHomeScreen();
    home.openBottomTabLiveChat();
    home.waitForBottomTabSelected("Live Chat");
    home.openBottomTabHome();
    home.waitForHomeScreen();
  }

  @When("I open the Moments tab and dismiss promotional overlays")
  public void iOpenTheMomentsTabAndDismissPromotionalOverlays() {
    var home = PageFactory.homePage();
    home.waitForHomeScreen();
    home.openBottomTabMoments();
    home.waitForBottomTabSelected("Moments");
    home.dismissMomentRewardBannerIfPresent();
    home.openBottomTabHome();
    home.waitForHomeScreen();
  }

  @When("I toggle airplane mode briefly during a signed-in session")
  public void iToggleAirplaneModeBrieflyDuringASignedInSession() throws Exception {
    AndroidDeviceShell.setAirplaneMode(true);
    AndroidDeviceShell.setAirplaneMode(false);
    PageFactory.appShellPage().terminateAndRelaunch();
  }

  @When("I open the Bynfor app via deep link {string}")
  public void iOpenTheBynforAppViaDeepLink(String url) throws Exception {
    AndroidDeviceShell.openDeepLink(url);
    PageFactory.appShellPage().waitForLaunch();
  }

  @Then("the product sale deadline should be visible on details")
  public void theProductSaleDeadlineShouldBeVisibleOnDetails() {
    PageFactory.productDetailsPage().assertSaleDeadlineLabelVisible();
  }

  @Then("the application should resume without crashing")
  public void theApplicationShouldResumeWithoutCrashing() {
    boolean ok =
        PageFactory.loginPage().isLoginScreenDisplayed()
            || PageFactory.homePage().isHomeScreenDisplayed()
            || PageFactory.loginPage().isPastLoginScreen();
    Assertions.assertTrue(ok, "App should show login or home after native stress action");
  }
}