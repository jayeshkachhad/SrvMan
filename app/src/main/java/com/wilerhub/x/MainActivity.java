package com.wilerhub.x;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

//import com.wilerhub.srvman.R;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private Button btn, start, stop, ping, resCheck, dbbkp;
    private TextView resultText, cpuText, ramText, storageText;
    private Spinner option;

    private ProgressBar cpuProgress, ramProgress, storageProgress;

    String selectedOP;

    private Handler refreshHandler = new Handler();
    private Runnable refreshRunnable;

    private String host = "31.97.61.125";
    private String pass = "Habibi##7889";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        option = findViewById(R.id.option);

        String[] languages = {"code-server", "xrdp", "nginx", "vsftpd", "pm2"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, languages);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        option.setAdapter(adapter);

        option.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Get the selected item text
                String selectedItem = parent.getItemAtPosition(position).toString();

                // Perform action (e.g., show a Toast)
                selectedOP = selectedItem;
//                Toast.makeText(MainActivity.this, "Selected: " + selectedItem, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Another interface callback
            }
        });

        resultText = findViewById(R.id.resultText);
        btn = findViewById(R.id.btn);
        start = findViewById(R.id.start);
        stop = findViewById(R.id.stop);
        resCheck = findViewById(R.id.resCheck);
        cpuText = findViewById(R.id.cpuText);
        ramText = findViewById(R.id.ramText);
        storageText = findViewById(R.id.storageText);

        cpuProgress = findViewById(R.id.cpuProgress);
        ramProgress = findViewById(R.id.ramProgress);
        storageProgress = findViewById(R.id.storageProgress);
        dbbkp = findViewById(R.id.dbbkp);

        resCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                startMonitoring();

            }
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                System.out.println("Clicked");

                // Example usage inside an Activity
                new Thread(() -> {
                    try {
                        SSHManager ssh = new SSHManager(host, "root", pass);
                        String result = ssh.runCommand("sudo systemctl status " + selectedOP);

                        // Update UI back on the main thread
                        runOnUiThread(() -> {
                            // textView.setText(result);
                            System.out.println("Output: " + result);
                            String status = extractServiceStatus(result);
                            resultText.setText("Status: " + status);
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();

                Toast.makeText(getApplicationContext(), "Got", Toast.LENGTH_LONG);
            }
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                System.out.println("Clicked");

                // Example usage inside an Activity
                new Thread(() -> {
                    try {
                        SSHManager ssh = new SSHManager(host, "root", pass);
                        String result = ssh.runCommand("sudo systemctl status " + selectedOP);

                        // Update UI back on the main thread
                        runOnUiThread(() -> {
                            // textView.setText(result);
                            System.out.println("Output: " + result);
                            String status = extractServiceStatus(result);
                            resultText.setText("Status: " + status);
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();

                Toast.makeText(getApplicationContext(), "Got", Toast.LENGTH_LONG);
            }
        });

        start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                System.out.println("Start Clicked");

                // Example usage inside an Activity
                new Thread(() -> {
                    try {
                        SSHManager ssh = new SSHManager(host, "root", pass);
                        String result = ssh.runCommand("sudo systemctl start " + selectedOP);

                        // Update UI back on the main thread
                        runOnUiThread(() -> {
                            // textView.setText(result);
                            System.out.println("Output: " + result);
                            resultText.setText(result);
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();

                Toast.makeText(getApplicationContext(), "Got", Toast.LENGTH_LONG);
            }
        });

        stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                System.out.println("Clicked");

                // Example usage inside an Activity
                new Thread(() -> {
                    try {
                        SSHManager ssh = new SSHManager(host, "root", pass);
                        String result = ssh.runCommand("sudo systemctl stop " + selectedOP);

                        // Update UI back on the main thread
                        runOnUiThread(() -> {
                            // textView.setText(result);
                            System.out.println("Output: " + result);
                            resultText.setText(result);
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();

                Toast.makeText(getApplicationContext(), "Got", Toast.LENGTH_LONG);
            }
        });


        dbbkp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                System.out.println("Clicked");

                // Example usage inside an Activity
                new Thread(() -> {
                    try {
                        SSHManager ssh = new SSHManager(host, "root", pass);

                        String com2 = ssh.runCommand("cd ../usr/local/bin && ./mysql_backup_manual.sh");

                        runOnUiThread(() -> {
                            System.out.println("Output: " + com2);
                            resultText.setText(com2);
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();


            }
        });



}


    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopMonitoring(); // Always stop on destroy to prevent memory leaks
    }
    private void startMonitoring() {
        refreshRunnable = new Runnable() {
            @Override
            public void run() {
                // Run the SSH task in a background thread
                new Thread(() -> {
                    try {
                        SSHManager ssh = new SSHManager(host, "root", pass);

                        String cmd = "top -bn1 | grep 'Cpu(s)'; free -m | grep 'Mem:'; df -h / | tail -1";
                        String rawResult = ssh.runCommand(cmd);

                        Log.d("SRV", rawResult);

                        runOnUiThread(() -> {
                            try {
                                String[] lines = rawResult.split("\n");

                                // 1. Parse CPU: Get the 'id' (idle) value and subtract from 100
                                // Line: %Cpu(s): 0.0 us, 4.8 sy... 95.2 id
                                String idleCpu = lines[0].split("id")[0].split(",")[3].trim();
                                double idleValue = Double.parseDouble(idleCpu);
                                int cpuUsage = (int) (100 - idleValue);

                                // 2. Parse Memory: (Used / Total) * 100
                                // Line: Mem: 7940 1840 1070 ...
                                String[] memParts = lines[1].trim().split("\\s+");
                                double totalMem = Double.parseDouble(memParts[1]);
                                double usedMem = Double.parseDouble(memParts[2]);
                                int memUsage = (int) ((usedMem / totalMem) * 100);

                                // 3. Parse Storage: Extract the '16' from '16%'
                                // Line: /dev/sda1 96G 15G 82G 16% /
                                String diskLine = lines[2].trim();
                                String diskPercent = diskLine.split("%")[0]; // Get everything before %
                                String[] diskParts = diskPercent.split("\\s+");
                                int diskUsage = Integer.parseInt(diskParts[diskParts.length - 1]);

                                // Update the ProgressBars
                                cpuProgress.setProgress(cpuUsage);
                                cpuText.setText(cpuUsage + "%");

                                ramProgress.setProgress(memUsage);
                                ramText.setText(memUsage + "%");

                                storageProgress.setProgress(diskUsage);
                                storageText.setText(diskUsage + "%");

                            } catch (Exception e) {
                                Log.e("SSH_PARSE_ERROR", "Error parsing: " + rawResult, e);
                            }
                        });
//                        runOnUiThread(() -> {
//                            updateUI(rawResult);
//                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();

                // Schedule the NEXT refresh in 5000ms (5 seconds)
                refreshHandler.postDelayed(this, 5000);
            }
        };
        refreshHandler.post(refreshRunnable); // Start the first execution
    }

    private void stopMonitoring() {
        if (refreshHandler != null && refreshRunnable != null) {
            refreshHandler.removeCallbacks(refreshRunnable);
        }
    }

    public static String extractServiceStatus(String sshOutput) {
        // Define the regex pattern to match the service status
        String statusPattern = "Active: ([\\w\\s\\(\\)]+)";  // Matches the "Active: <status>"

        // Compile the regex pattern
        Pattern pattern = Pattern.compile(statusPattern);
        Matcher matcher = pattern.matcher(sshOutput);

        // If the pattern is found in the output
        if (matcher.find()) {
            return matcher.group(1);  // Group 1 contains the status value
        } else {
            return "Status not found";  // Return default message if no match
        }
    }

}