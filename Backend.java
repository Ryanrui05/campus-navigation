import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;

/**
 * Backend implementation that handles loading graph data and
 * providing various shortest-path and destination-related queries.
 */
public class Backend implements BackendInterface {

    private GraphADT<String, Double> graph;

    public Backend(GraphADT<String, Double> graph) {
        this.graph = graph;
    }

    /**
     * Clears the existing graph and loads new graph structure from a .dot file.
     */
    @Override
    public void loadGraphData(String filename) throws IOException {
        if (graph.getNodeCount() > 0) {
            List<String> nodesToRemove = new ArrayList<>(graph.getAllNodes());
            for (String node : nodesToRemove) {
                graph.removeNode(node);
            }
        }

        try (Scanner reader = new Scanner(new File(filename))) {
            while (reader.hasNextLine()) {
                String line = reader.nextLine().trim();
                if (!line.contains("->")) continue;

                String[] split = line.split("->");
                if (split.length != 2) continue;

                String from = split[0].replace("\"", "").trim();
                String[] toAndWeight = split[1].split("\\[");
                String to = toAndWeight[0].replace("\"", "").trim();
                String weightStr = toAndWeight[1].substring(8, toAndWeight[1].length() - 2);

                double weight = Double.parseDouble(weightStr);

                graph.insertNode(from);
                graph.insertNode(to);
                graph.insertEdge(from, to, weight);
            }
        } catch (FileNotFoundException e) {
            throw new IOException("Unable to read file: " + filename);
        }
    }

    /**
     * Returns all location names in the graph.
     */
    @Override
    public List<String> getListOfAllLocations() {
        return graph.getAllNodes();
    }

    /**
     * Finds and returns the sequence of locations along the shortest path.
     */
    @Override
    public List<String> findLocationsOnShortestPath(String start, String end) {
        try {
            return graph.shortestPathData(start, end);
        } catch (NoSuchElementException e) {
            return Collections.emptyList();
        }
    }

    /**
     * Returns travel times (weights) between each pair of locations in the shortest path.
     */
    @Override
    public List<Double> findTimesOnShortestPath(String start, String end) {
        try {
            List<String> pathSoFar = graph.shortestPathData(start, end);
            List<Double> travelTimes = new ArrayList<>();

            for (int i = 0; i < pathSoFar.size() - 1; i++) {
                double segmentTime = graph.getEdge(pathSoFar.get(i), pathSoFar.get(i + 1));
                travelTimes.add(segmentTime);
            }
            return travelTimes;
        } catch (NoSuchElementException e) {
            return Collections.emptyList();
        }
    }

    /**
     * Finds the 10 closest reachable destinations from the given location, sorted by total travel time.
     */
    @Override
    public List<String> getTenClosestDestinations(String startLocation) throws NoSuchElementException {
        if (!graph.containsNode(startLocation)) {
            throw new NoSuchElementException("Start node not found.");
        }

        List<Destination> candidates = new ArrayList<>();

        for (String dest : graph.getAllNodes()) {
            if (!dest.equals(startLocation)) {
                try {
                    double totalTime = computeTotalPathTime(startLocation, dest);
                    candidates.add(new Destination(dest, totalTime));
                } catch (NoSuchElementException ignore) {
                    // Skip unreachable destinations
                }
            }
        }

        candidates.sort(Comparator.comparingDouble(d -> d.time));
        List<String> result = new ArrayList<>();

        for (int i = 0; i < Math.min(10, candidates.size()); i++) {
            result.add(candidates.get(i).name);
        }

        if (result.isEmpty()) {
            throw new NoSuchElementException("No reachable destinations.");
        }

        return result;
    }

    /**
     * Private helper that computes total time along the shortest path between two nodes.
     */
    private double computeTotalPathTime(String from, String to) {
        List<String> path = graph.shortestPathData(from, to);
        double sum = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            sum += graph.getEdge(path.get(i), path.get(i + 1));
        }
        return sum;
    }

    /**
     * Helper class for sorting destinations by time.
     */
    private static class Destination {
        String name;
        double time;

        Destination(String name, double time) {
            this.name = name;
            this.time = time;
        }
    }
}

