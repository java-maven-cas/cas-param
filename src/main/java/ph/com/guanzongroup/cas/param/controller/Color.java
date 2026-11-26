package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Color;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Color: a color and its description. */
public class Color extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Color", "sColorIDx", "sDescript")
            .search("ID»Description»Color Code", "sColorIDx»sDescript»sColorCde",
                    "a.sColorIDx»a.sDescript»a.sColorCde")
            .field(FormField.text("sColorIDx", "Color ID").readOnly().required("Color must not be empty."))
            .field(FormField.text("sDescript", "Description").required("Color must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Color createModel() {
        return new ParamModels(poGRider).Color();
    }

    @Override
    public Model_Color getModel() {
        return (Model_Color) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sColorIDx, a.sDescript, a.sColorCde, a.cRecdStat, a.sModified, a.dModified FROM Color a";
    }
}
