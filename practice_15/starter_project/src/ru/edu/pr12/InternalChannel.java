package ru.edu.pr12;

public class InternalChannel implements NotificationChannel {

    // Вариант 10 (Часть А): непустой, начинается с буквы и содержит только буквы и цифры
    @Override
    public boolean supports(NotificationRequest r) {
        if (r == null || r.recipient() == null || r.recipient().isBlank()) {
            return false;
        }
        String id = r.recipient();
        if (!Character.isLetter(id.charAt(0))) {
            return false;
        }
        for (int i = 1; i < id.length(); i++) {
            if (!Character.isLetterOrDigit(id.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "internal");
    }
}
