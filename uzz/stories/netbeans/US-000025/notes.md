# netbeans/US-000025 — notes

## Decisions
The opt-in is shared by all of Ste's plugins (`UpdateCenterOptIn`, identical in
each apart from the package):

- one update center: code name `ste.nb.plugins`, display name "Ste Plugin
  Repository", catalogue `https://stefanofornari.github.io/nb-ste-plugins/updates.xml`
- registered only after "Yes"; enabling, disabling and removing it in
  **Tools → Plugins → Settings** applies to all plugins
- shared preferences node `ste/nb/plugins`
- a "No" holds for all plugins; only a new version of a plugin that has already
  seen it asks again; at most one question per IDE session
- Replaces the first implementation (`layer.xml` registration, private preference).
- A change to `UpdateCenterOptIn` must be copied to every plugin.

## Verification status (2026-12-24)
- Maven Central was not reachable: `mvn` was **not** run.
- `UpdateCenterOptInTest` (9 tests) passed in both repos against NetBeans
  Platform 12.1.
- Both plugins (test jars with only this feature) in one 12.1 platform: one
  question, one update center; disabled state kept after restart, no question.
- To do: `mvn clean install`, try on NetBeans 32, then set the status to DONE.

### Keywords
- netbeans
- update center
- notes
