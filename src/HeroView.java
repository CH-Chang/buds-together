package io.github.budsmultipoint;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.PathInterpolator;

public class HeroView extends View {
    private static final float RADIUS = .342f, APART = .352f, TOGETHER = .183f;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path left = new Path(), right = new Path(), shared = new Path();
    private final Drawable buds, phone, laptop;
    private final PathInterpolator ease = new PathInterpolator(.3f, 0, .1f, 1);
    private ValueAnimator motion;
    private float offset = -1, target;

    public HeroView(Context c, AttributeSet a) {
        super(c, a);
        buds = c.getDrawable(R.drawable.buds);
        phone = c.getDrawable(R.drawable.phone);
        laptop = c.getDrawable(R.drawable.laptop);
    }

    void setState(int state) {
        float next = state == Store.DONE ? TOGETHER : state == Store.LINKED ? .28f : APART;
        int alpha = state == Store.OFF ? 90 : 255;
        buds.setAlpha(alpha);
        phone.setAlpha(alpha);
        laptop.setAlpha(alpha);
        invalidate();
        if (next == target) return;
        target = next;
        if (motion != null) motion.cancel();
        if (offset < 0) { offset = next; return; }
        motion = ValueAnimator.ofFloat(offset, next).setDuration(700);
        motion.setInterpolator(ease);
        motion.addUpdateListener(m -> { offset = (float) m.getAnimatedValue(); invalidate(); });
        motion.start();
    }

    @Override protected void onMeasure(int w, int h) {
        int width = MeasureSpec.getSize(w);
        setMeasuredDimension(width, (int) (width * RADIUS * 2) + 2);
    }

    @Override protected void onDetachedFromWindow() {
        if (motion != null) motion.cancel();
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), y = getHeight() / 2f, r = w * RADIUS;
        circle(left, w * (.5f - offset), y, r);
        circle(right, w * (.5f + offset), y, r);
        shared.op(left, right, Path.Op.INTERSECT);
        fill(c, left, R.color.left);
        fill(c, right, R.color.right);
        fill(c, shared, R.color.orange);
        place(c, phone, w * .175f, y, w * .09f);
        place(c, laptop, w * .822f, y, w * .2f);
        place(c, buds, w * .5f, y, w * .265f);
    }

    private static void circle(Path p, float x, float y, float r) {
        p.rewind();
        p.addCircle(x, y, r, Path.Direction.CW);
    }

    private void fill(Canvas c, Path p, int color) {
        paint.setColor(getContext().getColor(color));
        c.drawPath(p, paint);
    }

    private static void place(Canvas c, Drawable d, float x, float y, float w) {
        float h = w * d.getIntrinsicHeight() / d.getIntrinsicWidth();
        d.setBounds((int) (x - w / 2), (int) (y - h / 2), (int) (x + w / 2), (int) (y + h / 2));
        d.draw(c);
    }
}
