import bagel.Image;
import bagel.Input;

import java.util.Properties;

public class Fireball {
    private int x, y, speed;
    private int damPts;
    private Image image;
    private float RADIUS;
    private boolean isCollided;
    private Properties props = new Properties();


    public Fireball(int x, int y) {
        this.x = x;
        this.y = y;
        image = new Image("res/fireball.png");
        RADIUS = 10f;
        this.speed = 7;
        this.damPts = 20;
        this.isCollided = false;

    }

    public int getDamPts() { return this.damPts; }
    public void setIsCollided() { isCollided = true; }

    /**
     * Update the GameObject object's movement states based on the input.
     * Render the game object into the screen.
     * @param input The current mouse/keyboard input.
     */
    public void update(Input input) {
        if (!isCollided) {
            image.draw(x, y);
            y-=speed;
        }

    }

    /**
     * Determines if this Fireball object has collided with a Taxi object.
     *
     * @param taxi the Taxi object with which collision detection is to be performed
     * @return true if this Fireball object has collided with the specified Taxi object, false otherwise
     */
    public boolean hasCollided(Taxi taxi) {
        // if the dist bwtn the two objs is less than the sum of their radius, collided, return true
        float collisionDist = RADIUS + taxi.getRadius();
        float currDist = (float)Math.sqrt(Math.pow(x-taxi.getX(), 2) + Math.pow(y-taxi.getY(), 2));
        return currDist <= collisionDist;
    }

    public boolean hasCollided(Car car) {
        // if the dist bwtn the two objs is less than the sum of their radius, collided, return true
        float collisionDist = RADIUS + car.getRadius();
        float currDist = (float)Math.sqrt(Math.pow(x-car.getX(), 2) + Math.pow(y-car.getY(), 2));
        return currDist <= collisionDist;
    }

    public boolean hasCollided(Driver driver) {
        // if the dist bwtn the two objs is less than the sum of their radius, collided, return true
        double collisionDist = RADIUS + driver.getRadius();
        float currDist = (float)Math.sqrt(Math.pow(x-driver.getX(), 2) + Math.pow(y-driver.getY(), 2));
        return currDist <= collisionDist;
    }

    public boolean hasCollided(Passenger passenger) {
        // if the dist bwtn the two objs is less than the sum of their radius, collided, return true
        double collisionDist = RADIUS + passenger.getRADIUS();
        float currDist = (float)Math.sqrt(Math.pow(x-passenger.getX(), 2) + Math.pow(y-passenger.getY(), 2));
        return currDist <= collisionDist;
    }

    /**
     * Handles the collision event between this Fireball and a Taxi object.
     * If the collision is detected, marks this Fireball as collided and
     * updates the damage points of the Taxi object.
     *
     * @param taxi the Taxi object to check for collision with this Fireball
     */
    public void collide(Taxi taxi) {
        if (hasCollided(taxi)) {
            setIsCollided();
            taxi.setDamPts(this.damPts);
        }
    }

    public void collide(Car car) {
        if (hasCollided(car)) {
            setIsCollided();
            car.setHealth(this.damPts);
        }
    }

    public void collide(Driver driver) {
        if (hasCollided(driver)) {
            setIsCollided();
            driver.setHealth(this.damPts);
        }
    }

    public void collide(Passenger passenger) {
            if (hasCollided(passenger)) {
                setIsCollided();
                passenger.setHealth(this.damPts);
            }
        }

}
