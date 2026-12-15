package ru.edu.pr12;

public class ChannelFactory {
    public NotificationChannel get(ChannelType t) {
        if (t == null) {
            throw new IllegalArgumentException("ChannelType must not be null");
        }
        switch (t) {
            case EMAIL:
                return new EmailChannel();
            case SMS:
                return new SmsChannel();
            case INTERNAL:
                return new InternalChannel();
            default:
                throw new IllegalArgumentException("Unsupported channel: " + t);
        }
    }
}
