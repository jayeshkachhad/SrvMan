package com.wilerhub.x;


import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
// WorkManager imports for scheduling
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
// Time utility for the 30-minute interval
import java.util.concurrent.TimeUnit;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.lifecycle.Observer;

import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import androidx.work.Data;

public class ApiCheckActivity extends AppCompatActivity {
    TextView terminalOutput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_api_check);

        terminalOutput = findViewById(R.id.terminalOutput);
        Button btnStart = findViewById(R.id.btnStart);
        Button btnStop = findViewById(R.id.btnStop);
        Button btnCheck = findViewById(R.id.btnCheck);

        btnCheck.setOnClickListener(v -> {
            updateTerminal("Manual override: Initiating instant probe...");

            // Create a one-time request
            OneTimeWorkRequest instantRequest = new OneTimeWorkRequest.Builder(ApiCheckWorker.class)
                    .build();

            // Enqueue it
            WorkManager.getInstance(this).enqueue(instantRequest);

            // Optional: Observe the status to print "Success" in your terminal
            WorkManager.getInstance(this).getWorkInfoByIdLiveData(instantRequest.getId())
                    .observe(this, workInfo -> {
                        if (workInfo != null && workInfo.getState().isFinished()) {
                            // Check if the worker sent back error data
                            Data data = workInfo.getOutputData();
                            String errors = data.getString("error_log");

                            if (errors != null && !errors.isEmpty()) {
                                updateTerminalError(errors);
                            } else {
                                updateTerminal("All systems operational. Status 200 confirmed.");
                            }
                        }
                    });
        });

        btnStart.setOnClickListener(v -> {
            startMonitoring();
            updateTerminal("Initiating background sequence...");
        });

        btnStop.setOnClickListener(v -> {
            WorkManager.getInstance(this).cancelUniqueWork("BackendCheck");
            updateTerminal("Monitoring terminated.");
        });
    }

     private void updateTerminal(String msg) {
        String timestamp = new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date());
        terminalOutput.append("\n[" + timestamp + "] root@server:~$ " + msg);

        // Auto-scroll to bottom
        final ScrollView scrollView = (ScrollView) terminalOutput.getParent();
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }

    private void updateTerminalError(String errorMsg) {
        String timestamp = "[" + new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date()) + "] ";
        String prefix = "root@server:~$ ERROR_DETECTED:\n";
        String fullMsg = "\n" + timestamp + prefix + errorMsg;

        SpannableString spannable = new SpannableString(fullMsg);

        // Find the start of the error message to color it red
        int errorStart = fullMsg.indexOf(prefix);
        spannable.setSpan(
                new ForegroundColorSpan(Color.RED),
                errorStart,
                fullMsg.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );

        terminalOutput.append(spannable);

        // Auto-scroll
        final ScrollView scrollView = (ScrollView) terminalOutput.getParent();
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }

    private void startMonitoring() {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(ApiCheckWorker.class, 1, TimeUnit.MINUTES)
                .build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork("BackendCheck", ExistingPeriodicWorkPolicy.KEEP, request);
    }
}