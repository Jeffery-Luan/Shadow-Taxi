import bagel.Image;
import bagel.Input;

import java.util.Properties;

public class Fire {
    private Image image;
    private int x, y;

    public Fire(int x, int y) {
        image = new Image("res/fire.png");
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    /**
     * Updates the state of the Fire object based on the provided input.
     * Draws the fire image at its current coordinates (x, y).
     *
     * @param input The current mouse/keyboard input used for updating the Fire object state.
     */
    public void update(Input input) {
        image.draw(x, y);
    }

}

