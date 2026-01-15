import java.io.*;
import java.net.*;
import java.util.*;

/*
  CERINȚA 3 & 4: Server care acceptă multiple conexiuni cu threads
  Rulează acest server pe portul 5000
 */
public class EventServer {
    private static final int PORT = 5001;
    private static DatabaseHandler dbHandler = new DatabaseHandler();
    private static List<Event> cachedEvents = new ArrayList<>();
    
    public static void main(String[] args) {
        System.out.println(" Event Planner Server started on port " + PORT);
        
        // Încarcă evenimente la start
        cachedEvents = dbHandler.loadEvents();
        System.out.println(" Loaded " + cachedEvents.size() + " events from database");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            
            while (true) {
                //conexiuni noi
                Socket clientSocket = serverSocket.accept();
                System.out.println(" New client connected: " + clientSocket.getInetAddress());
                
                //thread nou
                ClientHandler handler = new ClientHandler(clientSocket);
                Thread thread = new Thread(handler);
                thread.start();
            }
            
        } catch (IOException e) {
            System.err.println(" Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Thread handler pentru fiecare client
     */
    static class ClientHandler implements Runnable {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        
        public ClientHandler(Socket socket) {
            this.socket = socket;
        }
        
        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                
                String request;
                while ((request = in.readLine()) != null) {
                    System.out.println(" Request: " + request);
                    String response = processRequest(request);
                    out.println(response);
                    
                    if ("EXIT".equals(request)) {
                        break;
                    }
                }
                
            } catch (IOException e) {
                System.err.println("⚠️ Client disconnected: " + e.getMessage());
            } finally {
                closeConnection();
            }
        }
        
        /**
         * Procesează comenzile primite de la client
         */
        private String processRequest(String request) {
            String[] parts = request.split("\\|");
            String command = parts[0];
            
            try {
                switch (command) {
                    case "LOGIN":
                        return handleLogin(parts[1], parts[2]);
                        
                    case "GET_EVENTS":
                        return handleGetEvents();
                        
                    case "ADD_EVENT":
                        return handleAddEvent(parts);
                        
                    case "DELETE_EVENT":
                        return handleDeleteEvent(parts[1]);
                        
                    case "CANCEL_EVENT":
                        return handleCancelEvent(parts[1]);
                        
                    default:
                        return "ERROR|Unknown command";
                }
            } catch (Exception e) {
                return "ERROR|" + e.getMessage();
            }
        }
        
        private String handleLogin(String username, String password) {
            User user = dbHandler.validateLogin(username, password);
            if (user != null) {
                return "SUCCESS|" + user.getRole();
            }
            return "FAILED|Invalid credentials";
        }
        
        private String handleGetEvents() {
            // Refresh cache
            cachedEvents = dbHandler.loadEvents();
            
            if (cachedEvents.isEmpty()) {
                return "EVENTS|0|";
            }
            
            StringBuilder sb = new StringBuilder("EVENTS|");
            sb.append(cachedEvents.size()).append("|");
            
            for (Event e : cachedEvents) {
                sb.append(e.getTitle()).append(",");
                sb.append(e.getDate()).append(",");
                sb.append(e.getDescription()).append(",");
                sb.append(e.getPriority()).append(",");
                sb.append(e.isCancelled()).append(";");
            }
            
            return sb.toString();
        }
        
        private String handleAddEvent(String[] parts) {
            // Format: ADD_EVENT|title|date|description|priority
            if (parts.length < 5) {
                return "ERROR|Invalid format";
            }
            
            String title = parts[1];
            String date = parts[2];
            String desc = parts[3];
            int priority = Integer.parseInt(parts[4]);
            
            Event newEvent = new Event(title, date, desc, priority);
            dbHandler.saveEvent(newEvent);
            cachedEvents.add(newEvent);
            
            return "SUCCESS|Event added";
        }
        
        private String handleDeleteEvent(String title) {
            dbHandler.deleteEvent(title);
            cachedEvents.removeIf(e -> e.getTitle().equals(title));
            return "SUCCESS|Event deleted";
        }
        
        private String handleCancelEvent(String title) {
            dbHandler.updateStatus(title, true);
            for (Event e : cachedEvents) {
                if (e.getTitle().equals(title)) {
                    e.cancel();
                    break;
                }
            }
            return "SUCCESS|Event cancelled";
        }
        
        private void closeConnection() {
            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();
                System.out.println(" Client disconnected");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}