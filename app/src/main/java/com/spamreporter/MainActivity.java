package com.spamreporter;

import android.Manifest;
import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Map;

public class MainActivity extends Activity {
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(40, 40, 40, 40);
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(list);
        setContentView(scroll);
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        draw();
    }

    private void draw() {
        list.removeAllViews();
        RoleManager roles = getSystemService(RoleManager.class);
        if (roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) label("Call screening is ON");
        else button("Turn on call screening", v -> startActivityForResult(
                roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), 2));

        label("\nUnknown callers, last 7 days");
        for (Map.Entry<Long, String> e : Store.recent(this).entrySet()) {
            long time = e.getKey();
            String n = e.getValue();
            button(n + "  " + DateFormat.format("dd MMM, HH:mm", time), v -> startActivity(
                    new Intent(this, ReportActivity.class)
                            .putExtra("number", n).putExtra("time", time)));
        }

        label("\nBlocked (tap to unblock)");
        for (String n : Store.blocked(this))
            button(n, v -> { Store.setBlocked(this, n, false); draw(); });
    }

    private void label(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(18);
        list.addView(t);
    }

    private void button(String s, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setOnClickListener(l);
        list.addView(b);
    }
}
