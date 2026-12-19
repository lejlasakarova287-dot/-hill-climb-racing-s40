import javax.microedition.lcdui.*;
import java.util.Random;

public class GameCanvasZil extends Canvas implements Runnable {
    private boolean run = false, over = false, gas = false, brk = false;
    private int W = 240, H = 320, state = 0;
    private GarageMenu menu = new GarageMenu();
    private int cx = 6000, cy = 15000, vx = 0, vy = 0, ang = 0, av = 0, fuel = 10000, maxFuel = 10000, dist = 0, airT = 0, bonT = 0;
    private String msg = "", bonM = "";
    private int[] ty = new int[800], it = new int[800];

    public GameCanvasZil() { setFullScreenMode(true); }

    private void startRace() {
        int c = menu.carIdx, m = menu.mapIdx; Random r = new Random(42 + m * 100);
        cx = 6000; cy = 15000; vx = vy = ang = av = dist = airT = bonT = 0;
        maxFuel = 10000 + c * 1500 + menu.upg[c][3] * 1800; fuel = maxFuel; over = false; state = 1;
        for (int i = 0; i < 800; i++) {
            int amp = Math.min(72, 16 + i / 10 + m * 6);
            ty[i] = i < 10 ? 215 : 215 + (VehicleDraw.sin(i * (16 + m * 2)) * amp + VehicleDraw.sin(i * 6) * (amp / 2)) / 100;
            it[i] = (i > 12 && i % 48 == 0) ? 2 : (i > 12 && i % 6 == 0 && r.nextInt(10) > 2) ? 1 : 0;
        }
    }

    private int ground(int x) {
        int i = x / 20; if (i < 0) return ty[0]; if (i >= 798) return ty[798];
        return ty[i] + ((ty[i + 1] - ty[i]) * (x % 20)) / 20;
    }

    public void start() { run = true; new Thread(this).start(); }
    public void stop() { run = false; menu.save(); }

    public void run() {
        while (run) {
            long t = System.currentTimeMillis(); W = getWidth(); H = getHeight();
            if (state == 1 && !over) updateGame();
            repaint(); serviceRepaints();
            long sl = 33 - (System.currentTimeMillis() - t);
            if (sl > 0) try { Thread.sleep(sl); } catch (Exception e) {}
        }
    }

    private void updateGame() {
        int c = menu.carIdx, m = menu.mapIdx, px = cx / 100, py = cy / 100, ca = VehicleDraw.cos(ang), sa = VehicleDraw.sin(ang), wb = 18 + c * 3;
        int gr = ground(px - (wb * ca) / 100), gf = ground(px + (wb * ca) / 100);
        boolean onG = (py - (wb * sa) / 100 + 12 >= gr) || (py + (wb * sa) / 100 + 12 >= gf);
        vy += (m == 2) ? 22 : 46;
        int pwr = 48 + c * 10 + menu.upg[c][0] * 8, grip = 94 + menu.upg[c][2], airR = 2 + menu.upg[c][1] / 2;
        if (gas && fuel > 0) {
            fuel -= 14;
            if (onG) { vx += (pwr * ca) / 100; vy += ((pwr - 15) * sa) / 100; av -= Math.max(1, 3 - menu.upg[c][1] / 2); }
            else av -= airR;
        } else fuel -= 3;
        if (brk) { if (onG) { vx -= (pwr - 8); av += 2; } else av += airR; }
        int mSpd = 850 + c * 90 + menu.upg[c][0] * 70;
        vx = Math.max(-450, Math.min(mSpd, (vx * grip) / 100)); cx = Math.max(2000, cx + vx); cy += vy;
        int tg = (gr + gf) / 2 - 12;
        if (cy / 100 >= tg) {
            if (airT > 28) { int b = (airT / 10) * 15; menu.coins += b; bonM = "AIR +$" + b; bonT = 35; }
            airT = 0; cy = tg * 100; if (vy > 0) vy = 0;
            int sl = Math.max(-58, Math.min(58, ((gf - gr) * 100) / (wb * 2)));
            ang = (ang * (2 + menu.upg[c][1] / 2) + sl) / (3 + menu.upg[c][1] / 2); av = 0;
        } else { ang += av; airT++; }
        if (bonT > 0) bonT--;
        int na = ang % 360; if (na > 180) na -= 360; if (na < -180) na += 360;
        if (onG && Math.abs(na) > 105) { over = true; msg = "KRYSHA!"; menu.save(); }
        if (fuel <= 0) { fuel = 0; if (Math.abs(vx) < 20) { over = true; msg = "NET BENZINA!"; menu.save(); } }
        dist = Math.max(dist, (cx - 6000) / 250);
        int cell = (cx / 100) / 20;
        for (int i = cell - 1; i <= cell + 1; i++) {
            if (i >= 0 && i < 800 && it[i] > 0) { if (it[i] == 1) menu.coins += 25 + m * 15; else fuel = maxFuel; it[i] = 0; }
        }
    }

