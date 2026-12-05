package ph.com.guanzongroup.cas.param.controller;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.agent.ShowDialogFX;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Branch_Cluster;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Branch clusters (from cas-parameter's BranchCluster). */
public class BranchCluster extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Branch Cluster", "sClustrID", "sClustrDs")
            .search("ID»Cluster Name", "sClustrID»sClustrDs", "a.sClustrID»a.sClustrDs")
            .field(FormField.text("sClustrID", "Cluster ID").newOnly().required("Cluster ID must not be empty."))
            .field(FormField.text("sClustrDs", "Cluster name").required("Cluster Description must not be empty."))
            .field(FormField.lookup("sIndstCdx", "Industry", Lookup.of("Industry", "sIndstCdx", "sDescript", "ID»Industry")))
            .field(FormField.lookup("sHeadOffc", "Head office", Lookup.of("Branch", "sBranchCd", "sBranchNm", "Code»Branch")));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Branch_Cluster createModel() {
        return new ParamModels(poGRider).BranchCluster();
    }

    @Override
    public Model_Branch_Cluster getModel() {
        return (Model_Branch_Cluster) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sClustrID, a.sClustrDs, a.sIndstCdx, a.sHeadOffc, a.cRecdStat FROM Branch_Cluster a";
    }

    /** The clusters of the model's industry (opened by cluster + industry, as before). */
    @SuppressWarnings("unchecked")
    public JSONObject searchRecordbyIndustry(String value, boolean byCode) throws SQLException, GuanzonException {
        String lsIndustry = getModel().getIndustryCode();
        if (lsIndustry == null || lsIndustry.isEmpty()) {
            return error("Industry is not set.");
        }
        String lsSQL = MiscUtil.addCondition(browseSql(), "a.sIndstCdx = " + SQLUtil.toSQL(lsIndustry));
        JSONObject loRow = ShowDialogFX.Search(poGRider, lsSQL, value == null ? "" : value,
                "ID»Cluster Name", "sClustrID»sClustrDs", "a.sClustrID»a.sClustrDs", byCode ? 0 : 1);
        if (loRow == null) {
            return error("No record loaded.");
        }
        return getModel().openRecord(str(loRow.get("sClustrID")), lsIndustry);
    }
}
