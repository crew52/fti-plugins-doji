package com.fti.doji.services;

import java.util.*;

import com.fti.doji.constants.productionOrder.POContextFields;
import com.fti.doji.criteriaModifiers.POCriteriaModifiersCMP;
import com.qcadoo.view.api.components.FieldComponent;
import com.qcadoo.view.api.components.GridComponent;
import com.qcadoo.view.api.components.WindowComponent;
import com.qcadoo.view.api.components.lookup.FilterValueHolder;
import com.qcadoo.view.api.ribbon.Ribbon;
import com.qcadoo.view.api.ribbon.RibbonActionItem;
import com.qcadoo.view.api.ribbon.RibbonGroup;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Service;

import com.qcadoo.model.api.Entity;
import com.qcadoo.model.api.search.SearchCriteriaBuilder;
import com.qcadoo.model.api.search.SearchRestrictions;
import com.qcadoo.view.api.ComponentState;
import com.qcadoo.view.api.ViewDefinitionState;
import com.qcadoo.view.api.components.FormComponent;
import com.qcadoo.view.constants.QcadooViewConstants;

@Service
public class POContextService   {
    private static final String L_PRODUCTION_ORDER = "productionOrder";

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    public void confirmOrChangeContext(ViewDefinitionState view, ComponentState componentState, String[] args) {
        FormComponent formComponent = (FormComponent) view.getComponentByReference(QcadooViewConstants.L_FORM);
        Entity pOContextEntity = prepareContextEntity(formComponent.getEntity());

        if (pOContextEntity.getBooleanField(POContextFields.CONFIRMED)) {
            pOContextEntity = changeContext(view, pOContextEntity);
        } else {
            pOContextEntity = confirmContext(pOContextEntity, args);
        }

        formComponent.setEntity(pOContextEntity);
    }

    public Entity prepareContextEntity(Entity pOContextEntity) {
        SearchCriteriaBuilder searchCriteriaBuilder = pOContextEntity.getDataDefinition().find();
        // --- enum (string field type) ---
        addStringEq(searchCriteriaBuilder, pOContextEntity, POContextFields.GOLD_TYPE);
        addStringEq(searchCriteriaBuilder, pOContextEntity, POContextFields.OPERATION_TYPE);

        // --- find existing ---
        Entity pOContextEntityFromDb = searchCriteriaBuilder.uniqueResult();

        if (pOContextEntityFromDb == null) {
            pOContextEntity.setField(POContextFields.CONFIRMED, false);
            pOContextEntity = pOContextEntity.getDataDefinition().save(pOContextEntity);
        } else {
            Long id = pOContextEntity.getId();
            pOContextEntity = pOContextEntityFromDb;
            if (id == null) {
                pOContextEntity.setField(POContextFields.CONFIRMED, false);
            }
        }

        return pOContextEntity;
    }

    private void addStringEq(SearchCriteriaBuilder scb, Entity e, String field) {
        String value = e.getStringField(field);
        if (StringUtils.isNotBlank(value)) {
            scb.add(SearchRestrictions.eq(field, value));
        } else {
            scb.add(SearchRestrictions.isNull(field));
        }
    }

    private Entity changeContext(ViewDefinitionState view, Entity pOContextEntity) {
        FormComponent formComponent = (FormComponent) view.getComponentByReference(QcadooViewConstants.L_FORM);

        pOContextEntity.setField(POContextFields.CONFIRMED, false);
        pOContextEntity = pOContextEntity.getDataDefinition().save(pOContextEntity);
        formComponent.setEntity(pOContextEntity);

        return pOContextEntity;
    }

    private Entity confirmContext(Entity pOContextEntity, String[] args) {
        pOContextEntity.setField(POContextFields.CONFIRMED, true);
        pOContextEntity = pOContextEntity.getDataDefinition().save(pOContextEntity);

        Long maintenancePOContextEntityId = pOContextEntity.getId();

        Map<String, Object> parameters = new HashMap<>();

        parameters.put("contextId", maintenancePOContextEntityId);

        SqlParameterSource namedParameters = new MapSqlParameterSource(parameters);

        if (args.length > 0 && args[0].equals(L_PRODUCTION_ORDER)) {
            String sql = "update doji_productionOrder set productionOrderContext_id = :contextId";

            jdbcTemplate.update(sql, namedParameters);

        }

        return pOContextEntity;
    }

