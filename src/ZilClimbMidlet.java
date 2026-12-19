import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.Display;

public class ZilClimbMidlet extends MIDlet {
    private GameCanvasZil canvas;

    public void startApp() {
        if (canvas == null) {
            canvas = new GameCanvasZil();
            Display.getDisplay(this).setCurrent(canvas);
            canvas.start();
        }
    }

    public void pauseApp() {}

    public void destroyApp(boolean unconditional) {
        if (canvas != null) {
            canvas.stop();
        }
    }
}
