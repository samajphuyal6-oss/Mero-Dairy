package com.example.utils

import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

object NepaliDateUtils {

    // Nepalese month names in English and Devanagari (Nepali script)
    val MONTHS_EN = listOf(
        "Baisakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
        "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    )

    val MONTHS_NE = listOf(
        "वैशाख", "जेठ", "असार", "साउन", "भदौ", "असोज",
        "कात्तिक", "मंसिर", "पुस", "माघ", "फागुन", "चैत"
    )

    val DAYS_NE = listOf(
        "आइतबार", "सोमबार", "मङ्गलबार", "बुधबार", "बिहीबार", "शुक्रबार", "शनिबार"
    )

    // Nepali numbers map
    private val NEPALI_DIGITS = mapOf(
        '0' to '०', '1' to '१', '2' to '२', '3' to '३', '4' to '४',
        '5' to '५', '6' to '६', '7' to '७', '8' to '८', '9' to '९'
    )

    fun toNepaliNumbers(input: String): String {
        return input.map { NEPALI_DIGITS[it] ?: it }.joinToString("")
    }

    fun toNepaliNumbers(input: Number): String {
        return toNepaliNumbers(input.toString())
    }

    // Reference point: 2023-04-14 (Gregorian AD) corresponds to 2080-01-01 (Bikram Sambat BS)
    private const val REF_YEAR_AD = 2023
    private const val REF_MONTH_AD = 3 // April is 3 in 0-indexed values
    private const val REF_DAY_AD = 14
    private const val REF_YEAR_BS = 2080

    // Month days map for BS years 2080 through 2086
    private val BS_MONTH_DAYS = mapOf(
        2080 to listOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2081 to listOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 30, 30),
        2082 to listOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 30),
        2083 to listOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2084 to listOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 30),
        2085 to listOf(31, 31, 32, 31, 31, 30, 30, 30, 29, 30, 30, 30),
        2086 to listOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 30)
    )

    /**
     * Converts a Java Date into a Bikram Sambat Date
     */
    fun getNepaliDate(date: Date = Date()): String {
        val calTarget = Calendar.getInstance().apply { time = date }
        
        // Zero hours, minutes, seconds for clean day comparison
        calTarget.set(Calendar.HOUR_OF_DAY, 12)
        calTarget.set(Calendar.MINUTE, 0)
        calTarget.set(Calendar.SECOND, 0)
        calTarget.set(Calendar.MILLISECOND, 0)

        val calRef = Calendar.getInstance().apply {
            set(REF_YEAR_AD, REF_MONTH_AD, REF_DAY_AD, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val msDiff = calTarget.timeInMillis - calRef.timeInMillis
        val daysDiff = TimeUnit.MILLISECONDS.toDays(msDiff)

        if (daysDiff < 0) {
            // Out of supported range, return fallback
            return "2080-01-01"
        }

        var remainingDays = daysDiff
        var bsYear = REF_YEAR_BS
        var bsMonth = 1 // 1-indexed (Baisakh)
        var bsDay = 1

        while (true) {
            val monthLengths = BS_MONTH_DAYS[bsYear] ?: listOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 30)
            val daysInCurrentMonth = monthLengths[bsMonth - 1] - (if (bsYear == REF_YEAR_BS && bsMonth == 1 && bsDay == 1) 0 else 0)

            val monthRemainder = daysInCurrentMonth - bsDay
            if (remainingDays >= monthRemainder + 1) {
                remainingDays -= (monthRemainder + 1)
                bsDay = 1
                bsMonth++
                if (bsMonth > 12) {
                    bsMonth = 1
                    bsYear++
                }
            } else {
                bsDay += remainingDays.toInt()
                break
            }
        }

        // Format as YYYY-MM-DD
        return String.format("%04d-%02d-%02d", bsYear, bsMonth, bsDay)
    }

    /**
     * Formats custom date standard (e.g., "2083-02-08" -> "२०८३ जेठ ८ / 2083 Jestha 8")
     */
    fun formatNepaliDateString(nepaliDateStr: String, useNepaliFont: Boolean = true): String {
        try {
            val parts = nepaliDateStr.split("-")
            if (parts.size != 3) return nepaliDateStr
            val year = parts[0].toInt()
            val month = parts[1].toInt()
            val day = parts[2].toInt()

            if (month in 1..12) {
                return if (useNepaliFont) {
                    val yearNep = toNepaliNumbers(year)
                    val monthNep = MONTHS_NE[month - 1]
                    val dayNep = toNepaliNumbers(day)
                    "$monthNep $dayNep, $yearNep"
                } else {
                    val monthEng = MONTHS_EN[month - 1]
                    "$monthEng $day, $year"
                }
            }
        } catch (_: Exception) {}
        return nepaliDateStr
    }
}
