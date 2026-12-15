package ru.edu.pr12;

public class NotificationService {
    private final ChannelFactory factory;

    public NotificationService(ChannelFactory factory) {
        if (factory == null) {
            throw new IllegalArgumentException("ChannelFactory must not be null");
        }
        this.factory = factory;
    }

    public NotificationResult notify(NotificationRequest r) {
        if (r == null || r.type() == null) {
            return new NotificationResult(false, "invalid type");
        }
        if (r.message() == null || r.message().isBlank()) {
            return new NotificationResult(false, "empty message");
        }
        NotificationChannel channel = factory.get(r.type());
        if (channel == null || !channel.supports(r)) {
            return new NotificationResult(false, "invalid recipient");
        }
        return channel.send(r);
    }
}
