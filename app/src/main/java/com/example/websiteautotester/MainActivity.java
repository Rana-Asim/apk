package com.example.websiteautotester;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private EditText urlInput, intervalInput;
    private TextView statusText, countText, resultText, timerText;
    private Button startButton, stopButton;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private boolean running = false;
    private int checks = 0;
    private int intervalSeconds = 30;
    private Runnable scheduledCheck;
    private long nextAt = 0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
    }

    private void buildUi() {
        int pad = dp(20);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(0xFFF4F6FA);

        TextView title = new TextView(this);
        title.setText("Website Auto Tester");
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(0xFF172033);
        root.addView(title);

        TextView intro = new TextView(this);
        intro.setText("Lightweight availability checks — this does not create browser pageviews or ad impressions.");
        intro.setTextSize(14);
        intro.setTextColor(0xFF526078);
        intro.setPadding(0, dp(8), 0, dp(20));
        root.addView(intro);

        addLabel(root, "Website URL");
        urlInput = new EditText(this);
        urlInput.setSingleLine(true);
        urlInput.setText("https://example.com");
        urlInput.setHint("https://yourwebsite.com");
        root.addView(urlInput, matchWrap());

        addLabel(root, "Check interval (seconds)");
        intervalInput = new EditText(this);
        intervalInput.setSingleLine(true);
        intervalInput.setInputType(2);
        intervalInput.setText("30");
        root.addView(intervalInput, matchWrap());

        statusText = makeText("Status: Stopped", 17, true);
        statusText.setPadding(0, dp(22), 0, dp(8));
        root.addView(statusText);

        countText = makeText("Checks completed: 0", 15, false);
        root.addView(countText);

        timerText = makeText("Next check: —", 15, false);
        timerText.setPadding(0, dp(6), 0, dp(6));
        root.addView(timerText);

        resultText = makeText("Result: Enter a URL and press Start.", 14, false);
        resultText.setPadding(0, dp(10), 0, dp(20));
        root.addView(resultText);

        startButton = new Button(this);
        startButton.setText("Start monitoring");
        root.addView(startButton, matchWrap());

        stopButton = new Button(this);
        stopButton.setText("Stop");
        stopButton.setEnabled(false);
        root.addView(stopButton, matchWrap());

        TextView note = makeText("Note: Checks use an HTTP HEAD request where supported. Use this only on websites you own or have permission to monitor. Android may pause checks when the app is closed or the phone is in battery-saving mode.", 12, false);
        note.setPadding(0, dp(22), 0, 0);
        root.addView(note);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);

        startButton.setOnClickListener(v -> startMonitoring());
        stopButton.setOnClickListener(v -> stopMonitoring());
    }

    private void startMonitoring() {
        String raw = urlInput.getText().toString().trim();
        if (!raw.startsWith("https://")) {
            Toast.makeText(this, "Please enter a valid HTTPS URL.", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            URL parsed = new URL(raw);
            if (parsed.getHost() == null || parsed.getHost().isEmpty()) throw new Exception();
        } catch (Exception e) {
            Toast.makeText(this, "Please enter a valid website URL.", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            intervalSeconds = Integer.parseInt(intervalInput.getText().toString().trim());
            if (intervalSeconds < 15 || intervalSeconds > 3600) throw new Exception();
        } catch (Exception e) {
            Toast.makeText(this, "Interval must be between 15 and 3600 seconds.", Toast.LENGTH_LONG).show();
            return;
        }
        checks = 0;
        running = true;
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        urlInput.setEnabled(false);
        intervalInput.setEnabled(false);
        statusText.setText("Status: Monitoring");
        performCheck();
    }

    private void performCheck() {
        if (!running) return;
        final String target = urlInput.getText().toString().trim();
        resultText.setText("Result: Checking availability…");
        executor.execute(() -> {
            long started = System.currentTimeMillis();
            int code = -1;
            String error = null;
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(target).openConnection();
                connection.setRequestMethod("HEAD");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setInstanceFollowRedirects(true);
                connection.setRequestProperty("User-Agent", "WebsiteAutoTester/1.0 (availability monitor)");
                code = connection.getResponseCode();
                if (code == 405 || code == 501) {
                    connection.disconnect();
                    connection = (HttpURLConnection) new URL(target).openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(10000);
                    connection.setReadTimeout(10000);
                    connection.setInstanceFollowRedirects(true);
                    connection.setRequestProperty("Range", "bytes=0-0");
                    connection.setRequestProperty("User-Agent", "WebsiteAutoTester/1.0 (availability monitor)");
                    code = connection.getResponseCode();
                }
            } catch (Exception e) {
                error = e.getClass().getSimpleName() + ": " + e.getMessage();
            } finally {
                if (connection != null) connection.disconnect();
            }
            final int responseCode = code;
            final String errorMessage = error;
            final long elapsed = System.currentTimeMillis() - started;
            handler.post(() -> {
                if (!running) return;
                checks++;
                countText.setText("Checks completed: " + checks);
                if (errorMessage == null) {
                    resultText.setText("Result: HTTP " + responseCode + " • " + elapsed + " ms");
                } else {
                    resultText.setText("Result: Connection failed • " + errorMessage);
                }
                nextAt = System.currentTimeMillis() + intervalSeconds * 1000L;
                scheduleNext();
            });
        });
    }

    private void scheduleNext() {
        if (scheduledCheck != null) handler.removeCallbacks(scheduledCheck);
        scheduledCheck = new Runnable() {
            @Override public void run() {
                if (!running) return;
                long remaining = nextAt - System.currentTimeMillis();
                if (remaining <= 0) {
                    timerText.setText("Next check: now");
                    performCheck();
                } else {
                    timerText.setText("Next check in: " + ((remaining + 999) / 1000) + "s");
                    handler.postDelayed(this, 1000);
                }
            }
        };
        handler.post(scheduledCheck);
    }

    private void stopMonitoring() {
        running = false;
        if (scheduledCheck != null) handler.removeCallbacks(scheduledCheck);
        statusText.setText("Status: Stopped");
        timerText.setText("Next check: —");
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        urlInput.setEnabled(true);
        intervalInput.setEnabled(true);
    }

    @Override protected void onDestroy() {
        stopMonitoring();
        executor.shutdownNow();
        super.onDestroy();
    }

    private void addLabel(LinearLayout root, String value) {
        TextView t = makeText(value, 14, true);
        t.setPadding(0, dp(12), 0, dp(4));
        root.addView(t);
    }
    private TextView makeText(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(0xFF263247);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }
    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
