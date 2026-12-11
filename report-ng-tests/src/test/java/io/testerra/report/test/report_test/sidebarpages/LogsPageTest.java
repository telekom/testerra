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

package io.testerra.report.test.report_test.sidebarpages;

import eu.tsystems.mms.tic.testframework.report.Status;
import eu.tsystems.mms.tic.testframework.report.model.steps.TestStep;

import org.testng.annotations.Test;

import io.testerra.report.test.AbstractReportTest;
import io.testerra.report.test.TestDataProvider;
import io.testerra.report.test.pages.ReportSidebarPageType;
import io.testerra.report.test.pages.report.sideBarPages.ReportDashBoardPage;
import io.testerra.report.test.pages.report.sideBarPages.ReportLogsPage;
import io.testerra.report.test.pages.utils.LogLevel;
import io.testerra.report.test.pages.utils.TestData;

public class LogsPageTest extends AbstractReportTest {

    @Test(dataProviderClass = TestDataProvider.class, dataProvider = "dataProviderForLogLevel")
    public void testT01_checkLogLevelFilter(LogLevel logLevel) {
        TestStep.begin("Navigate to dashboard page.");
        ReportDashBoardPage reportDashBoardPage = this.gotoDashBoardOnGeneralReport(WEB_DRIVER_MANAGER.getWebDriver());

        TestStep.begin("Navigate to logs page.");
        ReportLogsPage reportLogsPage = reportDashBoardPage.gotoToReportPage(ReportSidebarPageType.LOGS, ReportLogsPage.class);

        TestStep.begin("Check whether the logLevel-select works correctly");
        reportLogsPage = reportLogsPage.selectLogLevel(logLevel);
        reportLogsPage.assertLogReportContainsCorrectLogLevel(logLevel);
    }

    @Test
    public void testT02_filterForWholeLogLines() {
        final String wholeLogMessage = "Run Test GeneratePassedStatusInTesterraReportTest.test_Passed()";
        final String notExistingMessage = "this message does not exist in any log line";

        TestStep.begin("Navigate to dashboard page.");
        ReportDashBoardPage reportDashBoardPage = this.gotoDashBoardOnGeneralReport(WEB_DRIVER_MANAGER.getWebDriver());

        TestStep.begin("Navigate to logs page.");
        ReportLogsPage reportLogsPage = reportDashBoardPage.gotoToReportPage(ReportSidebarPageType.LOGS, ReportLogsPage.class);

        TestStep.begin("Check search for a whole log message including spaces and brackets");
        reportLogsPage = reportLogsPage.search(wholeLogMessage);
        reportLogsPage.assertSearchHasMatches();
        reportLogsPage.assertMarkedLogLinesContainText(wholeLogMessage);

        TestStep.begin("Check search for a not existing log message");
        reportLogsPage = reportLogsPage.search(notExistingMessage);
        reportLogsPage.assertSearchHasNoMatches();
    }

    @Test
    public void testT03_filterForMethodContentBasic() {
        final String methodName = "test_Passed";
        final String methodClass = "GeneratePassedStatusInTesterraReportTest";
        final Status methodStatus = Status.PASSED;

        TestStep.begin("Navigate to dashboard page.");
        ReportDashBoardPage reportDashBoardPage = this.gotoDashBoardOnGeneralReport(WEB_DRIVER_MANAGER.getWebDriver());

        TestStep.begin("Navigate to logs page.");
        ReportLogsPage reportLogsPage = reportDashBoardPage.gotoToReportPage(ReportSidebarPageType.LOGS, ReportLogsPage.class);

        TestStep.begin("Check method name is contained in log report");
        reportLogsPage = reportLogsPage.search(methodName);
        reportLogsPage.assertSearchHasMatches();
        reportLogsPage.assertMarkedLogLinesContainText(methodName);

        TestStep.begin("Check method class is contained in log report");
        reportLogsPage = reportLogsPage.search(methodClass);
        reportLogsPage.assertSearchHasMatches();
        reportLogsPage.assertMarkedLogLinesContainText(methodClass);

        TestStep.begin("Check method status is contained in log report");
        reportLogsPage = reportLogsPage.search(methodStatus.title);
        reportLogsPage.assertSearchHasMatches();
        reportLogsPage.assertMarkedLogLinesContainText(methodStatus.title);
    }

