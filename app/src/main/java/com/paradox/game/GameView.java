package com.paradox.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class GameView extends View {

    private static final int TICK_MS = 16;
    private static final long MOVE_COOLDOWN_MS = 110;

    private static final int COL_WALL = Color.rgb(45, 45, 52);
    private static final int COL_FLOOR = Color.rgb(226, 226, 232);
    private static final int COL_GRID_LINE = Color.rgb(200, 200, 208);
    private static final int COL_BUTTON_OFF = Color.rgb(190, 110, 40);
    private static final int COL_BUTTON_ON = Color.rgb(255, 205, 70);
    private static final int COL_DOOR_CLOSED = Color.rgb(120, 45, 45);
    private static final int COL_DOOR_OPEN = Color.rgb(150, 220, 150);
    private static final int COL_GOAL = Color.rgb(15, 15, 18);
    private static final int[] COL_ECHO = {
            Color.argb(165, 70, 110, 230),
            Color.argb(165, 160, 70, 220),
            Color.argb(165, 70, 200, 210)
    };

    private final List<Level> levels;
    private int levelIndex = 0;
    private Level level;

    private Pt playerPos;
    private final List<int[]> log = new ArrayList<>(); // {frame, col, row}
    private int frame = 0;
    private int delayFrames = 0;
    private boolean solved = false;
    private long lastMoveTime = 0;

    private float cellSize = 48f;
    private float boardLeft = 0f, boardTop = 0f;
    private static final float HUD_DP = 90f;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!solved) frame++;
            invalidate();
            handler.postDelayed(this, TICK_MS);
        }
    };

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        levels = Level.buildLevels();
        loadLevel(0);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private float sp(float value) {
        return value * getResources().getDisplayMetrics().scaledDensity;
    }

    public void loadLevel(int idx) {
        levelIndex = ((idx % levels.size()) + levels.size()) % levels.size();
        level = levels.get(levelIndex);
        playerPos = new Pt(level.start.c, level.start.r);
        log.clear();
        frame = 0;
        log.add(new int[]{0, playerPos.c, playerPos.r});
        solved = false;
        delayFrames = (int) Math.round(level.delaySeconds * 1000.0 / TICK_MS);
        computeLayout();
        invalidate();
    }

    public void restartLevel() {
        loadLevel(levelIndex);
    }

    public void nextLevel() {
        loadLevel(levelIndex + 1);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        computeLayout();
    }

    private void computeLayout() {
        int w = getWidth();
        int h = getHeight();
        if (level == null || w <= 0 || h <= 0) return;
        float hudPx = dp(HUD_DP);
        float availW = w;
        float availH = h - hudPx;
        float sizeByW = availW / level.cols;
        float sizeByH = availH / level.rows;
        cellSize = Math.max(16f, Math.min(sizeByW, sizeByH));
        boardLeft = (w - cellSize * level.cols) / 2f;
        boardTop = hudPx + (availH - cellSize * level.rows) / 2f;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        handler.removeCallbacks(tick);
        handler.post(tick);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacks(tick);
    }

    private int[] queryLog(int targetFrame) {
        if (targetFrame < 0) return null;
        int[] best = log.get(0);
        for (int[] entry : log) {
            if (entry[0] <= targetFrame) best = entry;
            else break;
        }
        return best;
    }

    private boolean isDoorOpen(char doorLetter) {
        char buttonId = level.buttonIdForDoor(doorLetter);
        Pt bp = level.buttons.get(buttonId);
        if (bp == null) return false;
        return isPositionActive(bp);
    }

    private boolean isButtonActive(Pt bp) {
        return isPositionActive(bp);
    }

    private boolean isPositionActive(Pt bp) {
        if (playerPos.same(bp)) return true;
        for (int k = 1; k <= level.echoCount; k++) {
            int[] e = queryLog(frame - k * delayFrames);
            if (e != null && bp.same(e[1], e[2])) return true;
        }
        return false;
    }

    public void tryMove(int dx, int dy) {
        if (level == null) return;
        long now = System.currentTimeMillis();
        if (now - lastMoveTime < MOVE_COOLDOWN_MS) return;
        if (solved) return;

        int nc = playerPos.c + dx;
        int nr = playerPos.r + dy;
        if (level.isWall(nc, nr)) return;
        if (level.isDoor(nc, nr) && !isDoorOpen(level.doorLetterAt(nc, nr))) return;

        playerPos = new Pt(nc, nr);
        lastMoveTime = now;
        log.add(new int[]{frame, nc, nr});
        if (playerPos.same(level.goal)) {
            solved = true;
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.rgb(24, 24, 28));
        if (level == null) return;

        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(sp(20));
        titlePaint.setFakeBoldText(true);
        canvas.drawText(level.name, dp(14), dp(28), titlePaint);

        Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hintPaint.setColor(Color.rgb(210, 210, 220));
        hintPaint.setTextSize(sp(13));
        float hy = dp(50);
        for (String line : level.hint.split("\n")) {
            canvas.drawText(line, dp(14), hy, hintPaint);
            hy += dp(17);
        }

        Paint cellPaint = new Paint();
        Paint linePaint = new Paint();
        linePaint.setColor(COL_GRID_LINE);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(dp(1));

        for (int r = 0; r < level.rows; r++) {
            for (int c = 0; c < level.cols; c++) {
                char ch = level.grid[r][c];
                float x = boardLeft + c * cellSize;
                float y = boardTop + r * cellSize;
                int fill;
                if (ch == '#') fill = COL_WALL;
                else if (ch >= '1' && ch <= '9') fill = isButtonActive(level.buttons.get(ch)) ? COL_BUTTON_ON : COL_BUTTON_OFF;
                else if (ch >= 'A' && ch <= 'Z') fill = isDoorOpen(ch) ? COL_DOOR_OPEN : COL_DOOR_CLOSED;
                else fill = COL_FLOOR;

                cellPaint.setColor(fill);
                canvas.drawRect(x, y, x + cellSize, y + cellSize, cellPaint);
                canvas.drawRect(x, y, x + cellSize, y + cellSize, linePaint);

                if (ch == 'G') {
                    float pad = cellSize * 0.18f;
                    Paint goalPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                    goalPaint.setColor(COL_GOAL);
                    RectF rf = new RectF(x + pad, y + pad, x + cellSize - pad, y + cellSize - pad);
                    canvas.drawRoundRect(rf, dp(6), dp(6), goalPaint);
                }
            }
        }

        for (int k = level.echoCount; k >= 1; k--) {
            int[] e = queryLog(frame - k * delayFrames);
            if (e == null) continue;
            float x = boardLeft + e[1] * cellSize;
            float y = boardTop + e[2] * cellSize;
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(COL_ECHO[(k - 1) % COL_ECHO.length]);
            float pad = cellSize * 0.16f;
            RectF rf = new RectF(x + pad, y + pad, x + cellSize - pad, y + cellSize - pad);
            canvas.drawRoundRect(rf, dp(8), dp(8), p);
        }

        {
            float x = boardLeft + playerPos.c * cellSize;
            float y = boardTop + playerPos.r * cellSize;
            float pad = cellSize * 0.12f;
            RectF rf = new RectF(x + pad, y + pad, x + cellSize - pad, y + cellSize - pad);

            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(Color.WHITE);
            canvas.drawRoundRect(rf, dp(6), dp(6), p);

            Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
            border.setColor(Color.BLACK);
            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(dp(2));
            canvas.drawRoundRect(rf, dp(6), dp(6), border);
        }

        if (solved) {
            Paint overlay = new Paint();
            overlay.setColor(Color.argb(160, 0, 0, 0));
            canvas.drawRect(boardLeft, boardTop, boardLeft + level.cols * cellSize,
                    boardTop + level.rows * cellSize, overlay);

            Paint msgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            msgPaint.setColor(Color.WHITE);
            msgPaint.setTextSize(sp(18));
            msgPaint.setFakeBoldText(true);
            msgPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Solved! Tap Next Level",
                    boardLeft + level.cols * cellSize / 2f,
                    boardTop + level.rows * cellSize / 2f,
                    msgPaint);
        }
    }
}
