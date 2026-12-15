package ru.edu.pr12;

public class SmsChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest r) {
        if (r == null || r.recipient() == null) {
            return false;
        }
        String phone = r.recipient();
        if (phone.length() < 11 || phone.charAt(0) != '+') {
            return false;
        }
        for (int i = 1; i < phone.length(); i++) {
            if (!Character.isDigit(phone.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "sms delivered to " + r.recipient());
    }
}
