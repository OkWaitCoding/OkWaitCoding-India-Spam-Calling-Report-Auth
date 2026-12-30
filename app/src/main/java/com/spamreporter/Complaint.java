package com.spamreporter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Plain Java logic, so it can be tested without Android. */
final class Complaint {
    /** Last 10 digits, or null if there are fewer than 10. */
    static String normalise(String raw) {
        if (raw == null) return null;
        String d = raw.replaceAll("[^0-9]", "");
        return d.length() < 10 ? null : d.substring(d.length() - 10);
    }

    /** "description, number, dd/mm/yy" as expected by 1909. */
    static String sms(String category, String company, String number, long callTime) {
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yy", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
        String text = "Unsolicited " + category + " call";
        String c = company == null ? "" : company.replaceAll("[^A-Za-z0-9 ]", "").trim();
        if (!c.isEmpty()) text += " from " + c;
        return text + ", " + number + ", " + f.format(new Date(callTime));
    }
}
