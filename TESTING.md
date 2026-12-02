# Testing NaIgre

## Release candidate 26.12.0 — 2026-12-02

- Build 68 passed all 58 JVM tests and 138 connected tests on a Galaxy Tab S6
  (SM-T860, Android 12). Debug and release lint each reported 0 errors and
  13 existing warnings.
- Checked Mocha and Latte in the library, search overlay, Markdown reader,
  color dialog and rendered PDF search hits. The tests cover exact book fills,
  dot outlines, text contrast, active-tab underlines, Markdown link styling,
  legacy Olive, custom RGB round trips and tab gestures.
- Imported one Markdown file through Android’s picker, then its folder. The
  original kept Blue and the other seven received the remaining presets in
  order. The debug install displayed both launcher icon colors in Android App
  info. The reader kept its saved Light theme with Android in dark mode.
- Verified the signed APK checksum, matching 26.10.4 signing certificate,
  public package identity, native library alignment, bundled English/Russian
  quickstarts and Catppuccin license. Inspected the packaged Android 13+
  monochrome resources for both launcher shapes. The tablet runs Android 12.
- Local candidate and bilingual notes are in `build/public-release/26.12.0/`.
  Its provenance records uncommitted changes based on `4a069bd`.

## Release candidate 26.10.4 — 2026-10-31

- Version 26.10.4, build code 67, includes the direct tab/reference gestures and
  removal of the action menus and Close others. English/Russian help describes
  immediate selection, hold-to-move/promote and double-tap-to-return.
- preparePublicRelease passed: 58 JVM checks, release lint (0 errors, 13 existing
  warnings), signed APK build, signer/public identity/version/label checks,
  non-debuggable verification and ZIP/native-library packaging alignment checks.
  The signer matches 26.10.3, and the APK checksum was verified.
- The same gesture/navigation code passed 38 tablet checks immediately before
  the version bump, as recorded below. Only release metadata/documentation
  changed afterward; those interaction checks were not repeated for the bump.
- Candidate APK, checksum, draft release notes, license materials and provenance
  are under build/public-release/26.10.4/. The candidate includes uncommitted
  changes based on 0b8bc06; commit and rebuild before tagging/publishing.

## Tab and reference gestures — 2026-10-31 (26.10.4)

- Tab selection runs on the first tap's release without waiting for double-tap
  confirmation. A second tap on the same session returns to its original page,
  section or PDF bookmark destination. Recognizers use session identity and
  screen coordinates across view rebuilds; touch selection preserves the strip's
  scroll offset, including later metadata refreshes.
- Holding a tab moves/swaps it into the reference pane. Holding a document
  reference title, page counter or indicator background makes it a regular tab.
  Double-tapping the reference title returns to its origin. The page counter
  retains its page picker, and × remains a separate close control. The last-tab
  swap rule is retained and refreshed when references open/close. Search-result
  titles have no transfer/return gestures; Edit and × remain available.
- Removed both action menus and Close others. Drags, cancellation and holds
  consume their releases; quick taps on different sessions remain selections.
  Intervening taps on other controls also break double-tap recognition.
  Accessibility exposes named move/promote and return-to-start actions.
- Verification: 58 JVM checks and 38 tablet checks passed on Samsung SM-T860 /
  Android 12, including six gesture-handler checks and the complete navigation
  fixture. Coverage includes immediate first taps, rebuilt views, mutable/equal
  session identities, native hold timing, scrolling/cancellation, accessibility,
  direct moves/swaps, reference double taps, page-picker/close controls, last-tab
  guards and retained reading state. The earlier page-picker interaction checks
  also passed on-device. Updated English/Russian help and README describe the
  direct gestures. Debug build and lint passed (0 errors, 13 existing warnings).

## Release candidate 26.10.3 — 2026-10-22

- Version 26.10.3, build code 66, retains the public application ID and signing
  certificate used by 26.10.2. Includes numbered page-jump tabs, compact Russian
  page labels and consistent dialog action-button spacing.
- preparePublicRelease passed: 58 JVM checks, release lint (0 errors, 13 existing
  warnings), signed APK build, signer/public identity/version/label checks,
  non-debuggable verification and ZIP/native-library packaging alignment checks.
  The resolved runtime dependency versions match NOTICE. APK checksum verified.
- Device checks were omitted at the user's request. The four new page-picker
  interaction checks remain unexecuted; their previous compilation passed.
- Candidate files, checksum, draft release notes and provenance are under
  build/public-release/26.10.3/. The candidate includes uncommitted changes based
  on f129794; commit and rebuild before tagging/publishing the release.

## Page-picker tabs — 2026-10-19 (26.10.3)

- Confirming a main-pane page number creates and activates a distinct tab in the
  same PDF or image album, including for the current or an already-open page.
  The previous session retains its location and viewport. The title is generated
  from the requested page (Page N / стр. N), without nearby bookmark inference;
  it stays fixed when browsing, returning to its starting page, and restoring tabs.
- Reference page-number jumps keep the same reference session, title and origin,
  update only its current page, and leave regular tabs alone. Main-pane jumps
  also retain an existing document reference. Cancelled/invalid requests do not
  change sessions. The existing physical, 1-based page numbering is retained.
- Added four interaction checks to WikiLinkNavigationTest for spread zoom/state,
  a nearby bookmark, title/start persistence, reference isolation, image albums,
  repeated/same-page requests and cancellation/range validation. The existing
  Russian resource assertion now expects стр. 42.
- Verification: 58 JVM checks passed; debug build, lint and interaction-test
  compilation passed (0 lint errors, 13 existing warnings). Device checks are
  recorded above under the 2026-10-31 gesture verification; the four page-picker
  interaction checks subsequently passed on-device.

## Dialog action spacing — 2026-10-15 (26.10.3)

- Both themes use NaigreDialogButton for standard dialog actions. Its background
  wraps the existing button background with 10 dp top/bottom insets. Together
  with the framework row's 4 dp padding, the visible gap is about 14 dp, matching
  the 12 dp horizontal row padding plus the existing 2 dp background inset.
