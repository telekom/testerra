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
import eu.tsystems.mms.tic.testframework.pageobjects.TestableUiElement;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

public class ReportBrowserInfoTab extends AbstractReportMethodPage {

    @Check
    private final UiElement sessionCards = tabPagesContent.find(By.xpath(".//*[@data-testid='browser-info-session']"));
    private final UiElement id = sessionCards.find(By.xpath(".//*[@data-testid='browser-info-session-id']"));

    public ReportBrowserInfoTab(WebDriver driver) {
        super(driver);
    }

    public TestableUiElement getSessionIdElement() {
        return id;
    }

    public void validateBrowser(String browser) {
        boolean browserAndUserAgentMatch = sessionCards.list().stream().anyMatch(session -> {
            String browserName = session.find(By.xpath(".//*[@data-testid='browser-info-browser']")).waitFor().text().getActual();
            String userAgent = session.find(By.xpath(".//*[@data-testid='browser-info-user-agent']")).waitFor().text().getActual();
            return browserName.contains(browser) && userAgent.contains(browser);
        });
        Assert.assertTrue(browserAndUserAgentMatch,
                String.format("A browser session should contain '%s' in both browser name and user agent", browser));
    }


}
