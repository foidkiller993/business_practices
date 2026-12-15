package ru.edu.pr12;

public class EmailChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest r) {
        if (r == null || r.recipient() == null || r.recipient().isBlank()) {
            return false;
        }
        String address = r.recipient();
        if (!address.equals(address.trim())) {
            return false;
        }
        int at = address.indexOf('@');
        return at > 0 && at < address.length() - 1;
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "email delivered to " + r.recipient());
    }
}
