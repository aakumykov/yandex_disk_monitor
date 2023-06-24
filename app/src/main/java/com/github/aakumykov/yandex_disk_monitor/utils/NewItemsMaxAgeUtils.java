package com.github.aakumykov.yandex_disk_monitor.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NewItemsMaxAgeUtils {

    private static final String AGE_PARSE_REGEX = "^(\\d+)([a-z]+)$";

    public static long age2long(String ageString) {

        final String inputString = ageString.trim();
        final Pattern pattern = Pattern.compile(AGE_PARSE_REGEX);
        final Matcher matcher = pattern.matcher(inputString);

        if (!matcher.find() && 2 != matcher.groupCount())
            throw new IllegalArgumentException("Некорректная строка с '"+inputString+"'");

        final int amount = Integer.parseInt(matcher.group(1));
        final char unit = matcher.group(2).charAt(0);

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
