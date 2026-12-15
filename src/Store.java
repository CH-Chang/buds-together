package io.github.budsmultipoint;

import android.content.*;
import android.content.pm.PackageManager;
import java.util.*;

final class Store {
    static final int DONE = 0, LINKED = 1, GONE = 2, FAILED = 3, ON = 4, OFF = 5;
    private static final int LIMIT = 60;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("app", 0); }

    static synchronized void log(Context c, int event) {
        long now = System.currentTimeMillis();
        List<String> lines = new ArrayList<>(lines(c));
        lines.add(0, now + " " + event);
        SharedPreferences.Editor e = prefs(c).edit();
        e.putString("log", String.join("\n", lines.subList(0, Math.min(LIMIT, lines.size()))));
        e.putInt("state", event);
        if (event == DONE) e.putLong("done", now);
        e.apply();
    }

    static List<long[]> events(Context c) {
        List<long[]> out = new ArrayList<>();
        for (String line : lines(c)) {
            String[] p = line.split(" ");
            out.add(new long[]{Long.parseLong(p[0]), Long.parseLong(p[1])});
        }
        return out;
    }

    private static List<String> lines(Context c) {
        String s = prefs(c).getString("log", "");
        return s.isEmpty() ? List.of() : List.of(s.split("\n"));
    }

    static void clear(Context c) { prefs(c).edit().remove("log").apply(); }

    static int state(Context c) { return prefs(c).getInt("state", GONE); }

    static void state(Context c, int state) { prefs(c).edit().putInt("state", state).apply(); }

    static boolean enabled(Context c) {
        return c.getPackageManager().getComponentEnabledSetting(receiver(c)) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
    }

    static void enable(Context c, boolean on) {
        c.getPackageManager().setComponentEnabledSetting(receiver(c),
            on ? PackageManager.COMPONENT_ENABLED_STATE_DEFAULT : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP);
        log(c, on ? ON : OFF);
    }

    private static ComponentName receiver(Context c) { return new ComponentName(c, BudsReceiver.class); }
}
