package catering.businesslogic.staff;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.candidate.CandidateEventReceiver;
import catering.businesslogic.event.Event;
import catering.businesslogic.event.EventCard;
import catering.businesslogic.holiday.HolidayStatus;
import catering.businesslogic.holiday.RequestHoliday;
import catering.businesslogic.menu.MenuEventReceiver;
import catering.businesslogic.staff.Staff;
import catering.businesslogic.staff.StaffList;
import catering.businesslogic.user.User;

public class StaffManager {

    private StaffList currentStaffList;
    private ArrayList<StaffEventReceiver> eventReceivers;

    public StaffManager() {
        eventReceivers = new ArrayList<>();
    }

    public ExpirationDate defineResponseDeadline(Date expirationDate, Staff person) throws UseCaseLogicException {

        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if (!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        Event currentEvent = CatERing.getInstance().getEventManager().getCurrentEvent();
        if (currentEvent == null) {
            throw new UseCaseLogicException();
        }

        if (!currentStaffList.isContainStaff(person)) {
            throw new UseCaseLogicException();
        }

        if (person.hasStatusForEvent(currentEvent) == true) {
            throw new UseCaseLogicException();
        }

        if (currentEvent.getCard().getStartDate().before(expirationDate)) {
            throw new UseCaseLogicException();
        }

        ExpirationDate ex = person.addResponseDeadline(expirationDate, currentEvent);
        this.notifyExpirationDateAdded(ex, person);
        return ex;
    }

    public void modifyResponseDeadline(ExpirationDate ex, Date newDate) throws UseCaseLogicException {
        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if (!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        Event currentEvent = CatERing.getInstance().getEventManager().getCurrentEvent();
        if (currentEvent == null) {
            throw new UseCaseLogicException();
        }

        if (!newDate.before(currentEvent.getCard().getStartDate())) {
            throw new UseCaseLogicException("The new date cannot be after the event start date.");
        }

        ex.setDate(newDate);
        this.notifyResponseDeadlineModified(ex);
    }

    public void deleteResponseDeadline(ExpirationDate ex) throws UseCaseLogicException {
        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if (!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        Event currentEvent = CatERing.getInstance().getEventManager().getCurrentEvent();
        if (currentEvent == null) {
            throw new UseCaseLogicException();
        }

        Staff person = ex.getStaff();

        person.removeExpirationDate(ex);
        this.notifyResponseDeadlineDeleted(ex);
    }

    public void deleteStaff(Staff staff) throws UseCaseLogicException {

        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if (!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        if (!currentStaffList.isContainStaff(staff)) {
            throw new UseCaseLogicException("Staff not found in the current list.");
        }

        if (staff.getStatuses() != null) {
            List<Status> statuses = new ArrayList<>(staff.getStatuses());
            Date now = new Date();

            for (Status status : statuses) {
                Event event = status.getEvent();
                Date eventStartDate = event.getCard().getStartDate();

                if( eventStartDate != null && eventStartDate.after(now)){
                    ValueStatus value = status.getValue();

                    if(value.equals(ValueStatus.AVAILABLE)){
                        throw new UseCaseLogicException("Cannot delete staff who is marked as 'AVAILABLE' for a future event.");
                    }
                    else if(value.equals(ValueStatus.UNAVAILABLE)){
                        staff.removeStatusForEvent(event); 
                    }
                }
            }
        }

        currentStaffList.removeStaff(staff);
        this.notifyStaffDeleted(staff);
    }

    public void modifyStaffData(Staff staff, String newName, String newContact, String newAddress, String newTaxIdCode)
            throws UseCaseLogicException {
        User user = CatERing.getInstance().getUserManager().getCurrentUser();
        if (!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        if (currentStaffList == null || !currentStaffList.isContainStaff(staff)) {
            throw new UseCaseLogicException();
        }

        if (newName == null && newContact == null && newAddress == null && newTaxIdCode == null) {
            throw new UseCaseLogicException("No data to modify.");
        }

        currentStaffList.modifyDataStaff(staff, newName, newContact, newAddress, newTaxIdCode);
        this.notifyDataStaffChanged(staff);
    }

    public Status makeStatusAvailable(Staff staff) throws UseCaseLogicException {
        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if (!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        Event currentEvent = CatERing.getInstance().getEventManager().getCurrentEvent();
        if (currentEvent == null) {
            throw new UseCaseLogicException();
        }

        if (!currentStaffList.isContainStaff(staff)) {
            throw new UseCaseLogicException();
        }

        if (staff.hasStatusForEvent(currentEvent) && staff.getStatusForEvent(currentEvent).getValue() == ValueStatus.AVAILABLE) {
            throw new UseCaseLogicException();
        }

        Status status = staff.makeStatusAvailable(currentEvent);
        this.notifyStatusStaffAvailable(staff, status);
        return status;

    }

    public Status makeStatusUnavailable(Staff staff) throws UseCaseLogicException {
        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if (!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        Event currentEvent = CatERing.getInstance().getEventManager().getCurrentEvent();
        if (currentEvent == null) {
            throw new UseCaseLogicException();
        }

        if (!currentStaffList.isContainStaff(staff)) {
            throw new UseCaseLogicException();
        }

        if (staff.hasStatusForEvent(currentEvent)
                && staff.getStatusForEvent(currentEvent).getValue() == ValueStatus.UNAVAILABLE) {
            throw new UseCaseLogicException();
        }

        Status status = staff.makeStatusUnavailable(currentEvent);
        this.notifyStatusStaffUnavailable(staff, status);
        return status;
    }

    public void modifyStatusStaff(Staff staff, ValueStatus value) throws UseCaseLogicException {
        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if (!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        Event currentEvent = CatERing.getInstance().getEventManager().getCurrentEvent();
        if (currentEvent == null) {
            throw new UseCaseLogicException();
        }

        if (currentStaffList == null || !currentStaffList.isContainStaff(staff)) {
            throw new UseCaseLogicException();
        }

        if (staff.getStatusForEvent(currentEvent).getValue() == value) {
            throw new UseCaseLogicException("The status is already set to the requested value.");
        }

        EventCard card = currentEvent.getCard();
        Date eventStart = card.getStartDate();
        Date eventEnd = card.getEndDate();

        for( RequestHoliday requestHoliday : staff.getRequestHolidays()){

            if(requestHoliday.getStatus().equals(HolidayStatus.VALIDATE)){
                Date startHoliday = requestHoliday.getStartDate();
                Date endHoliday = requestHoliday.getEndDate();

                boolean intersect = !(endHoliday.before(eventStart) || startHoliday.after(eventEnd));
                if(intersect){
                    throw new UseCaseLogicException("Cannot modify status: staff has approved a request holiday with dates that coincide with the event.");
                }
            }
        }

        staff.modifyStatus(currentEvent, value);
        this.notifyStatusStaffChanged(staff, value, currentEvent);
    }

    public void setCurrentStaffList(StaffList staffList) {
        this.currentStaffList = staffList;
    }

    public StaffList getCurrentStaffList() {
        return currentStaffList;
    }

    public ArrayList<Staff> getStaffsInCurrentStaffList(){
        return currentStaffList.getAllStaff();
    }

    public void addEventReceiver(StaffEventReceiver ster) {
        this.eventReceivers.add(ster);
    }

    public void removeEventReceiver(StaffEventReceiver ster) {
        this.eventReceivers.remove(ster);
    }

    private void notifyExpirationDateAdded(ExpirationDate ex, Staff person) {
        for (StaffEventReceiver ster : this.eventReceivers) {
            ster.updateExpirationDateCreated(ex, person);
        }
    }

    private void notifyStaffDeleted(Staff staff) {
        for (StaffEventReceiver ster : this.eventReceivers) {
            ster.updateStaffDeleted(staff);
        }
    }

    private void notifyDataStaffChanged(Staff staff) {
        for (StaffEventReceiver ster : this.eventReceivers) {
            ster.updateDataStaffChanged(staff);
        }
    }

    private void notifyStatusStaffAvailable(Staff staff, Status status) {
        for (StaffEventReceiver ster : this.eventReceivers) {
            ster.updateStatusAvailable(staff, status);
        }
    }

    private void notifyStatusStaffUnavailable(Staff staff, Status status) {
        for (StaffEventReceiver ster : this.eventReceivers) {
            ster.updateStatusUnavailable(staff, status);
        }
    }

    public void notifyStatusStaffChanged(Staff staff, ValueStatus value, Event currentEvent) {
        for (StaffEventReceiver ster : this.eventReceivers) {
            ster.updateStatusStaffChanged(staff, value, currentEvent);
        }
    }

    private void notifyResponseDeadlineModified(ExpirationDate ex) {
        for (StaffEventReceiver ster : this.eventReceivers) {
            ster.updateExpirationDateChanged(ex);
        }
    }

    private void notifyResponseDeadlineDeleted(ExpirationDate ex) {
        for (StaffEventReceiver ster : this.eventReceivers) {
            ster.updateExpirationDateDeleted(ex);
        }
    }

}