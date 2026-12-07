import java.io.IOException;

// This small helper reads one line from the saved data file.
final class CsvLineReader {
    private final String line;
    private int position;

    CsvLineReader(String line) {
        this.line = line;
    }

    // Counts how many values are separated by commas.
    int fieldCount() {
        int fields = 1;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == ',') fields++;
        }
        return fields;
    }

    // Returns the next value from the line.
    String nextField() throws IOException {
        if (position > line.length()) throw new IOException("Missing field in the data file.");
        int separator = line.indexOf(',', position);
        if (separator < 0) {
            String field = line.substring(position);
            position = line.length() + 1;
            return field;
        }
        String field = line.substring(position, separator);
        position = separator + 1;
        return field;
    }
}
