package football.information.modai.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;


public class DateUtil {
    // Method to get today's date in YYYY-MM-DD format
    public static String getCurrentDate() {
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return today.format(formatter);
    }

    public static String getTomorrowDate() {
        LocalDate tomorrow = LocalDate.now().plusDays(1); // Add 1 day
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return tomorrow.format(formatter);
    }

    public static String formatDateToString(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(date);
    }

    public static String formatDate(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("HH:mm 'on' MMMM d, yyyy");
        return formatter.format(date);
    }

    public static Date getDate(String string) {
        OffsetDateTime offsetDateTime = OffsetDateTime.parse(
                string, DateTimeFormatter.ISO_OFFSET_DATE_TIME
        );
        // Convert to java.util.Date
        return Date.from(offsetDateTime.toInstant());
    }

    /**
     * Converts a date string in the format "yyyy-MM-dd" to a java.util.Date object.
     *
     * @param dateString The date string to be converted.
     * @return A java.util.Date object representing the parsed date.
     * @throws ParseException If the date string is not in the expected format.
     */
    public static Date convertToDate(String dateString) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        return formatter.parse(dateString);
    }
}
