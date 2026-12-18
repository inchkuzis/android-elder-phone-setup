package am.family.guard;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.app.admin.DevicePolicyManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.UserManager;
import java.util.Calendar;

/**
 * Keeps the lock-down in force: user restrictions, every volume at max, ringer normal,
 * Do Not Disturb off, Wi-Fi on. Re-checks on every volume/Wi-Fi/DND change and once a minute.
 * Lifts only the install lock 02:00-05:00 so Play Store auto-updates (WhatsApp) keep working.
 */
public class GuardService extends Service {
    static final String[] RESTRICTIONS = {
        UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES, UserManager.DISALLOW_UNINSTALL_APPS,
        UserManager.DISALLOW_FACTORY_RESET, UserManager.DISALLOW_CONFIG_LOCALE,
        UserManager.DISALLOW_ADD_USER, UserManager.DISALLOW_SAFE_BOOT,
        UserManager.DISALLOW_APPS_CONTROL, UserManager.DISALLOW_AIRPLANE_MODE,
        UserManager.DISALLOW_CONFIG_WIFI, UserManager.DISALLOW_CONFIG_MOBILE_NETWORKS,
        UserManager.DISALLOW_CONFIG_TETHERING, UserManager.DISALLOW_CONFIG_PRIVATE_DNS,
        UserManager.DISALLOW_CONFIG_DATE_TIME,
    };
    static final int[] STREAMS = {
        AudioManager.STREAM_RING, AudioManager.STREAM_NOTIFICATION, AudioManager.STREAM_ALARM,
        AudioManager.STREAM_MUSIC, AudioManager.STREAM_VOICE_CALL,
    };
    static final int UPDATE_FROM = 2, UPDATE_TO = 5; // hours, local time
    static final int NIGHT_FROM = 23, NIGHT_TO = 7;  // media volume is not raised in these hours
    static final long RESTORE_AFTER = 30 * 60_000;   // lowered volume / silent / DND return after this

    private final Handler handler = new Handler();
    private final Runnable tick = new Runnable() {
        @Override public void run() { enforce(GuardService.this); handler.postDelayed(this, 60_000); }
    };
    private final BroadcastReceiver onChange = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { handler.postDelayed(() -> enforce(c), 300); }
    };

    static void start(Context c) { c.startForegroundService(new Intent(c, GuardService.class)); }

    static SharedPreferences prefs(Context c) {
        return c.createDeviceProtectedStorageContext().getSharedPreferences("guard", MODE_PRIVATE);
    }

    /** Locked unless the caregiver turned it off or unlocked it for a while. */
    static boolean locked(Context c) {
        SharedPreferences p = prefs(c);
        return !p.getBoolean("off", false) && System.currentTimeMillis() > p.getLong("unlockedUntil", 0);
    }

    static void enforce(Context c) {
        DevicePolicyManager dpm = c.getSystemService(DevicePolicyManager.class);
        ComponentName admin = new ComponentName(c, AdminReceiver.class);
        boolean lock = locked(c);
        // Restrictions need device owner; volume/DND/Wi-Fi below work without it (targetSdk 28).
        if (dpm.isDeviceOwnerApp(c.getPackageName())) {
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            boolean updateWindow = hour >= UPDATE_FROM && hour < UPDATE_TO;
            for (String r : RESTRICTIONS) set(dpm, admin, r, lock);
            set(dpm, admin, UserManager.DISALLOW_INSTALL_APPS, lock && !updateWindow);
            dpm.setStatusBarDisabled(admin, lock && prefs(c).getBoolean("blockPanel", false));
        }
        if (!lock) return;

        AudioManager am = c.getSystemService(AudioManager.class);
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        long now = System.currentTimeMillis();
        boolean night = isNight();
        try {
            boolean dnd = nm.isNotificationPolicyAccessGranted()
                && nm.getCurrentInterruptionFilter() != NotificationManager.INTERRUPTION_FILTER_ALL;
            if (due(c, "dnd", dnd, now)) nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL);
            if (due(c, "ringer", am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL, now))
                am.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
        } catch (SecurityException ignored) { } // no DND access yet: volumes below still apply
        for (int s : STREAMS) {
            int max = am.getStreamMaxVolume(s);
            boolean low = am.getStreamVolume(s) < max;
            // Media is left alone at night (no loud videos at 3 a.m.); its timer keeps running.
            if (due(c, "vol" + s, low, now) && !(s == AudioManager.STREAM_MUSIC && night))
                am.setStreamVolume(s, max, 0);
        }
        WifiManager wifi = c.getSystemService(WifiManager.class);
        if (!wifi.isWifiEnabled()) wifi.setWifiEnabled(true);
    }

    static boolean isNight() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return h >= NIGHT_FROM || h < NIGHT_TO;
    }

    /**
     * True once `key` has been "off normal" for RESTORE_AFTER. Remembers when it first went
     * off normal; forgets as soon as it is back to normal.
     */
    static boolean due(Context c, String key, boolean offNormal, long now) {
        SharedPreferences p = prefs(c);
        long since = p.getLong("since_" + key, 0);
        if (!offNormal) { if (since != 0) p.edit().remove("since_" + key).apply(); return false; }
        if (since == 0) { p.edit().putLong("since_" + key, now).apply(); return false; }
        if (now - since < RESTORE_AFTER) return false;
        p.edit().remove("since_" + key).apply();
        return true;
    }

    private static void set(DevicePolicyManager dpm, ComponentName a, String r, boolean on) {
        if (on) dpm.addUserRestriction(a, r); else dpm.clearUserRestriction(a, r);
    }

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("guard", "Guard", NotificationManager.IMPORTANCE_MIN));
        Notification n = new Notification.Builder(this, "guard")
            .setSmallIcon(android.R.drawable.ic_lock_lock).setContentTitle("Guard").build();
        startForeground(1, n);
        IntentFilter f = new IntentFilter("android.media.VOLUME_CHANGED_ACTION");
        f.addAction(AudioManager.RINGER_MODE_CHANGED_ACTION);
        f.addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED);
        f.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        registerReceiver(onChange, f);
        handler.post(tick);
    }

    @Override public int onStartCommand(Intent i, int flags, int id) { enforce(this); return START_STICKY; }
    @Override public void onDestroy() { unregisterReceiver(onChange); handler.removeCallbacksAndMessages(null); }
    @Override public IBinder onBind(Intent i) { return null; }
}
