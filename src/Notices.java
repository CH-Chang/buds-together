package io.github.budsmultipoint;

import android.app.*;
import android.content.*;

final class Notices {
    static final int WORK = 1, RESULT = 2;

    static Notification working(Context c) {
        channels(c);
        return base(c, "work").setContentTitle(c.getString(R.string.working)).build();
    }

    static void result(Context c, boolean done) {
        if (!Store.prefs(c).getBoolean("notify", true)) return;
        channels(c);
        Notification.Builder b = base(c, "result")
            .setContentTitle(c.getString(done ? R.string.ready_line : R.string.failed_line))
            .setAutoCancel(true);
        if (done) b.setTimeoutAfter(8000);
        else b.setContentText(c.getString(R.string.failed_sub));
        c.getSystemService(NotificationManager.class).notify(RESULT, b.build());
    }

    private static Notification.Builder base(Context c, String channel) {
        return new Notification.Builder(c, channel).setSmallIcon(R.drawable.stat).setColor(c.getColor(R.color.orange))
            .setContentIntent(PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
    }

    private static void channels(Context c) {
        NotificationChannel work = new NotificationChannel("work", c.getString(R.string.channel_work), NotificationManager.IMPORTANCE_MIN);
        NotificationChannel result = new NotificationChannel("result", c.getString(R.string.channel_result), NotificationManager.IMPORTANCE_HIGH);
        result.setSound(null, null);
        NotificationManager m = c.getSystemService(NotificationManager.class);
        m.createNotificationChannels(java.util.List.of(work, result));
        m.deleteNotificationChannel("s");
    }
}
