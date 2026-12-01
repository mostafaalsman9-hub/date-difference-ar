package com.mostafa.datediff;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final Calendar from = Calendar.getInstance(), to = Calendar.getInstance();
    Button fromBtn, toBtn;
    TextView diffOut, addOut;
    EditText days;
    final SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    long epochDay(Calendar c) {
        Calendar u = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        u.clear();
        u.set(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        return Math.round(u.getTimeInMillis() / 86400000.0);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Date Difference", "الفرق بين تاريخين"));
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(16), dp(20), dp(16));
        sv.addView(root);

        TextView h1 = new TextView(this);
        h1.setText(t("Difference between two dates", "الفرق بين تاريخين"));
        h1.setTextSize(18);
        root.addView(h1);
        LinearLayout row = new LinearLayout(this);
        fromBtn = new Button(this);
        toBtn = new Button(this);
        fromBtn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { pick(from); } });
        toBtn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { pick(to); } });
        row.addView(fromBtn, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(toBtn, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(row);
        diffOut = new TextView(this);
        diffOut.setTextSize(18);
        diffOut.setGravity(Gravity.CENTER);
        diffOut.setPadding(0, dp(8), 0, dp(24));
        root.addView(diffOut);

        TextView h2 = new TextView(this);
        h2.setText(t("Add / subtract days from the first date", "إضافة / طرح أيام من التاريخ الأول"));
        h2.setTextSize(18);
        root.addView(h2);
        days = new EditText(this);
        days.setHint(t("Days (negative to subtract)", "عدد الأيام (بالسالب للطرح)"));
        days.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        root.addView(days);
        Button go = new Button(this);
        go.setText(t("Calculate date", "احسب التاريخ"));
        go.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { addDays(); } });
        root.addView(go);
        addOut = new TextView(this);
        addOut.setTextSize(20);
        addOut.setGravity(Gravity.CENTER);
        addOut.setPadding(0, dp(8), 0, 0);
        root.addView(addOut);
        setContentView(sv);
        refresh();
    }

    void pick(final Calendar c) {
        new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            public void onDateSet(DatePicker p, int y, int m, int d) { c.set(y, m, d); refresh(); }
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    void refresh() {
        fromBtn.setText(t("From: ", "من: ") + df.format(from.getTime()));
        toBtn.setText(t("To: ", "إلى: ") + df.format(to.getTime()));
        long d = epochDay(to) - epochDay(from);
        long ad = Math.abs(d);
        Calendar a = d >= 0 ? from : to, z = d >= 0 ? to : from;
        int years = z.get(Calendar.YEAR) - a.get(Calendar.YEAR);
        int months = z.get(Calendar.MONTH) - a.get(Calendar.MONTH);
        int dd = z.get(Calendar.DAY_OF_MONTH) - a.get(Calendar.DAY_OF_MONTH);
        if (dd < 0) {
            months--;
            Calendar prev = new GregorianCalendar(z.get(Calendar.YEAR), z.get(Calendar.MONTH), 1);
            prev.add(Calendar.MONTH, -1);
            dd += prev.getActualMaximum(Calendar.DAY_OF_MONTH);
        }
        if (months < 0) { years--; months += 12; }
        diffOut.setText(ad + t(" days", " يوم")
            + "\n" + (ad / 7) + t(" weeks and ", " أسبوع و ") + (ad % 7) + t(" days", " يوم")
            + "\n" + years + t(" years, ", " سنة، ") + months + t(" months, ", " شهر، ") + dd + t(" days", " يوم")
            + (d < 0 ? "\n" + t("(second date is earlier)", "(التاريخ التاني أقدم)") : ""));
    }

    void addDays() {
        long n;
        try { n = Long.parseLong(days.getText().toString().trim()); } catch (Exception e) { addOut.setText(""); return; }
        if (Math.abs(n) > 3650000L) { addOut.setText(t("Number too large", "الرقم كبير قوي")); return; }
        Calendar c = (Calendar) from.clone();
        c.add(Calendar.DAY_OF_MONTH, (int) n);
        String[] dn = ar ? new String[]{"الأحد", "الاتنين", "التلات", "الأربع", "الخميس", "الجمعة", "السبت"} : new String[]{"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        addOut.setText(df.format(c.getTime()) + "\n" + dn[c.get(Calendar.DAY_OF_WEEK) - 1]);
    }
}
