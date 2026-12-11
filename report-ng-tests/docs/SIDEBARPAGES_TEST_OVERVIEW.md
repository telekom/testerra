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
| `testT09_historyChartLayout` | Verifies the history chart layout via screenshot comparison. | `HistoryReport` | ✅ |

## FailureAspectsPageTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_checkFailureAspectIndicesDescendingCorrectly` | Verifies that the rank column in failure aspects is sorted descending. | `GeneralReport` | ✅ |
| `testT02_checkTypeFilter` | Verifies type filter behavior (Major/Minor/...) and correct table adjustment. | `GeneralReport` | ✅ |
| `testT03_checkSearchFilter` | Verifies search filter behavior for the failure aspects column. | `GeneralReport` | ✅ |
| `testT04_checkShowExpectedFailedButton` | Verifies the “show expected failed” toggle effect on number of listed entries. | `GeneralReport` | ✅ |
| `testT05_checkStatesRedirectCorrectForFailureAspectsWithDifferentStates` | Verifies that status links per failure aspect navigate to the tests page with matching status. | `GeneralReport` | ✅ |
| `testT06_checkNavigationWithFailureAspect` | Verifies that a failure aspect link navigates to tests with expected status set. | `GeneralReport` | ✅ |
| `testT07_checkNavigationWithTestState` | Verifies that status links per failure aspect lead to correct method filtering. | `GeneralReport` | ✅ |

## ReportLogsPageTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_checkLogLevelFilter` | Verifies log-level filtering: every rendered log line carries the selected level (`data-log-level`) and logs are available. | `GeneralReport` | ✅ |
| `testT02_filterForWholeLogLines` | Verifies searching for a whole log message (spaces, brackets) finds and highlights it, and that an unknown message yields no matches. | `GeneralReport` | ✅ |
| `testT03_filterForMethodContentBasic` | Search for method name, class and status finds matches and highlights only the searched text. | `GeneralReport` | ✅ |
| `testT04_filterForMethodContentWithLogLevelBasic` | Combined log-level filter + search (name, class, status): level stays correct, highlights match the search. | `GeneralReport` | ✅ |
| `testT05_filterForMethodContent` | Data-driven search for method name/class (must match) and status (highlight consistency only; not every status title appears in the logs). | `GeneralReport` | ✅ |
| `testT06_filterForMethodContentWithLogLevel` | Data-driven combined log-level + search verification, highlight consistency per level. | `GeneralReport` | ✅ |

## ReportPrintPreviewTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_openPreviewTest` | Verifies that “Print report” opens the print preview dialog and its title is correct. | `GeneralReport` | ✅ |

## TestsPageTest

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
| `testT01_checkSearchForMethodsSelectionWorksCorrectly` | Verifies that selecting a method in the threads method filter highlights it in the thread chart (checked via `data-highlighted-methods`). | `GeneralReport` | ✅ |

## Report type conclusion

The package is primarily based on `GeneralReport` calls. There is **one exception**: `DashBoardPageTest.testT13_historyChartLayout`, which uses `gotoDashBoardOnHistoryReport(...)` and therefore tests `HistoryReport`.
