package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Region;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Region and its minimum wages. */
public class Region extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Region", "sRegionID", "sDescript")
            .search("ID»Region", "sRegionID»sDescript",
                    "a.sRegionID»a.sDescript")
            .field(FormField.text("sRegionID", "Region ID").readOnly())
            .field(FormField.text("sDescript", "Region name").required("Region must not be empty."))
            .field(FormField.number("nMinWages", "Minimum wage"))
            .field(FormField.number("nColaAmtx", "COLA amount"))
            .field(FormField.number("nMinWage2", "Other wage"))
            .field(FormField.number("nColaAmt2", "Other COLA amount"));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Region createModel() {
        return new ParamModels(poGRider).Region();
    }

    @Override
    public Model_Region getModel() {
        return (Model_Region) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sRegionID, a.sDescript, a.nMinWages, a.nColaAmtx, a.cRecdStat, a.sModified, a.dModified FROM Region a";
    }
}
