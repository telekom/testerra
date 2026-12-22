/*
 * Testerra
 *
 * (C) 2022, Marc Dietrich, T-Systems Multimedia Solutions GmbH, Deutsche Telekom AG
 *
 * Deutsche Telekom AG and all other contributors /
 * copyright owners license this file to you under the Apache
 * License, Version 2.0 (the "License"); you may not use this
 * file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 *
 */

package io.testerra.report.test.pages.report.methodReport;

import eu.tsystems.mms.tic.testframework.pageobjects.Check;
import eu.tsystems.mms.tic.testframework.pageobjects.PreparedLocator;
import eu.tsystems.mms.tic.testframework.pageobjects.TestableUiElement;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;
import io.testerra.report.test.pages.utils.RegExUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import java.util.List;
import java.util.stream.Collectors;

public class ReportDetailsTab extends AbstractReportMethodPage {
//    @Check
    private final UiElement failureAspects = pageContent.find(By.xpath(".//*[@data-testid='error-details-card']"));
    private final PreparedLocator failureAspectLocator = LOCATE.prepare(".//*[@data-testid='error-details-card' and contains(.//*[@data-testid='error-details-title'], '%s')]");
    @Check
    private final UiElement methodStatus = testMethodCard.find(By.xpath(".//*[@data-testid='method-details-status']/*"));

    private final UiElement previousFailedMethod = testMethodCard.find(By.xpath(".//*[@data-testid='method-details-previous-failed']"));
    private final UiElement nextFailedMethod = testMethodCard.find(By.xpath(".//*[@data-testid='method-details-next-failed']"));

    private final String failureAspectCodeLineXPath = ".//*[@data-testid='error-details-origin']//*[@data-testid='code-view-line' and @data-marked='true']";
    private final PreparedLocator comparisonImageLocator = LOCATE.prepare(".//*[@data-testid='layout-comparison-%s']//img");

    // Root element of every overly component
    private final UiElement dialogRoot = find(By.xpath("//*[@data-testid='comparison-dialog']"));

    public ReportDetailsTab(WebDriver driver) {
        super(driver);
    }

    // Returns the first failure aspect box
    public TestableUiElement getFailureAspect() {
        return getFailureAspect("");
    }

    public TestableUiElement getFailureAspect(final String assertMessage) {
        return this.getFailureAspectElement(assertMessage);
    }

    public TestableUiElement getComparisonImgElement(String assertMessage, ScreenshotType type) {
        return this.getFailureAspectElement(assertMessage).find(comparisonImageLocator.with(type.name().toLowerCase()));
    }

    private UiElement getFailureAspectElement(final String assertMessage) {
        return assertMessage.isEmpty() ? failureAspects : pageContent.find(failureAspectLocator.with(assertMessage));
    }

    public void assertFailureAspectsCorrespondsToCorrectStatus(final String expectedStatusTitle) {
        methodStatus.expect().text().is(expectedStatusTitle, "Method status should match the selected status");
        String statusColor = methodStatus.expect().css("background-color").getActual();
        failureAspects.list().forEach(card -> {
            UiElement header = card.find(By.xpath(".//*[@data-testid='error-details-header']"));
            Assert.assertEquals(header.expect().css("background-color").getActual(), statusColor,
                    "Failure aspect header color should correspond to the method status");
        });
    }

    public void assertTestMethodContainsCorrectFailureAspect(final String... expectedFailureAspects) {
        final List<String> actualFailureAspects = failureAspects.list()
                .stream()
                .map(uiElement -> uiElement.find(By.xpath(failureAspectCodeLineXPath)))
                .map(uiElement -> uiElement.waitFor().text().getActual())
                .collect(Collectors.toList());

        for (String failureAspect : expectedFailureAspects) {
            final String assertMessage = String.format("Given failure aspect '%s' should match the code-line in origin-card!", failureAspect);

            Assert.assertTrue(actualFailureAspects.stream().anyMatch(actualFailureAspect -> actualFailureAspect.contains(failureAspect)),
                    assertMessage);
        }
    }

    public void assertSkippedTestContainsCorrespondingFailureAspect() {
        boolean skippedTestContainsCorrespondingFailureAspect =
                skippedTestDependsOnFailedMethod()
                        || skippedTestContainsSkipException()
                        || skippedTestFailsInBeforeMethod()
                        || skippedTestFailsInDataProvider();
        //at least one condition should be true
        Assert.assertTrue(skippedTestContainsCorrespondingFailureAspect, "One skipped condition should correspond to skipped test!");
    }

    private boolean skippedTestContainsSkipException() {
        return markedOriginContains("SkipException");
    }

    private boolean skippedTestFailsInDataProvider() {
        return originContains("@DataProvider");
    }

    private boolean skippedTestFailsInBeforeMethod() {
        return originContains("@BeforeMethod(");
    }

    private boolean skippedTestDependsOnFailedMethod() {
        String failureAspect = getFailureAspect().expect().text().getActual();
        String expectedContainedText = "depends on not successfully finished methods";
        return failureAspect.contains(expectedContainedText);
    }

