package com.mobile.automation.stepdefinitions;

import com.mobile.automation.pages.PageFactory;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

public class AppLaunchStepDefinitions {

  @Given("the mobile application is launched")
  public void theMobileApplicationIsLaunched() {
    PageFactory.appShellPage().waitForLaunch();
  }

  @Then("the application should be in a ready state")
  public void theApplicationShouldBeInAReadyState() {
    PageFactory.appShellPage().assertReadyState();
  }
}