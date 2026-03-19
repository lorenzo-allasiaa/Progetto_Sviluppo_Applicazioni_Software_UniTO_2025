package catering.businesslogic.event;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;

public class EventCard{
    private int id;
    private Date startDate;
    private Date endDate;
    private boolean difficultLocation;
    private String addressPlace;
    private String typeEvent;
    private boolean finished;

    public EventCard() {
        // Default constructor
    }

    public EventCard(Date startDate, Date endDate, boolean difficultLocation, String addressPlace, String typeEvent, boolean finished) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.difficultLocation = difficultLocation;
        this.addressPlace = addressPlace;
        this.typeEvent = typeEvent;
        this.finished = finished;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getStartDate() {
        return startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public void saveNewEventCard() {
        String query = "INSERT INTO EventCards (date_start,date_end) VALUES (?, ?)";

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String startDateString = sdf.format(this.startDate);
        String endDateString = sdf.format(this.endDate);
        PersistenceManager.executeUpdate(query, startDateString, endDateString);
        id = PersistenceManager.getLastId();
    }

    public static EventCard load(int id){
        String query = "SELECT * FROM EventCards WHERE id = ?";
        return loadEventCardByQuery(query, id);
    }

    private static EventCard loadEventCardByQuery(String query, Object param) {
        final EventCard[] eventCardHolder = new EventCard[1];
        final boolean[] eventCardFound = new boolean[1];

        PersistenceManager.executeQuery(query, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                eventCardFound[0] = true;

                EventCard ev = new EventCard();
                ev.id = rs.getInt("id");
                ev.startDate = rs.getDate("date_start");
                ev.endDate = rs.getDate("date_end");
                ev.difficultLocation = rs.getBoolean("difficult_location");
                ev.addressPlace = rs.getString("address");
                ev.typeEvent = rs.getString("type_event");
                ev.finished = rs.getBoolean("finished");

                eventCardHolder[0] = ev;
            }
        }, param);

        if (!eventCardFound[0]) {
            return null;
        }

        return eventCardHolder[0];
    }
}