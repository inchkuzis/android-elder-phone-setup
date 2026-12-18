# 10-step test on the phone

| # | Do this | Should happen |
|---|---------|---------------|
| 1 | Restart the phone (hold the side button → Restart) | Boots to the simple home screen with all icons. Guard is running about 2 minutes after boot (`adb shell pidof am.family.guard`) |
| 2 | Tap a **call button** (warn that person first) | The call starts at once, with no extra tap; hang up |
| 3 | Call the phone from another phone | Rings at full volume |
| 4 | Tap the **WhatsApp button** (after WhatsApp is logged in) | WhatsApp opens that person's chat |
| 5 | Open Messages and send an SMS to your number | You receive it |
| 6 | Open every app on the home screen | Each opens and works |
| 7 | Press volume down until the ringtone is low; wait 31 minutes | Ringtone is back at maximum (before 23:00, also test video volume the same way) |
| 8 | Settings → Connections → switch **Wi-Fi off** | It turns back on by itself within ~2 seconds |
| 9 | Pull down the quick panel | Only the tiles you left (e.g. Flashlight, rotation lock) |
| 10 | Hold a home icon for 2 s and try to drag it | Blocked (layout locked); nothing moves |

Write down anything different and tell the admin.
