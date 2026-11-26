package ph.com.guanzongroup.cas.param.ui;

import ph.com.guanzongroup.cas.param.controller.ParamRecord;
import ph.com.guanzongroup.cas.param.services.ParamControllers;

/** The Banks parameter in the shared parameter screen. */
public class BanksScreen extends ParamScreen {

    @Override
    protected ParamRecord createRecord(ParamControllers foControllers) throws Exception {
        return foControllers.Banks();
    }
}
