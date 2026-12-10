package com.mobile.automation.stepdefinitions;

import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.PageFactory;
import com.mobile.automation.utils.RegisteredAccountStore;
import com.mobile.automation.utils.RegistrationTestDataFactory;
import com.mobile.automation.utils.ScenarioContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class RegisterStepDefinitions {

  @When("I open the Bynfor register screen from login")
  public void iOpenTheBynforRegisterScreenFromLogin() {
    PageFactory.loginPage().tapRegister();
  }

  @Then("the create account screen should show the individual registration form")
  public void theCreateAccountScreenShouldShowTheIndividualRegistrationForm() {
    PageFactory.registerPage().assertIndividualRegistrationFormVisible();
  }

  @And("I close the register screen")
  public void iCloseTheRegisterScreen() {
    PageFactory.registerPage().close();
  }

  @When("I register a new individual Bynfor account")
  public void iRegisterANewIndividualBynforAccount() {
    var registerPage = PageFactory.registerPage();
    PageFactory.loginPage().tapRegister();

    int maxEmailAttempts = TestConfig.getInt("test.register.email.maxAttempts", 5);
    for (int attempt = 1; attempt <= maxEmailAttempts; attempt++) {
      var account = RegistrationTestDataFactory.newUniqueAccount();
      ScenarioContext.setLastRegisteredAccount(account);

      registerPage.fillIndividualAccount(account);
      boolean emailAlreadyUsed = registerPage.completeCaptchaTermsAndSubmit();
      if (!emailAlreadyUsed) {
        PageFactory.postRegistrationWelcomePage().handleAfterSuccessfulRegistration();
        registerPage.closeIfOnRegisterScreen();
        RegisteredAccountStore.save(ScenarioContext.getLastRegisteredAccount());
        return;
      }
    }
    throw new IllegalStateException(
        "Could not register: email still reported as already registered after "
            + maxEmailAttempts
            + " unique address(es)");
  }
}