interface Cancellable {
    void cancel();
    boolean isCancelled();
    String getCancellationReason();
}