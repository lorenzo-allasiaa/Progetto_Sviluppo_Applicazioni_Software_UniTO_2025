package catering.businesslogic.candidate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Logger;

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
import catering.businesslogic.staff.Staff;
import catering.businesslogic.staff.StaffList;
import catering.businesslogic.staff.ValueCategory;
import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;
import catering.util.LogManager;

@TestMethodOrder(OrderAnnotation.class)
public class CandidateTest {
    private static final Logger LOGGER = LogManager.getLogger(SummarySheetTest.class);
    private static CatERing app;
    private static User organizer;
    private static CandidateSheet testCandidateSheet;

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
            assertEquals(organizer, app.getUserManager().getCurrentUser(), "Current user should be the chef");

        } catch (UseCaseLogicException e) {
            LOGGER.severe(e.getMessage());
        }

        testCandidateSheet = new CandidateSheet();
        testCandidateSheet.setId(2);

        app.getCandidateManager().setCurrentCandidateSheet(testCandidateSheet);
    }

    @Test
    @Order(1)
    public void testInsertNewCandidate() {
        try {
            Candidate result = app.getCandidateManager().insertNewCandidate("Paolo Conte", "2437518263");
            assertNotNull(result);
            int resultId = result.getId();
            assertTrue(resultId > 0);
            assertTrue(testCandidateSheet.isContain(result), "Candidate should be in the candidate sheet");
            assertEquals("Paolo Conte", result.getName(), "Candidate name should match");

            Candidate loadedCandidate = Candidate.loadById(resultId);
            assertNotNull(loadedCandidate, "Loaded candidate should not be null");
            assertEquals(resultId, loadedCandidate.getId(), "Loaded candidate ID should match");
            assertEquals("2437518263", loadedCandidate.getContact(), "Loaded candidate contact should match");

        } catch (UseCaseLogicException e) {
            LOGGER.severe("Error inserting new candidate: " + e.getMessage());
        }
    }

    @Test
    @Order(2)
    public void testChangeDataCandidate(){
        try{
            Candidate result = app.getCandidateManager().insertNewCandidate("Paolo Conte", "2437518263"); //
            Candidate loadedCandidate = Candidate.loadById(result.getId());
            String contact = loadedCandidate.getContact();
            assertEquals("2437518263", contact, "Contact should match before update");
            String newContact = "1111111111";

            app.getCandidateManager().changeDataCandidate(loadedCandidate, null, newContact);
            assertEquals(newContact, loadedCandidate.getContact(), "Contact should match after update");
            assertEquals(3, loadedCandidate.getId(), "Candidate ID should remain the same");
            assertEquals("Paolo Conte", loadedCandidate.getName(), "Candidate name should remain the same");
        } catch (UseCaseLogicException e) {
            LOGGER.severe("Error changing candidate data: " + e.getMessage());
        }
    }

    @Test
    @Order(3)
    public void testDeleteCandidate(){
        try{
            Candidate result = app.getCandidateManager().insertNewCandidate("Paolo Conte", "2437518263"); //
            Candidate loadedCandidate = Candidate.loadById(result.getId());
            assertNotNull(loadedCandidate, "Loaded candidate should not be null");
            int candidateId = loadedCandidate.getId();
            assertTrue(candidateId > 0, "Candidate ID should be valid");
            testCandidateSheet.addCandidate(loadedCandidate);

            app.getCandidateManager().deleteCandidate(loadedCandidate);
            Candidate deletedCandidate = Candidate.loadById(candidateId);
            assertEquals(null, deletedCandidate, "Deleted candidate should not be found");
            assertFalse(testCandidateSheet.isContain(loadedCandidate));

        } catch (UseCaseLogicException e) {
            LOGGER.severe("Error deleting candidate: " + e.getMessage());
        }
    }

    @AfterEach
    void resetDatabase() {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app = CatERing.getInstance();
    }
}
