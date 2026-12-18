package am.family.guard;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;

/**
 * Asks the launcher to pin a big contact button. Started from ADB:
 * am start -n am.family.guard/.ShortcutActivity --es name Диана --es number 0... --es kind call|whatsapp --ei color 0xFF2E7D32
 * The launcher shows "Add to Home screen"; nothing is added without that tap.
 */
public class ShortcutActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Intent in = getIntent();
        String name = in.getStringExtra("name"), number = in.getStringExtra("number"), kind = in.getStringExtra("kind");
        int color = in.getIntExtra("color", 0xFF1565C0);
        if (name != null && number != null) {
            Intent action = "whatsapp".equals(kind)
                // wa.me wants the international number without + or 00
                ? new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + number.replaceAll("[^0-9]", "").replaceFirst("^00", "")))
                    .setPackage("com.whatsapp")
                : new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(number)));
            ShortcutInfo s = new ShortcutInfo.Builder(this, kind + ":" + name)
                .setShortLabel(name).setIcon(Icon.createWithAdaptiveBitmap(icon(name, color, "whatsapp".equals(kind))))
                .setIntent(action.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)).build();
            ShortcutManager sm = getSystemService(ShortcutManager.class);
            boolean pinned = false;
            for (ShortcutInfo x : sm.getPinnedShortcuts()) pinned |= x.getId().equals(s.getId());
            if (pinned) sm.updateShortcuts(java.util.Collections.singletonList(s)); // new icon/label/number in place
            else sm.requestPinShortcut(s, null);
        }
        finish();
    }

    /** Full-color tile with the first letter; a small phone/WhatsApp mark under it. */
    private static Bitmap icon(String name, int color, boolean whatsapp) {
        int n = 288; // adaptive icon: 108dp canvas, letter kept in the central 72dp
        Bitmap bmp = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        c.drawRect(0, 0, n, n, p);
        p.setColor(Color.WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(n * 0.36f);
        p.setFakeBoldText(true);
        c.drawText(name.substring(0, 1).toUpperCase(), n / 2f, n * 0.56f, p);
        p.setTextSize(n * 0.085f);
        c.drawText(whatsapp ? "WhatsApp" : "\u260E", n / 2f, n * 0.70f, p);
        return bmp;
    }
}
