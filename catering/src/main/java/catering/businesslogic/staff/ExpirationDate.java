package catering.businesslogic.staff;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import catering.businesslogic.event.Event;
import catering.businesslogic.holiday.RequestHoliday;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;

public class ExpirationDate {
    
    private int id;
    private Date date;
    private Event event;
    private Staff staff;

    public ExpirationDate() {
        // Default constructor
    }

    public ExpirationDate(Date date, Event event, Staff staff) {
        this.date = date;
        this.event = event;
        this.staff = staff;
    }

    public Date getDate() {
        return date;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public Staff getStaff(){
        return this.staff;
    }

    public static void create(int staff_id,ExpirationDate ex){
        String expirationDateInsert = "INSERT INTO ExpirationDates (id_event, date, id_staff) VALUES (?, ?, ?)";

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = sdf.format(ex.getDate());
        PersistenceManager.executeUpdate(expirationDateInsert, ex.getEvent().getId(), formattedDate, staff_id);
        ex.id = PersistenceManager.getLastId();
    }

    public static void saveExpirationDateData(ExpirationDate ex){
        String exUpdate = "UPDATE ExpirationDates SET date = ? WHERE id = ?";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = sdf.format(ex.getDate());
        PersistenceManager.executeUpdate(exUpdate, formattedDate, ex.id);
    }

    public static void delete(ExpirationDate ex){
        PersistenceManager.executeUpdate("DELETE FROM ExpirationDates WHERE id = ?", ex.id);
    }

    public int getId() {
        return id;
    }

    public static ExpirationDate loadById(int id){
        String query = "SELECT id, date FROM ExpirationDates WHERE id = ?";
        return loadExpirationDateByQuery(query, id);
    }

    private static ExpirationDate loadExpirationDateByQuery(String query, Object param) {
        final ExpirationDate[] expirationDateHolder = new ExpirationDate[1];
        final boolean[] expirationDateFound = new boolean[1];

        PersistenceManager.executeQuery(query, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                expirationDateFound[0] = true;

                ExpirationDate s = new ExpirationDate();
                s.id = rs.getInt("id");

                String dateString = rs.getString("date");
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date date = null;
                try{
                    date = sdf.parse(dateString);
                } catch (Exception e) {
                    // Handle parsing exception
                    System.err.println("Error parsing date: " + e.getMessage());
                }
                s.date = date;
                expirationDateHolder[0] = s;
            }
        }, param);

        if (!expirationDateFound[0]) {
            return null;
        }

        ExpirationDate expirationDate = expirationDateHolder[0];
        return expirationDate;
    }
    
}
