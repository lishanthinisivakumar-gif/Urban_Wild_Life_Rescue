package wildliferescue.model;

public interface CsvRecord {
    String toCsvLine();

    /** Removes the characters used as separators. */
    static String clean(String text) {
        return text == null ? "" : text.replaceAll("[,;\\r\\n]+", " ").trim();
    }

    static String joinList(java.util.List<String> items) {
        return String.join(";", items.stream().map(CsvRecord::clean).toList());
    }
}
