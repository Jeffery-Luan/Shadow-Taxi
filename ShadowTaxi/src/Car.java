import bagel.Image;
import bagel.Input;
import bagel.Keys;

import java.awt.*;
import java.util.Properties;

public class Car {
    private Image image;
    protected int x, y, speed, moveY;
    private int[] x_options = {360, 480, 620};
    private int[] y_options = {-50, 768};
    protected int health;
    private int damPts;
    protected int timeout;
    protected boolean isCollided;
    private float radius;
    protected Taxi taxi;
    protected Car car;
    protected Car otherCar;
    protected boolean collideOtherCar;
    protected int firstTen;
    protected int smokeTimeLeft;
    protected int fireTimeLeft;
    protected Smoke smoke;
    protected Fire fire;
    protected boolean isAppear;
    //protected boolean invisible;

    public Car(Properties props) {
        int num = MiscUtils.getRandomInt(1, 2+1);
        String s = String.format(props.getProperty("gameObjects.otherCar.image"), num);
        image = new Image(s);
        speed = MiscUtils.getRandomInt(2, 5+1);
        x = x_options[MiscUtils.getRandomInt(0, 2+1)];
        y = y_options[MiscUtils.getRandomInt(0, 1+1)];
        moveY = 0;
        health = (int)Double.parseDouble(props.getProperty("gameObjects.otherCar.health"))*100;
        damPts = (int)Double.parseDouble(props.getProperty("gameObjects.otherCar.damage"))*100;;
        timeout = 200;
        radius = Float.parseFloat(props.getProperty("gameObjects.otherCar.radius"));
        isCollided = false;
        otherCar = null;
        collideOtherCar = false;
        firstTen = 0;
        smokeTimeLeft = 0;
        fireTimeLeft = 0;
        smoke = null;
        isAppear = true;
    }

    public float getRadius() {return this.radius;}
    public int getX() {return this.x;}
    public int getY() {return this.y;}
    public void setY(int y) {this.y = y;}
    public int getHealth() { return this.health; }
    public void setHealth(int damPts) { this.health -= damPts; }
    public void setSpeed(int speed) {this.speed = speed;}
    public int getdamPts() {return this.damPts;}
    public void setIsAppear() { this.isAppear = true; }
    public void setIsCollided() { this.isCollided = true; }

    /**
     * Update the GameObject object's movement states based on the input.
     * Render the game object into the screen.
     * @param input The current mouse/keyboard input.
     */
    public void update(Input input) {
        if (!isAppear) {
            return;
        }

        if (health <= 0 && fireTimeLeft > 0) {
            fireTimeLeft--;
            fire.update(input);
            image.draw(x, y+5);

            if (input.isDown(Keys.UP)) {
                fire.setY(fire.getY() + 5);
                this.setY(this.getY() + 5);
            }

            if (fireTimeLeft == 0) {
                isAppear = false;
            }

            return;
        }

        if (health > 0) {
            image.draw(x, y);
            y -= speed;
        }

        if (smoke != null && smokeTimeLeft > 0) {
            smokeTimeLeft--;
            smoke.update(input);
            if (input.isDown(Keys.UP)) {
                smoke.setY(smoke.getY() + 5);
                this.setY(this.getY() + 5);
            }
        }

        handleTimeout();
    }

    /**
     * Handles the collision of the car with a taxi.
     * If a collision is detected and the car is set to appear,
     * it updates the state of both vehicles to handle the collision appropriately.
     *
     * @param taxi The taxi object that this car might have collided with.
     */
    public void collide(Taxi taxi) {
        if (hasCollided(taxi) && isAppear) {
            taxi.collideCar(this);
            collideTaxi(taxi);
            setIsCollided();
            //setIsAppear();
        }
    }

    /**
     * Handles the collision of this car with another car. If a collision is detected and the car is
     * set to appear, it updates the state of both cars appropriately.
     *
     * @param car the car obj that the car might collide wth
     */
    public void collide(Car car) {
        if (hasCollided(car) && isAppear) {
            car.collideCar(this);
            //collideOtherCar = true;
            collideCar(car);
            setIsCollided();
        }
    }

