package io.testerra.report.test.pages.report.methodReport;

import eu.tsystems.mms.tic.testframework.pageobjects.AbstractComponent;
import eu.tsystems.mms.tic.testframework.pageobjects.Check;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;
import eu.tsystems.mms.tic.testframework.testing.AssertProvider;
import org.openqa.selenium.By;

public class ComparisonDialogOverlay extends AbstractComponent<ComparisonDialogOverlay> implements AssertProvider {
    @Check
    private final UiElement leftSelection = find(By.xpath(".//*[@data-testid='comparison-left']//*[@role='combobox']"));
    @Check
    private final UiElement rightSelection = find(By.xpath(".//*[@data-testid='comparison-right']//*[@role='combobox']"));
    @Check
    private final UiElement slider = find(By.xpath(".//*[@data-testid='comparison-slider']"));

    private final UiElement content = find(By.xpath(".//*[@data-testid='comparison-content']"));

    private final UiElement closeIcon = find(By.xpath(".//*[@data-testid='comparison-close']"));

    public ComparisonDialogOverlay(UiElement rootElement) {
        super(rootElement);
    }

    public ReportDetailsTab closeDialog() {
        this.closeIcon.click();
        return createPage(ReportDetailsTab.class);
    }

    public void checkContent(final ReportDetailsTab.ScreenshotType leftType, final ReportDetailsTab.ScreenshotType rightType, final String imageName) {
        leftSelection.assertThat().text().is(leftType.toString());
        rightSelection.assertThat().text().is(rightType.toString());

        final String referenceImageName = String.format("%s_%s_%s", imageName, leftType, rightType);
        this.content.assertThat().screenshot().pixelDistance(referenceImageName).isLowerThan(1);
    }
}
