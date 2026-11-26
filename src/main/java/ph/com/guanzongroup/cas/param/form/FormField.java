package ph.com.guanzongroup.cas.param.form;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One field of a parameter screen: the model column it edits, its label and
 * type, and its rules. Plain data (no JavaFX): the shared screen draws it.
 */
public final class FormField {

    private final String column;
    private final String label;
    private final FieldType type;
    private boolean required;
    private String requiredMessage;
    private boolean readOnly;
    private boolean newOnly;
    private boolean wholeNumber;
    private int maxLength;
    private Lookup lookup;
    private final Map<String, String> choices = new LinkedHashMap<>();

    private FormField(String fsColumn, String fsLabel, FieldType foType) {
        column = fsColumn;
        label = fsLabel;
        type = foType;
    }

    public static FormField text(String fsColumn, String fsLabel) {
        return new FormField(fsColumn, fsLabel, FieldType.TEXT);
    }

    public static FormField number(String fsColumn, String fsLabel) {
        return new FormField(fsColumn, fsLabel, FieldType.NUMBER);
    }

    public static FormField check(String fsColumn, String fsLabel) {
        return new FormField(fsColumn, fsLabel, FieldType.CHECK);
    }

    public static FormField date(String fsColumn, String fsLabel) {
        return new FormField(fsColumn, fsLabel, FieldType.DATE);
    }

    public static FormField area(String fsColumn, String fsLabel) {
        return new FormField(fsColumn, fsLabel, FieldType.AREA);
    }

    public static FormField lookup(String fsColumn, String fsLabel, Lookup foLookup) {
        FormField loField = new FormField(fsColumn, fsLabel, FieldType.LOOKUP);
        loField.lookup = foLookup;
        return loField;
    }

    /**
     * A drop-down of codes; faCodesAndLabels alternates code and label:
     * ("D", "Debit", "C", "Credit").
     */
    public static FormField choice(String fsColumn, String fsLabel, String... faCodesAndLabels) {
        if (faCodesAndLabels.length % 2 != 0) {
            throw new IllegalArgumentException("choice: codes and labels must come in pairs.");
        }
        FormField loField = new FormField(fsColumn, fsLabel, FieldType.CHOICE);
        for (int lnCtr = 0; lnCtr < faCodesAndLabels.length; lnCtr += 2) {
            loField.choices.put(faCodesAndLabels[lnCtr], faCodesAndLabels[lnCtr + 1]);
        }
        return loField;
    }

    /** Must not be empty on save; fsMessage is shown when it is. */
    public FormField required(String fsMessage) {
        required = true;
        requiredMessage = fsMessage;
        return this;
    }

    /** Shown but never typed in (codes the program fills). */
    public FormField readOnly() {
        readOnly = true;
        return this;
    }

    /** Typed only while adding a record (a code the user gives, kept afterwards). */
    public FormField newOnly() {
        newOnly = true;
        return this;
    }

    /** A number without decimals. */
    public FormField wholeNumber() {
        wholeNumber = true;
        return this;
    }

    /** At most this many characters (0: no limit). */
    public FormField maxLength(int fnMaxLength) {
        maxLength = fnMaxLength;
        return this;
    }

    public String getColumn() {
        return column;
    }

    public String getLabel() {
        return label;
    }

    public FieldType getType() {
        return type;
    }

    public boolean isRequired() {
        return required;
    }

    public String getRequiredMessage() {
        return requiredMessage == null ? label + " must not be empty." : requiredMessage;
    }

    public boolean isReadOnly() {
        return readOnly;
    }

    public boolean isNewOnly() {
        return newOnly;
    }

    /** Whether the user may type in it now: adding a record, or updating one. */
    public boolean isEditable(boolean fbAdding) {
        return !readOnly && (!newOnly || fbAdding);
    }

    public boolean isWholeNumber() {
        return wholeNumber;
    }

    public int getMaxLength() {
        return maxLength;
    }

    public Lookup getLookup() {
        return lookup;
    }

    /** A CHOICE field's codes and labels, in order. */
    public Map<String, String> getChoices() {
        return Collections.unmodifiableMap(choices);
    }

    /** The label of a CHOICE code ("" when unknown). */
    public String choiceLabel(String fsCode) {
        String lsLabel = choices.get(fsCode);
        return lsLabel == null ? "" : lsLabel;
    }

    /** The code of a CHOICE label ("" when unknown). */
    public String choiceCode(String fsLabel) {
        for (Map.Entry<String, String> loEntry : choices.entrySet()) {
            if (loEntry.getValue().equals(fsLabel)) {
                return loEntry.getKey();
            }
        }
        return "";
    }
}
