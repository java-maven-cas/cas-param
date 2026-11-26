package ph.com.guanzongroup.cas.param.form;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What a parameter's screen shows and how it is searched: the title, the key
 * column, the name column (shown in the search box), the search dialog's
 * columns and the fields in order. Each parameter controller gives its own.
 */
public final class ParamForm {

    private final String title;
    private final String keyColumn;
    private final String nameColumn;
    private String searchHeaders;
    private String searchColumns;
    private String searchCriteria;
    private final List<FormField> fields = new ArrayList<>();

    private ParamForm(String fsTitle, String fsKeyColumn, String fsNameColumn) {
        title = fsTitle;
        keyColumn = fsKeyColumn;
        nameColumn = fsNameColumn;
    }

    /** fsKeyColumn: the record's ID; fsNameColumn: what the search box shows for a loaded record. */
    public static ParamForm of(String fsTitle, String fsKeyColumn, String fsNameColumn) {
        return new ParamForm(fsTitle, fsKeyColumn, fsNameColumn);
    }

    /**
     * The search dialog: headers ("ID»Description"), result columns
     * ("sBrandIDx»sDescript") and the criteria they match ("a.sBrandIDx»a.sDescript").
     */
    public ParamForm search(String fsHeaders, String fsColumns, String fsCriteria) {
        searchHeaders = fsHeaders;
        searchColumns = fsColumns;
        searchCriteria = fsCriteria;
        return this;
    }

    public ParamForm field(FormField foField) {
        fields.add(foField);
        return this;
    }

    public String getTitle() {
        return title;
    }

    public String getKeyColumn() {
        return keyColumn;
    }

    public String getNameColumn() {
        return nameColumn;
    }

    public String getSearchHeaders() {
        return searchHeaders;
    }

    public String getSearchColumns() {
        return searchColumns;
    }

    public String getSearchCriteria() {
        return searchCriteria;
    }

    public List<FormField> getFields() {
        return Collections.unmodifiableList(fields);
    }

    /** The field of a column; null when the form has none. */
    public FormField field(String fsColumn) {
        for (FormField loField : fields) {
            if (loField.getColumn().equals(fsColumn)) {
                return loField;
            }
        }
        return null;
    }
}
