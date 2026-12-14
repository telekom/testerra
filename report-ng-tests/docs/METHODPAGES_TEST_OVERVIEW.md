# Overview of E2E tests in package `report_test.methodpages`

**Migration status:** ✅ = adapted to the React report; ⏳ = not yet adapted.
Only `GeneralReport` is currently available for migration validation. Extended and history report tests remain unchanged.

| Class | Test method | Objective | Report type | Status |
|---|---|---|---|---|
| `MethodDetailsTabTest` | `testT01_checkFailureAspectContainsCorrectStatus` | Check method status, failure-aspect header color, origin and stacktrace. | GeneralReport | ✅ |
| `MethodDetailsTabTest` | `testT02_passedTestsWithFailureAspectsContainOptionalAssert` | Check the origin of an optional assertion. | GeneralReport | ✅ |
| `MethodDetailsTabTest` | `testT03_failedTestsContainCorrespondingFailureAspect` | Check marked origin lines for failed tests. | GeneralReport | ✅ |
| `MethodDetailsTabTest` | `testT04_expectedFailedTestsContainCorrespondingFailureAspectAndFailsAnnotation` | Check marked origin lines and the `@Fails` annotation. | GeneralReport | ✅ |
| `MethodDetailsTabTest` | `testT05_skippedTestsContainCorrectFailureAspects` | Check skipped-test reasons and origin. | GeneralReport | ✅ |
| `MethodDetailsTabTest` | `testT06_failedTestWithHtmlInFailureAspect` | Check HTML is shown as text and appears in the stacktrace. | ExtendedReport | ⏳ |
| `MethodDetailsTabTest` | `testT07_failedTestInInnerClass` | Check the details of a failure in an inner class. | ExtendedReport | ⏳ |
| `MethodBrowserInfoTabTest` | `testT01_checkDisplayedBrowserInfoGotContent` | Check browser name and user agent content. | GeneralReport | ✅ |
| `ReportMethodHistoryTabTest` | `testT01_methodHistoryChartLayout` | Check method history chart layout (reference image regenerated from React UI). | HistoryReport | ✅ |
| `ReportMethodHistoryTabTest` | `testT02_failureAspectsChartLayout` | Check history failure-aspects chart layout (reference image regenerated from React UI). | HistoryReport | ✅ |
| `ReportMethodHistoryTabTest` | `testT03_statusShareChartLayout` | Check history status-share chart layout (reference image regenerated from React UI). | HistoryReport | ✅ |
| `ReportMethodHistoryTabTest` | `testT04_checkMethodHistoryStatistics` | Check method history statistics (total runs is 11 in React demo data). | HistoryReport | ✅ |
| `MethodPageTest` | `testT01_methodOverviewIsCorrectForStepsType` | Check method overview and thread highlighting for steps. | GeneralReport | ✅ |
| `MethodPageTest` | `testT01_methodOverviewIsCorrectForDetailsType` | Check method overview and thread highlighting for details. | GeneralReport | ✅ |
| `MethodPageTest` | `testT02_checkDurationFormat` | Check method duration format. | GeneralReport | ✅ |
| `MethodPageTest` | `testT03_checkScreenshot` | Check screenshots on failed methods. | ExtendedReport | ⏳ |
| `MethodPageTest` | `testT04_checkScreenshotManuallyCreated` | Check a manually created screenshot. | GeneralReport | ✅ |
| `MethodPageTest` | `testT05_checkScreenshotFailedTest` | Check a failed-test screenshot. | GeneralReport | ✅ |
| `MethodStepsTabTest` | `testT01_passedTestsWithoutFailureAspectsLinkToStepsTab` | Check steps for tests without failure aspects. | GeneralReport | ✅ |
| `MethodStepsTabTest` | `testT02_checkTestStepsContainFailureAspectMessage` | Check failure-aspect messages in steps. | GeneralReport | ✅ |
| `MethodStepsTabTest` | `testT03_assertCollectorsAreListedInTestSteps` | Check assertion collector entries in steps. | GeneralReport | ✅ |
| `MethodStepsTabTest` | `testT04_repairedTestsArePassedButContainFailsAnnotation` | Check the `@Fails` annotation for a repaired test. | GeneralReport | ✅ |
| `ReportVideoTabTest` | `testT01_checkDisplayedVideoGotContent` | Check video content. | ExtendedReport | ✅ |

`AbstractReportMethodPage` has React readiness checks and a React `@Fails` assertion;
its other legacy method-page interactions and the remaining tabs still require migration.
T06 and T07 of `MethodDetailsTabTest` remain enabled and depend on ExtendedReport data.
