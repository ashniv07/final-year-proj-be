package com.busapp.bus_app.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
public class GraphNode {
    private String stopName;
    private double lat;
    private double lon;

    // A* algorithm fields
    private double g;  // Cost from start to current node
    private double f;  // Estimated total cost (g + heuristic)
    private GraphNode parent;

    private List<Edge> edges = new ArrayList<>();

    public GraphNode(String stopName, double lat, double lon) {
        this.stopName = stopName;
        this.lat = lat;
        this.lon = lon;
    }

    public void addEdge(Edge edge) {
        this.edges.add(edge);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GraphNode)) return false;
        GraphNode that = (GraphNode) o;
        return Objects.equals(stopName, that.stopName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stopName);
    }
}
