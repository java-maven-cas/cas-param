package ph.com.guanzongroup.cas.param.controller;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.agent.services.ReferenceCache;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Category_Level2;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Category level 2 (from cas-parameter's CategoryLevel2). */
public class CategoryLevel2 extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Category Level 2", "sCategrCd", "sDescript")
            .search("ID»Description", "sCategrCd»sDescript", "a.sCategrCd»a.sDescript")
            .field(FormField.text("sCategrCd", "Category code").readOnly().required("Category must not be empty."))
            .field(FormField.text("sDescript", "Description").required("Description must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Category_Level2 createModel() {
        return new ParamModels(poGRider).Category2();
    }

    @Override
    public Model_Category_Level2 getModel() {
        return (Model_Category_Level2) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.* FROM Category_Level2 a";
    }

    /** Same as searchRecord (kept: cas-parameter had both). */
    public JSONObject searchRecordWithStatus(String value, boolean byCode) throws SQLException, GuanzonException {
        return searchRecord(value, byCode);
    }

    @Override
    protected void saveComplete() {
        super.saveComplete();
        ReferenceCache.invalidate("Category_Level2", getModel().getCategoryId());
    }
}