- The 64 dp minimum button height includes both insets, preserving the existing
  44 dp visible button and increasing its touch area. Keeping the spacing inside
  the measured button ensures it remains part of the action row's reserved height
  when message content scrolls. Button labels can still grow with larger text.
- Verification: two existing tablet checks passed on Samsung SM-T860 / Android
  12. They cover custom-color dialogs in English/Russian, both themes and font
  scales 1/1.3, plus Russian layout choices and a forget confirmation. Native
  previews were reviewed; Diagnostics was also checked manually with a synthetic
  PDF and both Annotations/Close actions in the disposable verification app.
- Debug build and lint passed (0 errors, 13 existing warnings). The first UI run
  failed while the tablet was asleep; checks passed after waking it. The public
  and debug reader apps were untouched. Previews are in additional test output,
  including dialog-action-spacing-diagnostics.png for the manual PDF check.

## Search history row styling — 2026-10-14 (unreleased)

- Recent searches use 40% and recently closed tabs use 60% of the column space
  after the divider and its spacing, at every width and font scale. Rows stay
  aligned and More history/Less history remains centered across the full overlay.
- The Destinations/matches/items summary separates history from the main results.
  A centered More history/Less history button below the split expands both columns
  from 3 to at most 10 entries each and collapses them again. It is hidden when
  neither group has more than 3 entries; expansion survives history refreshes.
  Navigation results and histories share SearchResultRow typography, palette stripes, color
  dots and action-button ripple styling. History rows reserve one title line and
  one detail line with ellipsis, giving both columns the same compact height
  calculated from the current font metrics. Column headings also share a height.
- New-tab/reference buttons are direct horizontal row children, centered at the
  right with 48 dp targets. Narrow history rows reduce decorative side spacing;
  the two-column layout stays fixed and full labels remain in accessibility text.
  History stripes alternate surface/surfaceRaised with the normal result divider.
- Split verification: 7 focused tablet checks passed on Samsung SM-T860 / Android
  12, covering the 40/60 proportions at 320/700 dp, English/Russian and font
  scales 1/2, aligned rows, centered buttons, shared expansion and background
  restores. Native phone/tablet previews were reviewed. Debug build and lint
  passed (0 errors, 13 existing warnings).
- Earlier history/row verification: 58 JVM tests and 29 focused tablet checks passed on Samsung
  SM-T860 / Android 12. Checks cover equal heights/row starts, centered inline
  controls, label bounds, striping/shared typography and summary order, including
  320/700 dp widths, English/Russian and font scales 1/2. Shared expansion checks
  cover the 10-entry cap, collapse to 3, button visibility, one empty column and
  keeping both columns expanded after a background restore. Existing search/history
  open/new/background/reference gestures and state restoration passed. Debug
  build and lint passed (0 errors, 13 existing warnings); native phone/tablet
  previews are in the additional test output, including search-history-overlay-more.png
  with the shared button and counts below. Installed reader packages were untouched.

## Search overlay histories — 2026-10-14 (unreleased)

- Empty search shows Recent searches on the left and Recently closed on the
  right at every width, locale and font scale. Three entries per column are
  shown initially; More history expands both to at most 10, and Less history
  returns to 3. The heading menus clear each
  history. Both columns and normal results share the same ListView scroll area;
  input/mode/scope controls remain above it and the body can shrink for the keyboard.
- Used queries retain Navigate/Full text mode and scope; unused typing is not
  recorded. Closed tabs retain their title, origin and current reading location.
  Tap restores into the current tab; + restores a new session, hold + restores
  in the background, and the reference action restores alongside. In-session
  folds/scroll and image/PDF viewports follow the restored session.
- Both histories persist, newest first, up to 30 entries each. Reopened tabs are
  removed from closed history. Off-table materials are hidden until added back;
  forgetting a material clears its closed tabs and scoped queries. Pane moves
  do not count as closes; Close others records each removed tab, active first.
- Verification: 58 JVM tests and 43 focused tablet checks passed on Samsung
  SM-T860 / Android 12, including history persistence/cleanup, current/new/
  background/reference restores, folds/scroll/zoom, search scope/mode, a native
  320 dp dialog and English/Russian columns at 320/700 dp with font scales 1/2.
  Debug build and lint passed (0 errors, 13 existing warnings). Native previews
  are saved as search-history-overlay-phone.png, search-history-overlay.png and
  search-history-phone.png/tablet.png in additional test output. The normal
  reader/debug packages were untouched; tests used the disposable verification app.

## Tab/reference moves — 2026-10-14 (unreleased)

- Tab long-press menus offer **Move to reference pane**. A document reference
  swaps into the selected tab's position; background swaps keep the active tab.
  Reference long-press menus offer **Make a regular tab**, which appends and
  activates that session. The last regular tab needs a document reference to swap.
  Search results cannot become a regular tab; moving a tab replaces those results.
- Reading sessions retain titles, link identities, original destinations,
  Markdown folds/scroll and separate image/PDF viewports across pane changes.
  PDF viewport transfer follows the selected page, including the right page of
  a spread. Document-reference metadata is saved in preferences and instance
  state; close, promotion and removal from the table clear the saved reference.
- Added six JVM navigation checks and fourteen tablet checks for menus, active
  and background swaps, last-tab guards, duplicate sessions, Wide/Tall image
  zoom, Markdown folds/scroll, recreation/cold launch, reference cleanup,
  exact destination persistence and spread viewport transfer.
- Verification: 58 JVM tests and 31 focused tablet checks passed on Samsung
  SM-T860 / Android 12. Debug build and lint passed (0 errors, 13 existing
  warnings). Tests use the disposable verification package; the installed
  reader and debug app are untouched.

## Markdown heading touch targets — 2026-10-14 (unreleased)

