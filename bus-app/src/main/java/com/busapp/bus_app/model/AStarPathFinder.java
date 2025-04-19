package com.busapp.bus_app.model;

import com.busapp.bus_app.model.Edge;
import com.busapp.bus_app.model.GraphNode;

import java.util.*;

@SuppressWarnings("unused")
public class AStarPathFinder {

    public List<GraphNode> findPath(GraphNode start, GraphNode goal) {
        PriorityQueue<GraphNode> openSet = new PriorityQueue<>(Comparator.comparingDouble(GraphNode::getF));
        Set<GraphNode> closedSet = new HashSet<>();

        start.setG(0);
        start.setF(heuristic(start, goal));
        openSet.add(start);

        while (!openSet.isEmpty()) {
            GraphNode current = openSet.poll();

            if (current.equals(goal)) {
                return reconstructPath(current);
            }

            closedSet.add(current);

            for (Edge edge : current.getEdges()) {
                GraphNode neighbor = edge.getTo();

                if (closedSet.contains(neighbor)) continue;

                double tentativeG = current.getG() + edge.getWeight();

                if (!openSet.contains(neighbor) || tentativeG < neighbor.getG()) {
                    neighbor.setParent(current);
                    neighbor.setG(tentativeG);
                    neighbor.setF(tentativeG + heuristic(neighbor, goal));

                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    }
                }
            }
        }

        return Collections.emptyList();
    }

    private double heuristic(GraphNode a, GraphNode b) {
        // Haversine distance (you can improve it if needed)
        double latDiff = Math.toRadians(a.getLat() - b.getLat());
        double lonDiff = Math.toRadians(a.getLon() - b.getLon());

        double sinLat = Math.sin(latDiff / 2);
        double sinLon = Math.sin(lonDiff / 2);
        double result = 2 * 6371 * Math.asin(Math.sqrt(sinLat * sinLat +
                Math.cos(Math.toRadians(a.getLat())) * Math.cos(Math.toRadians(b.getLat())) * sinLon * sinLon));

        return result;
    }

    private List<GraphNode> reconstructPath(GraphNode current) {
        List<GraphNode> path = new ArrayList<>();
        while (current != null) {
            path.add(current);
            current = current.getParent();
        }
        Collections.reverse(path);
        return path;
    }
}
