package com.fotonhanh.constant;

public enum DayOfWeekEnum {
    MONDAY("Monday", 0),
    TUESDAY("Tuesday", 1),
    WEDNESDAY("Wednesday", 2),
    THURSDAY("Thursday", 3),
    FRIDAY("Friday", 4),
    SATURDAY("Saturday", 5),
    SUNDAY("Sunday", 6);

    private final String dayOfWeek;
    private final int numberDayOfWeek;

    DayOfWeekEnum(String dayOfWeek, int numberDayOfWeek) {
        this.dayOfWeek = dayOfWeek;
        this.numberDayOfWeek = numberDayOfWeek;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public int getNumberDayOfWeek() {
        return numberDayOfWeek;
    }

    public static String fromNumber(int number) {
        for (DayOfWeekEnum d : DayOfWeekEnum.values()) {
            if (d.numberDayOfWeek == number) {
                return d.getDayOfWeek(); // trả về String
            }
        }
        throw new IllegalArgumentException("Invalid day number: " + number);
    }
}
