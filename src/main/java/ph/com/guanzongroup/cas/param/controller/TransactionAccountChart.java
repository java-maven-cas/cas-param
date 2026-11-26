package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Transaction_Account_Chart;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** General ledger code (Transaction_Account_Chart). It has no automatic number, so the code is typed when adding. */
public class TransactionAccountChart extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("General Ledger", "sGLCodexx", "sGLDescxx")
            .search("Code»Description", "sGLCodexx»sGLDescxx",
                    "a.sGLCodexx»a.sGLDescxx")
            .field(FormField.text("sGLCodexx", "GL code").newOnly().required("GL Code must not be empty."))
            .field(FormField.text("sGLDescxx", "Description").required("Description must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Transaction_Account_Chart createModel() {
        return new ParamModels(poGRider).TransactionAccountChart();
    }

    @Override
    public Model_Transaction_Account_Chart getModel() {
        return (Model_Transaction_Account_Chart) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sGLCodexx, a.sGLDescxx, a.cRecdStat, a.sModified, a.dModified FROM Transaction_Account_Chart a";
    }
}
