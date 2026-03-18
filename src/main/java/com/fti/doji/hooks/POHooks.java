package com.fti.doji.hooks;

import com.fti.doji.services.POContextService;
import com.qcadoo.view.api.ViewDefinitionState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class POHooks {
    @Autowired
    private POContextService pOContextService;

    public final void onBeforeRenderPOListView(final ViewDefinitionState view) {
        pOContextService.beforeRenderListView(view);
    }
}
