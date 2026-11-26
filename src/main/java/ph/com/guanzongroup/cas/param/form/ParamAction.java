package ph.com.guanzongroup.cas.param.form;

import java.util.function.Predicate;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.controller.ParamRecord;

/**
 * A button a parameter adds to the shared screen's toolbar (Confirm, Void,
 * ...): shown on a loaded record when its condition holds, asks its question,
 * runs, then the record is reloaded.
 */
public final class ParamAction {

    /** The work of an action (a controller call). */
    public interface Run {

        JSONObject run(ParamRecord foRecord) throws Exception;
    }

    private final String key;
    private final String label;
    private final String glyph;
    private final String question;
    private final Predicate<ParamRecord> shownWhen;
    private final Run run;

    private ParamAction(String fsKey, String fsLabel, String fsGlyph, String fsQuestion,
            Predicate<ParamRecord> foShownWhen, Run foRun) {
        key = fsKey;
        label = fsLabel;
        glyph = fsGlyph;
        question = fsQuestion;
        shownWhen = foShownWhen;
        run = foRun;
    }

    /**
     * fsKey: the user access action ("CONFIRM"); fsGlyph: a FontAwesome name
     * ("CHECK"); fsQuestion: asked first (null: none).
     */
    public static ParamAction of(String fsKey, String fsLabel, String fsGlyph, String fsQuestion,
            Predicate<ParamRecord> foShownWhen, Run foRun) {
        return new ParamAction(fsKey, fsLabel, fsGlyph, fsQuestion, foShownWhen, foRun);
    }

    public String getKey() {
        return key;
    }

    public String getLabel() {
        return label;
    }

    public String getGlyph() {
        return glyph;
    }

    public String getQuestion() {
        return question;
    }

    /** Whether the button shows for this loaded record. */
    public boolean isShown(ParamRecord foRecord) {
        return shownWhen == null || shownWhen.test(foRecord);
    }

    public JSONObject run(ParamRecord foRecord) throws Exception {
        return run.run(foRecord);
    }
}
