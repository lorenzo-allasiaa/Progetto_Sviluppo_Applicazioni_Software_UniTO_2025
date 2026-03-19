package catering.businesslogic.staff;

import catering.businesslogic.event.Event;

public interface StaffEventReceiver {

    public void updateExpirationDateCreated(ExpirationDate ex, Staff st);

    public void updateDataStaffChanged(Staff st);

    public void updateStatusAvailable(Staff st, Status status);

    public void updateStatusUnavailable(Staff st, Status status);

    public void updateExpirationDateChanged(ExpirationDate ex);

    public void updateExpirationDateDeleted(ExpirationDate ex);

    public void updateStaffDeleted(Staff st);

    public void updateStatusStaffChanged(Staff st, ValueStatus value, Event e);
}
