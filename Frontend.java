import java.util.List;
import java.util.NoSuchElementException;
/**
 *  Frontend - CS400 Project 2
 *  @author Youjae Park
 */
public class Frontend implements FrontendInterface {
    
    private BackendInterface backend;

    /**
     * Implementing classes should support the constructor below.
     * @param backend is used for shortest path computations
     */
    public Frontend(BackendInterface backend) {
        this.backend = backend;
    }

    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page.  This HTML output should include:
     * - a text input field with the id="start", for the start location
     * - a text input field with the id="end", for the destination
     * - a button labelled "Find Shortest Path" to request this computation
     * Ensure that these text fields are clearly labelled, so that the user
     * can understand how to use them.
     * @return an HTML string that contains input controls that the user can
     *         make use of to request a shortest path computation
     */
    @Override
    public String generateShortestPathPromptHTML() {
        StringBuilder html = new StringBuilder();

        html.append("<label for='start'>Start Location:</label>");
        // A text input field with the id="start", for the start location
        html.append("<input type='text' id='start'>");

        html.append("<label for='end'>Destination:</label>");
        // A text input field with the id="end", for the destination
        html.append("<input type='text' id='end'>");

        // A button labelled "Find Shortest Path"
        html.append("<button>Find Shortest Path</button>");
        return html.toString();
    }

    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page.  This HTML output should include:
     * - a paragraph (p) that describes the path's start and end locations
     * - an ordered list (ol) of locations along that shortest path
     * - a paragraph (p) that includes the total travel time along this path
     * Or if there is no such path, the HTML returned should instead indicate 
     * the kind of problem encountered.
     * @param start is the starting location to find a shortest path from
     * @param end is the destination that this shortest path should end at
     * @return an HTML string that describes the shortest path between these
     *         two locations
     */
    public String generateShortestPathResponseHTML(String start, String end) {
        // Get the list of paths and times 
        List<String> path = backend.findLocationsOnShortestPath(start, end);
        List<Double> times = backend.findTimesOnShortestPath(start, end);
        
        // No path between start and end location
        if (path.isEmpty() || times.isEmpty()) {
            return "<p>No path found from " + start + " to " + end + ".</p>";
        }

        StringBuilder html = new StringBuilder();
        // Find path between start and end location
        html.append("<p>Shortest path from " + start + " to " + end + ":</p>");
        
        // Create ordered list of locations
        html.append("<ol>");
        for (String location : path) {
            html.append("<li>" + location + "</li>");
        }
        html.append("</ol>");

        // Calculate total time
        double totalTime = 0;
        for (Double time : times) {
            totalTime += time;
        }
        // Total travel time along this path
        html.append("<p>Total travel time is " + totalTime + " seconds</p>");
        return html.toString();
    }

    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page.  This HTML output should include:
     * - a text input field with the id="from", for the start location
     * - a button labelled "Ten Closest Destinations" to submit this request
     * Ensure that this text field is clearly labelled, so that the user
     * can understand how to use it.
     * @return an HTML string that contains input controls that the user can
     *         make use of to request a ten closest destinations calculation
     */  
    @Override
    public String generateTenClosestDestinationsPromptHTML() {
        StringBuilder html = new StringBuilder();
        html.append("<label for='from'>Start Location:</label>");
        // A text input field with the id="from", for the start location
        html.append("<input type='text' id='from'>");
        // A button labelled "Ten Closest Destinations"
        html.append("<button>Ten Closest Destinations</button>");
        return html.toString();
    }

    /**
     * Returns an HTML fragment that can be embedded within the body of a
     * larger html page.  This HTML output should include:
     * - a paragraph (p) that describes the start location that travel time to
     *        the closest destinations are being measured from
     * - an unordered list (ul) of the ten locations that are closest to start
     * Or if no such destinations can be found, the HTML returned should 
     * instead indicate the kind of problem encountered.
     * @param start is the starting location to find close destinations from
     * @return an HTML string that describes the closest destinations from the
     *         specified start location.
     */  
    @Override
    public String generateTenClosestDestinationsResponseHTML(String start) {
        // Using try/catch to handle the case where there are no destinations
        try {
            List<String> destinations = backend.getTenClosestDestinations(start);
            
            StringBuilder html = new StringBuilder();
            html.append("<p>Ten closest destinations from " + start + ":</p>");
            
            // Creates unordered list for locations that are closest to start
            html.append("<ul>");
            for (String destination : destinations) {
                html.append("<li>" + destination + "</li>");
            }
            html.append("</ul>");
        
            return html.toString();

        } catch (NoSuchElementException e) {
            // If no such destinations can be found
            return "<p>Error: No such destinations can be found.</p>";
        }
    }
}