- Fold arrows have a gutter at least 48 dp wide with the existing glyph size.
  The shared left gutter is reserved for every paragraph; arrows are decorations
  outside the text layout. Foldable/plain headings and paragraph text align,
  wrapped heading lines share the same column, and list/quote indentation remains.
  Heading targets expand vertically into nearby blank spacing, stopping before
  neighbouring content, tables and rules. The gutter takes priority over links;
  other link hits use their actual bounds, including wrapped continuation lines.
- Added eight interaction checks for entirely linked headings, gutter edges,
  larger fonts, link tap/hold, blank spacing above/below headings, adjacent body
  links, wrapped titles, RTL arrows, and drag/cancel gestures.
- Added four alignment/rendering checks, including visible arrow pixels in the
  gutter and an empty gutter beside headings that cannot fold. A rendering
  preview is saved as `markdown-shared-gutter.png` in the additional test output.
- Verification: 52 JVM tests and 27 focused tablet checks passed on Samsung
  SM-T860 / Android 12, including existing folding, wiki-link and viewport tests.
  Debug build and lint passed (0 errors, 13 existing warnings). The disposable
  verification package was absent before testing; the installed reader was untouched.

## Markdown viewport — 2026-10-12 (unreleased)

- Markdown uses the insets delivered to the content view, excluding system bars
  already fitted by Android. Reader controls overlay both panes; toggling them
  keeps document margins, viewport bounds and scroll range fixed. Trailing
  document padding lets the final line scroll above the tabs and Search button.
- Added three viewport regression checks: bottom-heading pixels and system-bar
  clearance with fitted and overlapping bars, unchanged text coordinates at
  the start/middle/end of both panes in Wide/Tall layouts, and a real blank tap
  retaining text position with the final line clearing visible controls. The
  coordinate check reproduced the previous 100 px jump despite unchanged scrollY.
- Verification: 52 JVM tests and 15 focused tablet checks passed on Samsung
  SM-T860 / Android 12, including existing folding and wiki-link gestures. Debug
  build and lint passed (0 errors, 13 existing warnings).

## Markdown wiki links — 2026-10-12 (unreleased)

- Wiki links display aliases or basenames and open PDF pages, Markdown starts,
  and album images. Tap opens/reuses a primary destination tab at its current
  reading position; hold opens/replaces the reference pane without firing a tap.
- Resolution uses catalogue metadata only. Table matches take priority;
  library-only targets require confirmation before adding the book or entire
  image album. Duplicate matches show a chooser with paths, colors and tags.
- Folder scans retain relative paths in backward-compatible catalogue fields.
  Older PDF/Markdown imports need a regular folder rescan for qualified paths;
  bare filenames and existing image album paths remain usable.
- Markdown content versions invalidate heading/full-text caches, including
  inactive notes already on the table, without reindexing PDFs. Image links use
  URI identities so album reordering retains the same destination.
- Verification: 52 JVM tests passed; debug build and lint passed. 23 focused
  instrumentation checks passed on Samsung SM-T860 / Android 12, covering
  parsing/rendering, folded, wrapped and table-cell links, gestures, page/tab/image navigation,
  ambiguity, add/cancel prompts, stale prompts, catalogue compatibility, and
  legacy Markdown index upgrades. Tests used synthetic fixture files and the
  disposable verification package; its library was checked before installation.
- Manual checks: real campaign paths and duplicate names, English/Russian
  dialogs with enlarged text, and both Wide/Tall reference layouts. In Markdown
  table cells, write the alias separator as `\|`.

## Immediate reader taps — 2026-10-01 (unreleased)

- PDF/image tap actions run on release, without double-tap confirmation. Rapid
  taps remain separate actions; double-tap zoom reset is removed. Menu → Reading
  view → Reset zoom remains available, and pinch/pan handling is unchanged.
- Added four gesture instrumentation checks: immediate blank taps, rapid taps
  preserving zoom, edge page turns, and drag/cancel not toggling reader controls.
  These compile but have not been run on a device; installed apps are untouched.
- Local verification: 41 JVM tests passed; debug build and lint passed (0 errors,
  13 existing warnings). Manual checks: show/hide controls in both panes on PDFs
  and images, rapid taps, links/annotations, edge turns, pinch/pan and menu reset.

## Offline quickstart — 2026-10-01 (unreleased)

- The empty-library quickstart button uses the theme's accent/on-accent colors,
  20 dp horizontal padding, a 48 dp minimum height and a wrapping label. The UI
  check also covers its colors and text fit at 320 dp width with enlarged text.
- Help opens from both menus and from a genuinely empty Library, not an empty
  tag/filter result. It uses a separate full-screen Markdown view with Back and
  Contents; no book, tab, visit or search-index entry is created.
- Editable starter guides: `app/src/main/res/raw/quickstart.md` (English) and
  `app/src/main/res/raw-ru/quickstart.md` (Russian). Android selects the language;
  both are bundled offline, with no screenshots or runtime dependency additions.
- Local verification: 41 JVM tests passed; debug build and lint passed (0 errors,
  13 existing warnings). Both guide resources are packaged in the APK; TOC examples
  are checked against the real importer. UI tests compile but were not run on
  devices, to leave the installed verification apps and their manual setup intact.
- Manual/device checks still needed: empty-library link and both menu entries;
  Contents navigation, Back and Activity recreation; English/Russian, both themes
  and enlarged text; system-bar insets/fullscreen; opening/closing help with an
  active reference search or a filtered Library leaves the underlying state alone.

## Release candidate 26.09.1 (64) — 2026-09-23

- Includes Russian localization, library settings/tag grouping, compact document
  previews and custom book colors. Version advanced from the published 26.09.0
  (63); the old release assets were not replaced.
- `preparePublicRelease` passed: signed universal APK, public package
  `wund0r.naigre.reader`, launcher label NaIgre in both languages, non-debuggable,
  verified APK signature and ZIP/native-library packaging alignment. Its signing
  certificate matches the original 26.09.0 APK.
