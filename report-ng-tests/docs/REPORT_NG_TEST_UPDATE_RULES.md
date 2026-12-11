# Report-NG E2E Test Update Rules (React Report)

These rules define how to create/update E2E tests in `report-ng-tests` while migrating from the legacy report UI to `report-ng/app-react`.

## Scope and baseline

1. Treat `DashBoardPageTest` and its updated page objects as the current baseline/pattern.
2. Keep changes focused on test adaptation for the new React report UI; avoid unrelated refactoring.
3. Use the existing **Page Object Model** consistently (no direct test-level locator logic when a page object method should own it).

## Locator strategy

1. Prefer `data-testid` selectors for stable element detection.
2. Add/consume semantic `data-testid` values in page objects (not in test methods) whenever legacy selectors are brittle.
3. Use text/CSS/XPath fallback selectors only when no reliable `data-testid` exists.
4. Keep selector naming explicit and feature-oriented to reduce coupling to layout/styling changes.
5. `data-testid` naming convention:
   - use a short descriptive word/phrase for the element purpose,
   - if multiple words are needed, separate them with `-` (kebab-case style),
   - usually define one `data-testid` for the card and add nested element `data-testid`s only where needed.
6. For dynamic locators in page objects, prefer `PreparedLocator` over building XPath strings via concatenation.

## Test design rules

1. Preserve original test intent (functional expectation) while adapting interactions to the new UI implementation.
2. Keep assertions behavior-oriented (visible state, filter result, navigation result), not implementation-oriented.
3. Prefer deterministic waits and page-object-level synchronization; avoid fragile timing assumptions.
4. Keep disabled tests explicitly documented with the exact technical reason.
5. If a currently disabled test might become feasible again during migration, explicitly ask whether it should be re-enabled, replaced, or kept disabled before changing its state.

## Report target and runtime

1. For current migration work, run against **GeneralReport** unless a test explicitly targets another report type.
2. Current local target: React report dev server at `http://localhost:5173/` (started via `npm run dev`).
3. If a test depends on non-GeneralReport data (e.g., history), make that dependency explicit in test naming and docs.

## Dashboard chart validation (ECharts constraints)

1. Do not rely on direct Selenium interaction/assertion against ECharts-rendered internals when those elements are not stable/accessible.
2. Prefer validating chart outcomes via dedicated data attributes exposed on stable wrapper elements.
3. Use current dashboard attribute-based checks as baseline:
   - **Class chart** (`test-classes-chart`): verify filtered class result via `data-visible-classes`.
   - **Status pie chart** (`test-run-pie-chart`): verify selected status state via `data-selected-statuses`.
4. If chart behavior needs to be testable and no stable attribute exists yet, add a semantic `data-*` attribute to the React component and consume it in the page object.

## Page object ownership

1. Encapsulate UI interactions in page objects under `io.testerra.report.test.pages...`.
2. Expose domain-level actions/assertions (e.g., `selectLogLevel`, `assertMethodColumnMatchesFilter`) instead of raw element operations.
3. Reuse shared helpers/utilities already used by the updated dashboard tests.
4. While touching existing page objects, perform a lightweight refactoring check:
   - reduce visibility (`public` → `private`) for methods not used outside the page object,
   - reduce method count by parameterizing equivalent behaviors where readability improves,
   - remove duplicated logic by merging and parameterizing helper methods.
5. Apply this refactoring cautiously: preserve test intent and stability; do not force full optimization, because these are test artifacts, not production application code.

## Page-object design baseline (observed from `DashBoardPageTest` flow)

1. Keep the existing inheritance model:
   - `ReportDashBoardPage` / `ReportFailureAspectsPage` → `AbstractReportPage` → `ReportSideBar` → framework `Page`.
2. Keep page readiness checks in page objects using `@Check` on stable root elements (cards, main areas, menu blocks).
3. Keep navigation through typed sidebar API:
   - `gotoToReportPage(ReportSidebarPageType, Class<T>)`
   - return the target page via `createPage(...)`.
4. Keep card-centric composition on dashboard pages:
   - root card lookup via `cardboxLocator` (`data-testid`-based card IDs),
   - nested element lookup from the card root.
5. After state-changing actions (click/filter/search/toggle), return a fresh page object instance (`createPage(CurrentPage.class)`) to reflect React re-rendering.
6. Keep typed, domain-level APIs in page objects:
   - use domain enums/objects in signatures (`Status`, `FailureAspectType`, `ReportSidebarPageType`),
   - keep tests free from locator details.
7. Prefer `UiElementList<UiElement>` (via `find(...).list()`) over `List<UiElement>` for element collections; avoid collecting elements manually row by row into a `ArrayList` when a single locator on the parent can return all of them.
8. Prefer scoped locators from parent elements (e.g., `row.find(.//...)`) over global XPath from nested contexts to avoid cross-row/cross-card collisions in React DOM updates.
9. Keep assertions close to the domain behavior already used by dashboard tests (status mapping, list ordering, visible chips/cards), and avoid asserting implementation-only details.

## Documentation and traceability

1. Update test docs whenever test behavior, scope, or report type assumptions change.
2. Keep one table-based overview per package and ensure every test class is represented.
3. Keep migration tracking status up to date in every test overview table:
   - use `✅` for adapted tests,
   - use `⏳` for not-yet-adapted tests,
   - update status immediately when a test is migrated or reworked.
4. Reference docs from here:
   - Existing sidebarpages overview: `docs/SIDEBARPAGES_TEST_OVERVIEW.md`
   - Methodpages overview: `docs/METHODPAGES_TEST_OVERVIEW.md`
   - Upcoming package-level test docs: `docs/*_TEST_OVERVIEW.md` *(to be added)*
   - Upcoming migration notes/changelog: `docs/REPORT_NG_MIGRATION_NOTES.md` *(to be added)*

## Definition of done for each updated test class

1. All migrated selectors are stable in React UI (preferably `data-testid` based).
2. Page object API remains readable and consistent with existing style.
3. Test objective is unchanged and still verifiable from assertions.
4. Class-level overview documentation is updated in the relevant test docs.
5. Validation runs via `TestReport.xml`, and all previously touched report tests must remain passing.
