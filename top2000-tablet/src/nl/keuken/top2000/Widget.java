package nl.keuken.top2000;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.RemoteViews;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.List;
import javax.net.ssl.HttpsURLConnection;

public class Widget extends AppWidgetProvider {
    static final String TIK = "nl.keuken.top2000.TIK", VERVERS = "nl.keuken.top2000.VERVERS";
    private static final String BRON = "https://www.nporadio2.nl/api/tracks";
    private static List<Lijst.Nummer> lijst;
    private static String getoond = "";

    @Override public void onReceive(final Context c, Intent in) {
        String wat = in.getAction();
        if (AppWidgetManager.ACTION_APPWIDGET_DISABLED.equals(wat)) { wekker(c).cancel(tik(c)); return; }
        if (AppWidgetManager.ACTION_APPWIDGET_DELETED.equals(wat) || AppWidgetManager.ACTION_APPWIDGET_ENABLED.equals(wat)) return;
        if (ids(c).length == 0) return;
        teken(c);       // at once, by the plan and the last known track
        plan(c);        // before the net, so that a failure never stops the clock
        long nu = System.currentTimeMillis();
        if (nu < Lijst.START || nu >= Lijst.EINDE || AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED.equals(wat)) return;
        final BroadcastReceiver.PendingResult klaar = goAsync();
        new Thread(new Runnable() { @Override public void run() {
            try { haal(c); teken(c); }
            catch (Exception e) { Log.w("Top2000", "geen live-nummer: " + e); }
            finally { if (klaar != null) klaar.finish(); }
        } }).start();
    }

    private static int[] ids(Context c) { return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, Widget.class)); }
    private static AlarmManager wekker(Context c) { return (AlarmManager) c.getSystemService(Context.ALARM_SERVICE); }
    private static PendingIntent tik(Context c) { return PendingIntent.getBroadcast(c, 1, new Intent(c, Widget.class).setAction(TIK), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE); }

    /** Every minute during the chart. RTC, not RTC_WAKEUP: a sleeping tablet is left asleep and catches up when it wakes. */
    static void plan(Context c) {
        long nu = System.currentTimeMillis(), straks;
        if (nu < Lijst.START) straks = Math.min(Lijst.START, nu + 1440 * Lijst.MIN);
        else if (nu < Lijst.EINDE) straks = Math.min(Lijst.EINDE, (nu / Lijst.MIN + 1) * Lijst.MIN);
        else straks = nu + 1440 * Lijst.MIN;
        try { if (nu < Lijst.EINDE) { wekker(c).setExact(AlarmManager.RTC, straks, tik(c)); return; } }
        catch (SecurityException e) { Log.w("Top2000", "geen exacte wekker: " + e); }
        wekker(c).set(AlarmManager.RTC, straks, tik(c));
    }

    private static void haal(Context c) throws Exception {
        HttpsURLConnection v = (HttpsURLConnection) new URL(BRON).openConnection();
        try {
            v.setConnectTimeout(4000);
            v.setReadTimeout(4000);
            v.setUseCaches(false);
            if (v.getResponseCode() != 200) throw new IOException("status " + v.getResponseCode());
            Lijst.Live live = Lijst.leesLive(new String(alles(v.getInputStream()), "UTF-8"), System.currentTimeMillis());
            if (live.plek > 0) la(c).edit().putInt("plek", live.plek).putLong("begin", live.begin).putLong("eind", live.eind).apply();
        } finally { v.disconnect(); }
    }

    private static byte[] alles(InputStream in) throws IOException {
        try {
            ByteArrayOutputStream uit = new ByteArrayOutputStream();
            byte[] stuk = new byte[8192];
            for (int n; (n = in.read(stuk)) > 0;) { uit.write(stuk, 0, n); if (uit.size() > 2000000) throw new IOException("te groot"); }
            return uit.toByteArray();
        } finally { in.close(); }
    }

    private static SharedPreferences la(Context c) { return c.getSharedPreferences("live", Context.MODE_PRIVATE); }

    static int door(Context c) { return c.getSharedPreferences("stand", Context.MODE_PRIVATE).getInt("door", 0); }
    static void zetDoor(Context c, int door) { c.getSharedPreferences("stand", Context.MODE_PRIVATE).edit().putInt("door", door).apply(); teken(c); }

    static synchronized List<Lijst.Nummer> lijst(Context c) {
        try {
            if (lijst == null) lijst = Lijst.lees(new String(alles(c.getResources().openRawResource(R.raw.lijst)), "UTF-8"));
            return lijst;
        } catch (IOException e) { throw new IllegalStateException(e); }
    }

    static Lijst.Live live(Context c) { SharedPreferences l = la(c); return new Lijst.Live(l.getInt("plek", 0), l.getLong("begin", 0), l.getLong("eind", 0)); }

    static synchronized void teken(Context c) {
        List<Lijst.Nummer> lijst = lijst(c);
        Lijst.Live live = live(c);
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        long nu = System.currentTimeMillis();
        int door = door(c);
        for (int id : ids(c)) {
            Bundle o = m.getAppWidgetOptions(id);
            // Launchers give the room upright as min width x max height, on its side as max width x min height.
            int minW = maat(o, AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250), maxW = maat(o, AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, minW);
            int minH = maat(o, AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 180), maxH = maat(o, AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, minH);
            m.updateAppWidget(id, new RemoteViews(Beeld.maak(c, lijst, live, nu, maxW, minH, door, id), Beeld.maak(c, lijst, live, nu, minW, maxH, door, id)));
        }
        // The rows only when something in them moved, so that the list stays put under a finger.
        if (nu >= Lijst.START && nu < Lijst.EINDE) {
            List<Lijst.Nummer> rest = Lijst.vanaf(lijst, live, nu);
            String stand = rest.get(0).plek + "/" + (rest.size() > 1 ? rest.get(1).op / Lijst.MIN : 0) + "/" + ids(c).length;
            if (!stand.equals(getoond)) { getoond = stand; m.notifyAppWidgetViewDataChanged(ids(c), R.id.lijst); }
        }
    }

    private static int maat(Bundle o, String sleutel, int anders) { int x = o == null ? 0 : o.getInt(sleutel); return x > 0 ? x : anders; }
}
