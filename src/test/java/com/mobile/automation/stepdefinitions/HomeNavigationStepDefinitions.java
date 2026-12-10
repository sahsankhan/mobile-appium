package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import com.mobile.automation.utils.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class HomeNavigationStepDefinitions {

  @Then("the Bynfor home screen should be displayed")
  public void theBynforHomeScreenShouldBeDisplayed() {
    PageFactory.homePage().waitForHomeScreen();
  }

  @When("I open the Account tab from the bottom navigation")
  public void iOpenTheAccountTabFromTheBottomNavigation() {
    PageFactory.homePage().openBottomTabAccount();
  }

  @When("I open the Home tab from the bottom navigation")
  public void iOpenTheHomeTabFromTheBottomNavigation() {
    PageFactory.homePage().openBottomTabHome();
  }

  @When("I open the Moments tab from the bottom navigation")
  public void iOpenTheMomentsTabFromTheBottomNavigation() {
    PageFactory.homePage().openBottomTabMoments();
  }

  @When("I open the Live Chat tab from the bottom navigation")
  public void iOpenTheLiveChatTabFromTheBottomNavigation() {
    PageFactory.homePage().openBottomTabLiveChat();
  }

  @When("I open the Bynfor navigation drawer")
  public void iOpenTheBynforNavigationDrawer() {
    PageFactory.homePage().openHamburgerMenu();
    PageFactory.drawerPage().waitForDrawer();
  }

  @When("I open Settings from the drawer")
  public void iOpenSettingsFromTheDrawer() {
    PageFactory.drawerPage().openSettings();
  }

  @Then("the settings list should be displayed")
  public void theSettingsListShouldBeDisplayed() {
    PageFactory.settingsPage().waitForSettingsList();
  }

  @Then("the account profile should show my username")
  public void theAccountProfileShouldShowMyUsername() {
    var account = ScenarioContext.getLastRegisteredAccount();
    PageFactory.accountProfilePage().assertUsernameEquals(account.username());
  }
}