# Android elder phone setup

Turn a Samsung Galaxy into a simple, safe phone for an elderly person, using only ADB from a computer. You don't need root, flashing or a factory reset, and every change can be undone.

It was built and tested on a **Galaxy A10 (SM-A105F), Android 11, One UI 3.1** that was already in use. Most of it applies to any Samsung phone on Android 9–13.

## What you get

- **A simple home screen.** Easy mode is on, with one page of big icons. Big **call buttons** call a person in one tap; a WhatsApp button opens that person's chat. Text and display are larger, and touch-and-hold takes longer. The home layout is locked.
- **Volume that comes back.** It can be turned down or silenced, but the **Guard** app raises it back to maximum after 30 minutes. Media is not raised at night (23:00–07:00).
- **Wi-Fi that comes back.** Guard switches it on again within about a second.
- **Fewer ads and less clutter.** Preloads are removed, Private DNS (AdGuard) blocks ads, personalised ads are off, and the quick panel is reduced to Flashlight and rotation lock.
- **A way back in for the caregiver:**
  - Guard asks for a PIN, then can unlock for 30 minutes or switch lock-down off;
  - a log of every change;
  - a generated **undo script**.
- **Remote help (optional)** with AnyDesk unattended access.
- **Family sheets:** a help sheet, a bypass list and a 10-step test script ([docs/](docs/)).

## How to use it

1. Turn on **Developer options** on the phone (Settings → About phone → Software information → tap *Build number* 7 times), then **USB debugging**. Plug the phone in and accept the "Allow USB debugging?" prompt.
2. Install [Android platform-tools](https://developer.android.com/tools/releases/platform-tools) so `adb devices` lists the phone.
3. Open an AI coding agent (for example [Claude Code](https://claude.com/claude-code)) on that computer, in a copy of this repository.
4. Paste **[PROMPT.md](PROMPT.md)**, after filling in the blanks. The agent works in phases:
   - asks its questions and inspects the phone;
   - makes a backup and starts the undo log;
   - shows a plan and waits for your **go**;
   - removes apps in small batches;
   - applies the lock-down, then tests it.

   You approve each risky step.
5. Read [docs/lessons-android-11.md](docs/lessons-android-11.md) first. It lists what does and doesn't work on Android 11 and saves hours.
6. When everything passes, **turn USB debugging off** (Settings → Developer options). Guard and the settings keep working without it. To undo or fix things later, turn it back on, plug in and accept the prompt.

On the test phone, every step of the 10-step test passed, including restarts.

You can also do it by hand with the tools below.

## Contents

| Path | What |
|------|------|
| `PROMPT.md` | The full brief for the agent: role, hard safety rules, phases 0–6, definition of done |
| `guard/` | **Guard**, a tiny device-admin app (no Gradle): volume/ringer/DND restore, night rule for media, Wi-Fi re-enable, PIN-protected caregiver screen, home-screen call/WhatsApp shortcuts |
| `tools/ph.sh` | Bash helpers: `ph_do "<step>" "<cmd>" "<undo>"` runs a phone command and logs it with its undo; `ph_check` health check; `ph_tap` / `ph_hold` tap on-screen text via uiautomator |
| `tools/make_undo.py` | Builds `undo.sh` from the change log (newest change undone first; dry run by default) |
| `docs/debloat-list.md` | Packages removed on the test phone, with the method that worked |
| `docs/lessons-android-11.md` | Findings: device-owner limits, what breaks, Samsung quirks |
| `docs/templates/` | Family help sheet, bypass list, test script, after-update checklist: fill in your details |

## Guard

Build (Windows Git Bash, macOS or Linux; needs the Android SDK with build-tools 34.0.0 and platform 30, and JDK 17):

```bash
# 1. set your caregiver PIN in guard/src/am/family/guard/MainActivity.java
export ANDROID_HOME=/path/to/Android/Sdk
export GUARD_KS_PASS='a-password-for-your-signing-key'
bash guard/build.sh
```

Install it and give it its permissions:

```bash
adb install -t guard/guard.apk          # Play Protect may ask: "Install anyway"
adb shell dpm set-active-admin am.family.guard/.AdminReceiver
adb shell cmd notification allow_dnd am.family.guard
adb shell pm grant am.family.guard android.permission.CALL_PHONE
adb shell dumpsys deviceidle whitelist +am.family.guard
adb shell am start -n am.family.guard/.MainActivity   # starts the service
```

Add a big call button (or `kind whatsapp` to open a WhatsApp chat). The phone asks to confirm adding it to the home screen:

```bash
adb shell am start -n am.family.guard/.ShortcutActivity \
  --es name "Anna" --es number "+15551234567" --es kind call --ei color -16738680
```

Settings such as the 30-minute delay, the night hours and which sound streams are covered are constants at the top of `GuardService.java`. Keep `guard/guard.keystore` private and safe: updates must be signed with the same key.

**Guard is not a device owner here.** On a phone that already has accounts, Android refuses `dpm set-device-owner`. The code supports it (user restrictions, status-bar lock) if you set it up on a freshly reset phone. Read the lessons file first: some restrictions do more harm than good.

To remove Guard: `adb shell dpm remove-active-admin am.family.guard/.AdminReceiver`, then `adb shell pm uninstall am.family.guard`. That works because the app is built `testOnly`.

## Safety rules (from the prompt)

- No bootloader unlock, root, custom firmware or Odin; Knox stays intact.
- Never remove the dialer, contacts, messages, camera, emergency calling/SOS, Settings, SystemUI, the keyboard, the launcher, Play services, Knox/security components or system updates.
- `pm uninstall -k --user 0` first, `pm disable-user --user 0` as fallback; both undoable (`cmd package install-existing <pkg>` / `pm enable <pkg>`).
- Small batches, and a health check after each: launcher, Settings, dialer, SIM service.
- Stop after two failures of the same step.

## Disclaimer

You use this at your own risk. Removing the wrong system package can break features, so check the list against your own phone and always keep the undo log. Don't leave the caregiver PIN or account passwords in files you share.

License: MIT.
