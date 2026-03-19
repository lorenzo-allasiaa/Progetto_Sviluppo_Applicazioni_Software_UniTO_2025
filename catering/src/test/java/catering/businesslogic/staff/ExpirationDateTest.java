package catering.businesslogic.staff;

import static org.junit.jupiter.api.Assertions.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Logger;

import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.event.Event;
import catering.businesslogic.event.EventCard;
import catering.businesslogic.event.Service;
import catering.businesslogic.kitchen.SummarySheetTest;
import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;
import catering.util.LogManager;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;

@TestMethodOrder(OrderAnnotation.class)
public class ExpirationDateTest {
    private static final Logger LOGGER = LogManager.getLogger(SummarySheetTest.class);

    private static CatERing app;
    private static User organizer;
    private static Event testEvent;
    private static EventCard testEventCard;
    private static StaffList testStaffList;
    private static Staff testStaff;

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
    public void testDefineResponseDeadline() {
        try {

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date deadline = sdf.parse("2027-09-25"); 

            ExpirationDate result = app.getStaffManager().defineResponseDeadline(deadline, testStaff);

            int resultId = result.getId();
            assertTrue(resultId > 0, "The ID of the created ExpirationDate should be greater than 0");
            assertNotNull(result);
            assertEquals(deadline, result.getDate());
            assertEquals(testStaff, result.getStaff());

            ExpirationDate loadedExpirationDate = ExpirationDate.loadById(resultId);
            
            assertNotNull(loadedExpirationDate, "ExpirationDate loaded should not be null");
            assertEquals(resultId, loadedExpirationDate.getId(), "Loaded ExpirationDate ID should match the created one");
            assertEquals(deadline, loadedExpirationDate.getDate(), "Loaded ExpirationDate date should match the created one");

        } catch (Exception e) {
            fail("Eccezione inattesa: " + e.getMessage());
        }
    }

    @Test
    @Order(2)
    public void testModifyResponseDeadline() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date deadline = sdf.parse("2027-09-25"); 

            ExpirationDate result = app.getStaffManager().defineResponseDeadline(deadline, testStaff);

            Date newDeadline = sdf.parse("2027-06-10");
            ExpirationDate loadedExpirationDate = ExpirationDate.loadById(result.getId());
            assertEquals(deadline, loadedExpirationDate.getDate());
            assertEquals(loadedExpirationDate.getId(),result.getId());

            app.getStaffManager().modifyResponseDeadline(loadedExpirationDate, newDeadline);

            assertEquals(newDeadline, loadedExpirationDate.getDate());
            assertEquals(loadedExpirationDate.getId(),result.getId());
            
        }catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    @Order(3)
    public void testDeleteResponseDeadline() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date deadline = sdf.parse("2027-09-25"); 

            ExpirationDate result = app.getStaffManager().defineResponseDeadline(deadline, testStaff);

            ExpirationDate loadedExpirationDate = ExpirationDate.loadById(result.getId());
            assertNotNull(loadedExpirationDate, "ExpirationDate should be loaded before deletion");

            loadedExpirationDate.setEvent(testEvent);
            loadedExpirationDate.setStaff(testStaff);
            testStaff.addExpirationDate(loadedExpirationDate);

            app.getStaffManager().deleteResponseDeadline(loadedExpirationDate);

            ExpirationDate deletedExpirationDate = ExpirationDate.loadById(loadedExpirationDate.getId());
            assertNull(deletedExpirationDate, "ExpirationDate should be null after deletion");

        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @AfterEach
    void resetDatabase() {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app = CatERing.getInstance();
    }

}
