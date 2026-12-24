package com.mobile.automation.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.Test;

/** Offline check that Tesseract reads Bynfor-style captcha images (no device). */
class CaptchaOcrReaderTest {

  @Test
  void readsSampleCaptchaImageCaseSensitive() throws IOException {
    try (InputStream in =
        getClass().getResourceAsStream("/captcha/sample-captcha-egtYIxW.png")) {
      if (in == null) {
        throw new IllegalStateException("Missing fixture src/test/resources/captcha/sample-captcha-egtYIxW.png");
      }
      byte[] png = in.readAllBytes();
      assertEquals("EgtYIxW", CaptchaOcrReader.readPngBytes(png));
    }
  }

  @Test
  void readsIosStrikeThroughCaptcha() throws IOException {
    try (InputStream in = getClass().getResourceAsStream("/captcha/ios-captcha-kjd78LQ.png")) {
      if (in == null) {
        throw new IllegalStateException("Missing fixture src/test/resources/captcha/ios-captcha-kjd78LQ.png");
      }
      byte[] png = in.readAllBytes();
      assertEquals("kjd78LQ", CaptchaOcrReader.readPngBytes(png));
    }
  }

  @Test
  void readsSegmentedIosCaptcha() throws IOException {
    try (InputStream in = getClass().getResourceAsStream("/captcha/ios-captcha-ZWBdWkH.png")) {
      if (in == null) {
        throw new IllegalStateException("Missing fixture src/test/resources/captcha/ios-captcha-ZWBdWkH.png");
      }
      byte[] png = in.readAllBytes();
      assertEquals("ZWBdWkH", CaptchaOcrReader.readPngBytes(png));
    }
  }

  @Test
  void agreesWhenEnginesMatchIgnoringCase() {
    assertEquals(
        "EgtYIxW",
        CaptchaOcrReader.chooseCaptcha("EgtYIxW", "Egtyrxw", "", "egtyixw", "egtyIxw"));
    assertEquals(
        "kjd78LQ",
        CaptchaOcrReader.chooseCaptcha("", "kjd78LQ", "", "kjd78lq", "kjd78L9"));
    assertEquals(
        "ZWBdWkH",
        CaptchaOcrReader.chooseCaptcha("ZWEdWwtH", "Zweawku", "ZWBdWkH", "ZwBdwkh", "ZwBdwkH"));
    assertEquals(
        "sQZ7omG",
        CaptchaOcrReader.chooseCaptcha("SOZ70MG", "sOZz70mG", "", "s0z7omg", "sQZ7omG"));
  }
}
