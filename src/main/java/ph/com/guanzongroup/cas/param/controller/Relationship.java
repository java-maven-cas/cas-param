package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Relationship;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Relationship: a kind of relation (contact persons, references). */
public class Relationship extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Relationship", "sRelatnID", "sRelatnDs")
            .search("ID»Description", "sRelatnID»sRelatnDs",
                    "a.sRelatnID»a.sRelatnDs")
            .field(FormField.text("sRelatnID", "Relationship ID").readOnly().required("Relationship must not be empty."))
            .field(FormField.text("sRelatnDs", "Description").required("Relationship must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Relationship createModel() {
        return new ParamModels(poGRider).Relationship();
    }

    @Override
    public Model_Relationship getModel() {
        return (Model_Relationship) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sRelatnID, a.sRelatnDs, a.cRecdStat, a.sModified, a.dModified FROM Relationship a";
    }
}