    @Test
    public void testT04_filterForMethodContentWithLogLevelBasic() {
        final String methodName = "test_AssertCollector";
        final String methodClass = "GenerateFailedStatusInTesterraReportTest";
        final Status methodStatus = Status.FAILED;

        TestStep.begin("Navigate to dashboard page.");
        ReportDashBoardPage reportDashBoardPage = this.gotoDashBoardOnGeneralReport(WEB_DRIVER_MANAGER.getWebDriver());

        TestStep.begin("Navigate to logs page.");
        ReportLogsPage reportLogsPage = reportDashBoardPage.gotoToReportPage(ReportSidebarPageType.LOGS, ReportLogsPage.class);

        for (final LogLevel logLevel : LogLevel.values()) {
            TestStep.begin("Check whether the logLevel-select works correctly: " + logLevel);
            reportLogsPage = reportLogsPage.selectLogLevel(logLevel);
            reportLogsPage.assertLogReportContainsCorrectLogLevel(logLevel);

            TestStep.begin("Check method name highlighting for logLevel " + logLevel);
            reportLogsPage = reportLogsPage.search(methodName);
            reportLogsPage.assertMarkedLogLinesContainText(methodName);

            TestStep.begin("Check method class highlighting for logLevel " + logLevel);
            reportLogsPage = reportLogsPage.search(methodClass);
            reportLogsPage.assertMarkedLogLinesContainText(methodClass);

            TestStep.begin("Check method status highlighting for logLevel " + logLevel);
            reportLogsPage = reportLogsPage.search(methodStatus.title);
            reportLogsPage.assertMarkedLogLinesContainText(methodStatus.title);
        }
    }

    @Test(dataProviderClass = TestDataProvider.class, dataProvider = "dataProviderForPreTestMethods_Classes_States")
    public void testT05_filterForMethodContent(TestData data) {
        String methodName = data.getMethod();
        String methodClass = data.getMethodClass();
        Status methodStatus = data.getStatus1();

        TestStep.begin("Navigate to dashboard page.");
        ReportDashBoardPage reportDashBoardPage = this.gotoDashBoardOnGeneralReport(WEB_DRIVER_MANAGER.getWebDriver());

        TestStep.begin("Navigate to logs page.");
        ReportLogsPage reportLogsPage = reportDashBoardPage.gotoToReportPage(ReportSidebarPageType.LOGS, ReportLogsPage.class);

        TestStep.begin("Check method name is contained in log report");
        reportLogsPage = reportLogsPage.search(methodName);
        reportLogsPage.assertSearchHasMatches();
        reportLogsPage.assertMarkedLogLinesContainText(methodName);

        TestStep.begin("Check method class is contained in log report");
        reportLogsPage = reportLogsPage.search(methodClass);
        reportLogsPage.assertSearchHasMatches();
        reportLogsPage.assertMarkedLogLinesContainText(methodClass);

        TestStep.begin("Check method status highlighting");
        reportLogsPage = reportLogsPage.search(methodStatus.title);
        reportLogsPage.assertMarkedLogLinesContainText(methodStatus.title);
    }

    @Test(dataProviderClass = TestDataProvider.class, dataProvider = "dataProviderForPreTestMethods_Classes_States")
    public void testT06_filterForMethodContentWithLogLevel(TestData data) {
        String methodName = data.getMethod();
        String methodClass = data.getMethodClass();
        Status methodStatus = data.getStatus1();

        TestStep.begin("Navigate to dashboard page.");
        ReportDashBoardPage reportDashBoardPage = this.gotoDashBoardOnGeneralReport(WEB_DRIVER_MANAGER.getWebDriver());

        TestStep.begin("Navigate to logs page.");
        ReportLogsPage reportLogsPage = reportDashBoardPage.gotoToReportPage(ReportSidebarPageType.LOGS, ReportLogsPage.class);

        for (LogLevel logLevel : LogLevel.values()) {
            TestStep.begin("Check whether the logLevel-select works correctly: " + logLevel);
            reportLogsPage = reportLogsPage.selectLogLevel(logLevel);
            reportLogsPage.assertLogReportContainsCorrectLogLevel(logLevel);

            TestStep.begin("Check method name highlighting for logLevel " + logLevel);
            reportLogsPage = reportLogsPage.search(methodName);
            reportLogsPage.assertMarkedLogLinesContainText(methodName);

            TestStep.begin("Check method class highlighting for logLevel " + logLevel);
            reportLogsPage = reportLogsPage.search(methodClass);
            reportLogsPage.assertMarkedLogLinesContainText(methodClass);

            TestStep.begin("Check method status highlighting for logLevel " + logLevel);
            reportLogsPage = reportLogsPage.search(methodStatus.title);
            reportLogsPage.assertMarkedLogLinesContainText(methodStatus.title);
        }
    }

}
