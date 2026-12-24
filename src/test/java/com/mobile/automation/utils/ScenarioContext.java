package com.mobile.automation.utils;

/** Per-scenario state shared between step definitions (same thread, one scenario at a time). */
public final class ScenarioContext {

  private static final ThreadLocal<RegisteredAccount> LAST_REGISTERED = new ThreadLocal<>();

  private ScenarioContext() {}

  public static void setLastRegisteredAccount(RegisteredAccount account) {
    LAST_REGISTERED.set(account);
  }

  public static RegisteredAccount getLastRegisteredAccount() {
    RegisteredAccount account = LAST_REGISTERED.get();
    if (account == null) {
      throw new IllegalStateException("No registered account in this scenario — run registration first");
    }
    return account;
  }

  public static RegisteredAccount getLastRegisteredAccountOrNull() {
    return LAST_REGISTERED.get();
  }

  public static void clear() {
    LAST_REGISTERED.remove();
  }

  public record RegisteredAccount(String username, String email, String password) {

    /** Value for the login username/email field (app label: Username/Email). */
    public String loginIdentity() {
      return username;
    }
  }
}