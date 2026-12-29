# Project Name: QuickQuestion NetBeans Module
**Version:** 0.0.1-SNAPSHOT

## 📝 Overall Description
The `nb` module brings QuickQuestion into the NetBeans IDE. It provides the
QuickQuestion window (US-000024) and offers Ste's NetBeans update center, from
which this and other published plugins can be installed and updated (US-000025).

## 🎯 In-Scope Capabilities
* **Update center** (shared with Ste's other plugins):
  - [x] At IDE start, ask whether to add "Ste Plugin Repository"
  - [x] Register it only if the user agrees
  - [x] Share the center across plugins (via the JavaFX Toolkit for NetBeans)
  - [x] Ask again while it is missing; offer to enable it when disabled

## 🚫 Out-of-Scope / Future Enhancements
* Publishing QuickQuestion to the catalogue
* Signing NBMs or marking the update center as trusted
* An options panel or menu action of our own (NetBeans' Plugins dialog is used)
* Checking for or installing updates automatically

## 🛠️ Technical Context & Infrastructure
* **Development Toolchain**: Maven + nbm-maven-plugin, NetBeans RELEASE320, Java 21
* **Target Systems/Platforms**: Apache NetBeans IDE
* **Project Reference Docs**:
  - Coding Standard: `uzz/project/coding_standard.md`
  - Development Framework: `uzz/project/development_framework.md`

### Keywords
- netbeans
- update center
- scope
