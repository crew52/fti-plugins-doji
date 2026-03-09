package com.fti.doji.criteriaModifiers;

import com.fti.doji.constants.productionOrder.POListDtoFields;
import com.qcadoo.model.api.search.SearchCriteriaBuilder;
import com.qcadoo.model.api.search.SearchRestrictions;
import com.qcadoo.view.api.components.lookup.FilterValueHolder;
import org.springframework.stereotype.Service;

@Service
public class POCriteriaModifiersCMP {
    public static final String E_GOLD_TYPE = "goldType";
    public static final String E_OPERATION_TYPE = "operationType";

    public void showPOFromContext(final SearchCriteriaBuilder searchCriteriaBuilder,
                                   final FilterValueHolder filterValueHolder) {
        // Filter by enum fields
        if (filterValueHolder.has(E_GOLD_TYPE)) {
            searchCriteriaBuilder.add(SearchRestrictions.eq(POListDtoFields.GOLD_TYPE, filterValueHolder.getString(E_GOLD_TYPE)));
        }
        if (filterValueHolder.has(E_OPERATION_TYPE)) {
            searchCriteriaBuilder.add(SearchRestrictions.eq(POListDtoFields.OPERATION_TYPE, filterValueHolder.getString(E_OPERATION_TYPE)));
        }
    }
}
