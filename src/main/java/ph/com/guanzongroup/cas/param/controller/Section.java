package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Section;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Section of a warehouse. */
public class Section extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Section", "sSectnIDx", "sSectnNme")
            .search("ID»Description", "sSectnIDx»sSectnNme",
                    "a.sSectnIDx»a.sSectnNme")
            .field(FormField.text("sSectnIDx", "Section ID").readOnly().required("Section must not be empty."))
            .field(FormField.text("sSectnNme", "Section name").required("Section must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Section createModel() {
        return new ParamModels(poGRider).Section();
    }

    @Override
    public Model_Section getModel() {
        return (Model_Section) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sSectnIDx, a.sSectnNme, a.cRecdStat, a.sModified, a.dModified FROM Section a";
    }
}
