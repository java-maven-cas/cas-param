package ph.com.guanzongroup.cas.param.controller;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.sql.rowset.CachedRowSet;
import ph.com.guanzongroup.appdriver.agent.ShowDialogFX;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.agent.services.Parameter;
import ph.com.guanzongroup.appdriver.agent.services.ReferenceCache;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.appdriver.constant.Logical;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FieldType;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamAction;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.form.RelatedList;

/**
 * Base of every parameter controller: one row of a reference table, edited
 * by the shared parameter screen.
 *
 * <p>
 * A parameter gives its model, its browse SQL and its form ({@link #form()});
 * this class does the rest the same way for all: the save rules (system
 * administrators only unless {@link #saveLevel()} says otherwise, the form's
 * required fields, then {@link #validate()}), the search (the form's search
 * columns over the browse SQL, filtered by record status) and the
 * ReferenceCache refresh after a save.</p>
 *
 * <p>
 * Parameters with a status workflow (Account Chart, Project, Unit Conversion)
 * turn off activation ({@link #hasActivation()}), add their buttons
 * ({@link #actions()}), name their statuses ({@link #statusName(String)}) and
 * show the status history ({@link #hasHistory()}).</p>
 */
public abstract class ParamRecord extends Parameter {

    private Model poModel;
    private String[] paLoadedKeys;

    /** The screen and search of this parameter. */
    public abstract ParamForm form();

    /** A new model for this parameter (from ParamModels). */
    protected abstract Model createModel();

    /** "SELECT ... FROM table a ..." without the record status condition (columns of table a). */
    protected abstract String browseSql();

    @Override
    public void initialize() throws SQLException, GuanzonException {
        psRecdStat = Logical.YES;
        poModel = createModel();
        super.initialize();
    }

    @Override
    public Model getModel() {
        return poModel;
    }

    // =====================================================================
    // Rules
    // =====================================================================
    /** Who may save: system administrators (as cas-parameter); 0 lets anyone. */
    protected int saveLevel() {
        return UserRight.SYSADMIN;
    }

    /**
     * Checks before the screen opens (e.g. only some departments); an error
     * message closes the screen. Default: anyone.
     */
    public JSONObject canOpen() throws SQLException {
        return success();
    }

    @Override
    public JSONObject isEntryOkay() throws SQLException {
        if (saveLevel() > 0 && poGRider.getUserLevel() < saveLevel()) {
            return error("User is not allowed to save record.");
        }
        for (FormField loField : form().getFields()) {
            if (loField.isRequired() && isMissing(loField, poModel.getValue(loField.getColumn()))) {
                return error(loField.getRequiredMessage());
            }
        }
        JSONObject loJSON = validate();
        if (!"success".equals(loJSON.get("result"))) {
            return loJSON;
        }
        poModel.setValue("sModified", poGRider.Encrypt(poGRider.getUserID()));
        poModel.setValue("dModified", poGRider.getServerDate());
        return success();
    }

    /** Empty text, or a required number that is not above 0. */
    static boolean isMissing(FormField foField, Object foValue) {
        if (isBlank(foValue)) {
            return true;
        }
        if (foField.getType() == FieldType.NUMBER) {
            try {
                return Double.parseDouble(foValue.toString()) <= 0;
            } catch (NumberFormatException ex) {
                return true;
            }
        }
        return false;
    }

    /** More rules of a parameter, after the required fields. Default: none. */
    protected JSONObject validate() throws SQLException {
        return success();
    }

    // =====================================================================
    // Search and open
    // =====================================================================
    @Override
    public String getSQ_Browse() {
        return MiscUtil.addCondition(browseSql(), statusCondition("a.cRecdStat"));
    }

    /** "a.cRecdStat IN ('0', '1')" for the statuses the search lists. */
    protected String statusCondition(String fsColumn) {
        if (psRecdStat.length() > 1) {
            StringBuilder loIn = new StringBuilder();
            for (char lcStatus : psRecdStat.toCharArray()) {
                loIn.append(", ").append(SQLUtil.toSQL(Character.toString(lcStatus)));
            }
            return fsColumn + " IN (" + loIn.substring(2) + ")";
        }
        return fsColumn + " = " + SQLUtil.toSQL(psRecdStat);
    }

    /** The record statuses the search lists ("1" active, "01" all); default active. */
    public String getRecordStatus() {
        return psRecdStat;
    }

