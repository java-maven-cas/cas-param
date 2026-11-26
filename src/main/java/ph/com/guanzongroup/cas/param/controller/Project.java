package ph.com.guanzongroup.cas.param.controller;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.form.FormField;
import ph.com.guanzongroup.cas.param.form.ParamAction;
import ph.com.guanzongroup.cas.param.form.ParamForm;
import ph.com.guanzongroup.cas.param.model.Model_Project;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/**
 * Project (the PO's reference / project title), as cas-parameter's Project.
 *
 * <ul>
 * <li>Only users of the department in the system property
 * "allowed.department" (Engineering Services) may save or change it.</li>
 * <li>Statuses: open, confirmed, cancelled, void. An open project can be
 * updated, confirmed or voided; a confirmed one cancelled. Saving offers to
 * confirm. Every change keeps a status history.</li>
 * <li>Project has no automatic number: the code is typed when adding.</li>
 * </ul>
 */
public class Project extends ParamRecord {

    public static final String OPEN = "0";
    public static final String CONFIRMED = "1";
    public static final String CANCELLED = "3";
    public static final String VOID = "4";

    private static final ParamForm FORM = ParamForm.of("Project", "sProjCode", "sProjDesc")
            .search("Project ID»Description»Status", "sProjCode»sProjDesc»cRecdStat", "a.sProjCode»a.sProjDesc»a.cRecdStat")
            .field(FormField.text("sProjCode", "Project code").newOnly().required("Project Code must not be empty."))
            .field(FormField.text("sProjDesc", "Description").required("Project Description must not be empty."));

    private static final ParamAction CONFIRM = ParamAction.of("CONFIRM", "Confirm", "CHECK", "Confirm this project?",
            r -> OPEN.equals(r.getStatus()), r -> ((Project) r).confirm());

    @Override
    public ParamForm form() {
        return FORM;
    }

    @Override
    protected Model_Project createModel() {
        return new ParamModels(poGRider).Project();
    }

    @Override
    public Model_Project getModel() {
        return (Model_Project) super.getModel();
    }

    @Override
    protected String browseSql() {
        return "SELECT a.sProjCode, a.sProjDesc, a.cRecdStat, a.sModified, a.dModified FROM Project a";
    }

    @Override
    public String browseStatus() {
        return "0134";
    }

    @Override
    protected int saveLevel() {
        return 0;
    }

    /** Only the department named by "allowed.department" may save. */
    @Override
    public JSONObject isEntryOkay() throws SQLException {
        String lsAllowed = System.getProperty("allowed.department");
        if (lsAllowed == null || !lsAllowed.equals(poGRider.getDepartment())) {
            return error("You do not have permission to save this record."
                    + "\nOnly users from the Engineering Services department are allowed.");
        }
        return super.isEntryOkay();
    }

    public JSONObject confirm() throws Exception {
        return changeStatus(CONFIRMED, "Record was already confirmed.", "Record successfully confirmed.");
    }

    public JSONObject cancel() throws Exception {
        return changeStatus(CANCELLED, "Record was already cancelled.", "Record successfully cancelled.");
    }

    public JSONObject voidRecord() throws Exception {
        return changeStatus(VOID, "Record was already voided.", "Record successfully voided.");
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
            case CONFIRMED:
                return "CONFIRMED";
            case CANCELLED:
                return "CANCELLED";
            case VOID:
                return "VOID";
            default:
                return "UNKNOWN";
        }
    }

    @Override
    public boolean isStatusActive(String fsStatus) {
        return OPEN.equals(fsStatus) || CONFIRMED.equals(fsStatus);
    }

    @Override
    public List<ParamAction> actions() {
        List<ParamAction> laActions = new ArrayList<>();
        laActions.add(CONFIRM);
        laActions.add(ParamAction.of("VOID", "Void", "BAN", "Void this project?",
                r -> OPEN.equals(r.getStatus()), r -> ((Project) r).voidRecord()));
        laActions.add(ParamAction.of("CANCEL", "Cancel project", "TIMES_CIRCLE", "Cancel this project?",
                r -> CONFIRMED.equals(r.getStatus()), r -> ((Project) r).cancel()));
        return laActions;
    }

    @Override
    public ParamAction afterSave() {
        return CONFIRM;
    }

    @Override
    public boolean hasHistory() {
        return true;
    }
}
