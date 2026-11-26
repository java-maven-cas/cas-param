package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Inv_Location;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/** Inventory location: a place in a warehouse section. */
public class InventoryLocation extends ParamRecord {

    private static final ParamForm FORM = ParamForm.of("Inventory Location", "sLocatnID", "sDescript")
            .search("ID»Description»Warehouse»Section", "sLocatnID»sDescript»xWHouseNm»xSectnNme",
                    "a.sLocatnID»a.sDescript»IFNULL(b.sWHouseNm, '')»IFNULL(c.sSectnNme, '')")
            .field(FormField.text("sLocatnID", "Location ID").readOnly())
            .field(FormField.text("sDescript", "Description").required("Description must not be empty."))
            .field(FormField.lookup("sWHouseID", "Warehouse", Lookup.of("Warehouse", "sWHouseID", "sWHouseNm", "ID»Warehouse")).required("Warehouse must not be empty."))
            .field(FormField.lookup("sSectnIDx", "Section", Lookup.of("Section", "sSectnIDx", "sSectnNme", "ID»Section")).required("Section must not be empty."));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Inv_Location createModel() {
        return new ParamModels(poGRider).InventoryLocation();
    }

    @Override
    public Model_Inv_Location getModel() {
        return (Model_Inv_Location) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sLocatnID, a.sDescript, a.sWHouseID, a.sSectnIDx, a.cRecdStat, a.sModified, a.dModified, IFNULL(b.sWHouseNm, '') xWHouseNm, IFNULL(c.sSectnNme, '') xSectnNme FROM Inv_Location a LEFT JOIN Warehouse b ON a.sWHouseID = b.sWHouseID LEFT JOIN Section c ON a.sSectnIDx = c.sSectnIDx";
    }
}
