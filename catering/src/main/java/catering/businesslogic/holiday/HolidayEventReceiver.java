package catering.businesslogic.holiday;

import java.util.ArrayList;

import catering.businesslogic.event.Event;

public interface HolidayEventReceiver {
    
    public void updateRequestHolidayAccepted(RequestHoliday r, ArrayList<Event> events);

    public void updateRequestHolidayRejected(RequestHoliday r);
}
