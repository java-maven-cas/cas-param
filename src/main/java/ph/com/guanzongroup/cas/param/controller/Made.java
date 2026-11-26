package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Made;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Made: where a product is made. */
public class Made extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Made", "sMadeIDxx", "sMadeName")
            .search("ID»Description", "sMadeIDxx»sMadeName",
                    "a.sMadeIDxx»a.sMadeName")
            .field(FormField.text("sMadeIDxx", "Made ID").readOnly())
            .field(FormField.text("sMadeName", "Made name").required("Made name must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Made createModel() {
        return new ParamModels(poGRider).Made();
    }

    @Override
    public Model_Made getModel() {
        return (Model_Made) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sMadeIDxx, a.sMadeName, a.cRecdStat, a.sModified, a.dModified FROM Made a";
    }
}
