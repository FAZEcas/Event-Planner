public class InvalidDateException extends Exception {
    private String invalidDate;

    public InvalidDateException(String invalidDate) {
        super("Invalid date format: " + invalidDate + ". Expected format: YYYY-MM-DD");
        this.invalidDate = invalidDate;
    }

    public String getInvalidDate() {
        return invalidDate;
    }
}