package catering.businesslogic.holiday;

import org.junit.jupiter.api.TestMethodOrder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Logger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.event.Event;
import catering.businesslogic.event.EventCard;
import catering.businesslogic.kitchen.SummarySheetTest;
import catering.businesslogic.staff.Staff;
import catering.businesslogic.staff.StaffList;
import catering.businesslogic.staff.ValueCategory;
import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;
import catering.util.LogManager;

@TestMethodOrder(OrderAnnotation.class)
public class HolidayTest {

    private static final Logger LOGGER = LogManager.getLogger(SummarySheetTest.class);
    private static CatERing app;
    private static User organizer;
    private static StaffList testStaffList;
    private static Staff testStaff;
    private static Event testEvent;
    private static EventCard testEventCard;
    private static RequestHoliday testRequestHoliday;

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
            Date endDate = sdf.parse("2027-13-01");
            testEventCard.setStartDate(startDate);
            testEventCard.setEndDate(endDate);
            testEventCard.setId(5);
        } catch (Exception e) {
            LOGGER.severe("Error parsing date: " + e.getMessage());
        }

        testEvent.setCard(testEventCard);

        testStaff = new Staff("Luca Argento", "Via nino bixio", "46363465", "AGRSVI7", ValueCategory.PERMANENTE);
        testStaff.setId(6);
        testStaff.setMaturedDays(30);
        testStaffList = new StaffList();
        testStaffList.addStaff(testStaff);
        testStaffList.setId(2); // Assuming the ID is set manually for testing purposes
        testEvent.setStaffList(testStaffList);
        testEvent.setId(5);

        testRequestHoliday = new RequestHoliday(null);
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date startDate = sdf.parse("2027-10-01");
            Date endDate = sdf.parse("2027-16-01");
            testRequestHoliday.setStartDate(startDate);
            testRequestHoliday.setEndDate(endDate);
            testRequestHoliday.setId(2);
            testRequestHoliday.setAppliant(testStaff);
        } catch (Exception e) {
            LOGGER.severe("Error parsing date: " + e.getMessage());
        }

        app.getEventManager().addEvent(testEvent);

        app.getHolidayManager().setStaffList(testStaffList);
        app.getStaffManager().setCurrentStaffList(testStaffList);
        app.getHolidayManager().setCurrentHoliday(testRequestHoliday);
    }

    @Test
    @Order(1)
    public void testAcceptHoliday(){
        try{
            assertNull(testRequestHoliday.getStatus());
            assertEquals(testStaff.getDaysMatured(),30);
            assertFalse(testRequestHoliday.getAppliant().hasStatusForEvent(testEvent));

            RequestHoliday.saveRequestHoliday(testRequestHoliday);
            RequestHoliday rh = RequestHoliday.loadById(testRequestHoliday.getId());
            assertEquals(rh.getId(),testRequestHoliday.getId());
            assertNull(rh.getStatus());

            app.getHolidayManager().acceptHoliday();
            
            assertNotEquals(testRequestHoliday.getCalculateDaysRequired(),30);
            assertEquals(testRequestHoliday.getStatus(),HolidayStatus.VALIDATE);
            assertTrue(testRequestHoliday.getAppliant().hasStatusForEvent(testEvent));
            assertEquals(testRequestHoliday.getAppliant().getId(),testStaff.getId());

            RequestHoliday rh2 = RequestHoliday.loadById(testRequestHoliday.getId());
            assertEquals(rh2.getId(), rh.getId());
            assertEquals(rh2.getAppliant().getId(), testRequestHoliday.getAppliant().getId());
            assertEquals(rh2.getStatus(),HolidayStatus.VALIDATE);
            assertEquals(rh2.getCalculateDaysRequired(), 23);

        } catch (UseCaseLogicException e) {
            LOGGER.severe("Error modifying status staff: " + e.getMessage());
        }
    }

    @Test
    @Order(2)
    public void testRejectHoliday(){
        try{
            assertNull(testRequestHoliday.getStatus());
            assertEquals(testStaff.getDaysMatured(),30);
            assertFalse(testRequestHoliday.getAppliant().hasStatusForEvent(testEvent));

            RequestHoliday.saveRequestHoliday(testRequestHoliday);
            RequestHoliday rh = RequestHoliday.loadById(testRequestHoliday.getId());
            assertEquals(rh.getId(),testRequestHoliday.getId());
            assertNull(rh.getStatus());

            app.getHolidayManager().rejectHoliday();

            assertEquals(testRequestHoliday.getCalculateDaysRequired(),30);
            assertEquals(testRequestHoliday.getStatus(),HolidayStatus.INVALIDATE);
            assertFalse(testRequestHoliday.getAppliant().hasStatusForEvent(testEvent));
            assertEquals(testRequestHoliday.getAppliant().getId(),testStaff.getId());

            RequestHoliday rh2 = RequestHoliday.loadById(testRequestHoliday.getId());
            assertEquals(rh2.getId(), rh.getId());
            assertEquals(rh2.getAppliant().getId(), testRequestHoliday.getAppliant().getId());
            assertEquals(rh2.getStatus(),HolidayStatus.INVALIDATE);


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
