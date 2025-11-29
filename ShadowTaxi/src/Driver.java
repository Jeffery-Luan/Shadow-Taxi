import bagel.Font;
import bagel.Image;
import bagel.Input;
import bagel.Keys;

import java.util.Properties;

public class Driver {
    private final Image IMAGE;
    private final Image BLOOD;
    private final Font font;
    private final int SPEED_X;
    private final int SPEED_Y;
    private final double RADIUS;
    private final double Taxi_Radius;

    private int x;
    private int y;
    private int moveY;
    private boolean isCollided;
    private boolean onTaxi;
    private double health;
    private InvPower invPower;
    private int timeout;
    private int firstTen;
    private Car collidedCar;

    public Driver(int x, int y, Properties props) {
        this.x = x;
        this.y = y;
        this.moveY = 0;
        this.SPEED_X = Integer.parseInt(props.getProperty("gameObjects.driver.walkSpeedX"));
        this.SPEED_Y = Integer.parseInt(props.getProperty("gameObjects.driver.walkSpeedY"));
        this.RADIUS = Double.parseDouble(props.getProperty("gameObjects.driver.radius"));
        this.Taxi_Radius = Double.parseDouble(props.getProperty("gameObjects.driver.taxiGetInRadius"));
        this.IMAGE = new Image(props.getProperty("gameObjects.driver.image"));
        this.BLOOD = new Image(props.getProperty("gameObjects.blood.image"));
        this.font = new Font(props.getProperty("font"), 20);
        this.health = 100;
        this.firstTen = 0;
        onTaxi = true;
        collidedCar = null;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public double getRadius() { return RADIUS; }
    public boolean getOnTaxi() { return onTaxi; }
    public void setOnTaxi() { this.onTaxi = true; }
    public void collectInvPower(InvPower invPower) { this.invPower = invPower; }
    public double getHealth() { return health; }
    public void setHealth(double damPts) { this.health -= damPts; }
    public int getTimeout() { return timeout; }

    /**
     * Updates the state of the driver, including health display, movement, and collision handling.
     *
     * @param input The current input state from the user, used to control the driver's movement.
     */
    public void update(Input input) {
        drawHealth();

        if (health <= 0) {
            BLOOD.draw(x, y);
        }

        if (!onTaxi && health >= 0) {
            IMAGE.draw(x, y);
            move(input);
        }

        if (timeout > 0) {
            timeout--;
            if (timeout == 0) {
                collidedCar.setSpeed(MiscUtils.getRandomInt(2, 5+1));
            }
            if (firstTen > 0) {
                firstTen--;
                if (this.y < collidedCar.y) {
                    this.y--;
                    collidedCar.y++;
                } else {
                    this.y++;
                    collidedCar.y--;
                }
            }
        }
    }

    /**
     * Updates the driver's position and state when ejected from the taxi.
     *
     * @param x The x-coordinate where the driver is ejected.
     * @param y The y-coordinate where the driver is ejected.
     */
    public void isEjected(int x, int y) {
        this.x = x - 50;
        this.y = y;
        onTaxi = false;
    }

    /**
     * Determines if the driver is adjacent to the given taxi.
     *
     * @param taxi the Taxi instance to check adjacency with
     * @return true if the driver is within a distance of 10 units from the taxi, false otherwise
     */
    public boolean adjacentToTaxi(Taxi taxi) {
        float currDist = (float)Math.sqrt(Math.pow(taxi.getX()-x, 2) + Math.pow(taxi.getY()-y, 2));
        return currDist <= 10;
    }

    /**
     * Draws the health of the driver on the screen.
     */
    public void drawHealth() {
        String s = String.format("DRIVER %.2f", health);
        font.drawString(s, 800, 95);
    }

    /**
     * Moves the driver based on user input.
     *
     * @param input The current input state from the user, used to control the driver's movement.
     */
    public void move(Input input) {
        if (input.isDown(Keys.LEFT)) {
            x-=1;
        } else if (input.isDown(Keys.RIGHT)) {
            x+=1;
        } else if (input.isDown(Keys.UP)) {
            y-=1;
        } else if (input.isDown(Keys.DOWN)) {
            y+=1;
        }
    }

    /**
     * Handles the collision logic between the driver and a car. This method
     * updates the driver's health and state based on the collision event.
     * It prevents collisions from affecting the driver if they are in certain
     * states such as being invincible or already in a cooldown period.
     *
     * @param car The Car instance that the driver is colliding with.
     */
    public void collideCar(Car car) {
        // invincible
        if (invPower != null && invPower.getActiveFrames() < 1000) {
            return;
        }

        // dam
        if (timeout > 0) {
            return;
        } else if (!onTaxi) {
            firstTen = 10;
            timeout = 200;
            collidedCar = car;  // store this car
            this.health-=car.getdamPts();
        }
    }

    /**
     * Moves the driver's position based on the specified taxi's coordinates.
     *
     * @param taxi the Taxi instance used to determine the distance for movement
     * @return true if the distance between the taxi's y-coordinate and the driver's
     * current y-coordinate is greater than or equal to 768, false otherwise
     */
    public boolean moveDist(Taxi taxi) {
        if (!onTaxi) {
            return taxi.getY() - y >= 768;

        }
        return false;
    }




}
