package io.github.budsmultipoint;

import android.content.*;
import android.os.Bundle;
import android.text.format.*;
import android.widget.LinearLayout;

public class LogActivity extends Page {
    private LinearLayout list;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        show(R.layout.log);
        list = findViewById(R.id.list);
        findViewById(R.id.copy).setOnClickListener(v -> copy());
        findViewById(R.id.clear).setOnClickListener(v -> { Store.clear(this); render(); });
    }

    @Override protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        list.removeAllViews();
        CharSequence last = "";
        for (long[] e : Store.events(this)) {
            CharSequence day = DateUtils.getRelativeTimeSpanString(e[0], System.currentTimeMillis(), DateUtils.DAY_IN_MILLIS);
            if (!day.equals(last)) addLabel(list, last = day);
            addEvent(list, e);
        }
        if (list.getChildCount() == 0) addLabel(list, getText(R.string.empty));
    }

    private void copy() {
        StringBuilder text = new StringBuilder();
        for (long[] e : Store.events(this)) text.append(DateFormat.format("yyyy-MM-dd HH:mm:ss", e[0])).append("  ").append(eventName(e)).append('\n');
        getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText(getString(R.string.log), text));
    }
}
