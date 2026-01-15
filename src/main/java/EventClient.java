import java.io.*;
import java.net.*;
import java.util.*;

public class EventClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5001;
    
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Scanner scanner;
    private String currentRole = "";
    
    public EventClient() {
        scanner = new Scanner(System.in);
    }
    
    public void start() {
        try {

            socket = new Socket(SERVER_HOST, SERVER_PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            
            System.out.println(" Connected to Event Planner Server!");
            
            // Login
            if (!login()) {
                System.out.println(" Login failed. Exiting...");
                return;
            }
            
            // Meniu principal
            runMainMenu();
            
        } catch (IOException e) {
            System.err.println(" Connection error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeConnection();
        }
    }
    
    private boolean login() {
        System.out.println("\n=== LOGIN ===");
        
        for (int attempts = 0; attempts < 3; attempts++) {
            System.out.print("Username: ");
            String username = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();
            
            // Trimite cerere de login
            out.println("LOGIN|" + username + "|" + password);
            
            try {
                String response = in.readLine();
                String[] parts = response.split("\\|");
                
                if ("SUCCESS".equals(parts[0])) {
                    currentRole = parts[1];
                    System.out.println(" Login successful! Role: " + currentRole);
                    return true;
                } else {
                    System.out.println(" " + parts[1]);
                }
            } catch (IOException e) {
                System.err.println(" Communication error");
            }
        }
        
        return false;
    }
    
    private void runMainMenu() {
        boolean running = true;
        
        while (running) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. View all events");
            System.out.println("2. Add new event");
            System.out.println("3. Cancel event");
            System.out.println("4. Delete event");
            System.out.println("5. Exit");
            System.out.print("Choice: ");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    viewEvents();
                    break;
                case "2":
                    addEvent();
                    break;
                case "3":
                    cancelEvent();
                    break;
                case "4":
                    deleteEvent();
                    break;
                case "5":
                    out.println("EXIT");
                    running = false;
                    System.out.println(" Goodbye!");
                    break;
                default:
                    System.out.println(" Invalid choice");
            }
        }
    }
    
    private void viewEvents() {
        out.println("GET_EVENTS");
        
        try {
            String response = in.readLine();
            String[] parts = response.split("\\|");
            
            if (!"EVENTS".equals(parts[0])) {
                System.out.println(" Error getting events");
                return;
            }
            
            int count = Integer.parseInt(parts[1]);
            
            if (count == 0) {
                System.out.println("No events found");
                return;
            }

            System.out.println("\n EVENTS LIST:");
            String[] events = parts[2].split(";");

            for (int i = 0; i < events.length; i++) {
                if (events[i].isEmpty()) continue;

                String[] eventData = events[i].split(",");
                String title = eventData[0];
                String date = eventData[1];
                String desc = eventData[2];
                int priority = Integer.parseInt(eventData[3]);
                boolean cancelled = Boolean.parseBoolean(eventData[4]);

                String status = cancelled ? " [CANCELLED]" : "";
                System.out.println((i + 1) + ". " + title + " (" + date + ") - Priority: " + priority + status);
                System.out.println("   Description: " + desc);
            }

        } catch (IOException e) {
            System.err.println(" Communication error");
        }
    }

    // CERINTA 9: Validare date inainte de trimitere la server
    private void addEvent() {
        System.out.println("\n=== ADD NEW EVENT ===");

        // Validare titlu
        String title = "";
        while (true) {
            System.out.print("Title: ");
            title = scanner.nextLine().trim();
            if (!title.isEmpty()) {
                break;
            }
            System.out.println("Title cannot be empty! Please try again.");
        }

        // Validare data
        String date = "";
        while (true) {
            System.out.print("Date (YYYY-MM-DD): ");
            date = scanner.nextLine().trim();
            if (isValidDate(date)) {
                break;
            }
            System.out.println("Invalid date format! Use YYYY-MM-DD (e.g., 2024-12-31)");
        }

        // Validare descriere
        String desc = "";
        while (true) {
            System.out.print("Description: ");
            desc = scanner.nextLine().trim();
            if (!desc.isEmpty()) {
                break;
            }
            System.out.println("Description cannot be empty!");
        }

        // Validare prioritate
        int priority = 2;
        while (true) {
            System.out.print("Priority (1-3): ");
            String priorityInput = scanner.nextLine().trim();

            if (priorityInput.isEmpty()) {
                priority = 2;
                break;
            }

            try {
                priority = Integer.parseInt(priorityInput);
                if (priority >= 1 && priority <= 3) {
                    break;
                }
                System.out.println("Priority must be between 1 and 3!");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number (1-3)!");
            }
        }

        // Trimite cerere
        out.println("ADD_EVENT|" + title + "|" + date + "|" + desc + "|" + priority);

        try {
            String response = in.readLine();
            String[] parts = response.split("\\|");

            if ("SUCCESS".equals(parts[0])) {
                System.out.println(" " + parts[1]);
            } else {
                System.out.println(" " + parts[1]);
            }
        } catch (IOException e) {
            System.err.println(" Communication error");
        }
    }

    // validare format data
    private boolean isValidDate(String dateStr) {
        if (!dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }

        String[] parts = dateStr.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int day = Integer.parseInt(parts[2]);

        if (month < 1 || month > 12) return false;
        if (day < 1 || day > 31) return false;
        if (year < 2000 || year > 2100) return false;

        return true;
    }
    
    private void cancelEvent() {
        viewEvents();
        
        System.out.print("\nEnter event title to cancel: ");
        String title = scanner.nextLine();
        
        out.println("CANCEL_EVENT|" + title);
        
        try {
            String response = in.readLine();
            String[] parts = response.split("\\|");
            
            if ("SUCCESS".equals(parts[0])) {
                System.out.println(" " + parts[1]);
            } else {
                System.out.println(" " + parts[1]);
            }
        } catch (IOException e) {
            System.err.println(" Communication error");
        }
    }
    
    private void deleteEvent() {
        if (!"ADMIN".equals(currentRole)) {
            System.out.println(" Permission denied: Only ADMIN can delete events");
            return;
        }
        
        viewEvents();
        
        System.out.print("\nEnter event title to delete: ");
        String title = scanner.nextLine();
        
        out.println("DELETE_EVENT|" + title);
        
        try {
            String response = in.readLine();
            String[] parts = response.split("\\|");
            
            if ("SUCCESS".equals(parts[0])) {
                System.out.println(" " + parts[1]);
            } else {
                System.out.println(" " + parts[1]);
            }
        } catch (IOException e) {
            System.err.println(" Communication error");
        }
    }
    
    private void closeConnection() {
        try {
            if (scanner != null) scanner.close();
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        EventClient client = new EventClient();
        client.start();
    }
}