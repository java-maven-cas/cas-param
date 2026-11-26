package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Inv_Type;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Inventory type. */
public class InventoryType extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Inventory Type", "sInvTypCd", "sDescript")
            .search("ID»Description", "sInvTypCd»sDescript",
                    "a.sInvTypCd»a.sDescript")
            .field(FormField.text("sInvTypCd", "Inventory type ID").readOnly().required("Inventory type must not be empty."))
            .field(FormField.text("sDescript", "Description").required("Description must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Inv_Type createModel() {
        return new ParamModels(poGRider).InventoryType();
    }

    @Override
    public Model_Inv_Type getModel() {
        return (Model_Inv_Type) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sInvTypCd, a.sDescript, a.cRecdStat, a.sModified, a.dModified FROM Inv_Type a";
    }
}
