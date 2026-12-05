package ph.com.guanzongroup.cas.param.controller;

import java.sql.ResultSet;
import java.util.Map;
import ph.com.guanzongroup.appdriver.agent.ShowDialogFX;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import org.json.simple.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import ph.com.guanzongroup.cas.param.form.ParamAction;
import ph.com.guanzongroup.cas.param.model.Model_Account_Chart;
import ph.com.guanzongroup.cas.param.model.Model_Inventory_Count_Type;
import ph.com.guanzongroup.cas.param.model.Model_Model;
import ph.com.guanzongroup.cas.param.model.Model_Project;
import ph.com.guanzongroup.cas.param.model.Model_Unit_Conversion;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** The status workflows and the parameters' own rules. */
public class WorkflowTest {

    private GRiderCAS app;
    private Map<String, Object> values;

    @Before
    public void setUp() throws Exception {
        app = Kit.app();
        values = Kit.values();
    }

    private AccountChart accountChart() throws Exception {
        Model_Account_Chart model = Kit.model(Model_Account_Chart.class, values, "Account_Chart");
        when(model.openRecord(anyString(), anyString(), anyString())).thenReturn(Kit.ok());
        return Kit.start(new AccountChart() {
            @Override
            protected Model_Account_Chart createModel() {
                return model;
            }
        }, app);
    }

    private static boolean shown(ParamRecord record, String key) {
        for (ParamAction action : record.actions()) {
            if (action.getKey().equals(key)) {
                return action.isShown(record);
            }
        }
        fail("no action " + key);
        return false;
    }

    @Test
    public void accountChartButtonsFollowTheStatus() throws Exception {
        AccountChart record = accountChart();
        assertFalse(record.hasActivation());
        values.put("cRecdStat", "0");
        assertTrue(record.canUpdate());
        assertTrue(shown(record, "CONFIRM"));
        assertTrue(shown(record, "VOID"));
        assertFalse(shown(record, "DEACTIVATE"));
        values.put("cRecdStat", "1");
        assertFalse(record.canUpdate());
        assertFalse(shown(record, "CONFIRM"));
        assertTrue(shown(record, "DEACTIVATE"));
        values.put("cRecdStat", "3");
        assertFalse(shown(record, "VOID"));
        assertEquals("VOID", record.statusName("3"));
        assertEquals("DEACTIVATED", record.statusName("2"));
        assertTrue(record.hasHistory());
    }

    @Test
    public void accountChartParent() throws Exception {
        AccountChart record = accountChart();
        values.put("sAcctCode", "1000");
        values.put("sIndstCde", "02");
        String condition = record.lookupCondition(record.form().field("sParentCd"));
        assertTrue(condition.contains("sIndstCde = '02'"));
        assertTrue(condition.contains("sParentCd = ''"));
        assertNull(record.lookupCondition(record.form().field("sGLCodexx")));
        assertTrue(record.lookupNameSql(record.form().field("sParentCd"), "'0100'").contains("AND sIndstCde = '02'"));

        assertEquals("Parent account cannot be the same as the current account.",
                record.setLookup("sParentCd", "1000").get("message"));
        assertEquals("success", record.setLookup("sParentCd", "0100").get("result"));
        assertEquals("0100", values.get("sParentCd"));

        //a new industry clears the parent
        record.setLookup("sIndstCde", "05");
        assertEquals("", values.get("sParentCd"));

        values.put("sIndstCde", "");
        assertEquals("Choose the industry first.", record.setLookup("sParentCd", "0100").get("message"));
    }

