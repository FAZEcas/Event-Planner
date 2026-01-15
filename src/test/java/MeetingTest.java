import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MeetingTest {

    //  Test 1: Constructorul Principal (cu 3 parametri)
    // Cerința: "one test case for each constructor"
    @Test
    public void testFullConstructor() {
        Meeting meeting = new Meeting("Sedinta Buget", "Sala 101", 90);

        assertEquals("Sedinta Buget", meeting.getMeetingTitle()); //
        assertEquals("Sala 101", meeting.getLocation());
        assertEquals(90, meeting.getDuration());
        assertFalse(meeting.isCancelled()); // Trebuie sa fie false la inceput
    }


    @Test
    public void testDefaultConstructor() {
        Meeting meeting = new Meeting("Cafea Rapida", "Bucatarie");

        assertEquals("Cafea Rapida", meeting.getMeetingTitle());
        assertEquals(60, meeting.getDuration()); // Valoarea default
    }


    @Test
    public void testCancelSimple() {
        Meeting meeting = new Meeting("Interviu", "Online");

        meeting.cancel();

        assertTrue(meeting.isCancelled());
        assertEquals("Meeting cancelled", meeting.getCancellationReason());
    }


    @Test
    public void testCancelWithReason() {
        Meeting meeting = new Meeting("Curs Java", "Sala 2");

        meeting.cancel("Profesor bolnav");

        assertTrue(meeting.isCancelled());
        assertEquals("Profesor bolnav", meeting.getCancellationReason());
    }


    @Test
    public void testCompareTo() {
        Meeting meetingScurt = new Meeting("A", "Loc", 30);
        Meeting meetingLung = new Meeting("B", "Loc", 60);

        // Rezultatul trebuie sa fie negativ pentru ca 30 < 60
        assertTrue(meetingScurt.compareTo(meetingLung) < 0, "Meeting-ul mai scurt ar trebui sa fie 'mai mic'");
    }
}