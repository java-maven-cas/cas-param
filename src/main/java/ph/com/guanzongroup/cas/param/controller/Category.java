package ph.com.guanzongroup.cas.param.controller;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Category;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Category of the user's industry (as cas-parameter: the industry is always the user's), with its inventory type. */
public class Category extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Category", "sCategrCd", "sDescript")
            .search("ID»Description»Industry»Inv. Type", "sCategrCd»sDescript»xIndstDsc»xInvTypNm",
                    "a.sCategrCd»a.sDescript»b.sDescript»c.sDescript")
            .field(FormField.text("sCategrCd", "Category code").readOnly().required("Category must not be empty."))
            .field(FormField.text("sDescript", "Description").required("Description must not be empty."))
            .field(FormField.lookup("sIndstCdx", "Industry", Lookup.of("Industry", "sIndstCdx", "sDescript", "ID»Industry")).readOnly())
            .field(FormField.lookup("sInvTypCd", "Inventory type", Lookup.of("Inv_Type", "sInvTypCd", "sDescript", "ID»Inventory Type")));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Category createModel() {
        return new ParamModels(poGRider).Category();
    }

    @Override
    public Model_Category getModel() {
        return (Model_Category) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sCategrCd, a.sDescript, a.sIndstCdx, a.sInvTypCd, a.cRecdStat, b.sDescript xIndstDsc, c.sDescript xInvTypNm"
                + " FROM Category a"
                + " LEFT JOIN Industry b ON a.sIndstCdx = b.sIndstCdx"
                + " LEFT JOIN Inv_Type c ON a.sInvTypCd = c.sInvTypCd";
    }

    /** Categories of one industry, as cas-parameter's Category.searchRecord(value, byCode, industryCode). */
    public JSONObject searchRecord(String value, boolean byCode, String industryCode) throws SQLException, GuanzonException {
        return searchWhere(value, byCode, "a.sIndstCdx = " + ph.com.guanzongroup.appdriver.base.SQLUtil.toSQL(industryCode));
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
        getModel().setValue("sIndstCdx", poGRider.getIndustry());
        return super.isEntryOkay();
    }
}
