package am.family.guard;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.DateFormat;
import java.util.Date;

/** Caregiver screen: PIN, then unlock for 30 min / lock now / lock-down off / quick panel block. */
public class MainActivity extends Activity {
    // shortcut: PIN is compiled in; change it here and reinstall with `adb install -r -t`.
    static final String PIN = "0000";  // CHANGE before building: build.sh refuses 0000
    private static int wrong = 0;
    private static long blockedUntil = 0;

    private LinearLayout root;
    private TextView status;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        GuardService.start(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 96, 48, 48);
        setContentView(root);
        showPin();
    }

    private void showPin() {
        root.removeAllViews();
        TextView t = text("Guard: enter PIN", 26);
        EditText pin = new EditText(this);
        pin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin.setTextSize(30);
        pin.setGravity(Gravity.CENTER);
        Button ok = button("OK", () -> {
            if (System.currentTimeMillis() < blockedUntil) { t.setText("Too many tries. Wait 1 minute."); return; }
            if (PIN.equals(pin.getText().toString())) { wrong = 0; showAdmin(); return; }
            pin.setText("");
            if (++wrong >= 5) { wrong = 0; blockedUntil = System.currentTimeMillis() + 60_000; }
            t.setText("Wrong PIN");
        });
        root.addView(t); root.addView(pin); root.addView(ok);
    }

    private void showAdmin() {
        root.removeAllViews();
        SharedPreferences p = GuardService.prefs(this);
        status = text("", 20);
        root.addView(status);
        root.addView(button("Unlock for 30 minutes", () ->
            p.edit().putBoolean("off", false).putLong("unlockedUntil", System.currentTimeMillis() + 30 * 60_000).commit()));
        root.addView(button("Lock now", () ->
            p.edit().putBoolean("off", false).putLong("unlockedUntil", 0).commit()));
        root.addView(button("Lock-down OFF (until 'Lock now')", () ->
            p.edit().putBoolean("off", true).commit()));
        root.addView(button("Quick panel: block / allow", () ->
            p.edit().putBoolean("blockPanel", !p.getBoolean("blockPanel", false)).commit()));
        refresh();
    }

    private void refresh() {
        GuardService.enforce(this);
        SharedPreferences p = GuardService.prefs(this);
        long until = p.getLong("unlockedUntil", 0);
        String s = p.getBoolean("off", false) ? "Lock-down is OFF"
            : until > System.currentTimeMillis() ? "Unlocked until " + DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(until))
            : "Lock-down is ON";
        status.setText(s + "\nQuick panel: " + (p.getBoolean("blockPanel", false) ? "blocked" : "allowed"));
    }

    private TextView text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setPadding(0, 16, 0, 16);
        return t;
    }

    private Button button(String label, Runnable r) {
        Button b = new Button(this);
        b.setText(label); b.setTextSize(20); b.setAllCaps(false);
        b.setOnClickListener(v -> { r.run(); if (status != null) refresh(); });
        return b;
    }

    @Override protected void onStop() { super.onStop(); finish(); } // PIN asked again every time
}
