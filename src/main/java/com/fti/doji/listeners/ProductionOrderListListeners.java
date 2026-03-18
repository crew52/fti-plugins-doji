package com.fti.doji.listeners;

import com.fti.doji.services.POContextService;
import com.qcadoo.view.api.ComponentState;
import com.qcadoo.view.api.ViewDefinitionState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductionOrderListListeners {

    @Autowired
    private POContextService pOContextService;

    public void confirmContext(final ViewDefinitionState viewDefinitionState, final ComponentState triggerState,
                               final String args[]) {
        pOContextService.confirmOrChangeContext(viewDefinitionState, triggerState, args);
    }

    public void resetContextDirect(final ViewDefinitionState viewDefinitionState, final ComponentState triggerState, final String[] args) {
        pOContextService.resetContext(viewDefinitionState, triggerState, args);
    }
}
