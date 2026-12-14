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

## Not yet adapted

| Test class | Migration status |
|---|---|
| `ReportHistoryTestRunTabTest` | ⏳ |
| `ReportHistoryRunDurationTabTest` | ⏳ |
| `ReportHistoryTestClassesTabTest` | ⏳ |
