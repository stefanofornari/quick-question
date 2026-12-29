# netbeans/US-000025 — notes

## Decisions
- 2026-12-29: the shared opt-in moved to the JavaFX Toolkit for NetBeans
  (`ste.netbeans.javafx.UpdateCenterOptIn`, 0.1.2-SNAPSHOT); the per-plugin
  copy of `UpdateCenterOptIn` and its preferences node `ste/nb/plugins` are
  gone. QuickQuestion only calls it from `UpdateCenterSetup`.
- 2026-12-29: adopted the toolkit behaviour: a "No" is not remembered while
  the update center is missing, and a disabled update center triggers a
  question to enable it (replaces "a No holds for all plugins").
- Replaces the first implementation (`layer.xml` registration, private preference).

## Verification status (2026-12-24)
- Maven Central was not reachable: `mvn` was **not** run.
- `UpdateCenterOptInTest` (9 tests) passed in both repos against NetBeans
  Platform 12.1.
- Both plugins (test jars with only this feature) in one 12.1 platform: one
  question, one update center; disabled state kept after restart, no question.
- 2026-12-29: QuickQuestion `nb` tests pass offline (`mvn -o test`).
- To do: release the toolkit, try on NetBeans 32, then set the status to DONE.

### Keywords
- netbeans
- update center
- notes
