package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Warehouse;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Warehouse. */
public class Warehouse extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Warehouse", "sWHouseID", "sWHouseNm")
            .search("ID»Description", "sWHouseID»sWHouseNm",
                    "a.sWHouseID»a.sWHouseNm")
            .field(FormField.text("sWHouseID", "Warehouse ID").readOnly().required("Warehouse must not be empty."))
            .field(FormField.text("sWHouseNm", "Warehouse name").required("Warehouse must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Warehouse createModel() {
        return new ParamModels(poGRider).Warehouse();
    }

    @Override
    public Model_Warehouse getModel() {
        return (Model_Warehouse) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sWHouseID, a.sWHouseNm, a.cRecdStat, a.sModified, a.dModified FROM Warehouse a";
    }
}
