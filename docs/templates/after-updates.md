# Updates: what could reset, and what to re-check

**System updates:** check the phone's last security patch (`adb shell getprop ro.build.version.security_patch`). A phone that no longer gets updates won't have these settings overwritten, but known security holes stay open, so install apps only from the Play Store. On a phone that still gets updates, re-check everything below after each one.

**App updates (Play Store)** continue. Apps can:
- show new notification types or ads inside the app (DNS blocking still applies);
- ask to log in again after a long time.

**Removed apps** stay removed through app updates. They only come back after a factory reset, or a system update that re-adds them.

**Re-check after a restart, a big update or a factory reset:**
1. Guard is running (`adb shell pidof am.family.guard`, or open Guard once).
2. Volume: lower the ringtone, then confirm it is back at maximum after 30 minutes.
3. The quick panel shows only the tiles you left.
4. Home screen: one page, layout locked.
5. Login and verification screens fit the screen (display density).
6. Private DNS is still set.
7. After reinstalling Guard, run these again:
   - `adb shell cmd notification allow_dnd am.family.guard`
   - `adb shell pm grant am.family.guard android.permission.CALL_PHONE`
   - `adb shell dumpsys deviceidle whitelist +am.family.guard`

**To update Guard itself:** edit `guard/src`, run `bash guard/build.sh`, then `adb install -r -t guard/guard.apk`. Keep `guard/guard.keystore`: a different key means uninstalling first.