    /**
     * Handles the collision of the car with a driver.
     * If a collision is detected, it updates the state of the car and the driver to handle the collision appropriately.
     *
     * @param driver The driver object that this car might have collided with.
     */
    public void collide(Driver driver) {
        if (hasCollided(driver)) {
            driver.collideCar(this);
            setIsCollided();
            //setIsAppear();
        }
    }

    public void collide(Passenger passenger) {
        if (hasCollided(passenger)) {
            passenger.collideCar(this);
            //System.out.println("passenger take damage");
            setIsCollided();
        }
    }

    /**
     * check if the obj is collided with another obj based on the radius of the two objs
     * @param taxi
     * @retrun True if the two objs are collided, false otherwise
     */
    public boolean hasCollided(Taxi taxi) {
        // if the dist bwtn the two objs is less than the sum of their radius, collided, return true
        float collisionDist = radius + taxi.getRadius();
        float currDist = (float)Math.sqrt(Math.pow(x-taxi.getX(), 2) + Math.pow(y-taxi.getY(), 2));
        return currDist <= collisionDist;
    }

    /**
     * Determines if the current car has collided with another car based on radius
     *
     * @param car The other car to check for collision.
     * @return True if the current car has collided with the other car, false otherwise
     */
    public boolean hasCollided(Car car) {
        // if the dist bwtn the two objs is less than the sum of their radius, collided, return true
        float collisionDist = radius + car.getRadius();
        float currDist = (float)Math.sqrt(Math.pow(x-car.getX(), 2) + Math.pow(y-car.getY(), 2));
        return currDist <= collisionDist;
    }

    /**
     * Determines if the current car has collided with a given driver based on their radii.
     *
     * @param driver The driver object to check for a collision.
     * @return True if the current car has collided with the driver, false otherwise.
     */
    public boolean hasCollided(Driver driver) {
        // if the dist bwtn the two objs is less than the sum of their radius, collided, return true
        double collisionDist = radius + driver.getRadius();
        float currDist = (float)Math.sqrt(Math.pow(x-driver.getX(), 2) + Math.pow(y-driver.getY(), 2));
        return currDist <= collisionDist;
    }

    public boolean hasCollided(Passenger passenger) {
        // if the dist bwtn the two objs is less than the sum of their radius, collided, return true
        double collisionDist = radius + passenger.getRADIUS();
        float currDist = (float)Math.sqrt(Math.pow(x-passenger.getX(), 2) + Math.pow(y-passenger.getY(), 2));
        return currDist <= collisionDist;
    }

    /**
     * Handles the collision of this car with another car.
     *
     * @param car The other car involved in the collision.
     */
    public void collideCar(Car car) {
        if (timeout > 0) {
            return;
        } else {
            timeout = 200;
            firstTen = 10;
            otherCar = car;
            health-=car.damPts;
            car.health -= this.damPts;

            smoke = new Smoke(this.x, this.y);
            smokeTimeLeft = 20;
        }
    }

    /**
     * Handles the collision of the car with a taxi.
     * If a collision is detected, it updates the state of the car and the taxi to handle the collision.
     *
     */
    public void collideTaxi(Taxi taxi) {

        timeout = 200;
        firstTen = 10;
        setHealth(taxi.getDamPts());
        fire = new Fire(x, y);
        fireTimeLeft = 20;
    }

    /**
     * Handles the timeout logic for the car.
     */
    protected void handleTimeout() {
        if (timeout > 0) {
            timeout--;
            if (timeout == 0) {
                setSpeed(MiscUtils.getRandomInt(2, 5+1));
            }
            if (firstTen > 0) {
                firstTen--;
                if (otherCar != null) {
                    if (this.y < otherCar.y) {
                        this.y--;
                        otherCar.y++;
                    } else {
                        this.y++;
                        otherCar.y--;
                    }
                }
            }
        }
    }

}