- Forced a fresh JVM run: 39 tests passed. Release lint passed with 0 errors and
  13 existing warnings. The resolved runtime dependency graph still matches NOTICE;
  no new runtime libraries or source-archive downloads were introduced.
- The feature code previously passed 44 connected checks on Android 12 and 45 on
  Android 16, as recorded below. Those were verification builds, not signed-release
  acceptance. Connected tests were deliberately not rerun during release preparation,
  so the installed verification apps and their manual setup remain untouched.
- Candidate outputs: `build/public-release/26.09.1/` (APK, checksum, release-info,
  LICENSE, NOTICE and dependency notices). Release-note draft: `releases/26.09.1.md`.
- Pending: smoke-test the actual signed APK, including a 26.09.0 → 26.09.1 update
  without uninstalling, real-campaign Russian/preview/color acceptance, then commit
  the intended source and rebuild from the clean revision. Confirm
  `Uncommitted changes: false` before tagging/uploading. Obtainium update delivery
  remains a post-publication check.
- No apps were installed, removed or reset during this preparation. No commit,
  tag, push or GitHub release was created. The current APK is a dirty-tree candidate,
  not the final clean-source publication artifact.

## Custom book colors — 2026-09-23 (unreleased)

- Book menu → Choose color retains eight presets and adds Custom. A saved custom
  color gets its own checked row and hex value instead of marking the first preset.
- The picker keeps changes local until Apply, supports exact opaque RGB hex input
  and accessible native hue/saturation/brightness sliders, and previews both the
  raw swatch and the actual selected-tab tint. Invalid input disables Apply.
- Device checks cover Cancel, Apply, persistence through Activity recreation,
  switching back to a preset, slider/hex synchronization, and unchanged text-index
  run/preview cache identity. Narrow 280 dp picker bodies and English/Russian
  labels were checked at font scales 1.0/1.3 in light/dark themes.
- Verification: 39 JVM tests passed; 44 device tests passed on Android 12 and
  45 on Android 16. Debug build and lint passed (0 errors, 13 existing warnings).
- NaIgre Verification is left installed on both test devices for manual review.
  It remains a separate, disposable test package; debug/public apps are untouched.
  Do not rerun connected tests against a manually populated verification library
  without arranging to preserve it first: the test workflow can remove that app.

## Uniform library cards and previews — 2026-09-23 (unreleased)

- Recycled cards use a fixed 72×108 dp preview at the left and consistent reserved
  text/control rows on the right. Height is shared across items and accounts for
  system font metrics. Missing previews, long names, tags and source errors do not
  resize individual cards. Reviewed light/dark and enlarged Russian text captures.
- Preview work uses one dedicated background worker, separate from reader lanes;
  detached/rebound cards cancel their subscriptions. PDFs render only the first
  page without extracting link metadata; albums decode only the first image at a
  thumbnail pixel budget. Markdown uses up to four stored headings, not a new parse
  or text-index job. Images are fit without cropping or stretching.
- Cache bounds: 192×288 px per bitmap, 4 MiB memory, 32 MiB/256 files on disk.
  Cache identity follows catalog source stamps/revision tokens, independent of
  index hydration, tags and colors. Forget clears all cached revisions.
- 36 JVM tests passed. Connected verification: 42 tests passed on Android 12 and
  43 on Android 16. New checks cover tall PDF/wide image bounds, disk reuse after
  source removal, source revision invalidation, lazy heading loading, cancelled
  subscriptions, forgetting cached revisions, uniform geometry and text clipping.
- Debug build and lint passed (0 errors, 13 existing warnings). Only synthetic
  fixture files and the disposable verification app were used. The newly built
  debug APK has not replaced the tablet's previously installed debug build.

## Library filter/tag grouping — 2026-09-23 (unreleased)

- Built-in filters come first, then a neutral divider and custom tags with outline
  icons. No divider is shown without custom tags. No tag data or book colors changed.
- Checked English/Russian, light/dark and narrow/wide captures, including scrolling
  to a selected tag. Buttons retain padding, height and selected styling; custom
  tag and Untagged long-press menus still work, as do their filters.
- Debug build, 34 JVM tests and lint passed. Connected verification: 37 tests
  passed on Android 12 and 38 on Android 16. Only the disposable verification app
  was installed; public NaIgre was not changed.

## Library settings menu — 2026-09-23 (unreleased)

- Added the top-left Library menu; checked its three sections and Back navigation
  with a Markdown book active and with an empty library. Reading preferences do
  not depend on the reader behind the Library; Reset zoom remains reader-only.
- Verified a real theme-change recreation preserves the open Library, selected
  tag and fullscreen state. Toggling fullscreen updates status/navigation bars
  in both Library and reader; Read still closes Library normally.
- Reviewed English/Russian header captures at 360/740 dp and font scales 1.0/1.3.
  Menu keeps its 48 dp target. Import buttons wrap when needed; at larger text
  sizes Read can share their row so the Library title remains readable.
- Debug build, 34 JVM tests and lint passed (0 errors, 13 existing warnings).
  Connected verification: 36 tests passed on Android 12, 37 on Android 16.
- Updated the stale Russian Navigate-label expectation to the existing
  `Закладки` wording. Test fixtures accept an initialized empty catalog but still
  refuse populated/unreadable verification libraries. System-bar assertions
  check status/navigation bars, not the absent desktop caption bar.
- Tests touched only the disposable verification app. No public app install,
  version bump, signing or release publishing was performed.

## Localization layout/lifecycle pass — 2026-09-23 (unreleased, stage 3)

- Fixed Russian Library-header overflow, reference Edit-label clipping, and search
  mode padding. Text controls retain minimum sizes but can expand; search counts
  remain in the status row instead of duplicating them in the reference header.
- Verification JVM tests: 34 passed. Debug build and lint passed (0 errors,
  13 warnings, unchanged from stage 2).
- Connected tests: 34 passed on Samsung SM-T860 / Android 12; 35 passed on Motorola
  Razr 50 Ultra / Android 16. The extra phone test exercises native per-app locale
  changes in both directions, checking saved state and no text-index rebuild.
