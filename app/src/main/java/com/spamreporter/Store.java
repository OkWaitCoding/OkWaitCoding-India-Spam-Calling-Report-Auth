package com.spamreporter;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Collections;

/** Everything stays on the phone. */
final class Store {
    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("store", Context.MODE_PRIVATE);
    }
    static Set<String> blocked(Context c) {
        return new HashSet<>(p(c).getStringSet("blocked", new HashSet<>()));
    }
    static void setBlocked(Context c, String number, boolean on) {
        Set<String> s = blocked(c);
        if (on) s.add(number); else s.remove(number);
        p(c).edit().putStringSet("blocked", s).apply();
    }
    static void addCall(Context c, String number, long time) {
        SharedPreferences.Editor e = p(c).edit().putLong("call_" + number, time);
        long cutoff = time - 7L * 24 * 60 * 60 * 1000;
        for (Map.Entry<String, ?> x : p(c).getAll().entrySet())
            if (x.getKey().startsWith("call_") && (Long) x.getValue() < cutoff) e.remove(x.getKey());
        e.apply();
    }
    /** Time -> number, newest first. */
    static Map<Long, String> recent(Context c) {
        Map<Long, String> out = new TreeMap<>(Collections.reverseOrder());
        for (Map.Entry<String, ?> x : p(c).getAll().entrySet())
            if (x.getKey().startsWith("call_")) out.put((Long) x.getValue(), x.getKey().substring(5));
        return out;
    }
}
