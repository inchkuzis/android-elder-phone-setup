# Lessons from a Galaxy A10 (Android 11, One UI 3.1)

These are things learned the hard way. Most also apply to other Samsung phones on Android 9–12.

## Device owner
- `dpm set-device-owner` needs a phone with **no accounts** (Google, Samsung, Facebook, WhatsApp…), or a fresh factory reset. On a phone in use, the command hung or failed. It left the app as an ordinary active admin.
- Even as device owner, two obvious restrictions don't help on Android 11:
  - **`DISALLOW_ADJUST_VOLUME` mutes the phone**, so don't use it to "lock volume at max".
  - **`DISALLOW_CHANGE_WIFI_STATE` only exists from Android 13 (API 33).**
- What works without device owner is an app that **puts things back**: Guard re-raises volumes, turns Do Not Disturb off and turns Wi-Fi on again.
  - It targets SDK 28, so `WifiManager.setWifiEnabled(true)` is still allowed.
  - It needs Do Not Disturb access (`cmd notification allow_dnd <pkg>`) to change the ringer or DND.
  - Mobile data and airplane mode **cannot** be switched back by an ordinary app on Android 11.

## Removing apps
- Samsung "sleeping" apps (`enabled=4`, disabled-until-used) refuse `pm disable-user` from the shell with a SecurityException. `pm uninstall -k --user 0` works for them, and `cmd package install-existing` restores them.
- After each batch, check the launcher, Settings and dialer open and the SIM is in service, and restart once in a while. Removing over 60 apps caused no problems (the preloads are listed in [debloat-list.md](debloat-list.md)).
- Play Protect may block installing a self-built APK over adb (`INSTALL_FAILED_VERIFICATION_FAILURE`). Someone taps "Install anyway" on the phone, then you retry.

## Display and Easy mode
- Easy mode raises display density, and on a 720×1520 screen (density 360) it **cut off WhatsApp's verification-code boxes**. `adb shell wm density 320` fixed it while keeping big icons. Easy mode also sets touch-and-hold to 1.5 s.
- Pinned shortcuts land on whatever page has room. Dragging icons between pages via `input motionevent` was unreliable; it was faster to arrange them by hand, then lock the layout (Home screen settings → *Lock Home screen layout*).

## WhatsApp
- When the SMS code didn't arrive, deleting and reinstalling WhatsApp from Play fixed it. **This loses chats that aren't backed up.**
- With **AnyDesk's control plugin** enabled as an accessibility service, WhatsApp **ignored every tap** on its welcome screen. That is its protection against hidden overlays. Switching the service off during registration fixed it, and it could be switched back on afterwards.
- A Private DNS ad-blocker didn't cause the missing code, but pausing it is a cheap test.

## AnyDesk (remote help)
- Install AnyDesk plus its Samsung control plugin, allow "display over other apps", whitelist both from battery optimisation and enable the plugin's accessibility service.
- **Settings → Access → Interactive access → Always allow.** Without this it only accepts connections while the AnyDesk window is open.
- **Permission profiles → Unattended access → Allow + password.** This removes the "Accept" tap. Samsung's Knox screen ("KLMS Agent") lets AnyDesk use Samsung's own screen access.
- You can switch AnyDesk's notifications off; it still runs.

## Restarts
- After a restart, Android delivers `BOOT_COMPLETED` to manifest receivers **one app at a time**. With 200+ apps in line, Guard was started **about 2 minutes after boot**, so don't treat a 90-second check as a failure. `adb shell dumpsys activity broadcasts` shows the queue (`Pending` vs `Deliver`).
- Register `BOOT_COMPLETED` on a plain receiver, not on the device-admin receiver, because that one is protected by `BIND_DEVICE_ADMIN`.

## ADB on Windows (Git Bash)
- Set `MSYS_NO_PATHCONV=1`, or `/sdcard/...` turns into a Windows path. Then pass Windows-style paths (`D:/...`) to `adb push` and `adb install`.
- Inside `while read` loops, run `adb shell ... < /dev/null`, or adb eats the loop's input.
- If the phone shows as `offline` or disappears after many reconnects, run `adb kill-server`, unplug, plug back in and accept the prompt again.

## Ads
- Private DNS `dns.adguard-dns.com` (Settings → Connections → More connection settings → Private DNS) blocks most ad domains on every app.
- Also turn off Samsung's customisation service and marketing notices, delete the Google advertising ID, and set Chrome's notification importance to none.
