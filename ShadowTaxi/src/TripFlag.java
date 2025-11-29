import bagel.Image;
import bagel.Input;
import bagel.Keys;
import java.util.Properties;

public class TripFlag {
    private int x, y;
    private Image image;
    private final int RADIUS;
    private boolean shown;  // flag var to check if the image should be shown

    public TripFlag(int x, int y, Properties prop) {
        this.x = x;
        this.y = y;
        image = new Image(prop.getProperty("gameObjects.tripEndFlag.image"));
        RADIUS = Integer.parseInt(prop.getProperty("gameObjects.tripEndFlag.radius"));
        shown = false;
    }

    public void update(Input input) {
        if (input.isDown(Keys.UP)) {
            y+=5;
        }
        if (shown) {
            image.draw(x, y);
        }
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getRADIUS() {
        return this.RADIUS;
    }
    public void setShown(boolean shown) {
        this.shown = shown;
    }

}
