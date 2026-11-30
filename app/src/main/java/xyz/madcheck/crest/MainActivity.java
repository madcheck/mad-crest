package xyz.madcheck.crest;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/**
 * 1-800-AGENT — one screen, one job.
 *
 * Shows the crest and the seat status, then CALLS THE AGENT: it asks
 * Termux — silently, in the background, through Termux's own RUN_COMMAND
 * door — to start the seat and open the phone UI in the browser. The user
 * never opens a terminal to get to the phone. Termux is the engine room;
 * this app is the number on the door.
 *
 * If the silent start is refused (the seat predates the one-tap setup),
 * the fallback opens Termux itself — the old path — so the tap never
 * dead-ends. If Termux is not installed at all, the tap opens the MAD
 * install page instead.
 *
 * One permission: com.termux.permission.RUN_COMMAND, Termux's own gate
 * for exactly this. No accounts, no tracking, no network calls of its
 * own — the browser handles the phone UI and the install page.
 */
public class MainActivity extends Activity {

    private static final String TERMUX_PACKAGE = "com.termux";
    private static final String TERMUX_ACTIVITY = "com.termux.app.TermuxActivity";
    private static final String RUN_COMMAND_SERVICE = "com.termux.app.RunCommandService";
    private static final String ACTION_RUN_COMMAND = "com.termux.RUN_COMMAND";
    private static final String EXTRA_PATH = "com.termux.RUN_COMMAND_PATH";
    private static final String EXTRA_BACKGROUND = "com.termux.RUN_COMMAND_BACKGROUND";
    private static final String START_PHONE_PATH =
            "/data/data/com.termux/files/home/mad-seat/start-phone.sh";
    private static final String INSTALL_URL = "https://madcheck.xyz";

    private TextView statusLine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusLine = findViewById(R.id.status_line);
        Button openButton = findViewById(R.id.open_terminal);
        openButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callAgent();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private boolean termuxInstalled() {
        try {
            getPackageManager().getPackageInfo(TERMUX_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private void refreshStatus() {
        if (termuxInstalled()) {
            statusLine.setText(R.string.status_installed);
        } else {
            statusLine.setText(R.string.status_missing);
        }
    }

    private void callAgent() {
        if (!termuxInstalled()) {
            // No engine room, no dead end: the install page names the next step.
            openInstallPage();
            return;
        }
        Intent run = new Intent(ACTION_RUN_COMMAND);
        run.setComponent(new ComponentName(TERMUX_PACKAGE, RUN_COMMAND_SERVICE));
        run.putExtra(EXTRA_PATH, START_PHONE_PATH);
        run.putExtra(EXTRA_BACKGROUND, true);
        try {
            startService(run);
            statusLine.setText(R.string.status_calling);
        } catch (Exception e) {
            // Silent start refused (older seat, or the external-apps door
            // is shut): fall back to the old path rather than dead-end.
            statusLine.setText(R.string.status_fallback);
            openTermuxDirectly();
        }
    }

    private void openTermuxDirectly() {
        Intent intent = new Intent();
        intent.setClassName(TERMUX_PACKAGE, TERMUX_ACTIVITY);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            openInstallPage();
        }
    }

    private void openInstallPage() {
        Intent browser = new Intent(Intent.ACTION_VIEW, Uri.parse(INSTALL_URL));
        browser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(browser);
        } catch (ActivityNotFoundException e) {
            statusLine.setText(R.string.status_no_browser);
        }
    }
}
