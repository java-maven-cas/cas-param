package ph.com.guanzongroup.cas.param.controller;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamAction;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Account_Chart;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/**
 * Chart of accounts, as cas-parameter's AccountChart.
 *
 * <ul>
 * <li>A row is identified by account code, parent and industry
 * (Model_Account_Chart keeps the old keys, so all three may change on
 * update).</li>
 * <li>The parent is a top-level account (no parent) of the same industry,
 * never the account itself; changing the industry clears it.</li>
 * <li>Statuses: open, confirmed, deactivated, void. An open account can be
 * updated, confirmed or voided; a confirmed one deactivated. Each change
 * needs an approving officer for encoders and keeps a status history.</li>
 * <li>No system administrator rule on save (commented out in
 * cas-parameter).</li>
 * </ul>
 */
public class AccountChart extends ParamRecord {

    public static final String OPEN = "0";
    public static final String CONFIRMED = "1";
    public static final String DEACTIVATED = "2";
    public static final String VOID = "3";

    private static final ParamForm FORM = ParamForm.of("Account Chart", "sAcctCode", "sDescript")
            .search("ID»Description»GL Code»Industry", "sAcctCode»sDescript»sGLCodexx»xIndustry",
                    "a.sAcctCode»a.sDescript»a.sGLCodexx»IFNULL(b.sDescript, '')")
            .field(FormField.text("sAcctCode", "Account code").required("Account code must not be empty."))
            .field(FormField.text("sDescript", "Description").required("Description must not be empty."))
            .field(FormField.lookup("sIndstCde", "Industry", Lookup.of("Industry", "sIndstCdx", "sDescript", "ID»Industry"))
                    .required("Industry must not be empty."))
            .field(FormField.lookup("sParentCd", "Parent account",
                    Lookup.of("Account_Chart", "sAcctCode", "sDescript", "ID»Account")))
            .field(FormField.lookup("sGLCodexx", "GL code",
                    Lookup.of("Transaction_Account_Chart", "sGLCodexx", "sGLDescxx", "Code»General Ledger"))
                    .required("GL code must not be empty."))
            .field(FormField.choice("cAcctType", "Account type",
                    "A", "Asset", "L", "Liability", "O", "Owner's Equity", "R", "Revenue", "E", "Expenses")
                    .required("Account Type must not be empty."))
            .field(FormField.choice("cBalTypex", "Balance type", "D", "Debit", "C", "Credit")
                    .required("Balance Type must not be empty."))
            .field(FormField.choice("cNaturexx", "Account nature", "P", "Permanent", "T", "Temporary", "A", "Adjustment")
                    .required("Account Nature must not be empty."))
            .field(FormField.check("cIsCashxx", "Cash account"))
            .field(FormField.area("sRemarksx", "Remarks"));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Account_Chart createModel() {
        return new ParamModels(poGRider).AccountChart();
    }

    @Override
    public Model_Account_Chart getModel() {
        return (Model_Account_Chart) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sAcctCode, a.sDescript, a.sParentCd, a.sIndstCde, IFNULL(a.sGLCodexx, '') sGLCodexx, a.cRecdStat,"
                + " IFNULL(b.sDescript, '') xIndustry"
                + " FROM Account_Chart a LEFT JOIN Industry b ON a.sIndstCde = b.sIndstCdx";
    }

    @Override
    public String browseStatus() {
        return "0123";
    }

    @Override
    protected int saveLevel() {
        return 0;
    }

    /**
     * Searches the accounts of an industry and GL code (no filter when null),
     * as cas-cashflow's AccountChart.searchRecord(value, byCode, industryCode, glCode).
     */
    public JSONObject searchRecord(String value, boolean byCode, String industryCode, String glCode) throws SQLException, GuanzonException {
        String lsCondition = "";
        if (industryCode != null) {
            lsCondition = "a.sIndstCde = " + SQLUtil.toSQL(industryCode);
        }
        if (glCode != null) {
            lsCondition += (lsCondition.isEmpty() ? "" : " AND ") + "a.sGLCodexx = " + SQLUtil.toSQL(glCode);
        }
        return searchWhere(value, byCode, lsCondition);
    }