    private boolean originContains(String text) {
        return failureAspects.list().stream()
                .anyMatch(card -> card.find(By.xpath(".//*[@data-testid='error-details-origin']")).expect().text().getActual().contains(text));
    }

    private boolean markedOriginContains(String text) {
        return failureAspects.list().stream()
                .anyMatch(card -> card.find(By.xpath(failureAspectCodeLineXPath)).list().stream()
                        .anyMatch(line -> line.expect().text().getActual().contains(text)));
    }

    public void assertPageIsValid() {
        ReportDetailsTab expanded = expandStacktrace();
        expanded.assertStacktraceIsDisplayed();
        expanded.assertContainsCodeLines();
        expanded.assertFailureLineIsMarked();
    }

    private ReportDetailsTab expandStacktrace() {
        UiElement expander = failureAspects.find(By.xpath(".//*[@data-testid='error-details-stacktrace-expand']"));
        expander.expect().displayed().is(true);
        expander.click();
        return createPage(ReportDetailsTab.class);
    }

    private void assertStacktraceIsDisplayed() {
        UiElement stacktrace = failureAspects.find(By.xpath(".//*[@data-testid='error-details-stacktrace']//*[@data-testid='code-view-line']"));
        stacktrace.expect().displayed().is(true);
        Assert.assertTrue(stacktrace.list().size() > 0, "There should be some line of stack trace displayed!");
    }

    private void assertContainsCodeLines() {
        UiElement failureOrigin = failureAspects.find(By.xpath(".//*[@data-testid='error-details-origin']//*[@data-testid='code-view-line']"));
        failureOrigin.expect().displayed().is(true);
        Assert.assertTrue(failureOrigin.list().size() > 0, "There should be some line of code displayed!");
    }

    private void assertFailureLineIsMarked() {
        UiElement markedFailureCodeLine = failureAspects.find(By.xpath(failureAspectCodeLineXPath));
        markedFailureCodeLine.expect().displayed().is(true);
    }

    public void assertStacktraceContainsExpectedFailureAspects(String... expectedFailureAspects) {
        final List<String> actualFailureAspects = failureAspects.list()
                .stream()
                .map(uiElement -> uiElement.find(By.xpath(".//*[@data-testid='error-details-stacktrace']")).waitFor().text().getActual())
                .collect(Collectors.toList());

        for (String failureAspect : expectedFailureAspects) {
            Assert.assertTrue(actualFailureAspects.stream().anyMatch(actualFailureAspect -> actualFailureAspect.contains(failureAspect)),
                    "Actual failure aspects should match the expected ones");
        }
    }

    public void assertDurationIsNotValid(int lowerBound) {
        String duration = getTestDuration();
        String secondsString = RegExUtils.getRegExpResultOfString(RegExUtils.RegExp.DIGITS_ONLY, duration);
        int seconds = Integer.parseInt(secondsString.trim());
        Assert.assertFalse(lowerBound > seconds, "Run duration should not be in valid interval");
    }

    public void assertFailsAnnotationMessage(String expectedTicketString) {
        UiElement failsAnnotationSegment = testMethodCard.find(By.xpath(".//*[@data-testid='method-details-fails']"));
        failsAnnotationSegment.expect().text().contains(expectedTicketString).is(true);
    }

    public ReportDetailsTab navigateToPreviousFailedMethod() {
        this.previousFailedMethod.click();
        return createPage(ReportDetailsTab.class);
//        return navigateToFailedMethod("method-details-previous-failed");
    }

    public ReportDetailsTab navigateToNextFailedMethod() {
        this.nextFailedMethod.click();
        return createPage(ReportDetailsTab.class);
//        return navigateToFailedMethod("method-details-next-failed");
    }

//    private ReportDetailsTab navigateToFailedMethod(final String linkTestId) {
//        final UiElement failedMethodLink = testMethodCard.find(By.xpath(".//*[@data-testid='" + linkTestId + "']"));
//        // the link may be hidden below the sticky toolbar after a route change
//        failedMethodLink.findWebElement(webElement -> ((JavascriptExecutor) failedMethodLink.getWebDriver())
//                .executeScript("arguments[0].scrollIntoView({block: 'center'});", webElement));
//        failedMethodLink.click();
//        return createPage(ReportDetailsTab.class);
//    }

    public boolean hasFailureAspectAScreenshotComparison(String failureMessage) {
        return this.getFailureAspectElement(failureMessage).find(By.xpath(".//*[@data-testid='layout-comparison']")).waitFor().present(true);
    }

    public ComparisonDialogOverlay openComparisonDialogByClickingOnScreenShot(final ScreenshotType screenshotType) {
        UiElement image = failureAspects.find(comparisonImageLocator.with(screenshotType.name().toLowerCase()));
        image.click();
        return createComponent(ComparisonDialogOverlay.class, this.dialogRoot);
    }

    public enum ScreenshotType {
        Actual,
        Difference,
        Expected;
    }
}
