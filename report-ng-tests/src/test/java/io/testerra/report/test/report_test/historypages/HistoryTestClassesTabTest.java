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

import eu.tsystems.mms.tic.testframework.report.Status;
import eu.tsystems.mms.tic.testframework.report.model.steps.TestStep;
import io.testerra.report.test.AbstractReportTest;
import io.testerra.report.test.pages.ReportSidebarPageType;
import io.testerra.report.test.pages.report.historyPages.AbstractReportHistoryPage;
import io.testerra.report.test.pages.report.historyPages.ReportTestClassesTab;
import io.testerra.report.test.pages.report.sideBarPages.ReportDashBoardPage;
import org.apache.commons.collections4.CollectionUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class HistoryTestClassesTabTest extends AbstractReportTest {

    private static final String CLASS_NAME = "DynamicHistoryTest";

    private ReportTestClassesTab gotoTestClassesTab() {
        TestStep.begin("Navigate to dashboard page.");
        ReportDashBoardPage reportDashBoardPage = this.gotoDashBoardOnHistoryReport(WEB_DRIVER_MANAGER.getWebDriver());

        TestStep.begin("Navigate to test classes tab of history page.");
        AbstractReportHistoryPage historyPage = reportDashBoardPage.gotoToReportPage(ReportSidebarPageType.HISTORY, AbstractReportHistoryPage.class);
        return historyPage.navigateToTestClassesTab();
    }

    @Test
    public void testT01_classesHistoryChart() {
        ReportTestClassesTab reportTestClassesTab = gotoTestClassesTab();

        TestStep.begin("Check the unfiltered classes history.");
        Assert.assertTrue(reportTestClassesTab.getRowCount() > 1, "Multiple classes are listed");
        Assert.assertTrue(reportTestClassesTab.getRowNames().contains(CLASS_NAME), "Class is listed: " + CLASS_NAME);
        Assert.assertEquals(reportTestClassesTab.getRowNames().size(), reportTestClassesTab.getRowCount());
        Assert.assertEquals(reportTestClassesTab.getSelectedClassName(), "");
        Assert.assertEquals(reportTestClassesTab.getSelectedStatusName(), "");
    }

    @Test
    public void testT02_selectedClassHistoryChart() {
        ReportTestClassesTab reportTestClassesTab = gotoTestClassesTab();

        TestStep.begin("Select a class.");
        reportTestClassesTab = reportTestClassesTab.selectClassName(CLASS_NAME);

        TestStep.begin("Check the history of the selected class.");
        Assert.assertEquals(reportTestClassesTab.getSelectedClassName(), CLASS_NAME);
        Assert.assertTrue(reportTestClassesTab.getCardHeadline().contains(CLASS_NAME), "Headline contains class name");
        Assert.assertTrue(reportTestClassesTab.getRowCount() > 0, "Methods of the class are listed");
        Assert.assertFalse(reportTestClassesTab.getRowNames().contains(CLASS_NAME), "Rows are methods, not classes");
    }

    @Test
    public void testT03_filteredClassHistoryChart() {
        ReportTestClassesTab reportTestClassesTab = gotoTestClassesTab();
        int unfilteredCount = reportTestClassesTab.getRowCount();

        TestStep.begin("Select a status.");
        reportTestClassesTab = reportTestClassesTab.selectTestStatus(Status.FAILED);

        TestStep.begin("Check the filtered classes history.");
        Assert.assertFalse(reportTestClassesTab.getSelectedStatusName().isEmpty(), "Status filter is applied");
        Assert.assertEquals(reportTestClassesTab.getSelectedClassName(), "");
        Assert.assertTrue(reportTestClassesTab.getRowCount() > 0, "Classes with failed tests are listed");
        Assert.assertTrue(reportTestClassesTab.getRowCount() < unfilteredCount, "Fewer classes than unfiltered");
    }

    @Test
    public void testT04_filteredSelectedClassHistoryChart() {
        List<String> methodList = List.of(
                "test_alwaysFailed_removedLater",
                "test_highFlakiness",
                "test_highFlakiness_removedLater",
                "test_multipleFailureAspects",
                "test_passedToFailed");

        ReportTestClassesTab reportTestClassesTab = gotoTestClassesTab();

        TestStep.begin("Select a class and a status.");
        reportTestClassesTab = reportTestClassesTab.selectClassName(CLASS_NAME);
        int methodCount = reportTestClassesTab.getRowCount();
        reportTestClassesTab = reportTestClassesTab.selectTestStatus(Status.FAILED);

        TestStep.begin("Check the filtered history of the selected class.");
        Assert.assertEquals(reportTestClassesTab.getSelectedClassName(), CLASS_NAME);
        Assert.assertFalse(reportTestClassesTab.getSelectedStatusName().isEmpty(), "Status filter is applied");
        Assert.assertTrue(reportTestClassesTab.getCardHeadline().contains(CLASS_NAME), "Headline contains class name");
        Assert.assertTrue(reportTestClassesTab.getRowCount() > 0, "Failed methods are listed");
        Assert.assertTrue(reportTestClassesTab.getRowCount() <= methodCount, "Not more methods than unfiltered");
        Assert.assertTrue(CollectionUtils.isEqualCollection(methodList, reportTestClassesTab.getRowNames()), "Filtered method list is not as expected");
    }
}
