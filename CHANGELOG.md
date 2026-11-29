# Changelog

All notable changes to ViNotes are documented in this file.

## [1.1.1] — 2026-11-29

Bug-fix release merging PRs #39–#42.

### Fixed

- **#35** — Saving an out-of-range year in Add/Edit wine no longer dismisses the sheet while leaving a full-screen scrim blocking touches; Year field accepts digits only (#39).
- **#37** — Dashboard loading spinner no longer sticks on Dark theme cold start (#40).
- **#36** — Catalogue rosé wines incorrectly stored as RED after 1.0.x upgrade are repaired on catalogue import (#41).
- **#38** — Wine detail rating shows a single star; Hungarian Stats **Újra innám (%)**, shortened heatmap weekday header labels, and **Schiller** colour chip spelling (#42).

## [1.1.0] — 2026-11-26

Bug-fix and polish release merging PRs #24–#31.

### Fixed

- **#10** — Prevent accidental dismissal of add/edit wine and filter bottom sheets when the form has unsaved changes (#27).
- **#17** — Catalogue re-import no longer deletes tastings or overwrites user-edited wine fields (#24).
- **#18** — Wine colour filter chips wrap on narrow screens instead of being clipped (#28).
- **#19** — Accept `ROSÉ` and accent-insensitive catalogue colour values on file and web import (#25).
- **#20** — Dashboard loading spinner clears after “Delete all data” (#26).
- **#21** — Declare location hardware optional via `uses-feature` for correct Play Store filtering (#29).
- **#22** — Hungarian Stats strings, localized period chips and heatmap weekdays, and assorted UX fixes (#30).
- **#23** — Rating arc slider no longer jumps to 100 when dragging below the left end (#31).