package am.family.guard;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;

/** Device-owner receiver; also starts the guard after boot and after an update of this app. */
public class AdminReceiver extends DeviceAdminReceiver {
    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        GuardService.start(c);
    }
}
