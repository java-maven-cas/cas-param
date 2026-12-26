package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_TownCity;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Town or city of a province. */
public class TownCity extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Town / City", "sTownIDxx", "sTownName")
            .search("ID»Town»Province»Zip Code»Municipal Code", "sTownIDxx»sTownName»xProvName»sZippCode»sMuncplCd",
                    "a.sTownIDxx»a.sTownName»IFNULL(b.sDescript, '')»a.sZippCode»a.sMuncplCd")
            .field(FormField.text("sTownIDxx", "Town ID").readOnly())
            .field(FormField.text("sTownName", "Town name").required("Town must not be empty."))
            .field(FormField.lookup("sProvIDxx", "Province", Lookup.of("Province", "sProvIDxx", "sDescript", "ID»Province")).required("Province must not be empty."))
            .field(FormField.text("sZippCode", "Zip code"))
            .field(FormField.text("sMuncplCd", "Municipal code"));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_TownCity createModel() {
        return new ParamModels(poGRider).TownCity();
    }

    @Override
    public Model_TownCity getModel() {
        return (Model_TownCity) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sTownIDxx, a.sTownName, a.sZippCode, a.sProvIDxx, a.sMuncplCd, a.cRecdStat, a.sModified, a.dModified, IFNULL(b.sDescript, '') xProvName FROM TownCity a LEFT JOIN Province b ON a.sProvIDxx = b.sProvIDxx";
    }

    /** Searches the towns of one province (null: all), as cas-parameter's searchRecord(value, byCode, id). */
    public org.json.simple.JSONObject searchRecord(String fsValue, boolean fbByCode, String fsProvinceId) throws java.sql.SQLException, ph.com.guanzongroup.appdriver.base.GuanzonException {
        return searchWhere(fsValue, fbByCode, fsProvinceId == null ? null : "a.sProvIDxx = " + ph.com.guanzongroup.appdriver.base.SQLUtil.toSQL(fsProvinceId));
    }
}
