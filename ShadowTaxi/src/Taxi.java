import bagel.Font;
import bagel.Image;
import bagel.Input;
import bagel.Keys;

import java.util.Properties;

/**
 * The class representing the taxis in the game play
 */
public class Taxi {

    private Image IMAGE;
    private final int SPEED_X;
    private float RADIUS;

    private final Trip[] TRIPS;
    private int tripCount;

    private int x;
    private int y;
    private boolean isMovingY;
    private boolean isMovingX;

    private Driver driver = null;
    private Coin coinPower;
    private Trip trip;
    private Fire fire;
    private int fireTimeLeft;

    private boolean hasDriver;
    private boolean isDamaged;

    private int health;
    private int damPts;
    private Font font;
    private Smoke smoke;
    private int smokeTimeLeft;

    private int timeout;
    public int firstTen;
    private Car collidedCar;
    private InvPower invPower;
    private Image damageImage;

    public Taxi(int x, int y, int maxTripCount, Properties props) {
        this.x = x;
        this.y = y;
        TRIPS = new Trip[maxTripCount];

        this.SPEED_X = Integer.parseInt(props.getProperty("gameObjects.taxi.speedX"));
        this.IMAGE = new Image(props.getProperty("gameObjects.taxi.image"));
        this.RADIUS = Float.parseFloat(props.getProperty("gameObjects.taxi.radius"));

        this.health = (int)Double.parseDouble(props.getProperty("gameObjects.taxi.health")) * 100;
        this.font = new Font(props.getProperty("font"), 20);
        smoke = null;
        smokeTimeLeft = 0;
        timeout = 0;
        firstTen = 0;
        collidedCar = null;
        invPower = null;
        damageImage = new Image(props.getProperty("gameObjects.taxi.damagedImage"));
        this.isDamaged = false;
        isMovingY = false;
        this.fire = null;
        this.fireTimeLeft = 0;
        damPts = 100;
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
    public void setY(int y) { this.y = y; }
    public boolean isMovingY() {
        return isMovingY;
    }
    public boolean isMovingX() {
        return isMovingX;
    }
    public float getRadius() { return RADIUS; }
    public Driver getDriver() { return driver; }
    public void setDriver(Driver driver) { this.driver = driver; }
    public int getDamPts() { return damPts; }
    public void setDamPts(int damPts) { this.health -= damPts; }
    public boolean getIsDamaged() { return isDamaged; }
    public void setNotDamaged() { this.isDamaged = false; }
    public boolean getIsMovingY() { return isMovingY; }
    public void collectInvPower(InvPower invPower) { this.invPower = invPower; }

    /**
     * If it's a new trip, it will add to the list of trips.
     * @param trip trip object
     */
    public void setTrip(Trip trip) {
        this.trip = trip;
        if(trip != null) {
            this.TRIPS[tripCount] = trip;
            tripCount++;
        }
    }

    public Trip getTrip() {
        return this.trip;
    }

    /**
     * Get the last trip from the list of trips.
     * @return Trip object
     */
    public Trip getLastTrip() {
        if(tripCount == 0) {
            return null;
        }
        return TRIPS[tripCount - 1];
    }

    /**
     * Update the GameObject object's movement states based on the input.
     * Render the game object into the screen.
     * @param input The current mouse/keyboard input.
     */
    public void update(Input input) {
        if (fireTimeLeft > 0) {
            fireTimeLeft--;
            fire.update(input);
        }

        if (isDamaged || driver == null) {
            /*

            if (input.wasPressed(Keys.UP)) {
                isMovingY = true;
            } else if (input.wasReleased(Keys.UP)) {
                isMovingY = false;
            }
            if (isMovingY) {
                y+=5;
            }

             */

            if (input.isDown(Keys.UP)) {
                y+=5;
            }
            draw();
            return;
        }



        // if the taxi has coin power, apply the effect of the coin on the priority of the passenger
        // (See the logic in TravelPlan class)
        if (trip != null && coinPower != null) {
            TravelPlan tp = trip.getPassenger().getTravelPlan();
            int newPriority = tp.getPriority();
            if(!tp.getCoinPowerApplied()) {
                newPriority = coinPower.applyEffect(tp.getPriority());
            }
            if(newPriority < tp.getPriority()) {
                tp.setCoinPowerApplied();
            }
            tp.setPriority(newPriority);
        }

        if(input != null) {
            adjustToInputMovement(input);
        }

        if(trip != null && trip.hasReachedEnd()) {
            getTrip().end();
        }

        draw();

        // the flag of the current trip renders to the screen
        if(tripCount > 0) {
            Trip lastTrip = TRIPS[tripCount - 1];
            if(!lastTrip.getPassenger().hasReachedFlag()) {
                lastTrip.getTripEndFlag().update(input);
            }
        }

        // my code
        drawHealth();

        // if the Taxi is collided, render Smoke
        renderSmoke(input);

        if (timeout > 0) {
            timeout--;
            if (timeout == 0) {
                //collidedCar.setIsAppear();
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

        //
        if (health <= 0) {
            isDamaged = true;

            if (driver != null) {
                driver.isEjected(x, y);
                driver = null;
                //hasDriver = false;
            }

            IMAGE = damageImage;
            //IMAGE.draw(x, y);
            fire = new Fire(x, y);
            fire.update(input);
            fireTimeLeft = 20;
        }

    }

    /**
     * Draw the GameObject object into the screen.
     */
    public void draw() { IMAGE.draw(x, y); }

    /**
     * Draws the current health of the taxi on the screen.
     *
     * The health value is displayed at a fixed position (825, 65) using the
     * designated font. The health is prefixed with the string "TAXI " followed by
     * the current health value.
     */
    public void drawHealth() {
        String s = String.format("TAXI %d", health);
        font.drawString(s, 825, 65);
    }


    /**
     * Renders the smoke effect if there is remaining smoke time and the smoke object is initialized.
     *
     * @param input The current mouse/keyboard input to update the smoke state and adjust its position if the UP key is pressed.
     */
    public void renderSmoke(Input input) {
        if (smokeTimeLeft > 0 && smoke != null) {
            smoke.update(input);
            if (input.isDown(Keys.UP)) {
                smoke.setY(smoke.getY() + 5);
            }
            smokeTimeLeft--;
        }
    }



    /**
     * Adjust the movement of the taxi based on the keyboard input.
     * If the taxi has a driver, and taxi has health>0 the taxi can only move left and right (fixed in y direction).
     * If the taxi does not have a driver, the taxi can move in all directions.
     * @param input The current mouse/keyboard input.
     */
    public void adjustToInputMovement(Input input) {
        if (input.wasPressed(Keys.UP)) {
            isMovingY = true;
        }  else if(input.wasReleased(Keys.UP)) {
            isMovingY = false;
        } else if(input.isDown(Keys.LEFT)) {
            x -= SPEED_X;
            isMovingX = true;
        }  else if(input.isDown(Keys.RIGHT)) {
            x += SPEED_X;
            isMovingX =  true;
        } else if(input.wasReleased(Keys.LEFT) || input.wasReleased(Keys.RIGHT)) {
            isMovingX = false;
        }
    }

    /**
     * Collects a power-up coin and updates the taxi's*/
    public void collectPower(Coin coin) {
        coinPower = coin;
    }

    /**
     * Handles the collision logic when the taxi collides with another car.
     *
     * This method will adjust the health of the taxi and the collided car, and
     * initiate a smoke effect if the taxi's invincibility power is not active
     * and there's no timeout active.
     *
     * @param car The car object that the taxi has collided with.
     */
    public void collideCar(Car car) {
        car.setHealth(damPts);
        // invincible
        if (invPower != null && invPower.getActiveFrames() < 1000) {
            return;
        }

        // dam
        if (timeout > 0) {
            return;
        } else {
            firstTen = 10;
            timeout = 200;
            collidedCar = car;  // store this car
            this.health-=car.getdamPts();

            smoke = new Smoke(x, y);
            smokeTimeLeft = 20;
        }
    }

    /**
     * Handles the collision logic when the taxi collides with a fireball.
     *
     * This method will decrease the health of the taxi, initiate a smoke effect, and set timeout and firstTen values
     * if the taxi's invincibility power is not active and there's no timeout active.
     *
     * @param fireball The fireball object that the taxi has collided with.
     */
    public void collideFireball(Fireball fireball) {
        // invincible
        if (invPower != null && invPower.getActiveFrames() < 1000) {
            return;
        }

        // dam
        if (timeout > 0) {
            return;
        } else {
            firstTen = 10;
            timeout = 200;
            this.health-=fireball.getDamPts();

            smoke = new Smoke(x, y);
            smokeTimeLeft = 20;
        }
    }




    /**
     * Calculate total earnings. (See how fee is calculated for each trip in Trip class.)
     * @return int, total earnings
     */
    public float calculateTotalEarnings() {
        float totalEarnings = 0;
        for(Trip trip : TRIPS) {
            if (trip != null) {
                totalEarnings += trip.getFee();
            }
        }
        return totalEarnings;
    }
}
