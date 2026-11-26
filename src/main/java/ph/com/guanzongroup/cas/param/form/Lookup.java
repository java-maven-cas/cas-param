package ph.com.guanzongroup.cas.param.form;

/**
 * A lookup field's search: the table it picks from, its code and name
 * columns, and the search dialog's SQL and columns (ShowDialogFX.Search).
 */
public final class Lookup {

    private final String table;
    private final String codeColumn;
    private final String nameColumn;
    private final String headers;
    private final String condition;

    private Lookup(String fsTable, String fsCodeColumn, String fsNameColumn, String fsHeaders, String fsCondition) {
        table = fsTable;
        codeColumn = fsCodeColumn;
        nameColumn = fsNameColumn;
        headers = fsHeaders;
        condition = fsCondition;
    }

    /**
     * Active rows of a table, searched by name; headers like "ID»Name".
     * The search SQL is "SELECT code, name FROM table WHERE cRecdStat = '1'".
     */
    public static Lookup of(String fsTable, String fsCodeColumn, String fsNameColumn, String fsHeaders) {
        return new Lookup(fsTable, fsCodeColumn, fsNameColumn, fsHeaders, null);
    }

    /** The same lookup, only rows matching an extra condition ("sMainModl = ''"). */
    public Lookup where(String fsCondition) {
        return new Lookup(table, codeColumn, nameColumn, headers, fsCondition);
    }

    public String getTable() {
        return table;
    }

    public String getCodeColumn() {
        return codeColumn;
    }

    public String getNameColumn() {
        return nameColumn;
    }

    /** The fixed extra condition; null when none. */
    public String getCondition() {
        return condition;
    }

    public String getSearchSql() {
        return getSearchSql(null);
    }

    /** The search SQL with one more condition (from the record, e.g. its industry); null or "" for none. */
    public String getSearchSql(String fsMoreCondition) {
        StringBuilder loSQL = new StringBuilder("SELECT ").append(codeColumn).append(", ").append(nameColumn)
                .append(" FROM ").append(table).append(" WHERE cRecdStat = '1'");
        if (condition != null && !condition.isEmpty()) {
            loSQL.append(" AND (").append(condition).append(")");
        }
        if (fsMoreCondition != null && !fsMoreCondition.isEmpty()) {
            loSQL.append(" AND (").append(fsMoreCondition).append(")");
        }
        return loSQL.toString();
    }

    /** Search dialog headers ("ID»Name"). */
    public String getHeaders() {
        return headers;
    }

    /** Search dialog columns and criteria ("code»name"). */
    public String getColumns() {
        return codeColumn + "»" + nameColumn;
    }

    /** SQL reading the name of one code, for showing a loaded record. */
    public String nameSql(String fsQuotedCode) {
        return "SELECT " + nameColumn + " FROM " + table + " WHERE " + codeColumn + " = " + fsQuotedCode;
    }
}
