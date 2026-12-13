package wildliferescue.model;

/** Anything that can be written to a CSV file as one line. */
public interface CsvRecord {
    String toCsvLine();
}
