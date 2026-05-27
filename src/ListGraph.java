// PROG2 VT23, Inlämningsuppgift, del 1
// Grupp 222
// Martin Lönn Andersson malo2669

import java.util.*;

public class ListGraph<T> implements Graph<T> {

    private final Map<T, Set<Edge<T>>> graph = new HashMap<>();

    @Override
    public void add(T node) {
        graph.putIfAbsent(node, new HashSet<>());
    }

    @Override
    public void remove(T node) {

        if (graph.get(node) == null) {
            throw new NoSuchElementException("No such node exists!");
        }

        removeEdgesTo(node);
        graph.remove(node);
    }

    @Override
    public void connect(T node1, T node2, String name, int weight) {

        if (!(graph.containsKey(node1)) || !(graph.containsKey(node2))) {
            throw new NoSuchElementException("No such node exists!");
        }

        if (weight < 0 ) {
            throw new IllegalArgumentException("Weight cannot be negative!");
        }

        add(node1);
        add(node2);

        //varje koppling representeras av två kanter då grafen är oriktad
        Set<Edge<T>> firstEdges     = graph.get(node1);
        Set<Edge<T>> secondEdges    = graph.get(node2);

        // kolla att kopplingen inte redan finns
        if (getEdgeBetween(node1, node2) != null) {
            throw new IllegalStateException("This connection already exists!");
        }

        firstEdges.add  (new Edge<>(node2, name, weight));
        secondEdges.add (new Edge<>(node1, name, weight));
    }

    @Override
    public void setConnectionWeight(T node1, T node2, int weight) {

        if (!(graph.containsKey(node1)) || !(graph.containsKey(node2))) {
            throw new NoSuchElementException("No such node exists!");
        }

        if (weight < 0 ) {
            throw new IllegalArgumentException("Weight cannot be negative!");
        }

        for (Edge<T> edge : graph.get(node1)) {

            if (edge.getDestination().equals(node2)) {
                edge.setWeight(weight);
                break;
            }
        }

        for (Edge<T> edge : graph.get(node2)) {

            if (edge.getDestination().equals(node1)) {
                edge.setWeight(weight);
                break;
            }
        }
    }

    @Override
    public Set<T> getNodes() {
        return new HashSet<>(graph.keySet());
    }

    @Override
    public Collection<Edge<T>> getEdgesFrom(T node) {

        if (!(graph.containsKey(node))) {
            throw new NoSuchElementException("No such node exists!");
        }

        return new ArrayList<>(graph.get(node));
    }

    @Override
    public Edge<T> getEdgeBetween(T node1, T node2) {

        if (!(graph.containsKey(node1)) || !(graph.containsKey(node2))) {
            throw new NoSuchElementException("No such node exists!");
        }

        for (Edge<T> edge : graph.get(node1)) {
            if (edge.getDestination().equals(node2)) {
                return edge;
            }
        }

        return null;
    }

    @Override
    public void disconnect(T node1, T node2) {

        if (!(graph.containsKey(node1)) || !(graph.containsKey(node2))) {
            throw new NoSuchElementException("No such node exists!");
        }

        if (getEdgeBetween(node1, node2) == null) {
            throw new IllegalStateException("No edge between these nodes exists!");
        }

        graph.get(node1).removeIf(edge -> edge.getDestination().equals(node2));

        graph.get(node2).removeIf(edge -> edge.getDestination().equals(node1));
    }

    @Override
    public boolean pathExists(T from, T to) {

        if (!(graph.containsKey(from)) || !(graph.containsKey(to))) {
            return false;
        }

        Set<T> visited = new HashSet<>();

        depthFirstSearch(from, to, visited);

        return visited.contains(to);
    }

    private void depthFirstSearch(T current, T searchedFor, Set<T> visited) {

        visited.add(current);

        if (current.equals(searchedFor)) {
            return;
        }

        for (Edge<T> edge : graph.get(current)) {

            if (!visited.contains(edge.getDestination())) {

                depthFirstSearch(edge.getDestination(), searchedFor, visited);
            }
        }
    }

    @Override
    public List<Edge<T>> getPath(T from, T to) {

        Map<T, T> connections = new HashMap<>();
        LinkedList<T> queue = new LinkedList<>();

        connections.put(from, null);
        queue.add(from);

        while (!queue.isEmpty()) {
            T node = queue.pollFirst();

            for (Edge<T> edge : graph.get(node)) {

                T destination = edge.getDestination();

                if (!connections.containsKey(destination)) {
                    connections.put(destination, node);
                    queue.add(destination);
                }
            }
        }

        if (!connections.containsKey(to)) {
            return null;
        }

        return gatherPath(from, to, connections);
    }

    public void clear() {
        graph.clear();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (T node : graph.keySet()) {
            sb.append(node).append(":").append(graph.get(node)).append("\n");
        }
        return sb.toString();
    }

    // tar bort alla kanter till en viss nod
    private void removeEdgesTo(T node) {

        Set<T> connectedNodes = new HashSet<>();

        for (Edge<T> edge : graph.get(node)) {
            connectedNodes.add(edge.getDestination());
        }

        for (T n : connectedNodes) {
            disconnect(node, n);
        }
    }

    // hjälpmetod för getPath()
    private List<Edge<T>> gatherPath (T from, T to, Map<T, T> connections) {

        LinkedList<Edge<T>> path = new LinkedList<>();
        T current = to;

        while (!current.equals(from)) {
            T next = connections.get(current);
            Edge<T> edge = getEdgeBetween(next, current);
            path.addFirst(edge);
            current = next;
        }
        return path;
    }

}