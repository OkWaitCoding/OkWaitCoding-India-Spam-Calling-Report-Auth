package com.spamreporter;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class ReportActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        String number = getIntent().getStringExtra("number");
        long time = getIntent().getLongExtra("time", System.currentTimeMillis());

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 40, 40, 40);
        box.setFitsSystemWindows(true);

        TextView title = new TextView(this);
        title.setTextSize(20);
        title.setText("Report " + number);
        if (System.currentTimeMillis() - time > 3L * 24 * 60 * 60 * 1000)
            title.append("\nOlder than 3 days: it may be rejected.");

        Spinner category = new Spinner(this);
        category.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"loan", "insurance", "credit card", "property", "investment", "marketing"}));

        EditText company = new EditText(this);
        company.setHint("Company named by caller (optional)");

        Button send = new Button(this);
        send.setText("Block and report");
        send.setOnClickListener(v -> {
            Store.setBlocked(this, number, true);
            String body = Complaint.sms((String) category.getSelectedItem(),
                    company.getText().toString(), number, time);
            try {
                startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:1909"))
                        .putExtra("sms_body", body));
                Toast.makeText(this, "Blocked. Now tap Send.", Toast.LENGTH_LONG).show();
                finish();
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Blocked, but no SMS app was found.", Toast.LENGTH_LONG).show();
            }
        });

        Button block = new Button(this);
        block.setText("Block only");
        block.setOnClickListener(v -> { Store.setBlocked(this, number, true); finish(); });

        box.addView(title);
        box.addView(category);
        box.addView(company);
        box.addView(send);
        box.addView(block);
        setContentView(box);
    }
}
