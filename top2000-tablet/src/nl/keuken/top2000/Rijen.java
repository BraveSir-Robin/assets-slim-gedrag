package nl.keuken.top2000;

import android.content.Context;
import android.content.Intent;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** The rows of the scrolling list: all that follows, down to number 1, then what has been played, the latest first. */
public class Rijen extends RemoteViewsService {
    @Override public RemoteViewsFactory onGetViewFactory(Intent in) {
        return new Fabriek(getApplicationContext(), in.getFloatExtra("s", 1), in.getIntExtra("rand", 6), in.getBooleanExtra("smal", false));
    }

    private static final class Rij { final Lijst.Nummer n; final long op; Rij(Lijst.Nummer n) { this.n = n; this.op = n == null ? 0 : n.op; } }

    static final class Fabriek implements RemoteViewsFactory {
        private final Context c; private final float s; private final int rand; private final boolean smal;
        private List<Rij> rijen = new ArrayList<Rij>();
        private String vandaag = "";

        Fabriek(Context c, float s, int rand, boolean smal) { this.c = c; this.s = s; this.rand = rand; this.smal = smal; }

        @Override public void onDataSetChanged() { vul(System.currentTimeMillis()); }

        void vul(long nu) {
            List<Rij> uit = new ArrayList<Rij>(2001);
            synchronized (Widget.class) {
                List<Lijst.Nummer> alles = Widget.lijst(c), straks = Lijst.vanaf(alles, Widget.live(c), nu);
                for (int i = 1; i < straks.size(); i++) uit.add(new Rij(straks.get(i)));
                int geweest = alles.size() - straks.size();
                if (geweest > 0) uit.add(new Rij(null));
                for (int i = geweest - 1; i >= 0; i--) uit.add(new Rij(alles.get(i)));
            }
            vandaag = dag(nu);
            rijen = uit;
        }

        private static String dag(long t) { return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date(t)); }

        @Override public RemoteViews getViewAt(int i) {
            List<Rij> nu = rijen;
            if (i < 0 || i >= nu.size()) return getLoadingView();
            Rij rij = nu.get(i);
            float d = c.getResources().getDisplayMetrics().density;
            if (rij.n == null) {
                RemoteViews k = new RemoteViews(c.getPackageName(), R.layout.kopje);
                k.setTextViewTextSize(R.id.kopje, TypedValue.COMPLEX_UNIT_DIP, 15 * s);
                return k;
            }
            RemoteViews r = new RemoteViews(c.getPackageName(), R.layout.rij);
            r.setViewPadding(R.id.rij, 0, Math.round(rand * d), 0, Math.round(rand * d));
            Beeld.tekst(r, R.id.nummer, String.valueOf(rij.n.plek), (smal ? 13 : 15) * s);
            Beeld.tekst(r, R.id.titel, rij.n.titel, (smal ? 14 : 16) * s);
            Beeld.tekst(r, R.id.artiest, rij.n.artiest, (smal ? 13 : 14) * s);
            Beeld.tekst(r, R.id.tijd, new SimpleDateFormat(dag(rij.op).equals(vandaag) ? "HH:mm" : "EE HH:mm", new Locale("nl")).format(new Date(rij.op)), 14 * s);
            r.setInt(R.id.titel, "setMaxLines", smal ? 2 : 1);
            r.setViewVisibility(R.id.tijd, smal ? View.GONE : View.VISIBLE);
            return r;
        }

        @Override public int getCount() { return rijen.size(); }
        @Override public RemoteViews getLoadingView() { return new RemoteViews(c.getPackageName(), R.layout.leeg); }
        @Override public int getViewTypeCount() { return 2; }
        @Override public long getItemId(int i) { List<Rij> nu = rijen; return i < 0 || i >= nu.size() || nu.get(i).n == null ? 0 : nu.get(i).n.plek; }
        @Override public boolean hasStableIds() { return true; }
        @Override public void onCreate() { }
        @Override public void onDestroy() { }
    }
}
