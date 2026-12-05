package ph.com.guanzongroup.cas.param.controller;

import java.util.HashMap;
import java.util.Map;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import org.json.simple.JSONObject;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Test kit: map-backed model mocks and an application driver mock. */
final class Kit {

    private Kit() {
    }

    /** A model of the given class whose values live in faValues; edit mode READY. */
    @SuppressWarnings("unchecked")
    static <T extends Model> T model(Class<T> foType, Map<String, Object> faValues, String fsTable) throws Exception {
        T loModel = mock(foType);
        when(loModel.getValue(anyString())).thenAnswer(i -> faValues.get((String) i.getArgument(0)));
        when(loModel.setValue(anyString(), any())).thenAnswer(i -> {
            faValues.put(i.getArgument(0), i.getArgument(1));
            return ok();
        });
        when(loModel.getTable()).thenReturn(fsTable);
        when(loModel.getEditMode()).thenReturn(EditMode.READY);
        return loModel;
    }

    static GRiderCAS app() throws Exception {
        GRiderCAS loApp = mock(GRiderCAS.class);
        when(loApp.getUserLevel()).thenReturn(UserRight.SYSADMIN);
        when(loApp.getUserID()).thenReturn("U001");
        when(loApp.getIndustry()).thenReturn("02");
        when(loApp.Encrypt(anyString())).thenReturn("ENC");
        return loApp;
    }

    /** Starts a controller on a driver (its createModel gives the mock). */
    static <T extends ParamRecord> T start(T foRecord, GRiderCAS foApp) throws Exception {
        foRecord.setApplicationDriver(foApp);
        foRecord.setWithParentClass(false);
        foRecord.initialize();
        return foRecord;
    }

    @SuppressWarnings("unchecked")
    static JSONObject ok() {
        JSONObject loJSON = new JSONObject();
        loJSON.put("result", "success");
        return loJSON;
    }

    static Map<String, Object> values() {
        return new HashMap<>();
    }
}
