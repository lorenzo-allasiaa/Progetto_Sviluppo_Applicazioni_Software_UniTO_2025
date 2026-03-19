package catering.persistence;

import java.util.ArrayList;

import catering.businesslogic.event.Event;
import catering.businesslogic.event.EventCard;
import catering.businesslogic.holiday.HolidayEventReceiver;
import catering.businesslogic.holiday.RequestHoliday;
import catering.businesslogic.staff.Staff;
import catering.businesslogic.staff.Status;
import catering.businesslogic.staff.ValueStatus;

public class HolidayPersistence implements HolidayEventReceiver{

    public void updateRequestHolidayAccepted(RequestHoliday r, ArrayList<Event> events) {
        RequestHoliday.updateRequestHoliday(r);
        Staff.updateHolidayDays(r);

        for (Event ev : events){
            EventCard card = ev.getCard();
            // Check if intervals intersect
            if( ( !r.getEndDate().before(card.getStartDate()) ) && ( !r.getStartDate().after(card.getEndDate() ))){
                Status status = r.getAppliant().getStatusForEvent(ev);
                if( status != null && status.getId() != 0){ // if the status already exists in db
                    Status.saveStatusData(status);
                }
                else if(status != null && status.getId() == 0){ // if the status is new
                    Status.create(r.getAppliant().getId(), status);
                }
            }
        }
    }

    public void updateRequestHolidayRejected(RequestHoliday r) {
        RequestHoliday.updateRequestHoliday(r);
    }
}
