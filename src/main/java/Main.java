import java.util.*;

public class Main {

    private static User currentUser = null;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DatabaseHandler db = new DatabaseHandler();

        System.out.println("                                 ");
        System.out.println("   EVENT PLANNER (DB CONNECTED)  ");
        System.out.println("                                 ");

        // --- CERINȚA 8: LOGIN CU ROL ---
        while (currentUser == null) {
            System.out.println("\nPlease Login:");
            System.out.print("Username: ");
            String user = scanner.nextLine();
            System.out.print("Password: ");
            String pass = scanner.nextLine();

            currentUser = db.validateLogin(user, pass);

            if (currentUser != null) {
                System.out.println(" Login Successful! Welcome " + currentUser.getUsername());
                System.out.println(" Role: " + currentUser.getRole());
            } else {
                System.out.println(" Invalid credentials. Try again.");
            }
        }

        // --- CERINȚA 6: ÎNCĂRCARE DIN DATABASE ---
        System.out.println("\nLoading events from database...");
        List<Event> dbEvents = db.loadEvents();
        EventCategory category = new EventCategory("General");
        Calendar calendar = new Calendar(category, dbEvents);
        System.out.println("Loaded " + dbEvents.size() + " events.");

        // --- MENIU PRINCIPAL ---
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    displayEvents(calendar);
                    break;
                case "2":
                    addNewEvent(calendar, scanner, db);
                    break;
                case "3":
                    cancelEvent(calendar, scanner, db);
                    break;
                case "4":
                    deleteEvent(calendar, scanner, db);
                    break;
                case "5":
                    System.out.println("Exiting application.");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n┌────────────────────────┐");
        System.out.println("│      MAIN MENU         │");
        System.out.println("├────────────────────────┤");
        System.out.println("│ 1. Display events      │");
        System.out.println("│ 2. Add new event       │");
        System.out.println("│ 3. Cancel event        │");
        System.out.println("│ 4. Delete event        │");
        System.out.println("│ 5. Exit                │");
        System.out.println("└────────────────────────┘");
        System.out.print("Enter your choice: ");
    }

    // CERINȚA 6: READ
    public static void displayEvents(Calendar calendar) {
        System.out.println("\n--- Events List ---");
        List<Event> events = calendar.getEventsList();
        if (events.isEmpty()) {
            System.out.println("No events found.");
        } else {
            for (int i = 0; i < events.size(); i++) {
                Event e = events.get(i);
                String status = e.isCancelled() ? " [CANCELLED]" : "";
                System.out.println((i + 1) + ". " + e.getTitle() +
                    " (" + e.getDate() + ") - Priority: " + e.getPriority() + status);
            }
        }
    }

    // CERINȚA 9: VALIDARE DATĂ
    public static boolean isValidDate(String dateStr) {
        return dateStr.matches("\\d{4}-\\d{2}-\\d{2}");
    }

    // CERINȚA 7 + 9: CREATE cu VALIDARE
    public static void addNewEvent(Calendar calendar, Scanner scanner, DatabaseHandler db) {
        System.out.println("\n--- Add New Event ---");

        // Validare Titlu
        String title = "";
        while (true) {
            System.out.print("Title: ");
            title = scanner.nextLine();
            if (!title.trim().isEmpty()) break;
            System.out.println(" Title cannot be empty.");
        }

        // Validare Dată (CERINȚA 9)
        String date = "";
        while (true) {
            System.out.print("Date (YYYY-MM-DD): ");
            date = scanner.nextLine();
            if (isValidDate(date)) {
                break;
            } else {
                System.out.println(" Invalid format! Use YYYY-MM-DD (e.g., 2024-06-15).");
            }
        }

        System.out.print("Description: ");
        String desc = scanner.nextLine();

        // Validare Prioritate
        int priority = 2;
        System.out.print("Priority (1-3, default 2): ");
        try {
            String pInput = scanner.nextLine();
            if (!pInput.isEmpty()) {
                priority = Integer.parseInt(pInput);
                if (priority < 1 || priority > 3) {
                    System.out.println("⚠ Invalid priority, setting to 2.");
                    priority = 2;
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("⚠ Invalid number, setting default priority to 2.");
        }

        Event newEvent = new Event(title, date, desc, priority);

        try {
            calendar.addEvent(newEvent);
            db.saveEvent(newEvent);  // CERINȚA 7: INSERT
            System.out.println(" Event added successfully!");
        } catch (DuplicateEventException e) {
            System.out.println(" Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println(" Error adding event: " + e.getMessage());
        }
    }

    // CERINȚA 7: UPDATE
    public static void cancelEvent(Calendar calendar, Scanner scanner, DatabaseHandler db) {
        displayEvents(calendar);
        System.out.print("\nEnter event number to cancel: ");
        try {
            int index = Integer.parseInt(scanner.nextLine()) - 1;
            if (index >= 0 && index < calendar.getEventsList().size()) {
                Event e = calendar.getEventsList().get(index);
                e.cancel();
                db.updateStatus(e.getTitle(), true);  // CERINȚĂ 7: UPDATE
                System.out.println(" Event cancelled.");
            } else {
                System.out.println(" Invalid index.");
            }
        } catch (Exception e) {
            System.out.println(" Invalid input.");
        }
    }

    // CERINȚA 8: DELETE cu ROLE-BASED ACCESS
    public static void deleteEvent(Calendar calendar, Scanner scanner, DatabaseHandler db) {
        // Permission check
        if (!"ADMIN".equals(currentUser.getRole())) {
            System.out.println(" PERMISSION DENIED: Only ADMIN can delete events.");
            System.out.println("   Your role: " + currentUser.getRole());
            return;
        }

        displayEvents(calendar);
        System.out.print("\nEnter event number to delete: ");
        try {
            int index = Integer.parseInt(scanner.nextLine()) - 1;
            if (index >= 0 && index < calendar.getEventsList().size()) {
                Event e = calendar.getEventsList().get(index);
                calendar.removeEvent(e);
                db.deleteEvent(e.getTitle());  // CERINȚĂ 7: DELETE
                System.out.println(" Event deleted from database.");
            } else {
                System.out.println(" Invalid index.");
            }
        } catch (Exception e) {
            System.out.println(" Invalid input.");
        }
    }
}