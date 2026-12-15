package io.github.budsmultipoint;

import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.IBinder;
import java.io.*;
import java.util.concurrent.*;

public class SetupService extends Service {
    private static final byte[] FRAME = {(byte) 0xFC, 0x0B, 0x00, 0x01, 0x43, 0x04, 0x03, 0x04, 0x00, 0x00, 0x0B, 0x02, 0x1E, (byte) 0xAF, (byte) 0xCC};
    private static final int ATTEMPTS = 4;
    private static volatile Thread worker;
    private static volatile BluetoothSocket socket;

    static boolean busy() { return worker != null; }

    static void start(Context c, BluetoothDevice d, long delay) {
        try {
            c.startForegroundService(new Intent(c, SetupService.class).putExtra("device", d).putExtra("delay", delay));
        } catch (IllegalStateException e) {
            Store.log(c, Store.FAILED);
        }
    }

    static void cancel() {
        Thread t = worker;
        if (t == null) return;
        t.interrupt();
        close(socket);
    }

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        startForeground(Notices.WORK, Notices.working(this), ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
        BluetoothDevice d = i.getParcelableExtra("device", BluetoothDevice.class);
        long delay = i.getLongExtra("delay", 0);
        cancel();
        Store.state(this, Store.LINKED);
        worker = new Thread(() -> {
            try {
                Thread.sleep(delay);
                boolean done = setUp(d);
                Store.log(this, done ? Store.DONE : Store.FAILED);
                Notices.result(this, done);
            } catch (InterruptedException ignored) {
            } finally {
                if (worker == Thread.currentThread()) worker = null;
                stopSelf(id);
            }
        });
        worker.start();
        return START_NOT_STICKY;
    }

    private static boolean setUp(BluetoothDevice d) throws InterruptedException {
        for (int n = 0; n < ATTEMPTS; n++) {
            if (send(d)) return true;
            Thread.sleep(2000);
        }
        return false;
    }

    private static boolean send(BluetoothDevice d) throws InterruptedException {
        try (BluetoothSocket s = d.createRfcommSocketToServiceRecord(Buds.CHANNEL.getUuid())) {
            socket = s;
            s.connect();
            Semaphore reports = new Semaphore(0);
            Thread reader = new Thread(() -> read(s, reports));
            reader.setDaemon(true);
            reader.start();
            Thread.sleep(1500);
            reports.drainPermits();
            s.getOutputStream().write(FRAME);
            s.getOutputStream().flush();
            reports.tryAcquire(4, TimeUnit.SECONDS);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static void read(BluetoothSocket s, Semaphore reports) {
        byte[] b = new byte[2048];
        try {
            for (int n; (n = s.getInputStream().read(b)) > 0; ) if (isReport(b, n)) reports.release();
        } catch (IOException ignored) {
        }
    }

    private static boolean isReport(byte[] b, int n) {
        for (int i = 0; i + 4 < n; i++)
            if (b[i] == 0x45 && b[i + 1] == 2 && b[i + 2] == 5 && b[i + 4] == 0x0B) return true;
        return false;
    }

    private static void close(Closeable c) {
        try { if (c != null) c.close(); } catch (IOException ignored) { }
    }
}
