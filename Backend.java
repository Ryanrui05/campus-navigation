import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.File;
import java.util.PriorityQueue;
import java.util.Comparator;

/**
 * Backend implementation for shortest path queries on a campus map.
 * This class uses a GraphADT instance to load and query location data.
 */
public class Backend implements BackendInterface {

    private GraphADT<String, Double> graph;

    public Backend(GraphADT<String, Double> graph) {
        this.graph = graph;
    }

    /**
     * Loads graph data from a DOT file.
     * Clears the current graph and adds nodes and edges based on file content.
     * @param filename the name of the dot file to load
     * @throws IOException if file reading fails
     */
@Override
public void loadGraphData(String filename) throws IOException {
    // Clear existing graph
    List<String> all = new ArrayList<>(graph.getAllNodes());
    for (String node : all) {
        graph.removeNode(node);
    }

    // Read and parse the file
    File file = new File(filename);
    try (Scanner sc = new Scanner(file)) {
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();

            // skip empty lines or non-edge lines
            if (!line.contains("->") || line.isEmpty() || line.startsWith("digraph") || line.startsWith("{") || line.startsWith("}")) {
                continue;
            }

            String[] parts = line.split("->");
            if (parts.length < 2) continue; // defensive: not a proper edge line

            String start = parts[0].trim();
            String rest = parts[1].trim();

            String[] endAndLabel = rest.split("\\[seconds=");
            if (endAndLabel.length < 2) continue; // skip if malformed

            String end = endAndLabel[0].trim();
            String label = endAndLabel[1].replace("];", "").trim();

            double weight;
            try {
                weight = Double.parseDouble(label);
                } catch (NumberFormatException e) {
                 continue; // skip line if label is not a valid number
               }

            // Insert nodes and edge
            if (!graph.containsNode(start)) {
                graph.insertNode(start);
            }
            if (!graph.containsNode(end)) {
                graph.insertNode(end);
            }
            graph.insertEdge(start, end, weight);
        }

    }
System.out.println("Loaded nodes: " + graph.getAllNodes());
System.out.println("Edge from Memorial Union to Science Hall: " + graph.getEdge("Memorial Union", "Science Hall"));
}

    /**
     * Returns a list of all location names stored in the graph.
     * @return list of location names
     */
    @Override
    public List<String> getListOfAllLocations() {
        return graph.getAllNodes();
    }

    /**
     * Finds the list of location names on the shortest path between two locations.
     * Returns an empty list if no path exists.
     * @param startLocation the starting node
     * @param endLocation the destination node
     * @return ordered list of nodes on the path
     */
    @Override
    public List<String> findLocationsOnShortestPath(String startLocation, String endLocation) {
        try {
            return graph.shortestPathData(startLocation, endLocation);
        } catch (NoSuchElementException e) {
            return new ArrayList<>(); // return empty list if no path
        }
    }

    /**
     * Finds the list of walking times (edge weights) along the shortest path between two locations.
     * @param startLocation the starting node
     * @param endLocation the destination node
     * @return list of edge weights
     */
    @Override
    public List<Double> findTimesOnShortestPath(String startLocation, String endLocation) {
        List<String> path = findLocationsOnShortestPath(startLocation, endLocation);
        List<Double> times = new ArrayList<>();
        for (int i = 1; i < path.size(); i++) {
            Double weight = graph.getEdge(path.get(i - 1), path.get(i));
            times.add(weight);
        }
        return times;
    }

    /**
     * Returns up to ten closest destinations based on the shortest path cost from the start location.
     * @param startLocation the starting location
     * @return list of closest destinations
     * @throws NoSuchElementException if start node does not exist
     */
    @Override
    public List<String> getTenClosestDestinations(String startLocation) throws NoSuchElementException {
        if (!graph.containsNode(startLocation)) {
            throw new NoSuchElementException("Start location not found.");
        }

        // Priority queue to sort destinations by shortest path cost
        List<String> all = graph.getAllNodes();
        PriorityQueue<String> pq = new PriorityQueue<>(new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                double costA = Double.MAX_VALUE;
                double costB = Double.MAX_VALUE;
                try {
                    costA = graph.shortestPathCost(startLocation, a);
                } catch (NoSuchElementException e) {
                    // leave costA as MAX_VALUE
                }
                try {
                    costB = graph.shortestPathCost(startLocation, b);
                } catch (NoSuchElementException e) {
                    // leave costB as MAX_VALUE
                }
                return Double.compare(costA, costB);
            }
        });

        for (String loc : all) {
            if (!loc.equals(startLocation)) {
                pq.offer(loc);
            }
        }

        List<String> result = new ArrayList<>();
        int count = 0;
        while (!pq.isEmpty() && count < 10) {
            result.add(pq.poll());
            count++;
        }

        if (result.isEmpty()) {
            throw new NoSuchElementException("No reachable destinations.");
        }

        return result;
    }
}
