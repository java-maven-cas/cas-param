package ph.com.guanzongroup.cas.param.form;

/** How the shared parameter screen draws and converts a field. */
public enum FieldType {
    /** One line of text. */
    TEXT,
    /** A number (formatted #,##0.00, or #,##0 when whole). */
    NUMBER,
    /** A code picked from another table; the screen shows its name. */
    LOOKUP,
    /** Yes / no, saved as "1" / "0". */
    CHECK,
    /** A date (date picker). */
    DATE,
    /** One of a fixed list of codes, shown by their labels (drop-down). */
    CHOICE,
    /** Several lines of text (remarks); takes the whole row. */
    AREA
}
