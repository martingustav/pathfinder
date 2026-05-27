// PROG2 VT23, Inlämningsuppgift, del 2
// Grupp 222
// Martin Lönn Andersson malo2669

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

// används som nod i GUI
public class Place extends Circle {

    private final String name;
    private final double x;
    private final double y;

    public Place(String name, double x, double y) {
        super(10);
        setCenterX(x);
        setCenterY(y);
        paintDeselected();

        this.name = name;
        this.x = x;
        this.y = y;
    }

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void paintDeselected() {
        setFill(Color.BLUE);
    }

    public void paintSelected() {
        setFill(Color.RED);
    }

    public String toString() {
        return name;
    }

}