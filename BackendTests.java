import java.io.IOException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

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
 * Integration test: find shortest path
 */
@Test
public void testFindShortestPathIntegration() throws IOException {
    BackendInterface backend = new Backend(new DijkstraGraph<>());
    FrontendInterface frontend = new Frontend(backend);
    backend.loadGraphData("campus.dot");

    String html = frontend.generateShortestPathResponseHTML("Memorial Union", "Science Hall");
    System.out.println(html);
    assertTrue(html.contains("Shortest path from Memorial Union to Science Hall"));
}
/**
     * Integration Test 2: Ten closest destinations from Grainger
     * Should return a list of 10 or fewer items with the title paragraph
*/
@Test
public void testTenClosestDestinationsIntegration() throws IOException {
    BackendInterface backend = new Backend(new DijkstraGraph<>());
    FrontendInterface frontend = new Frontend(backend);
    backend.loadGraphData("campus.dot");

    String html = frontend.generateTenClosestDestinationsResponseHTML("Memorial Union");
    System.out.println(html);
    assertTrue(html.contains("Ten closest destinations from Memorial Union"));
}


/**
 * Integration test: error on invalid node
 */
@Test
public void testInvalidStartNodeIntegration() throws IOException {
    BackendInterface backend = new Backend(new DijkstraGraph<>());
    FrontendInterface frontend = new Frontend(backend);
    backend.loadGraphData("campus.dot");
    String result = frontend.generateShortestPathResponseHTML("Invalid", "B");
    assertTrue(result.contains("No path found"));
}

/**
 * Integration test: error no destinations
 */
@Test
public void testInvalidClosestDestinationsIntegration() throws IOException {
    BackendInterface backend = new Backend(new DijkstraGraph<>());
    FrontendInterface frontend = new Frontend(backend);
    backend.loadGraphData("campus.dot");
    String result = frontend.generateTenClosestDestinationsResponseHTML("Invalid");
    assertTrue(result.contains("Error"));
}

}
