package com.example.pr10;


import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PromoCalculator {

    public long daysUntilPromo(LocalDate currentDate, LocalDate promoDate) {
        if (currentDate == null || promoDate == null) {
            throw new IllegalArgumentException("Даты не должны быть null");
        }
        return ChronoUnit.DAYS.between(currentDate, promoDate);
    }

    public String describePromoWindow(LocalDate currentDate, LocalDate promoDate) {
        long days = daysUntilPromo(currentDate, promoDate);
        if (days > 0) {
            return "До начала акции (" + promoDate + ") осталось дней: " + days;
        } else if (days == 0) {
            return "Акция (" + promoDate + ") стартует сегодня!";
        } else {
            return "Акция (" + promoDate + ") уже прошла (" + Math.abs(days) + " дн. назад)";
        }
    }
}