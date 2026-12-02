package com.qcadoo.mes.technologies.hooks;

import com.qcadoo.mes.technologies.constants.OperationProductInComponentFields;
import com.qcadoo.mes.technologies.constants.SectionFields;
import com.qcadoo.model.api.DataDefinition;
import com.qcadoo.model.api.Entity;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class SectionHooks {

    public boolean validatesWith(final DataDefinition sectionDD, final Entity section) {
        return checkSectionUnit(sectionDD, section);
    }

    private boolean checkSectionUnit(final DataDefinition sectionDD, final Entity section) {
        Entity parent = section.getBelongsToField(SectionFields.OPERATION_PRODUCT_IN_COMPONENT);

        if (Objects.isNull(parent)) {
            return true;
        }

        String unit = section.getStringField(SectionFields.UNIT);
        Long sectionId = section.getId();

        boolean hasDifferentUnit = parent.getHasManyField(OperationProductInComponentFields.SECTIONS).stream()
                .filter(otherSection -> Objects.isNull(sectionId) || !sectionId.equals(otherSection.getId()))
                .anyMatch(otherSection -> !Objects.equals(unit, otherSection.getStringField(SectionFields.UNIT)));

        if (hasDifferentUnit) {
            section.addError(sectionDD.getField(SectionFields.UNIT), "technologies.section.unit.error.differentUnits");

            return false;
        }

        return true;
    }

}
