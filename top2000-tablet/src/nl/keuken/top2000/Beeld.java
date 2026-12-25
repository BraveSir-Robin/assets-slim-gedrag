package nl.keuken.top2000;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Draws the widget for a room of w x h dp. door: how see-through the ground is, 0 to 100. */
final class Beeld {
    static final String SITE = "https://www.nporadio2.nl/top2000#chart";

    static RemoteViews maak(Context c, List<Lijst.Nummer> lijst, Lijst.Live live, long nu, int w, int h, int door) {
        boolean eve = nu >= Lijst.OUDJAAR;
        if (nu < Lijst.START || nu >= Lijst.EINDE) return bericht(c, nu, eve, w, h, door);

        List<Lijst.Nummer> nummers = Lijst.vanaf(lijst, live, nu);
        Lijst.Nummer op = nummers.get(0);
        boolean klein = h < 200, naast = !klein && w >= 480 && w > h * 1.25f, smal = !klein && !naast && w < 320;
        if (klein && w >= 480 && h >= 150) { klein = false; naast = true; }
        float s = klein ? grens(Math.min(w / 200f, h / 165f), 0.62f, 1.3f) : naast ? grens(Math.min(w / 560f, h / 270f), 0.7f, 2.2f) : smal ? grens(Math.min(w / 190f, h / 380f), 0.75f, 1.5f) : grens(Math.min(w / 370f, h / 400f), 0.8f, 2.2f);

        RemoteViews v = new RemoteViews(c.getPackageName(), klein ? R.layout.klein : naast ? R.layout.naast : smal ? R.layout.smal : R.layout.breed);
        basis(c, v, eve, s, klein && h < 130 ? 10 : 16, door);
        v.setTextViewText(R.id.kop, w < 260 ? (Lijst.zeker(op, live, nu) ? "Nu" : "Rond nu") : Lijst.zeker(op, live, nu) ? "Top 2000, nu" : "Top 2000, rond nu");
        tekst(v, R.id.nummer, String.valueOf(op.plek), (klein && h < 130 ? 32 : smal || klein ? 40 : 54) * s);
        tekst(v, R.id.titel, op.titel, 19 * s);
        tekst(v, R.id.artiest, op.artiest, 16 * s);
        if (klein && h < 150) v.setInt(R.id.titel, "setMaxLines", 1);
        kunst(c, v, eve, (int) ((smal || klein ? 44 : 72) * s));

        if (klein) {
            tekst(v, R.id.straks, nummers.size() > 1 ? "Straks " + nummers.get(1).titel : "De laatste!", 15 * s);
            if (h < 130) v.setViewVisibility(R.id.straks, View.GONE);
            return v;
        }
        boolean weg = h >= 230;
        v.setViewVisibility(R.id.weg, weg ? View.VISIBLE : View.GONE);
        v.setProgressBar(R.id.balk, 2000, 2001 - op.plek, false);
        tekst(v, R.id.nog, op.plek > 1 ? "Nog " + (op.plek - 1) + " te gaan" : "De nummer 1", 14 * s);

        float vol = h - 32, held = naast ? 0 : Math.max(32, 16 * s * 1.2f) + (smal ? 48 * s + 70 * s : 76 * s) + (weg ? 21 + 17 * s : 0) + 10;
        int rijen = Math.max(1, Math.min(12, (int) ((vol - held - 8) / ((smal ? 62 : 47) * s))));
        v.setImageViewResource(R.id.vak, eve ? R.drawable.eve_vak : R.drawable.kerst_vak);
        v.setInt(R.id.vak, "setImageAlpha", 255 - door * 255 * 7 / 1000);   // the list stays a little more solid, so that it reads on a busy photo
        v.removeAllViews(R.id.lijst);
        SimpleDateFormat klok = new SimpleDateFormat("HH:mm", Locale.US);
        for (int i = 1; i <= rijen && i < nummers.size(); i++) {
            Lijst.Nummer n = nummers.get(i);
            RemoteViews r = new RemoteViews(c.getPackageName(), R.layout.rij);
            tekst(r, R.id.nummer, String.valueOf(n.plek), 15 * s);
            tekst(r, R.id.titel, n.titel, 16 * s);
            tekst(r, R.id.artiest, n.artiest, 14 * s);
            tekst(r, R.id.tijd, klok.format(new Date(n.op)), 14 * s);
            if (smal) r.setInt(R.id.titel, "setMaxLines", 2);
            if (smal) r.setViewVisibility(R.id.tijd, View.GONE);
            v.addView(R.id.lijst, r);
        }
        if (nummers.size() == 1) {
            RemoteViews r = new RemoteViews(c.getPackageName(), R.layout.rij);
            tekst(r, R.id.titel, "Dit is de laatste!", 18 * s);
            r.setInt(R.id.titel, "setMaxLines", 2);
            v.addView(R.id.lijst, r);
        }
        return v;
    }

    private static RemoteViews bericht(Context c, long nu, boolean eve, int w, int h, int door) {
        float s = grens(Math.min(w / 300f, h / 220f), 0.6f, 2.4f);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.bericht);
        basis(c, v, eve, s, 16, door);
        v.setTextViewText(R.id.kop, "Top 2000");
        tekst(v, R.id.titel, nu < Lijst.START ? "Start 25 december" : nu < Lijst.EINDE + 14 * 1440 * Lijst.MIN ? "Gelukkig nieuwjaar!" : "Tot december", 28 * s);
        v.setImageViewResource(R.id.kunst, eve ? R.drawable.vuurwerk : R.drawable.boom);
        return v;
    }

    private static void basis(Context c, RemoteViews v, boolean eve, float s, int rand, int door) {
        v.setImageViewResource(R.id.grond, eve ? R.drawable.eve_grond : R.drawable.kerst_grond);
        v.setInt(R.id.grond, "setImageAlpha", 255 - door * 255 / 100);
        int p = Math.round(rand * c.getResources().getDisplayMetrics().density);
        v.setViewPadding(R.id.alles, p, p, p, p);
        // A tap anywhere but on refresh opens the whole chart on the station's site.
        Intent site = new Intent(Intent.ACTION_VIEW, Uri.parse(SITE)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        v.setOnClickPendingIntent(R.id.alles, PendingIntent.getActivity(c, 3, site, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        v.setTextViewTextSize(R.id.kop, TypedValue.COMPLEX_UNIT_DIP, 16 * s);
        v.setOnClickPendingIntent(R.id.ververs, PendingIntent.getBroadcast(c, 2, new Intent(c, Widget.class).setAction(Widget.VERVERS), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
    }

    private static void kunst(Context c, RemoteViews v, boolean eve, int dp) {
        v.setImageViewResource(R.id.kunst, eve ? R.drawable.vuurwerk : R.drawable.boom);
        int px = Math.round(dp * c.getResources().getDisplayMetrics().density);
        v.setInt(R.id.kunst, "setMaxWidth", px);
        v.setInt(R.id.kunst, "setMaxHeight", px);
    }

    private static void tekst(RemoteViews v, int id, String t, float dp) {
        v.setTextViewText(id, t);
        v.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_DIP, dp);
    }

    private static float grens(float x, float laag, float hoog) { return Math.max(laag, Math.min(hoog, x)); }

    private Beeld() {}
}
