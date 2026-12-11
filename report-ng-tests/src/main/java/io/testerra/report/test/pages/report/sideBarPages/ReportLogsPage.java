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

package io.testerra.report.test.pages.report.sideBarPages;

import eu.tsystems.mms.tic.testframework.pageobjects.Check;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElementList;

import io.testerra.report.test.pages.AbstractReportPage;
import io.testerra.report.test.pages.utils.LogLevel;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

public class ReportLogsPage extends AbstractReportPage {

    @Check
    private final UiElement testLogLevelSelect = pageContent.find(By.xpath(".//*[@data-testid='logs-level-filter']//*[@role='combobox']"));

    @Check
    private final UiElement testSearchbarInput = pageContent.find(By.xpath(".//*[@data-testid='logs-search-filter']//input"));

    // always rendered (also when no log matches the filter), the virtualized list inside only renders visible rows
    @Check
    private final UiElement testLogConsole = pageContent.find(By.xpath(".//*[@data-testid='logs-console']"));

    private final UiElement searchInfo = pageContent.find(By.xpath(".//*[@data-testid='logs-search-info']"));

    /**
     * Constructor for existing sessions.
     *
     * @param driver .
     */
    public ReportLogsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * The log console is virtualized, so only the visible rows are checked against the level.
     * The total amount of filtered logs is taken from the console wrapper.
     */
    public void assertLogReportContainsCorrectLogLevel(LogLevel logLevel) {
        Assert.assertTrue(getVisibleLogCount() > 0, "Log report should contain log statements for logLevel: " + logLevel.getTitle());

        final UiElementList<UiElement> logLines = testLogConsole.find(By.xpath(".//*[@data-testid='log-line']")).list();
        Assert.assertTrue(logLines.size() > 0, "Log report should render log lines for logLevel: " + logLevel.getTitle());
        logLines.forEach(logLine -> logLine.expect().attribute("data-log-level").is(logLevel.getTitle(),
                "Log report should contain only log statements with selected logLevel: " + logLevel.getTitle()));
    }

    /**
     * Checks that every rendered highlight corresponds to the current search term.
     * This is also fulfilled when nothing matches; use {@link #assertSearchHasMatches()} to require a match.
     */
    public void assertMarkedLogLinesContainText(String expectedText) {
        final UiElementList<UiElement> marks = testLogConsole.find(By.xpath(".//*[@data-testid='log-line']//mark")).list();
        marks.forEach(mark -> Assert.assertTrue(
                mark.waitFor().text().getActual().toLowerCase().contains(expectedText.trim().toLowerCase()),
                String.format("Highlighted parts should correspond to the current search.\n[Search: %s]", expectedText)));
    }

    public void assertSearchHasMatches() {
        Assert.assertTrue(getSearchMatchCount() > 0, "Search should find at least one log message.");
        Assert.assertTrue(testLogConsole.find(By.xpath(".//*[@data-testid='log-line']//mark")).list().size() > 0,
                "Search matches should be highlighted in the log lines.");
    }

    public void assertSearchHasNoMatches() {
        Assert.assertEquals(getSearchMatchCount(), 0, "Search should not find any log message.");
    }

    public ReportLogsPage search(String s) {
        // clear() does not notify the controlled React input, so the text is removed via keyboard
        testSearchbarInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        testSearchbarInput.type(s.trim());
        return createPage(ReportLogsPage.class);
    }

    private int getVisibleLogCount() {
        return Integer.parseInt(testLogConsole.waitFor().attribute("data-visible-log-count").getActual());
    }

    private int getSearchMatchCount() {
        return Integer.parseInt(searchInfo.waitFor().attribute("data-match-count").getActual());
    }

    public ReportLogsPage selectLogLevel(LogLevel logLevel) {
        return selectDropBoxElement(this.testLogLevelSelect, logLevel.getTitle(), ReportLogsPage.class);
    }
}
