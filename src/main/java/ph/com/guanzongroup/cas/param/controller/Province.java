package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Province;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Province of a region. */
public class Province extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Province", "sProvIDxx", "sDescript")
            .search("ID»Province»Region", "sProvIDxx»sDescript»xRegionNm",
                    "a.sProvIDxx»a.sDescript»IFNULL(b.sDescript, '')")
            .field(FormField.text("sProvIDxx", "Province ID").readOnly())
            .field(FormField.text("sDescript", "Province name").required("Province must not be empty."))
            .field(FormField.lookup("sRegionID", "Region", Lookup.of("Region", "sRegionID", "sDescript", "ID»Region")).required("Region must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Province createModel() {
        return new ParamModels(poGRider).Province();
    }

    @Override
    public Model_Province getModel() {
        return (Model_Province) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sProvIDxx, a.sDescript, a.sRegionID, a.cRecdStat, a.sModified, a.dModified, IFNULL(b.sDescript, '') xRegionNm FROM Province a LEFT JOIN Region b ON a.sRegionID = b.sRegionID";
    }
}
