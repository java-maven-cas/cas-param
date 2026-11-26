package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Banks;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Bank. */
public class Banks extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Banks", "sBankIDxx", "sBankName")
            .search("ID»Bank»Code", "sBankIDxx»sBankName»sBankCode",
                    "a.sBankIDxx»a.sBankName»a.sBankCode")
            .field(FormField.text("sBankIDxx", "Bank ID").readOnly())
            .field(FormField.text("sBankName", "Bank name").required("Bank name must not be empty."))
            .field(FormField.text("sBankCode", "Bank code").required("Bank code must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Banks createModel() {
        return new ParamModels(poGRider).Banks();
    }

    @Override
    public Model_Banks getModel() {
        return (Model_Banks) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sBankIDxx, a.sBankName, a.sBankCode, a.cRecdStat, a.sModified, a.dModified FROM Banks a";
    }
}
