package org.ibsoft.updates;

import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class StoreUpdates {
    static final int JOB = 734209, NOTIFICATION = 734210;
    static final String CHANNEL = "myplaystore_updates";
    static final long DAY = 24 * 60 * 60 * 1000L;
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static boolean observing;
    private StoreUpdates() {}
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("myplaystore_updates", 0); }
    public static boolean enabled(Context c) { return prefs(c).getBoolean("enabled", true); }
    public static void start(Activity activity) {
        Context c = activity.getApplicationContext();
        schedule(c);
        if (!observing) {
            observing = true;
            activity.getApplication().registerActivityLifecycleCallbacks(new android.app.Application.ActivityLifecycleCallbacks() {
                public void onActivityResumed(Activity a) { EXECUTOR.execute(() -> pending(c)); }
                public void onActivityCreated(Activity a, android.os.Bundle b) {}
                public void onActivityStarted(Activity a) {}
                public void onActivityPaused(Activity a) {}
                public void onActivityStopped(Activity a) {}
                public void onActivitySaveInstanceState(Activity a, android.os.Bundle b) {}
                public void onActivityDestroyed(Activity a) {}
            });
        }
        if (enabled(c)) EXECUTOR.execute(() -> check(c, false));
        // Ask once, after the splash, without interrupting later launches after a denial.
        activity.getWindow().getDecorView().postDelayed(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed() && activity.hasWindowFocus()
                    && enabled(c) && Build.VERSION.SDK_INT >= 33
                    && !prefs(c).getBoolean("permission_asked", false)
                    && activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                prefs(c).edit().putBoolean("permission_asked", true).apply();
                activity.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7342);
            }
        }, 8000);
    }
    public static void open(Context c) {
        c.startActivity(new Intent(c, UpdateSettingsActivity.class));
    }
    public static void setEnabled(Context c, boolean value) {
        prefs(c).edit().putBoolean("enabled", value).apply();
        schedule(c);
        if (!value) c.getSystemService(NotificationManager.class).cancel(NOTIFICATION);
    }
    static void schedule(Context c) {
        JobScheduler scheduler = c.getSystemService(JobScheduler.class);
        if (!enabled(c)) { scheduler.cancel(JOB); return; }
        if (scheduler.getPendingJob(JOB) == null) {
            scheduler.schedule(new JobInfo.Builder(JOB, new ComponentName(c, UpdateJobService.class))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(DAY, 4 * 60 * 60 * 1000L).setPersisted(true).build());
        }
        channels(c);
    }
    static void channels(Context c) {
        c.getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL, Words.get(c,"title"), NotificationManager.IMPORTANCE_DEFAULT));
    }
    static PackageInfo installed(Context c) throws PackageManager.NameNotFoundException {
        return c.getPackageManager().getPackageInfo(c.getPackageName(),
                Build.VERSION.SDK_INT >= 28 ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES);
    }
    @SuppressWarnings("deprecation")
    static Set<String> signers(PackageInfo info) throws Exception {
        Signature[] values = Build.VERSION.SDK_INT >= 28 && info.signingInfo != null
                ? info.signingInfo.getApkContentsSigners() : info.signatures;
        Set<String> result = new HashSet<>();
        // Multi-signer packages cannot be matched safely to the store's single fingerprint.
        if (values == null || values.length != 1) return result;
        for (Signature value : values) {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray());
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) hex.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
            result.add(hex.toString());
        }
        return result;
    }
    @SuppressWarnings("deprecation")
    static long version(PackageInfo info) { return Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode; }
    public static void manual(Context c, Runnable done) {
        Context app = c.getApplicationContext();
        EXECUTOR.execute(() -> { check(app, true); MAIN.post(done); });
    }
    static synchronized void check(Context c, boolean manual) {
        SharedPreferences p = prefs(c);
        long now = System.currentTimeMillis();
        if (!manual && !enabled(c)) return;
        long last = p.getLong("attempt", 0);
        if (!manual && now >= last && now - last < DAY) return;
        long retry = p.getLong("retry_after", 0);
        if (now < retry) { p.edit().putString("status", "rate").apply(); return; }
        p.edit().putLong("attempt", now).apply();
        try {
            String id = p.getString("id", c.getString(R.string.store_listing_id));
            Release release = new StoreClient().find(c.getPackageName(), id);
            PackageInfo info = installed(c);
            String status = release == null ? "unlisted" : release.status(c.getPackageName(), version(info), Build.VERSION.SDK_INT, signers(info));
            if (Thread.currentThread().isInterrupted()) return;
            SharedPreferences.Editor edit = p.edit().putString("status", status).putLong("checked", now);
            if (release != null && status.equals("available")) {
                org.json.JSONObject pending = new org.json.JSONObject().put("id",release.id).put("package_id",release.packageId)
                        .put("version_name",release.versionName).put("version_code",release.versionCode)
                        .put("min_android",release.minAndroid).put("signing_fingerprint",release.fingerprint);
                edit.putString("pending",pending.toString());
            } else edit.remove("pending");
            if (release != null) edit.putString("id", release.id).putString("version", release.versionName).putLong("code", release.versionCode);
            else edit.remove("version").remove("code").remove("id");
            edit.apply();
            if (release != null && status.equals("available") && enabled(c)) notifyUpdate(c, release);
            else c.getSystemService(NotificationManager.class).cancel(NOTIFICATION);
        } catch (Exception e) {
            String status = e instanceof StoreClient.HttpError && ((StoreClient.HttpError)e).status == 429 ? "rate" : "offline";
            SharedPreferences.Editor edit = p.edit().putString("status", status);
            if (status.equals("rate")) edit.putLong("retry_after", now + 60 * 1000L);
            edit.apply();
        }
    }
    static void pending(Context c) {
        if (!enabled(c)) return;
        try {
            SharedPreferences p = prefs(c);
            long age = System.currentTimeMillis() - p.getLong("checked", 0);
            if (age < 0 || age > DAY || !p.getString("status", "").equals("available")) return;
            Release release = new Release(new org.json.JSONObject(p.getString("pending", "")));
            PackageInfo info = installed(c);
            if (release.status(c.getPackageName(), version(info), Build.VERSION.SDK_INT, signers(info)).equals("available")) notifyUpdate(c, release);
        } catch (Exception ignored) { /* invalid or stale metadata is never offered */ }
    }
    static void notifyUpdate(Context c, Release release) {
        if (!enabled(c)) return;
        NotificationManager manager = c.getSystemService(NotificationManager.class);
        if (!manager.areNotificationsEnabled()) return;
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        channels(c);
        NotificationChannel channel = manager.getNotificationChannel(CHANNEL);
        if (channel.getImportance() == NotificationManager.IMPORTANCE_NONE || prefs(c).getLong("notified", 0) >= release.versionCode) return;
        Intent intent = new Intent(c, UpdateSettingsActivity.class);
        PendingIntent open = PendingIntent.getActivity(c, NOTIFICATION, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String app = c.getApplicationInfo().loadLabel(c.getPackageManager()).toString();
        manager.notify(NOTIFICATION, new Notification.Builder(c, CHANNEL)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle(app + " · " + Words.get(c, "available"))
                .setContentText(release.versionName + " · myPlayStore")
                .setContentIntent(open).setAutoCancel(true).setOnlyAlertOnce(true).build());
        prefs(c).edit().putLong("notified", release.versionCode).apply();
    }
}
