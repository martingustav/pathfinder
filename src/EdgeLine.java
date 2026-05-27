// PROG2 VT23, Inlämningsuppgift, del 2
// Grupp 222
// Martin Lönn Andersson malo2669

import javafx.scene.shape.Line;

public class EdgeLine extends Line {

    public EdgeLine(Place from, Place to) {
        setStrokeWidth(3);
        setDisable(true);
        drawEdge(from.getX(), from.getY(), to.getX(), to.getY());
    }

    private void drawEdge(Double startX, Double startY, Double endX, Double endY) {
        setStartX(startX);
        setStartY(startY);
        setEndX(endX);
        setEndY(endY);
    }

}