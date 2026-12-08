package com.praktikum.consumingwebservices;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private static final String JSON_URL = "https://rama1232328-byte.github.io/json-rama/data/employee.json";
    private static final int INK = Color.rgb(23, 37, 61);
    private static final int MUTED = Color.rgb(102, 117, 139);
    private static final int BLUE = Color.rgb(37, 99, 235);
    private RequestQueue requestQueue;
    private LinearLayout employeeList;
    private TextView status;
    private ProgressBar progress;
    private Button reload;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestQueue = Volley.newRequestQueue(getApplicationContext());
        buildScreen();
        loadEmployees();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(18));
        root.setBackgroundColor(Color.rgb(248, 250, 252));

        TextView eyebrow = text("PRAKTIKUM ANDROID  •  PERTEMUAN 10", 12, MUTED, true);
        root.addView(eyebrow);
        TextView title = text("Data Karyawan", 30, INK, true);
        LinearLayout.LayoutParams titleParams = params(-2, -2);
        titleParams.topMargin = dp(10);
        root.addView(title, titleParams);
        TextView subtitle = text("Data JSON dimuat dari web service dengan Volley.", 14, MUTED, false);
        LinearLayout.LayoutParams subParams = params(-1, -2);
        subParams.topMargin = dp(6);
        root.addView(subtitle, subParams);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(14), dp(16), dp(14));
        header.setBackground(round(Color.WHITE, 16, Color.rgb(226, 232, 240)));
        LinearLayout.LayoutParams headerParams = params(-1, -2);
        headerParams.topMargin = dp(24);
        root.addView(header, headerParams);
        TextView section = text("DAFTAR PEGAWAI", 12, INK, true);
        header.addView(section, new LinearLayout.LayoutParams(0, -2, 1));
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleSmall);
        progress.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(BLUE));
        header.addView(progress, params(dp(20), dp(20)));

        status = text("Menghubungkan ke server…", 13, MUTED, false);
        LinearLayout.LayoutParams statusParams = params(-1, -2);
        statusParams.topMargin = dp(14);
        root.addView(status, statusParams);

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollParams.topMargin = dp(12);
        root.addView(scroll, scrollParams);
        employeeList = new LinearLayout(this);
        employeeList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(employeeList);

        reload = new Button(this);
        reload.setText("Muat ulang data");
        reload.setTextColor(Color.WHITE);
        reload.setAllCaps(false);
        reload.setTextSize(15);
        reload.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        reload.setBackground(round(BLUE, 14, BLUE));
        LinearLayout.LayoutParams buttonParams = params(-1, dp(52));
        buttonParams.topMargin = dp(12);
        root.addView(reload, buttonParams);
        reload.setOnClickListener(v -> loadEmployees());
        setContentView(root);
    }

    private void loadEmployees() {
        progress.setVisibility(View.VISIBLE);
        reload.setEnabled(false);
        status.setText("Mengambil data karyawan…");
        employeeList.removeAllViews();

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, JSON_URL, null,
                this::showEmployees,
                error -> {
                    progress.setVisibility(View.GONE);
                    reload.setEnabled(true);
                    status.setText("Data belum dapat dimuat. Periksa koneksi lalu coba lagi.");
                    TextView detail = text("Volley: " + error.getClass().getSimpleName(), 13, MUTED, false);
                    employeeList.addView(detail);
                });
        requestQueue.add(request);
    }

    private void showEmployees(JSONArray employees) {
        progress.setVisibility(View.GONE);
        reload.setEnabled(true);
        employeeList.removeAllViews();
        status.setText(employees.length() + " data berhasil dimuat");
        for (int i = 0; i < employees.length(); i++) {
            try {
                JSONObject employee = employees.getJSONObject(i);
                String id = employee.optString("employee_id", "-");
                String name = employee.optString("employee_name", "Tanpa nama");
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(16), dp(14), dp(16), dp(14));
                card.setBackground(round(Color.WHITE, 14, Color.rgb(226, 232, 240)));
                LinearLayout.LayoutParams cardParams = params(-1, -2);
                cardParams.bottomMargin = dp(10);
                employeeList.addView(card, cardParams);

                TextView employeeName = text(name, 16, INK, true);
                card.addView(employeeName);
                TextView employeeId = text("ID  " + id, 13, MUTED, false);
                LinearLayout.LayoutParams idParams = params(-2, -2);
                idParams.topMargin = dp(5);
                card.addView(employeeId, idParams);
            } catch (JSONException ignored) {
                // Abaikan baris yang bukan objek JSON.
            }
        }
        if (employees.length() == 0) {
            employeeList.addView(text("Belum ada data karyawan.", 14, MUTED, false));
        }
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable round(int color, int radius, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) requestQueue.cancelAll(this);
    }
}
