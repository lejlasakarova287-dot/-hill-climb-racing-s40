import javax.microedition.lcdui.*;
import java.util.Random;

public class GameCanvasZil extends Canvas implements Runnable {
    private boolean run = false, over = false, gas = false, brk = false;
    private int W = 240, H = 320, cx = 6000, cy = 15000, vx = 0, vy = 0, ang = 0, av = 0;
    private int fuel = 10000, coins = 0, dist = 0;
    private String msg = "";
    private int[] ty = new int[600], it = new int[600];

    public GameCanvasZil() {
        setFullScreenMode(true);
        reset();
    }

    private void reset() {
        Random r = new Random(42);
        cx = 6000; cy = 15000; vx = vy = ang = av = coins = dist = 0;
        fuel = 10000; over = false;
        for (int i = 0; i < 600; i++) {
            int amp = Math.min(65, 15 + i / 12);
            ty[i] = i < 10 ? 210 : 210 + (sin(i * 18) * amp + sin(i * 7) * (amp / 2)) / 100;
            it[i] = (i > 12 && i % 45 == 0) ? 2 : (i > 12 && i % 7 == 0 && r.nextInt(10) > 3) ? 1 : 0;
        }
    }

    private int sin(int d) {
        d %= 360; if (d < 0) d += 360;
        int s = d > 180 ? -1 : 1; if (d > 180) d -= 180;
        return s * (400 * d * (180 - d)) / (40500 - d * (180 - d));
    }

    private int cos(int d) { return sin(d + 90); }

    private int ground(int x) {
        int i = x / 20;
        if (i < 0) return ty[0];
        if (i >= 598) return ty[598];
        return ty[i] + ((ty[i + 1] - ty[i]) * (x % 20)) / 20;
    }

    public void start() { run = true; new Thread(this).start(); }
    public void stop() { run = false; }

    public void run() {
        while (run) {
            long t = System.currentTimeMillis();
            W = getWidth(); H = getHeight();
            if (!over) update();
            repaint(); serviceRepaints();
            long sl = 33 - (System.currentTimeMillis() - t);
            if (sl > 0) try { Thread.sleep(sl); } catch (Exception e) {}
        }
    }

    private void update() {
        int px = cx / 100, py = cy / 100, ca = cos(ang), sa = sin(ang);
        int gr = ground(px - (22 * ca) / 100), gf = ground(px + (22 * ca) / 100);
        boolean onG = (py - (22 * sa) / 100 + 12 >= gr) || (py + (22 * sa) / 100 + 12 >= gf);
        vy += 45;
        if (gas && fuel > 0) {
            fuel -= 14;
            if (onG) { vx += (55 * ca) / 100; vy += (35 * sa) / 100; av -= 2; } else av -= 3;
        } else fuel -= 3;
        if (brk) { if (onG) { vx -= 45; av += 2; } else av += 3; }
        vx = Math.max(-450, Math.min(950, (vx * 96) / 100));
        cx = Math.max(2000, cx + vx); cy += vy;
        int tg = (gr + gf) / 2 - 12;
        if (cy / 100 >= tg) {
            cy = tg * 100; if (vy > 0) vy = 0;
            int sl = Math.max(-55, Math.min(55, ((gf - gr) * 100) / 44));
            ang = (ang * 3 + sl) / 4; av = 0;
        } else ang += av;
        int na = ang % 360; if (na > 180) na -= 360; if (na < -180) na += 360;
        if (onG && Math.abs(na) > 105) { over = true; msg = "KRYSHA!"; }
        if (fuel <= 0) { fuel = 0; if (Math.abs(vx) < 20) { over = true; msg = "NET BENZINA!"; } }
        dist = Math.max(dist, (cx - 6000) / 250);
        int c = (cx / 100) / 20;
        for (int i = c - 1; i <= c + 1; i++) {
            if (i >= 0 && i < 600 && it[i] > 0) {
                if (it[i] == 1) coins += 25; else fuel = 10000;
                it[i] = 0;
            }
        }
    }

