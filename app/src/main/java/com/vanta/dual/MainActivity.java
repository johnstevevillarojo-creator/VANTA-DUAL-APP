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
import android.widget.ScrollView;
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
    private static final int MUTED = Color.rgb(160, 166, 178);

    private final List<AppEntry> apps = new ArrayList<>();
    private Spinner firstSpinner;
    private Spinner secondSpinner;

    static class AppEntry {
        final String label;
        final String packageName;

        AppEntry(String label, String packageName) {
            this.label = label;
            this.packageName = packageName;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        loadApps();
        buildUi();
    }

    private void loadApps() {
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found = getPackageManager().queryIntentActivities(query, 0);
        for (ResolveInfo info : found) {
            String packageName = info.activityInfo.packageName;
            if (!packageName.equals(getPackageName()) && !containsPackage(packageName)) {
                String label = info.loadLabel(getPackageManager()).toString();
                apps.add(new AppEntry(label, packageName));
            }
        }
        Collections.sort(apps, Comparator.comparing(a -> a.label.toLowerCase()));
    }

    private boolean containsPackage(String packageName) {
        for (AppEntry app : apps) {
            if (app.packageName.equals(packageName)) return true;
        }
        return false;
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(26), dp(22), dp(28));
        page.setBackgroundColor(BG);
        scroll.addView(page);

        page.addView(text("VANTA DUAL", 28, WHITE, true));
        TextView sub = text("DUAL-WINDOW WORKSPACE", 11, MUTED, true);
        addTop(page, sub, 5);

        TextView intro = text("Choose two different apps for your split-screen session.", 14, MUTED, false);
        addTop(page, intro, 25);

        firstSpinner = addPicker(page, "WINDOW 01  /  TOP");
        secondSpinner = addPicker(page, "WINDOW 02  /  BOTTOM");

        Button firstButton = button("1  •  OPEN FIRST APP");
        addButton(page, firstButton, 22);
        firstButton.setOnClickListener(v -> launchSelected(firstSpinner, "first"));

        Button secondButton = button("2  •  OPEN SECOND APP");
        addButton(page, secondButton, 10);
        secondButton.setOnClickListener(v -> launchSelected(secondSpinner, "second"));

        TextView guideTitle = text("HOW TO COMPLETE SPLIT SCREEN", 12, WHITE, true);
        addTop(page, guideTitle, 28);

        TextView steps = text(
                "1. Choose two different apps above.\n" +
                "2. Tap OPEN FIRST APP.\n" +
                "3. Open Android Recent Apps.\n" +
                "4. Tap the first app icon and choose Split screen (if your phone offers it).\n" +
                "5. Choose the second app in the other pane.\n\n" +
                "If your phone already shows the first app in split-screen, you can return here and tap OPEN SECOND APP.\n\n" +
                "IMPORTANT: Android and each app decide whether split-screen is supported. VANTA DUAL cannot force this system feature on every phone.",
                13, MUTED, false);
        steps.setLineSpacing(dp(5), 1f);
        addTop(page, steps, 12);

        TextView note = text("TIP  •  Try Chrome + Messages or another pair of apps that support multi-window.", 12, WHITE, false);
        note.setPadding(dp(14), dp(14), dp(14), dp(14));
        note.setBackground(round(PANEL, 14));
        addTop(page, note, 18);

        TextView footer = text("VANTA  •  ANDROID MULTITASKING", 10, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        addTop(page, footer, 24);

        setContentView(scroll);
    }

    private Spinner addPicker(LinearLayout parent, String label) {
        TextView heading = text(label, 11, MUTED, true);
        addTop(parent, heading, 12);

        Spinner spinner = new Spinner(this);
        spinner.setPadding(dp(12), 0, dp(12), 0);
        spinner.setBackground(round(PANEL, 14));

        List<String> labels = new ArrayList<>();
        if (apps.isEmpty()) labels.add("No launchable apps found");
        else for (AppEntry app : apps) labels.add(app.label);

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, labels) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup group) {
                TextView view = (TextView) super.getView(position, convertView, group);
                view.setTextColor(WHITE);
                view.setTextSize(15);
                view.setPadding(dp(8), dp(8), dp(8), dp(8));
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, android.view.ViewGroup group) {
                TextView view = (TextView) super.getDropDownView(position, convertView, group);
                view.setTextColor(WHITE);
                view.setBackgroundColor(PANEL);
                view.setPadding(dp(14), dp(12), dp(14), dp(12));
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(58));
        params.topMargin = dp(8);
        params.bottomMargin = dp(8);
        parent.addView(spinner, params);
        return spinner;
    }

    private void launchSelected(Spinner spinner, String slot) {
        if (apps.isEmpty()) {
            Toast.makeText(this, "No launchable apps found.", Toast.LENGTH_LONG).show();
            return;
        }

        int index = spinner.getSelectedItemPosition();
        if (index < 0 || index >= apps.size()) {
            Toast.makeText(this, "Please select an app for " + slot + " window.", Toast.LENGTH_LONG).show();
            return;
        }

        int otherIndex = (spinner == firstSpinner)
                ? secondSpinner.getSelectedItemPosition()
                : firstSpinner.getSelectedItemPosition();

        if (index == otherIndex) {
            Toast.makeText(this, "Choose two different apps for the two windows.", Toast.LENGTH_LONG).show();
            return;
        }

        AppEntry chosen = apps.get(index);
        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(chosen.packageName);
        if (launchIntent == null) {
            Toast.makeText(this, chosen.label + " cannot be launched from VANTA DUAL.", Toast.LENGTH_LONG).show();
            return;
        }

        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
        try {
            startActivity(launchIntent);
        } catch (Exception error) {
            launchIntent.removeFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
            try {
                startActivity(launchIntent);
            } catch (Exception ignored) {
                Toast.makeText(this, "Could not open " + chosen.label, Toast.LENGTH_LONG).show();
            }
        }
    }

    private void addTop(LinearLayout parent, View view, int marginTop) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(marginTop);
        parent.addView(view, params);
    }

    private void addButton(LinearLayout parent, Button button, int marginTop) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(54));
        params.topMargin = dp(marginTop);
        parent.addView(button, params);
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.BLACK);
        button.setTextSize(13);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setAllCaps(false);
        button.setBackground(round(WHITE, 16));
        return button;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
