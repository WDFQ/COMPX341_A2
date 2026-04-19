import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.*;

public class TestSmartGraph {
    private Graph graph;
    private ByteArrayOutputStream outputStream;

    @BeforeEach
    void setUp() {
        graph = new Graph();
        outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));
    }

    /**
     * tests if community menu displays when user selects '1'
     * Assumption: a function is used to decide and show UI menus
     */
    @Test
    @DisplayName("test community user input")
    public void testCommunityUserInput(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        String userInput = "1";
        // act
        System.setIn(new ByteArrayInputStream(userInput.getBytes()));
        app.showMenu();
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("Welcome, Community User!"));
    }

    /**
     * tests if Encost login menu displays when user selects '2'
     * Assumption: a function is used to decide and show UI menus
     */
    @Test
    @DisplayName("test Encost user input")
    public void testEncostUserInput(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        String userInput = "2";
        // act
        System.setIn(new ByteArrayInputStream(userInput.getBytes()));
        app.showMenu();
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("Welcome, Encost User!"));
    }

    /**
     * tests if error shows when user selects invalid option
     * Assumption: SDS no mention of invalid user input message, assume 'Invalid input'
     */
    @Test
    @DisplayName("test invalid user input")
    public void testInvalidUserInput(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        String userInput = "3";
        // act
        System.setIn(new ByteArrayInputStream(userInput.getBytes()));
        app.showMenu();
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("Invalid input"));
    }

    // 3.2 USER AUTHENTICATION LOGIN 

    /**
     * tests if correct credentials update user type to encost-verified
     * and displays feature options menu
     * Assumption: authenticateLogin() handles credential checking and user type update.
     * Assumption: correct credentials are "admin" and "password" as placeholders
     * since actual credentials are not specified in SRS/SDS.
     * Assumption: this could be changed to integration test due to dependency
     * on user being in "encost-unverified" state before login can occur.
     */
    @Test
    @DisplayName("test correct login credentials")
    public void testCorrectLogin(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        app.getUser().setType("encost-unverified");
        String userInput = "admin\npassword\n";
        // act
        System.setIn(new ByteArrayInputStream(userInput.getBytes()));
        app.authenticateLogin();
        // assert
        String output = outputStream.toString();
        assertEquals("encost-verified", app.getUser().getType());
        assertTrue(output.contains("Load a custom dataset"));
        assertTrue(output.contains("Visualise Graph"));
        assertTrue(output.contains("View Summary Statistics"));
    }

    /**
     * tests if incorrect password shows error and re-prompts
     */
    @Test
    @DisplayName("test incorrect password")
    public void testIncorrectPassword(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        app.getUser().setType("encost-unverified");
        String userInput = "admin\nwrongpassword\n";
        // act
        System.setIn(new ByteArrayInputStream(userInput.getBytes()));
        app.authenticateLogin();
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("Incorrect Username or Password"));
    }

    /**
     * tests if unrecognised username shows error and re-prompts
     */
    @Test
    @DisplayName("test incorrect username")
    public void testIncorrectUsername(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        app.getUser().setType("encost-unverified");
        String userInput = "unknownuser\nanypassword\n";
        // act
        System.setIn(new ByteArrayInputStream(userInput.getBytes()));
        app.authenticateLogin();
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("Incorrect Username or Password"));
    }

    /**
     * tests if empty credentials shows error
     */
    @Test
    @DisplayName("test empty credentials")
    public void testEmptyCredentials(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        app.getUser().setType("encost-unverified");
        String userInput = "\n\n";
        // act
        System.setIn(new ByteArrayInputStream(userInput.getBytes()));
        app.authenticateLogin();
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("Incorrect Username or Password"));
    }

    /**
     * tests if ninth failed attempt shows 1 attempt remaining
     * Assumption: this could be changed to integration test due to dependency on repeated calls to authenticateLogin()
     */
    @Test
    @DisplayName("test ninth failed attempt boundary")
    public void testNinthFailedAttempt(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        app.getUser().setType("encost-unverified");
        // act - simulate 9 wrong attempts
        for (int i = 0; i < 9; i++) {
            System.setIn(new ByteArrayInputStream("wrong\nwrong\n".getBytes()));
            app.authenticateLogin();
        }
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("1 tries remaining"));
    }

    /**
     * tests if tenth failed attempt triggers lockout/timeout
     * Assumption: SDS section 2.4 states lockout after 10 attempts.
     * Assumption: lockout message not specified in SDS/SRS, assume "locked out"
     */
    @Test
    @DisplayName("test tenth failed attempt lockout")
    public void testTenthFailedAttemptLockout(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        app.getUser().setType("encost-unverified");
        // act - simulate 10 wrong attempts
        for (int i = 0; i < 10; i++) {
            System.setIn(new ByteArrayInputStream("wrong\nwrong\n".getBytes()));
            app.authenticateLogin();
        }
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("locked out"));
    }

    /**
     * tests if password is compared in encrypted form
     * Assumption: SRS 5.2.1.d states passwords must be encrypted before comparison.
     * Assumption: authenticateLogin() never compares plain text passwords.
     * Assumption: a helper method isEncrypted() exists to verify this, 
     * since there is no direct way to test encryption without exposing internals.
     */
    @Test
    @DisplayName("test password encryption check")
    public void testPasswordEncryption(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        String plainPassword = "password";
        // act
        String storedPassword = app.getEncryptedPassword("admin");
        // assert
        assertNotEquals(plainPassword, storedPassword);
    }

    // ===================== 3.3 FEATURE OPTIONS =====================

    /**
     * tests if community user only sees visualise graph option
     * Assumption: showFeatureMenu() displays options based on user type.
     * Assumption: could be changed to integration test due to dependency
     * on user type being set correctly by showMenu()
     */
    @Test
    @DisplayName("test community user feature menu")
    public void testCommunityUserFeatureMenu(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        app.getUser().setType("community");
        // act
        app.showFeatureMenu();
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("Visualise Graph"));
        assertFalse(output.contains("Load a custom dataset"));
        assertFalse(output.contains("View Summary Statistics"));
    }

    /**
     * tests if encost user sees all three feature options
     * Assumption: showFeatureMenu() displays options based on user type.
     * Assumption: could be changed to integration test due to dependency
     * on user being encost-verified
     */
    @Test
    @DisplayName("test encost user feature menu")
    public void testEncostUserFeatureMenu(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        app.getUser().setType("encost-verified");
        // act
        app.showFeatureMenu();
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("Load a custom dataset"));
        assertTrue(output.contains("Visualise Graph"));
        assertTrue(output.contains("View Summary Statistics"));
    }

    /**
     * tests if community user selecting invalid option shows error
     * Assumption: neither SRS nor SDS explicitly specifies invalid menu selection
     * behaviour — assumed to show "Invalid input" and re-prompt, consistent with 3.1
     */
    @Test
    @DisplayName("test community user invalid menu selection")
    public void testCommunityUserInvalidSelection(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        app.getUser().setType("community");
        String userInput = "5";
        // act
        System.setIn(new ByteArrayInputStream(userInput.getBytes()));
        app.showFeatureMenu();
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("Invalid input"));
    }

    /**
     * tests if encost user selecting invalid option shows error
     * Assumption: same as above
     */
    @Test
    @DisplayName("test encost user invalid menu selection")
    public void testEncostUserInvalidSelection(){
        // assign
        EncostSmartGraphProject app = new EncostSmartGraphProject();
        app.getUser().setType("encost-verified");
        String userInput = "9";
        // act
        System.setIn(new ByteArrayInputStream(userInput.getBytes()));
        app.showFeatureMenu();
        // assert
        String output = outputStream.toString();
        assertTrue(output.contains("Invalid input"));
    }

    // ===================== 3.4 LOADING ENCOST SMART HOMES DATASET =====================

    /**
     * tests if default dataset filepath exists on startup
     * Assumption: EncostData class handles dataset loading per SDS class diagram.
     * Assumption: default filepath is known to the application per SRS REQ-2 (4.4)
     * Assumption: a method getDataPath() exists per SDS class diagram
     */
    @Test
    @DisplayName("test default dataset filepath exists")
    public void testDefaultFilepathExists(){
        // assign
        EncostData data = new EncostData();
        // act
        File path = data.getDataPath();
        // assert
        assertNotNull(path);
        assertTrue(path.exists());
    }

    /**
     * tests if dataset can be loaded and processed line by line
     * Assumption: processData() reads and processes each line per SRS REQ-3 (4.4)
     * Assumption: a valid line has 8 fields per the dataset table in SRS section 4.4
     * Assumption: no crashes means no exceptions are thrown
     */
    @Test
    @DisplayName("test dataset loads without errors")
    public void testDatasetLoadsWithoutErrors(){
        // assign
        EncostData data = new EncostData();
        // act & assert
        assertDoesNotThrow(() -> data.processData(data.getDataPath()));
    }

    // ===================== 3.5 CATEGORISING SMART HOME DEVICES =====================

    /**
     * tests if a device object stores all required fields
     * Assumption: Device object stores all 8 fields per SRS section 4.4 dataset table:
     * Device ID, Date Connected, Device Name, Device Type,
     * Household ID, Router Connection, Sends, Receives
     * Assumption: Device class has getters for all fields
     */
    @Test
    @DisplayName("test device object stores all fields")
    public void testDeviceObjectStoresAllFields(){
        // assign
        Device device = new Device(
            "EWR1234",       // Device ID
            "01/04/22",      // Date Connected
            "Encost Router 360", // Device Name
            "Router",        // Device Type
            "WKO1234",       // Household ID
            "-",             // Router Connection
            true,            // Sends
            true             // Receives
        );
        // assert
        assertEquals("EWR1234", device.getDeviceID());
        assertEquals("01/04/22", device.getDateConnected());
        assertEquals("Encost Router 360", device.getDeviceName());
        assertEquals("Router", device.getDeviceType());
        assertEquals("WKO1234", device.getHouseholdID());
        assertEquals("-", device.getRouterConnection());
        assertTrue(device.getSends());
        assertTrue(device.getReceives());
    }

    // ===================== 3.6 BUILDING A GRAPH DATA TYPE =====================

    /**
     * tests if a device object is stored as a node in the graph
     * Assumption: graph.addNode() adds a device object as a node per SRS REQ-1 (4.7)
     * Assumption: graph.containsNode() exists to verify node was added
     */
    @Test
    @DisplayName("test device object stored as node")
    public void testDeviceStoredAsNode(){
        // assign
        Device device = new Device(
            "EWR1234", "01/04/22", "Encost Router 360",
            "Router", "WKO1234", "-", true, true
        );
        // act
        graph.addNode(device);
        // assert
        assertTrue(graph.containsNode(device));
    }

    /**
     * tests if connected device objects are stored as an edge
     * Assumption: graph.addEdge() connects two nodes per SRS REQ-1 (4.7)
     * Assumption: graph.containsEdge() exists to verify edge was added
     */
    @Test
    @DisplayName("test connected devices stored as edge")
    public void testConnectedDevicesStoredAsEdge(){
        // assign
        Device router = new Device(
            "EWR1234", "01/04/22", "Encost Router 360",
            "Router", "WKO1234", "-", true, true
        );
        Device bulb = new Device(
            "ELB-4567", "01/04/22", "Encost Smart Bulb B22",
            "Light Bulb", "WKO1234", "EWR1234", false, true
        );
        // act
        graph.addNode(router);
        graph.addNode(bulb);
        graph.addEdge(router, bulb);
        // assert
        assertTrue(graph.containsEdge(router, bulb));
    }

    /**
     * tests if all nodes in graph have unique device IDs
     * Assumption: SRS REQ-2 (4.7) states all unique datapoints should be in graph
     * Assumption: uniqueness is determined by Device ID field
     */
    @Test
    @DisplayName("test all nodes have unique IDs")
    public void testAllNodesUniqueIDs(){
        // assign
        Device device1 = new Device(
            "EWR1234", "01/04/22", "Encost Router 360",
            "Router", "WKO1234", "-", true, true
        );
        Device device2 = new Device(
            "ELB-4567", "01/04/22", "Encost Smart Bulb B22",
            "Light Bulb", "WKO1234", "EWR1234", false, true
        );
        // act
        graph.addNode(device1);
        graph.addNode(device2);
        // assert
        assertEquals(2, graph.getNodeCount());
    }

    /**
     * tests if all household IDs in graph match input data
     * Assumption: SRS REQ-3 (4.7) states all households must be represented
     * Assumption: graph.getHouseholdIDs() returns a list of all unique household IDs
     */
    @Test
    @DisplayName("test all households represented in graph")
    public void testAllHouseholdsRepresented(){
        // assign
        Device device1 = new Device(
            "EWR1234", "01/04/22", "Encost Router 360",
            "Router", "WKO1234", "-", true, true
        );
        Device device2 = new Device(
            "ELB-4567", "01/04/22", "Encost Smart Bulb B22",
            "Light Bulb", "AUK5678", "EWR1234", false, true
        );
        // act
        graph.addNode(device1);
        graph.addNode(device2);
        // assert
        assertTrue(graph.getHouseholdIDs().contains("WKO1234"));
        assertTrue(graph.getHouseholdIDs().contains("AUK5678"));
    }
}