    @Test
    public void accountChartOpensByItsThreeKeys() throws Exception {
        AccountChart record = accountChart();
        Model_Account_Chart model = record.getModel();
        JSONObject row = new JSONObject();
        row.put("sAcctCode", "1000");
        row.put("sParentCd", "0100");
        row.put("sIndstCde", "02");
        values.put("sAcctCode", "1000");
        values.put("sParentCd", "0100");
        values.put("sIndstCde", "02");
        try (MockedStatic<ShowDialogFX> dialog = mockStatic(ShowDialogFX.class)) {
            dialog.when(() -> ShowDialogFX.Search(any(), anyString(), anyString(), anyString(), anyString(), anyString(), anyInt()))
                    .thenReturn(row);
            assertEquals("success", record.searchRecord("x", false).get("result"));
        }
        verify(model).openRecord("1000", "0100", "02");

        //an update changes the code; cancelling reloads the old keys, saving reopens the new ones
        values.put("sAcctCode", "1001");
        record.reload();
        verify(model, times(2)).openRecord("1000", "0100", "02");
        record.reopen();
        verify(model).openRecord("1001", "0100", "02");
    }

    @Test
    public void statusChangeChecks() throws Exception {
        AccountChart record = accountChart();
        when(record.getModel().getEditMode()).thenReturn(EditMode.UNKNOWN);
        assertEquals("No record loaded.", record.confirm().get("message"));

        when(record.getModel().getEditMode()).thenReturn(EditMode.READY);
        values.put("cRecdStat", "1");
        assertEquals("Record was already confirmed.", record.confirm().get("message"));

        //required fields first
        values.put("cRecdStat", "0");
        assertEquals("Account code must not be empty.", record.confirm().get("message"));
    }

    @Test
    public void encodersNeedAnApprovingOfficer() throws Exception {
        AccountChart record = accountChart();
        when(app.getUserLevel()).thenReturn(UserRight.ENCODER);
        JSONObject approval = Kit.ok();
        approval.put("nUserLevl", String.valueOf(UserRight.ENCODER));
        try (MockedStatic<ShowDialogFX> dialog = mockStatic(ShowDialogFX.class)) {
            dialog.when(() -> ShowDialogFX.getUserApproval(any())).thenReturn(approval);
            assertEquals("User is not an authorized approving officer.", record.seekApproval(UserRight.ENCODER).get("message"));
        }
        when(app.getUserLevel()).thenReturn(UserRight.SUPERVISOR);
        assertEquals("success", record.seekApproval(UserRight.ENCODER).get("result"));
    }

    @Test
    public void projectOffersToConfirmAfterSaving() throws Exception {
        Model_Project model = Kit.model(Model_Project.class, values, "Project");
        Project record = Kit.start(new Project() {
            @Override
            protected Model_Project createModel() {
                return model;
            }
        }, app);
        values.put("cRecdStat", "0");
        assertEquals("CONFIRM", record.afterSave().getKey());
        assertTrue(record.afterSave().isShown(record));
        assertTrue(shown(record, "VOID"));
        values.put("cRecdStat", "1");
        assertTrue(shown(record, "CANCEL"));
        assertEquals("0134", record.browseStatus());

        //only the allowed department saves
        values.put("sProjCode", "P1");
        values.put("sProjDesc", "Building");
        System.setProperty("allowed.department", "015");
        when(app.getDepartment()).thenReturn("020");
        assertTrue(((String) record.isEntryOkay().get("message")).startsWith("You do not have permission"));
        when(app.getDepartment()).thenReturn("015");
        assertEquals("success", record.isEntryOkay().get("result"));
    }

    private UnitConversion unitConversion() throws Exception {
        Model_Unit_Conversion model = Kit.model(Model_Unit_Conversion.class, values, "Unit_Conversion");
        return Kit.start(new UnitConversion() {
            @Override
            protected Model_Unit_Conversion createModel() {
                return model;
            }
        }, app);
    }

