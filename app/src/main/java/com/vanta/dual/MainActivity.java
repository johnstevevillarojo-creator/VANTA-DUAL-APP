package com.vanta.dual;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(8, 9, 12);
    private static final int PANEL = Color.rgb(22, 24, 31);
    private static final int WHITE = Color.rgb(245, 246, 248);
    private static final int MUTED = Color.rgb(145, 151, 163);
    private final List<AppEntry> apps = new ArrayList<>();
    private Spinner firstSpinner, secondSpinner;

    static class AppEntry {
        String label, packageName;
        AppEntry(String l, String p) { label = l; packageName = p; }
        @Override public String toString() { return label; }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        loadApps();
        buildUi();
    }

    private void loadApps() {
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found = getPackageManager().queryIntentActivities(query, 0);
        for (ResolveInfo info : found) {
            String pkg = info.activityInfo.packageName;
            if (!pkg.equals(getPackageName())) {
                String label = info.loadLabel(getPackageManager()).toString();
                apps.add(new AppEntry(label, pkg));
            }
        }
        Collections.sort(apps, Comparator.comparing(a -> a.label.toLowerCase()));
    }

    private void buildUi() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(26), dp(22), dp(22));
        page.setBackgroundColor(BG);

        page.addView(text("VANTA DUAL", 27, WHITE, true));
        TextView sub = text("DUAL-WINDOW WORKSPACE", 11, MUTED, true);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.topMargin = dp(5);
        page.addView(sub, subLp);

        TextView intro = text("Choose two apps for your split-screen session.", 14, MUTED, false);
        LinearLayout.LayoutParams introLp = new LinearLayout.LayoutParams(-1, -2);
        introLp.topMargin = dp(25);
        introLp.bottomMargin = dp(18);
        page.addView(intro, introLp);

        firstSpinner = addPicker(page, "WINDOW 01  /  TOP");
        secondSpinner = addPicker(page, "WINDOW 02  /  BOTTOM");

        Button launch = button("OPEN FIRST APP");
        LinearLayout.LayoutParams launchLp = new LinearLayout.LayoutParams(-1, dp(54));
        launchLp.topMargin = dp(25);
        page.addView(launch, launchLp);
        launch.setOnClickListener(v -> launchFirst());

        TextView how = text("HOW TO COMPLETE SPLIT SCREEN", 12, WHITE, true);
        LinearLayout.LayoutParams howLp = new LinearLayout.LayoutParams(-1, -2);
        howLp.topMargin = dp(30);
        page.addView(how, howLp);

        TextView steps = text("1. Tap OPEN FIRST APP.\n2. Open Android Recent Apps.\n3. Tap the first app's icon and choose Split screen (if available).\n4. Select the second app from Recents.\n\nAndroid controls split-screen availability. Some devices or apps may not support it.", 13, MUTED, false);
        steps.setLineSpacing(dp(5), 1f);
        LinearLayout.LayoutParams stepsLp = new LinearLayout.LayoutParams(-1, -2);
        stepsLp.topMargin = dp(12);
        page.addView(steps, stepsLp);

        TextView footer = text("VANTA  •  ANDROID MULTITASKING", 10, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(-1, -2);
        footerLp.topMargin = dp(24);
        page.addView(footer, footerLp);
        setContentView(page);
    }

    private Spinner addPicker(LinearLayout parent, String label) {
        TextView heading = text(label, 11, MUTED, true);
        LinearLayout.LayoutParams h = new LinearLayout.LayoutParams(-1, -2);
        h.topMargin = dp(12);
        parent.addView(heading, h);

        Spinner spinner = new Spinner(this);
        spinner.setPadding(dp(12), 0, dp(12), 0);
        spinner.setBackground(round(PANEL, 14));
        List<String> labels = new ArrayList<>();
        if (apps.isEmpty()) labels.add("No launchable apps found");
        else for (AppEntry a : apps) labels.add(a.label);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, labels) {
            @Override public View getView(int position, View convertView, android.view.ViewGroup group) {
                TextView t = (TextView) super.getView(position, convertView, group);
                t.setTextColor(WHITE); t.setTextSize(15); t.setPadding(dp(8), dp(8), dp(8), dp(8));
                return t;
            }
            @Override public View getDropDownView(int position, View convertView, android.view.ViewGroup group) {
                TextView t = (TextView) super.getDropDownView(position, convertView, group);
                t.setTextColor(WHITE); t.setBackgroundColor(PANEL); t.setPadding(dp(14), dp(12), dp(14), dp(12));
                return t;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(58));
        p.topMargin = dp(8);
        p.bottomMargin = dp(8);
        parent.addView(spinner, p);
        return spinner;
    }

    private void launchFirst() {
        if (apps.isEmpty()) {
            Toast.makeText(this, "No launchable apps found.", Toast.LENGTH_LONG).show();
            return;
        }
        int index = firstSpinner.getSelectedItemPosition();
        if (index < 0 || index >= apps.size()) return;
        AppEntry chosen = apps.get(index);
        Intent launch = getPackageManager().getLaunchIntentForPackage(chosen.packageName);
        if (launch == null) {
            Toast.makeText(this, "This app cannot be launched.", Toast.LENGTH_LONG).show();
            return;
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
        try { startActivity(launch); }
        catch (Exception e) {
            launch.removeFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
            try { startActivity(launch); }
            catch (Exception ignored) { Toast.makeText(this, "Could not open " + chosen.label, Toast.LENGTH_LONG).show(); }
        }
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label); b.setTextColor(Color.BLACK); b.setTextSize(13);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackground(round(WHITE, 16));
        return b;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        return d;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
