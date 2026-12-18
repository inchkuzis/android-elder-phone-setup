# Preloads removed on the test phone

Galaxy A10, Android 11, One UI 3.1. None of these broke calls, SMS, the camera, Settings, the launcher or updates. Check every package against **your** phone with `pm list packages`, and decide app by app what the person actually uses: a calculator, for example, may be worth keeping.

Undo: `uninstall -k` → `adb shell cmd package install-existing <package>`; `disable-user` → `adb shell pm enable <package>`.

Personally installed apps the person no longer needs (games, shops, other messengers, bank apps) were removed too, but aren't listed here.

| Package | What it is | Method used |
|---|---|---|
| `com.sec.android.app.sbrowser` | Samsung Internet | disable-user |
| `com.samsung.android.app.notes` | Samsung Notes | disable-user |
| `com.samsung.android.email.provider` | Samsung Email | disable-user |
| `com.sec.android.app.shealth` | Samsung Health | disable-user |
| `com.sec.android.app.voicenote` | Voice Recorder | disable-user |
| `com.samsung.android.voc` | Samsung Members | disable-user |
| `com.samsung.android.app.reminder` | Samsung Reminder | disable-user |
| `com.sec.android.app.popupcalculator` | Calculator | disable-user |
| `com.google.android.music` | Google Play Music | disable-user |
| `com.google.android.videos` | Google TV / Play Movies | disable-user |
| `com.microsoft.office.officehubrow` | Microsoft Office hub | uninstall -k |
| `com.google.android.apps.docs` | Google Drive | uninstall -k |
| `com.google.android.apps.photos` | Google Photos (Samsung Gallery stays) | disable-user |
| `com.facebook.appmanager` | Facebook App Manager (preload helper) | uninstall -k |
| `com.facebook.services` | Facebook Services (preload helper) | uninstall -k |
| `com.facebook.system` | Facebook App Installer (preload helper) | uninstall -k |
| `android.autoinstalls.config.samsung` | Auto-installs promoted apps | uninstall -k |
| `com.aura.oobe.samsung.gl` | AppCloud / Aura (installs promoted apps) | uninstall -k |
| `com.microsoft.skydrive` | OneDrive | uninstall -k |
| `com.google.android.apps.tachyon` | Google Duo/Meet | uninstall -k |
| `com.google.android.projection.gearhead` | Android Auto | uninstall -k |
| `com.google.android.apps.maps` | Google Maps | uninstall -k |
| `com.google.android.gm` | Gmail | uninstall -k |
| `com.samsung.android.game.gametools` | Game Tools | uninstall -k |
| `com.samsung.android.game.gos` | Game Optimizing Service | uninstall -k |
| `com.samsung.android.livestickers` | AR/live stickers | uninstall -k |
| `com.samsung.android.themestore` | Galaxy Themes | uninstall -k |
| `com.sec.android.easyMover.Agent` | Smart Switch agent | uninstall -k |
| `com.samsung.android.mdx.kit` | Link to Windows kit | uninstall -k |
| `com.samsung.android.mdx.quickboard` | Media/devices panel | uninstall -k |
| `com.samsung.android.app.watchmanagerstub` | Galaxy Wearable stub | uninstall -k |
| `com.sec.android.app.billing` | Samsung Checkout | uninstall -k |
| `com.diotek.sec.lookup.dictionary` | Dictionary | uninstall -k |
| `com.samsung.android.privateshare` | Private Share | uninstall -k |
| `com.sec.android.app.samsungapps` | Galaxy Store (Play Store stays) | uninstall -k |
| `com.sec.android.widgetapp.samsungapps` | Galaxy Store widget | uninstall -k |
| `com.samsung.android.ipsgeofence` | Samsung geofence service | disable-user |

**Left alone on purpose** (they share the core system ID or other features depend on them): Bixby settings, the keyboard's sticker center, the Smart Switch assistant, the preload installer, Knox components, Device care, and the Galaxy/Google update services.
