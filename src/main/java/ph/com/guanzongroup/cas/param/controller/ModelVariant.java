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
import ph.com.guanzongroup.cas.param.model.Model_Model_Variant;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Variant of a model: its color, year model and selling price. */
public class ModelVariant extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Model Variant", "sVrntIDxx", "sDescript")
            .search("ID»Model»Variant»Year Model»Color", "sVrntIDxx»xModelNme»sDescript»nYearMdlx»xColorNme",
                    "a.sVrntIDxx»IFNULL(b.sDescript, '')»a.sDescript»a.nYearMdlx»IFNULL(c.sDescript, '')")
            .field(FormField.text("sVrntIDxx", "Model variant ID").readOnly())
            .field(FormField.text("sDescript", "Description").required("Description must not be empty."))
            .field(FormField.lookup("sModelIDx", "Model", Lookup.of("Model", "sModelIDx", "sDescript", "ID»Model"))
                    .required("Model must not be empty."))
            .field(FormField.lookup("sColorIDx", "Color", Lookup.of("Color", "sColorIDx", "sDescript", "ID»Color"))
                    .required("Color must not be empty."))
            .field(FormField.number("nYearMdlx", "Year model").wholeNumber().required("Invalid year model."))
            .field(FormField.number("nSelPrice", "Selling price"));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Model_Variant createModel() {
        return new ParamModels(poGRider).ModelVariant();
    }

    @Override
    public Model_Model_Variant getModel() {
        return (Model_Model_Variant) super.getModel();
    }

    /**
     * Searches the variants of a brand's models (all when the brand is null),
     * with the columns of cas-parameter's ModelVariant.searchRecordByModel.
     */
    public JSONObject searchRecordByModel(String value, boolean byCode, String brandId) throws SQLException, GuanzonException {
        String lsSQL = getSQ_Browse();
        if (brandId != null) {
            lsSQL = MiscUtil.addCondition(lsSQL, "b.sBrandIDx = " + SQLUtil.toSQL(brandId));
        }
        JSONObject loRow = ShowDialogFX.Search(poGRider, lsSQL, value == null ? "" : value,
                "Code»Model Name»Variant»Year Model»Color",
                "xModelCde»xModelNme»sDescript»nYearMdlx»xColorNme",
                "IFNULL(b.sModelCde, '')»IFNULL(b.sDescript, '')»a.sDescript»a.nYearMdlx»IFNULL(c.sDescript, '')",
                byCode ? 0 : 1);
        if (loRow == null) {
            return error("No record loaded.");
        }
        return remember(openPicked(loRow));
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sVrntIDxx, a.sDescript, a.nSelPrice, a.nYearMdlx, a.sModelIDx, a.sColorIDx, a.cRecdStat,"
                + " IFNULL(b.sModelCde, '') xModelCde, IFNULL(b.sDescript, '') xModelNme, IFNULL(c.sDescript, '') xColorNme"
                + " FROM Model_Variant a"
                + " LEFT JOIN Model b ON a.sModelIDx = b.sModelIDx"
                + " LEFT JOIN Color c ON a.sColorIDx = c.sColorIDx";
    }
}
