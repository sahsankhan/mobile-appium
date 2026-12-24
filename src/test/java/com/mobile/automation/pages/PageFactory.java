package com.mobile.automation.pages;

import com.mobile.automation.config.DriverManager;
import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import com.mobile.automation.pages.common.AccountProfilePage;
import com.mobile.automation.pages.common.AgeVerificationPage;
import com.mobile.automation.pages.common.AuctionRewardsPage;
import com.mobile.automation.pages.common.AppShellPage;
import com.mobile.automation.pages.common.BuyerShippingProfilePage;
import com.mobile.automation.pages.common.CheckoutPage;
import com.mobile.automation.pages.common.DrawerPage;
import com.mobile.automation.pages.common.ForgotCredentialsPage;
import com.mobile.automation.pages.common.HomePage;
import com.mobile.automation.pages.common.IdentityVerificationPage;
import com.mobile.automation.pages.common.LoginPage;
import com.mobile.automation.pages.common.LogoutDialogPage;
import com.mobile.automation.pages.common.PostRegistrationWelcomePage;
import com.mobile.automation.pages.common.RegisterPage;
import com.mobile.automation.pages.common.ReturnsRefundsPage;
import com.mobile.automation.pages.common.SealedBidAuctionPage;
import com.mobile.automation.pages.common.SettingsPage;
import com.mobile.automation.pages.common.MakeOfferPage;
import com.mobile.automation.pages.common.ManageOffersPage;
import com.mobile.automation.pages.common.MyListingPage;
import com.mobile.automation.pages.common.OffersCatalogPage;
import com.mobile.automation.pages.common.ProductDetailsPage;
import com.mobile.automation.pages.common.PurchaseHistoryPage;
import com.mobile.automation.pages.common.ReferralsPartnershipPage;
import com.mobile.automation.pages.common.ShoppingCartPage;
import com.mobile.automation.pages.common.StoreInformationPage;
import com.mobile.automation.pages.common.WalletPage;
import com.mobile.automation.pages.common.OrderConfirmationPage;
import com.mobile.automation.pages.common.PhoneVerificationPage;
import com.mobile.automation.pages.common.StripePaymentPage;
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

  public static ProductDetailsPage productDetailsPage() {
    return new ProductDetailsPage(driver(), platform());
  }

  public static ShoppingCartPage shoppingCartPage() {
    return new ShoppingCartPage(driver(), platform());
  }

  public static AgeVerificationPage ageVerificationPage() {
    return new AgeVerificationPage(driver(), platform());
  }

  public static PurchaseHistoryPage purchaseHistoryPage() {
    return new PurchaseHistoryPage(driver(), platform());
  }

  public static CheckoutPage checkoutPage() {
    return new CheckoutPage(driver(), platform());
  }

  public static BuyerShippingProfilePage buyerShippingProfilePage() {
    return new BuyerShippingProfilePage(driver(), platform());
  }

  public static WalletPage walletPage() {
    return new WalletPage(driver(), platform());
  }

  public static StripePaymentPage stripePaymentPage() {
    return new StripePaymentPage(driver(), platform());
  }

  public static OrderConfirmationPage orderConfirmationPage() {
    return new OrderConfirmationPage(driver(), platform());
  }

  public static PhoneVerificationPage phoneVerificationPage() {
    return new PhoneVerificationPage(driver(), platform());
  }

  public static IdentityVerificationPage identityVerificationPage() {
    return new IdentityVerificationPage(driver(), platform());
  }

  public static ReferralsPartnershipPage referralsPartnershipPage() {
    return new ReferralsPartnershipPage(driver(), platform());
  }

  public static MakeOfferPage makeOfferPage() {
    return new MakeOfferPage(driver(), platform());
  }

  public static ManageOffersPage manageOffersPage() {
    return new ManageOffersPage(driver(), platform());
  }

  public static OffersCatalogPage offersCatalogPage() {
    return new OffersCatalogPage(driver(), platform());
  }

  public static SealedBidAuctionPage sealedBidAuctionPage() {
    return new SealedBidAuctionPage(driver(), platform());
  }

  public static ReturnsRefundsPage returnsRefundsPage() {
    return new ReturnsRefundsPage(driver(), platform());
  }

  public static AuctionRewardsPage auctionRewardsPage() {
    return new AuctionRewardsPage(driver(), platform());
  }
}