package io.testerra.report.test.pages.report.sideBarPages;

import eu.tsystems.mms.tic.testframework.pageobjects.Check;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;
import io.testerra.report.test.pages.AbstractReportPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ReportPrintPreviewDialog extends AbstractReportPage {
    @Check
    private final UiElement printDialog = find(By.xpath("//*[@data-testid = 'print-dialog']"));
    @Check
    private final UiElement dialogTitle = printDialog.find(By.xpath(".//*[@data-testid = 'print-dialog-title']"));

    public ReportPrintPreviewDialog(WebDriver driver) {
        super(driver);
    }

    public void assertPreviewTitle() {
        dialogTitle.expect().text().contains("Print Preview").is(true);
    }
}
