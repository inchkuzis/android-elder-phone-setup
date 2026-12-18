# If something goes wrong with the phone

Admin / who to call: ______________________  phone: ______________________
Guard PIN: keep it somewhere safe, **not** in this sheet if it is shared.

## The phone is too loud / I need it quiet for a while
Turn the volume down with the side button as usual. It comes back to full volume by itself after 30 minutes. Videos and music are not turned up at night (23:00–07:00).
For longer: Apps → **Guard** → PIN → "Unlock for 30 minutes" or "Lock-down OFF". "Lock now" turns it back on.

## No internet
1. The quick panel has no Wi-Fi button on purpose. Open **Settings → Connections → Wi-Fi** and check it is on and connected.
2. Mobile data: **Settings → Connections → Data usage → Mobile data** on.
3. **Airplane mode** must be off (calls don't work while it is on).
4. Still nothing: restart the phone (hold the side button → Restart).

## A call button or app is missing from the home screen
The layout is locked. Hold an empty spot → Settings → **Lock Home screen layout** off, fix it, then turn it back on.
A deleted call button can be recreated from the computer (see the README, "Add a big call button").

## An app ignores taps (WhatsApp in particular)
Usually the remote-help accessibility plugin. Settings → Accessibility → Installed services → turn the remote-help service off, use the app, turn it back on later.

## Screens are cut off at the edges
Display size changed. Computer: `adb shell wm density <value that worked>`. Phone: Settings → Display → Screen zoom, one step smaller.

## Remote help
Admin connects with AnyDesk to address ______________ using the unattended-access password. If it fails, open AnyDesk on the phone once and try again.

## An app was removed by mistake / undo things
First turn USB debugging back on (Settings → Developer options), then connect the phone to the admin's computer over USB:
- One app: `adb shell cmd package install-existing <package>` or `adb shell pm enable <package>`.
- Everything: `bash undo.sh` (dry run), then `bash undo.sh --run`.

## Remove Guard completely
Phone: Settings → Biometrics and security → Other security settings → Device admin apps → **Guard** off, then uninstall Guard.
Computer: `adb shell dpm remove-active-admin am.family.guard/.AdminReceiver`, then `adb shell pm uninstall am.family.guard`.

## The phone doesn't start or is stuck
1. Hold the side button and volume down for 10 seconds to force a restart.
2. Still stuck: call the admin before doing anything else. A factory reset **erases everything** and then asks for the Google account password (account: ______________).
