package catering.businesslogic.holiday;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import catering.businesslogic.staff.Staff;
import catering.businesslogic.staff.ValueCategory;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;

public class RequestHoliday {

    private int id;
    private HolidayStatus status;
    private Date startDate;
    private Date endDate;
    private Staff appliant;

    public HolidayStatus getStatus() {
        if(status!=null)
            return status;
        else return null;
    }

    public RequestHoliday(){

    }

    public RequestHoliday(HolidayStatus status, Date startDate, Date endDate, Staff appliant) {
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.appliant = appliant;
    }

    public RequestHoliday(HolidayStatus status){
        this.status=status;
    }

    public Staff getAppliant() {
        return appliant;
    }

    public void setAppliant(Staff s){
        this.appliant=s;
    }

    public void setId(int id){
        this.id=id;
    }

    public int getId(){
        return id;
    }

    public int getCalculateDaysRequired() {
        long diffInMillies = endDate.getTime() - startDate.getTime();
        return (int) (diffInMillies / (1000 * 60 * 60 * 24)) + 1; // +1 to include the end date
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date d){
        this.startDate=d;
    }

    public void setEndDate(Date d){
        this.endDate=d;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setStatus(HolidayStatus status) {
        this.status = status;
    }

    public static void saveRequestHoliday(RequestHoliday r){
        String updateRequest = "INSERT INTO RequestsHolidays (status,start_date,end_date,appliant_id) VALUES (?,?,?,?)";
        PersistenceManager.executeUpdate(updateRequest,r.getStatus(),r.getStartDate(),r.getEndDate(),r.getAppliant().getId());
        r.id = PersistenceManager.getLastId();
    }

    public static void updateRequestHoliday(RequestHoliday request){
        String updateRequest = "UPDATE RequestsHolidays SET status = ? WHERE id = ?";
        PersistenceManager.executeUpdate(updateRequest, request.status.name(),request.id);
    }

    public static RequestHoliday loadById(int id){
        String query = "SELECT id,status,start_date,end_date FROM RequestsHolidays WHERE id = ?";
        return loadRequestHolidayByQuery(query, id);
    }

    public static RequestHoliday loadRequestHolidayByQuery(String query, Object param){
        final RequestHoliday[] requestHolidayHolder = new RequestHoliday[1];
        final boolean[] requestHolidayFound = new boolean[1];

        PersistenceManager.executeQuery(query, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                requestHolidayFound[0] = true;

                RequestHoliday s = new RequestHoliday();
                s.id = rs.getInt("id");
                
                String startDateString = rs.getString("start_date");
                String endDateString = rs.getString("end_date");
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date startD = null;
                Date endD = null;
                try{
                    startD = sdf.parse(startDateString);
                    endD = sdf.parse(endDateString);
                } catch (Exception e) {
                    // Handle parsing exception
                    System.err.println("Error parsing date: " + e.getMessage());
                }
                s.startDate = startD;
                s.endDate = endD;

                requestHolidayHolder[0] = s;
            }
        }, param);

        if (!requestHolidayFound[0]) {
            return null;
        }

        RequestHoliday requestHoliday = requestHolidayHolder[0];
        return requestHoliday;
    }
}
