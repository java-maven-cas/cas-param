package ph.com.guanzongroup.cas.param.controller;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.agent.ShowDialogFX;
import ph.com.guanzongroup.appdriver.agent.services.Parameter;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.appdriver.constant.Logical;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import ph.com.guanzongroup.cas.param.model.Model_xxxTransactionSourceTable;
import ph.com.guanzongroup.cas.param.services.ParamModels;
import org.json.simple.JSONObject;

public class TransactionSourceTable extends Parameter{
    Model_xxxTransactionSourceTable poModel;
    
    @Override
    public void initialize() throws SQLException, GuanzonException{
        psRecdStat = Logical.YES;
        
        poModel = new ParamModels(poGRider).TransactionSourceTable();
        
        super.initialize();
    }
    
    @Override
    public JSONObject isEntryOkay() throws SQLException {
        poJSON = new JSONObject();
        
        if (poGRider.getUserLevel() < UserRight.SYSADMIN){
            poJSON.put("result", "error");
            poJSON.put("message", "User is not allowed to save record.");
            return poJSON;
        } else {
            poJSON = new JSONObject();
            
            if (poModel.getSourceCode().isEmpty()){
                poJSON.put("result", "error");
                poJSON.put("message", "Source Code must not be empty.");
                return poJSON;
            }
            
            if (poModel.getTableNme().isEmpty()){
                poJSON.put("result", "error");
                poJSON.put("message", "Table Name must not be empty.");
                return poJSON;
            }
        }
        
       
        poJSON.put("result", "success");
        return poJSON;
    }
    
    @Override
    public Model_xxxTransactionSourceTable getModel() {
        return poModel;
    }
    
    @Override
    public JSONObject searchRecord(String value, boolean byCode) throws SQLException, GuanzonException{
        String lsCondition = "";

        if (psRecdStat.length() > 1) {
            for (int lnCtr = 0; lnCtr <= psRecdStat.length() - 1; lnCtr++) {
                lsCondition += ", " + SQLUtil.toSQL(Character.toString(psRecdStat.charAt(lnCtr)));
            }

            lsCondition = "cRecdStat IN (" + lsCondition.substring(2) + ")";
        } else {
            lsCondition = "cRecdStat = " + SQLUtil.toSQL(psRecdStat);
        }

        String lsSQL = MiscUtil.addCondition(getSQ_Browse(), lsCondition);
        
        poJSON = ShowDialogFX.Search(poGRider,
                lsSQL,
                value,
                "Code»Table Name",
                "sSourceCD»sTableNme",
                "sSourceCD»sTableNme",
                byCode ? 0 : 1);

        if (poJSON != null) {
            return poModel.openRecord((String) poJSON.get("sSourceCD"));
        } else {
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", "No record loaded.");
            return poJSON;
        }
    }
    
    public JSONObject searchRecord(String value,String SourceCode, boolean byCode) throws SQLException, GuanzonException{
        String lsCondition = "";
        String lsSQL = "";
        if (psRecdStat.length() > 1) {
            for (int lnCtr = 0; lnCtr <= psRecdStat.length() - 1; lnCtr++) {
                lsCondition += ", " + SQLUtil.toSQL(Character.toString(psRecdStat.charAt(lnCtr)));
            }

            lsCondition = "cRecdStat IN (" + lsCondition.substring(2) + ")";
        } else {
            lsCondition = "cRecdStat = " + SQLUtil.toSQL(psRecdStat);
        }
        if(SourceCode!= null &&  !SourceCode.isEmpty()){
            lsCondition = lsCondition + " AND sSourceCD = " + SQLUtil.toSQL(SourceCode);
        }
        lsSQL = MiscUtil.addCondition(getSQ_Browse(), lsCondition);
        poJSON = ShowDialogFX.Search(poGRider,
                lsSQL,
                value,
                "Code»Table Name",
                "sSourceCD»sTableNme",
                "sSourceCD»sTableNme",
                byCode ? 0 : 1);

        if (poJSON != null) {
            return poModel.openRecord((String) poJSON.get("sSourceCD"),(String) poJSON.get("sTableNme"));
        } else {
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", "No record loaded.");
            return poJSON;
        }
    }
}
