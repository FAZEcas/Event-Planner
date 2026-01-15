import java.io.*;
import java.util.*;

public class Calendar {
    private EventCategory category;
    private List<Event> events;
    private static final String DATA_FILE = "calendar_data.txt";

    public Calendar(EventCategory category, List<Event> events) {
        this.category = category;
        this.events = events;
    }

    public Calendar(EventCategory category) {
        this.category = category;
        this.events = new ArrayList<>();
    }

    public EventCategory getCategory() {
        return category;
    }

    public Event[] getEvents() {
        return events.toArray(new Event[0]);
    }

    public List<Event> getEventsList() {
        return events;
    }

    public void addEvent(Event event) throws DuplicateEventException {
        // Check for duplicate events
        for (Event existingEvent : events) {
            if (existingEvent.getTitle().equalsIgnoreCase(event.getTitle()) &&
                existingEvent.getDate().equals(event.getDate())) {
                throw new DuplicateEventException(event.getTitle(), event.getDate());
            }
        }
        events.add(event);
    }

    // Remove an event from the calendar
    public void removeEvent(Event event) {
        events.remove(event);
    }

    // Save calendar data to file
    public void saveToFile() {
        try (FileOutputStream fos = new FileOutputStream(DATA_FILE);
             OutputDevice output = new OutputDevice(fos)) {

            output.writeLine("CATEGORY:" + category.getCategoryName());
            output.writeLine("EVENTS:" + events.size());

            for (Event event : events) {
                output.writeEvent(event);
            }

            System.out.println("Calendar data saved successfully to " + DATA_FILE);
        } catch (IOException e) {
            System.out.println("Error saving calendar data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Load calendar data from file
    public static Calendar loadFromFile() {
        File file = new File(DATA_FILE);

        if (!file.exists()) {
            System.out.println("No saved data found. Starting fresh.");
            return null;
        }

        try (FileInputStream fis = new FileInputStream(DATA_FILE);
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {

            String categoryLine = reader.readLine();
            if (categoryLine == null || !categoryLine.startsWith("CATEGORY:")) {
                System.out.println("Invalid file format.");
                return null;
            }
            String categoryName = categoryLine.substring(9);
            EventCategory category = new EventCategory(categoryName);

            String eventsCountLine = reader.readLine();
            if (eventsCountLine == null || !eventsCountLine.startsWith("EVENTS:")) {
                System.out.println("Invalid file format.");
                return null;
            }

            List<Event> events = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    String title = parts[0];
                    String date = parts[1];
                    String description = parts[2];
                    int priority = Integer.parseInt(parts[3]);
                    boolean cancelled = Boolean.parseBoolean(parts[4]);

                    Event event = new Event(title, date, description, priority);
                    if (cancelled) {
                        event.cancel();
                    }
                    events.add(event);
                }
            }

            System.out.println("Calendar data loaded successfully from " + DATA_FILE);
            return new Calendar(category, events);

        } catch (IOException e) {
            System.out.println("Error loading calendar data: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}