    protected void paint(Graphics g) {
        if (state == 0) { menu.paint(g, W, H); return; }
        int m = menu.mapIdx, cam = (cx / 100) - 65;
        g.setColor(m == 0 ? 0x66B2FF : m == 1 ? 0xFFCC66 : 0x111528); g.fillRect(0, 0, W, H);
        if (m == 0) { g.setColor(0xFFFFFF); for (int i = 0; i < 5; i++) { int cl = ((i * 150 - cam / 4) % (W + 80)); if (cl < -40) cl += W + 80; g.fillRoundRect(cl, 42 + (i % 3) * 16, 44, 14, 8, 8); } }
        else if (m == 1) { g.setColor(0xFFEE44); g.fillArc(W - 55, 35, 32, 32, 0, 360); }
        else { g.setColor(0xFFFFFF); for (int i = 0; i < 18; i++) g.fillRect((i * 53) % W, (i * 29) % 160, 2, 2); }
        int s = Math.max(0, cam / 20 - 1), e = Math.min(798, s + W / 20 + 4);
        for (int i = s; i < e; i++) {
            int x1 = i * 20 - cam, y1 = ty[i], x2 = x1 + 20, y2 = ty[i + 1];
            g.setColor(m == 0 ? 0x7A4922 : m == 1 ? 0xC88A36 : 0x555866);
            g.fillTriangle(x1, y1, x2, y2, x1, H); g.fillTriangle(x2, y2, x2, H, x1, H);
            g.setColor(m == 0 ? 0x2E9E36 : m == 1 ? 0xE6B84C : 0x888C9E);
            for (int t = 0; t < 4; t++) g.drawLine(x1, y1 + t, x2, y2 + t);
            if (i % 9 == 0 && m < 2) {
                if (m == 0) { g.setColor(0x4A2E15); g.fillRect(x1 + 6, y1 - 14, 4, 14); g.setColor(0x1E6B24); g.fillTriangle(x1, y1 - 12, x1 + 16, y1 - 12, x1 + 8, y1 - 30); }
                else { g.setColor(0x2D8A36); g.fillRect(x1 + 6, y1 - 22, 5, 22); g.fillRect(x1 + 2, y1 - 15, 4, 4); g.fillRect(x1 + 11, y1 - 18, 4, 4); }
            }
            if (it[i] == 1) { g.setColor(0xFFD700); g.fillArc(x1 - 6, y1 - 22, 12, 12, 0, 360); }
            else if (it[i] == 2) { g.setColor(0xE62222); g.fillRect(x1 - 7, y1 - 24, 14, 16); g.setColor(0xFFFFFF); g.drawString("F", x1 - 3, y1 - 23, 20); }
        }
        VehicleDraw.draw(g, (cx / 100) - cam, cy / 100, ang, menu.carIdx);
        g.setColor(0x111111); g.fillRect(6, 6, 94, 14);
        int fw = (fuel * 90) / maxFuel; g.setColor(fw < 22 ? 0xFF2222 : 0x33CC33); g.fillRect(8, 8, fw, 10);
        g.setColor(0xFFFFFF); g.drawString("FUEL", 10, 7, 20);
        g.setColor(m == 2 ? 0xFFFFFF : 0x000000); g.drawString(dist + "m", W - 8, 6, 24);
        g.setColor(0xFFD700); g.drawString("$" + menu.coins, W - 8, 20, 24);
        if (bonT > 0) { g.setColor(0x00FF88); g.drawString(bonM, W / 2, 42, 17); }
        g.setColor(0x222222); g.fillArc(W / 2 - 22, H - 46, 44, 44, 0, 180);
        g.setColor(0xFFFFFF); g.fillArc(W / 2 - 19, H - 43, 38, 38, 0, 180);
        int rA = 180 - Math.min(180, (Math.abs(vx) * 180) / 1100);
        g.setColor(0xFF0000); g.drawLine(W / 2, H - 24, W / 2 + (16 * VehicleDraw.cos(rA)) / 100, H - 24 - (16 * VehicleDraw.sin(rA)) / 100);
        g.setColor(brk ? 0xEE2222 : 0x882222); g.fillRoundRect(4, H - 46, 64, 42, 8, 8);
        g.setColor(gas ? 0x22EE22 : 0x228822); g.fillRoundRect(W - 68, H - 46, 64, 42, 8, 8);
        g.setColor(0xFFFFFF); g.drawString("BRAKE", 36, H - 31, 17); g.drawString("GAS", W - 36, H - 31, 17);
        if (over) {
            g.setColor(0x000000); g.fillRect(16, H / 2 - 48, W - 32, 96);
            g.setColor(0xFF4444); g.drawString(msg, W / 2, H / 2 - 36, 17);
            g.setColor(0xFFFFFF); g.drawString("Dist: " + dist + "m | $" + menu.coins, W / 2, H / 2 - 14, 17);
            g.setColor(0x33CC33); g.fillRect(26, H / 2 + 12, 84, 24);
            g.setColor(0x3377CC); g.fillRect(W - 110, H / 2 + 12, 84, 24);
            g.setColor(0xFFFFFF); g.drawString("AGAIN", 68, H / 2 + 17, 17); g.drawString("GARAGE", W - 68, H / 2 + 17, 17);
        }
    }