- Reviewed screenshot captures at 360/740 dp, English/Russian, light/dark themes
  and font scales 1.0/1.3. Covered Library, Navigate/Full text, Tall/Wide search
  references, layout choices and a cancelled forget confirmation. A generated
  Cyrillic PDF also rendered and yielded searchable text through MuPDF/SQLite.
- Initial tests caught the Russian Library title being squeezed into a vertical
  column and the phone's enlarged Edit label wrapping/clipping; those cases now pass.
  An initial phone lifecycle run failed while the screen slept. The phone was
  unlocked and test-only windows now stay awake; subsequent full runs passed.
- Android's native app-language picker visibly lists English/Russian. Only
  `wund0r.naigre.reader.verification` was installed/changed; its language was
  restored to System default after inspection. The empty verification app remains
  installed on the phone. Public NaIgre and its library were not touched.
- No system language, density, orientation or font settings were changed. No
  signed release was rebuilt. Physical rotation/fold-state and real-campaign
  wording acceptance remain owner checks; see [LOCALIZATION.md](LOCALIZATION.md).

## Russian localization — 2026-09-23 (unreleased, stage 2)

- Translated all 308 translatable strings and 31 plural resources; registered
  English/Russian for Android 13+ per-app language settings. Android 12 and earlier
  continue to follow device language.
- Verification JVM tests: 34 passed, including resource coverage/placeholder checks
  and Cyrillic navigation smartcase. Debug APK built successfully.
- Debug lint: 0 errors, 13 warnings. The additional warning is the intentional
  API 33-only `localeConfig` attribute, which older Android versions ignore.
- Connected verification tests: 29 passed on Samsung SM-T860, Android 12, including
  Russian plural/format/fallback checks and SQLite Cyrillic case-folding, phrase
  and prefix search.
- Locale resource checks used scoped configuration contexts: no device language
  or public-app setting/data was changed. Tests installed only the disposable
  verification app; no public APK was installed or signed release rebuilt.
- Still pending: human terminology/layout review, actual language-switch Activity
  recreation and the Android 13+ system language picker. See stage 3 in
  [LOCALIZATION.md](LOCALIZATION.md). No UI layout changes were made in stage 2.

## Localization groundwork — 2026-09-23 (unreleased)

- English resource extraction and typed generated-tab titles; Russian is not enabled.
- Verification JVM tests: 27 passed. Debug build and lint passed.
- Connected verification tests: 25 passed on Samsung SM-T860, Android 12, including
  English plural/format checks and saved-tab compatibility checks.
- Tests installed only the disposable verification app. The public reader and its
  library were not replaced or reset. No signed release APK was rebuilt.
- Translation/layout review and a manual document-reading smoke test remain separate
  from these automated checks. See [LOCALIZATION.md](LOCALIZATION.md).

## Release acceptance and historical preparation

Build results do not substitute for device acceptance. Record the date, device,
Android version, source revision and cold/warm index/cache conditions alongside results.
Use the checklist below for the current **26.09.1 (64)** candidate. The first-release
preparation record is retained as history and is not a current acceptance result.

### Historical 26.09.0 (63) preparation — 2026-09-22

No connected tablet was visible during this initial preparation. The owner later
reported successful initial testing; 26.09.0 was published on 2026-09-23.

- Fresh `testVerificationUnitTest` run: 23 tests, 0 failures/errors/skips.
- Debug and release lint: 0 errors, 37 warnings each; warnings remain outside this release-preparation change.
- Debug, verification and signed release APK builds passed. Unsigned release and
  development/test builds also passed with no release credentials configured.
- Public APK verified as `wund0r.naigre.reader`, `26.09.0 (63)`, label `NaIgre`,
  non-debuggable, with the configured private release certificate. ZIP alignment
  and bundled license assets checked. Debug/verification IDs and labels verified
  by inspecting their APKs (coexistence on a device is still pending).
- Missing signing configuration, wrong password, absent key alias and the Android
  debug certificate were rejected. Existing signing-directory overwrite was refused.
- Historical README checklists were preserved verbatim below; `git diff --check` passed.
- Signing-key backup confirmed by the owner. Backup restoration/fingerprint was
  not independently checked by the agent.
- Runtime dependency versions reviewed; repository notices expanded for MuPDF's
  embedded libraries/data and Kotlin's third-party code. Exact upstream source
  links are retained in NOTICE; no source-download/build automation is required.
- Pending at the time of this preparation: device/instrumentation acceptance, real release-to-release update,
  Obtainium installation/update, independent key backup verification, clean tagged
  source and the final corresponding-source/native-notice handoff before publication.
- No APK was installed, no user data was reset, and no tag/release was published.

### Automated checks

```sh
./gradlew :app:testVerificationUnitTest :app:lintDebug :app:assembleDebug
./gradlew :app:lintRelease :app:assembleRelease
./gradlew :app:connectedVerificationAndroidTest
```

The first two commands need no release key; with no signing configuration, the
release APK is unsigned and is **not distributable**. The last command requires
a connected device/emulator and installs only the disposable
`wund0r.naigre.reader.verification` app/test package. It must never target the
production package or user campaign data.

Debug installs use `wund0r.naigre.reader.debug` and the label **NaIgre Debug**.
Verification uses **NaIgre Verification**. Both should coexist with public NaIgre.
Tests use synthetic fixtures; do not add personal PDFs/maps to Git.

### Signed release acceptance

Use [RELEASING.md](RELEASING.md) to prepare the actual signed APK.

1. Verify Diagnostics reports the candidate version/build code. Check launcher name
   **NaIgre**, package identity and signing certificate using the release task.
2. On a clean test profile/device, install the signed APK. Do not uninstall the
   user's existing prototype without an explicit go-ahead.
3. Add a representative large PDF, a note with nested headings/tables and a large
   map album. Try a recursive campaign folder with a matching TXT TOC.
