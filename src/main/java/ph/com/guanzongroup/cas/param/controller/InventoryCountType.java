package ph.com.guanzongroup.cas.param.controller;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Inventory_Count_Type;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/**
 * Inventory count type: how often a department counts and what it includes
 * (as cas-parameter's InventoryCountType).
 *
 * <ul>
 * <li>Only audit-level users, or employees of departments 034, 026 and A008,
 * may open it.</li>
 * <li>Update, activate and deactivate need an audit-level officer; a type
 * already used by an inventory count can't be updated.</li>
 * <li>Anyone who may open it may save (no system administrator rule).</li>
 * </ul>
 */
public class InventoryCountType extends ParamRecord {

    /** Included filter for every item: no sample quantity needed. */
    static final String ALL_ITEMS = "AI";

    private static final ParamForm FORM = ParamForm.of("Inventory Count Type", "sInvCtrID", "sDescript")
            .search("ID»Description", "sInvCtrID»sDescript", "a.sInvCtrID»a.sDescript")
            .field(FormField.text("sInvCtrID", "Count type ID").readOnly())
            .field(FormField.text("sDescript", "Description").required("Description must not be empty."))
            .field(FormField.lookup("sDeptIDxx", "Department", Lookup.of("Department", "sDeptIDxx", "sDeptName", "ID»Department")))
            .field(FormField.choice("cPeriodxx", "Period", "M", "Monthly", "S", "Semi-Annual", "A", "Annual", "X", "On Demand"))
            .field(FormField.choice("sIncluded", "Include", ALL_ITEMS, "All Items", "BB", "Bins", "RX", "Random", "C", "By Classification")
                    .required("Included filter must not be empty."))
            .field(FormField.number("nQuantity", "Sample quantity").wholeNumber())
            .field(FormField.check("cAllowBFw", "Balance forward"));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Inventory_Count_Type createModel() {
        return new ParamModels(poGRider).InventoryCountType();
    }

    @Override
    public Model_Inventory_Count_Type getModel() {
        return (Model_Inventory_Count_Type) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sInvCtrID, a.sDescript, a.sDeptIDxx, a.cRecdStat FROM Inventory_Count_Type a";
    }

    @Override
    protected int saveLevel() {
        return 0;
    }

    /**
     * Audit-level users, or employees of the inventory departments (034, 026,
     * A008). Fixed from cas-parameter: an audit-level user without an
     * employee number was refused.
     */
    @Override
    public JSONObject canOpen() throws SQLException {
        if (poGRider.getUserLevel() >= UserRight.AUDIT) {
            return success();
        }
        String lsEmployee = poGRider.getEmployeeNo();
        if (lsEmployee == null || lsEmployee.trim().isEmpty()) {
            return error("Invalid User ID. Please inform MIS Dept. for Account configuration.");
        }
        boolean lbAllowed = exists("SELECT a.sClientID"
                + " FROM Client_Master a"
                + " LEFT JOIN Employee_Master001 b ON a.sClientID = b.sEmployID"
                + " WHERE b.sDeptIDxx IN ('034', '026', 'A008')"
                + " AND b.sEmployID = " + SQLUtil.toSQL(lsEmployee));
        return lbAllowed ? success() : error("User is not authorized to use this system.");
    }

    /** A sample quantity unless every item is counted. */
    @Override
    protected JSONObject validate() {
        if (!ALL_ITEMS.equals(getText("sIncluded"))) {
            try {
                if (Integer.parseInt(getText("nQuantity").isEmpty() ? "0" : getText("nQuantity")) <= 0) {
                    return error("Quantity must not be 0.");
                }
            } catch (NumberFormatException ex) {
                return error("Quantity must not be 0.");
            }
        }
        return success();
    }

    @Override
    public JSONObject newRecord() throws SQLException, GuanzonException {
        JSONObject loJSON = super.newRecord();
        if ("success".equals(loJSON.get("result"))) {
            getModel().setValue("sIndstCdx", poGRider.getIndustry());
        }
        return loJSON;
    }

    @Override
    public JSONObject isEntryOkay() throws SQLException {
        if (getText("sIndstCdx").isEmpty()) {
            getModel().setValue("sIndstCdx", poGRider.getIndustry());
        }
        return super.isEntryOkay();
    }

    /** Needs an audit-level officer, and the type must not be used by an inventory count yet. */
    @Override
    public JSONObject updateRecord() {
        try {
            JSONObject loJSON = auditApproval();
            if (!"success".equals(loJSON.get("result"))) {
                return loJSON;
            }
            if (exists("SELECT sInvCtrID FROM Inventory_Count_Master"
                    + " WHERE sInvCtrID = " + SQLUtil.toSQL(getText("sInvCtrID")) + " LIMIT 1")) {
                return error("User is not allowed to update Inventory Type Count. Rule's is already used in Transaction");
            }
        } catch (SQLException | GuanzonException ex) {
            return error(ex.getMessage());
        }
        return super.updateRecord();
    }

    @Override
    public JSONObject activateRecord() throws SQLException, GuanzonException {
        JSONObject loJSON = auditApproval();
        return "success".equals(loJSON.get("result")) ? super.activateRecord() : loJSON;
    }

    @Override
    public JSONObject deactivateRecord() throws SQLException, GuanzonException {
        JSONObject loJSON = auditApproval();
        return "success".equals(loJSON.get("result")) ? super.deactivateRecord() : loJSON;
    }

    /** Below audit level: an approving officer of audit level or above. */
    private JSONObject auditApproval() throws SQLException, GuanzonException {
        return seekApproval(UserRight.AUDIT - 1);
    }
}
