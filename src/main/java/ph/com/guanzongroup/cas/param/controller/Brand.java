package ph.com.guanzongroup.cas.param.controller;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Brand;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Brand: a brand of the user's industry (as cas-parameter: the industry is always the user's). */
public class Brand extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Brand", "sBrandIDx", "sDescript")
            .search("ID»Description»Industry", "sBrandIDx»sDescript»xIndstDsc", "a.sBrandIDx»a.sDescript»b.sDescript")
            .field(FormField.text("sBrandIDx", "Brand ID").readOnly())
            .field(FormField.text("sDescript", "Description").required("Description must not be empty.").maxLength(50))
            .field(FormField.lookup("sIndstCdx", "Industry", Lookup.of("Industry", "sIndstCdx", "sDescript", "Code»Industry"))
                    .readOnly().required("Industry must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Brand createModel() {
        return new ParamModels(poGRider).Brand();
    }

    @Override
    public Model_Brand getModel() {
        return (Model_Brand) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sBrandIDx, a.sDescript, a.sIndstCdx, a.cRecdStat, a.sModified, a.dModified, b.sDescript xIndstDsc"
                + " FROM Brand a LEFT JOIN Industry b ON a.sIndstCdx = b.sIndstCdx";
    }

    /**
     * Searches the brands of an industry (all industries when null), as
     * cas-parameter's Brand.searchRecord(value, byCode, industryCode): the
     * result also carries the picked "sBrandIDx".
     */
    public JSONObject searchRecord(String value, boolean byCode, String industryCode) throws SQLException, GuanzonException {
        JSONObject loJSON = searchWhere(value, byCode,
                industryCode == null ? null : "a.sIndstCdx = " + SQLUtil.toSQL(industryCode));
        if ("success".equals(loJSON.get("result"))) {
            loJSON.put("sBrandIDx", getModel().getBrandId());
        }
        return loJSON;
    }

    /** A new brand belongs to the user's industry. */
    @Override
    public JSONObject newRecord() throws SQLException, GuanzonException {
        JSONObject loJSON = super.newRecord();
        if ("success".equals(loJSON.get("result"))) {
            getModel().setIndustryCode(poGRider.getIndustry());
        }
        return loJSON;
    }

    @Override
    public JSONObject isEntryOkay() throws SQLException {
        getModel().setIndustryCode(poGRider.getIndustry());
        return super.isEntryOkay();
    }
}
