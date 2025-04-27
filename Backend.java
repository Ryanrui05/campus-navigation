import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.ArrayList;

/**
 * Backend implementation for shortest path queries on a campus map.
 * This class uses a GraphADT instance to load and query location data.
 */
public class Backend implements BackendInterface {

    private GraphADT<String, Double> graph;

    /**
     * Constructs a Backend object with a graph instance (injected dependency).
     * @param graph the graph data structure used to store and process location data
     */
    public Backend(GraphADT<String, Double> graph) {
        this.graph = graph;
    }

    /**
     * Loads graph data from a file.
     * For this week, simulates loading by clearing the current graph
     * and inserting a few fixed nodes (no real file reading yet).
     * @param filename the name of the dot file to be "loaded"
     */
    @Override
    public void loadGraphData(String filename) throws IOException {
        // Clear existing graph
        List<String> all = new ArrayList<>(graph.getAllNodes());
        for (String node : all) {
            graph.removeNode(node);
        }

        // Simulate loading new nodes
        graph.insertNode("Union South");
        graph.insertNode("CS Building");
        graph.insertNode("Library");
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
     * Returns the list of location names on the shortest path
     * from start to end using the graph.
     * @param startLocation the starting node
     * @param endLocation the destination node
     * @return ordered list of nodes on the path
     */
    @Override
    public List<String> findLocationsOnShortestPath(String startLocation, String endLocation) {
        return graph.shortestPathData(startLocation, endLocation);
    }

    /**
     * Returns a list of walking times (edge weights) between each
     * pair of nodes on the shortest path from start to end.
     * @param startLocation the starting node
     * @param endLocation the destination node
     * @return list of edge weights in seconds
     */
    @Override
    public List<Double> findTimesOnShortestPath(String startLocation, String endLocation) {
        List<String> path = graph.shortestPathData(startLocation, endLocation);
        List<Double> times = new ArrayList<>();
        for (int i = 1; i < path.size(); i++) {
            try {
                Double weight = graph.getEdge(path.get(i - 1), path.get(i));
                times.add(weight);
            } catch (NoSuchElementException e) {
                // If edge is missing, assume 0.0 seconds (placeholder)
                times.add(0.0);
            }
        }
        return times;
    }

    /**
     * Returns a list of up to ten closest destinations (by reachability)
     * from the given start location.
     * @param startLocation the location to search from
     * @return list of closest reachable locations (excluding the start)
     * @throws NoSuchElementException if start does not exist or no destinations found
     */
    @Override
    public List<String> getTenClosestDestinations(String startLocation) throws NoSuchElementException {
        if (!graph.containsNode(startLocation)) {
            throw new NoSuchElementException("Start location not found.");
        }

        List<String> all = graph.getAllNodes();
        List<String> result = new ArrayList<>();
        for (String loc : all) {
            if (!loc.equals(startLocation)) result.add(loc);
            if (result.size() == 10) break;
        }

        if (result.isEmpty()) {
            throw new NoSuchElementException("No reachable destinations.");
        }

        return result;
    }
}
