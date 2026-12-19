package com.mahmodyasser.saucedemo.listeners;

import com.mahmodyasser.saucedemo.base.BaseTest;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * TestNG listener that saves a browser screenshot whenever a test fails.
 *
 * <p>Registered in {@code testng.xml}. Screenshots land in
 * {@code target/screenshots/} (uploaded as a CI artifact on failure) and are
 * named after the test class, method and data-provider parameters, plus a
 * timestamp so repeated/parallel failures never overwrite each other.
 * A screenshot problem is logged, never thrown, so it cannot mask the
 * original test failure.
 */
public class ScreenshotOnFailureListener implements ITestListener {

    private static final Path SCREENSHOT_DIR = Path.of("target", "screenshots");
    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = driverFrom(result);
        if (!(driver instanceof TakesScreenshot camera)) {
            return;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            Path target = SCREENSHOT_DIR.resolve(fileNameFor(result));
            File shot = camera.getScreenshotAs(OutputType.FILE);
            Files.copy(shot.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            Reporter.log("Failure screenshot: " + target.toAbsolutePath(), true);
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not save failure screenshot for "
                    + result.getMethod().getMethodName() + ": " + e);
        }
    }

    private WebDriver driverFrom(ITestResult result) {
        Object instance = result.getInstance();
        return instance instanceof BaseTest baseTest ? baseTest.getDriver() : null;
    }

    private String fileNameFor(ITestResult result) {
        StringBuilder name = new StringBuilder()
                .append(result.getTestClass().getRealClass().getSimpleName())
                .append('_')
                .append(result.getMethod().getMethodName());
        Object[] parameters = result.getParameters();
        if (parameters != null && parameters.length > 0) {
            name.append('_').append(Arrays.deepToString(parameters));
        }
        name.append('_').append(LocalDateTime.now().format(TIMESTAMP)).append(".png");
        // Keep the name filesystem-safe and bounded (parameters can be lists).
        String sanitised = name.toString().replaceAll("[^A-Za-z0-9._-]", "_");
        return sanitised.length() > 180
                ? sanitised.substring(0, 176) + ".png"
                : sanitised;
    }
}
