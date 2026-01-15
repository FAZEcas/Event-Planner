import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EventTest {

    // --- TESTELE TALE ---

    @Test
    public void testEventConstructor() {
        Event event = new Event("Test Title", "2024-01-01", "Desc", 1);
        assertEquals("Test Title", event.getTitle());
        System.out.println(" Test Constructor: Passed");
    }

    @Test
    public void testCancelEvent() {
        Event event = new Event("Match", "2024-01-01", "Desc", 1);
        event.cancel();
        assertTrue(event.isCancelled());
        System.out.println(" Test Cancel: Passed");
    }

    @Test
    public void testEventDetails() {
        Event event = new Event("Party", "2024-12-31", "Rev", 3);
        assertEquals(3, event.getPriority());
        System.out.println(" Test Details: Passed");
    }
    // Asta face să apară butonul de Run chiar dacă ești în folderul greșit


    public static void main(String[] args) {
        EventTest tester = new EventTest();
        try {
            System.out.println(" RULARE TESTE MANUALE ");
            tester.testEventConstructor();
            tester.testCancelEvent();
            tester.testEventDetails();
            System.out.println("----------------------------");
            System.out.println(" TOATE TESTELE AU TRECUT! ");
        } catch (Throwable e) {
            System.out.println(" EROARE: Un test a picat!");
            e.printStackTrace();
        }
    }
}