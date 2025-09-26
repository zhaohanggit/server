package com.winter.utils;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class DateUtils {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 把“几号”转成当前月和上个月的完整日期
     *
     * @param dayOfMonth 字符串，如 "28"
     * @return [0] 当前月，[1] 上个月
     */
    public static String[] currentAndLastMonth(String dayOfMonth) {
        int day = Integer.parseInt(dayOfMonth);

        YearMonth nowYm = YearMonth.now();          // 2025-09
        YearMonth lastYm = nowYm.minusMonths(1);     // 2025-08

        // 如果目标日大于当月最大日，自动取当月最后一天
        LocalDate currentDate = nowYm.atDay(Math.min(day, nowYm.lengthOfMonth()));
        LocalDate lastDate = lastYm.atDay(Math.min(day, lastYm.lengthOfMonth()));

        return new String[]{
                lastDate.format(FMT), currentDate.format(FMT)
        };
    }
}
