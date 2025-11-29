import bagel.Image;
import bagel.Input;
import bagel.Keys;

import java.util.ArrayList;
import java.util.Properties;

public class EnemyCar extends Car {
    private Image image;
    private ArrayList<Fireball> fireballs = new ArrayList<>();

    public EnemyCar(Properties props) {
        super(props);
        image = new Image(props.getProperty("gameObjects.enemyCar.image"));
    }

    public ArrayList<Fireball> getFireballs() { return this.fireballs; }
    /**
     * Update the GameObject object's movement states based on the input.
     * Render the game object into the screen.
     * @param input The current mouse/keyboard input.
     */
    @Override
    public void update(Input input) {

        super.update(input);

        if (isAppear) {
            // generate fireball
            if (MiscUtils.canSpawn(300)) {
                Fireball fireball = new Fireball(x, y);
                fireballs.add(fireball);
            }

            /*
            for (Fireball f : fireballs) {
                f.update(input);
                //System.out.println("fein");
                if (taxi != null) {
                    f.collide(taxi);
                }
                if (car != null) {
                    f.collide(car);
                }

                //f.collide(passenger);
                f.collide(driver);
        }

             */

        }
    }
}
