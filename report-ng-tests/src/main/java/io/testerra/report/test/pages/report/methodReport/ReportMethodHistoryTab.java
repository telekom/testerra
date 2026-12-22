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

package io.testerra.report.test.pages.report.methodReport;

import eu.tsystems.mms.tic.testframework.pageobjects.Check;
import eu.tsystems.mms.tic.testframework.pageobjects.PreparedLocator;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;
import org.openqa.selenium.WebDriver;

public class ReportMethodHistoryTab extends AbstractReportMethodPage {
    @Check
    protected final UiElement methodHistoryChart = pageContent.find(cardboxLocator.with("method-history-chart"));
    @Check
    protected final UiElement statusShareChart = pageContent.find(cardboxLocator.with("method-status-share"));
    @Check
    protected final UiElement historyStatisticsCard = pageContent.find(cardboxLocator.with("method-history-statistics"));
    @Check
    protected final UiElement failureAspectsChart = pageContent.find(cardboxLocator.with("method-history-failure-aspects"));

    private final PreparedLocator statisticsLocator = LOCATE.prepare(".//*[@data-testid='history-stat' and @data-stat-name='%s']");

    public ReportMethodHistoryTab(WebDriver driver) {
        super(driver);
    }

    public void assertMethodHistoryChartMatchesScreenshot(double pixelDistance) {
        this.methodHistoryChart.expect().screenshot().pixelDistance("method_history_chart").isLowerThan(pixelDistance);
    }

    public void assertStatusShareChartMatchesScreenshot(double pixelDistance) {
        failureAspectsChart.scrollIntoView();
        this.statusShareChart.expect().screenshot().pixelDistance("status_share_chart").isLowerThan(pixelDistance);
    }

    public void assertFailureAspectsChartMatchesScreenshot(double pixelDistance) {
        failureAspectsChart.scrollIntoView();
        this.failureAspectsChart.expect().screenshot().pixelDistance("failure_aspects_chart").isLowerThan(pixelDistance);
    }

    public void checkStatistics(String statisticsName, String value) {
        historyStatisticsCard.find(statisticsLocator.with(statisticsName)).expect().text().contains(value).is(true);
    }
}
