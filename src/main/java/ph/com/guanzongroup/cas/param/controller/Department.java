package ph.com.guanzongroup.cas.param.controller;

import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.Lookup;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Department;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/**
 * Department: name, code, contacts and the people assigned (picked from
 * Client_Master, as the integsys screen).
 *
 * <p>
 * Fixed from integsys: each person field saves to the column it shows. The
 * integsys screen saved "Department Head" into sHAssgnID while showing
 * sDeptHead, and "Head Assign" into sDeptHead while showing sHAssgnID.</p>
 */
public class Department extends ParamRecord {

    private static final Lookup PERSON = Lookup.of("Client_Master", "sClientID", "sCompnyNm", "Client ID»Name");

    private static final ParamForm FORM = ParamForm.of("Department", "sDeptIDxx", "sDeptName")
            .search("ID»Department»Code", "sDeptIDxx»sDeptName»sDeptCode", "a.sDeptIDxx»a.sDeptName»a.sDeptCode")
            .field(FormField.text("sDeptIDxx", "Department ID").readOnly())
            .field(FormField.text("sDeptName", "Department name").required("Description must not be empty."))
            .field(FormField.text("sDeptCode", "Department code").required("Department code must not be empty."))
            .field(FormField.text("sMobileNo", "Mobile no."))
            .field(FormField.text("sEMailAdd", "E-mail"))
            .field(FormField.lookup("sDeptHead", "Department head", PERSON))
            .field(FormField.lookup("sHAssgnID", "Head assign", PERSON))
            .field(FormField.lookup("sSAssgnID", "Supervisor assign", PERSON));

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Department createModel() {
        return new ParamModels(poGRider).Department();
    }

    @Override
    public Model_Department getModel() {
        return (Model_Department) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sDeptIDxx, a.sDeptName, a.sDeptCode, a.cRecdStat, a.sModified, a.dModified FROM Department a";
    }
}
