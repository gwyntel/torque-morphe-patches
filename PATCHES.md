# Patches

> Generated from `patches-list.json` — **v1.2.0** (`main`) · **2 patches** across **1 app** · back to [README](README.md)

---

## Torque (org.prowl.torque)

**Supported versions:** `1.12.108`

| Patch | Details |
|---|---|
| **Fix backup restore on Android 14+** | Calls ZipPathValidator.clearCallback() before the backup zip check so "Restore all settings" accepts Torque's own backup format on Android 14+ (1.12.108 targets SDK 34). |
| **Remove Play licensing check** | Disables the Google Play licensing (LVL) check that shuts the app down when the Play Store listing is unavailable. |

---
