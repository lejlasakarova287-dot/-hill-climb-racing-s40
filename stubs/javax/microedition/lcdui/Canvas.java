package javax.microedition.lcdui;
public abstract class Canvas extends Displayable {
    public static final int LEFT = 2, RIGHT = 5, KEY_NUM4 = 52, KEY_NUM6 = 54, KEY_STAR = 42, KEY_POUND = 35;
    public void setFullScreenMode(boolean m) {}
    public int getGameAction(int k) { return 0; }
    public final void repaint() {}
    public final void serviceRepaints() {}
    protected abstract void paint(Graphics g);
    protected void keyPressed(int k) {}
    protected void keyReleased(int k) {}
    protected void pointerPressed(int x, int y) {}
    protected void pointerReleased(int x, int y) {}
}
