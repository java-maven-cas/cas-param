package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Affiliated_Company;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Affiliated company and the date it was affiliated. */
public class AffiliatedCompany extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Affiliated Company", "sCompnyCd", "sCompnyNm")
            .search("ID»Company»Date Affiliated", "sCompnyCd»sCompnyNm»dAffiliat",
                    "a.sCompnyCd»a.sCompnyNm»a.dAffiliat")
            .field(FormField.text("sCompnyCd", "Code").readOnly())
            .field(FormField.text("sCompnyNm", "Company name").required("Affiliated Company name must not be empty."))
            .field(FormField.date("dAffiliat", "Date affiliated").required("Date Affiliated must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Affiliated_Company createModel() {
        return new ParamModels(poGRider).AffiliatedCompany();
    }

    @Override
    public Model_Affiliated_Company getModel() {
        return (Model_Affiliated_Company) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sCompnyCd, a.sCompnyNm, a.dAffiliat, a.cRecdStat, a.sModified, a.dModified FROM Affiliated_Company a";
    }
}
