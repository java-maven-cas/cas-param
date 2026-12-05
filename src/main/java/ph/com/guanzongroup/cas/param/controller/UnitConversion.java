package ph.com.guanzongroup.cas.param.controller;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamAction;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.form.RelatedList;
import ph.com.guanzongroup.cas.param.model.Model_Unit_Conversion;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/**
 * Unit conversion: how many of one unit make another, as cas-parameter's
 * UnitConversion.
 *
 * <ul>
 * <li>A from / to pair is kept once (open, active or inactive). Fixed from
 * the integsys screen: updating a conversion no longer finds itself as the
 * duplicate.</li>
 * <li>Statuses: open, active, inactive, disapproved. An open conversion can
 * be updated, activated or deactivated; an active one deactivated; an
 * inactive one activated. A conversion used by an inventory unit
 * (Inventory_Child_Unit, open or active) can't be deactivated. Saving offers
 * to activate. Encoders need an approving officer; every change keeps a
 * status history.</li>
 * <li>The screen lists the other conversions of the "from" unit.</li>
 * </ul>
 */
public class UnitConversion extends ParamRecord {

    public static final String OPEN = "0";
    public static final String ACTIVE = "1";
    public static final String INACTIVE = "3";
    public static final String DISAPPROVED = "4";

    private static final Lookup MEASURE = Lookup.of("Measure", "sMeasurID", "sDescript", "ID»Measure");

    private static final ParamForm FORM = ParamForm.of("Unit Conversion", "sCnvrsnID", "sCnvrsnID")
            .search("ID»Convert From»Convert To»Qty Convert", "sCnvrsnID»xMeasurFr»xMeasurTo»nQtyCnvrt",
                    "a.sCnvrsnID»b.sDescript»c.sDescript»a.nQtyCnvrt")
            .field(FormField.text("sCnvrsnID", "Conversion ID").readOnly())
            .field(FormField.lookup("sMeasurID", "From unit", MEASURE).required("From unit must not be empty."))
            .field(FormField.lookup("sConvrtID", "To unit", MEASURE).required("To unit must not be empty."))
            .field(FormField.number("nQtyCnvrt", "Conversion quantity").required("Quantity converted must be greater than 0."));

    private static final ParamAction ACTIVATE = ParamAction.of("ACTIVATE", "Activate", "TOGGLE_ON", "Activate this conversion?",
            r -> OPEN.equals(r.getStatus()) || INACTIVE.equals(r.getStatus()), r -> ((UnitConversion) r).activate());

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Unit_Conversion createModel() {
        return new ParamModels(poGRider).UnitConversion();
    }

    @Override
    public Model_Unit_Conversion getModel() {
        return (Model_Unit_Conversion) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sCnvrsnID, a.sMeasurID, a.sConvrtID, a.nQtyCnvrt, a.cRecdStat,"
                + " IFNULL(b.sDescript, '') xMeasurFr, IFNULL(c.sDescript, '') xMeasurTo"
                + " FROM Unit_Conversion a"
                + " LEFT JOIN Measure b ON a.sMeasurID = b.sMeasurID"
                + " LEFT JOIN Measure c ON a.sConvrtID = c.sMeasurID";
    }

    @Override
    public String browseStatus() {
        return "0134";
    }

    @Override
    protected int saveLevel() {
        return 0;
    }

    /** The pair must not exist yet (other than this conversion), and must be two different units. */
    @Override
    protected JSONObject validate() throws SQLException {
        if (getText("sMeasurID").equals(getText("sConvrtID"))) {
            return error("The from and to units must be different.");
        }
        String lsOther = otherConversion(getText("sMeasurID"), getText("sConvrtID"), getText("sCnvrsnID"));
        if (lsOther != null) {
            return error("This Conversion already exists.\nConversion Code: " + lsOther);
        }
        return success();
    }

