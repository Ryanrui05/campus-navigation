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
public void integrationNoPathErrorDisplayedForInvalidLocations() throws Exception {
    // Step 1: Setup backend and load test data
    BackendInterface backend = new Backend(new DijkstraGraph<>());
    backend.loadGraphData("campus.dot");

    // Step 2: Setup frontend with the backend
    FrontendInterface frontend = new Frontend(backend);

    // Step 3: Attempt to generate a shortest path between two non-existent locations
    String html = frontend.generateShortestPathResponseHTML("Fake Start", "Imaginary End");
    String lowerHtml = html.toLowerCase();

    // Step 4: Check that a helpful error message is shown
    assertTrue(
        lowerHtml.contains("no path") || lowerHtml.contains("error"),
        "Frontend should inform the user when no path can be found between invalid nodes."
    );

    // Step 5: Ensure response structure is minimally preserved
    assertTrue(html.contains("<p>"), "HTML response should still include a paragraph tag.");
}
/**
 * Integration test to verify that the frontend correctly generates HTML output
 * listing the ten closest destinations from "Union South". The response should
 * include the start location, an unordered list of destinations, and should not
 * include any error message for valid input.
 */
@Test
public void integrationClosestDestinationsFromUnionSouth() throws Exception {
    // Step 1: Setup backend and frontend
    BackendInterface backend = new Backend(new DijkstraGraph<>());
    backend.loadGraphData("campus.dot");
    FrontendInterface frontend = new Frontend(backend);

    // Step 2: Generate the HTML response for closest destinations
    String html = frontend.generateTenClosestDestinationsResponseHTML("Union South");

    // Step 3: Check that the unordered list structure is included
    assertTrue(html.contains("<ul>"), "Expected unordered list (ul) for destination suggestions.");
    assertTrue(html.contains("<li>"), "Expected at least one list item for a destination.");

    // Step 4: Check that the correct start location is referenced
    assertTrue(html.contains("Union South"), "HTML should reference the starting location.");

    // Step 5: Confirm that no error message is displayed
    String lowerHtml = html.toLowerCase();
    assertFalse(lowerHtml.contains("error"), "HTML should not contain an error message for valid input.");
    assertFalse(lowerHtml.contains("no destinations"), "Should not say there are no destinations when some exist.");

    // Optional: Check the number of destinations shown (up to 10)
    int liCount = html.split("<li>").length - 1;
    assertTrue(liCount <= 10 && liCount > 0,
        "Should display between 1 and 10 closest destinations.");
}


/**
 * Ensures that the number of travel times returned matches node count - 1.
 * Scenario: User finds a valid path from "Union South" to "Grainger Hall".
 */
@Test
public void integrationEdgeCountMatchesTravelTimesFromUnionToGrainger() throws Exception {
    // Step 1: Initialize backend with real graph
    BackendInterface backend = new Backend(new DijkstraGraph<>());
    backend.loadGraphData("campus.dot");

    // Step 2: Fetch shortest path and corresponding travel times
    List<String> locationPath = backend.findLocationsOnShortestPath("Union South", "Grainger Hall");
    List<Double> travelTimes = backend.findTimesOnShortestPath("Union South", "Grainger Hall");

    // Step 3: Basic sanity checks
    assertNotNull(locationPath, "Path list should not be null.");
    assertNotNull(travelTimes, "Travel time list should not be null.");
    assertTrue(locationPath.size() >= 2, "Path should contain at least two locations (start and end).");

    // Step 4: Validate edge-to-time relationship
    int expectedEdgeCount = locationPath.size() - 1;
    assertEquals(expectedEdgeCount, travelTimes.size(),
            "Each edge should correspond to one travel time value.");
    
    // Optional: Check that all times are positive
    for (Double t : travelTimes) {
        assertTrue(t > 0, "Travel time between locations should be greater than zero.");
    }
}

/**
 * Integration Test: Confirms that the HTML response for a valid shortest path
 * from "Memorial Union" to "Science Hall" contains both location names,
 * an ordered list of path locations, and a travel time.
 */
/**
 * Integration test to verify that the frontend correctly generates HTML output
 * for a valid shortest path query from "Memorial Union" to "Science Hall".
 * This includes checking for required HTML elements, location names, and 
 * the travel time.
 */
@Test
public void integrationShortestPathHtmlFromMemorialUnionToScienceHall() throws Exception {
    // Step 1: Set up backend with real graph implementation
    BackendInterface backend = new Backend(new DijkstraGraph<>());
    backend.loadGraphData("campus.dot");

    // Step 2: Create frontend instance
    FrontendInterface frontend = new Frontend(backend);

    // Step 3: Generate HTML response for a valid path
    String html = frontend.generateShortestPathResponseHTML("Memorial Union", "Science Hall");

    // Step 4: Check that HTML includes a paragraph describing the path
    assertTrue(html.contains("<p>"), "Expected a paragraph tag describing the route.");

    // Step 5: Check for the ordered list of locations in the path
    assertTrue(html.contains("<ol>"), "Expected ordered list (ol) for shortest path.");
    assertTrue(html.contains("<li>Memorial Union</li>"), "Expected start location in list.");
    assertTrue(html.contains("<li>Science Hall</li>"), "Expected end location in list.");

    // Step 6: Check that travel time is displayed
    assertTrue(html.toLowerCase().contains("total travel time"),
            "Expected display of total travel time in seconds.");

    // Step 7: Optional: ensure no unexpected error message is shown
    assertFalse(html.toLowerCase().contains("error"), "HTML should not contain error message for valid input.");
}

}