    protected void paint(Graphics g) {
        g.setColor(0x66B2FF); g.fillRect(0, 0, W, H);
        int cam = (cx / 100) - 65, s = Math.max(0, cam / 20 - 1), e = Math.min(598, s + W / 20 + 4);
        for (int i = s; i < e; i++) {
            int x1 = i * 20 - cam, y1 = ty[i], x2 = x1 + 20, y2 = ty[i + 1];
            g.setColor(0x7A4922); g.fillTriangle(x1, y1, x2, y2, x1, H); g.fillTriangle(x2, y2, x2, H, x1, H);
            g.setColor(0x2E9E36); g.drawLine(x1, y1, x2, y2); g.drawLine(x1, y1 + 1, x2, y2 + 1);
            if (it[i] == 1) { g.setColor(0xFFD700); g.fillArc(x1 - 6, y1 - 22, 12, 12, 0, 360); }
            else if (it[i] == 2) { g.setColor(0xE62222); g.fillRect(x1 - 7, y1 - 24, 14, 16); }
        }
        int zx = (cx / 100) - cam, zy = cy / 100, c = cos(ang), sn = sin(ang);
        g.setColor(0x1E5AA8); g.fillRoundRect(zx - (14 * c) / 100 + (8 * sn) / 100 - 16, zy - (14 * sn) / 100 - (8 * c) / 100 - 9, 32, 14, 3, 3);
        g.setColor(0x3B8AD9); g.fillRoundRect(zx + (12 * c) / 100 + (11 * sn) / 100 - 10, zy + (12 * sn) / 100 - (11 * c) / 100 - 11, 20, 18, 5, 5);
        int rx = zx - (20 * c) / 100 - (10 * sn) / 100, ry = zy - (20 * sn) / 100 + (10 * c) / 100;
        int fx = zx + (20 * c) / 100 - (10 * sn) / 100, fy = zy + (20 * sn) / 100 + (10 * c) / 100;
        g.setColor(0x1A1A1A); g.fillArc(rx - 9, ry - 9, 18, 18, 0, 360); g.fillArc(fx - 9, fy - 9, 18, 18, 0, 360);
        g.setColor(0xCCCCCC); g.fillArc(rx - 4, ry - 4, 8, 8, 0, 360); g.fillArc(fx - 4, fy - 4, 8, 8, 0, 360);
        g.setColor(0x222222); g.fillRect(8, 8, 94, 14);
        g.setColor(fuel < 2500 ? 0xFF2222 : 0x33CC33); g.fillRect(10, 10, (fuel * 90) / 10000, 10);
        g.setColor(0x000000); g.drawString(dist + "m $" + coins, W - 8, 8, 24);
        g.setColor(brk ? 0xCC2222 : 0x662222); g.fillRect(6, H - 46, 64, 42);
        g.setColor(gas ? 0x22CC22 : 0x226622); g.fillRect(W - 70, H - 46, 64, 42);
        g.setColor(0xFFFFFF); g.drawString("BRAKE", 38, H - 32, 17); g.drawString("GAS", W - 38, H - 32, 17);
        if (over) {
            g.setColor(0x000000); g.fillRect(20, H / 2 - 40, W - 40, 80);
            g.setColor(0xFF4444); g.drawString(msg, W / 2, H / 2 - 25, 17);
            g.setColor(0xFFFFFF); g.drawString(dist + "m - Tap/OK", W / 2, H / 2 + 5, 17);
        }
    }

    protected void keyPressed(int k) {
        if (over) { reset(); return; }
        int a = getGameAction(k);
        if (a == RIGHT || k == KEY_NUM6 || k == KEY_POUND) gas = true;
        else if (a == LEFT || k == KEY_NUM4 || k == KEY_STAR) brk = true;
    }

    protected void keyReleased(int k) {
        int a = getGameAction(k);
        if (a == RIGHT || k == KEY_NUM6 || k == KEY_POUND) gas = false;
        else if (a == LEFT || k == KEY_NUM4 || k == KEY_STAR) brk = false;
    }

    protected void pointerPressed(int x, int y) { if (over) reset(); else if (x > W / 2) gas = true; else brk = true; }
    protected void pointerReleased(int x, int y) { gas = brk = false; }
}
