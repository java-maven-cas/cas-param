package ph.com.guanzongroup.cas.param.controller;

import java.util.HashMap;
import java.util.Map;
import ph.com.guanzongroup.appdriver.agent.ShowDialogFX;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import org.json.simple.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ParamRecordTest {

    private final Map<String, Object> values = new HashMap<>();
    private GRiderCAS app;
    private Model model;
    private Sample record;

    /** A parameter with one of each field kind, over a map-backed model. */
    class Sample extends ParamRecord {

        final ParamForm FORM = ParamForm.of("Sample", "sCodexxxx", "sDescript")
                .search("ID»Name", "sCodexxxx»sDescript", "a.sCodexxxx»a.sDescript")
                .field(FormField.text("sCodexxxx", "ID").readOnly())
                .field(FormField.text("sDescript", "Name").required("Name must not be empty."))
                .field(FormField.number("nAmountxx", "Amount"))
                .field(FormField.number("nDaysxxxx", "Days").wholeNumber())
                .field(FormField.check("cCoverage", "Coverage"))
                .field(FormField.date("dAffiliat", "Date"))
                .field(FormField.choice("cBalTypex", "Balance", "D", "Debit", "C", "Credit"));

        @Override
        public ParamForm form() {
            return FORM;
        }

        @Override
        protected Model createModel() {
            return model;
        }

        @Override
        protected String browseSql() {
            return "SELECT a.sCodexxxx, a.sDescript FROM Sample a";
        }

        void status(String fsStatus) {
            psRecdStat = fsStatus;
        }
    }

    @Before
    public void setUp() throws Exception {
        app = mock(GRiderCAS.class);
        when(app.getUserLevel()).thenReturn(UserRight.SYSADMIN);
        when(app.getUserID()).thenReturn("U001");
        when(app.Encrypt(anyString())).thenReturn("ENC");
        model = mock(Model.class);
        when(model.getValue(anyString())).thenAnswer(i -> values.get((String) i.getArgument(0)));
        when(model.setValue(anyString(), any())).thenAnswer(i -> {
            values.put(i.getArgument(0), i.getArgument(1));
            JSONObject ok = new JSONObject();
            ok.put("result", "success");
            return ok;
        });
        record = new Sample();
        record.setApplicationDriver(app);
        record.setWithParentClass(false);
        record.initialize();
    }

    @Test
    public void initializeListsActiveRecords() {
        assertEquals("1", record.getRecordStatus());
        assertSame(model, record.getModel());
    }

    @Test
    public void setTextConvertsByFieldType() {
        assertEquals("success", record.setText("sDescript", "  Acme  ").get("result"));
        assertEquals("Acme", values.get("sDescript"));
        record.setText("nAmountxx", "1,234.50");
        assertEquals(1234.5, values.get("nAmountxx"));
        record.setText("nDaysxxxx", "30");
        assertEquals(30, values.get("nDaysxxxx"));
        record.setText("nDaysxxxx", "");
        assertEquals(0, values.get("nDaysxxxx"));
        record.setText("cCoverage", "1");
        assertEquals("1", values.get("cCoverage"));
        record.setText("cCoverage", "0");
        assertEquals("0", values.get("cCoverage"));
    }

    @Test
    public void setTextRefusesBadNumber() {
        JSONObject loJSON = record.setText("nAmountxx", "abc");
        assertEquals("error", loJSON.get("result"));
        assertEquals("Amount must be a number.", loJSON.get("message"));
        assertNull(values.get("nAmountxx"));
    }

    @Test
    public void getTextGivesBlankForNull() {
        assertEquals("", record.getText("sDescript"));
        values.put("nDaysxxxx", 7);
        assertEquals("7", record.getText("nDaysxxxx"));
    }

    @Test
    public void entryNeedsRequiredFields() throws Exception {
        JSONObject loJSON = record.isEntryOkay();
        assertEquals("Name must not be empty.", loJSON.get("message"));
        values.put("sDescript", "Acme");
        assertEquals("success", record.isEntryOkay().get("result"));
        assertEquals("ENC", values.get("sModified"));
    }

    @Test
    public void entryNeedsSysadmin() throws Exception {
        when(app.getUserLevel()).thenReturn(UserRight.ENCODER);
        values.put("sDescript", "Acme");
        assertEquals("User is not allowed to save record.", record.isEntryOkay().get("message"));
    }

    @Test
    public void browseAddsStatusCondition() {
        assertTrue(record.getSQ_Browse().contains("a.cRecdStat = '1'"));
        record.status("01");
        assertTrue(record.getSQ_Browse().contains("a.cRecdStat IN ('0', '1')"));
    }

    @Test
    public void searchOpensPickedRecord() throws Exception {
        JSONObject loRow = new JSONObject();
        loRow.put("sCodexxxx", "C01");
        JSONObject ok = new JSONObject();
        ok.put("result", "success");
        when(model.openRecord("C01")).thenReturn(ok);
        try (MockedStatic<ShowDialogFX> dialog = mockStatic(ShowDialogFX.class)) {
            dialog.when(() -> ShowDialogFX.Search(any(), anyString(), eq("acme"), eq("ID»Name"),
                    eq("sCodexxxx»sDescript"), eq("a.sCodexxxx»a.sDescript"), eq(1))).thenReturn(loRow);
            assertEquals("success", record.searchRecord("acme", false).get("result"));
        }
        verify(model).openRecord("C01");
    }

    @Test
    public void searchWithNothingPicked() throws Exception {
        try (MockedStatic<ShowDialogFX> dialog = mockStatic(ShowDialogFX.class)) {
            dialog.when(() -> ShowDialogFX.Search(any(), anyString(), anyString(), anyString(),
                    anyString(), anyString(), anyInt())).thenReturn(null);
            assertEquals("No record loaded.", record.searchRecord("x", true).get("message"));
        }
    }

    @Test
    public void setTextDates() {
        assertEquals("success", record.setText("dAffiliat", "2026-11-26").get("result"));
        assertEquals(java.sql.Date.valueOf("2026-11-26"), values.get("dAffiliat"));
        assertEquals("2026-11-26", record.getText("dAffiliat"));
        assertEquals("Date must be a date (yyyy-mm-dd).", record.setText("dAffiliat", "26/11").get("message"));
        record.setText("dAffiliat", "");
        assertNull(values.get("dAffiliat"));
    }

    @Test
    public void choiceKeepsTheCode() {
        record.setText("cBalTypex", "C");
        assertEquals("C", values.get("cBalTypex"));
    }

    @Test
    public void requiredNumbersMustBeAboveZero() {
        FormField amount = FormField.number("n", "N").required(null);
        assertTrue(ParamRecord.isMissing(amount, 0));
        assertTrue(ParamRecord.isMissing(amount, 0.0));
        assertFalse(ParamRecord.isMissing(amount, 12));
        assertFalse(ParamRecord.isMissing(FormField.text("s", "S"), "0"));
    }

    @Test
    public void saveLevelZeroLetsAnyone() throws Exception {
        Sample anyone = new Sample() {
            @Override
            protected int saveLevel() {
                return 0;
            }
        };
        anyone.setApplicationDriver(app);
        anyone.initialize();
        when(app.getUserLevel()).thenReturn(UserRight.ENCODER);
        values.put("sDescript", "Acme");
        assertEquals("success", anyone.isEntryOkay().get("result"));
    }

    @Test
    public void defaultsForSimpleParameters() {
        assertTrue(record.hasActivation());
        assertTrue(record.canUpdate());
        assertTrue(record.actions().isEmpty());
        assertNull(record.afterSave());
        assertFalse(record.hasHistory());
        assertEquals("ACTIVE", record.statusName("1"));
        assertEquals("INACTIVE", record.statusName("0"));
        assertEquals("01", record.browseStatus());
    }

    @Test
    public void reloadNeedsALoadedRecord() throws Exception {
        assertEquals("No record loaded.", record.reload().get("message"));
    }

    @Test
    public void searchWithACondition() throws Exception {
        try (MockedStatic<ShowDialogFX> dialog = mockStatic(ShowDialogFX.class)) {
            dialog.when(() -> ShowDialogFX.Search(any(), anyString(), anyString(), anyString(),
                    anyString(), anyString(), anyInt())).thenReturn(null);
            record.searchWhere("x", false, "a.sProvIDxx = '01'");
            dialog.verify(() -> ShowDialogFX.Search(any(), contains("a.sProvIDxx = '01'"), eq("x"), anyString(),
                    anyString(), anyString(), eq(1)));
        }
    }
}
