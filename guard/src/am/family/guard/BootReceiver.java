package am.family.guard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Starts Guard after a reboot or an update of Guard. Kept separate from AdminReceiver, whose
 *  BIND_DEVICE_ADMIN guard did not let the boot broadcast through on this phone. */
public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) { GuardService.start(c); }
}
