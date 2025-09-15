package org.openmrs.module.bedmanagement;

import org.junit.Before;
import org.junit.Test;
import org.openmrs.module.bedmanagement.constants.BedState;
import org.openmrs.module.bedmanagement.entity.Bed;
import org.openmrs.module.bedmanagement.entity.BedType;

import static org.junit.Assert.*;

public class BedEntityTest {
    
    private Bed bed;
    private BedType bedType;
    
    @Before
    public void setUp() {
        bed = new Bed();
        bedType = new BedType();
        bedType.setName("General Bed");
        bedType.setId(1);
    }
    
    @Test
    public void shouldSetAndGetBedState() {
        bed.setState(BedState.NEW);
        assertEquals(BedState.NEW, bed.getState());
    }
    
    @Test
    public void shouldSetBedStateToNeedsMaintenance() {
        bed.setState(BedState.NEEDS_MAINTENANCE);
        assertEquals(BedState.NEEDS_MAINTENANCE, bed.getState());
    }
    
    @Test
    public void shouldSetBedStateToOutOfOrder() {
        bed.setState(BedState.OUT_OF_ORDER);
        assertEquals(BedState.OUT_OF_ORDER, bed.getState());
    }
    
    @Test
    public void shouldHaveDefaultStateAsNull() {
        assertNull(bed.getState());
    }
    
    @Test
    public void shouldAllowStateChange() {
        bed.setState(BedState.NEW);
        assertEquals(BedState.NEW, bed.getState());
        
        bed.setState(BedState.NEEDS_MAINTENANCE);
        assertEquals(BedState.NEEDS_MAINTENANCE, bed.getState());
        
        bed.setState(BedState.OUT_OF_ORDER);
        assertEquals(BedState.OUT_OF_ORDER, bed.getState());
    }
    
    @Test
    public void shouldWorkWithOtherBedProperties() {
        bed.setId(1);
        bed.setUuid("test-uuid");
        bed.setBedNumber("BED-001");
        bed.setStatus("AVAILABLE");
        bed.setBedType(bedType);
        bed.setState(BedState.NEW);
        
        assertEquals(Integer.valueOf(1), bed.getId());
        assertEquals("test-uuid", bed.getUuid());
        assertEquals("BED-001", bed.getBedNumber());
        assertEquals("AVAILABLE", bed.getStatus());
        assertEquals(bedType, bed.getBedType());
        assertEquals(BedState.NEW, bed.getState());
    }
}
