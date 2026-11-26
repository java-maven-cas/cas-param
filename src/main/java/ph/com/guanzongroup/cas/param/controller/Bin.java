package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Bin;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Bin: a storage bin. */
public class Bin extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Bin", "sBinIDxxx", "sBinNamex")
            .search("ID»Description", "sBinIDxxx»sBinNamex",
                    "a.sBinIDxxx»a.sBinNamex")
            .field(FormField.text("sBinIDxxx", "Bin ID").readOnly().required("Bin must not be empty."))
            .field(FormField.text("sBinNamex", "Description").required("Bin must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Bin createModel() {
        return new ParamModels(poGRider).Bin();
    }

    @Override
    public Model_Bin getModel() {
        return (Model_Bin) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sBinIDxxx, a.sBinNamex, a.cRecdStat, a.sModified, a.dModified FROM Bin a";
    }
}
