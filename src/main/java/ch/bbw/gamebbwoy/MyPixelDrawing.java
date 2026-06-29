package ch.bbw.gamebbwoy;

import ch.bbw.gamebbwoy.api.ButtonListener;
import ch.bbw.gamebbwoy.api.PixelColor;
import ch.bbw.gamebbwoy.api.PixelDisplay;
import ch.bbw.gamebbwoy.api.PixelDrawing;
import ch.bbw.gamebbwoy.internal.GameBbwoy;

public class MyPixelDrawing implements PixelDrawing, ButtonListener {

    // ── GAME STATES ─────────────────────────────────────────────────────────
    private enum GameState { INTRO, START_SCREEN, PLAYING, PAUSED, GAME_OVER }
    private GameState state = GameState.INTRO;

    // ── INTRO ────────────────────────────────────────────────────────────────
    private int introTick = 0;
    private static final int INTRO_DURATION = 200;

    // ── BALL  (8×8 Sprite, 4 Rotationsframes) ────────────────────────────────
    // 0=WHITE(Glanz) 1=LOW(Schatten) 2=HIGH(Körper) 3=BLACK(Rand) 4=transparent
    // Runder Ball: dunkler Rand, heller Körper, Glanz oben-links, Schatten unten-rechts
    // Nähte rotieren durch alle 4 Frames

    // Frame 0 – Naht vertikal
    private static final int[][] BALL_F0 = {
            {4,4,3,2,2,3,4,4},
            {4,3,2,0,2,2,3,4},
            {3,2,0,2,2,2,2,3},
            {2,2,2,2,3,2,2,2},
            {2,2,2,3,1,2,2,2},
            {3,2,2,2,2,1,2,3},
            {4,3,2,2,2,2,3,4},
            {4,4,3,1,1,3,4,4},
    };
    // Frame 1 – Naht diagonal /
    private static final int[][] BALL_F1 = {
            {4,4,3,2,2,3,4,4},
            {4,3,2,0,2,2,3,4},
            {3,2,0,2,2,3,2,3},
            {2,2,2,2,3,1,2,2},
            {2,2,2,3,1,2,2,2},
            {3,2,3,2,2,1,2,3},
            {4,3,2,2,2,2,3,4},
            {4,4,3,1,1,3,4,4},
    };
    // Frame 2 – Naht horizontal
    private static final int[][] BALL_F2 = {
            {4,4,3,2,2,3,4,4},
            {4,3,2,0,2,2,3,4},
            {3,2,0,2,2,2,2,3},
            {3,3,3,3,3,3,3,3},
            {2,2,2,2,2,2,2,2},
            {3,2,2,2,2,1,2,3},
            {4,3,2,2,2,2,3,4},
            {4,4,3,1,1,3,4,4},
    };
    // Frame 3 – Naht diagonal \
    private static final int[][] BALL_F3 = {
            {4,4,3,2,2,3,4,4},
            {4,3,3,0,2,2,3,4},
            {3,3,0,2,2,2,2,3},
            {2,2,2,2,2,1,2,2},
            {2,2,2,2,3,1,2,2},
            {3,2,2,3,2,1,2,3},
            {4,3,2,2,2,2,3,4},
            {4,4,3,1,1,3,4,4},
    };
    private static final int[][][] BALL_FRAMES = {BALL_F0, BALL_F1, BALL_F2, BALL_F3};
    private static final int BALL_SIZE  = 8;
    private int ballAnimTick = 0;
    private static final int BALL_ANIM_SPEED = 6; // schnellere Rotation

    // ── BALL PHYSIK ──────────────────────────────────────────────────────────
    private double ballX = 80, ballY = 72;
    private double ballVX = 2.0, ballVY = 1.5;

    // ── SCHLÄGER  (nun 4px breit für mehr Präsenz) ───────────────────────────
    private static final int PADDLE_W      = 4;
    private static final int PADDLE_H      = 22;
    private static final int PADDLE_SPEED  = 3;