    /** What the screen's search lists: active and inactive records. */
    public String browseStatus() {
        return "01";
    }

    /**
     * Searches with the form's columns (KwikSearch) and opens the picked
     * record. byCode: the typed text is the ID.
     */
    @Override
    public JSONObject searchRecord(String fsValue, boolean fbByCode) throws SQLException, GuanzonException {
        return searchWhere(fsValue, fbByCode, null);
    }

    /** {@link #searchRecord(String, boolean)} on rows matching one more condition (null: none). */
    protected JSONObject searchWhere(String fsValue, boolean fbByCode, String fsCondition) throws SQLException, GuanzonException {
        ParamForm loForm = form();
        String lsSQL = fsCondition == null || fsCondition.isEmpty() ? getSQ_Browse() : MiscUtil.addCondition(getSQ_Browse(), fsCondition);
        JSONObject loRow = ShowDialogFX.Search(poGRider, lsSQL, fsValue == null ? "" : fsValue,
                loForm.getSearchHeaders(), loForm.getSearchColumns(), loForm.getSearchCriteria(), fbByCode ? 0 : 1);
        if (loRow == null) {
            return error("No record loaded.");
        }
        return remember(openPicked(loRow));
    }

    /** Opens the row picked in the search. Default: by the key column. */
    protected JSONObject openPicked(JSONObject foRow) throws SQLException, GuanzonException {
        return openKeys(new String[]{str(foRow.get(form().getKeyColumn()))});
    }

    /** The keys of the record as it is now (default: the key column). */
    protected String[] currentKeys() {
        return new String[]{getText(form().getKeyColumn())};
    }

    /** Opens a record by its keys (as {@link #currentKeys()} gives them). */
    protected JSONObject openKeys(String[] faKeys) throws SQLException, GuanzonException {
        return poModel.openRecord(faKeys[0]);
    }

    /** Opens the current record again by its keys as they are now (after a save or a status change). */
    public JSONObject reopen() throws SQLException, GuanzonException {
        return remember(openKeys(currentKeys()));
    }

    /** Opens the record as it was last loaded (cancelling an update, even one that changed its keys). */
    public JSONObject reload() throws SQLException, GuanzonException {
        return paLoadedKeys == null ? error("No record loaded.") : remember(openKeys(paLoadedKeys));
    }

    @Override
    public JSONObject newRecord() throws SQLException, GuanzonException {
        paLoadedKeys = null;
        return super.newRecord();
    }

    /** Notes the keys of a record a search opened (for reopen and the edit checks). */
    protected JSONObject remember(JSONObject foJSON) {
        if (foJSON != null && "success".equals(foJSON.get("result"))) {
            paLoadedKeys = currentKeys();
        }
        return foJSON;
    }

    protected static String str(Object foValue) {
        return foValue == null ? "" : foValue.toString();
    }

    @Override
    protected void saveComplete() {
        //lookups of this record elsewhere are served from ReferenceCache: drop the old copy
        Object loKey = poModel.getValue(form().getKeyColumn());
        if (loKey != null) {
            ReferenceCache.invalidate(poModel.getTable(), loKey.toString());
        }
    }

    // =====================================================================
    // Values as the screen shows them
    // =====================================================================
    /** The record's value of a column as the screen shows it ("" for none; dates as yyyy-MM-dd). */
    public String getText(String fsColumn) {
        Object loValue = poModel.getValue(fsColumn);
        if (loValue == null) {
            return "";
        }
        if (loValue instanceof Date) {
            return new SimpleDateFormat("yyyy-MM-dd").format((Date) loValue);
        }
        return loValue.toString();
    }

    /**
     * Sets a column from the screen: a CHECK field saves "1" or "0", a
     * NUMBER field a number (blank: 0), a DATE field a date (yyyy-MM-dd;
     * blank: none), other fields the trimmed text.
     */
    public JSONObject setText(String fsColumn, String fsText) {
        FormField loField = form().field(fsColumn);
        String lsText = fsText == null ? "" : fsText.trim();
        Object loValue = lsText;
        if (loField != null && loField.getType() == FieldType.NUMBER) {
            String lsNumber = lsText.replace(",", "");
            try {
                if (lsNumber.isEmpty()) {
                    loValue = loField.isWholeNumber() ? (Object) 0 : (Object) 0.0;
                } else {
                    loValue = loField.isWholeNumber() ? (Object) Integer.parseInt(lsNumber) : (Object) Double.parseDouble(lsNumber);
                }
            } catch (NumberFormatException ex) {
                return error(loField.getLabel() + " must be a number.");
            }
        } else if (loField != null && loField.getType() == FieldType.CHECK) {
            loValue = "1".equals(lsText) || "true".equalsIgnoreCase(lsText) ? Logical.YES : Logical.NO;
        } else if (loField != null && loField.getType() == FieldType.DATE) {
            if (lsText.isEmpty()) {
                loValue = null;
            } else {
                try {
                    loValue = java.sql.Date.valueOf(LocalDate.parse(lsText));
                } catch (DateTimeParseException ex) {
                    return error(loField.getLabel() + " must be a date (yyyy-mm-dd).");
                }
            }
        }
        return poModel.setValue(fsColumn, loValue);
    }

