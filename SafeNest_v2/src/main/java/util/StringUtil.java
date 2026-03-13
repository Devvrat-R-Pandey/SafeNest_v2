package util;

/**
 * Utility methods for String manipulation.
 * Demonstrates: String methods, StringBuilder, StringBuffer (rubric).
 */
public class StringUtil {

    private StringUtil() {}

    /** Trims and capitalises first letter using StringBuilder. */
    public static String cleanSentence(String input) {
        if (input == null) return "";
        String trimmed = input.trim();
        if (trimmed.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(trimmed);
        sb.setCharAt(0, Character.toUpperCase(sb.charAt(0)));
        return sb.toString();
    }

    /** Case-insensitive contains check. */
    public static boolean containsIgnoreCase(String source, String keyword) {
        if (source == null || keyword == null) return false;
        return source.toLowerCase().contains(keyword.toLowerCase());
    }

    /** True if string is null or blank. */
    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /**
     * Formats an alert summary row using StringBuffer (thread-safe string building).
     */
    public static String formatRow(int id, String sender, String location, String status) {
        StringBuffer buf = new StringBuffer();
        buf.append(String.format("%-4d", id));
        buf.append(" | ");
        buf.append(String.format("%-15s", sender.length() > 15
                ? sender.substring(0, 12) + "..." : sender));
        buf.append(" | ");
        buf.append(String.format("%-20s", location));
        buf.append(" | ");
        buf.append(status);
        return buf.toString();
    }
}
