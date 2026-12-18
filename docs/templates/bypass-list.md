# What can still be undone on the phone, and how

These are the open doors without a device-owner lock. **G** = the user could do it by accident; **K** = a curious grandchild would.

| What | How | Result | Who |
|------|-----|--------|-----|
| Turn mobile data off | Add the tile back to the quick panel, or Settings → Connections | Stays off; an ordinary app can't turn data back on (Android 11) | K |
| Airplane mode on | Settings → Connections, or add the tile | No calls; Guard doesn't turn it off | G/K |
| Turn Wi-Fi off | Any route | Guard turns it back on within ~1 s | — |
| Lower volume / silent / Do Not Disturb | Side buttons, Settings | Back to normal after 30 min (media not at night) | G |
| Install apps (also from ads) | Play Store or links | Installs; new icons don't land on the locked home screen | G/K |
| Uninstall or disable apps | Hold the icon → Uninstall / Settings → Apps | App gone; restore it from Play | K |
| Change language, fonts, display size | Settings | Works | K |
| Turn Easy mode off | Settings → Display → Easy mode | Home layout resets | K |
| Unlock the home layout | Home screen settings | Icons can be moved or removed | K |
| Remove the ad-blocking DNS | Settings → Connections → More connection settings → Private DNS | Ads come back | K |
| Stop Guard | Guard PIN; or turn off device admin, then uninstall | Volume/Wi-Fi rules stop until the next restart | K |
| Factory reset | Settings → General management → Reset, or recovery mode | Everything erased; Google password needed | K |
| Anything | Turn Developer options + USB debugging on (switch it off after setup), then a computer with adb can change everything | — | K with a PC |

If any of these becomes a real problem, set up the device-owner method on a freshly reset phone (see `lessons-android-11.md`).
