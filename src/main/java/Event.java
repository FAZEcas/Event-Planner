class Event implements Cancellable, Comparable<Event> {
    private String title;
    private String date;
    private String description;
    private boolean cancelled;
    private String cancellationReason;
    private int priority;

    public Event(String title, String date, String description, int priority) {
        this.title = title;
        this.date = date;
        this.description = description;
        this.cancelled = false;
        this.cancellationReason = "";
        this.priority = priority;
    }

    public Event(String title, String date, String description) {
        this(title, date, description, 2);
    }

    public String getTitle() {
        return title;
    }

    public String getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public void cancel() {
        this.cancelled = true;
        this.cancellationReason = "Event cancelled";
        System.out.println("Event '" + title + "' has been cancelled");
    }


    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public String getCancellationReason() {
        return cancellationReason;
    }

    @Override
    public int compareTo(Event other) {
        //compare by date
        int dateComparison = this.date.compareTo(other.date);
        if (dateComparison != 0) {
            return dateComparison;
        }
        //compare by priority
        return Integer.compare(this.priority, other.priority);
    }
}