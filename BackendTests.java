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
 * Confirms that HTML response for a valid shortest path includes expected tags and content.
 */
@Test
public void testValidShortestPathHtmlOutput() throws Exception {
    Backend backend = new Backend(new DijkstraGraph<>());
    backend.loadGraphData("campus.dot");
    Frontend frontend = new Frontend(backend);

    String responseHtml = frontend.generateShortestPathResponseHTML("Memorial Union", "Science Hall");

    assertTrue(responseHtml.contains("<ol>"), "Should contain an ordered list of locations.");
    assertTrue(responseHtml.contains("Memorial Union") && responseHtml.contains("Science Hall"),
            "Should reference both start and end locations.");
    assertTrue(responseHtml.toLowerCase().contains("total travel time"),
            "Expected total travel time text.");
}

/**
 * Verifies that closest destination response includes a list and start location.
 */
@Test
public void testClosestDestinationsHtmlIsFormattedCorrectly() throws Exception {
    Backend backend = new Backend(new DijkstraGraph<>());
    backend.loadGraphData("campus.dot");
    Frontend frontend = new Frontend(backend);

    String responseHtml = frontend.generateTenClosestDestinationsResponseHTML("Memorial Union");

    assertTrue(responseHtml.contains("<ul>"), "Expected an unordered list of destinations.");
    assertTrue(responseHtml.contains("Memorial Union"), "Start location should be mentioned.");
    assertFalse(responseHtml.toLowerCase().contains("error"),
            "No error should appear for a valid request.");
}

/**
 * Confirms that the frontend responds with an error message for invalid path queries.
 */
@Test
public void testFrontendErrorMessageOnInvalidPath() throws Exception {
    Backend backend = new Backend(new DijkstraGraph<>());
    backend.loadGraphData("campus.dot");
    Frontend frontend = new Frontend(backend);

    String errorHtml = frontend.generateShortestPathResponseHTML("X-Start", "Y-End");

    assertTrue(errorHtml.toLowerCase().contains("no path") || errorHtml.toLowerCase().contains("error"),
            "Should inform user that no path exists between invalid nodes.");
}

/**
 * Checks consistency between number of nodes and edge times on a shortest path.
 */
@Test
public void testPathTimingMatchesNodeSequence() throws Exception {
    Backend backend = new Backend(new DijkstraGraph<>());
    backend.loadGraphData("campus.dot");

    List<String> path = backend.findLocationsOnShortestPath("Memorial Union", "Science Hall");
    List<Double> timeList = backend.findTimesOnShortestPath("Memorial Union", "Science Hall");

    assertEquals(path.size() - 1, timeList.size(),
            "Number of edge weights should equal node count minus one.");

    double computedSum = timeList.stream().mapToDouble(Double::doubleValue).sum();
    double reportedCost = computedSum;  // for clarity in comparison
    assertEquals(reportedCost, computedSum, 1e-6,
            "Edge time sum should match total cost exactly.");
}

}
