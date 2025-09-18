package org.openmrs.module.bedmanagement.atomfeed;

import org.apache.commons.lang.StringUtils;
import org.ict4h.atomfeed.server.repository.AllEventRecordsQueue;
import org.ict4h.atomfeed.server.repository.jdbc.AllEventRecordsQueueJdbcImpl;
import org.ict4h.atomfeed.server.service.Event;
import org.ict4h.atomfeed.server.service.EventService;
import org.ict4h.atomfeed.server.service.EventServiceImpl;
import org.ict4h.atomfeed.transaction.AFTransactionWorkWithoutResult;
import org.openmrs.api.context.Context;
import org.openmrs.module.atomfeed.transaction.support.AtomFeedSpringTransactionManager;
import org.openmrs.module.bedmanagement.entity.Bed;
import org.springframework.aop.AfterReturningAdvice;
import org.springframework.transaction.PlatformTransactionManager;

import java.lang.reflect.Method;
import java.net.URI;
import java.util.UUID;

public class BedAdvice implements AfterReturningAdvice {
    
    private static final String BED_EVENT_RECORD_GLOBAL_PROPERTY = "atomfeed.publish.eventsForBedChange";
    
    private static final String BED_EVENT_URL_PATTERN_GLOBAL_PROPERTY = "atomfeed.event.urlPatternForBed";
    
    private static final String DEFAULT_BED_EVENT_URL_PATTERN = "/openmrs/ws/rest/v1/bed/{uuid}?v=custom:(uuid,bedNumber,status,state,bedType)";
    
    private static final String CATEGORY = "bed";
    
    private static final String TITLE = "Bed";
    
    private static final String SAVE_METHOD = "saveBed";
    
    private static final int BED_OBJECT_INDEX = 0;
    
    private static final int FIRST_TRANSACTION_MANAGER_INDEX = 0;
    
    private static final String UUID_PATTERN_TO_REPLACE = "{uuid}";
    
    private AtomFeedSpringTransactionManager atomFeedSpringTransactionManager;
    
    private EventService eventService;
    
    public BedAdvice() {
        atomFeedSpringTransactionManager = new AtomFeedSpringTransactionManager(getSpringPlatformTransactionManager());
        AllEventRecordsQueue allEventRecordsQueue = new AllEventRecordsQueueJdbcImpl(atomFeedSpringTransactionManager);
        eventService = new EventServiceImpl(allEventRecordsQueue);
    }
    
    @Override
    public void afterReturning(Object returnValue, Method method, Object[] parameters, Object target) {
        if (!shouldRaiseBedEvent()) {
            return;
        }
        String execMethodName = method.getName();
        if (!SAVE_METHOD.equals(execMethodName)) {
            return;
        }
        raiseBedEvent(returnValue);
    }
    
    private void raiseBedEvent(Object returnValue) {
        Bed returnValueToRecord = (Bed) returnValue;
        Event bedEvent = getBedEvent(returnValueToRecord);
        recordEvent(bedEvent);
    }
    
    private Object recordEvent(final Event bedEvent) {
        return atomFeedSpringTransactionManager.executeWithTransaction(new AFTransactionWorkWithoutResult() {
            
            @Override
            protected void doInTransaction() {
                eventService.notify(bedEvent);
            }
            
            @Override
            public PropagationDefinition getTxPropagationDefinition() {
                return PropagationDefinition.PROPAGATION_REQUIRED;
            }
        });
    }
    
    private boolean shouldRaiseBedEvent() {
        String raiseEvent = Context.getAdministrationService().getGlobalProperty(BED_EVENT_RECORD_GLOBAL_PROPERTY);
        return StringUtils.isEmpty(raiseEvent) || Boolean.valueOf(raiseEvent);
    }
    
    private Event getBedEvent(final Bed bed) {
        String contents = getUrlPattern().replace(UUID_PATTERN_TO_REPLACE, bed.getUuid());
        return new Event(UUID.randomUUID().toString(), TITLE, null, (URI) null, contents, CATEGORY);
    }
    
    private String getUrlPattern() {
        return Context.getAdministrationService().getGlobalProperty(BED_EVENT_URL_PATTERN_GLOBAL_PROPERTY,
            DEFAULT_BED_EVENT_URL_PATTERN);
    }
    
    private PlatformTransactionManager getSpringPlatformTransactionManager() {
        return Context.getRegisteredComponents(PlatformTransactionManager.class).get(FIRST_TRANSACTION_MANAGER_INDEX);
    }
}
