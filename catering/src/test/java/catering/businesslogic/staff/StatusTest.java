package catering.businesslogic.staff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Logger;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.event.Event;
import catering.businesslogic.event.EventCard;
import catering.businesslogic.kitchen.SummarySheetTest;
import catering.businesslogic.staff.Status;
import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;
import catering.util.LogManager;

@TestMethodOrder(OrderAnnotation.class)
public class StatusTest {

    private static final Logger LOGGER = LogManager.getLogger(SummarySheetTest.class);
    private static CatERing app;
    private static User organizer;
    private static Event testEvent;
    private static EventCard testEventCard;
    private static StaffList testStaffList;
    private static Staff testStaff;
    private static Status testStatus;

    @BeforeAll
    static void init() {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app = CatERing.getInstance();
    }

    @BeforeEach
    void setup() {
        try {

            organizer = User.load("Antonio");
            assertNotNull(organizer, "organizer user should be loaded");
            assertTrue(organizer.isOrganizer(), "User should have organizer role");
            app.getUserManager().fakeLogin(organizer.getUserName());
            assertEquals(organizer, app.getUserManager().getCurrentUser(), "Current user should be the organizer");

        } catch (UseCaseLogicException e) {
            LOGGER.severe(e.getMessage());
        }

        testEvent = new Event();
        testEvent.setName("Festa compleanno 18 anni");
        testEvent.setChef(organizer);
        testEventCard = new EventCard();

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date startDate = sdf.parse("2027-10-01");
            Date endDate = sdf.parse("2027-10-01");
            testEventCard.setStartDate(startDate);
            testEventCard.setEndDate(endDate);
            testEventCard.setId(5);
        } catch (Exception e) {
            LOGGER.severe("Error parsing date: " + e.getMessage());
        }

        testEvent.setCard(testEventCard);
        testStaff = new Staff("Luca Argento", "Via nino bixio", "46363465", "AGRSVI7", ValueCategory.PERMANENTE);
        testStaff.setId(6);
        testStaffList = new StaffList();
        testStaffList.addStaff(testStaff);
        testStaffList.setId(2); // Assuming the ID is set manually for testing purposes
        testEvent.setStaffList(testStaffList);
        testEvent.setId(5);

        app.getEventManager().setCurrentEvent(testEvent);
        app.getStaffManager().setCurrentStaffList(testStaffList);
    }

    @Test
    @Order(1)
    public void testMakeStatusAvailable() {
        try {
            assertNull(testStaff.getStatusForEvent(testEvent),
                    "Staff should not have a status for the event before making it available");
            Status result = app.getStaffManager().makeStatusAvailable(testStaff);
            assertNotNull(result);
            int resultId = result.getId();
            assertTrue(resultId > 0, "Status ID should be greater than 0 after creation");
            assertEquals(result.getEvent().getId(), testEvent.getId(),
                    "Status event ID should match the test event ID");
            assertNotNull(testStaff.getStatusForEvent(testEvent),
                    "Staff should have a status for the event after making it available");
            assertEquals(result.getValue(), ValueStatus.AVAILABLE,
                    "Status value should be AVAILABLE after making it available");

            Status loadedStatus = Status.loadById(resultId);
            assertNotNull(loadedStatus);
            assertEquals(resultId, loadedStatus.getId(), "Loaded status ID should match the created status ID");
            assertEquals(result.getValue(), loadedStatus.getValue(), "Loaded status value should be AVAILABLE");

        } catch (UseCaseLogicException e) {
            LOGGER.severe("Error making status available: " + e.getMessage());
        }
    }

    @Test
    @Order(2)
    public void testMakeStatusUnavailable() {
        try {
            Status st = app.getStaffManager().makeStatusAvailable(testStaff);
            Status startStatus = Status.loadById(st.getId());
            assertNotNull(startStatus, "Start status should not be null");
            startStatus.setEvent(testEvent);
            testStaff.addStatus(startStatus);

            assertNotNull(testStaff.getStatusForEvent(testEvent));
            assertEquals(startStatus.getId(), testStaff.getStatusForEvent(testEvent).getId(),
                    "Staff should have the start status for the event");
            assertEquals(ValueStatus.AVAILABLE, startStatus.getValue());

            Status result = app.getStaffManager().makeStatusUnavailable(testStaff);
            assertNotNull(result, "Result should not be null after making status unavailable");
            int resultId = result.getId();
            assertEquals(resultId, startStatus.getId(), "Result ID should match the start status ID");
            assertEquals(result.getEvent().getId(), testEvent.getId(),
                    "Status event ID should match the test event ID");
            assertNotNull(testStaff.getStatusForEvent(testEvent));
            assertEquals(result.getValue(), ValueStatus.UNAVAILABLE,
                    "Status value should be UNAVAILABLE after making it unavailable");

        } catch (UseCaseLogicException e) {
            LOGGER.severe("Error making status unavailable: " + e.getMessage());
        }
    }

    @Test
    @Order(3)
    public void testModifyStatusStaff() {
        try {
            assertFalse(testStaff.hasStatusForEvent(testEvent));
            Status startStatus = app.getStaffManager().makeStatusAvailable(testStaff);
            Status st = Status.loadById(startStatus.getId());
            assertEquals(startStatus.getId(), st.getId());
            assertTrue(testStaff.hasStatusForEvent(testEvent));
            assertEquals(startStatus.getValue(), ValueStatus.AVAILABLE);
            app.getStaffManager().modifyStatusStaff(testStaff, null);
            assertFalse(testStaff.hasStatusForEvent(testEvent));
            Status st2 = Status.loadById(startStatus.getId());
            assertNull(st2);

        } catch (UseCaseLogicException e) {
            LOGGER.severe("Error modifying status staff: " + e.getMessage());
        }
    }

    @AfterEach
    void resetDatabase() {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app = CatERing.getInstance();
    }
}
