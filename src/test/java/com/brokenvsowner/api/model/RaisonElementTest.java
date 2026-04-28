package com.brokenvsowner.api.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for RaisonElement : construction et ajout de paramètres.
 */
class RaisonElementTest {

    @Test
    void constructor_withId_setsIdAndNullParameters() {
        RaisonElement el = new RaisonElement("OPT123");
        assertEquals("OPT123", el.getId());
        assertNull(el.getParameters()); // null = Gson ne sérialise pas le champ
    }

    @Test
    void defaultConstructor_nullParameters() {
        RaisonElement el = new RaisonElement();
        assertNull(el.getParameters());
    }

    @Test
    void addParameter_firstCall_createsListWithOneEntry() {
        RaisonElement el = new RaisonElement("OPT123");
        el.addParameter("Price", 2000);

        assertNotNull(el.getParameters());
        assertEquals(1, el.getParameters().size());
        assertEquals("Price", el.getParameters().get(0).getName());
        assertEquals(2000, el.getParameters().get(0).getValue());
    }

    @Test
    void addParameter_secondCall_appendsToExistingList() {
        RaisonElement el = new RaisonElement("OPT123");
        el.addParameter("Price", 2000);
        el.addParameter("Quality", 8.8);

        assertEquals(2, el.getParameters().size());
        assertEquals("Quality", el.getParameters().get(1).getName());
        assertEquals(8.8, el.getParameters().get(1).getValue());
    }

    @Test
    void addParameter_stringValue_stored() {
        RaisonElement el = new RaisonElement("OPT123");
        el.addParameter("Duration", "unlimited");

        assertEquals("unlimited", el.getParameters().get(0).getValue());
    }

    @Test
    void setId_updatesId() {
        RaisonElement el = new RaisonElement("OLD");
        el.setId("NEW");
        assertEquals("NEW", el.getId());
    }

    @Test
    void setLabel_updatesLabel() {
        RaisonElement el = new RaisonElement("OPT123");
        el.setLabel("My Label");
        assertEquals("My Label", el.getLabel());
    }
}
