/*
 * Testerra
 *
 * (C) 2025, Tobias Adler, Deutsche Telekom MMS GmbH, Deutsche Telekom AG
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
 */

package io.testerra.report.test.pages.report.historyPages;

import eu.tsystems.mms.tic.testframework.pageobjects.Check;
import eu.tsystems.mms.tic.testframework.pageobjects.PreparedLocator;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;
import io.testerra.report.test.pages.report.methodReport.ReportDetailsTab;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReportRunComparisonTab extends AbstractReportHistoryPage {
    private static final Pattern RUN_INDEX_PATTERN = Pattern.compile("Run (\\d+) ");

    @Check
    private final UiElement runSelect = pageContent.find(By.xpath(".//*[@data-testid='run-comparison-select']"));
    @Check
    private final UiElement selectedRunCard = pageContent.find(cardboxLocator.with("run-compare-selected-run"));
    @Check
    private final UiElement latestRunCard = pageContent.find(cardboxLocator.with("run-compare-latest-run"));
    @Check
    private final UiElement methodsCard = pageContent.find(cardboxLocator.with("run-compare-methods"));

    private final PreparedLocator statisticsLocator = LOCATE.prepare(".//*[@data-testid='run-compare-stat' and @data-stat-name='%s']");
    private final PreparedLocator methodLinkLocator = LOCATE.prepare(".//*[@data-testid='run-compare-method-link' and normalize-space(.)='%s']");
    private final PreparedLocator classLinkLocator = LOCATE.prepare(".//a[contains(@href, 'class') and normalize-space(.)='%s']");

    /**
     * Constructor for existing sessions.
     *
     * @param driver .
     */
    public ReportRunComparisonTab(WebDriver driver) {
        super(driver);
    }

    public int getSelectedHistoryIndex() {
        final Matcher matcher = RUN_INDEX_PATTERN.matcher(runSelect.expect().text().getActual());
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    public void assertSelectedRunStatistics(String statisticsName, String value) {
        assertStatistics(selectedRunCard, statisticsName, value);
    }

    public void assertLatestRunStatistics(String statisticsName, String value) {
        assertStatistics(latestRunCard, statisticsName, value);
    }

    public void assertSelectedRunStatusColumnHeadline(int historyIndex) {
        assertStatusColumnHeadline("run-compare-selected-status-header", historyIndex);
    }

    public void assertLatestRunStatusColumnHeadline(int historyIndex) {
        assertStatusColumnHeadline("run-compare-latest-status-header", historyIndex);
    }

    public ReportDetailsTab clickOnMethodInTable(String methodName) {
        methodsCard.find(methodLinkLocator.with(methodName)).click();
        return createPage(ReportDetailsTab.class);
    }

    public ReportTestClassesTab clickOnClassInTable(String className) {
        methodsCard.find(classLinkLocator.with(className)).click();
        return createPage(ReportTestClassesTab.class);
    }

    private void assertStatistics(UiElement card, String statisticsName, String value) {
        card.find(statisticsLocator.with(statisticsName)).expect().text().contains(value).is(true,
                String.format("Statistics '%s' should contain '%s'.", statisticsName, value));
    }

    private void assertStatusColumnHeadline(String testId, int historyIndex) {
        methodsCard.find(By.xpath(String.format(".//*[@data-testid='%s']", testId)))
                .expect().text().is(String.format("Status (Run %d)", historyIndex), "Headline should contain correct history index!");
    }
}
