package xyz.madcheck.crest;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/**
 * MAD Crest — one screen, one job.
 *
 * Shows the crest and the seat status, then opens Termux, where MAD SEAT
 * lives. If Termux is not installed, it opens the MAD install page in the
 * browser instead of dead-ending. No permissions, no accounts, no tracking,
 * no network calls of its own — the browser handles the install page.
 */
public class MainActivity extends Activity {

    private static final String TERMUX_PACKAGE = "com.termux";
    private static final String TERMUX_ACTIVITY = "com.termux.app.TermuxActivity";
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
                openTerminal();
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

    private void openTerminal() {
        Intent intent = new Intent();
        intent.setClassName(TERMUX_PACKAGE, TERMUX_ACTIVITY);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // No Termux, no dead end: the install page names the next step.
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
