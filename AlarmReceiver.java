package com.mohamedtawakol.mera;
import android.app.*;import android.content.*;import android.os.*;
public class AlarmReceiver extends BroadcastReceiver{
 @Override public void onReceive(Context c,Intent i){String title=i.getStringExtra("title");String body=i.getStringExtra("body");Intent open=c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());PendingIntent pi=PendingIntent.getActivity(c,1,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"mera_alerts"):new Notification.Builder(c);b.setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle(title==null?"مِرآة":title).setContentText(body==null?"حان موعدك":body).setAutoCancel(true).setContentIntent(pi).setPriority(Notification.PRIORITY_HIGH);c.getSystemService(NotificationManager.class).notify((int)System.currentTimeMillis(),b.build());}
}
