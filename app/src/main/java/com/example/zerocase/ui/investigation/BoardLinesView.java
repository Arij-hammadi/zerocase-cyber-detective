package com.example.zerocase.ui.investigation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.zerocase.R;
import com.example.zerocase.data.model.BoardLink;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Detective-board layer: red yarn strings between cards + 3D push pins. */
public class BoardLinesView extends View {

    // All Paint/Path/Shader objects are created ONCE: onDraw() runs up to 60x per second
    private final Paint thread = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint threadShadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinShadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinHead = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinHeadFlagged = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinHighlight = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    private final float pinRadius;
    private final float pinOffset;
    private final float shadowDx;
    private final float shadowDy;
    private final float maxSag;

    private Map<String, View> cards = Collections.emptyMap();
    private List<BoardLink> links = Collections.emptyList();
    private Set<String> flaggedCards = Collections.emptySet();

    public BoardLinesView(Context context) {
        this(context, null);
    }

    public BoardLinesView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float d = getResources().getDisplayMetrics().density;
        pinRadius = 6 * d;
        pinOffset = 9 * d;
        shadowDx = 1.5f * d;
        shadowDy = 2.5f * d;
        maxSag = 36 * d;

        // Red yarn, with a faint shadow underneath for depth
        thread.setStyle(Paint.Style.STROKE);
        thread.setStrokeWidth(2.5f * d);
        thread.setStrokeCap(Paint.Cap.ROUND);
        thread.setColor(ContextCompat.getColor(context, R.color.zc_red));

        threadShadow.setStyle(Paint.Style.STROKE);
        threadShadow.setStrokeWidth(2.5f * d);
        threadShadow.setStrokeCap(Paint.Cap.ROUND);
        threadShadow.setColor(0x66000000);

        pinShadow.setColor(0x80000000);

        // Radial gradients centred near (0,0): pins are drawn after canvas.translate(x, y).
        // Light top-left -> base colour -> dark edge = a sphere seen from above.
        float c = -pinRadius * 0.35f;
        pinHead.setShader(new RadialGradient(c, c, pinRadius * 1.5f,
                new int[]{0xFFFFFFFF, 0xFFB8C2CC, 0xFF4B5563},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        pinHeadFlagged.setShader(new RadialGradient(c, c, pinRadius * 1.5f,
                new int[]{0xFFFFD1D9, ContextCompat.getColor(context, R.color.zc_red), 0xFF7F1D1D},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        pinHighlight.setColor(0xB3FFFFFF);

        // Above resting cards (4dp), below a card being dragged (8dp)
        setElevation(6 * d);

        // Purely decorative: touches go through to the cards underneath
        setClickable(false);
        setFocusable(false);
    }

    public void setBoard(Map<String, View> cards, List<BoardLink> links) {
        this.cards = cards;
        this.links = links;
        invalidate();
    }

    public void setFlaggedCards(Set<String> flaggedCards) {
        this.flaggedCards = flaggedCards;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        // 1. Red yarn: a curve that sags under "gravity" between the two pins
        for (BoardLink link : links) {
            View from = cards.get(link.getFrom());
            View to = cards.get(link.getTo());
            if (from == null || to == null) continue;

            float ax = pinX(from), ay = pinY(from);
            float bx = pinX(to), by = pinY(to);
            float sag = Math.min(maxSag, (float) Math.hypot(bx - ax, by - ay) * 0.12f);

            path.reset();
            path.moveTo(ax, ay);
            path.quadTo((ax + bx) / 2f, (ay + by) / 2f + sag, bx, by);

            canvas.save();
            canvas.translate(0, shadowDy);
            canvas.drawPath(path, threadShadow);
            canvas.restore();
            canvas.drawPath(path, thread);
        }

        // 2. Push pins on top of the yarn: silver, or red if the card is flagged
        for (Map.Entry<String, View> entry : cards.entrySet()) {
            View card = entry.getValue();
            float x = pinX(card);
            float y = pinY(card);

            canvas.drawCircle(x + shadowDx, y + shadowDy, pinRadius, pinShadow);

            canvas.save();
            canvas.translate(x, y);
            canvas.drawCircle(0, 0, pinRadius,
                    flaggedCards.contains(entry.getKey()) ? pinHeadFlagged : pinHead);
            canvas.drawCircle(-pinRadius * 0.35f, -pinRadius * 0.35f, pinRadius * 0.28f, pinHighlight);
            canvas.restore();
        }
    }

    private float pinX(View card) { return card.getX() + card.getWidth() / 2f; }
    private float pinY(View card) { return card.getY() + pinOffset; }
}