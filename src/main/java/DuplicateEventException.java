public class DuplicateEventException extends Exception {
    private String eventTitle;
    private String eventDate;

    public DuplicateEventException(String eventTitle, String eventDate) {
        super("Event '" + eventTitle + "' already exists on date " + eventDate);
        this.eventTitle = eventTitle;
        this.eventDate = eventDate;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public String getEventDate() {
        return eventDate;
    }
}