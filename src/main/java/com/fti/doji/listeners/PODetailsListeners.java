package com.fti.doji.listeners;
import com.fti.doji.constants.productionOrder.ProductionOrderFields;
import com.fti.qm.utils.DecimalFieldFormatter;
import com.qcadoo.model.api.Entity;
import com.qcadoo.view.api.ComponentState;
import com.qcadoo.view.api.ViewDefinitionState;
import com.qcadoo.view.api.components.FieldComponent;
import com.qcadoo.view.api.components.FormComponent;
import com.qcadoo.view.api.components.WindowComponent;
import com.qcadoo.view.api.ribbon.Ribbon;
import com.qcadoo.view.api.ribbon.RibbonGroup;
import com.qcadoo.view.api.ribbon.RibbonActionItem;
import com.qcadoo.view.constants.QcadooViewConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PODetailsListeners {
    @Autowired
    protected DecimalFieldFormatter decimalFieldFormatter;

    public void changeStatus(final ViewDefinitionState view, final ComponentState state, final String[] args) {

        FieldComponent status = (FieldComponent) view.getComponentByReference(ProductionOrderFields.STATUS);
        FieldComponent note = (FieldComponent) view.getComponentByReference(ProductionOrderFields.NOTE);
        FieldComponent noteStatus = (FieldComponent) view.getComponentByReference("noteStatus");

        FormComponent form = (FormComponent) view.getComponentByReference(QcadooViewConstants.L_FORM);

        if (status == null || form == null) {
            return;
        }

        // mở cho chỉnh sửa
        if (!status.isEnabled()) {
            status.setEnabled(true);
            noteStatus.setVisible(true);
            note.setEnabled(false);
            handleRibbon(view, true, "status");
            view.addMessage("doji.productionOrder.status.edit", ComponentState.MessageType.INFO);
            return;
        }

        // save status
        Entity entity = form.getEntity();
        String newStatus = (String) status.getFieldValue();

        entity.setField(ProductionOrderFields.STATUS, newStatus);
        entity.getDataDefinition().save(entity);

        status.setEnabled(false);
        noteStatus.setVisible(false);
        note.setEnabled(true);
        handleRibbon(view, false, "status");

        view.addMessage("doji.productionOrder.status.saved", ComponentState.MessageType.SUCCESS);
    }

    public void changeWeight(final ViewDefinitionState view,
                             final ComponentState state,
                             final String[] args) {

        FieldComponent weight = (FieldComponent) view.getComponentByReference("weight");

        FieldComponent worker = (FieldComponent) view.getComponentByReference("worker");

        FieldComponent note = (FieldComponent) view.getComponentByReference(ProductionOrderFields.NOTE);

        FieldComponent noteWeight = (FieldComponent) view.getComponentByReference("noteWeight");

        FormComponent form = (FormComponent) view.getComponentByReference(QcadooViewConstants.L_FORM);

        if (weight == null || worker == null || form == null) {
            return;
        }

        // mở cho nhập
        if (!weight.isEnabled()) {

            weight.setEnabled(true);
            worker.setEnabled(true);
            noteWeight.setVisible(true);
            note.setEnabled(false);
            handleRibbon(view, true, "weight");
            view.addMessage("doji.productionOrder.weight.edit", ComponentState.MessageType.INFO);

            return;
        }

        Entity entity = form.getEntity();

        Object weightValue = weight.getFieldValue();

        BigDecimal weightDecimal = null;

        if (weightValue != null) {
            weightDecimal = new BigDecimal(
                    weightValue.toString().replace(",", ".")
            );
        }

        entity.setField("weight", weightDecimal);
        entity.setField("worker", worker.getFieldValue());

        entity.getDataDefinition().save(entity);

        weight.setEnabled(false);
        worker.setEnabled(false);
        noteWeight.setVisible(false);
        note.setEnabled(true);

        handleRibbon(view, false, "weight");
        view.addMessage("doji.productionOrder.weight.saved", ComponentState.MessageType.SUCCESS);
    }

    public void printPO(final ViewDefinitionState view, final ComponentState state, final String[] args) {
        FormComponent poForm = (FormComponent) view.getComponentByReference(QcadooViewConstants.L_FORM);

        Entity po = poForm.getEntity();

        view.redirectTo("/doji/productionOrder." + args[0] + "?id=" + po.getId(), true, false);
    }

    private void handleRibbon(ViewDefinitionState view, boolean editing, String mode) {

        WindowComponent window = (WindowComponent) view.getComponentByReference(QcadooViewConstants.L_WINDOW);
        Ribbon ribbon = window.getRibbon();

        RibbonGroup actions = ribbon.getGroupByName("actions");
        RibbonGroup managements = ribbon.getGroupByName("managements");

        // 👉 changeStatus mode
        if ("status".equals(mode)) {

            if (actions != null) {
                for (RibbonActionItem item : actions.getItems()) {
                    if ("save".equals(item.getName()) ) {
                        item.setEnabled(!editing);
                        item.requestUpdate(true);
                    }
                }
            }

            if (managements != null) {
                for (RibbonActionItem item : managements.getItems()) {
                    if ("changeWeight".equals(item.getName())) {
                        item.setEnabled(!editing);
                        item.requestUpdate(true);
                    }
                }
            }
        }

        // 👉 changeWeight mode
        if ("weight".equals(mode)) {

            if (managements != null) {
                for (RibbonActionItem item : managements.getItems()) {
                    if ("changeStatus".equals(item.getName())) {
                        item.setEnabled(!editing);
                        item.requestUpdate(true);
                    }
                }
            }
        }
    }

}
