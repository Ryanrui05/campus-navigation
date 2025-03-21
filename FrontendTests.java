import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import java.util.NoSuchElementException;

/**
 * This class test whether Frontend class implementation is correct
 */
public class FrontendTests {

    // Creating backend placeholder
    BackendInterface backend = new Backend_Placeholder(new Graph_Placeholder());

    /**
     * Test method for generateShortestPathPromptHTML() and generateTenClosestDestinationsPromptHTML()
     */
    @Test
    public void roleTest1() {
        // Create placeholder instances and frontend
        Frontend frontend = new Frontend(backend);
        
        // Test shortest path prompt HTML
        String shortestPathPrompt = frontend.generateShortestPathPromptHTML();
        Assertions.assertTrue(shortestPathPrompt.contains("input"));
        Assertions.assertTrue(shortestPathPrompt.contains("id='start'"));
        Assertions.assertTrue(shortestPathPrompt.contains("id='end'"));
        Assertions.assertTrue(shortestPathPrompt.contains("<button>"));
        Assertions.assertTrue(shortestPathPrompt.contains("Find Shortest Path"));

        // Test ten closest destinations prompt HTML
        String tenClosestPrompt = frontend.generateTenClosestDestinationsPromptHTML();
        Assertions.assertTrue(tenClosestPrompt.contains("input"));
        Assertions.assertTrue(tenClosestPrompt.contains("id='from'"));
        Assertions.assertTrue(tenClosestPrompt.contains("<button>"));
        Assertions.assertTrue(tenClosestPrompt.contains("Ten Closest Destinations"));
    }

    /**
     * Test method for generateShortestPathResponseHTML(String start, String end)
     */
    @Test
    public void roleTest2() {
        // Create placeholder instances and frontend
        Frontend frontend = new Frontend(backend);

        String response = frontend.generateShortestPathResponseHTML("Union South", "Weeks Hall for Geological Sciences");
        System.out.println(response);

        // Check the response contain required html tag
        Assertions.assertTrue(response.contains("<p>"));
        Assertions.assertTrue(response.contains("<ol>"));
        Assertions.assertTrue(response.contains("<li>"));

        // Check the response contain expected output
        Assertions.assertTrue(response.contains("Union South"));
        Assertions.assertTrue(response.contains("Weeks Hall for Geological Sciences"));
        Assertions.assertTrue(response.contains("6.0"));
    }
    
    /**
     * Test method for generateTenClosestDestinationsResponseHTML(String start)
     */
    @Test
    public void roleTest3() {
        // Create placeholder instances and frontend
        Frontend frontend = new Frontend(backend);

        String response = frontend.generateTenClosestDestinationsResponseHTML("Union South");
        // Check the response contain required html tag
        Assertions.assertTrue(response.contains("<p>"));
        Assertions.assertTrue(response.contains("<ul>"));
        Assertions.assertTrue(response.contains("<li>"));

        // Check the response contain expected output
        Assertions.assertTrue(response.contains("Union South"));
        Assertions.assertTrue(response.contains("Computer Sciences and Statistics"));
        Assertions.assertTrue(response.contains("Weeks Hall for Geological Sciences"));

    }
}
