/**
 * ***************************************************************************
 * Copyright (c) 2010 Qcadoo Limited
 * Project: Qcadoo MES
 * Version: 1.4
 *
 * This file is part of Qcadoo.
 *
 * Qcadoo is free software; you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation; either version 3 of the License,
 * or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty
 * of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA  02110-1301  USA
 * ***************************************************************************
 */
package com.qcadoo.mes.basicProductionCounting.hooks;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.qcadoo.mes.basicProductionCounting.constants.ProductionCountingQuantityFields;
import com.qcadoo.mes.basicProductionCounting.constants.SectionFieldsBPC;
import com.qcadoo.model.api.DataDefinition;
import com.qcadoo.model.api.Entity;
import com.qcadoo.model.api.EntityList;
import com.qcadoo.model.api.FieldDefinition;

public class SectionHooksBPCTest {

    private static final String L_ERROR = "technologies.section.unit.error.differentUnits";

    private SectionHooksBPC sectionHooks;

    @Mock
    private DataDefinition sectionDD;

    @Mock
    private FieldDefinition unitField;

    @Mock
    private Entity section, parent;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);

        sectionHooks = new SectionHooksBPC();

        given(sectionDD.getField(SectionFieldsBPC.UNIT)).willReturn(unitField);
        given(section.getBelongsToField(SectionFieldsBPC.PRODUCTION_COUNTING_QUANTITY)).willReturn(parent);
    }

    private Entity existingSection(final Long id, final String unit) {
        Entity entity = mock(Entity.class);

        given(entity.getId()).willReturn(id);
        given(entity.getStringField(SectionFieldsBPC.UNIT)).willReturn(unit);

        return entity;
    }

    private void givenSection(final Long id, final String unit, final Entity... sections) {
        given(section.getId()).willReturn(id);
        given(section.getStringField(SectionFieldsBPC.UNIT)).willReturn(unit);

        EntityList sectionList = mock(EntityList.class);

        given(sectionList.stream()).willAnswer(invocation -> Arrays.stream(sections));
        given(parent.getHasManyField(ProductionCountingQuantityFields.SECTIONS)).willReturn(sectionList);
    }

    @Test
    public void shouldAcceptFirstSection() {
        givenSection(null, "m");

        assertTrue(sectionHooks.validatesWith(sectionDD, section));
        verify(section, never()).addError(any(FieldDefinition.class), anyString());
    }

    @Test
    public void shouldAcceptNewSectionWithSameUnit() {
        givenSection(null, "m", existingSection(1L, "m"), existingSection(2L, "m"));

        assertTrue(sectionHooks.validatesWith(sectionDD, section));
    }

    @Test
    public void shouldRejectNewSectionWithDifferentUnit() {
        givenSection(null, "cm", existingSection(1L, "m"));

        assertFalse(sectionHooks.validatesWith(sectionDD, section));
        verify(section).addError(unitField, L_ERROR);
    }

    @Test
    public void shouldRejectWhenAnyOtherSectionHasDifferentUnit() {
        givenSection(null, "m", existingSection(1L, "m"), existingSection(2L, "cm"));

        assertFalse(sectionHooks.validatesWith(sectionDD, section));
        verify(section).addError(unitField, L_ERROR);
    }

    @Test
    public void shouldAcceptEditingOnlySectionWithNewUnit() {
        givenSection(1L, "cm", existingSection(1L, "m"));

        assertTrue(sectionHooks.validatesWith(sectionDD, section));
    }

    @Test
    public void shouldIgnoreStoredVersionOfEditedFirstSection() {
        givenSection(1L, "cm", existingSection(1L, "m"), existingSection(2L, "cm"));

        assertTrue(sectionHooks.validatesWith(sectionDD, section));
    }

    @Test
    public void shouldRejectEditedSectionWithDifferentUnitThanOthers() {
        givenSection(2L, "cm", existingSection(1L, "m"), existingSection(2L, "m"));

        assertFalse(sectionHooks.validatesWith(sectionDD, section));
        verify(section).addError(unitField, L_ERROR);
    }

    @Test
    public void shouldRejectMissingUnitWithoutNullPointerException() {
        givenSection(null, null, existingSection(1L, "m"));

        assertFalse(sectionHooks.validatesWith(sectionDD, section));
        verify(section).addError(unitField, L_ERROR);
    }

    @Test
    public void shouldAcceptSectionWithoutParent() {
        given(section.getBelongsToField(SectionFieldsBPC.PRODUCTION_COUNTING_QUANTITY)).willReturn(null);

        assertTrue(sectionHooks.validatesWith(sectionDD, section));
    }

}
