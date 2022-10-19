package com.github.aakumykov.yandex_disk_monitor.utils;

public class AgeUtils {

    public static long age2long(String ageString) {

        final char[] ageParts = ageString.toCharArray();

        final int amount = Integer.parseInt(String.valueOf(ageParts[0]));
        final char unit = ageParts[1];

        switch (unit) {
            case 's':
                return seconds(amount);
            case 'm':
                return minutes(amount);
            case 'h':
                return hours(amount);
            case 'd':
                return days(amount);
            case 'w':
                return weeks(amount);
            default:
                throw new IllegalArgumentException("Unknown unit: '"+unit+"'");
        }
    }


    private static long seconds(int amount) {
        return amount * 1000L;
    }

    private static long minutes(int amount) {
        return seconds(amount) * 60;
    }

    private static long hours(int amount) {
        return minutes(amount) * 60;
    }

    private static long days(int amount) {
        return hours(amount) * 24;
    }

    private static long weeks(int amount) {
        return days(amount) * 7;
    }
}
