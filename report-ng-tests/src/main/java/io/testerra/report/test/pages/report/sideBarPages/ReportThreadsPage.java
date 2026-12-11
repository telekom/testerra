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
import eu.tsystems.mms.tic.testframework.pageobjects.PreparedLocator;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;
import io.testerra.report.test.pages.AbstractReportPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ReportThreadsPage extends AbstractReportPage {

    @Check
    private final UiElement methodInput = pageContent.find(By.xpath(".//*[@data-testid='threads-method-filter']//input"));
    @Check
    private final UiElement threadsChart = pageContent.find(By.xpath(".//*[@data-testid='threads-chart-card']//*[@data-testid='threads-chart']"));

    // The options list is rendered in a portal outside of the page content
    private final PreparedLocator methodOptionLocator = LOCATE.prepare("//li[@role='option' and starts-with(normalize-space(), '%s (')]");

    /**
     * Constructor for existing sessions.
     *
     * @param driver .
     */
    public ReportThreadsPage(WebDriver driver) {
        super(driver);
    }

    public ReportThreadsPage selectMethod(String method) {
        methodInput.click();
        methodInput.type(method);
        find(methodOptionLocator.with(method)).click();
        return createPage(ReportThreadsPage.class);
    }

    public void assertMethodHighlighted(String method) {
        threadsChart.expect().attribute("data-highlighted-methods").contains("\"" + method + "\"").is(true);
    }

    // Still used by not yet migrated ReportMethodPageTest (legacy report); remove with its migration
    public void assertTooltipShown(String method) {
        UiElement tooltipHeader = find(By.xpath("//echart[.//canvas]//div[@class='header']"));
        tooltipHeader.expect().text().contains(method).is(true);
    }
}