    @Test
    public void unitConversionDuplicateIgnoresItself() throws Exception {
        UnitConversion record = unitConversion();
        values.put("sCnvrsnID", "C001");
        values.put("sMeasurID", "PC");
        values.put("sConvrtID", "BX");
        values.put("nQtyCnvrt", 12.0);
        ResultSet none = mock(ResultSet.class);
        when(app.executeQuery(anyString())).thenReturn(none);
        assertEquals("success", record.isEntryOkay().get("result"));
        verify(app).executeQuery(contains("sCnvrsnID <> 'C001'"));

        ResultSet found = mock(ResultSet.class);
        when(found.next()).thenReturn(true);
        when(found.getString(1)).thenReturn("C009");
        when(app.executeQuery(anyString())).thenReturn(found);
        assertTrue(((String) record.isEntryOkay().get("message")).contains("C009"));

        values.put("sConvrtID", "PC");
        assertEquals("The from and to units must be different.", record.isEntryOkay().get("message"));
    }

    @Test
    public void unitConversionInUseCannotBeDeactivated() throws Exception {
        UnitConversion record = unitConversion();
        values.put("sCnvrsnID", "C001");
        values.put("cRecdStat", "1");
        ResultSet used = mock(ResultSet.class);
        when(used.next()).thenReturn(true);
        when(used.getString(1)).thenReturn("STK01");
        when(app.executeQuery(anyString())).thenReturn(used);
        assertTrue(((String) record.deactivate().get("message")).contains("STK01"));
        assertTrue(shown(record, "DEACTIVATE"));
        assertFalse(shown(record, "ACTIVATE"));
        assertEquals("ACTIVATE", record.afterSave().getKey());
    }

    @Test
    public void unitConversionListsTheConversionsOfItsUnit() throws Exception {
        UnitConversion record = unitConversion();
        assertNull(record.relatedList());
        values.put("sMeasurID", "PC");
        ResultSet rows = mock(ResultSet.class);
        when(rows.next()).thenReturn(true, false);
        when(rows.getString(1)).thenReturn("Piece");
        when(rows.getString(2)).thenReturn("Box");
        when(rows.getString(3)).thenReturn("12");
        when(rows.getString(4)).thenReturn("1");
        when(app.executeQuery(anyString())).thenReturn(rows);
        assertEquals(java.util.Arrays.asList("Piece", "Box", "12", "ACTIVE"), record.relatedList().getRows().get(0));
    }

    @Test
    public void inventoryCountTypeRules() throws Exception {
        Model_Inventory_Count_Type model = Kit.model(Model_Inventory_Count_Type.class, values, "Inventory_Count_Type");
        InventoryCountType record = Kit.start(new InventoryCountType() {
            @Override
            protected Model_Inventory_Count_Type createModel() {
                return model;
            }
        }, app);
        values.put("sDescript", "Monthly bins");
        values.put("sIncluded", "BB");
        values.put("nQuantity", 0);
        assertEquals("Quantity must not be 0.", record.isEntryOkay().get("message"));
        values.put("sIncluded", "AI");
        assertEquals("success", record.isEntryOkay().get("result"));
        assertEquals("02", values.get("sIndstCdx"));

        //anyone allowed to open may save
        when(app.getUserLevel()).thenReturn(UserRight.ENCODER);
        assertEquals("success", record.isEntryOkay().get("result"));

        //audit level opens it without an employee number
        when(app.getUserLevel()).thenReturn(UserRight.AUDIT);
        assertEquals("success", record.canOpen().get("result"));
        when(app.getUserLevel()).thenReturn(UserRight.ENCODER);
        when(app.getEmployeeNo()).thenReturn("");
        assertEquals("error", record.canOpen().get("result"));
    }

    @Test
    public void modelIsNeverItsOwnMainModel() throws Exception {
        Model_Model model = Kit.model(Model_Model.class, values, "Model");
        Model record = Kit.start(new Model() {
            @Override
            protected Model_Model createModel() {
                return model;
            }
        }, app);
        values.put("sModelIDx", "M001");
        assertEquals("A model cannot be its own main model.", record.setLookup("sMainModl", "M001").get("message"));
        assertEquals("success", record.setLookup("sMainModl", "M002").get("result"));
        assertTrue(record.form().field("sMainModl").getLookup().getSearchSql().contains("sMainModl = ''"));
    }
}