    /** The record status column ("" when none). */
    public String getStatus() {
        return getText("cRecdStat");
    }

    // =====================================================================
    // Lookups
    // =====================================================================
    /** One more condition for a lookup's search from this record (e.g. its industry); null: none. */
    public String lookupCondition(FormField foField) {
        return null;
    }

    /** SQL reading the name of a lookup field's code (default: by the code alone). */
    public String lookupNameSql(FormField foField, String fsQuotedCode) {
        return foField.getLookup().nameSql(fsQuotedCode);
    }

    /** Sets a lookup field to a picked code after {@link #checkLookup}; blank clears it. */
    public JSONObject setLookup(String fsColumn, String fsCode) throws SQLException {
        FormField loField = form().field(fsColumn);
        if (loField != null && fsCode != null && !fsCode.isEmpty()) {
            JSONObject loJSON = checkLookup(loField, fsCode);
            if (!"success".equals(loJSON.get("result"))) {
                return loJSON;
            }
        }
        return setText(fsColumn, fsCode);
    }

    /** Refuses a picked code (e.g. a parent that is the record itself). Default: any. */
    protected JSONObject checkLookup(FormField foField, String fsCode) throws SQLException {
        return success();
    }

    // =====================================================================
    // Status, actions and the screen's extras
    // =====================================================================
    /** Whether the screen offers Activate / Deactivate (records with cRecdStat 1 / 0). */
    public boolean hasActivation() {
        return true;
    }

    /** Whether a loaded record may be updated. Default: always. */
    public boolean canUpdate() {
        return true;
    }

    /** The name of a status for the screen's chip and the history ("ACTIVE", "VOID"). */
    public String statusName(String fsStatus) {
        return Logical.YES.equals(fsStatus) ? "ACTIVE" : "INACTIVE";
    }

    /** Whether a status counts as usable (green chip); others are grey. */
    public boolean isStatusActive(String fsStatus) {
        return Logical.YES.equals(fsStatus);
    }

    /** The parameter's own buttons (Confirm, Void, ...). Default: none. */
    public List<ParamAction> actions() {
        return new ArrayList<>();
    }

    /** An action offered right after a save (e.g. "Confirm this record?"); null: none. */
    public ParamAction afterSave() {
        return null;
    }

    /** A table shown under the fields for the loaded record; null: none. */
    public RelatedList relatedList() throws SQLException {
        return null;
    }

    /** Whether the screen has a History button (Parameter_Status_History). */
    public boolean hasHistory() {
        return false;
    }

    /** Shows the record's status history (statuses named by {@link #statusName(String)}). */
    public void showHistory() throws Exception {
        CachedRowSet loRS = getStatusHistory();
        loRS.beforeFirst();
        while (loRS.next()) {
            //4th column: the status (cRefrStat); a letter for a requested status ('B' = 1)
            String lsStatus = loRS.getString(4);
            String lsName;
            if (lsStatus == null || lsStatus.isEmpty()) {
                lsName = "-";
            } else if (Character.isLetter(lsStatus.charAt(0))) {
                lsName = statusName(String.valueOf((int) lsStatus.charAt(0) - 64));
            } else {
                lsName = statusName(lsStatus);
            }
            loRS.updateString(4, lsName);
            loRS.updateRow();
        }
        String[] laEntry = entryBy();
        showStatusHistoryUI(form().getTitle(), getText(form().getKeyColumn()), laEntry[0], laEntry[1], loRS);
    }

