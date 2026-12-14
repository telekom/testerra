# Overview of E2E tests in package `report_test.historypages`

**Migration status icons:** ✅ = adapted to React report, ⏳ = not adapted yet, ⛔ = adapted but disabled (reason documented).

All tests use `HistoryReport` (`gotoDashBoardOnHistoryReport(...)`).

## ReportHistoryRunComparisonTabTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_checkHistoryIndex` | Verifies that the selected run and the latest run (index + 1) are shown in the statistics cards and the table column headlines. | `HistoryReport` | ✅ |
| `testT02_checkNavigationToMethodDetails` | Verifies that clicking a method in the "Method status changes" table opens that method's details page. | `HistoryReport` | ✅ |
| `testT03_checkNavigationToClassHistory` | Verifies navigation from a class in the table to the Test classes history tab. | `HistoryReport` | ⛔ |

**Disabled:** `testT03` – the React report renders the class name in the run comparison table as plain text; there is no link to the Test classes history tab.

**Changed:** `testT02` was renamed from `..._checkNavigationToMethodHistory`: the React table links to `/method/{id}` (details tab), not to the method history tab.

## ReportHistoryRunDurationTabTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_checkLongestRuns` | Verifies that the longest run (Run 10) is listed first in "Longest runs". | `HistoryReport` | ✅ |
| `testT02_checkLongestTests` | Verifies the longest method is listed first and that clicking it opens the method details page (React links to `/method/{id}`, not the history tab). | `HistoryReport` | ✅ |

## ReportHistoryTestClassesTabTest

| Test method | Test objective | Report type | Migration status |
|---|---|---|---|
| `testT01_classesHistoryChartLayout` | Unfiltered classes history lists multiple classes incl. `DynamicHistoryTest`, no filter set. | `HistoryReport` | ✅ |
| `testT02_selectedClassHistoryChartLayout` | Selecting a class shows its methods and headline. | `HistoryReport` | ✅ |
| `testT03_filteredClassHistoryChartLayout` | Status filter "Failed" reduces the listed classes. | `HistoryReport` | ✅ |
| `testT04_filteredSelectedClassHistoryChartLayout` | Class + status filter shows only failed methods of the class. | `HistoryReport` | ✅ |

**Changed:** The legacy pixel-distance screenshot comparisons (reference images from the old UI) were replaced by assertions on `data-*` attributes of the `classes-history-chart` wrapper (`data-row-count`, `data-row-names`, `data-selected-class`, `data-selected-status`). ECharts internals are not asserted.

## Not yet adapted

| Test class | Migration status |
|---|---|
| `ReportHistoryTestRunTabTest` | ⏳ |
