package nl.keuken.top2000;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.app.PendingIntent;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

/** One screen with a button that puts the widget on the home screen. */
public class Start extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.start);
        findViewById(R.id.plaats).setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            boolean gelukt = false;
            try {   // Android 8 and later. By name, since this is built against an older SDK.
                Object m = AppWidgetManager.getInstance(Start.this);
                gelukt = (Boolean) AppWidgetManager.class.getMethod("requestPinAppWidget", ComponentName.class, Bundle.class, PendingIntent.class).invoke(m, new ComponentName(Start.this, Widget.class), null, null);
            } catch (Exception e) { gelukt = false; }
            if (!gelukt) Toast.makeText(Start.this, "Dit startscherm kan dat niet zelf. Volg de uitleg hieronder.", Toast.LENGTH_LONG).show();
        } });
        SeekBar schuif = (SeekBar) findViewById(R.id.schuif);   // steps of 5%
        schuif.setProgress(Widget.door(this) / 5);
        toon(Widget.door(this));
        schuif.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean zelf) { toon(p * 5); if (zelf) Widget.zetDoor(Start.this, p * 5); }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
    }

    private void toon(int door) { ((TextView) findViewById(R.id.stand)).setText("Achtergrond: " + (door == 0 ? "dicht" : door == 100 ? "helemaal doorzichtig" : door + "% doorzichtig")); }

    @Override protected void onResume() {
        super.onResume();
        sendBroadcast(new Intent(this, Widget.class).setAction(Widget.VERVERS));
    }
}
