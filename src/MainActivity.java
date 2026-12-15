package io.github.budsmultipoint;

import android.Manifest;
import android.app.ActivityManager;
import android.bluetooth.BluetoothDevice;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.List;

public class MainActivity extends Page implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final int RECENT = 4;
    private TextView title, detail;
    private HeroView hero;
    private Switch auto;
    private Button run, fix;
    private LinearLayout list;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        show(R.layout.main);
        title = findViewById(R.id.title);
        detail = findViewById(R.id.detail);
        hero = findViewById(R.id.hero);
        auto = findViewById(R.id.auto);
        run = findViewById(R.id.run);
        fix = findViewById(R.id.fix);
        list = findViewById(R.id.list);
        findViewById(R.id.settings).setOnClickListener(v -> open(SettingsActivity.class));
        auto.setOnClickListener(v -> toggle(auto.isChecked()));
        run.setOnClickListener(v -> Buds.connected(this, this::runNow));
        fix.setOnClickListener(v -> fix());
        if (b == null) requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.POST_NOTIFICATIONS}, 0);
    }

    @Override protected void onResume() {
        super.onResume();
        Store.prefs(this).registerOnSharedPreferenceChangeListener(this);
        render();
        if (Buds.allowed(this) && Store.enabled(this)) Buds.connected(this, this::reconcile);
    }

    @Override protected void onPause() {
        Store.prefs(this).unregisterOnSharedPreferenceChangeListener(this);
        super.onPause();
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences p, String key) { render(); }

    private void toggle(boolean on) {
        Store.enable(this, on);
        if (!on) SetupService.cancel();
        else if (Buds.allowed(this)) Buds.connected(this, this::reconcile);
    }

    private void reconcile(BluetoothDevice d) {
        int state = Store.state(this);
        if (d == null) {
            if (state != Store.GONE) Store.state(this, Store.GONE);
        } else if (state != Store.DONE && state != Store.FAILED && !SetupService.busy()) {
            SetupService.start(this, d, 0);
        }
    }

    private void runNow(BluetoothDevice d) {
        if (d == null) Toast.makeText(this, R.string.not_connected, Toast.LENGTH_SHORT).show();
        else SetupService.start(this, d, 0);
    }

    private void fix() {
        if (!Buds.allowed(this) && shouldShowRequestPermissionRationale(Manifest.permission.BLUETOOTH_CONNECT))
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 0);
        else startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null)));
    }

    private void render() {
        boolean on = Store.enabled(this), allowed = Buds.allowed(this);
        int state = on ? Store.state(this) : Store.OFF;
        auto.setChecked(on);
        run.setEnabled(on && allowed && state != Store.LINKED);
        run.setAlpha(run.isEnabled() ? 1 : .35f);
        hero.setState(state);
        switch (state) {
            case Store.DONE -> say(R.string.ready, getString(R.string.ready_sub, time(Store.prefs(this).getLong("done", 0))));
            case Store.LINKED -> say(R.string.working, getString(R.string.working_sub));
            case Store.FAILED -> say(R.string.failed, getString(R.string.failed_sub));
            case Store.OFF -> say(R.string.off, getString(R.string.off_sub));
            default -> say(R.string.waiting, getString(R.string.waiting_sub));
        }
        boolean restricted = getSystemService(ActivityManager.class).isBackgroundRestricted();
        fix.setVisibility(allowed && !restricted ? View.GONE : View.VISIBLE);
        fix.setText(allowed ? R.string.allow_background : R.string.allow_nearby);
        list.removeAllViews();
        List<long[]> events = Store.events(this);
        if (events.isEmpty()) addLabel(list, getText(R.string.empty));
        for (long[] e : events.subList(0, Math.min(RECENT, events.size()))) addEvent(list, e);
    }

    private void say(int heading, String text) {
        title.setText(heading);
        detail.setText(text);
    }
}
