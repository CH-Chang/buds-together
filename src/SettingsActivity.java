package io.github.budsmultipoint;

import android.Manifest;
import android.app.*;
import android.content.Intent;
import android.os.*;
import android.provider.Settings;
import android.widget.*;

public class SettingsActivity extends Page {
    private Switch notify;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        show(R.layout.settings);
        LocaleManager locales = getSystemService(LocaleManager.class);
        LocaleList current = locales.getApplicationLocales();
        RadioGroup languages = findViewById(R.id.languages), looks = findViewById(R.id.looks);
        languages.check(current.isEmpty() ? R.id.lang_follow : current.get(0).getLanguage().equals("zh") ? R.id.lang_zh : R.id.lang_en);
        languages.setOnCheckedChangeListener((g, id) -> locales.setApplicationLocales(LocaleList.forLanguageTags(
            id == R.id.lang_zh ? "zh-Hant-TW" : id == R.id.lang_en ? "en" : "")));
        int look = Store.prefs(this).getInt("look", UiModeManager.MODE_NIGHT_AUTO);
        looks.check(look == UiModeManager.MODE_NIGHT_NO ? R.id.look_light : look == UiModeManager.MODE_NIGHT_YES ? R.id.look_dark : R.id.look_follow);
        looks.setOnCheckedChangeListener((g, id) -> {
            int mode = id == R.id.look_light ? UiModeManager.MODE_NIGHT_NO : id == R.id.look_dark ? UiModeManager.MODE_NIGHT_YES : UiModeManager.MODE_NIGHT_AUTO;
            Store.prefs(this).edit().putInt("look", mode).apply();
            getSystemService(UiModeManager.class).setApplicationNightMode(mode);
        });
        notify = findViewById(R.id.notify);
        notify.setOnClickListener(v -> setNotify(notify.isChecked()));
        findViewById(R.id.log).setOnClickListener(v -> open(LogActivity.class));
    }

    @Override protected void onResume() {
        super.onResume();
        notify.setChecked(canNotify() && Store.prefs(this).getBoolean("notify", true));
    }

    private boolean canNotify() { return getSystemService(NotificationManager.class).areNotificationsEnabled(); }

    private void setNotify(boolean on) {
        Store.prefs(this).edit().putBoolean("notify", on).apply();
        if (!on || canNotify()) return;
        if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS))
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 0);
        else startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
    }
}
