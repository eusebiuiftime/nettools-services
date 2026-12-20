package dev.eusebiu.nettools.event;

public record TemporaryPasswordEvent(
        String email,
        String temporaryPassword,
        int minutes
) {
    @Override
    public String toString() {
        return "TemporaryPasswordEvent[minutes=" + minutes + "]";
    }
}