    /** Who added the record and when (from the audit log): {name, "MM-dd-yyyy HH:mm:ss"}. */
    protected String[] entryBy() throws SQLException {
        String lsSQL = "SELECT sModified, dModified FROM xxxAuditLogMaster"
                + " WHERE sSourceNo = " + SQLUtil.toSQL(getText(form().getKeyColumn()))
                + " AND sEventNme LIKE 'ADD%NEW'"
                + " AND sRemarksx = " + SQLUtil.toSQL(poModel.getTable())
                + " ORDER BY dModified LIMIT 1";
        ResultSet loRS = poGRider.executeQuery(lsSQL);
        try {
            if (loRS != null && loRS.next()) {
                String lsUser = loRS.getString("sModified");
                Timestamp ldDate = loRS.getTimestamp("dModified");
                if (lsUser != null && !lsUser.isEmpty()) {
                    lsUser = userName(lsUser.length() > 10 ? poGRider.Decrypt(lsUser) : lsUser);
                }
                return new String[]{lsUser == null ? "" : lsUser,
                    ldDate == null ? "" : new SimpleDateFormat("MM-dd-yyyy HH:mm:ss").format(ldDate)};
            }
            return new String[]{"", ""};
        } finally {
            MiscUtil.close(loRS);
        }
    }

    /** The name of a system user. */
    protected String userName(String fsUserId) throws SQLException {
        ResultSet loRS = poGRider.executeQuery("SELECT b.sCompnyNm FROM xxxSysUser a"
                + " LEFT JOIN Client_Master b ON b.sClientID = a.sEmployNo"
                + " WHERE a.sUserIDxx = " + SQLUtil.toSQL(fsUserId));
        try {
            return loRS != null && loRS.next() && loRS.getString(1) != null ? loRS.getString(1) : "";
        } finally {
            MiscUtil.close(loRS);
        }
    }

    /**
     * Changes the record status with a status history row (as cas-parameter's
     * Confirm / Void / ... procedures): an encoder needs an approving officer.
     */
    protected JSONObject changeStatus(String fsStatus, String fsAlready, String fsDone) throws Exception {
        int lnMode = getEditMode();
        if (lnMode != EditMode.READY && lnMode != EditMode.UPDATE) {
            return error("No record loaded.");
        }
        if (fsStatus.equals(getStatus())) {
            return error(fsAlready);
        }
        JSONObject loJSON = isEntryOkay();
        if (!"success".equals(loJSON.get("result"))) {
            return loJSON;
        }
        if (!pbWthParent) {
            loJSON = seekApproval(UserRight.ENCODER);
            if (!"success".equals(loJSON.get("result"))) {
                return loJSON;
            }
        }
        loJSON = statusChange(poModel.getTable(), getText(form().getKeyColumn()), "", fsStatus, false, false);
        if (!"success".equals(loJSON.get("result"))) {
            return loJSON;
        }
        JSONObject loDone = success();
        loDone.put("message", fsDone);
        return loDone;
    }

    /**
     * Asks for an approving officer when the user's level is at or below
     * fnUpTo (ShowDialogFX.getUserApproval); the officer must be above it.
     */
    protected JSONObject seekApproval(int fnUpTo) throws SQLException, GuanzonException {
        if (poGRider.getUserLevel() > fnUpTo) {
            return success();
        }
        JSONObject loJSON = ShowDialogFX.getUserApproval(poGRider);
        if (loJSON == null || !"success".equals(loJSON.get("result"))) {
            return loJSON == null ? error("Approval cancelled.") : loJSON;
        }
        if (Integer.parseInt(loJSON.get("nUserLevl").toString()) <= fnUpTo) {
            return error("User is not an authorized approving officer.");
        }
        return success();
    }

    // =====================================================================
    // Helpers
    // =====================================================================
    static boolean isBlank(Object foValue) {
        return foValue == null || foValue.toString().trim().isEmpty();
    }

    /** True when a query finds a row. */
    protected boolean exists(String fsSQL) throws SQLException {
        ResultSet loRS = poGRider.executeQuery(fsSQL);
        try {
            return loRS != null && loRS.next();
        } finally {
            MiscUtil.close(loRS);
        }
    }

    @SuppressWarnings("unchecked")
    protected static JSONObject error(String fsMessage) {
        JSONObject loJSON = new JSONObject();
        loJSON.put("result", "error");
        loJSON.put("message", fsMessage);
        return loJSON;
    }

    @SuppressWarnings("unchecked")
    protected static JSONObject success() {
        JSONObject loJSON = new JSONObject();
        loJSON.put("result", "success");
        return loJSON;
    }
}
