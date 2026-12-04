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
import eu.tsystems.mms.tic.testframework.pageobjects.UiElementList;
import eu.tsystems.mms.tic.testframework.report.Status;
import io.testerra.report.test.pages.AbstractReportPage;
import io.testerra.report.test.pages.utils.FailureAspectType;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ReportFailureAspectsPage extends AbstractReportPage {

    @Check
    private final UiElement typeSelect = pageContent.find(By.xpath(".//*[@data-testid = 'failure-type']//*[@role = 'combobox']"));

    @Check
    private final UiElement inputSearch = pageContent.find(By.xpath("//div[@data-testid = 'failure-text']//input"));

    @Check
    private final UiElement showExpectedFailsButton = pageContent.find(By.xpath("//span[@data-testid = 'failure-expected-switch']"));

    @Check
    private final UiElement failureAspectsTable = pageContent.find(By.xpath("//div[@data-testid = 'failure-aspects-list']"));
    private final PreparedLocator cell = LOCATE.prepare(".//div[@data-testid = '%s']");


    // failureAspect can contain apostrophes
    private final PreparedLocator subFailureAspectRow = LOCATE.prepare(".//div[@data-testid = 'row'][.//div[@data-testid = 'failure'][contains(.,\"%s\") and contains(., \"%s\")]]");
    private final PreparedLocator statusChip = LOCATE.prepare(".//div[@data-testid = 'status']//div[contains(@class, 'MuiChip-root')][substring-after(normalize-space(.), ' ') = '%s']");

    public enum FailureAspectsColumn {
        RANK("rank"),
        FAILURE_ASPECT("failure"),
        TYPE("type"),
        STATUS("status");

        private final String id;

        FailureAspectsColumn(final String id) {
            this.id = id;
        }

        public String id() {
            return this.id;
        }
    }

    /**
     * Constructor for existing sessions.
     *
     * @param driver .
     */
    public ReportFailureAspectsPage(WebDriver driver) {
        super(driver);
    }

    public ReportFailureAspectsPage search(String s) {
        inputSearch.clear();
        inputSearch.type(s);
        return createPage(ReportFailureAspectsPage.class);
    }

    public ReportFailureAspectsPage selectFailureAspect(FailureAspectType failureAspectType) {
        return selectDropBoxElement(this.typeSelect, failureAspectType.value(), ReportFailureAspectsPage.class);
    }

    public ReportFailureAspectsPage clickShowExpectedFailedButton() {
        showExpectedFailsButton.click();
        return createPage(ReportFailureAspectsPage.class);
    }

    public ReportTestsPage clickStateLink(String observedFailureAspect, Status expectedState) {
        final UiElement failureAspectInRow = searchAndFindFailureAspectRow(observedFailureAspect);

        final UiElement statusInRow = failureAspectInRow.find(statusChip.with(expectedState.title));
        statusInRow.click();
        return createPage(ReportTestsPage.class);
    }

    public int getAmountOfFailureAspects() {
        final String headerText = failureAspectsTable.find(By.xpath("./preceding-sibling::*[@role = 'row']//*[@role = 'columnheader'][starts-with(normalize-space(.), 'Failure Aspect')]"))
                .expect().text().getActual();
        return Integer.parseInt(headerText.replaceAll("\\D+", ""));
    }

    public ReportTestsPage clickFailureAspectLink(final String failureAspect) {
        final String[] splitFailure = splitFailureAspect(failureAspect);
        final UiElement failureAspectInRow = searchAndFindFailureAspectRow(failureAspect);

        UiElement link = failureAspectInRow.find(By.xpath(".//a[contains(., '" + splitFailure[0] + "')]"));
        link.click();

        return createPage(ReportTestsPage.class);
    }

    public void assertFailureAspectTypeIsFilteredCorrectly(FailureAspectType failureAspectType) {
        switch (failureAspectType) {
            case MAJOR:
                assertStatusColumnContainsFailedStates(true);
                break;
            case MINOR:
                assertStatusColumnContainsFailedStates(false);
                break;
            default:
                Assert.fail("Invalid method call! " + failureAspectType + " is not a failure aspect type!");
                break;
        }
    }

    private UiElementList<UiElement> getColumns(final FailureAspectsColumn entry) {
        return failureAspectsTable.find(this.cell.with(entry.id())).list();
    }

    /**
     * check existence of at least one failed state in each row, return as soon as the first row didn't have a failed state
     *
     * @return boolean
     */
    public boolean checkFailureStatusInRows(final Status status) {
        final UiElementList<UiElement> tableRows = this.getRows();
        return tableRows.stream()
                .allMatch(row -> row.find(By.xpath(".//div[@data-testid = 'status']"))
                        .waitFor()
                        .text()
                        .getActual()
                        .contains(status.title));
    }

    public List<String> getOrderListOfTopFailureAspects() {
        return getColumns(FailureAspectsColumn.FAILURE_ASPECT)
                .stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .collect(Collectors.toList());
    }

    public void assertRankColumnDescends() {
        final UiElementList<UiElement> columns = getColumns(FailureAspectsColumn.RANK);
        int expectedRankNumber = 1;

        for (UiElement column : columns) {
            Assert.assertEquals(Integer.parseInt(column.expect().text().getActual()), expectedRankNumber, "Rank column should descend and contain no duplicate!");
            expectedRankNumber++;
        }
    }

    public void assertFailureAspectsColumnContainsCorrectAspects(String filter) {
        getColumns(FailureAspectsColumn.FAILURE_ASPECT)
                .stream()
                .map(uiElement -> uiElement.expect().text().getActual())
                .map(String::toUpperCase)
                .forEach(i -> Assert.assertTrue(i.contains(filter.toUpperCase(Locale.ROOT)),
                        String.format("All listed aspects should match the given filter.[Actual: %s] [Expected: %s]", i, filter)));
    }

    private void assertStatusColumnContainsFailedStates(final boolean expected) {
        final boolean hasFailedStateInEachRow = hasFailedStateInEachRow();
        if (expected) {
            Assert.assertTrue(hasFailedStateInEachRow, "There should be failed states in every row!");
        } else {
            Assert.assertFalse(hasFailedStateInEachRow, "There should not be any failed states in a row!");
        }
    }

    private UiElementList<UiElement> getRows() {
        return this.failureAspectsTable.find(By.xpath(".//div[@data-testid = 'row']")).list();
    }

    private boolean hasFailedStateInEachRow() {
        for (final UiElement row : this.getRows()) {
            boolean statusContainsFailed = false;

            for (final UiElement statusColumn : row.find(By.xpath(".//div[@data-testid = 'status']//div[contains(@class, 'MuiChip-root')]")).list()) {
                final String foundStatusInTable = statusColumn.expect().text().getActual();
                if (!foundStatusInTable.contains(Status.FAILED_EXPECTED.title) && foundStatusInTable.contains(Status.FAILED.title)) {
                    statusContainsFailed = true;
                }
            }

            if (!statusContainsFailed) {
                return false;
            }
        }
        return true;
    }

    /**
     * The list is virtualized, so the row is only rendered reliably when the list is narrowed down by the search.
     */
    private UiElement searchAndFindFailureAspectRow(final String failureAspect) {
        final String[] splitFailure = splitFailureAspect(failureAspect);
        return search(splitFailure[1].trim()).findFailureAspectRow(splitFailure);
    }

    private UiElement findFailureAspectRow(final String[] splitFailure) {
        return failureAspectsTable.find(subFailureAspectRow.with(splitFailure[0], splitFailure[1]));
    }

    private String[] splitFailureAspect(final String failureAspect) {
        String[] splitFailure = failureAspect.split(":", 2);
        Assert.assertEquals(splitFailure.length, 2, "Failure aspect must contain error type and message separated by ':'.");
        return splitFailure;
    }
}