4. Test Navigate/Full text with All/one-book scope. Verify progressive coverage,
   counts, Show more, foreground/background result tabs and persistent results.
5. Follow PDF links, use document/search references in Wide/Tall layouts, switch
   tabs, and check map zoom/pan plus Markdown folding and jumps.
6. Close/replace the search reference and verify temporary highlights disappear
   while real PDF annotations remain. Run the v0.37.0 folding cases below.
7. Background, rotate, restart and lock/wake (including opt-in above-lockscreen
   mode). Useful saved state should return; session-only folds/viewports may reset.
8. Refresh/relink a changed source, rescan a folder, edit tags and remove an item
   from the table. Verify histories and other books remain usable.
9. Exercise a missing/malformed document and missing source permission; errors must
   not erase the library or crash the app.
10. Compare a few repeated cached tab switches and search opens with the previous
    build. Note first-result time and reference responsiveness during indexing/scans.
    Investigate reproducible slowdowns rather than imposing arbitrary timing thresholds.
11. Install the next higher-code candidate signed with the same key over this
    one (`adb install -r`, no uninstall). Confirm library, tags, visits and tabs
    survive. Reinstalling the identical APK alone is not a version-upgrade test.
12. On the final published candidate, check Obtainium prerelease detection,
    installation and a subsequent update. This stays pending until releases exist.

### Release-workflow negative checks

- Without `NAIGRE_SIGNING_PROPERTIES`, `:app:checkReleaseKey` and
  `:app:preparePublicRelease` fail clearly; debug/tests and unsigned release checks still work.
- Wrong credentials/alias and an Android debug certificate are rejected.
- APK verification checks package, version, launcher label, non-debuggable state
  and the actual signature against the configured certificate.
- `:app:createReleaseKey` refuses an existing output directory and a directory
  inside the repository. Never test destructive/reset operations against a real key.
- A dirty worktree may produce a local candidate, but `release-info.txt` and the
  task output must disclose it. Commit and rebuild before publishing.

## Historical feature acceptance checklists

These checklists were moved verbatim from the former README. They describe the UI
and behavior at their original versions, not necessarily today's layout. Retain
them as regression history; use the current checklist above for release acceptance.

## v0.37.0 tablet test checklist

1. Open full-text results in PDF and Markdown tabs, including a background tab. Close the search reference, switch tabs, and confirm temporary highlights stay cleared. Existing PDF annotations must remain.
2. Repeat by replacing the search reference with a document reference and by starting a new query. Close the reference immediately after opening a result; a delayed highlight must not return.
3. In a Markdown note with nested headings and a table, collapse a heading (`▸`). Tap again: every descendant heading is visible, but all body text and tables remain hidden (`▿`). Tap again: all content, including tables, appears (`▾`). The next tap collapses it. A heading without subheadings skips headings-only mode.
4. In headings-only mode, open a child so its text is visible. The next parent tap must collapse everything; reopening it starts with headings only again. Opening the whole subtree must clear individual child folds. Open the same note in another tab/reference and verify their folds are independent.
5. Find a folded heading in Navigate or text inside it in Full text. Open the result and confirm its heading path and body are visible. The next parent tap should collapse the subtree. Check the same path using an already-open result's checkmark and Return to tab/reference start.
6. Scroll through a folded note, switch tabs, change Wide/Tall layout, and hide/show chrome. Confirm folds and reading position survive. Heading taps must not toggle chrome; scrolling, text selection, and links should still work.
7. Update a note externally and refresh it. Its changed content should display with folds reset. Restarting the app also resets session-only folds.

## v0.27.0 tablet test checklist

1. Open Diagnostics and confirm build `0.27.0 (44)`.
2. In Wide and Tall layouts, confirm primary tabs remain in the same full-width bottom strip, retain close buttons, and scroll to the selected tab.
3. Hide and restore chrome. Confirm Search remains at the same lower-right position above the tab strip's position while tabs, Menu, and document indicators hide and return.
4. Open a reference in Tall layout and confirm it occupies the upper half, with the primary reader below and next to its bottom tabs. Confirm the reference control is upper-right and the primary page indicator is upper-right within the lower pane.
5. Switch the open reference to Wide layout and confirm the primary pane moves left, the reference moves right, both indicators remain owned by the correct pane, and zoom/position remain usable.
6. On a phone-width Tall layout, confirm the reference title truncates before colliding with Menu while its page count and `×` remain visible.
7. Open Markdown and full-text references in both layouts and confirm their content can scroll clear of the pane controls, Search button, bottom tabs, and system navigation area.

## v0.26.0 tablet test checklist

1. Open Diagnostics and confirm build `0.26.0 (43)`.
2. Open PDF and image references in both Wide and Tall layouts. Confirm there is no separate reference tab and the combined lower-right control shows an ellipsized identity, page position, and `×` without overflowing a narrow pane.
3. Tap the page portion and jump to another page; then use `×` to close the reference.
4. Long-press the title and page portions and confirm both open the reference-actions menu. Use **Return to reference start** after navigating away.
5. Open a Markdown reference and confirm the same control shows its identity and close action without a meaningless page count.
6. Run a full-text search and confirm the control reports search progress/results and closes the result pane; the result header should contain only the query and **Edit**.
7. Hide and restore reader chrome with document references and confirm the combined control follows it. With full-text results, confirm the control remains available as the pane's persistent close path and content stays clear of it.

## v0.19.0 tablet test checklist

1. Open Diagnostics and confirm build `0.19.0 (34)`. The active source and text revisions should match after its one-time index rebuild finishes.
2. Annotate an active PDF without renaming it or changing its page count while NaIgre is in the background. Return and confirm the page, annotations, outline, and eventual text-search results use the revised file.
3. Repeat through **Rescan folders** and confirm the same-file/same-page-count PDF gets a new revision and rebuilds its text index.
4. Use **Refresh PDF** on an unchanged file and confirm Diagnostics records a manual refresh and a new revision even if its provider stamps did not change.
5. Re-add or relink a known PDF and confirm its UUID-backed color, visit ranking, TOC, and existing tabs survive while its source revision changes.
6. Keep the refreshed book in the reference pane during refresh and confirm neither pane briefly returns to an older cached rendering.
7. While indexing is in progress, search for text from the refreshed book and confirm old-revision results are absent rather than mixed with new results.

