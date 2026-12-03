# Overview of E2E tests in package `report_test.sidebarpages`

**Note:** In the repository, the package name is `report_test.sidebarpages` (not `sidebacpages`).

**Migration status icons:** ✅ = adapted to React report, ⏳ = not adapted yet.

## DashBoardPageTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_reportTestResult` | Verifies that the count per test status (including subtext) is shown correctly on the dashboard. | `GeneralReport` | ✅ |
| `testT02_showCorrectTestClassesWhenFilterTestResults` | Verifies that clicking a status filters and shows the expected test classes. | `GeneralReport` | ✅ |
| `testT03_showSelectedStatusInBreakdown` | Verifies that the selected status is reflected correctly in the breakdown section. | `GeneralReport` | ✅ |
| `testT04_reportDurationDisplayed` | Verifies presence and format of start time, end time, and duration. | `GeneralReport` | ✅ |
| `testT05_failureCorridorCorrectness` | Verifies values and bounds shown in the failure corridor section. | `GeneralReport` | ✅ |
| `testT06_topFailureAspectsMajorLink` | Verifies navigation via the “Major failure aspects” link and expected target content (FAILED present). | `GeneralReport` | ✅ |
| `testT07_topFailureAspectsMinorLink` | Verifies navigation via the “Minor failure aspects” link and expected target content (FAILED not present). | `GeneralReport` | ✅ |
| `testT08_topFailureAspectsOrderedList` | Verifies that top failure aspects order is consistent between dashboard and failure aspects page. | `GeneralReport` | ✅ |
| `testT13_historyChartLayout` | Verifies the history chart layout via screenshot comparison. | `HistoryReport` | ⏳ |

## ReportFailureAspectsPageTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_checkFailureAspectIndicesDescendingCorrectly` | Verifies that the rank column in failure aspects is sorted descending. | `GeneralReport` | ⏳ |
| `testT02_checkTypeFilter` | Verifies type filter behavior (Major/Minor/...) and correct table adjustment. | `GeneralReport` | ⏳ |
| `testT03_checkSearchFilter` | Verifies search filter behavior for the failure aspects column. | `GeneralReport` | ⏳ |
| `testT04_checkShowExpectedFailedButton` | Verifies the “show expected failed” toggle effect on number of listed entries. | `GeneralReport` | ⏳ |
| `testT05_checkStatesRedirectCorrectForFailureAspectsWithDifferentStates` | Verifies that status links per failure aspect navigate to the tests page with matching status. | `GeneralReport` | ⏳ |
| `testT06_checkNavigationWithFailureAspect` | Verifies that a failure aspect link navigates to tests with expected status set. | `GeneralReport` | ⏳ |
| `testT07_checkNavigationWithTestState` | Verifies that status links per failure aspect lead to correct method filtering. | `GeneralReport` | ⏳ |

## ReportLogsPageTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_checkLogLevelFilter` | Verifies log-level filtering and correct log entry output. | `GeneralReport` | ⏳ |
| `testT02_filterForWholeLogLines` *(disabled)* | Intended to verify full-line search filtering (currently disabled due to known filter issues). | `GeneralReport` | ⏳ |
| `testT03_filterForMethodContentBasic` | Basic search verification for highlighted matches (method, class, status) without scrolling. | `GeneralReport` | ⏳ |
| `testT04_filterForMethodContentWithLogLevelBasic` *(disabled)* | Combined log-level + search verification (disabled due to unstable “shaking” view). | `GeneralReport` | ⏳ |
| `testT05_filterForMethodContent` *(disabled)* | Extended search verification with scrolling (disabled due to flicker/stale elements). | `GeneralReport` | ⏳ |
| `testT06_filterForMethodContentWithLogLevel` *(disabled)* | Extended combined log-level + search + scrolling verification (disabled for same stability reasons). | `GeneralReport` | ⏳ |

## ReportPrintPreviewTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_openPreviewTest` | Verifies that “Print report” opens print preview and iframe title is correct. | `GeneralReport` | ⏳ |

## ReportTestsPageTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_filterForTestStates` | Verifies status filtering on tests page including correct table content and headline. | `GeneralReport` | ✅ |
| `testT02_filterForClasses` | Verifies class filtering for correct class entries and headline. | `GeneralReport` | ✅ |
| `testT03_SearchForTestMethods` | Verifies searching test methods, including matching results and headline text. | `GeneralReport` | ✅ |
| `testT04_SearchForFailureAspect` | Verifies failure-aspect searching (including config methods) with correct method matches. | `GeneralReport` | ✅ |
| `testT05_showConfigurationMethods` | Verifies “Show configuration methods” toggle for increased entry count and correct rendering. | `GeneralReport` | ✅ |

## ReportThreadsPageTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_checkSearchForMethodsSelectionWorksCorrectly` | Verifies method selection in threads report and tooltip display on hover. | `GeneralReport` | ⏳ |

## Report type conclusion

The package is primarily based on `GeneralReport` calls. There is **one exception**: `DashBoardPageTest.testT13_historyChartLayout`, which uses `gotoDashBoardOnHistoryReport(...)` and therefore tests `HistoryReport`.
