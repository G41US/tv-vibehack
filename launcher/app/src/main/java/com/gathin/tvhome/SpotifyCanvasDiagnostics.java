package com.gathin.tvhome;

import android.app.Activity;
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

    private SpotifyCanvasDiagnostics() {}

    private static void touch() {
        updated = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM).format(new Date());
    }

    static void endpoint(boolean configured, String host) {
        endpoint = configured ? "Configured · " + host : "Missing";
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

    static void show(Activity activity) {
        List<GlassMenu.Row> rows = new ArrayList<>();
        rows.add(new GlassMenu.Row(R.drawable.ic_s_remote, "Spotify media session", session, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_m_apps, "Detected package", packageName, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_s_tune, "Spotify track ID", track, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_wifi, "Canvas server", endpoint, () -> show(activity)));
        rows.add(new GlassMenu.Row(R.drawable.ic_s_data, "Canvas API", api, () -> show(activity)));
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
