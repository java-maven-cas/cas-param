package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Company;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Company: ID (typed when adding; Company has no automatic number), name, short code and employer number. */
public class Company extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Company", "sCompnyID", "sCompnyNm")
            .search("ID»Company»Code»Employer No", "sCompnyID»sCompnyNm»sCompnyCd»sEmplyrNo",
                    "a.sCompnyID»a.sCompnyNm»a.sCompnyCd»a.sEmplyrNo")
            .field(FormField.text("sCompnyID", "Company ID").newOnly().required("Company must not be empty."))
            .field(FormField.text("sCompnyNm", "Company name").required("Company name must not be empty."))
            .field(FormField.text("sCompnyCd", "Company code").required("Company code must not be empty."))
            .field(FormField.text("sEmplyrNo", "Employer no.").required("Employer No must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Company createModel() {
        return new ParamModels(poGRider).Company();
    }

    @Override
    public Model_Company getModel() {
        return (Model_Company) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sCompnyID, a.sCompnyNm, a.sCompnyCd, a.sEmplyrNo, a.cRecdStat, a.sModified, a.dModified FROM Company a";
    }
}
