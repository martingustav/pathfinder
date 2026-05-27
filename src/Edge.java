// PROG2 VT23, Inlämningsuppgift, del 1
// Grupp 222
// Martin Lönn Andersson malo2669

import java.util.Objects;

public class Edge<T> {

    private final T destination;
    private final String name;
    private int weight;

    public Edge (T destination, String name, int weight) {
        this.destination = Objects.requireNonNull(destination);
        this.name = Objects.requireNonNull(name);
        this.weight = weight;
    }

    public void setWeight(int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException();
        }
        this.weight = weight;
    }

    public T getDestination() {
        return this.destination;
    }

    public String getName() {
        return this.name;
    }

    public int getWeight() {
        return this.weight;
    }

    public boolean equals (Object o) {
        if (o instanceof Edge<?> edge) {
            return Objects.equals(name, edge.name) &&
                    Objects.equals(destination, edge.destination) &&
                    weight == edge.weight;
        }
        return false;
    }

    public int hashCode() {
        return Objects.hash(name, destination, weight);
    }

    public String toString() {
        return "to " + this.destination + " by " + this.name + " takes " + this.weight;
    }

}