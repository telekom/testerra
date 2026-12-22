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
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElementList;
import eu.tsystems.mms.tic.testframework.pageobjects.PreparedLocator;
import io.testerra.report.test.pages.report.methodReport.ReportMethodHistoryTab;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.stream.Collectors;

public class ReportTestRunTab extends AbstractReportHistoryPage {
    @Check
    private final UiElement testHistoryCard = pageContent.find(cardboxLocator.with("history-test-runs-chart"));
    @Check
    protected final UiElement historyStatisticsCard = pageContent.find(cardboxLocator.with("history-statistics"));
    @Check
    private final UiElement statusShareCard = pageContent.find(cardboxLocator.with("history-status-share"));
    @Check
    protected final UiElement topFlakyTestsCard = pageContent.find(cardboxLocator.with("history-top-flaky"));
    private final UiElementList<UiElement> topFlakyTests = topFlakyTestsCard.find(By.xpath(".//*[@data-testid='history-top-flaky-item']")).list();
    @Check
    protected final UiElement topFailingTestsCard = pageContent.find(cardboxLocator.with("history-top-failing"));
    private final UiElementList<UiElement> topFailingTests = topFailingTestsCard.find(By.xpath(".//*[@data-testid='history-top-failing-item']")).list();
    private final PreparedLocator statisticsLocator = LOCATE.prepare(".//*[@data-testid='history-stat' and @data-stat-name='%s']");

    /**
     * Constructor for existing sessions.
     *
     * @param driver .
     */
    public ReportTestRunTab(WebDriver driver) {
        super(driver);
    }

    public void assertHistoryChartMatchesScreenshot(double pixelDistance) {
        this.testHistoryCard.expect().screenshot().pixelDistance("test_history_chart").isLowerThan(pixelDistance);
    }

    public List<String> getOrderListOfTopFlakyTests() {
        return topFlakyTests.stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .collect(Collectors.toList());
    }

    public List<String> getOrderListOfTopFailingTests() {
        return topFailingTests.stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .collect(Collectors.toList());
    }

    public void checkStatistics(String statisticsName, String value) {
        historyStatisticsCard.find(statisticsLocator.with(statisticsName)).expect().text().contains(value).is(true);
    }

    public ReportMethodHistoryTab clickOnTopFlakyTest() {
        topFlakyTests.first().click();
        return createPage(ReportMethodHistoryTab.class);
    }
}
