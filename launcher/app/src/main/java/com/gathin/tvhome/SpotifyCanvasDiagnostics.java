package com.gathin.tvhome;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** On-TV, remote-friendly status page for Spotify Canvas troubleshooting. */
final class SpotifyCanvasDiagnostics {
    private static volatile String session = "Waiting for media session";
    private static volatile String packageName = "—";
    private static volatile String track = "Not checked yet";
    private static volatile String endpoint = "Not initialized";
    private static volatile String api = "Not requested";
    private static volatile String canvas = "Not available yet";
    private static volatile String video = "Not started";
    private static volatile String updated = "No diagnostic events yet";
    private static volatile String apiKeyState = "Not checked";

    private SpotifyCanvasDiagnostics() {}

    private static void touch() {
        updated = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM).format(new Date());
    }

    static void endpoint(boolean configured, String host) {
        endpoint = configured ? "Configured · " + host : "Missing";
        touch();
    }

    static void apiKey(boolean configured) {
        apiKeyState = configured ? "Configured" : "Missing · tap to enter";
        touch();
    }

    static void mediaSession(String pkg, String state) {
        packageName = pkg == null ? "—" : pkg;
        session = state == null ? "No active session" : state;
        touch();
    }

    static void track(boolean found, String reason) {
        track = found ? "Found · " + reason : "Missing · " + reason;
        touch();
    }

    static void api(String status) {
        api = status;
        touch();
    }

    static void canvas(String status) {
        canvas = status;
        touch();
    }

    static void video(String status) {
        video = status;
        touch();
    }


    private static void editApiKey(Activity activity) {
        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setHint("Paste Canvas API key");
        String current = activity.getSharedPreferences("spotify_canvas", Activity.MODE_PRIVATE)
                .getString("api_key", "");
        if (!current.isEmpty()) input.setText(current);
        new AlertDialog.Builder(activity)
                .setTitle("Canvas API key")
                .setMessage("Enter the same key configured as CANVAS_API_KEY in Render. The key is stored privately on this device.")
                .setView(input)
                .setNegativeButton("Cancel", (dialog, which) -> show(activity))
                .setPositiveButton("Save", (dialog, which) -> {
                    String value = input.getText().toString().trim();
                    activity.getSharedPreferences("spotify_canvas", Activity.MODE_PRIVATE)
                            .edit().putString("api_key", value).apply();
                    apiKey(!value.isEmpty());
                    show(activity);
                })
                .show();
    }

    static void show(Activity activity) {
        List<GlassMenu.Row> rows = new ArrayList<>();
        rows.add(new GlassMenu.Row(R.drawable.ic_s_remote, "Spotify media session", session, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_m_apps, "Detected package", packageName, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_s_tune, "Spotify track ID", track, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_wifi, "Canvas server", endpoint, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_s_data, "Canvas API", api, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_s_tune, "Canvas API key", apiKeyState, () -> editApiKey(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_s_play, "Canvas result", canvas, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_s_display, "Video player", video, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_s_clock, "Last updated", updated, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_s_tune, "Refresh status", "Update this page", () -> show(activity)));
        GlassMenu.page(activity, "TV HOME · MUSIC", "Spotify Canvas diagnostics",
                GlassMenu.hero(activity, "Troubleshooting", "Play a Spotify track, then open this page.",
                        "Each line shows the latest state recorded by TV Home."),
                rows, () -> new HomeSettings((MainActivity) activity).music(4), 0);
    }
}
