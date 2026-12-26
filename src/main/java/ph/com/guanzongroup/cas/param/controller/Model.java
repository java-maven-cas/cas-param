package ph.com.guanzongroup.cas.param.controller;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.agent.ShowDialogFX;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Model;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/**
 * Model of a brand, in the user's industry. A model may belong to a main
 * model (a model that has no main model itself, as cas-parameter's
 * searchRecordbyMainModel).
 */
public class Model extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Model", "sModelIDx", "sDescript")
            .search("ID»Description»Model Code»Mfg. Year»Brand", "sModelIDx»sDescript»sModelCde»nMfgYearx»xBrandNme",
                    "a.sModelIDx»a.sDescript»a.sModelCde»a.nMfgYearx»b.sDescript")
            .field(FormField.text("sModelIDx", "Model ID").readOnly())
            .field(FormField.lookup("sBrandIDx", "Brand", Lookup.of("Brand", "sBrandIDx", "sDescript", "ID»Brand"))
                    .required("Brand must not be empty."))
            .field(FormField.text("sModelCde", "Model code"))
            .field(FormField.text("sDescript", "Description").required("Model must not be empty."))
            .field(FormField.number("nMfgYearx", "Year model").wholeNumber().required("Year manufactured is invalid."))
            .field(FormField.lookup("sMainModl", "Main model",
                    Lookup.of("Model", "sModelIDx", "sDescript", "ID»Model").where("sMainModl = ''")))
            .field(FormField.check("cEndOfLfe", "End of life"));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Model createModel() {
        return new ParamModels(poGRider).Model();
    }

    @Override
    public Model_Model getModel() {
        return (Model_Model) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sModelIDx, a.sModelCde, a.sDescript, a.nMfgYearx, a.sMainModl, a.sBrandIDx, a.sIndstCdx,"
                + " a.cEndOfLfe, a.cRecdStat, a.sModified, a.dModified, b.sDescript xBrandNme"
                + " FROM Model a LEFT JOIN Brand b ON a.sBrandIDx = b.sBrandIDx";
    }

    /** A model is never its own main model. */
    @Override
    protected JSONObject checkLookup(FormField foField, String fsCode) {
        if ("sMainModl".equals(foField.getColumn()) && fsCode.equals(getText("sModelIDx"))) {
            return error("A model cannot be its own main model.");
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
        getModel().setValue("sIndstCdx", poGRider.getIndustry());
        return super.isEntryOkay();
    }

    /**
     * Models of an industry (all when null) with an extra SQL condition (none
     * when null), searched by model code, or by ID when byCode: as
     * cas-parameter's searchRecordbyIndustryWCondition (used by the MC promos).
     */
    public JSONObject searchRecordbyIndustryWCondition(String value, boolean byCode, String industryId, String condition) throws SQLException, GuanzonException {
        String lsSQL = getSQ_Browse();
        if (industryId != null) {
            lsSQL = MiscUtil.addCondition(lsSQL, "a.sIndstCdx = " + SQLUtil.toSQL(industryId));
        }
        if (condition != null) {
            lsSQL = MiscUtil.addCondition(lsSQL, condition);
        }
        JSONObject loRow = ShowDialogFX.Search(poGRider, lsSQL, value == null ? "" : value,
                "ID»Description»Model Code»Mfg. Year»Brand",
                "sModelIDx»sDescript»sModelCde»nMfgYearx»xBrandNme",
                "a.sModelIDx»a.sDescript»a.sModelCde»a.nMfgYearx»b.sDescript",
                byCode ? 0 : 2); //as cas-parameter: not by code = by Model Code (third column)
        if (loRow == null) {
            return error("No record loaded.");
        }
        return remember(openPicked(loRow));
    }
}
