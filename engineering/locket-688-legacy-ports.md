# Locket 688 legacy ports

The baseline is the archived original Locket Widget 2.6.2 build 688 split set selected by the owner. The previous public release, `v1.163.0-dev.40`, contains 49 Locket patches with 47 Recommended. The candidate contains 51 with 49 Recommended.

- Legacy #3 had a two-photo, inset and four-photo Studio layout in dev.40. The added Film Strip Poster makes a separate vertical design from two to four selected photos. Loading is bounded to one input bitmap at a time. Four sequential camera captures are out of scope for this port.
- Legacy #78 was a historical cross-share listing. Studio Share Sheet creates a JPEG through the Android document picker, finishes writing it, then offers the output URI with read permission to the system chooser. The user chooses the recipient and confirms in the target app. This feature does not modify the stock Locket share or posting flow.

Both controls are hidden unless the corresponding patch was selected and enabled. Both live switches default to off. The archive and source images are untouched by the poster renderer. The old timer work remains in the research worktree.

Reviewed Locket issues #374, #348, #329, #321, #278, #269, #297, #291 and #382. In particular, #321 and #278 concern stock uploading. This batch only edits and shares local copies and does not claim to fix either issue.

The [113-entry ledger](locket-688-legacy-113.csv) tracks the legacy mapping and the scope still missing per item. The local test suite adds feature selection, film-strip layout and URI-grant cases. CI, Morphe validation and device verification must be recorded for the exact candidate. At source preparation, all three remain NOT_RUN.

Release run `51499835812` failed in `PatchNameOriginalityTest.kt` on the portfolio's fixed Locket count. The earlier name collision assertions did not fail. The next revision updates that expected count to 51 and retains the collision checks.

## Monthly media archive

Legacy #71 had a working loop over fixed shared directories, but the month was only in the output filename. The new Locket Monthly Media ZIP patch independently selects a month and one explicit source directory. It prefers a valid date in the filename and otherwise uses the last-modified date in the device timezone. It shows the count before export, scans direct children only and never reads Locket's private database. It aborts if there are more than 5,000 rows, more than 120 matching items, an unreadable file or more than 1 GiB of payload. ZIP entries use numbered names and retain unchanged file bytes. A provider without document creation and rename support cannot finish the export. The candidate has 52 public Locket patches and 50 Recommended. Exact bundle and phone validation remain pending.
