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

package io.testerra.report.test.report_test.historypages;

import eu.tsystems.mms.tic.testframework.report.model.steps.TestStep;
import io.testerra.report.test.AbstractReportTest;
import io.testerra.report.test.pages.ReportSidebarPageType;
import io.testerra.report.test.pages.report.historyPages.AbstractReportHistoryPage;
import io.testerra.report.test.pages.report.historyPages.ReportRunComparisonTab;
import io.testerra.report.test.pages.report.historyPages.ReportTestClassesTab;
import io.testerra.report.test.pages.report.methodReport.ReportDetailsTab;
import io.testerra.report.test.pages.report.sideBarPages.ReportDashBoardPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HistoryRunComparisonTabTest extends AbstractReportTest {

    @Test
    public void testT01_checkHistoryIndex() {
        ReportRunComparisonTab reportRunComparisonTab = this.gotoRunComparisonTab();

        TestStep.begin("Check if the correct executions are displayed.");
        int selectedHistoryIndex = reportRunComparisonTab.getSelectedHistoryIndex();

        reportRunComparisonTab.assertSelectedRunStatistics("Execution index", String.valueOf(selectedHistoryIndex));
        reportRunComparisonTab.assertSelectedRunStatusColumnHeadline(selectedHistoryIndex);

        reportRunComparisonTab.assertLatestRunStatistics("Execution index", String.valueOf(selectedHistoryIndex + 1));
        reportRunComparisonTab.assertLatestRunStatusColumnHeadline(selectedHistoryIndex + 1);
    }

    @Test
    public void testT02_checkNavigationToMethodDetails() {
        ReportRunComparisonTab reportRunComparisonTab = this.gotoRunComparisonTab();

        TestStep.begin("Navigate to the method.");
        String methodName = "test_highFlakiness";
        ReportDetailsTab reportDetailsTab = reportRunComparisonTab.clickOnMethodInTable(methodName);
        reportDetailsTab.assertMethodNamesAreCorrect(methodName);
    }

    @Test(enabled = false, description = "Disabled: the React report renders the class name in the run comparison table as plain text, so there is no link to the Test classes history tab.")
    public void testT03_checkNavigationToClassHistory() {
        ReportRunComparisonTab reportRunComparisonTab = this.gotoRunComparisonTab();

        TestStep.begin("Navigate to the class.");
        String className = "DynamicHistoryTest";
        ReportTestClassesTab reportTestClassTab = reportRunComparisonTab.clickOnClassInTable(className);
        Assert.assertEquals(reportTestClassTab.getSelectedClassName(), className);
    }

    private ReportRunComparisonTab gotoRunComparisonTab() {
        TestStep.begin("Navigate to dashboard page.");
        ReportDashBoardPage reportDashBoardPage = this.gotoDashBoardOnHistoryReport(WEB_DRIVER_MANAGER.getWebDriver());

        TestStep.begin("Navigate to run comparison of the history page.");
        AbstractReportHistoryPage reportHistoryPage = reportDashBoardPage.gotoToReportPage(ReportSidebarPageType.HISTORY, AbstractReportHistoryPage.class);
        return reportHistoryPage.navigateToRunComparisonTab();
    }
}