    private void setGridFilterParameters(ViewDefinitionState view, Entity pOContextEntity) {
        GridComponent gridComponent = (GridComponent) view.getComponentByReference(QcadooViewConstants.L_GRID);

        FilterValueHolder filterValueHolder = gridComponent.getFilterValue();

        // --- String fields ---
        putStringFilter(filterValueHolder, pOContextEntity, POContextFields.GOLD_TYPE, POCriteriaModifiersCMP.E_GOLD_TYPE);
        putStringFilter(filterValueHolder, pOContextEntity, POContextFields.OPERATION_TYPE, POCriteriaModifiersCMP.E_OPERATION_TYPE);
        gridComponent.setFilterValue(filterValueHolder);
    }

    private void putStringFilter(FilterValueHolder filter, Entity context, String contextField, String filterKey) {
        String value = context.getStringField(contextField);
        if (value != null && !value.trim().isEmpty()) {
            filter.put(filterKey, value);
        }
    }

    private void prepareViewWithContext(ViewDefinitionState view, Entity pOContextEntity) {
        setEnableOfRibbonActions(view, false);
        setEnableOfContextTab(view, false);
        setEnableOfMainTab(view, true);

        setGridFilterParameters(view, pOContextEntity);
    }

    private void prepareViewWithEmptyContext(ViewDefinitionState view, Entity maintenanceEventContext) {
        GridComponent grid = (GridComponent) view.getComponentByReference(QcadooViewConstants.L_GRID);
        grid.setEntities(Arrays.asList());

        setEnableOfRibbonActions(view, true);
        setEnableOfContextTab(view, true);
        setEnableOfMainTab(view, false);
    }

    public void beforeRenderListView(final ViewDefinitionState view) {
        FormComponent formComponent = (FormComponent) view.getComponentByReference(QcadooViewConstants.L_FORM);
        Entity pOContextEntity = formComponent.getEntity();

        if (pOContextEntity.getBooleanField(POContextFields.CONFIRMED)) {
            prepareViewWithContext(view, pOContextEntity);
        } else {
            prepareViewWithEmptyContext(view, pOContextEntity);
        }
    }

    private void setEnableOfContextTab(final ViewDefinitionState view, final boolean enabled) {
        view.<FieldComponent>tryFindComponentByReference(POContextFields.GOLD_TYPE).orNull().setEnabled(enabled);
        view.<FieldComponent>tryFindComponentByReference(POContextFields.OPERATION_TYPE).orNull().setEnabled(enabled);
    }

    private void setEnableOfMainTab(ViewDefinitionState view, boolean enabled) {
        view.getComponentByReference(QcadooViewConstants.L_GRID).setEnabled(enabled);
    }

    private void setEnableOfRibbonActions(ViewDefinitionState viewDefinitionState, boolean enabled) {
        WindowComponent window = (WindowComponent) viewDefinitionState.getComponentByReference(QcadooViewConstants.L_WINDOW);
        Ribbon ribbon = window.getRibbon();

        RibbonGroup customActions = ribbon.getGroupByName("customActions");

        if (customActions == null) {
            return;
        }

        for (RibbonActionItem ribbonActionItem : customActions.getItems()) {
            ribbonActionItem.setEnabled(enabled);
            ribbonActionItem.requestUpdate(true);
        }
    }

    public void resetContext(final ViewDefinitionState view, final ComponentState triggerState, final String[] args) {
        String[] fieldRefs = {
                POContextFields.GOLD_TYPE,
                POContextFields.OPERATION_TYPE,
        };

        for (String ref : fieldRefs) {
            FieldComponent field = (FieldComponent) view.getComponentByReference(ref);
            if (field != null) {
                field.setFieldValue(null);
                field.requestComponentUpdateState();
            }
        }

        view.addMessage("doji.productionOrderList.reset.success", ComponentState.MessageType.SUCCESS);
    }

}
