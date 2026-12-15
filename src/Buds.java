package io.github.budsmultipoint;

import android.Manifest;
import android.bluetooth.*;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.ParcelUuid;
import java.util.*;
import java.util.function.Consumer;

final class Buds {
    static final ParcelUuid CHANNEL = ParcelUuid.fromString("f8620674-a1ed-41ab-a8b9-de9ad655729d");

    static boolean allowed(Context c) {
        return c.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
    }

    static boolean matches(BluetoothDevice d) {
        String name = d.getName();
        ParcelUuid[] uuids = d.getUuids();
        return d.getBondState() == BluetoothDevice.BOND_BONDED && name != null && name.contains("Buds")
            && uuids != null && Arrays.asList(uuids).contains(CHANNEL);
    }

    static void connected(Context c, Consumer<BluetoothDevice> then) {
        BluetoothAdapter a = c.getSystemService(BluetoothManager.class).getAdapter();
        boolean asked = a != null && a.isEnabled() && a.getProfileProxy(c.getApplicationContext(), new BluetoothProfile.ServiceListener() {
            @Override public void onServiceConnected(int profile, BluetoothProfile p) {
                BluetoothDevice found = p.getConnectedDevices().stream().filter(Buds::matches).findFirst().orElse(null);
                a.closeProfileProxy(profile, p);
                then.accept(found);
            }
            @Override public void onServiceDisconnected(int profile) { }
        }, BluetoothProfile.A2DP);
        if (!asked) then.accept(null);
    }
}
