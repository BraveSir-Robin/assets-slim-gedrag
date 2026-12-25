package nl.keuken.top2000;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/** The chart with NPO's planned times, moved along by the live track. No Android in here but org.json. */
final class Lijst {
    static final long MIN = 60000L;
    static final long START = 1798153200000L;          // 25 Dec 2026 00:00 in the Netherlands
    static final long OUDJAAR = START + 2 * 1440 * MIN; // 27 Dec: from here on New Year's look
    static final long EINDE = START + 7 * 1440 * MIN;   // 1 Jan 2027 00:00

    static final class Nummer {
        final int plek; final String titel, artiest; final long plan;
        long op;
        Nummer(int plek, String titel, String artiest, long plan) { this.plek = plek; this.titel = titel; this.artiest = artiest; this.plan = plan; this.op = plan; }
    }

    /** What the radio really played last. plek 0: not known. */
    static final class Live {
        final int plek; final long begin, eind;
        Live(int plek, long begin, long eind) { this.plek = plek; this.begin = begin; this.eind = eind; }
    }

    static List<Nummer> lees(String tekst) {
        List<Nummer> uit = new ArrayList<Nummer>(2000);
        for (String regel : tekst.split("\n")) {
            String[] d = regel.split("\t");
            if (d.length == 4) uit.add(new Nummer(Integer.parseInt(d[0]), d[1], d[2], Long.parseLong(d[3].trim()) * 1000));
        }
        return uit;
    }

    private static final Pattern PLEK = Pattern.compile("^#(\\d{1,4}):");
    private static final Pattern TIJD = Pattern.compile("^(\\d{4})-(\\d\\d)-(\\d\\d)T(\\d\\d):(\\d\\d):(\\d\\d)");

    /** The site gives Dutch local time with no zone. In these days that is always UTC+1. */
    static long tijd(String s) {
        Matcher m = TIJD.matcher(s);
        if (!m.find()) return -1;
        java.util.Calendar c = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("GMT+1"));
        c.clear();
        c.set(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)) - 1, Integer.parseInt(m.group(3)), Integer.parseInt(m.group(4)), Integer.parseInt(m.group(5)), Integer.parseInt(m.group(6)));
        return c.getTimeInMillis();
    }

    static Live leesLive(String json, long nu) throws Exception {
        JSONArray rij = new JSONObject(json).getJSONArray("data");
        Live beste = new Live(0, 0, 0);
        for (int i = 0; i < rij.length(); i++) {
            JSONObject t = rij.getJSONObject(i);
            Matcher m = PLEK.matcher(t.optString("title"));
            if (!m.find()) continue;
            int plek = Integer.parseInt(m.group(1));
            long begin = tijd(t.optString("startdatetime")), eind = tijd(t.optString("enddatetime"));
            if (plek < 1 || plek > 2000 || begin < START || begin > nu + MIN || eind <= begin) continue;
            if (begin > beste.begin) beste = new Live(plek, begin, eind);
        }
        return beste;
    }

    /** The song on air at `nu` first, then what follows, each with its expected time. */
    static List<Nummer> vanaf(List<Nummer> lijst, Live live, long nu) {
        int van = live.plek > 0 ? 2000 - live.plek : 0;
        long vloer = 0;
        for (int i = van; i < lijst.size(); i++) {
            Nummer n = lijst.get(i);
            if (live.plek > 0 && i == van) { n.op = live.begin; vloer = live.eind; }
            else { n.op = Math.max(n.plan, vloer); vloer = n.op + 2 * MIN; }
        }
        int i = van;
        while (i + 1 < lijst.size() && lijst.get(i + 1).op <= nu) i++;
        return lijst.subList(i, lijst.size());
    }

    static boolean zeker(Nummer nu, Live live, long tijd) { return live.plek == nu.plek && tijd < live.eind + MIN; }

    private Lijst() {}
}
