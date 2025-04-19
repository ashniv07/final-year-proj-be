package com.busapp.bus_app.model;

import lombok.Data;

@Data
public class Edge {
    private GraphNode from;
    private GraphNode to;
    private double weight;

    public Edge(GraphNode from, GraphNode to, double weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }
}
