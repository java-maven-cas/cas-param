package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Branch_Area;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/**
 * Branch area: a group of branches with its manager (cas-parameter's
 * BranchArea; searched by code and area name). Used by the MC promos' area
 * filter (cas-sls); no parameter screen yet.
 */
public class BranchArea extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Branch Area", "sAreaCode", "sAreaDesc")
            .search("Code»Area Name", "sAreaCode»sAreaDesc", "a.sAreaCode»a.sAreaDesc")
            .field(FormField.text("sAreaCode", "Area code").readOnly())
            .field(FormField.text("sAreaDesc", "Area name").required("Area name must not be empty."))
            .field(FormField.text("sAreaMngr", "Area manager"))
            .field(FormField.text("sAreaMail", "E-mail"));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Branch_Area createModel() {
        return new ParamModels(poGRider).BranchArea();
    }

    @Override
    public Model_Branch_Area getModel() {
        return (Model_Branch_Area) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sAreaCode, a.sAreaDesc, a.sAreaMngr, a.sAreaMail, a.cDivision, a.cRecdStat, a.sModified, a.dModified FROM Branch_Area a";
    }
}
