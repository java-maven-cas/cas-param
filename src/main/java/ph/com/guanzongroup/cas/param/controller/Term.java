package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Term;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Term: payment term, its value (days or months) and whether coverage applies. */
public class Term extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Term", "sTermCode", "sDescript")
            .search("ID»Description»Value", "sTermCode»sDescript»nTermValx", "a.sTermCode»a.sDescript»a.nTermValx")
            .field(FormField.text("sTermCode", "Term ID").readOnly().required("Term must not be empty."))
            .field(FormField.text("sDescript", "Term name").required("Term must not be empty.").maxLength(50))
            .field(FormField.number("nTermValx", "Term value"))
            .field(FormField.check("cCoverage", "Coverage"));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Term createModel() {
        return new ParamModels(poGRider).Term();
    }

    @Override
    public Model_Term getModel() {
        return (Model_Term) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sTermCode, a.sDescript, a.nTermValx, a.cCoverage, a.cRecdStat, a.sModified, a.dModified FROM Term a";
    }
}
