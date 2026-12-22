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
import eu.tsystems.mms.tic.testframework.report.Status;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.Arrays;
import java.util.List;

public class ReportTestClassesTab extends AbstractReportHistoryPage {
    @Check
    private final UiElement testClassSelect = pageContent.find(By.xpath(".//*[@data-testid='classes-history-class-select']"));
    @Check
    private final UiElement testStatusSelect = pageContent.find(By.xpath(".//*[@data-testid='classes-history-status-select']"));
    @Check
    private final UiElement classesHistoryCard = pageContent.find(cardboxLocator.with("classes-history-card"));
    @Check
    private final UiElement cardHeadline = classesHistoryCard.find(By.xpath(".//*[@data-testid='classes-history-headline']"));
    @Check
    private final UiElement classesHistoryChart = classesHistoryCard.find(By.xpath(".//*[@data-testid='classes-history-chart']"));

    /**
     * Constructor for existing sessions.
     *
     * @param driver .
     */
    public ReportTestClassesTab(WebDriver driver) {
        super(driver);
    }

    public int getRowCount() {
        return Integer.parseInt(classesHistoryChart.expect().attribute("data-row-count").getActual());
    }

    public List<String> getRowNames() {
        String names = classesHistoryChart.expect().attribute("data-row-names").getActual();
        return names.isEmpty() ? List.of() : Arrays.asList(names.split("\\|"));
    }

    public String getSelectedClassName() {
        return classesHistoryChart.expect().attribute("data-selected-class").getActual();
    }

    public String getSelectedStatusName() {
        return classesHistoryChart.expect().attribute("data-selected-status").getActual();
    }

    public String getCardHeadline() {
        return cardHeadline.expect().text().getActual();
    }

    public ReportTestClassesTab selectClassName(String label) {
        return selectDropBoxElement(this.testClassSelect, label, ReportTestClassesTab.class);
    }

    public ReportTestClassesTab selectTestStatus(Status status) {
        return selectDropBoxElement(this.testStatusSelect, status.title, ReportTestClassesTab.class);
    }
}
