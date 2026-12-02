package com.qcadoo.mes.basicProductionCounting.hooks;

import com.qcadoo.mes.basicProductionCounting.constants.ProductionCountingQuantityFields;
import com.qcadoo.mes.basicProductionCounting.constants.SectionFieldsBPC;
import com.qcadoo.model.api.DataDefinition;
import com.qcadoo.model.api.Entity;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class SectionHooksBPC {

    public boolean validatesWith(final DataDefinition sectionDD, final Entity section) {
        return checkSectionUnit(sectionDD, section);
    }

    private boolean checkSectionUnit(final DataDefinition sectionDD, final Entity section) {
        Entity parent = section.getBelongsToField(SectionFieldsBPC.PRODUCTION_COUNTING_QUANTITY);

        if (Objects.isNull(parent)) {
            return true;
        }

        String unit = section.getStringField(SectionFieldsBPC.UNIT);
        Long sectionId = section.getId();

        boolean hasDifferentUnit = parent.getHasManyField(ProductionCountingQuantityFields.SECTIONS).stream()
                .filter(otherSection -> Objects.isNull(sectionId) || !sectionId.equals(otherSection.getId()))
                .anyMatch(otherSection -> !Objects.equals(unit, otherSection.getStringField(SectionFieldsBPC.UNIT)));

        if (hasDifferentUnit) {
            section.addError(sectionDD.getField(SectionFieldsBPC.UNIT), "technologies.section.unit.error.differentUnits");

            return false;
        }

        return true;
    }

}
