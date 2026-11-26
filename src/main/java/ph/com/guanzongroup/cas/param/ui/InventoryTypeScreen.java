package ph.com.guanzongroup.cas.param.ui;

import ph.com.guanzongroup.cas.param.controller.ParamRecord;
import ph.com.guanzongroup.cas.param.services.ParamControllers;

/** The InventoryType parameter in the shared parameter screen. */
public class InventoryTypeScreen extends ParamScreen {

    @Override
    protected ParamRecord createRecord(ParamControllers foControllers) throws Exception {
        return foControllers.InventoryType();
    }
}
