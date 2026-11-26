package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Country;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Country: a country and its nationality. */
public class Country extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Country", "sCntryIDx", "sDescript")
            .search("ID»Country»Citizenship", "sCntryIDx»sDescript»sNational",
                    "a.sCntryIDx»a.sDescript»a.sNational")
            .field(FormField.text("sCntryIDx", "Country ID").readOnly())
            .field(FormField.text("sDescript", "Country name").required("Country must not be empty."))
            .field(FormField.text("sNational", "Nationality").required("Nationality must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Country createModel() {
        return new ParamModels(poGRider).Country();
    }

    @Override
    public Model_Country getModel() {
        return (Model_Country) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sCntryIDx, a.sDescript, a.sNational, a.cRecdStat, a.sModified, a.dModified FROM Country a";
    }
}
