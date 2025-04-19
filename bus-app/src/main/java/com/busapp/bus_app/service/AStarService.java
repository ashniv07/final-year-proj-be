package com.busapp.bus_app.service;

import com.busapp.bus_app.model.BusRoute;
import com.busapp.bus_app.model.Edge;
import com.busapp.bus_app.model.GraphNode;
import com.busapp.bus_app.model.Location;
import com.busapp.bus_app.repository.BusRouteRepository;
import com.busapp.bus_app.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AStarService {

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private BusRouteRepository busRouteRepository;

    private Map<String, GraphNode> nodes = new HashMap<>();
    private Map<String, String> edgeToBusMap = new HashMap<>();

    public List<Map<String, Object>> findAlternateRoute(String source, String destination, String crowdedBusNo) {
        List<BusRoute> allRoutes = busRouteRepository.findAll();
        List<BusRoute> candidateRoutes = new ArrayList<>();

        for (BusRoute route : allRoutes) {
            if (route.getBusNo().equals(crowdedBusNo)) continue;

            List<String> stops = route.getStops();
            if (stops.contains(source) && stops.contains(destination)) {
                if (stops.indexOf(source) < stops.indexOf(destination)) {
                    candidateRoutes.add(route);
                }
            }
        }

        if (candidateRoutes.isEmpty()) {
            return List.of(Map.of("message", "No alternate route found."));
        }

        buildGraph(candidateRoutes);

        GraphNode start = nodes.get(source);
        GraphNode goal = nodes.get(destination);

        if (start == null || goal == null) {
            return List.of(Map.of("message", "Source or destination not found."));
        }

        return aStarSearch(start, goal);
    }

    private void buildGraph(List<BusRoute> routes) {
        nodes.clear();
        edgeToBusMap.clear();

        for (BusRoute route : routes) {
            List<String> stops = route.getStops();
            for (int i = 0; i < stops.size() - 1; i++) {
                Location loc1 = locationRepository.findByStopname(stops.get(i)).orElse(null);
                Location loc2 = locationRepository.findByStopname(stops.get(i + 1)).orElse(null);

                if (loc1 == null || loc2 == null) continue;

                GraphNode from = nodes.computeIfAbsent(loc1.getStopname(),
                        k -> new GraphNode(loc1.getStopname(), loc1.getLat(), loc1.getLon()));
                GraphNode to = nodes.computeIfAbsent(loc2.getStopname(),
                        k -> new GraphNode(loc2.getStopname(), loc2.getLat(), loc2.getLon()));

                double distance = heuristic(from, to);
                from.addEdge(new Edge(from, to, distance));

                // Track the bus number for this edge
                String edgeKey = from.getStopName() + "-" + to.getStopName();
                edgeToBusMap.put(edgeKey, route.getBusNo());
            }
        }
    }

    private List<Map<String, Object>> aStarSearch(GraphNode start, GraphNode goal) {
        PriorityQueue<GraphNode> openSet = new PriorityQueue<>(Comparator.comparingDouble(GraphNode::getF));
        Set<String> closedSet = new HashSet<>();

        start.setG(0);
        start.setF(heuristic(start, goal));
        openSet.add(start);

        while (!openSet.isEmpty()) {
            GraphNode current = openSet.poll();

            if (current.getStopName().equals(goal.getStopName())) {
                return reconstructPathWithBusGroups(current);
            }

            closedSet.add(current.getStopName());

            for (Edge edge : current.getEdges()) {
                GraphNode neighbor = edge.getTo();
                double tentativeG = current.getG() + edge.getWeight();

                if (closedSet.contains(neighbor.getStopName())) continue;

                if (tentativeG < neighbor.getG() || !openSet.contains(neighbor)) {
                    neighbor.setParent(current);
                    neighbor.setG(tentativeG);
                    neighbor.setF(tentativeG + heuristic(neighbor, goal));

                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    }
                }
            }
        }

        return List.of(Map.of("message", "No alternate route found."));
    }

    private List<Map<String, Object>> reconstructPathWithBusGroups(GraphNode current) {
        List<Map<String, Object>> groupedPath = new ArrayList<>();
        List<String> currentStops = new ArrayList<>();
        String currentBusNo = null;

        GraphNode prev = current.getParent();
        GraphNode temp = current;

        while (prev != null) {
            String from = prev.getStopName();
            String to = temp.getStopName();
            String edgeKey = from + "-" + to;
            String busNo = edgeToBusMap.getOrDefault(edgeKey, "Unknown");

            if (currentBusNo == null) {
                currentBusNo = busNo;
                currentStops.add(0, to);
            }

            if (!busNo.equals(currentBusNo)) {
                // Save previous group
                currentStops.add(0, from);
                groupedPath.add(Map.of("busNo", currentBusNo, "stops", new ArrayList<>(currentStops)));
                currentStops.clear();
                currentBusNo = busNo;
                currentStops.add(to);
            } else {
                currentStops.add(0, to);
            }

            temp = prev;
            prev = prev.getParent();
        }

        // Add the first (starting) stop
        currentStops.add(0, temp.getStopName());

        // Add the final group
        if (currentBusNo != null) {
            groupedPath.add(0, Map.of("busNo", currentBusNo, "stops", currentStops));
        }

        return groupedPath;
    }

    private double heuristic(GraphNode a, GraphNode b) {
        double dx = a.getLat() - b.getLat();
        double dy = a.getLon() - b.getLon();
        return Math.sqrt(dx * dx + dy * dy);
    }
}
