package com.fti.doji.resolvers;

import com.fti.doji.constants.productionOrder.POListDtoFields;
import com.google.common.collect.Sets;
import com.qcadoo.model.api.Entity;
import com.qcadoo.view.constants.RowStyle;
import org.springframework.stereotype.Service;

import java.util.Set;
@Service
public class PORowStyleResolver {
    public Set<String> resolveRowStyle(final Entity event) {
        final Set<String> rowStyles = Sets.newHashSet();

        String status = event.getStringField(POListDtoFields.STATUS);

        if (POListDtoFields.Status.HOAN_THANH.equals(status)) {
            rowStyles.add(RowStyle.GREEN_BACKGROUND);
        }

        return rowStyles;
    }
}
