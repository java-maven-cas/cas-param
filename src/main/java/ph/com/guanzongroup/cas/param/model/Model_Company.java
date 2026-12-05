package ph.com.guanzongroup.cas.param.model;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.appdriver.agent.services.ReferenceCache;
import ph.com.guanzongroup.appdriver.constant.RecordStatus;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.services.ParamModels;

public class Model_Company extends Model {
    
    @Override
    public void initialize() {
        try {
            poEntity = MiscUtil.xml2ResultSet(System.getProperty("sys.default.path.metadata") + XML, getTable());

            poEntity.last();
            poEntity.moveToInsertRow();

            MiscUtil.initRowSet(poEntity);

            //assign default values
            poEntity.updateString("cRecdStat", RecordStatus.ACTIVE);
            //end - assign default values

            poEntity.insertRow();
            poEntity.moveToCurrentRow();

            poEntity.absolute(1);

            ID = poEntity.getMetaData().getColumnLabel(1);

            pnEditMode = EditMode.UNKNOWN;
        } catch (SQLException e) {
            logwrapr.severe(e.getMessage());
            System.exit(1);
        }
    }

    public JSONObject setCompanyId(String companyId) {
        return setValue("sCompnyID", companyId);
    }

    public String getCompanyId() {
        return (String) getValue("sCompnyID");
    }

    public JSONObject setCompanyName(String companyName) {
        return setValue("sCompnyNm", companyName);
    }

    public String getCompanyName() {
        return (String) getValue("sCompnyNm");
    }
    
    public JSONObject setCompanyCode(String companyCode) {
        return setValue("sCompnyCd", companyCode);
    }

    public String getCompanyCode() {
        return (String) getValue("sCompnyCd");
    }
    
    public JSONObject setCompanyAddress(String companyAddress) {
        return setValue("sAddressx", companyAddress);
    }

    public String getCompanyAddress() {
        return (String) getValue("sAddressx");
    }
    
    /** The company's town (TownCity.sTownIDxx); see {@link #TownCity()}. */
    public JSONObject setCompanyTownId(String companyTownId) {
        return setValue("sTownIDxx", companyTownId);
    }

    public String getCompanyTownId() {
        return (String) getValue("sTownIDxx");
    }
    
    public JSONObject setTIN(String TIN) {
        return setValue("sTaxIDNox", TIN);
    }

    public String getTIN() {
        return (String) getValue("sTaxIDNox");
    }
    
    public JSONObject setEmployerNo(String employerNo) {
        return setValue("sEmplyrNo", employerNo);
    }

    public String getEmployerNo() {
        return (String) getValue("sEmplyrNo");
    }
    
    public JSONObject setRecordStatus(String recordStatus){
        return setValue("cRecdStat", recordStatus);
    }

    public String getRecordStatus() {
        return (String) getValue("cRecdStat");
    }

    public JSONObject setModifyingId(String modifyingId) {
        return setValue("sModified", modifyingId);
    }

    public String getModifyingId() {
        return (String) getValue("sModified");
    }

    public JSONObject setModifiedDate(Date modifiedDate) {
        return setValue("dModified", modifiedDate);
    }

    public Date getModifiedDate() {
        return (Date) getValue("dModified");
    }
    
    
    @Override
    public String getNextCode() {
        return "";
    }
    
    @Override
    public JSONObject openRecord(String id) throws SQLException, GuanzonException {
        poJSON = new JSONObject();

        String lsSQL = MiscUtil.makeSelect(this);

        //replace the condition based on the primary key column of the record
        lsSQL = MiscUtil.addCondition(lsSQL, ID + " = " + SQLUtil.toSQL(id));

        ResultSet loRS = poGRider.executeQuery(lsSQL);

        try {
            if (loRS.next()) {
                for (int lnCtr = 1; lnCtr <= loRS.getMetaData().getColumnCount(); lnCtr++) {
                    setValue(lnCtr, loRS.getObject(lnCtr));
                }
                
                MiscUtil.close(loRS);               
                
                setCompanyTownId((String) getValue("sTownIDxx"));
                
                pnEditMode = EditMode.READY;

                poJSON = new JSONObject();
                poJSON.put("result", "success");
                poJSON.put("message", "Record loaded successfully.");
            } else {
                poJSON = new JSONObject();
                poJSON.put("result", "error");
                poJSON.put("message", "No record to load.");
            }
        } catch (SQLException e) {
            logError(getCurrentMethodName() + "»" + e.getMessage());
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", e.getMessage());
        }

        return poJSON;
    }

    private Model_TownCity poTownCity;

    /**
     * The company's town (as cas-parameter's Model_Company.TownCity()), loaded
     * on first use and kept in ReferenceCache like the other TownCity lookups.
     */
    public Model_TownCity TownCity() throws SQLException, GuanzonException {
        if (poTownCity == null) {
            poTownCity = new ParamModels(poGRider).TownCity();
        }
        String lsTownId = getCompanyTownId() == null ? "" : getCompanyTownId();
        if (lsTownId.isEmpty()) {
            poTownCity.initialize();
            return poTownCity;
        }
        if (poTownCity.getEditMode() == EditMode.READY && lsTownId.equals(poTownCity.getTownId())) {
            return poTownCity;
        }
        if (ReferenceCache.tryLoad("TownCity", lsTownId, poTownCity)) {
            return poTownCity;
        }
        poJSON = poTownCity.openRecord(lsTownId);
        if ("success".equals((String) poJSON.get("result"))) {
            ReferenceCache.store("TownCity", lsTownId, poTownCity);
        } else {
            poTownCity.initialize();
        }
        return poTownCity;
    }
}
