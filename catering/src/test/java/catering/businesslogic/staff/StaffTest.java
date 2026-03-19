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
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.TestMethodOrder;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.event.Event;
import catering.businesslogic.event.EventCard;
import catering.businesslogic.kitchen.SummarySheetTest;
import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;
import catering.util.LogManager;

@TestMethodOrder(OrderAnnotation.class)
public class StaffTest {
    private static final Logger LOGGER = LogManager.getLogger(SummarySheetTest.class);
    private static CatERing app;
    private static User organizer;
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

        testStaff = new Staff("Luca Argento", "Via nino bixio", "46363465", "AGRSVI7", ValueCategory.PERMANENTE);
        testStaff.setId(6);
        testStaffList = new StaffList();
        testStaffList.addStaff(testStaff);
        testStaffList.setId(2); // Assuming the ID is set manually for testing purposes

        app.getStaffManager().setCurrentStaffList(testStaffList);
    }

    @Test
    @Order(1)
    public void testModifyStaffData(){
        try {
            Staff.saveNewStaff(testStaff, testStaffList.getId());
            Staff loadedStaff = Staff.loadById(testStaff.getId());
            assertEquals(loadedStaff.getId(), testStaff.getId());
            assertTrue(testStaffList.isContainStaff(testStaff));
            assertEquals(loadedStaff.getName(),testStaff.getName());
            assertEquals(loadedStaff.getContact(),testStaff.getContact());

            app.getStaffManager().modifyStaffData(loadedStaff, null, "111111", "Via montenapoleone", null);
            assertEquals(loadedStaff.getId(), testStaff.getId());
            assertTrue(testStaffList.isContainStaff(testStaff));
            assertNotEquals(loadedStaff.getName(),testStaff.getName());
            assertNotEquals(loadedStaff.getContact(),testStaff.getContact());
            assertEquals(loadedStaff.getName(), testStaff.getName());

            Staff st = Staff.loadById(testStaff.getId());
            assertEquals(loadedStaff.getId(), st.getId());
            assertEquals(loadedStaff.getContact(),st.getContact());

        } catch (UseCaseLogicException e) {
            LOGGER.severe("Error: " + e.getMessage());
        }
    }

    @Test
    @Order(2)
    public void testDeleteStaff(){
        try {
            Staff.saveNewStaff(testStaff, testStaffList.getId());
            Staff loadedStaff = Staff.loadById(testStaff.getId());

            assertEquals(loadedStaff.getId(), testStaff.getId());
            assertTrue(testStaffList.isContainStaff(testStaff));

            app.getStaffManager().deleteStaff(testStaff);
            assertFalse(testStaffList.isContainStaff(testStaff));
            Staff afterLoadedStaff = Staff.loadById(testStaff.getId());
            assertNull(afterLoadedStaff);

        } catch (UseCaseLogicException e) {
            LOGGER.severe("Error: " + e.getMessage());
        }
    }

    @AfterEach
    void resetDatabase() {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app = CatERing.getInstance();
    }
}