    /** Account code, parent and industry. */
    @Override
    protected JSONObject openPicked(JSONObject foRow) throws SQLException, GuanzonException {
        return openKeys(new String[]{str(foRow.get("sAcctCode")), str(foRow.get("sParentCd")), str(foRow.get("sIndstCde"))});
    }

    @Override
    protected String[] currentKeys() {
        return new String[]{getText("sAcctCode"), getText("sParentCd"), getText("sIndstCde")};
    }

    @Override
    protected JSONObject openKeys(String[] faKeys) throws SQLException, GuanzonException {
        return getModel().openRecord(faKeys[0], faKeys[1], faKeys[2]);
    }

    // =====================================================================
    // Lookups
    // =====================================================================
    /** Parents: top-level accounts of the record's industry. */
    @Override
    public String lookupCondition(FormField foField) {
        if ("sParentCd".equals(foField.getColumn())) {
            return "sIndstCde = " + SQLUtil.toSQL(getText("sIndstCde")) + " AND (sParentCd = '' OR sParentCd IS NULL)";
        }
        return null;
    }

    @Override
    public String lookupNameSql(FormField foField, String fsQuotedCode) {
        String lsSQL = super.lookupNameSql(foField, fsQuotedCode);
        if ("sParentCd".equals(foField.getColumn())) {
            lsSQL += " AND sIndstCde = " + SQLUtil.toSQL(getText("sIndstCde"));
        }
        return lsSQL;
    }

    @Override
    protected JSONObject checkLookup(FormField foField, String fsCode) {
        if ("sParentCd".equals(foField.getColumn())) {
            if (getText("sIndstCde").isEmpty()) {
                return error("Choose the industry first.");
            }
            if (fsCode.equals(getText("sAcctCode"))) {
                return error("Parent account cannot be the same as the current account.");
            }
        }
        return success();
    }

    /** A new industry clears the parent (parents belong to one industry). */
    @Override
    public JSONObject setLookup(String fsColumn, String fsCode) throws SQLException {
        String lsOldIndustry = getText("sIndstCde");
        JSONObject loJSON = super.setLookup(fsColumn, fsCode);
        if ("sIndstCde".equals(fsColumn) && "success".equals(loJSON.get("result"))
                && !lsOldIndustry.equals(getText("sIndstCde"))) {
            setText("sParentCd", "");
        }
        return loJSON;
    }

    // =====================================================================
    // Statuses
    // =====================================================================
    public JSONObject confirm() throws Exception {
        return changeStatus(CONFIRMED, "Record was already confirmed.", "Record successfully confirmed.");
    }

    public JSONObject voidRecord() throws Exception {
        return changeStatus(VOID, "Record was already voided.", "Record successfully voided.");
    }

    public JSONObject deactivate() throws Exception {
        return changeStatus(DEACTIVATED, "Record was already deactivated.", "Record successfully deactivated.");
    }

    @Override
    public boolean hasActivation() {
        return false;
    }

    @Override
    public boolean canUpdate() {
        return OPEN.equals(getStatus());
    }

    @Override
    public String statusName(String fsStatus) {
        switch (fsStatus) {
            case OPEN:
                return "OPEN";
            case CONFIRMED:
                return "CONFIRMED";
            case DEACTIVATED:
                return "DEACTIVATED";
            case VOID:
                return "VOID";
            default:
                return "UNKNOWN";
        }
    }

    @Override
    public boolean isStatusActive(String fsStatus) {
        return OPEN.equals(fsStatus) || CONFIRMED.equals(fsStatus);
    }

    @Override
    public List<ParamAction> actions() {
        List<ParamAction> laActions = new ArrayList<>();
        laActions.add(ParamAction.of("CONFIRM", "Confirm", "CHECK", "Confirm this account?",
                r -> OPEN.equals(r.getStatus()), r -> ((AccountChart) r).confirm()));
        laActions.add(ParamAction.of("VOID", "Void", "BAN", "Void this account?",
                r -> OPEN.equals(r.getStatus()), r -> ((AccountChart) r).voidRecord()));
        laActions.add(ParamAction.of("DEACTIVATE", "Deactivate", "TOGGLE_OFF", "Deactivate this account?",
                r -> CONFIRMED.equals(r.getStatus()), r -> ((AccountChart) r).deactivate()));
        return laActions;
    }

    @Override
    public boolean hasHistory() {
        return true;
    }
}
