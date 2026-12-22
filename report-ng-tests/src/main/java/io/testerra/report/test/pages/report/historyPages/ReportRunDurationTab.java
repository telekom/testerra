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
import io.testerra.report.test.pages.report.methodReport.ReportDetailsTab;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.stream.Collectors;

public class ReportRunDurationTab extends AbstractReportHistoryPage {
    @Check
    private final UiElement durationChartCard = pageContent.find(cardboxLocator.with("duration-chart"));
    @Check
    private final UiElement longestRunsCard = pageContent.find(cardboxLocator.with("duration-longest-runs"));
    private final UiElementList<UiElement> longestRuns = longestRunsCard.find(By.xpath(".//*[@data-testid='duration-longest-run']")).list();
    @Check
    private final UiElement longestMethodsCard = pageContent.find(cardboxLocator.with("duration-longest-methods"));
    private final UiElementList<UiElement> longestMethods = longestMethodsCard.find(By.xpath(".//*[@data-testid='duration-longest-method']")).list();

    /**
     * Constructor for existing sessions.
     *
     * @param driver .
     */
    public ReportRunDurationTab(WebDriver driver) {
        super(driver);
    }

    public List<String> getOrderListOfLongestRuns() {
        return longestRuns.stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .collect(Collectors.toList());
    }

    public List<String> getOrderListOfLongestTests() {
        return longestMethods.stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .collect(Collectors.toList());
    }

    public ReportDetailsTab clickOnLongestTest() {
        longestMethods.first().click();
        return createPage(ReportDetailsTab.class);
    }
}
