package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Barangay;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Barangay of a town. */
public class Barangay extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Barangay", "sBrgyIDxx", "sBrgyName")
            .search("ID»Barangay»Town»Province", "sBrgyIDxx»sBrgyName»xTownName»xProvName",
                    "a.sBrgyIDxx»a.sBrgyName»IFNULL(b.sTownName, '')»IFNULL(c.sDescript, '')")
            .field(FormField.text("sBrgyIDxx", "Barangay ID").readOnly())
            .field(FormField.text("sBrgyName", "Barangay name").required("Barangay must not be empty."))
            .field(FormField.lookup("sTownIDxx", "Town", Lookup.of("TownCity", "sTownIDxx", "sTownName", "ID»Town")).required("Town must not be empty."))
            .field(FormField.check("cHasRoute", "Has route"))
            .field(FormField.check("cBlackLst", "Blacklisted"));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Barangay createModel() {
        return new ParamModels(poGRider).Barangay();
    }

    @Override
    public Model_Barangay getModel() {
        return (Model_Barangay) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sBrgyIDxx, a.sBrgyName, a.sTownIDxx, a.cHasRoute, a.cBlackLst, a.cRecdStat, IFNULL(b.sTownName, '') xTownName, IFNULL(c.sDescript, '') xProvName FROM Barangay a LEFT JOIN TownCity b ON a.sTownIDxx = b.sTownIDxx LEFT JOIN Province c ON b.sProvIDxx = c.sProvIDxx";
    }

    /** Searches the barangays of one town (null: all), as cas-parameter's searchRecord(value, byCode, id). */
    public org.json.simple.JSONObject searchRecord(String fsValue, boolean fbByCode, String fsTownId) throws java.sql.SQLException, ph.com.guanzongroup.appdriver.base.GuanzonException {
        return searchWhere(fsValue, fbByCode, fsTownId == null ? null : "a.sTownIDxx = " + ph.com.guanzongroup.appdriver.base.SQLUtil.toSQL(fsTownId));
    }
}
