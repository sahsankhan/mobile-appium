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
}