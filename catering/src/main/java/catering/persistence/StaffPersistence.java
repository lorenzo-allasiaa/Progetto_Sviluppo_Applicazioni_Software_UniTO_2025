package catering.persistence;

import catering.businesslogic.event.Event;
import catering.businesslogic.holiday.RequestHoliday;
import catering.businesslogic.staff.ExpirationDate;
import catering.businesslogic.staff.Staff;
import catering.businesslogic.staff.StaffEventReceiver;
import catering.businesslogic.staff.Status;
import catering.businesslogic.staff.ValueStatus;

public class StaffPersistence implements StaffEventReceiver {

    public void updateExpirationDateCreated(ExpirationDate ex, Staff st) {
        ExpirationDate.create(st.getId(), ex);
    }

    public void updateExpirationDateChanged(ExpirationDate ex) {
        ExpirationDate.saveExpirationDateData(ex);
    }

    public void updateExpirationDateDeleted(ExpirationDate ex){
        ExpirationDate.delete(ex);
    }

    public void updateDataStaffChanged(Staff st){
        Staff.saveDataStaff(st);
    }

    public void updateStatusAvailable(Staff st, Status s){
        if(s.getId() == 0){ // if the status is new 
            Status.create(st.getId(),s);
        }
        else{ // if the status already exists in db
            Status.saveStatusData(s);
        }
    }

    public void updateStatusUnavailable(Staff st, Status s){
        if(s.getId() == 0){ // if the status is new 
            Status.create(st.getId(),s);
        }
        else{ // if the status already exists in db
            Status.saveStatusData(s);
        }
    }

    public void updateStaffDeleted(Staff st) {
        Staff.delete(st);
    }

    public void updateStatusStaffChanged(Staff st, ValueStatus value, Event e){
        Status status = st.getStatusForEvent(e);
        if( status!= null && value != null && status.getId() !=0){ // if the status already exists in db
            Status.saveStatusData(status);
        }
        else if(status != null && value != null && status.getId() == 0){ // if the status is new
            Status.create(st.getId(),status);
        }
    }
}
