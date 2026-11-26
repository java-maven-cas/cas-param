package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Tax_Code;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Tax code and its rates. Tax_Code has no automatic number, so the code is typed when adding. */
public class TaxCode extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Tax Code", "sTaxCodex", "sTaxCodex")
            .search("Code»Regular Rate»Government Rate", "sTaxCodex»sRegRatex»sGovtRate",
                    "a.sTaxCodex»a.sRegRatex»a.sGovtRate")
            .field(FormField.text("sTaxCodex", "Tax code").newOnly().required("Tax code must not be empty."))
            .field(FormField.number("sRegRatex", "Regular rate").required("Tax rate must not be empty."))
            .field(FormField.number("sGovtRate", "Government rate").required("Government tax rate must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Tax_Code createModel() {
        return new ParamModels(poGRider).TaxCode();
    }

    @Override
    public Model_Tax_Code getModel() {
        return (Model_Tax_Code) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sTaxCodex, a.sRegRatex, a.sGovtRate, a.cRecdStat, a.sModified, a.dModified FROM Tax_Code a";
    }
}
