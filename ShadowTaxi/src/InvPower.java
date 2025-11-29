import bagel.Image;
import bagel.Input;
import bagel.Keys;

import java.util.Properties;

public class InvPower {
    private final Image IMAGE;
    private final float RADIUS;
    private final int MAX_FRAMES;
    private int x, y;
    private boolean isCollided;
    private int framesActive = 0;
    private int moveY;
    private final int SPEED_Y;

    public InvPower(int x, int y, Properties props) {
        this.moveY = 0;
        this.x = x;
        this.y = y;
        this.RADIUS = Float.parseFloat(props.getProperty("gameObjects.invinciblePower.radius"));
        this.IMAGE = new Image(props.getProperty("gameObjects.invinciblePower.image"));
        this.MAX_FRAMES = Integer.parseInt(props.getProperty("gameObjects.invinciblePower.maxFrames"));
        this.SPEED_Y = Integer.parseInt(props.getProperty("gameObjects.taxi.speedY"));
        this.isCollided = false;
    }

    public int getActiveFrames() { return this.framesActive; }

    public void setIsCollided() { this.isCollided = true; }

    public boolean hasCollided(Taxi taxi) {
        // if the dist btwn the 2 objs is less than the sum of their radius, they are collided
        float collisionDist = RADIUS + taxi.getRadius();
        float currDist = (float)Math.sqrt(Math.pow(x-taxi.getX(), 2) + Math.pow(y-taxi.getY(), 2));
        return currDist <= collisionDist;
    }


    public boolean hasCollided(Driver driver) {
        // if the dist btwn the 2 objs is less than the sum of their radius, they are collided
        double collisionDist = RADIUS + driver.getRadius();
        float currDist = (float)Math.sqrt(Math.pow(x-driver.getX(), 2) + Math.pow(y-driver.getY(), 2));
        return currDist <= collisionDist;
    }

    public void move() { this.y += SPEED_Y * moveY; }

    public void draw() { IMAGE.draw(x, y); }

    public void adjustToInputMovement(Input input) {
        if (input.wasPressed(Keys.UP)) {
            moveY = 1;
        } else if (input.wasReleased(Keys.UP)) {
            moveY = 0;
        }
    }

    public void update(Input input) {
        if(isCollided) {
            framesActive++;
        } else {
            if(input != null) {
                adjustToInputMovement(input);
            }

            move();
            draw();
        }
    }

    public void collide(Taxi taxi) {
        if (hasCollided(taxi)) {
            taxi.collectInvPower(this);
            setIsCollided();
        }
    }


    public void collide(Driver driver) {
        if (hasCollided(driver)) {
            driver.collectInvPower(this);
            setIsCollided();
        }
    }


}
