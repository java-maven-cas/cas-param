package ph.com.guanzongroup.cas.param.controller;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.agent.services.ReferenceCache;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Branch;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/**
 * Branches (from cas-parameter's Branch). setCompanyId(...) limits the search
 * to one company, as before (05-29-2026).
 */
public class Branch extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Branch", "sBranchCd", "sBranchNm")
            .search("Code»Branch Name", "sBranchCd»sBranchNm", "a.sBranchCd»a.sBranchNm")
            .field(FormField.text("sBranchCd", "Branch code").newOnly().required("Branch code must not be empty."))
            .field(FormField.text("sBranchNm", "Branch name").required("Branch name must not be empty."))
            .field(FormField.text("sDescript", "Description"))
            .field(FormField.lookup("sCompnyID", "Company", Lookup.of("Company", "sCompnyID", "sCompnyNm", "ID»Company")))
            .field(FormField.lookup("sIndstCdx", "Industry", Lookup.of("Industry", "sIndstCdx", "sDescript", "ID»Industry")))
            .field(FormField.text("sAddressx", "Address"))
            .field(FormField.lookup("sTownIDxx", "Town / city", Lookup.of("TownCity", "sTownIDxx", "sTownName", "ID»Town")));

    private String psCompany = "";

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Branch createModel() {
        return new ParamModels(poGRider).Branch();
    }

    @Override
    public Model_Branch getModel() {
        return (Model_Branch) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sBranchCd, a.sBranchNm, a.sDescript, a.sCompnyID, a.sIndstCdx, a.sAddressx, a.sTownIDxx, a.cRecdStat FROM Branch a";
    }

    /** Only the branches of this company in the search ("" all). */
    public void setCompanyId(String fsValue) {
        psCompany = fsValue;
    }

    @Override
    public JSONObject searchRecord(String fsValue, boolean fbByCode) throws SQLException, GuanzonException {
        return searchWhere(fsValue, fbByCode,
                psCompany == null || psCompany.isEmpty() ? null : "a.sCompnyID = " + SQLUtil.toSQL(psCompany));
    }

    @Override
    protected void saveComplete() {
        super.saveComplete();
        //the lazy Branch() accessors serve repeat lookups from ReferenceCache
        ReferenceCache.invalidate("Branch", getModel().getBranchCode());
    }
}
