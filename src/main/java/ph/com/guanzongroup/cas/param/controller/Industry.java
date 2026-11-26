package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Industry;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Industry: an industry code and its description. */
public class Industry extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Industry", "sIndstCdx", "sDescript")
            .search("ID»Description", "sIndstCdx»sDescript",
                    "a.sIndstCdx»a.sDescript")
            .field(FormField.text("sIndstCdx", "Industry ID").readOnly())
            .field(FormField.text("sDescript", "Description").required("Description must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Industry createModel() {
        return new ParamModels(poGRider).Industry();
    }

    @Override
    public Model_Industry getModel() {
        return (Model_Industry) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sIndstCdx, a.sDescript, a.cRecdStat, a.sModified, a.dModified FROM Industry a";
    }
}
