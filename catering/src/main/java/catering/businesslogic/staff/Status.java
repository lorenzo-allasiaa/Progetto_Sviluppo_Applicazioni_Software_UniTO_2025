package catering.businesslogic.staff;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import catering.businesslogic.event.Event;
import catering.businesslogic.menu.Menu;
import catering.businesslogic.menu.MenuItem;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;

public class Status {

    private int id;
    private Event event;
    private ValueStatus value;

    public Status() {
        // Default constructor
    }
    public Status(Event event, ValueStatus value) {
        this.event = event;
        this.value = value;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public void setValue(ValueStatus value) {
        this.value = value;
    }

    public ValueStatus getValue() {
        return value;
    }

    public int getId() {
        return id;
    }


    public static void create(int staff_id, Status status) {
        String statusInsert = "INSERT INTO Statuses (id_event,value,id_staff) VALUES (?, ?, ?)";
        PersistenceManager.executeUpdate(statusInsert, status.getEvent().getId(),status.getValue().name(), staff_id);
        status.id = PersistenceManager.getLastId();
    }

    public static void saveStatusData(Status status){
        String statusUpdate = "UPDATE Statuses SET value = ? WHERE id = ?";
        PersistenceManager.executeUpdate(statusUpdate, status.getValue().name(),status.id);
    }

    public static void delete(Status status){
        String deleteStatus = "DELETE FROM Statuses WHERE id = ?";
        PersistenceManager.executeUpdate(deleteStatus, status.id);
    }

    public static Status loadById(int id){
        String query = "SELECT id, value FROM Statuses WHERE id = ?";
        return loadStatusByQuery(query, id);
    }

    private static Status loadStatusByQuery(String query, Object param){
        final Status[] statusHolder = new Status[1];
        final boolean[] statusFound = new boolean[1];

        PersistenceManager.executeQuery(query, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                statusFound[0] = true;

                Status s = new Status();
                s.id = rs.getInt("id");
                String valueStr = rs.getString("value");
                if (valueStr != null) {
                    s.value = ValueStatus.valueOf(valueStr);
                }

                statusHolder[0] = s;
            }
        }, param);

        if (!statusFound[0]) {
            return null;
        }

        Status status = statusHolder[0];
        return status;
    }
}
