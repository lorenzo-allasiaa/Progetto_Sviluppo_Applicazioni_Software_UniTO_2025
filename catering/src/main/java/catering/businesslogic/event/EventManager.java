package catering.businesslogic.event;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.user.User;

/**
 * EventManager handles all operations related to events and services in the
 * CatERing system.
 * It manages event creation, modification, and deletion, as well as service
 * management and menu assignments for services.
 */
public class EventManager {

    private ArrayList<EventReceiver> eventReceivers;
    private Event currentEvent;
    private ArrayList<Event> events;

    /**
     * Constructor initializes the event receivers list
     */
    public EventManager() {
        eventReceivers = new ArrayList<>();
        events = new ArrayList<>();
    }

    public void consultEvent(Event event) {
        this.currentEvent = event;
    }

    public EventNote addEventNote(String necessity, String bestStaff) throws UseCaseLogicException {

        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if (!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        if (currentEvent == null) {
            throw new UseCaseLogicException("No event selected");
        }

        LocalDate endLocalDate = currentEvent.getCard()
                .getEndDate().toInstant() // Date → Instant
                .atZone(ZoneId.systemDefault()) // Imposta il fuso orario locale
                .toLocalDate();

        if (!endLocalDate.isBefore(CatERing.getInstance().getCurrentDate())) {
            throw new UseCaseLogicException("Cannot add note to future or ongoing event");
        }

        if (currentEvent.getNote() != null) {
            throw new UseCaseLogicException("Event already has a note");
        }

        EventNote note = this.currentEvent.addNote(necessity, bestStaff);
        this.notifyEventNoteAdded(note, currentEvent);
        return note;
    }

    public List<Event> consultHistoricalEvents() {
        Date today = new Date();
        return events.stream()
                .filter(event -> event.getCard() != null)
                .filter(event -> event.getCard().getEndDate().before(today))
                .collect(Collectors.toList());
    }

    public ArrayList<Event> getAllEvents() {
        return events;
    }

    public void addEvent(Event e) {
        events.add(e);
    }

    public void setCurrentEvent(Event e) {
        this.currentEvent = e;
    }

    public Event getCurrentEvent() {
        return currentEvent;
    }

    /**
     * Adds an event receiver to be notified of events changes
     * 
     * @param receiver The event receiver to add
     */
    public void addEventReceiver(EventReceiver receiver) {
        if (receiver != null && !eventReceivers.contains(receiver)) {
            eventReceivers.add(receiver);
        }
    }

    /**
     * Removes an event receiver
     * 
     * @param receiver The event receiver to remove
     */
    public void removeEventReceiver(EventReceiver receiver) {
        eventReceivers.remove(receiver);
    }

    public void notifyEventNoteAdded(EventNote note, Event event) {
        for (EventReceiver receiver : eventReceivers) {
            receiver.updateEventNoteAdded(note, event);
        }
    }

}
