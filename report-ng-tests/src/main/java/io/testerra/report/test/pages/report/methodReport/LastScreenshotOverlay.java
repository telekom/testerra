package io.testerra.report.test.pages.report.methodReport;

import eu.tsystems.mms.tic.testframework.pageobjects.Check;
import eu.tsystems.mms.tic.testframework.pageobjects.Page;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LastScreenshotOverlay extends Page {

    @Check
    private final UiElement overlayContainer = find(By.xpath("//*[@data-testid='screenshot-modal']"));
    @Check
    private final UiElement screenshotImage = overlayContainer.find(By.xpath(".//*[@data-testid='screenshot-modal-image']"));

    private final UiElement nextScreenshotButton = overlayContainer.find(By.xpath(".//*[@data-testid='screenshot-modal-next']"));

    public LastScreenshotOverlay(WebDriver webDriver) {
        super(webDriver);
    }

    public LastScreenshotOverlay swipeToNextScreenshot() {
        nextScreenshotButton.click();
        return createPage(LastScreenshotOverlay.class);
    }

    public String getPathToScreenshot() {
        return screenshotImage.expect().attribute("src").getActual();
    }

    public void assertSingleScreenshot() {
        nextScreenshotButton.assertThat().displayed(false);
    }
}
