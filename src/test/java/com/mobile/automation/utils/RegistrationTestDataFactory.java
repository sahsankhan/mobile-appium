package com.mobile.automation.utils;

import com.mobile.automation.config.TestConfig;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/** Builds unique registration payloads that satisfy Bynfor client-side validation. */
public final class RegistrationTestDataFactory {

  private static final AtomicLong SEQUENCE = new AtomicLong();

  private RegistrationTestDataFactory() {}

  public static ScenarioContext.RegisteredAccount newUniqueAccount() {
    String domain = requiredEmailDomain();
    String unique =
        Long.toString(System.currentTimeMillis(), 36)
            + Long.toString(SEQUENCE.incrementAndGet(), 36)
            + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    String prefix = TestConfig.get("test.register.username.prefix", "auto");
    String username = prefix + unique;
    // Distinct local part per run (avoids "email already registered" from prior automation).
    String email = prefix + "." + unique + "@" + domain;
    String password = TestConfig.get("test.register.password", "Jk8!mNx2");
    return new ScenarioContext.RegisteredAccount(username, email, password);
  }

  /** Domain allowed by the dev/staging API (disposable domains like yopmail are usually blocked). */
  public static String requiredEmailDomain() {
    String domain = TestConfig.get("test.register.email.domain").trim();
    if (domain.isEmpty()) {
      domain = "1secmail.com";
    }
    if (isYopmailDomain(domain)) {
      throw new IllegalStateException(
          "test.register.email.domain="
              + domain
              + " is blocked by Bynfor dev. Use a Temp Mail / 1secmail-style domain instead (see config.properties).");
    }
    return domain;
  }

  /** Bynfor dev rejects yopmail; other temp-mail domains are OK for QA. */
  private static boolean isYopmailDomain(String domain) {
    String d = domain.toLowerCase();
    return d.equals("yopmail.com") || d.endsWith(".yopmail.com");
  }
}