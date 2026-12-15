package ru.edu.pr02;

public class TimesheetAnalyzer {

    private static final int DAYS_IN_WEEK = 5;
    private static final int MAX_DAILY_HOURS = 16;
    private static final int DAILY_NORM = 8;
    private static final int WEEKLY_NORM = 40;

    // Вариант 10 (Часть А): после split допускаются окружающие пробелы (выполняется trim())
    public static int[] parseHours(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Ошибка: структура -- ожидалось 5 значений, получено null");
        }

        String[] tokens = line.split(";", -1);
        if (tokens.length != DAYS_IN_WEEK) {
            throw new IllegalArgumentException("Ошибка: структура -- ожидалось 5 значений, получено " + tokens.length);
        }

        int[] hours = new int[DAYS_IN_WEEK];
        for (int i = 0; i < DAYS_IN_WEEK; i++) {
            int pos = i + 1;
            String raw = tokens[i].trim();

            if (!raw.matches("^(0|[1-9][0-9]*)$")) {
                throw new IllegalArgumentException(
                        "Ошибка: позиция " + pos + " -- недопустимый формат \"" + raw + "\"");
            }

            int val;
            try {
                val = Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Ошибка: позиция " + pos + " -- не является целым числом \"" + raw + "\"");
            }

            if (val < 0 || val > MAX_DAILY_HOURS) {
                throw new IllegalArgumentException(
                        "Ошибка: позиция " + pos + " -- значение " + val + " вне диапазона [0, 16]");
            }

            hours[i] = val;
        }
        return hours;
    }

    public static int total(int[] hours) {
        ensureValidHours(hours);
        int sum = 0;
        for (int i = 0; i < hours.length; i++) {
            sum += hours[i];
        }
        return sum;
    }

    public static double average(int[] hours) {
        ensureValidHours(hours);
        double avg = (double) total(hours) / DAYS_IN_WEEK;
        return Math.round(avg * 100.0) / 100.0;
    }

    public static int overtimeDays(int[] hours) {
        ensureValidHours(hours);
        int count = 0;
        for (int i = 0; i < hours.length; i++) {
            if (hours[i] > DAILY_NORM) {
                count++;
            }
        }
        return count;
    }

    public static int weeklyOvertime(int[] hours) {
        ensureValidHours(hours);
        int sum = total(hours);
        return sum > WEEKLY_NORM ? sum - WEEKLY_NORM : 0;
    }

    // Вариант 10 (Часть Б): true, если в неделе нет двух подряд идущих дней со значением 0
    public static boolean addIsValidStructure(int[] hours) {
        ensureValidHours(hours);
        for (int i = 0; i < hours.length - 1; i++) {
            if (hours[i] == 0 && hours[i + 1] == 0) {
                return false;
            }
        }
        return true;
    }

    private static void ensureValidHours(int[] hours) {
        if (hours == null || hours.length != DAYS_IN_WEEK) {
            throw new IllegalArgumentException("Ошибка: массив табеля должен содержать 5 элементов");
        }
        for (int i = 0; i < hours.length; i++) {
            if (hours[i] < 0 || hours[i] > MAX_DAILY_HOURS) {
                throw new IllegalArgumentException(
                        "Ошибка: позиция " + (i + 1) + " -- значение вне диапазона [0, 16]");
            }
        }
    }
}
