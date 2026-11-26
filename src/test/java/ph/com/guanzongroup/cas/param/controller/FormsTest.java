package ph.com.guanzongroup.cas.param.controller;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;
import ph.com.guanzongroup.cas.param.form.FieldType;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamForm;

import static org.junit.Assert.*;

/** Every parameter's form: keys, search columns, lookups and choices fit together. */
public class FormsTest {

    static List<ParamRecord> all() {
        return Arrays.asList(new AccountChart(), new AffiliatedCompany(), new Banks(), new BanksBranch(), new Barangay(),
                new Bin(), new Brand(), new Category(), new Color(), new ColorDetail(), new Company(), new Country(),
                new Department(), new Industry(), new InventoryCountType(), new InventoryLocation(), new InventoryType(),
                new Made(), new Measure(), new Model(), new ModelVariant(), new Project(), new Province(), new Region(),
                new Relationship(), new Section(), new TaxCode(), new Term(), new TownCity(), new TransactionAccountChart(),
                new UnitConversion(), new Warehouse());
    }

    @Test
    public void everyFormIsConsistent() {
        Set<String> titles = new HashSet<>();
        for (ParamRecord record : all()) {
            ParamForm form = record.form();
            String name = record.getClass().getSimpleName();
            assertTrue(name + " title", titles.add(form.getTitle()));
            assertNotNull(name + " key field", form.field(form.getKeyColumn()));
            assertNotNull(name + " name field", form.field(form.getNameColumn()));
            int headers = form.getSearchHeaders().split("»").length;
            assertEquals(name + " columns", headers, form.getSearchColumns().split("»").length);
            assertEquals(name + " criteria", headers, form.getSearchCriteria().split("»").length);
            assertTrue(name + " key in search", Arrays.asList(form.getSearchColumns().split("»")).contains(form.getKeyColumn()));
            Set<String> columns = new HashSet<>();
            for (FormField field : form.getFields()) {
                assertTrue(name + " duplicate " + field.getColumn(), columns.add(field.getColumn()));
                if (field.getType() == FieldType.LOOKUP) {
                    assertNotNull(name + " lookup " + field.getColumn(), field.getLookup());
                    assertTrue(field.getLookup().getSearchSql().contains("FROM " + field.getLookup().getTable()));
                }
                if (field.getType() == FieldType.CHOICE) {
                    assertFalse(name + " choices " + field.getColumn(), field.getChoices().isEmpty());
                }
            }
            //the key is filled by the program or typed (newOnly), never left editable by mistake on update,
            //except the account code (Account_Chart keeps old keys, so it may change)
            FormField key = form.field(form.getKeyColumn());
            if (!(record instanceof AccountChart)) {
                assertTrue(name + " key protected", key.isReadOnly() || key.isNewOnly());
            }
        }
    }

    @Test
    public void typedCodesWhereTheTableHasNoNumber() {
        //tables without an automatic code: the user types it when adding
        for (ParamRecord record : Arrays.asList(new Company(), new ColorDetail(), new TaxCode(),
                new TransactionAccountChart(), new Project())) {
            FormField key = record.form().field(record.form().getKeyColumn());
            assertTrue(record.getClass().getSimpleName(), key.isNewOnly());
            assertTrue(key.isEditable(true));
            assertFalse(key.isEditable(false));
        }
    }

    @Test
    public void lookupsFixTheIntegsysColumnMixUps() {
        //integsys saved these screens' lookups into the wrong columns
        assertEquals("Region", new Province().form().field("sRegionID").getLookup().getTable());
        assertEquals("Color", new ColorDetail().form().field("sColorCde").getLookup().getTable());
        assertEquals("TownCity", new BanksBranch().form().field("sTownIDxx").getLookup().getTable());
        assertEquals("Section", new InventoryLocation().form().field("sSectnIDx").getLookup().getTable());
    }

    @Test
    public void accountChartChoices() {
        ParamForm form = new AccountChart().form();
        assertEquals("Liability", form.field("cAcctType").choiceLabel("L"));
        assertEquals("C", form.field("cBalTypex").choiceCode("Credit"));
        assertEquals(FieldType.AREA, form.field("sRemarksx").getType());
    }
}
