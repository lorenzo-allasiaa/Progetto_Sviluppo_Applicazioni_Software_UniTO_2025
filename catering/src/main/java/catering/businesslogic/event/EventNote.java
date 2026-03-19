package catering.businesslogic.event;

import java.util.ArrayList;

import catering.businesslogic.staff.Staff;
import catering.persistence.PersistenceManager;

public class EventNote {
    
    private int id;
    private String necessity;
    private String bestStaff;

    public EventNote(int id, String necessity, String bestStaff) {
        this.id = id;
        this.necessity = necessity;
        this.bestStaff = bestStaff;
    }

    public int getId() {
        return id;
    }

    public static void create(EventNote note, int eventId) {
        String noteInsert = "INSERT INTO EventNotes (id_event,necessity,best_staff) VALUES (?, ?, ?)";
        PersistenceManager.executeUpdate(noteInsert, eventId, note.necessity, note.bestStaff);
        note.id = PersistenceManager.getLastId();
    }
    
}
