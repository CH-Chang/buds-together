package io.github.budsmultipoint;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Insets;
import android.text.format.DateFormat;
import android.view.*;
import android.widget.TextView;

abstract class Page extends Activity {
    void show(int layout) {
        setContentView(layout);
        getWindow().setDecorFitsSystemWindows(false);
        View root = findViewById(R.id.root), sheet = findViewById(R.id.sheet), back = findViewById(R.id.back);
        int gap = (int) (20 * getResources().getDisplayMetrics().density);
        root.setOnApplyWindowInsetsListener((v, w) -> {
            Insets i = w.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            root.setPadding(i.left, i.top, i.right, 0);
            sheet.setPadding(sheet.getPaddingLeft(), sheet.getPaddingTop(), sheet.getPaddingRight(), i.bottom + gap);
            return WindowInsets.CONSUMED;
        });
        if (back != null) back.setOnClickListener(v -> finish());
    }

    void open(Class<?> page) { startActivity(new Intent(this, page)); }

    void addEvent(ViewGroup list, long[] e) {
        View row = getLayoutInflater().inflate(R.layout.event, list, false);
        ((TextView) row.findViewById(R.id.name)).setText(eventName(e));
        ((TextView) row.findViewById(R.id.time)).setText(time(e[0]));
        list.addView(row);
    }

    void addLabel(ViewGroup list, CharSequence text) {
        TextView label = (TextView) getLayoutInflater().inflate(R.layout.day, list, false);
        label.setText(text);
        list.addView(label);
    }

    String eventName(long[] e) { return getResources().getStringArray(R.array.events)[(int) e[1]]; }

    static CharSequence time(long at) { return DateFormat.format("HH:mm", at); }
}
