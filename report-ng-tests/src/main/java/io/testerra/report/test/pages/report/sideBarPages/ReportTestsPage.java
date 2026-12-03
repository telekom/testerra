/*
 * Testerra
 *
 * (C) 2022, Clemens Große, T-Systems Multimedia Solutions GmbH, Deutsche Telekom AG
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

package io.testerra.report.test.pages.report.sideBarPages;

import eu.tsystems.mms.tic.testframework.pageobjects.Check;
import eu.tsystems.mms.tic.testframework.pageobjects.PreparedLocator;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElement;
import eu.tsystems.mms.tic.testframework.pageobjects.UiElementList;
import eu.tsystems.mms.tic.testframework.report.Status;
import io.testerra.report.test.pages.AbstractReportPage;
import io.testerra.report.test.pages.report.methodReport.AbstractReportMethodPage;
import io.testerra.report.test.pages.report.methodReport.ReportDetailsTab;
import io.testerra.report.test.pages.report.methodReport.ReportStepsTab;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ReportTestsPage extends AbstractReportPage {

    @Check
    private final UiElement testStatusSelect = pageContent.find(By.xpath(".//*[@data-testid='tests-status-filter']//*[@role='combobox']"));
    @Check
    private final UiElement testClassSelect = pageContent.find(By.xpath(".//*[@data-testid='tests-class-filter']//*[@role='combobox']"));
    @Check
    private final UiElement testSearchInput = pageContent.find(By.xpath(".//*[@data-testid='tests-search-filter']//input[contains(@class,'MuiInputBase-input')]"));
    @Check
    private final UiElement configurationMethodsSwitch = pageContent.find(By.xpath(".//*[@data-testid='tests-configuration-switch']//span[contains(@class,'MuiSwitch-root')]"));
    @Check
    private final UiElement testsList = pageContent.find(By.xpath(".//*[@data-testid='tests-list']"));

    private final String tableRowsLocator = ".//*[@data-testid='tests-row']";
    private final UiElement tableRows = testsList.find(By.xpath(tableRowsLocator));
    private final PreparedLocator preparedMethodLinkLocator = LOCATE.prepare(".//a[@data-testid='tests-row-method-link' and normalize-space()='%s']");
    private final PreparedLocator tableColumnCellLocator = LOCATE.prepare(".//*[@data-testid='tests-row']//*[@data-testid='tests-row-%s']");

    public void checkPriorityMessagesPreviewForTest(String methodName, String[] priorityMessages) {
        Optional<UiElement> methodSegment = getColumnWithoutHead(TestsTableEntry.METHOD)
                .stream()
                .filter(i -> i.expect().text().getActual().contains(methodName))
                .findFirst();
        Assert.assertTrue(methodSegment.isPresent(), "Should find table-entry with corresponding method name");
        for (String message : priorityMessages) {
            UiElement priorityMessageElement = methodSegment.get().find(By.xpath(String.format("//*[text()='%s']", message)));
            priorityMessageElement.expect().displayed().is(true);
        }
    }

    public void assertTicketString(String methodName, String expectedTicketString) {
        Optional<UiElement> methodSegment = getColumnWithoutHead(TestsTableEntry.METHOD)
                .stream()
                .filter(i -> i.expect().text().getActual().contains(methodName))
                .findFirst();
        Assert.assertTrue(methodSegment.isPresent(), "Should find table-entry with corresponding method name");
        UiElement priorityMessageElement = methodSegment.get().find(By.xpath(String.format("//*[text()='%s']", expectedTicketString)));
        priorityMessageElement.expect().displayed().is(true);
    }

    public enum TestsTableEntry {
        STATUS("status", "tests-header-status"),
        INDEX("run-index", null),
        CLASS("class", "tests-header-class"),
        DURATION("start-time", null),
        METHOD("method", "tests-header-method");

        private final String id;
        private final String headerId;

        TestsTableEntry(final String id, final String headerId) {
            this.id = id;
            this.headerId = headerId;
        }

        public String id() {
            return this.id;
        }

        public String headerId() {
            return this.headerId;
        }
    }

    public ReportTestsPage(WebDriver driver) {
        super(driver);
    }

    public UiElementList<UiElement> getColumnWithoutHead(TestsTableEntry tableEntry) {
        return testsList.find(tableColumnCellLocator.with(tableEntry.id())).list();
    }

    private UiElement getHeaderRow(TestsTableEntry tableEntry) {
        if (tableEntry.headerId() == null) {
            throw new IllegalArgumentException("No header available for table entry: " + tableEntry);
        }
        return testsList.find(By.xpath(".//*[@data-testid='" + tableEntry.headerId() + "']"));
    }

    public void assertMethodColumnMatchesFilter(String filter) {
        getColumnWithoutHead(TestsTableEntry.METHOD)
                .forEach(uiElement -> uiElement.expect().text().contains(filter).is(true,
                        String.format("Every found method [%s] should contain: %s", uiElement.expect().text().getActual(), filter)));
    }

    public void assertMethodColumnContainsCorrectMethods(List<String> methodNames) {
        getColumnWithoutHead(TestsTableEntry.METHOD).forEach(uiElement -> {
            String methodFromTable = uiElement.find(By.tagName("a")).waitFor().text().getActual();
            Assert.assertTrue(methodNames.contains(methodFromTable), String.format("Testmethod %s should not shown with the given filter.", methodFromTable));
        });
    }

    public void assertClassColumnContainsCorrectClasses(String expectedClass) {
        getColumnWithoutHead(TestsTableEntry.CLASS)
                .forEach(uiElement -> uiElement.expect().text().is(expectedClass, String.format(
                        "Class-column should contain correct only entries with correct class! [%s]", expectedClass)));
    }

    public void assertClassColumnHeadlineContainsCorrectText() {
        int amountOfDifferentClasses = getColumnWithoutHead(TestsTableEntry.CLASS)
                .stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .collect(Collectors.toSet())
                .size();
        final UiElement headerRowClass = getHeaderRow(TestsTableEntry.CLASS);
        String tableHeadClassColumn = headerRowClass.expect().text().getActual();
        Assert.assertTrue(tableHeadClassColumn.startsWith("Class ("), "Headline should contain class counter.");
        Assert.assertTrue(parseCountFromHeader(tableHeadClassColumn) >= amountOfDifferentClasses,
                "Headline class counter should be equal or greater than currently rendered rows.");
    }

    public void assertStatusColumnHeadlineContainsCorrectText() {
        int amountOfDifferentStates = getColumnWithoutHead(TestsTableEntry.STATUS)
                .stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .collect(Collectors.toSet())
                .size();
        final UiElement headerRowStatus = getHeaderRow(TestsTableEntry.STATUS);
        String tableHeadClassColumn = headerRowStatus.expect().text().getActual();
        Assert.assertTrue(tableHeadClassColumn.startsWith("Status ("), "Headline should contain status counter.");
        Assert.assertTrue(parseCountFromHeader(tableHeadClassColumn) >= amountOfDifferentStates,
                "Headline status counter should be equal or greater than currently rendered rows.");
    }

    public void assertMethodeColumnHeadlineContainsCorrectText() {
        final UiElement headerRowMethod = getHeaderRow(TestsTableEntry.METHOD);
        String tableHeadClassColumn = headerRowMethod.expect().text().getActual();
        Assert.assertTrue(tableHeadClassColumn.startsWith("Method ("), "Headline should contain method counter.");
        Assert.assertTrue(parseCountFromHeader(tableHeadClassColumn) >= getAmountOfTableRows(),
                "Headline method counter should be equal or greater than currently rendered rows.");
    }

    public void assertTestMethodIndicDoesNotAppearTwice() {
        int amountOfDifferentIndices = getColumnWithoutHead(TestsTableEntry.INDEX)
                .stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .collect(Collectors.toSet())
                .size();
        Assert.assertEquals(amountOfDifferentIndices, tableRows.list().stream().count(), "Each row should contains a method with an different indices!");
    }

    public void assertCorrectTestStatus(Status status) {
        getColumnWithoutHead(TestsTableEntry.STATUS)
                .stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .forEach(i -> assertMethodStatusContainsText(status.title, i));
    }

    private void assertMethodStatusContainsText(String expectedText, String actual) {
        if (expectedText.equals("Passed")) {
            Assert.assertTrue(actual.equals(expectedText) || actual.equals("Repaired") || actual.equals("Recovered"),
                    "Test states 'Passed','Repaired' and 'Recovered' are accepted test states when state 'passed' is selected.");
        } else {
            Assert.assertEquals(actual, expectedText, "There should be only test methods with selected state displayed.");
        }
    }

    public void assertConfigurationMethodsAreDisplayed() {
        long amountOfDisplayedConfigurationMethods = getColumnWithoutHead(TestsTableEntry.METHOD)
                .stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .filter(i -> i.contains("Configuration"))
                .count();
        Assert.assertTrue(amountOfDisplayedConfigurationMethods > 0, "Configuration methods should be listed and contain the corresponding tag!");
    }

    public ReportDetailsTab navigateToDetailsTab(final String methodName, final Status status) {
        final String methodNameLinkLocator = tableRowsLocator
                .concat("[.//*[@data-testid='tests-row-status' and normalize-space()='" + status.title + "']]")
                .concat("//a[@data-testid='tests-row-method-link' and normalize-space()='" + methodName + "']");
        final UiElement methodNameLink = testsList.find(By.xpath(methodNameLinkLocator));
        methodNameLink.click();

        return createPage(ReportDetailsTab.class);
    }

    public <T extends AbstractReportMethodPage> T navigateToMethodDetails(final Class<T> reportPageClass, String methodName) {
        UiElement subElement = pageContent.find(this.preparedMethodLinkLocator.with(methodName));
        subElement.click();

        return createPage(reportPageClass);
    }

    public ReportStepsTab navigateToStepsTab(String methodName) {
        UiElement subElement = pageContent.find(this.preparedMethodLinkLocator.with(methodName));
        subElement.click();

        return createPage(ReportStepsTab.class);
    }

    public ReportDetailsTab navigateToDetailsTab(String methodName) {
        UiElement subElement = pageContent.find(this.preparedMethodLinkLocator.with(methodName));
        subElement.click();

        return createPage(ReportDetailsTab.class);
    }

    public ReportTestsPage clickConfigurationMethodsSwitch() {
        configurationMethodsSwitch.click();
        return createPage(ReportTestsPage.class);
    }

    public int getAmountOfTableRows() {
        return (int) tableRows.list().stream().count();
    }

    public ReportTestsPage search(String query) {
        testSearchInput.type(query);
        testSearchInput.sendKeys(Keys.ENTER);
        return createPage(ReportTestsPage.class);
    }

    public int getAmountOfEntries() {
        final UiElement headerRowMethod = getHeaderRow(TestsTableEntry.METHOD);
        return parseCountFromHeader(headerRowMethod.expect().text().getActual());
    }

    public void assertCorrectTestStates(List<Status> statusList) {
        List<String> statesAsStrings = getColumnWithoutHead(TestsTableEntry.STATUS)
                .stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .collect(Collectors.toList());

        for (Status status : statusList) {
            Assert.assertTrue(statesAsStrings.contains(status.title), "Status column should contain " + status.title + "!");
        }
    }

    public ReportTestsPage selectTestStatus(Status status) {
        return selectDropBoxElement(this.testStatusSelect, status.title, ReportTestsPage.class);
    }

    public ReportTestsPage selectClassName(String label) {
        return selectDropBoxElement(this.testClassSelect, label, ReportTestsPage.class);
    }

    private int parseCountFromHeader(String text) {
        String digits = text.replaceAll("\\D+", "");
        return Integer.parseInt(digits);
    }
}
