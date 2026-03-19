package catering.businesslogic.holiday;

import java.util.ArrayList;
import java.util.Date;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.event.Event;
import catering.businesslogic.event.EventCard;
import catering.businesslogic.menu.MenuEventReceiver;
import catering.businesslogic.staff.Staff;
import catering.businesslogic.staff.StaffList;
import catering.businesslogic.staff.Status;
import catering.businesslogic.staff.ValueStatus;
import catering.businesslogic.user.User;

public class HolidayManager {

    private RequestHoliday currentHoliday;
    private StaffList staffList;
    private ArrayList<HolidayEventReceiver> eventReceivers;

    public HolidayManager() {
        this.eventReceivers = new ArrayList<>();
    }

    public void setStaffList(StaffList s){
        this.staffList=s;
    }

    public void setCurrentHoliday(RequestHoliday r){
        this.currentHoliday=r;
    }

    public void acceptHoliday() throws UseCaseLogicException {
        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if (!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        if (currentHoliday == null) {
            throw new UseCaseLogicException();
        }

        if (currentHoliday.getStatus() != null) {
            throw new UseCaseLogicException();
        }

        if (!currentHoliday.getEndDate().after(currentHoliday.getStartDate())) {
            throw new UseCaseLogicException("End date must be after start date.");
        }

        if (!staffList.isContainStaff(currentHoliday.getAppliant())) {
            throw new UseCaseLogicException("Staff member not found in the staff list.");
        }

        if (currentHoliday.getAppliant().getDaysMatured() < currentHoliday.getCalculateDaysRequired()) {
            throw new UseCaseLogicException("Insufficient days matured for holiday request.");
        }

        Staff staff = currentHoliday.getAppliant();
        Date holidayStart = currentHoliday.getStartDate();
        Date holidayEnd = currentHoliday.getEndDate();
        
        for ( Status statuses : staff.getStatuses()){
            if(statuses.getValue().equals(ValueStatus.AVAILABLE)){
                EventCard card = statuses.getEvent().getCard();
            
                Date eventStart = card.getStartDate();
                Date eventEnd = card.getEndDate();

                boolean intersect = !(eventEnd.before(holidayStart) ||  eventStart.after(holidayEnd));
                if(intersect){
                    throw new UseCaseLogicException("Cannot accept holiday: staff is marked as AVAILABLE for an event that coincide with the holiday dates.");
                }
            } 
        }

        currentHoliday.setStatus(HolidayStatus.VALIDATE);
        int days = currentHoliday.getCalculateDaysRequired();
        currentHoliday.getAppliant().reduceHolidayDays(days);

        ArrayList<Event> events = new ArrayList<>(CatERing.getInstance().getEventManager().getAllEvents());
        updateAvailability(events);
        notifyRequestHolidayAccepted(currentHoliday, events);

    }

    public void rejectHoliday() throws UseCaseLogicException {
        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if (!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        if (currentHoliday == null) {
            throw new UseCaseLogicException();
        }

        if (currentHoliday.getStatus() != null) {
            throw new UseCaseLogicException();
        }

        if (!staffList.isContainStaff(currentHoliday.getAppliant())) {
            throw new UseCaseLogicException("Staff member not found in the staff list.");
        }

        if (currentHoliday.getAppliant().getDaysMatured() < currentHoliday.getCalculateDaysRequired()) {
            throw new UseCaseLogicException("Insufficient days matured for holiday request.");
        }

        if (!currentHoliday.getEndDate().after(currentHoliday.getStartDate())) {
            throw new UseCaseLogicException("End date must be after start date.");
        }

        currentHoliday.setStatus(HolidayStatus.INVALIDATE);
        notifyRequestHolidayRejected(currentHoliday);

    }

    public void updateAvailability(ArrayList<Event> events) throws UseCaseLogicException {
        for (Event ev : events) {
            EventCard card = ev.getCard();
            // Check if intervals intersect
            if ((!currentHoliday.getEndDate().before(card.getStartDate()))
                    && (!currentHoliday.getStartDate().after(card.getEndDate()))) {
                Status status = currentHoliday.getAppliant().getStatusForEvent(ev);
                if (status != null) {
                    status.setValue(ValueStatus.UNAVAILABLE);
                } else {
                    status = new Status(ev, ValueStatus.UNAVAILABLE);
                    currentHoliday.getAppliant().addStatus(status);
                }
            }
        }
    }

    public void addEventReceiver(HolidayEventReceiver fer) {
        this.eventReceivers.add(fer);
    }

    public void removeEventReceiver(HolidayEventReceiver fer) {
        this.eventReceivers.remove(fer);
    }

    private void notifyRequestHolidayAccepted(RequestHoliday r, ArrayList<Event> events) {
        for (HolidayEventReceiver fer : eventReceivers) {
            fer.updateRequestHolidayAccepted(r, events);
        }
    }

    private void notifyRequestHolidayRejected(RequestHoliday r) {
        for (HolidayEventReceiver fer : eventReceivers) {
            fer.updateRequestHolidayRejected(r);
        }
    }
}
