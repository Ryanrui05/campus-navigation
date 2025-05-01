import java.io.IOException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import java.util.NoSuchElementException;

/**
 * JUnit tests for Backend implementation using Graph_Placeholder.
 */
public class BackendTests {

    @Test
    public void roleTest1() {
        Backend backend = new Backend(new Graph_Placeholder());
        List<String> allLocations = backend.getListOfAllLocations();
        assertTrue(allLocations.contains("Union South"));
        assertTrue(allLocations.size() >= 3);
    }

    @Test
    public void roleTest2() {
        Backend backend = new Backend(new Graph_Placeholder());
        List<String> path = backend.findLocationsOnShortestPath("Union South", "Weeks Hall for Geological Sciences");
        assertEquals(3, path.size());
        assertEquals("Union South", path.get(0));
        assertEquals("Weeks Hall for Geological Sciences", path.get(path.size() - 1));
    }

    @Test
    public void roleTest3() {
        Backend backend = new Backend(new Graph_Placeholder());
        List<Double> times = backend.findTimesOnShortestPath("Union South", "Weeks Hall for Geological Sciences");
        assertEquals(2, times.size());
        assertTrue(times.get(0) > 0);
    }


/**
 * Tests frontend behavior when the user inputs a nonexistent location.
 * Scenario: User tries to find a path between two fake locations.
 */
@Test
public void integrationInvalidLocationsNoPathFound() throws Exception {
    Backend backend = new Backend(new DijkstraGraph<>());

    backend.loadGraphData("campus.dot");
   
 Frontend frontend = new Frontend(backend);

    String html = frontend.generateShortestPathResponseHTML("Fake Start", "Imaginary End");
    assertTrue(html.toLowerCase().contains("no path") || html.toLowerCase().contains("error"),
            "Should notify user when no path can be found.");
}

/**
 * Integration Test: Verifies that the HTML response for ten closest destinations
 * from "Union South" includes an unordered list and mentions the start location.
 * This ensures the backend returns reachable nodes and the frontend formats them correctly.
 */
@Test
public void integrationClosestDestinationsFromUnionSouth() throws Exception {
    Backend backend = new Backend(new DijkstraGraph<>());
    backend.loadGraphData("campus.dot");
    Frontend frontend = new Frontend(backend);

    String html = frontend.generateTenClosestDestinationsResponseHTML("Union South");

    assertTrue(html.contains("<ul>"), "Expected unordered list for destination suggestions.");
    assertTrue(html.contains("Union South"), "Start point should be mentioned.");
    assertFalse(html.toLowerCase().contains("error"), "Should not return error for a valid request.");
}


/**
 * Ensures that the number of travel times returned matches node count - 1.
 * Scenario: User finds a valid path from "Union South" to "Grainger Hall".
 */
@Test
public void integrationPathTimeListMatchesEdgeCount() throws Exception {
    Backend backend = new Backend(new DijkstraGraph<>());
    backend.loadGraphData("campus.dot");

    List<String> path = backend.findLocationsOnShortestPath("Union South", "Grainger Hall");
    List<Double> times = backend.findTimesOnShortestPath("Union South", "Grainger Hall");

    assertEquals(path.size() - 1, times.size(),
            "Number of travel times should equal the number of edges in the path.");
}


/**
 * Integration Test: Confirms that the HTML response for a valid shortest path
 * from "Memorial Union" to "Science Hall" contains both location names,
 * an ordered list of path locations, and a travel time.
 */
@Test
public void integrationShortestPathHtmlFromMemorialToScience() throws Exception {

    Backend backend = new Backend(new DijkstraGraph<>());

    backend.loadGraphData("campus.dot");

    Frontend frontend = new Frontend(backend);

    String html = frontend.generateShortestPathResponseHTML("Memorial Union", "Science Hall");

    assertTrue(html.contains("<ol>"), "Expected ordered list for shortest path.");
   
    
 assertTrue(html.contains("Memorial Union") && html.contains("Science Hall"),
            "Response should include both start and end locations.");

    assertTrue(html.toLowerCase().contains("total travel time"),
            "Total travel time should be displayed.");
}

}
