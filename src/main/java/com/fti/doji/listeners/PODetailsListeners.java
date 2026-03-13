package com.fti.doji.listeners;
import com.fti.doji.constants.productionOrder.ProductionOrderFields;
import com.fti.qm.utils.DecimalFieldFormatter;
import com.qcadoo.model.api.Entity;
import com.qcadoo.view.api.ComponentState;
import com.qcadoo.view.api.ViewDefinitionState;
import com.qcadoo.view.api.components.FieldComponent;
import com.qcadoo.view.api.components.FormComponent;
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

        FormComponent form = (FormComponent) view.getComponentByReference(QcadooViewConstants.L_FORM);

        if (status == null || form == null) {
            return;
        }

        // mở cho chỉnh sửa
        if (!status.isEnabled()) {
            status.setEnabled(true);
            view.addMessage("doji.productionOrder.status.edit", ComponentState.MessageType.INFO);
            return;
        }

        // save status
        Entity entity = form.getEntity();
        String newStatus = (String) status.getFieldValue();

        entity.setField(ProductionOrderFields.STATUS, newStatus);
        entity.getDataDefinition().save(entity);

        status.setEnabled(false);

        view.addMessage("doji.productionOrder.status.saved", ComponentState.MessageType.SUCCESS);
    }

    public void changeWeight(final ViewDefinitionState view,
                             final ComponentState state,
                             final String[] args) {

        FieldComponent weight =
                (FieldComponent) view.getComponentByReference("weight");

        FieldComponent worker =
                (FieldComponent) view.getComponentByReference("worker");

        FormComponent form =
                (FormComponent) view.getComponentByReference("form");

        if (weight == null || worker == null || form == null) {
            return;
        }

        // mở cho nhập
        if (!weight.isEnabled()) {

            weight.setEnabled(true);
            worker.setEnabled(true);

            view.addMessage("doji.productionOrder.weight.edit",
                    ComponentState.MessageType.INFO);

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

        view.addMessage("doji.productionOrder.weight.saved",
                ComponentState.MessageType.SUCCESS);
    }

    public void printPO(final ViewDefinitionState view, final ComponentState state, final String[] args) {
        FormComponent poForm = (FormComponent) view.getComponentByReference(QcadooViewConstants.L_FORM);

        Entity po = poForm.getEntity();

        view.redirectTo("/doji/productionOrder." + args[0] + "?id=" + po.getId(), true, false);
    }

}
