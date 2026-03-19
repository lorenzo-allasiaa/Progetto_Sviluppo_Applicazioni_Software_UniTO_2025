package catering.businesslogic.staff;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import catering.businesslogic.event.Event;
import catering.businesslogic.event.EventCard;
import catering.businesslogic.menu.Menu;
import catering.businesslogic.menu.MenuItem;
import catering.businesslogic.menu.Section;
import catering.businesslogic.user.User;
import catering.persistence.BatchUpdateHandler;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;


public class StaffList {

    private int id;
    private ArrayList<Staff> workers;

    public StaffList() {
        this.workers = new ArrayList<>();
    }

    public boolean isContainStaff(Staff st) {
        return this.workers.contains(st);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ArrayList<Staff> getAllStaff(){
        return new ArrayList<>(workers);
    }

    public void addStaff(Staff st){
        if (st == null) {
            throw new IllegalArgumentException("Staff cannot be null.");
        }
        if (this.workers.contains(st)) {
            throw new IllegalArgumentException("Staff already exists in the list.");
        }
        this.workers.add(st);
    }

    public void modifyDataStaff(Staff st, String newName,String newContact, String newAddress, String newTaxIdCode ){
        if(newName != null){
            st.setName(newName);
        }

        if(newContact != null){
            st.setContact(newContact);
        }

        if(newAddress != null){
            st.setAddress(newAddress);
        }

        if(newTaxIdCode != null){
            st.setTaxIdCode(newTaxIdCode);
        }
    }

    public void removeStaff(Staff st){
        if (this.workers.contains(st)) {
            this.workers.remove(st);
        } else {
            throw new IllegalArgumentException("Staff not found in the list.");
        }
    }

    public void create() {
        String insertStaffList = "INSERT INTO StaffLists DEFAULT VALUES";
        PersistenceManager.executeUpdate(insertStaffList);
        this.id = PersistenceManager.getLastId(); // Recupera l'id generato dal DB
    }

    /*public static StaffList load(int id) {
        String query = "SELECT * FROM StaffLists WHERE id = ?";
        return loadStaffListByQuery(query, id);
    }*/

    /*public static StaffList loadStaffListByQuery(String query, Object param){
        final StaffList[] staffListHolder = new StaffList[1];
        final boolean[] staffListFound = new boolean[1];

        PersistenceManager.executeQuery(query, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                staffListFound[0] = true;

                StaffList s = new StaffList();
                s.id = rs.getInt("id");
                
                staffListHolder[0] = s;
            }
        }, param);

        if (!staffListFound[0]) {
            return null;
        }

        StaffList result = staffListHolder[0];
        if (result != null) {
            try {
                result.workers = Staff.loadStaffsForStaffList(result.id);
            } catch (Exception ex) {
                result.workers = new ArrayList<>();
            }
        }

        return result;
    }*/



}
