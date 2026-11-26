package ph.com.guanzongroup.cas.param.form;

import org.junit.Test;

import static org.junit.Assert.*;

public class FormTest {

    @Test
    public void lookupSql() {
        Lookup l = Lookup.of("Industry", "sIndstCdx", "sDescript", "Code»Industry");
        assertTrue(l.getSearchSql().contains("FROM Industry"));
        assertTrue(l.getSearchSql().contains("cRecdStat = '1'"));
        assertEquals("sIndstCdx»sDescript", l.getColumns());
        assertTrue(l.nameSql("'01'").contains("sIndstCdx = '01'"));
    }

    @Test
    public void fieldDefaults() {
        FormField f = FormField.text("sName", "Name").required(null);
        assertTrue(f.isRequired());
        assertEquals("Name must not be empty.", f.getRequiredMessage());
        assertFalse(f.isReadOnly());
        assertEquals(FieldType.NUMBER, FormField.number("n", "N").wholeNumber().getType());
    }

    @Test
    public void formKeepsOrder() {
        ParamForm form = ParamForm.of("T", "a", "b").field(FormField.text("a", "A")).field(FormField.text("b", "B"));
        assertEquals("a", form.getFields().get(0).getColumn());
        assertEquals("B", form.field("b").getLabel());
        assertNull(form.field("c"));
    }

    @Test
    public void lookupConditions() {
        Lookup l = Lookup.of("Model", "sModelIDx", "sDescript", "ID»Model").where("sMainModl = ''");
        assertTrue(l.getSearchSql().contains("AND (sMainModl = '')"));
        assertTrue(l.getSearchSql("sBrandIDx = 'B1'").endsWith("AND (sBrandIDx = 'B1')"));
        assertFalse(Lookup.of("Model", "a", "b", "h").getSearchSql("").contains("AND"));
    }

    @Test
    public void choices() {
        FormField f = FormField.choice("c", "C", "M", "Monthly", "A", "Annual");
        assertEquals("Annual", f.choiceLabel("A"));
        assertEquals("M", f.choiceCode("Monthly"));
        assertEquals("", f.choiceLabel("X"));
        assertEquals(2, f.getChoices().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void choicesComeInPairs() {
        FormField.choice("c", "C", "M");
    }

    @Test
    public void newOnlyFields() {
        FormField f = FormField.text("k", "K").newOnly();
        assertTrue(f.isEditable(true));
        assertFalse(f.isEditable(false));
        assertFalse(FormField.text("k", "K").readOnly().isEditable(true));
    }
}
