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
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;

import io.testerra.report.test.pages.AbstractReportPage;
import io.testerra.report.test.pages.report.sideBarPages.ReportThreadsPage;
import io.testerra.report.test.pages.utils.RegExUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

public abstract class AbstractReportMethodPage extends AbstractReportPage {

    @Check
    protected final UiElement testMethodCard = pageContent.find(By.xpath(".//*[@data-testid='method-details-summary']"));
    protected final UiElement testDurationCard = pageContent.find(By.xpath(".//*[@data-testid='duration-card']"));
    protected final UiElement testTabBar = pageContent.find(By.xpath(".//*[@role='tablist']"));
    protected final UiElement tabPagesContent = pageContent.find(By.xpath(".//*[@data-testid='method-tab-content']"));
    private final UiElement testMethodStatus = testMethodCard.find(By.xpath(".//*[@data-testid='method-details-status']"));
    private final UiElement testMethodTitle = testMethodCard.find(By.xpath(".//*[@data-testid='method-details-title']"));
    private final UiElement testClassText = testMethodCard.find(By.xpath(".//*[@data-testid='method-details-class-link']"));
    private final UiElement testThreadLink = testMethodCard.find(By.xpath(".//*[@data-testid='method-details-thread-link']"));
    private final UiElement testStepsTab = testTabBar.find(By.xpath(".//*[@role='tab' and starts-with(normalize-space(.), 'Steps')]"));
    private final UiElement testBrowserInfoTab = testTabBar.find(By.xpath(".//*[@role='tab' and starts-with(normalize-space(.), 'Browser Info')]"));
    private final UiElement testVideoTab = testTabBar.find(By.xpath(".//*[@role='tab' and starts-with(normalize-space(.), 'Video')]"));
    private final UiElement testMethodHistoryTab = testTabBar.find(By.xpath(".//*[@role='tab' and starts-with(normalize-space(.), 'Method history')]"));

    protected final UiElement testLastScreenshot = pageContent.find(By.xpath(".//*[@data-testid='method-last-screenshot']//img"));

    /**
     * Constructor for existing sessions.
     *
     * @param driver .
     */
    public AbstractReportMethodPage(WebDriver driver) {
        super(driver);
    }

    public ReportStepsTab navigateToStepsTab() {
        testStepsTab.click();
        return createPage(ReportStepsTab.class);
    }

    public ReportBrowserInfoTab navigateToBrowserInfoTab() {
        testBrowserInfoTab.click();
        return createPage(ReportBrowserInfoTab.class);
    }

    public ReportVideoTab navigateToVideoTab() {
        testVideoTab.click();
        return createPage(ReportVideoTab.class);
    }

    public ReportMethodHistoryTab navigateToMethodHistoryTab() {
        testMethodHistoryTab.click();
        return createPage(ReportMethodHistoryTab.class);
    }

    public void assertMethodNamesAreCorrect(String methodName) {
        testMethodTitle.expect().text().contains(methodName).is(true, "Displayed method name should match the corresponding link");
    }

    private void assertMethodStateIsCorrect(String statusName) {
        testMethodStatus.expect().text().contains(statusName).is(true, "Displayed status should match the corresponding link");
    }

    private void assertMethodClassesAreCorrect(String className) {
        testClassText.expect().text().is(className, "Displayed class name should equal to given class name at test overview!");
    }

    public void assertMethodOverviewContainsCorrectContent(String methodeClass, String status, String name) {
        assertMethodStateIsCorrect(status);
        assertMethodClassesAreCorrect(methodeClass);
        assertMethodNamesAreCorrect(name);
    }

    public ReportThreadsPage clickThreadLink() {
        testThreadLink.click();
        return createPage(ReportThreadsPage.class);
    }

    public String getTestDuration() {
        UiElement durationValue = testDurationCard.find(By.xpath(".//*[@data-testid='duration-value']"));
        return RegExUtils.getRegExpResultOfString(RegExUtils.RegExp.LINE_BREAK, durationValue.expect().text().getActual());
    }

    public void assertTestMethodeReportContainsFailsAnnotation() {
        UiElement failsAnnotation = testMethodCard.find(By.xpath(".//*[@data-testid='method-details-fails']"));
        failsAnnotation.expect().text().contains("@Fails").is(true, "Test page should display @Fails annotation");
    }

    public void assertScreenshotIsDisplayed() {
        testLastScreenshot.expect().displayed().is(true, "Screenshot is displayed.");
    }

    public LastScreenshotOverlay openLastScreenshot() {
        UiElement lastScreenshot = find(By.xpath("//lazy-image//img"));
        lastScreenshot.click();
        return createPage(LastScreenshotOverlay.class);
    }
}
