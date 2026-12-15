package io.github.budsmultipoint;

import android.bluetooth.BluetoothDevice;
import android.content.*;

public class BudsReceiver extends BroadcastReceiver {
    private static final long SETTLE_MS = 6000;

    @Override public void onReceive(Context c, Intent i) {
        boolean up = BluetoothDevice.ACTION_ACL_CONNECTED.equals(i.getAction());
        if (!up && !BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(i.getAction())) return;
        if (i.getIntExtra(BluetoothDevice.EXTRA_TRANSPORT, BluetoothDevice.TRANSPORT_BREDR) != BluetoothDevice.TRANSPORT_BREDR) return;
        if (!Buds.allowed(c)) return;
        BluetoothDevice d = i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice.class);
        if (d == null || !Buds.matches(d)) return;
        Store.log(c, up ? Store.LINKED : Store.GONE);
        if (up) SetupService.start(c, d, SETTLE_MS);
        else SetupService.cancel();
    }
}
