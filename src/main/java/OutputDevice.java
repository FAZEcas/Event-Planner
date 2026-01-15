import java.io.*;

public class OutputDevice implements AutoCloseable {
    private OutputStream outputStream;
    private PrintWriter writer;

    public OutputDevice(OutputStream outputStream) {
        this.outputStream = outputStream;
        this.writer = new PrintWriter(outputStream, true);
    }

    public void writeLine(String text) {
        try {
            writer.println(text);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void writeEvent(Event event) {
        try {
            writer.println(event.getTitle() + "," + event.getDate() + "," +
                          event.getDescription() + "," + event.getPriority() + "," +
                          event.isCancelled());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void close() {
        if (writer != null) {
            writer.close();
        }
    }
}