## v0.18.0 tablet test checklist

1. Open Diagnostics and confirm the build is `0.18.0 (33)`, a 12 MP image ceiling, and the expected device memory class.
2. Open a large map and confirm Diagnostics reports its decoded dimensions and a size no greater than 12 MP.
3. Zoom to 2×–4× and compare small labels and map details with the previous build.
4. Switch repeatedly among a large map, a PDF, and another map; confirm opening and cached tab switching remain responsive.
5. Open a map in the temporary reference pane, change between Wide and Tall layouts, and confirm both panes retain zoom/position without a crash.
6. Put NaIgre in the background and return; confirm the visible map remains intact while non-visible cache entries may be released.

## v0.17.0 tablet test checklist

1. Open Diagnostics and confirm the build is `0.17.0 (32)`.
2. Choose **Interface → Fullscreen above lock screen**, then turn the screen off with the power button.
3. Wake the tablet and confirm NaIgre appears immediately with its system bars hidden and remains usable.
4. Press Home or leave NaIgre and confirm Android presents the normal lock screen rather than exposing another app.
5. Unlock, disable **Fullscreen above lock screen**, lock the tablet again, and confirm the ordinary lock screen appears.
6. Repeat with a Markdown note active and confirm its existing view remains visible immediately after waking.
7. Force-stop NaIgre, lock and wake the tablet, and confirm NaIgre does not launch itself.

## v0.15.0 tablet test checklist

1. Open Diagnostics and confirm the build is `0.15.0 (25)`.
2. In Wide layout, confirm the one-row chrome contains `⋮`, scrolling tabs, the reference marker, and Search, while a bookmark reference opens on the right.
3. Open each reader-menu category and confirm Back returns to the five-entry main menu.
4. Confirm current-PDF maintenance is under **Current book**, while theme, reader layout, and fullscreen are under **Interface**.

## v0.14.0 tablet test checklist

1. Open Diagnostics and confirm the build is `0.14.0 (24)` and **Layout** reports both the selected and resolved modes.
2. Choose **Layout → Wide** and confirm tabs scroll horizontally at the top and a bookmark reference opens on the right.
3. Choose **Layout → Tall** and confirm the full-width header disappears, `⋮` moves to the wider left rail, tabs scroll vertically, and the reference opens below.
4. Open enough primary tabs to overflow the tall rail; confirm they scroll independently and the reference marker remains pinned at the bottom.
5. Tap primary tabs and their close buttons in both layouts, including after scrolling the strip.
6. Zoom and pan both panes, switch Wide/Tall, and confirm their positions remain near the same content after rerendering.
7. Choose **Automatic**, rotate the device, and confirm the resolved mode changes without altering the selected setting.
8. Tap a blank document area and confirm the tall rail hides and returns with the other reader chrome.

## v0.13.1 tablet test checklist

1. Open Diagnostics and confirm the build is `0.13.1 (23)` and the text index reports the expected size.
2. Search a common lowercase term across all PDFs and verify results replace **Searching…** promptly.
3. Repeat with uppercase letters and verify it is similarly fast and case-insensitive; the `Aa` smartcase indicator should appear only in bookmark/filename mode.
4. Run a search while indexing is still progressing and verify results refresh without becoming stuck behind repeated queries.

## v0.13.0 tablet test checklist

1. Open Diagnostics and confirm the build is `0.13.0 (22)`.
2. Open a bookmark with `▥`, long-press its reference marker, and move the reference below and back to the right.
3. In each placement, zoom and pan both panes before switching placement; verify both remain near the same content after resizing.
4. Leave placement below, close and reopen a reference, and verify the bottom placement is remembered.
5. Move several pages away in a primary tab, long-press its tab, and use **Return to tab start**; repeat after restarting the app.
6. Move away inside a reference, long-press its marker, and use **Return to reference start**. For a positioned PDF outline bookmark, verify it returns near that heading rather than merely fitting the page.
7. Open full-text results in the reference pane and verify its long-press menu can move the list below/right and close it.
8. Rotate with a reference open and verify both panes remain usable and the chosen right/bottom placement does not change.

## v0.9.0 tablet test checklist

1. Open Diagnostics and confirm the build is `0.9.0 (16)`.
2. In Library, choose **Add folder**, grant a campaign directory, and confirm every directly contained PDF is added and placed on the table while subdirectories and unrelated files are ignored.
3. Include `downtime.pdf` and `downtime.txt`; confirm the TXT is imported automatically and its bookmarks are searchable.
4. Take one imported book off the table, run **Rescan folders**, and confirm it remains off the table with its history intact.
5. Add another PDF/TXT pair to the directory, rescan, and confirm only the new book is added and selected.
6. Edit a matching TXT, rescan, and confirm the updated TOC replaces the previous parsed TOC.
7. Supply a malformed replacement TXT and confirm NaIgre reports it while retaining the previous working TOC.
8. Replace a PDF without changing its filename, rescan, and confirm its UUID, color, visits, and tabs survive while its page count and outline refresh.
9. Temporarily remove a file, rescan, and confirm NaIgre does not forget the corresponding library book.
10. Restart and confirm the folder remains listed in Diagnostics and can be rescanned without another permission prompt.

## v0.8.1 tablet test checklist

