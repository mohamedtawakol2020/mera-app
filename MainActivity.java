package com.mohamedtawakol.mera;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.webkit.*;
import java.util.*;

public class MainActivity extends Activity {
    WebView web;
    static final int PICK_SOUND = 9001;
    static final int NOTIF = 9002;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIF);
        }
        createChannel();
    }

    void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                "mera_reminders", "تذكيرات مِرآة",
                NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("تنبيهات مواعيد الأطفال");
            ch.enableVibration(true);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }

    void pickSound() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("audio/*");
        startActivityForResult(i, PICK_SOUND);
    }

    void openWhatsapp(String phone) {
        String p = phone == null ? "" : phone.replaceAll("\\D", "");
        if (p.startsWith("0")) p = "20" + p.substring(1);
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + p));
        try { startActivity(i); } catch (Exception ignored) {}
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_SOUND && resultCode == RESULT_OK && data != null) {
            Uri u = data.getData();
            if (u != null) {
                try { getContentResolver().takePersistableUriPermission(
                    u, Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch(Exception ignored) {}
                web.evaluateJavascript(
                    "window.onAndroidSoundPicked && window.onAndroidSoundPicked(" +
                    JSONObjectEscaper.quote(u.toString()) + ")", null);
            }
        }
    }

    class Bridge {
        @JavascriptInterface public void whatsapp(String phone) { openWhatsapp(phone); }
        @JavascriptInterface public void pickSound() { runOnUiThread(() -> MainActivity.this.pickSound()); }
        @JavascriptInterface public void schedule(String title, long triggerAt, String eventId) {
            Intent i = new Intent(MainActivity.this, ReminderReceiver.class);
            i.putExtra("title", title);
            i.putExtra("eventId", eventId);
            PendingIntent pi = PendingIntent.getBroadcast(
                MainActivity.this, eventId.hashCode(), i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager am = (AlarmManager)getSystemService(ALARM_SERVICE);
            if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
            else am.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        }
        @JavascriptInterface public void cancel(String eventId) {
            Intent i = new Intent(MainActivity.this, ReminderReceiver.class);
            PendingIntent pi = PendingIntent.getBroadcast(
                MainActivity.this, eventId.hashCode(), i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            ((AlarmManager)getSystemService(ALARM_SERVICE)).cancel(pi);
        }
    }

    static class JSONObjectEscaper {
        static String quote(String s) {
            if (s == null) return "null";
            return "\"" + s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r") + "\"";
        }
    }
}
