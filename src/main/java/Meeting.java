// Class D: Meeting - implements Cancellable
class Meeting implements Cancellable, Comparable<Meeting> {
    private String meetingTitle;
    private String location;
    private boolean cancelled;
    private String cancellationReason;
    private int duration; // in minutes

    public Meeting(String meetingTitle, String location, int duration) {
        this.meetingTitle = meetingTitle;
        this.location = location;
        this.cancelled = false;
        this.cancellationReason = "";
        this.duration = duration;
    }

    public Meeting(String meetingTitle, String location) {
        this(meetingTitle, location, 60); // default 60 minutes
    }

    @Override
    public void cancel() {
        this.cancelled = true;
        this.cancellationReason = "Meeting cancelled";
        System.out.println("Meeting '" + meetingTitle + "' has been cancelled");
    }

    public void cancel(String reason) {
        this.cancelled = true;
        this.cancellationReason = reason;
        System.out.println("Meeting '" + meetingTitle + "' cancelled: " + reason);
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public String getCancellationReason() {
        return cancellationReason;
    }

    public String getMeetingTitle() {
        return meetingTitle;
    }

    public String getLocation() {
        return location;
    }

    public int getDuration() {
        return duration;
    }

    @Override
    public int compareTo(Meeting other) {
        // First compare by duration
        int durationComparison = Integer.compare(this.duration, other.duration);
        if (durationComparison != 0) {
            return durationComparison;
        }
        // If durations are equal, compare by title
        return this.meetingTitle.compareTo(other.meetingTitle);
    }
}