1. Open Diagnostics and confirm the build is `0.8.1 (15)` and the selected/resolved theme is shown.
2. Switch between **Dark**, **Light**, and **System** from the reader menu and confirm the reader is recreated with its tabs and page positions intact.
3. In each theme, inspect the reader chrome, search overlay, persistent text results, Library, ordinary dialogs, buttons, checkboxes, and status/navigation bars for consistent warm neutral colors.
4. Confirm tabs, reference chips, search results, book selectors, and library cards use book-colored markers on neutral surfaces rather than book-colored backgrounds.
5. Confirm different books remain easy to distinguish in both themes and that changing a book color updates every marker.
6. Open a full-text result and confirm matching snippet text and page highlights use gold while the PDF itself retains its original colors.
7. Trigger or inspect an unavailable-book state and confirm red is limited to the error message.
8. With **System** selected, change the tablet’s system appearance and confirm NaIgre follows it after Android recreates the activity.

## v0.7.1 tablet test checklist

1. Put at least two books on the table and verify Search shows one horizontally scrollable row containing **All** and one color-coded chip per book.
2. In **Bookmarks**, choose one book and verify both an empty query and a typed query return only that book.
3. Switch to **Text**, run a query, and verify its persistent right-hand result list uses the same scope.
4. Change scope directly in the right-hand result pane and verify the query reruns, the list returns to the top, and indexing progress describes only that book.
5. Switch primary tabs and verify the selected scope does not change; reopen Search and verify the active book is the first book chip after **All**.
6. Take the scoped book off the table and verify the open text search resets to **All** without showing results from the removed book.
7. Restart and verify the scope defaults to **All**.

## v0.6.0 tablet test checklist

1. Open `0.6.0 (11)` and add PDFs to the new alpha library.
2. Confirm the full-screen Library shows filenames, colors, page/bookmark counts, and selection state.
3. Select two books, press **Read**, and confirm search returns only those two books.
4. Take one book off the table and confirm its tabs close and its results disappear.
5. Select it again and confirm its TXT TOC, color, and frequently visited bookmark order remain.
6. Restart and confirm the selected working set and tabs reopen.
7. Replace a PDF through **Relink/replace PDF** with an annotated copy of the same book and confirm history remains.
8. Modify an active PDF while NaIgre is in the background, return, and confirm its latest annotations appear after automatic refresh.
9. Use **Refresh PDF** and confirm page count/outline changes are reflected without losing visits.
10. Add a different URI with a known filename and verify NaIgre asks whether to retain the existing history or create a separate book.
11. Move a source file, confirm the book remains known when opening fails, then relink it.
12. Use **Forget book and history** and confirm only NaIgre's retained metadata is deleted, not the PDF file.

## v0.5.0 tablet test checklist

Use the same large and graphics-heavy PDFs that passed Phases 1–3.

1. Confirm the new book-name / Search / tabs / page-number layout appears.
2. Center-tap repeatedly and verify chrome show/hide is substantially faster and no longer flashes Android's status/navigation bars.
3. Search a bookmark and tap it; verify the current tab is renamed to the bookmark.
4. Page-turn one or more pages; verify the tab name stays unchanged.
5. Search the same bookmark again; verify it activates the existing tab at its **current** page rather than opening another or jumping back to the anchor page.
6. Use `+` on several different search results to create tabs.
7. Use `+` on a bookmark that is already open; verify it activates the existing tab instead of duplicating it.
8. Select one bookmark repeatedly, reopen search with an empty query, and verify it moves ahead of less-used bookmarks.
9. Enter a query with an exact and a weak fuzzy match; verify the exact match remains ahead regardless of visit frequency.
10. On a page containing several outline headings, follow links to different vertical destinations and verify each tab uses the heading immediately above its target.
11. Tap internal links whose destination coordinates exactly match bookmarks and verify their tabs use those bookmark names without a page suffix.
12. Tap a link into the middle of a section and verify its tab uses `Nearest bookmark · p123`.
13. Tap two different destinations on the same page and verify they remain distinct tabs; tap either destination again and verify its existing tab is activated.
14. Follow a page-only section-reference link and verify its visible label names the tab when it strongly matches a same- or adjacent-page bookmark; verify ambiguous labels still use `Page 123`.
15. Open a reference with `▥`, tap an internal link inside it, and verify the link opens on the left while the reference remains intact.
16. Use `▥` on a distant bookmark; verify it opens on the right while the active tab stays on the left.
17. Navigate, zoom, and page-jump on each side independently.
18. Use `▥` on another bookmark; verify it replaces the right-hand reference.
19. Close the reference and verify the configured single/spread layout is restored.
20. Restart with a reference open and verify the disposable reference is not restored.
21. Long-press a tab and use **Close others**.
22. Test edge-tap page turning.
23. Switch page-turn mode to **Swipe**, then **Edge taps + swipe**, and verify the setting persists after restart.
24. Zoom in and confirm horizontal dragging pans instead of page-turning.
25. Tap the top-right page indicator and choose a page; verify a new numbered tab opens and the previous tab retains its position. Repeat inside the reference pane and verify the jump stays there.
26. Tap a note/highlight with text; verify only its text appears.
27. Tap an annotation without text; verify no popup appears.
28. In spread mode, enable **Skip cover** and verify page 1 stands alone, followed by `2–3`, `4–5`, etc.; disable it and verify pairing returns to `1–2`, `3–4`, etc.
29. With Skip cover enabled, jump/search to a right-hand page and verify the app displays the correctly aligned spread containing it.
30. Restart the app and verify tabs, active page positions, bookmark visit ranking, imported TOC, spread preference, Skip cover preference, and page-turn mode are restored.
31. Reconfirm Phase-3 cache behavior by revisiting previously rendered tabs.
32. Add at least two PDFs and restart; verify both remain on the table and the active cross-book tabs reopen.
33. Search for bookmarks from both books and verify result book names/colors match their tab colors.
34. Open a result from the second book normally, with `+`, and with `▥`; verify each action targets the right book.
35. Import different TXT TOCs for both books and verify they remain isolated after restart.
36. Change a book color and verify its table row, search results, tabs, and reference chip stay consistent.
37. Move or replace a PDF, use **Relink PDF**, and verify its outline, page bounds, tabs, and reference page are refreshed.
38. Remove a book and verify its tabs, TOC, and visit history disappear without deleting the original PDF.
