import javax.microedition.lcdui.Graphics;

public class VehicleDraw {
    public static int sin(int d) {
        d %= 360; if (d < 0) d += 360;
        int s = d > 180 ? -1 : 1; if (d > 180) d -= 180;
        return s * (400 * d * (180 - d)) / (40500 - d * (180 - d));
    }

    public static int cos(int d) { return sin(d + 90); }

    public static void draw(Graphics g, int zx, int zy, int deg, int type) {
        int c = cos(deg), sn = sin(deg), wb = 18 + type * 3;
        if (type == 0) {
            g.setColor(0xEE5522); g.fillRoundRect(zx - 18, zy - 14, 36, 12, 6, 6);
            g.fillRoundRect(zx - 10, zy - 21, 20, 10, 5, 5);
            g.setColor(0xCCEEFF); g.fillRect(zx + 2, zy - 19, 6, 6);
        } else if (type == 1) {
            g.setColor(0x3A5F27); g.fillRect(zx - 20, zy - 15, 40, 12);
            g.fillRect(zx - 16, zy - 23, 26, 9);
            g.setColor(0xCCEEFF); g.fillRect(zx + 3, zy - 21, 5, 6);
        } else if (type == 2) {
            g.setColor(0x4E6B32); g.fillRect(zx - 25, zy - 16, 26, 12);
            g.setColor(0x2B7DE9); g.fillRoundRect(zx + 1, zy - 21, 15, 17, 4, 4);
            g.fillRoundRect(zx + 14, zy - 14, 11, 10, 3, 3);
            g.setColor(0xFFFFFF); g.fillRect(zx + 22, zy - 12, 3, 7);
            g.setColor(0xCCEEFF); g.fillRect(zx + 9, zy - 19, 5, 6);
        } else {
            g.setColor(0x5A6644); g.fillRect(zx - 28, zy - 18, 32, 14);
            g.setColor(0xDD6611); g.fillRect(zx + 5, zy - 23, 18, 19);
            g.setColor(0xCCEEFF); g.fillRect(zx + 15, zy - 20, 6, 7);
        }
        int rx = zx - (wb * c) / 100 - (9 * sn) / 100, ry = zy - (wb * sn) / 100 + (9 * c) / 100;
        int fx = zx + (wb * c) / 100 - (9 * sn) / 100, fy = zy + (wb * sn) / 100 + (9 * c) / 100, wr = 8 + type;
        g.setColor(0x181818); g.fillArc(rx - wr, ry - wr, wr * 2, wr * 2, 0, 360); g.fillArc(fx - wr, fy - wr, wr * 2, wr * 2, 0, 360);
        g.setColor(0xBBBBBB); g.fillArc(rx - wr / 2, ry - wr / 2, wr, wr, 0, 360); g.fillArc(fx - wr / 2, fy - wr / 2, wr, wr, 0, 360);
    }
}