    protected void keyPressed(int k) {
        int a = getGameAction(k);
        if (state == 0) {
            if (a == UP || k == KEY_NUM2) menu.sel = (menu.sel + 6) % 7;
            else if (a == DOWN || k == KEY_NUM8) menu.sel = (menu.sel + 1) % 7;
            else if (a == LEFT || k == KEY_NUM4) menu.act(-1);
            else if (a == RIGHT || k == KEY_NUM6) menu.act(1);
            else if (a == FIRE || k == KEY_NUM5) { if (menu.act(0)) startRace(); }
            return;
        }
        if (over) { if (a == LEFT || k == KEY_NUM4) startRace(); else { state = 0; menu.save(); } return; }
        if (a == RIGHT || k == KEY_NUM6 || k == KEY_POUND) gas = true; else if (a == LEFT || k == KEY_NUM4 || k == KEY_STAR) brk = true;
    }

    protected void keyReleased(int k) {
        int a = getGameAction(k);
        if (a == RIGHT || k == KEY_NUM6 || k == KEY_POUND) gas = false; else if (a == LEFT || k == KEY_NUM4 || k == KEY_STAR) brk = false;
    }

    protected void pointerPressed(int x, int y) {
        if (state == 0) {
            if (y < 105) { menu.carIdx = (menu.carIdx + (x > W / 2 ? 1 : 3)) % 4; menu.sel = 0; }
            else if (y >= 270) { menu.sel = 6; if (menu.act(0)) startRace(); }
            else { int r = (y - 112) / 26; if (r >= 0 && r < 6) { menu.sel = r; if (r <= 1 && (x < 55 || x > W - 55)) menu.act(x > W / 2 ? 1 : -1); else if (menu.act(0)) startRace(); } }
            return;
        }
        if (over) { if (x < W / 2) startRace(); else { state = 0; menu.save(); } return; }
        if (x > W / 2) gas = true; else brk = true;
    }

    protected void pointerReleased(int x, int y) { gas = brk = false; }
}
