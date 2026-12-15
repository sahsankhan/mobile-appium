package com.mobile.automation.hooks;

import com.mobile.automation.config.DriverManager;
import com.mobile.automation.utils.BuyerOtpSupport;
import com.mobile.automation.utils.ScenarioContext;
import com.mobile.automation.utils.ScreenshotHelper;
import io.appium.java_client.AppiumDriver;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeStep;
import io.cucumber.java.Scenario;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Hooks {

  private static final Logger LOG = LoggerFactory.getLogger(Hooks.class);
  private static final ThreadLocal<AtomicInteger> STEP_SEQUENCE = new ThreadLocal<>();

  @Before(order = 0)
  public void beforeScenario(Scenario scenario) {
    STEP_SEQUENCE.set(new AtomicInteger(0));
    LOG.info("Starting scenario: {} (platform={})", scenario.getName(), System.getProperty("platform", "android"));
    DriverManager.startDriver();
    if (ScreenshotHelper.mode() == ScreenshotHelper.Mode.ALL) {
      capture(scenario, "00-after-launch");
    }
  }

  @BeforeStep
  public void beforeStep(Scenario scenario) {
    if (ScreenshotHelper.mode() != ScreenshotHelper.Mode.ALL) {
      return;
    }
    int next = STEP_SEQUENCE.get().incrementAndGet();
    capture(scenario, String.format("step-%03d-before", next));
  }

  @AfterStep
  public void afterStep(Scenario scenario) {
    ScreenshotHelper.Mode mode = ScreenshotHelper.mode();
    if (mode != ScreenshotHelper.Mode.STEPS && mode != ScreenshotHelper.Mode.ALL) {
      return;
    }
    int n =
        mode == ScreenshotHelper.Mode.ALL
            ? STEP_SEQUENCE.get().get()
            : STEP_SEQUENCE.get().incrementAndGet();
    capture(scenario, String.format("step-%03d-after", n));
  }

  @After
  public void afterScenario(Scenario scenario) {
    try {
      ScreenshotHelper.attachOnFailure(DriverManager.getDriverOrNull(), scenario);
    } catch (Exception e) {
      LOG.warn("Could not capture screenshot: {}", e.getMessage());
    } finally {
      STEP_SEQUENCE.remove();
      BuyerOtpSupport.clearScenarioState();
      ScenarioContext.clear();
      DriverManager.stopDriver();
    }
  }

  private static void capture(Scenario scenario, String label) {
    try {
      AppiumDriver driver = DriverManager.getDriverOrNull();
      ScreenshotHelper.capture(driver, scenario, label);
    } catch (Exception e) {
      LOG.warn("Step screenshot skipped ({}): {}", label, e.getMessage());
    }
  }
}