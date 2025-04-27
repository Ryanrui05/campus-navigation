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
}
