package org.openmrs.module.bedmanagement;

import org.junit.Test;
import org.openmrs.module.bedmanagement.constants.BedState;

import static org.junit.Assert.*;

public class BedStateTest {
    
    @Test
    public void shouldHaveCorrectEnumValues() {
        BedState[] expectedValues = {BedState.NEEDS_MAINTENANCE, BedState.NEW, BedState.OUT_OF_ORDER};
        assertArrayEquals(expectedValues, BedState.values());
    }
    
    @Test
    public void shouldReturnCorrectValueOf() {
        assertEquals(BedState.NEEDS_MAINTENANCE, BedState.valueOf("NEEDS_MAINTENANCE"));
        assertEquals(BedState.NEW, BedState.valueOf("NEW"));
        assertEquals(BedState.OUT_OF_ORDER, BedState.valueOf("OUT_OF_ORDER"));
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void shouldThrowExceptionForInvalidValue() {
        BedState.valueOf("INVALID_STATE");
    }
    
    @Test
    public void shouldHaveCorrectToStringValues() {
        assertEquals("NEEDS_MAINTENANCE", BedState.NEEDS_MAINTENANCE.toString());
        assertEquals("NEW", BedState.NEW.toString());
        assertEquals("OUT_OF_ORDER", BedState.OUT_OF_ORDER.toString());
    }
}
