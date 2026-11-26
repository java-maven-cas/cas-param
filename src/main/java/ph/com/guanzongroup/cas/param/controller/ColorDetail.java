package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Color_Detail;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Color detail: a color under a main color. Color_Detail has no automatic number, so the ID is typed when adding. */
public class ColorDetail extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Color Detail", "sColorIDx", "sDescript")
            .search("ID»Description»Main Color", "sColorIDx»sDescript»xMainColr",
                    "a.sColorIDx»a.sDescript»IFNULL(b.sDescript, '')")
            .field(FormField.text("sColorIDx", "Color ID").newOnly().required("Color ID must not be empty."))
            .field(FormField.text("sDescript", "Description").required("Color must not be empty."))
            .field(FormField.lookup("sColorCde", "Main color", Lookup.of("Color", "sColorIDx", "sDescript", "ID»Color")).required("Main Color must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Color_Detail createModel() {
        return new ParamModels(poGRider).ColorDetail();
    }

    @Override
    public Model_Color_Detail getModel() {
        return (Model_Color_Detail) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sColorIDx, a.sDescript, a.sColorCde, a.cRecdStat, a.sModified, a.dModified, IFNULL(b.sDescript, '') xMainColr FROM Color_Detail a LEFT JOIN Color b ON a.sColorCde = b.sColorIDx";
    }
}
