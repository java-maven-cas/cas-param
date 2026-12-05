package ph.com.guanzongroup.cas.param.controller;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Banks_Branch;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Branch of a bank. */
public class BanksBranch extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Bank Branch", "sBrBankID", "sBrBankNm")
            .search("ID»Branch»Branch Code»Bank", "sBrBankID»sBrBankNm»sBrBankCD»xBankName",
                    "a.sBrBankID»a.sBrBankNm»a.sBrBankCD»IFNULL(b.sBankName, '')")
            .field(FormField.text("sBrBankID", "Branch bank ID").readOnly())
            .field(FormField.lookup("sBankIDxx", "Bank", Lookup.of("Banks", "sBankIDxx", "sBankName", "ID»Bank")).required("Bank must not be empty."))
            .field(FormField.text("sBrBankCD", "Branch code").required("Branch Bank Code must not be empty."))
            .field(FormField.text("sBrBankNm", "Branch name").required("Branch Bank Name must not be empty."))
            .field(FormField.text("sContactP", "Contact person").required("Contact person must not be empty."))
            .field(FormField.text("sAddressx", "Address").required("Address must not be empty."))
            .field(FormField.lookup("sTownIDxx", "Town", Lookup.of("TownCity", "sTownIDxx", "sTownName", "ID»Town")).required("Town must not be empty."))
            .field(FormField.text("sTelNoxxx", "Telephone no.").required("Telephone must not be empty."))
            .field(FormField.text("sFaxNoxxx", "Fax no.").required("Fax No must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Banks_Branch createModel() {
        return new ParamModels(poGRider).BanksBranch();
    }

    @Override
    public Model_Banks_Branch getModel() {
        return (Model_Banks_Branch) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sBrBankID, a.sBrBankNm, a.sBrBankCD, a.sBankIDxx, a.cRecdStat, a.sModified, a.dModified, IFNULL(b.sBankName, '') xBankName FROM Banks_Branches a LEFT JOIN Banks b ON a.sBankIDxx = b.sBankIDxx";
    }

    /**
     * Searches the branches of one bank (all banks when empty), as
     * cas-parameter's BanksBranch.searchRecord(value, bankID, byCode). The
     * record status filter now applies too (cas-parameter dropped it when a
     * bank was given, so inactive branches could be picked).
     */
    public JSONObject searchRecord(String value, String bankID, boolean byCode) throws SQLException, GuanzonException {
        return searchWhere(value, byCode,
                bankID == null || bankID.isEmpty() ? null : "a.sBankIDxx = " + SQLUtil.toSQL(bankID));
    }
}