    /** The ID of another conversion of the same pair (open, active, inactive); null when none. */
    String otherConversion(String fsFrom, String fsTo, String fsSelf) throws SQLException {
        ResultSet loRS = poGRider.executeQuery("SELECT sCnvrsnID FROM Unit_Conversion"
                + " WHERE sMeasurID = " + SQLUtil.toSQL(fsFrom)
                + " AND sConvrtID = " + SQLUtil.toSQL(fsTo)
                + " AND cRecdStat IN ('0', '1', '3')"
                + " AND sCnvrsnID <> " + SQLUtil.toSQL(fsSelf == null ? "" : fsSelf));
        try {
            return loRS != null && loRS.next() ? loRS.getString(1) : null;
        } finally {
            MiscUtil.close(loRS);
        }
    }

    public JSONObject activate() throws Exception {
        return changeStatus(ACTIVE, "Record was already active.", "Record successfully activated.");
    }

    /** Refused while an inventory unit (open or active) uses the conversion. */
    public JSONObject deactivate() throws Exception {
        ResultSet loRS = poGRider.executeQuery("SELECT sStockIDx FROM Inventory_Child_Unit"
                + " WHERE sCnvrsnID = " + SQLUtil.toSQL(getText("sCnvrsnID"))
                + " AND cRecdStat IN ('0', '1') LIMIT 1");
        try {
            if (loRS != null && loRS.next()) {
                return error("This Conversion is being used.\nInventory Child Unit Stock ID: " + loRS.getString(1));
            }
        } finally {
            MiscUtil.close(loRS);
        }
        return changeStatus(INACTIVE, "Record was already inactive.", "Record successfully deactivated.");
    }

    @Override
    public boolean hasActivation() {
        return false;
    }

    @Override
    public boolean canUpdate() {
        return OPEN.equals(getStatus());
    }

    @Override
    public String statusName(String fsStatus) {
        switch (fsStatus) {
            case OPEN:
                return "OPEN";
            case ACTIVE:
                return "ACTIVE";
            case INACTIVE:
                return "INACTIVE";
            case DISAPPROVED:
                return "DISAPPROVED";
            default:
                return "UNKNOWN";
        }
    }

    @Override
    public boolean isStatusActive(String fsStatus) {
        return OPEN.equals(fsStatus) || ACTIVE.equals(fsStatus);
    }

    @Override
    public List<ParamAction> actions() {
        List<ParamAction> laActions = new ArrayList<>();
        laActions.add(ACTIVATE);
        laActions.add(ParamAction.of("DEACTIVATE", "Deactivate", "TOGGLE_OFF", "Deactivate this conversion?",
                r -> OPEN.equals(r.getStatus()) || ACTIVE.equals(r.getStatus()), r -> ((UnitConversion) r).deactivate()));
        return laActions;
    }

    @Override
    public ParamAction afterSave() {
        return ACTIVATE;
    }

    @Override
    public boolean hasHistory() {
        return true;
    }

    /** The conversions of the "from" unit (as the integsys screen's table). */
    @Override
    public RelatedList relatedList() throws SQLException {
        String lsFrom = getText("sMeasurID");
        if (lsFrom.isEmpty()) {
            return null;
        }
        RelatedList loList = new RelatedList("Conversions of this unit", Arrays.asList("From unit", "To unit", "Quantity", "Status"));
        ResultSet loRS = poGRider.executeQuery("SELECT IFNULL(b.sDescript, ''), IFNULL(c.sDescript, ''), a.nQtyCnvrt, a.cRecdStat"
                + " FROM Unit_Conversion a"
                + " LEFT JOIN Measure b ON a.sMeasurID = b.sMeasurID"
                + " LEFT JOIN Measure c ON a.sConvrtID = c.sMeasurID"
                + " WHERE a.sMeasurID = " + SQLUtil.toSQL(lsFrom)
                + " ORDER BY c.sDescript");
        try {
            while (loRS != null && loRS.next()) {
                loList.add(Arrays.asList(loRS.getString(1), loRS.getString(2), loRS.getString(3), statusName(loRS.getString(4))));
            }
        } finally {
            MiscUtil.close(loRS);
        }
        return loList;
    }
}
