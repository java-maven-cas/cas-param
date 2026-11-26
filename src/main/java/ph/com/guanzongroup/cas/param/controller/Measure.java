package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Measure;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Measure: a unit of measure. */
public class Measure extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Measure", "sMeasurID", "sDescript")
            .search("ID»Description", "sMeasurID»sDescript",
                    "a.sMeasurID»a.sDescript")
            .field(FormField.text("sMeasurID", "Measure ID").readOnly().required("Measure must not be empty."))
            .field(FormField.text("sDescript", "Measurement name").required("Measurement must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Measure createModel() {
        return new ParamModels(poGRider).Measurement();
    }

    @Override
    public Model_Measure getModel() {
        return (Model_Measure) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sMeasurID, a.sDescript, a.cRecdStat, a.sModified, a.dModified FROM Measure a";
    }
}
