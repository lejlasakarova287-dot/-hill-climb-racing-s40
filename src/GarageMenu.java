import javax.microedition.lcdui.*;
import javax.microedition.rms.*;

public class GarageMenu {
    public int coins = 300, carIdx = 0, mapIdx = 0, sel = 0;
    public boolean[] carUnl = {true, false, false, false};
    public boolean[] mapUnl = {true, false, false};
    public int[] carPr = {0, 500, 1500, 4000};
    public int[] mapPr = {0, 800, 2000};
    public String[] carNm = {"ZAZ-968", "UAZ-469", "ZIL-130", "KAMAZ-4310"};
    public String[] mapNm = {"DEREVNYA", "PUSTYNYA", "LUNA"};
    public int[][] upg = new int[4][4];

    public GarageMenu() { load(); }

    public void load() {
        try {
            RecordStore rs = RecordStore.openRecordStore("ZilSave", true);
            if (rs.getNumRecords() > 0) {
                byte[] b = rs.getRecord(1);
                coins = ((b[0] & 255) << 24) | ((b[1] & 255) << 16) | ((b[2] & 255) << 8) | (b[3] & 255);
                carIdx = b[4]; mapIdx = b[5];
                for (int i = 0; i < 4; i++) carUnl[i] = b[6 + i] == 1;
                for (int i = 0; i < 3; i++) mapUnl[i] = b[10 + i] == 1;
                int k = 13;
                for (int c = 0; c < 4; c++) for (int u = 0; u < 4; u++) upg[c][u] = b[k++];
            }
            rs.closeRecordStore();
        } catch (Exception e) {}
    }

    public void save() {
        try {
            RecordStore rs = RecordStore.openRecordStore("ZilSave", true);
            byte[] b = new byte[32];
            b[0] = (byte)(coins >> 24); b[1] = (byte)(coins >> 16); b[2] = (byte)(coins >> 8); b[3] = (byte)coins;
            b[4] = (byte)carIdx; b[5] = (byte)mapIdx;
            for (int i = 0; i < 4; i++) b[6 + i] = (byte)(carUnl[i] ? 1 : 0);
            for (int i = 0; i < 3; i++) b[10 + i] = (byte)(mapUnl[i] ? 1 : 0);
            int k = 13;
            for (int c = 0; c < 4; c++) for (int u = 0; u < 4; u++) b[k++] = (byte)upg[c][u];
            if (rs.getNumRecords() == 0) rs.addRecord(b, 0, b.length); else rs.setRecord(1, b, 0, b.length);
            rs.closeRecordStore();
        } catch (Exception e) {}
    }

    public boolean act(int d) {
        if (sel == 0) {
            if (d != 0) carIdx = (carIdx + d + 4) % 4;
            else if (!carUnl[carIdx] && coins >= carPr[carIdx]) { coins -= carPr[carIdx]; carUnl[carIdx] = true; save(); }
        } else if (sel == 1) {
            if (d != 0) mapIdx = (mapIdx + d + 3) % 3;
            else if (!mapUnl[mapIdx] && coins >= mapPr[mapIdx]) { coins -= mapPr[mapIdx]; mapUnl[mapIdx] = true; save(); }
        } else if (sel >= 2 && sel <= 5 && d == 0) {
            int u = sel - 2, c = (upg[carIdx][u] + 1) * 150;
            if (carUnl[carIdx] && upg[carIdx][u] < 5 && coins >= c) { coins -= c; upg[carIdx][u]++; save(); }
        } else if (sel == 6 && d == 0 && carUnl[carIdx] && mapUnl[mapIdx]) return true;
        return false;
    }

    public void paint(Graphics g, int W, int H, GameCanvasZil game) {
        g.setColor(0x1B263B); g.fillRect(0, 0, W, H);
        g.setColor(0xFFCC00); g.drawString("ZIL CLIMB GARAGE", W / 2, 8, 17);
        g.setColor(0x44FF88); g.drawString("BANK: $" + coins, W / 2, 24, 17);
        g.setColor(0x2B3A55); g.fillRoundRect(16, 42, W - 32, 62, 8, 8);
        game.drawVehicle(g, W / 2, 82, 0, carIdx);
        g.setColor(0xFFFFFF);
        g.drawString("< " + carNm[carIdx] + (carUnl[carIdx] ? " >" : " ($" + carPr[carIdx] + ") >"), W / 2, 46, 17);
        String[] lb = {
            "CAR: " + (carUnl[carIdx] ? "SELECTED" : "BUY $" + carPr[carIdx]),
            "MAP: < " + mapNm[mapIdx] + (mapUnl[mapIdx] ? " >" : " $" + mapPr[mapIdx] + " >"),
            "ENGINE Lv." + upg[carIdx][0] + "/5 ($" + ((upg[carIdx][0] + 1) * 150) + ")",
            "SUSP.  Lv." + upg[carIdx][1] + "/5 ($" + ((upg[carIdx][1] + 1) * 150) + ")",
            "TIRES  Lv." + upg[carIdx][2] + "/5 ($" + ((upg[carIdx][2] + 1) * 150) + ")",
            "FUEL   Lv." + upg[carIdx][3] + "/5 ($" + ((upg[carIdx][3] + 1) * 150) + ")"
        };
        for (int i = 0; i < 6; i++) {
            int y = 112 + i * 26;
            g.setColor(sel == i ? 0x3E5C76 : 0x24344D); g.fillRoundRect(14, y, W - 28, 22, 6, 6);
            g.setColor(sel == i ? 0xFFCC00 : 0xFFFFFF); g.drawString(lb[i], W / 2, y + 4, 17);
        }
        g.setColor(sel == 6 ? 0x33EE33 : 0x229922); g.fillRoundRect(14, 274, W - 28, 36, 8, 8);
        g.setColor(0xFFFFFF); g.drawString("START RACE!", W / 2, 285, 17);
    }
}
