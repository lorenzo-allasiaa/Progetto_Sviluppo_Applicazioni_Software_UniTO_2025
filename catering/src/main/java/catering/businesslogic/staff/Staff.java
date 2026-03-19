package catering.businesslogic.staff;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;

import catering.businesslogic.event.Event;
import catering.businesslogic.menu.Section;
import catering.businesslogic.staff.ExpirationDate;
import catering.businesslogic.holiday.RequestHoliday;
import catering.businesslogic.staff.Status;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;

public class Staff {

    private int id;
    private String name;
    private String address;
    private String contact;
    private String taxIdCode;
    private ValueCategory category;
    private int daysMaturedHoliday;
    private ArrayList<Status> availabilityStatus;
    private ArrayList<ExpirationDate> expirationDates;
    private ArrayList<RequestHoliday> requestsHoliday;


    public Staff() {
        this.availabilityStatus = new ArrayList<>();
        this.expirationDates = new ArrayList<>();
        this.requestsHoliday = new ArrayList<>();
    }

    public Staff(String name, String address, String contact, String taxIdCode, ValueCategory category) {
        this.name = name;
        this.address = address;
        this.contact = contact;
        this.taxIdCode = taxIdCode;
        this.category = category;
        this.daysMaturedHoliday = 0; // Default value
        this.availabilityStatus = new ArrayList<Status>();
        this.expirationDates = new ArrayList<ExpirationDate>();
        this.requestsHoliday = new ArrayList<RequestHoliday>();
    }

    public boolean hasStatusForEvent(Event e){
        for (Status status : availabilityStatus) {
            if (status.getEvent().equals(e)) {
                return true;
            }
        }
        return false;
    }


    public Status getStatusForEvent(Event e) {
        for (Status status : availabilityStatus) {
            if (status.getEvent().equals(e)) {
                return status;
            }
        }
        return null;
    }

    public int getDaysMatured(){
        return daysMaturedHoliday;
    }

    public void setId(int id) {
        this.id = id;
    }


    public ExpirationDate addResponseDeadline(Date ex, Event e){
        ExpirationDate expirationDate = new ExpirationDate(ex, e, this);
        expirationDates.add(expirationDate);
        return expirationDate;
    }

    public void addExpirationDate(ExpirationDate ex) {
        expirationDates.add(ex);
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }   

    public void setAddress(String address) {
        this.address = address;
    }

    public void setTaxIdCode(String taxIdCode) {
        this.taxIdCode = taxIdCode;
    }

    public Status makeStatusAvailable(Event e) {
        if(this.hasStatusForEvent(e) == false){
            Status status = new Status (e, ValueStatus.AVAILABLE);
            availabilityStatus.add(status);
            return status;
        }else{
            Status status = this.getStatusForEvent(e);
            status.setValue(ValueStatus.AVAILABLE);
            return status;
        }
    }

    public Status makeStatusUnavailable(Event e) {
        if(this.hasStatusForEvent(e) == false){
            Status status = new Status(e,ValueStatus.UNAVAILABLE);
            availabilityStatus.add(status);
            return status;
        }else{
            Status status = this.getStatusForEvent(e);
            status.setValue(ValueStatus.UNAVAILABLE);
            return status;
        }
    }

    public void modifyStatus(Event e, ValueStatus value){
        if(this.hasStatusForEvent(e) && value != null){
            this.getStatusForEvent(e).setValue(value);
        }
        else if(this.hasStatusForEvent(e) && value == null){
            System.out.println("Before removal: " + availabilityStatus.size());
            Status.delete(this.getStatusForEvent(e));
            this.removeStatus(this.getStatusForEvent(e));
            System.out.println("Before removal: " + availabilityStatus.size());
        }
        else if(!this.hasStatusForEvent(e) && value != null){
            Status status = new Status(e, value);
            availabilityStatus.add(status);
        }
    }

    public void removeExpirationDate(ExpirationDate ex) {
        expirationDates.remove(ex);
    }

    public void removeStatus(Status status){
        if (availabilityStatus.contains(status)) {
            availabilityStatus.remove(status);
        }
    }

    public void reduceHolidayDays(int days){
        this.daysMaturedHoliday = this.daysMaturedHoliday - days;
    }

    public int getId() {
        return id;
    }

    public String getName(){
        return name;
    }

    public String getContact(){
        return contact;
    }

    public void setMaturedDays(int days){
        this.daysMaturedHoliday=days;
    }

    public void addStatus(Status st){
        availabilityStatus.add(st);
    }

    public ArrayList<Status> getStatuses(){
        return availabilityStatus;
    }

    public ArrayList<RequestHoliday> getRequestHolidays(){
        return requestsHoliday;
    }

    public void removeStatusForEvent(Event e){
        Status status = this.getStatusForEvent(e);
        if(status !=null)
            availabilityStatus.remove(status);
    }

    public static void saveNewStaff(Staff staff,int staffListId){
        String staffInsert = "INSERT INTO Staffs (name,address,contact,tax_id_code,category,days_matured_holiday,id_staff_list) VALUES (?,?,?,?,?,?,?)";
        PersistenceManager.executeUpdate(staffInsert,staff.name,staff.address,staff.contact,staff.taxIdCode,staff.category,staff.daysMaturedHoliday,staffListId);
        staff.id = PersistenceManager.getLastId();
    }

    public static void delete(Staff staff){
        String deleteStaff = "DELETE FROM Staffs WHERE id = ?";
        PersistenceManager.executeUpdate(deleteStaff, staff.id);
    }

    public static void saveDataStaff(Staff staff){
        String updateStaff = "UPDATE Staffs SET name = ?, address = ?, contact = ?, tax_id_code = ? WHERE id = ?";
        PersistenceManager.executeUpdate(updateStaff, staff.name, staff.address, staff.contact, staff.taxIdCode, staff.id);
    }

    public static void updateHolidayDays(RequestHoliday r){
        String updateHolidayDays = "UPDATE Staffs SET days_matured_holiday = ? WHERE id = ?";
        PersistenceManager.executeUpdate(updateHolidayDays,r.getAppliant().getDaysMatured(),r.getAppliant().getId());
    }

    public static Staff loadById(int id){
        String query = "SELECT id,name,address,contact,tax_id_code,category,days_matured_holiday FROM Staffs WHERE id = ?";
        return loadStaffByQuery(query, id);
    }

    public static Staff loadStaffByQuery(String query, Object param){
        final Staff[] staffHolder = new Staff[1];
        final boolean[] staffFound = new boolean[1];

        PersistenceManager.executeQuery(query, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                staffFound[0] = true;

                Staff s = new Staff();
                s.id = rs.getInt("id");
                s.name = rs.getString("name");
                s.address = rs.getString("address");
                s.contact = rs.getString("contact");
                s.taxIdCode = rs.getString("tax_id_code");
                String categoryStr = rs.getString("category");
                if (categoryStr != null) {
                    s.category = ValueCategory.valueOf(categoryStr);
                }
                s.daysMaturedHoliday = rs.getInt("days_matured_holiday");
                s.availabilityStatus = new ArrayList<>();
                s.expirationDates = new ArrayList<>();
                s.requestsHoliday = new ArrayList<>();

                staffHolder[0] = s;
            }
        }, param);

        if (!staffFound[0]) {
            return null;
        }

        Staff staff = staffHolder[0];
        return staff;
    }
}