    private int playerY = 62;
    private final int playerX = 8;
    private boolean movingUp   = false;
    private boolean movingDown = false;

    private int aiY = 62;
    private final int aiX = 148;

    // ── PUNKTE & ENDE ────────────────────────────────────────────────────────
    private int playerScore = 0;
    private int aiScore     = 0;
    private static final int WIN_SCORE = 5;
    private boolean playerWon = false;

    // ── PUNKT-PAUSE ──────────────────────────────────────────────────────────
    private boolean pointPause    = false;
    private int     pointPauseTick = 0;
    private static final int POINT_PAUSE_DURATION = 90;

    // ── PARTIKEL-EFFEKT bei Punktgewinn ──────────────────────────────────────
    private int[] pX = new int[12], pY = new int[12];
    private int[] pVX = new int[12], pVY = new int[12];
    private int   pLife = 0;

    // ── MAIN ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) throws Throwable {
        GameBbwoy.playGame(new MyPixelDrawing());
    }

    // ── TICK DISPATCHER ──────────────────────────────────────────────────────
    @Override
    public void tick(PixelDisplay g) {
        g.clear();
        switch (state) {
            case INTRO        -> tickIntro(g);
            case START_SCREEN -> tickStartScreen(g);
            case PLAYING      -> tickPlaying(g);
            case PAUSED       -> tickPaused(g);
            case GAME_OVER    -> tickGameOver(g);
        }
    }

    // ── INTRO ────────────────────────────────────────────────────────────────
    private void tickIntro(PixelDisplay g) {
        introTick++;
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        ballAnimTick++;

        // Scanlines (jede 2. Zeile leicht markiert)
        for (int y = 0; y < H; y += 3)
            for (int x = 0; x < W; x += 2)
                g.setPixel(x, y, PixelColor.LOW);

        // Ball fährt von oben rein
        int bY = (int) Math.min(H / 2 - 28, (introTick - 5) * 2.2);
        int frame = (ballAnimTick / BALL_ANIM_SPEED) % 4;
        drawSprite(g, BALL_FRAMES[frame], BALL_SIZE, W / 2 - BALL_SIZE / 2, bY);

        // "PONG" in groß erscheint nach 50 Ticks mit Bounce
        if (introTick > 50) {
            int bounce = (introTick > 80) ? 0 : -(int)(Math.abs(Math.sin((introTick - 50) * 0.3)) * 5);
            drawBigText(g, "PONG", W / 2 - 20, H / 2 - 8 + bounce, PixelColor.BLACK);
        }

        // Untertitel
        if (introTick > 100) {
            drawText(g, "BY BBW", W / 2 - 11, H / 2 + 14, PixelColor.HIGH);
        }

        // Blinkende Linie unten
        if ((introTick / 10) % 2 == 0) {
            for (int x = W / 2 - 20; x < W / 2 + 20; x++)
                g.setPixel(x, H - 8, PixelColor.HIGH);
        }

        if (introTick >= INTRO_DURATION) state = GameState.START_SCREEN;
    }

    // ── START SCREEN ─────────────────────────────────────────────────────────
    private void tickStartScreen(PixelDisplay g) {
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        ballAnimTick++;

        // Hintergrund: Raster
        for (int y = 0; y < H; y += 8)
            for (int x = 0; x < W; x += 8)
                g.setPixel(x, y, PixelColor.LOW);

        // Mittellinie (gestrichelt)
        for (int y = 0; y < H; y += 6) {
            g.setPixel(W / 2, y,     PixelColor.HIGH);
            g.setPixel(W / 2, y + 1, PixelColor.HIGH);
            g.setPixel(W / 2, y + 2, PixelColor.HIGH);
        }

        // Animierter Ball – bounced oben
        int bY = 12 + (int)(Math.abs(Math.sin(ballAnimTick * 0.05)) * 6);
        int frame = (ballAnimTick / BALL_ANIM_SPEED) % 4;
        drawSprite(g, BALL_FRAMES[frame], BALL_SIZE, W / 2 - BALL_SIZE / 2, bY);

        // Großer Titel
        drawBigText(g, "PONG", W / 2 - 20, 30, PixelColor.BLACK);

        // Rahmen ums Menü
        drawHLine(g, W / 2 - 38, W / 2 + 38, 52, PixelColor.HIGH);
        drawHLine(g, W / 2 - 38, W / 2 + 38, 96, PixelColor.HIGH);
        drawVLine(g, W / 2 - 38, 52, 96, PixelColor.HIGH);
        drawVLine(g, W / 2 + 38, 52, 96, PixelColor.HIGH);

        drawText(g, "UP   DOWN", W / 2 - 18, 58, PixelColor.HIGH);
        drawText(g, "MOVE PADDLE",   W / 2 - 22, 67, PixelColor.LOW);
        drawText(g, "FIRST TO 5",    W / 2 - 20, 79, PixelColor.LOW);

        // Blinkender Start-Hinweis
        if ((ballAnimTick / 18) % 2 == 0)
            drawText(g, "PRESS SPACE", W / 2 - 22, 102, PixelColor.BLACK);

        // Spielfeldrand andeuten
        drawHLine(g, 0, W - 1, 0,     PixelColor.BLACK);
        drawHLine(g, 0, W - 1, H - 1, PixelColor.BLACK);
    }

    // ── PLAYING ──────────────────────────────────────────────────────────────
    private void tickPlaying(PixelDisplay g) {
        if (pointPause) {
            pointPauseTick++;
            if (pointPauseTick >= POINT_PAUSE_DURATION) {
                pointPause = false;
                pointPauseTick = 0;
            }
        } else {
            updateGame(g);
        }
        drawGame(g);
    }

    private void updateGame(PixelDisplay g) {
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        ballAnimTick++;

        // Spieler – Bounds strikt einhalten (1px Abstand zum Rand wegen drawPaddle-Ecken)
        if (movingUp)   playerY = Math.max(1, playerY - PADDLE_SPEED);
        if (movingDown) playerY = Math.min(H - PADDLE_H - 1, playerY + PADDLE_SPEED);

        // KI – leicht gedrosselt für Fairness
        int aiCenter = aiY + PADDLE_H / 2;
        int aiSpeed  = 2;
        if (aiCenter < (int) ballY - 1) aiY = Math.min(aiY + aiSpeed, H - PADDLE_H);
        else if (aiCenter > (int) ballY + 1) aiY = Math.max(aiY - aiSpeed, 0);

        // Ball
        ballX += ballVX;
        ballY += ballVY;

        // Wände – BALL_SIZE berücksichtigen damit der Ball nie ausserhalb gezeichnet wird
        if (ballY <= 1)                { ballY = 1;                ballVY =  Math.abs(ballVY); }
        if (ballY >= H - BALL_SIZE - 1){ ballY = H - BALL_SIZE - 1; ballVY = -Math.abs(ballVY); }

        // Spieler-Kollision
        if (ballVX < 0
                && ballX >= playerX && ballX <= playerX + PADDLE_W + 1
                && ballY + BALL_SIZE >= playerY && ballY <= playerY + PADDLE_H) {
            ballVX = Math.min(Math.abs(ballVX) + 0.15, 5.5);
            double rel = (ballY + BALL_SIZE / 2.0 - (playerY + PADDLE_H / 2.0)) / (PADDLE_H / 2.0);
            ballVY = rel * 3.0;
            spawnParticles((int) ballX, (int) ballY + BALL_SIZE / 2);
        }

        // KI-Kollision
        if (ballVX > 0
                && ballX + BALL_SIZE >= aiX && ballX <= aiX + PADDLE_W + 1
                && ballY + BALL_SIZE >= aiY && ballY <= aiY + PADDLE_H) {
            ballVX = -Math.min(Math.abs(ballVX) + 0.15, 5.5);
            double rel = (ballY + BALL_SIZE / 2.0 - (aiY + PADDLE_H / 2.0)) / (PADDLE_H / 2.0);
            ballVY = rel * 3.0;
            spawnParticles((int) ballX + BALL_SIZE, (int) ballY + BALL_SIZE / 2);
        }

        // Punkte
        if (ballX < -BALL_SIZE) {
            aiScore++;
            checkWin();
            if (state == GameState.PLAYING) resetBall(1);
        } else if (ballX >= W) {
            playerScore++;
            checkWin();
            if (state == GameState.PLAYING) resetBall(-1);
        }

        updateParticles();
    }

    private void checkWin() {
        if (playerScore >= WIN_SCORE || aiScore >= WIN_SCORE) {
            playerWon = playerScore >= WIN_SCORE;
            state = GameState.GAME_OVER;
        }
    }

    private void resetBall(int dir) {
        ballX = 80; ballY = 72;
        ballVX = 2.0 * dir;
        ballVY = (Math.random() * 2 - 1) * 1.8;
        pointPause     = true;
        pointPauseTick = 0;
    }

    // ── DRAW GAME ────────────────────────────────────────────────────────────
    private void drawGame(PixelDisplay g) {
        int W = g.getPixelWidth(), H = g.getPixelHeight();

        // Spielfeldränder
        drawHLine(g, 0, W - 1, 0,     PixelColor.BLACK);
        drawHLine(g, 0, W - 1, H - 1, PixelColor.BLACK);

        // Mittellinie – gestrichelt, schicker
        for (int y = 2; y < H - 2; y += 6) {
            g.setPixel(W / 2 - 1, y,     PixelColor.LOW);
            g.setPixel(W / 2,     y,     PixelColor.HIGH);
            g.setPixel(W / 2,     y + 1, PixelColor.HIGH);
            g.setPixel(W / 2,     y + 2, PixelColor.HIGH);
            g.setPixel(W / 2 + 1, y,     PixelColor.LOW);
        }

        // Schläger – mit Highlight-Streifen für 3D-Effekt
        drawPaddle(g, playerX, playerY);
        drawPaddle(g, aiX,     aiY);

        // Partikel
        drawParticles(g);

        // Ball
        int frame = (ballAnimTick / BALL_ANIM_SPEED) % 4;
        drawSprite(g, BALL_FRAMES[frame], BALL_SIZE, (int) ballX, (int) ballY);

        // Score – groß und zentriert
        drawBigScore(g, playerScore, W / 2 - 24, 5);
        drawBigScore(g, aiScore,     W / 2 + 10, 5);

        // Ready-Text
        if (pointPause) {
            int flash = (pointPauseTick / 8) % 2 == 0 ? 0 : 1;
            if (flash == 0)
                drawText(g, "READY", W / 2 - 10, H / 2 - 3, PixelColor.HIGH);
        }
    }

    // Schläger mit 3D-Highlight
    private void drawPaddle(PixelDisplay g, int x, int y) {
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        for (int dy = 0; dy < PADDLE_H; dy++) {
            for (int dx = 0; dx < PADDLE_W; dx++) {
                int px = x + dx, py = y + dy;
                if (px < 0 || px >= W || py < 0 || py >= H) continue;
                PixelColor c;
                if (dx == 0)                 c = PixelColor.HIGH;
                else if (dx == PADDLE_W - 1) c = PixelColor.LOW;
                else                         c = PixelColor.BLACK;
                g.setPixel(px, py, c);
            }
        }
        // Ecken nur setzen wenn innerhalb des Displays
        int topPx = x, topPy = y;
        int botPx = x, botPy = y + PADDLE_H - 1;
        if (topPx >= 0 && topPx < g.getPixelWidth() && topPy >= 0 && topPy < g.getPixelHeight())
            g.setPixel(topPx, topPy, PixelColor.LOW);
        if (botPx >= 0 && botPx < g.getPixelWidth() && botPy >= 0 && botPy < g.getPixelHeight())
            g.setPixel(botPx, botPy, PixelColor.LOW);
    }

    // ── PAUSED ───────────────────────────────────────────────────────────────
    private void tickPaused(PixelDisplay g) {
        drawGame(g);
        int W = g.getPixelWidth(), H = g.getPixelHeight();

        // Dunklere Overlay-Streifen
        for (int y = H / 2 - 15; y <= H / 2 + 15; y++)
            for (int x = W / 2 - 30; x <= W / 2 + 30; x += 2)
                g.setPixel(x, y, PixelColor.LOW);

        drawHLine(g, W / 2 - 28, W / 2 + 28, H / 2 - 14, PixelColor.HIGH);
        drawHLine(g, W / 2 - 28, W / 2 + 28, H / 2 + 14, PixelColor.HIGH);
        drawText(g, "PAUSED",     W / 2 - 12, H / 2 - 8, PixelColor.BLACK);
        drawText(g, "SPACE CONT", W / 2 - 20, H / 2 + 2, PixelColor.HIGH);
    }

    // ── GAME OVER ────────────────────────────────────────────────────────────
    private void tickGameOver(PixelDisplay g) {
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        ballAnimTick++;

        // Hintergrund-Scanlines
        for (int y = 0; y < H; y += 2)
            for (int x = 0; x < W; x += 3)
                g.setPixel(x, y, PixelColor.LOW);

        // Trophäe oder Schädel – einfaches Symbol
        if (playerWon) {
            drawTrophy(g, W / 2 - 5, 10);
        } else {
            drawSkull(g, W / 2 - 4, 10);
        }

        // Ergebnis
        PixelColor titleCol = playerWon ? PixelColor.BLACK : PixelColor.HIGH;
        drawBigText(g, playerWon ? "WIN" : "GG", W / 2 - 14, 32, titleCol);

        // Trennlinie
        drawHLine(g, W / 2 - 30, W / 2 + 30, 50, PixelColor.HIGH);

        // Score groß
        drawText(g, "SCORE", W / 2 - 10, 55, PixelColor.LOW);
        drawBigScore(g, playerScore, W / 2 - 26, 64);
        drawText(g, "-", W / 2 - 2, 69, PixelColor.LOW);
        drawBigScore(g, aiScore, W / 2 + 10, 64);

        drawHLine(g, W / 2 - 30, W / 2 + 30, 84, PixelColor.HIGH);

        // Blinkender Retry-Hinweis
        if ((ballAnimTick / 18) % 2 == 0)
            drawText(g, "SPACE RETRY", W / 2 - 22, 90, PixelColor.HIGH);

        // Kleiner animierter Ball unten
        int frame = (ballAnimTick / BALL_ANIM_SPEED) % 4;
        int bX = W / 2 - BALL_SIZE / 2 + (int)(Math.sin(ballAnimTick * 0.08) * 20);
        drawSprite(g, BALL_FRAMES[frame], BALL_SIZE, bX, H - 22);
    }

    // ── PARTIKEL ─────────────────────────────────────────────────────────────
    private void spawnParticles(int x, int y) {
        pLife = 20;
        for (int i = 0; i < 12; i++) {
            pX[i] = x; pY[i] = y;
            pVX[i] = (int)(Math.random() * 5 - 2);
            pVY[i] = (int)(Math.random() * 5 - 2);
        }
    }

    private void updateParticles() {
        if (pLife <= 0) return;
        pLife--;
        for (int i = 0; i < 12; i++) { pX[i] += pVX[i]; pY[i] += pVY[i]; }
    }

    private void drawParticles(PixelDisplay g) {
        if (pLife <= 0) return;
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        PixelColor c = pLife > 10 ? PixelColor.HIGH : PixelColor.LOW;
        for (int i = 0; i < 12; i++) {
            if (pX[i] >= 0 && pX[i] < W && pY[i] >= 0 && pY[i] < H)
                g.setPixel(pX[i], pY[i], c);
        }
    }

    // ── TROPHÄE / SKULL ──────────────────────────────────────────────────────
    private void drawTrophy(PixelDisplay g, int x, int y) {
        // kleines 9×9 Trophäen-Sprite
        int[][] t = {
                {0,1,1,1,1,1,1,1,0},
                {1,1,0,0,0,0,0,1,1},
                {1,1,0,0,0,0,0,1,1},
                {0,1,1,0,0,0,1,1,0},
                {0,0,1,1,1,1,1,0,0},
                {0,0,0,1,1,1,0,0,0},
                {0,0,1,1,1,1,1,0,0},
                {0,0,1,0,0,0,1,0,0},
                {0,1,1,1,1,1,1,1,0},
        };
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        for (int row = 0; row < 9; row++)
            for (int col = 0; col < 9; col++)
                if (t[row][col] == 1) {
                    int px = x + col, py = y + row;
                    if (px >= 0 && px < W && py >= 0 && py < H)
                        g.setPixel(px, py, PixelColor.HIGH);
                }
    }

    private void drawSkull(PixelDisplay g, int x, int y) {
        int[][] s = {
                {0,1,1,1,1,1,1,0},
                {1,1,1,1,1,1,1,1},
                {1,0,1,1,1,1,0,1},
                {1,1,1,1,1,1,1,1},
                {0,1,0,1,1,0,1,0},
                {0,0,1,1,1,1,0,0},
                {0,0,1,0,0,1,0,0},
                {0,1,1,1,1,1,1,0},
        };
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        for (int row = 0; row < 8; row++)
            for (int col = 0; col < 8; col++)
                if (s[row][col] == 1) {
                    int px = x + col, py = y + row;
                    if (px >= 0 && px < W && py >= 0 && py < H)
                        g.setPixel(px, py, PixelColor.LOW);
                }
    }

    // ── BUTTON INPUT ─────────────────────────────────────────────────────────
    @Override
    public void onButtonPress(GameButton button) {
        switch (button) {
            case UP    -> movingUp   = true;
            case DOWN  -> movingDown = true;
            case SPACE -> handleSpace();
            default    -> {}
        }
    }

    @Override
    public void onButtonRelease(GameButton button) {
        if (button == GameButton.UP)   movingUp   = false;
        if (button == GameButton.DOWN) movingDown = false;
    }

    private void handleSpace() {
        switch (state) {
            case START_SCREEN -> startNewGame();
            case PLAYING      -> state = GameState.PAUSED;
            case PAUSED       -> state = GameState.PLAYING;
            case GAME_OVER    -> {
                playerScore = 0;
                aiScore     = 0;
                resetBall(1);
                state = GameState.START_SCREEN;
            }
            default -> {}
        }
    }

    private void startNewGame() {
        playerY = 62; aiY = 62;
        playerScore = 0; aiScore = 0;
        resetBall(1);
        state = GameState.PLAYING;
    }

    // ── DRAW HELPERS ─────────────────────────────────────────────────────────

    private void drawSprite(PixelDisplay g, int[][] frame, int size, int x, int y) {
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        for (int row = 0; row < size; row++)
            for (int col = 0; col < size; col++) {
                int val = frame[row][col];
                if (val == 4) continue;
                PixelColor color = switch (val) {
                    case 0 -> PixelColor.WHITE;
                    case 1 -> PixelColor.LOW;
                    case 2 -> PixelColor.HIGH;
                    case 3 -> PixelColor.BLACK;
                    default -> PixelColor.WHITE;
                };
                int px = x + col, py = y + row;
                if (px >= 0 && px < W && py >= 0 && py < H)
                    g.setPixel(px, py, color);
            }
    }

    private void drawRect(PixelDisplay g, int x, int y, int w, int h, PixelColor c) {
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        for (int dy = 0; dy < h; dy++)
            for (int dx = 0; dx < w; dx++) {
                int px = x + dx, py = y + dy;
                if (px >= 0 && px < W && py >= 0 && py < H)
                    g.setPixel(px, py, c);
            }
    }

    private void drawHLine(PixelDisplay g, int x0, int x1, int y, PixelColor c) {
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        for (int x = x0; x <= x1; x++)
            if (x >= 0 && x < W && y >= 0 && y < H) g.setPixel(x, y, c);
    }

    private void drawVLine(PixelDisplay g, int x, int y0, int y1, PixelColor c) {
        int W = g.getPixelWidth(), H = g.getPixelHeight();
        for (int y = y0; y <= y1; y++)
            if (x >= 0 && x < W && y >= 0 && y < H) g.setPixel(x, y, c);
    }

    /** 3×5 Pixelschrift (4px Spacing) */
    private void drawText(PixelDisplay g, String text, int startX, int y, PixelColor c) {
        int x = startX;
        for (char ch : text.toCharArray()) {
            int[][] gl = getGlyph(ch);
            if (gl != null)
                for (int row = 0; row < 5; row++)
                    for (int col = 0; col < 3; col++)
                        if (gl[row][col] == 1) {
                            int px = x + col, py = y + row;
                            if (px >= 0 && px < g.getPixelWidth() && py >= 0 && py < g.getPixelHeight())
                                g.setPixel(px, py, c);
                        }
            x += 4;
        }
    }

    /** Doppelt so große Buchstaben (6×10, Skalierung 2×) */
    private void drawBigText(PixelDisplay g, String text, int startX, int y, PixelColor c) {
        int x = startX;
        for (char ch : text.toCharArray()) {
            int[][] gl = getGlyph(ch);
            if (gl != null)
                for (int row = 0; row < 5; row++)
                    for (int col = 0; col < 3; col++)
                        if (gl[row][col] == 1) {
                            int bx = x + col * 2, by = y + row * 2;
                            for (int dy = 0; dy < 2; dy++)
                                for (int dx = 0; dx < 2; dx++) {
                                    int px = bx + dx, py = by + dy;
                                    if (px >= 0 && px < g.getPixelWidth() && py >= 0 && py < g.getPixelHeight())
                                        g.setPixel(px, py, c);
                                }
                        }
            x += 8; // 3*2 + 2 Abstand
        }
    }

    /** Score in doppelter Größe */
    private void drawBigScore(PixelDisplay g, int score, int x, int y) {
        if (score >= 10) {
            drawBigText(g, String.valueOf(score / 10), x,     y, PixelColor.HIGH);
            drawBigText(g, String.valueOf(score % 10), x + 8, y, PixelColor.HIGH);
        } else {
            drawBigText(g, String.valueOf(score), x, y, PixelColor.HIGH);
        }
    }

    // ── GLYPHEN (3×5) ────────────────────────────────────────────────────────
    private int[][] getGlyph(char c) {
        return switch (c) {
            case '0' -> new int[][]{{1,1,1},{1,0,1},{1,0,1},{1,0,1},{1,1,1}};
            case '1' -> new int[][]{{0,1,0},{1,1,0},{0,1,0},{0,1,0},{1,1,1}};
            case '2' -> new int[][]{{1,1,1},{0,0,1},{1,1,1},{1,0,0},{1,1,1}};
            case '3' -> new int[][]{{1,1,1},{0,0,1},{0,1,1},{0,0,1},{1,1,1}};
            case '4' -> new int[][]{{1,0,1},{1,0,1},{1,1,1},{0,0,1},{0,0,1}};
            case '5' -> new int[][]{{1,1,1},{1,0,0},{1,1,1},{0,0,1},{1,1,1}};
            case '6' -> new int[][]{{1,1,1},{1,0,0},{1,1,1},{1,0,1},{1,1,1}};
            case '7' -> new int[][]{{1,1,1},{0,0,1},{0,1,0},{0,1,0},{0,1,0}};
            case '8' -> new int[][]{{1,1,1},{1,0,1},{1,1,1},{1,0,1},{1,1,1}};
            case '9' -> new int[][]{{1,1,1},{1,0,1},{1,1,1},{0,0,1},{1,1,1}};
            case 'A' -> new int[][]{{0,1,0},{1,0,1},{1,1,1},{1,0,1},{1,0,1}};
            case 'B' -> new int[][]{{1,1,0},{1,0,1},{1,1,0},{1,0,1},{1,1,0}};
            case 'C' -> new int[][]{{1,1,1},{1,0,0},{1,0,0},{1,0,0},{1,1,1}};
            case 'D' -> new int[][]{{1,1,0},{1,0,1},{1,0,1},{1,0,1},{1,1,0}};
            case 'E' -> new int[][]{{1,1,1},{1,0,0},{1,1,0},{1,0,0},{1,1,1}};
            case 'F' -> new int[][]{{1,1,1},{1,0,0},{1,1,0},{1,0,0},{1,0,0}};
            case 'G' -> new int[][]{{1,1,1},{1,0,0},{1,0,1},{1,0,1},{1,1,1}};
            case 'H' -> new int[][]{{1,0,1},{1,0,1},{1,1,1},{1,0,1},{1,0,1}};
            case 'I' -> new int[][]{{1,1,1},{0,1,0},{0,1,0},{0,1,0},{1,1,1}};
            case 'J' -> new int[][]{{0,0,1},{0,0,1},{0,0,1},{1,0,1},{1,1,1}};
            case 'K' -> new int[][]{{1,0,1},{1,0,1},{1,1,0},{1,0,1},{1,0,1}};
            case 'L' -> new int[][]{{1,0,0},{1,0,0},{1,0,0},{1,0,0},{1,1,1}};
            case 'M' -> new int[][]{{1,0,1},{1,1,1},{1,0,1},{1,0,1},{1,0,1}};
            case 'N' -> new int[][]{{1,0,1},{1,1,1},{1,1,1},{1,0,1},{1,0,1}};
            case 'O' -> new int[][]{{1,1,1},{1,0,1},{1,0,1},{1,0,1},{1,1,1}};
            case 'P' -> new int[][]{{1,1,1},{1,0,1},{1,1,1},{1,0,0},{1,0,0}};
            case 'Q' -> new int[][]{{1,1,1},{1,0,1},{1,0,1},{1,1,0},{0,0,1}};
            case 'R' -> new int[][]{{1,1,0},{1,0,1},{1,1,0},{1,0,1},{1,0,1}};
            case 'S' -> new int[][]{{1,1,1},{1,0,0},{1,1,1},{0,0,1},{1,1,1}};
            case 'T' -> new int[][]{{1,1,1},{0,1,0},{0,1,0},{0,1,0},{0,1,0}};
            case 'U' -> new int[][]{{1,0,1},{1,0,1},{1,0,1},{1,0,1},{1,1,1}};
            case 'V' -> new int[][]{{1,0,1},{1,0,1},{1,0,1},{1,0,1},{0,1,0}};
            case 'W' -> new int[][]{{1,0,1},{1,0,1},{1,0,1},{1,1,1},{1,0,1}};
            case 'X' -> new int[][]{{1,0,1},{1,0,1},{0,1,0},{1,0,1},{1,0,1}};
            case 'Y' -> new int[][]{{1,0,1},{1,0,1},{0,1,0},{0,1,0},{0,1,0}};
            case 'Z' -> new int[][]{{1,1,1},{0,0,1},{0,1,0},{1,0,0},{1,1,1}};
            case '-' -> new int[][]{{0,0,0},{0,0,0},{1,1,1},{0,0,0},{0,0,0}};
            case '.' -> new int[][]{{0,0,0},{0,0,0},{0,0,0},{0,0,0},{0,1,0}};
            case ' ' -> new int[][]{{0,0,0},{0,0,0},{0,0,0},{0,0,0},{0,0,0}};
            default  -> null;
        };
    }
}
//fertig