package it.pagopa.pn.deliverypushvalidator.service.impl;

import it.pagopa.pn.deliverypushvalidator.action.details.DocumentCreationResponseActionDetails;
import it.pagopa.pn.deliverypushvalidator.action.utils.TimelineUtils;
import it.pagopa.pn.deliverypushvalidator.dto.documentcreation.DocumentCreationTypeInt;
import it.pagopa.pn.deliverypushvalidator.dto.ext.delivery.notification.CommunicationType;
import it.pagopa.pn.deliverypushvalidator.middleware.queue.producer.abstractions.actionspool.Action;
import it.pagopa.pn.deliverypushvalidator.middleware.queue.producer.abstractions.actionspool.ActionDetails;
import it.pagopa.pn.deliverypushvalidator.middleware.queue.producer.abstractions.actionspool.ActionType;
import it.pagopa.pn.deliverypushvalidator.service.ActionService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(SpringExtension.class)
class SchedulerServiceImplTest {

    private ActionService actionService;

    @Mock
    private TimelineUtils timelineUtils;

    
    private SchedulerServiceImpl schedulerService;
    
    @BeforeEach
    void setup() {
        actionService = Mockito.mock(ActionService.class);

        schedulerService = new SchedulerServiceImpl(actionService, timelineUtils);
    }

    @Test
    void scheduleEvent_withCommunicationType_shouldAddAction() {
        String iun = "IUN01";
        Instant dateToSchedule = Instant.parse("2022-08-30T16:04:13.913859900Z");
        ActionType actionType = ActionType.POST_ACCEPTED_PROCESSING_COMPLETED;
        CommunicationType communicationType = CommunicationType.LEGAL;

        Mockito.when(actionService.addOnlyActionIfAbsent(any(Action.class))).thenReturn(true);

        Mockito.when(timelineUtils.checkIsNotificationCancellationRequested(iun)).thenReturn(false);

        Assertions.assertTrue(schedulerService.scheduleEvent(iun, dateToSchedule, actionType, communicationType));

        Mockito.verify(actionService).addOnlyActionIfAbsent(any(Action.class));
    }

    @Test
    void scheduleEvent_withActionDetails_shouldAddAction() {
        String iun = "IUN01";
        Instant dateToSchedule = Instant.parse("2022-08-30T16:04:13.913859900Z");
        ActionType actionType = ActionType.POST_ACCEPTED_PROCESSING_COMPLETED;
        ActionDetails actionDetails = Mockito.mock(ActionDetails.class);
        CommunicationType communicationType = CommunicationType.INFORMAL;

        Mockito.when(timelineUtils.checkIsNotificationCancellationRequested(iun)).thenReturn(false);

        Mockito.when(actionService.addOnlyActionIfAbsent(any(Action.class))).thenReturn(true);

        Assertions.assertTrue(schedulerService.scheduleEvent(iun, dateToSchedule, actionType, actionDetails, communicationType));

        Mockito.verify(actionService).addOnlyActionIfAbsent(any(Action.class));
    }

    @Test
    void scheduleEvent_whenNotificationCancelled_shouldNotAddAction() {
        String iun = "IUN01";
        Instant dateToSchedule = Instant.parse("2022-08-30T16:04:13.913859900Z");
        ActionType actionType = ActionType.POST_ACCEPTED_PROCESSING_COMPLETED;
        CommunicationType communicationType = CommunicationType.LEGAL;

        Mockito.when(timelineUtils.checkIsNotificationCancellationRequested(iun)).thenReturn(true);

        Assertions.assertFalse(schedulerService.scheduleEvent(iun, dateToSchedule, actionType, communicationType));

        Mockito.verify(actionService, Mockito.never()).addOnlyActionIfAbsent(any(Action.class));
    }

    @Test
    void scheduleEvent_whenNotificationCancelledButActionIsForCancellation_shouldAddAction() {
        String iun = "IUN01";
        Instant dateToSchedule = Instant.parse("2022-08-30T16:04:13.913859900Z");
        ActionType actionType = ActionType.POST_ACCEPTED_PROCESSING_COMPLETED;
        DocumentCreationResponseActionDetails actionDetails = Mockito.mock(DocumentCreationResponseActionDetails.class);
        Mockito.when(actionDetails.getDocumentCreationType()).thenReturn(DocumentCreationTypeInt.NOTIFICATION_CANCELLED.getValue());

        Mockito.when(timelineUtils.checkIsNotificationCancellationRequested(iun)).thenReturn(true);

        Mockito.when(actionService.addOnlyActionIfAbsent(any(Action.class))).thenReturn(true);

        Assertions.assertTrue(schedulerService.scheduleEvent(iun, null, dateToSchedule, actionType, null, actionDetails, null));

        Mockito.verify(actionService).addOnlyActionIfAbsent(any(Action.class));
    }

    @Test
    void scheduleEvent_fullSignature_shouldBuildActionWithCorrectFields() {
        String iun = "IUN01";
        Integer recIndex = 3;
        Instant dateToSchedule = Instant.parse("2022-08-30T16:04:13.913859900Z");
        ActionType actionType = ActionType.POST_ACCEPTED_PROCESSING_COMPLETED;
        String timelineEventId = "timeline_01";
        CommunicationType communicationType = CommunicationType.LEGAL;

        Mockito.when(timelineUtils.checkIsNotificationCancellationRequested(iun)).thenReturn(false);

        Mockito.when(actionService.addOnlyActionIfAbsent(any(Action.class))).thenReturn(true);

        Assertions.assertTrue(schedulerService.scheduleEvent(iun, recIndex, dateToSchedule, actionType, timelineEventId, null, communicationType));

        Mockito.verify(actionService).addOnlyActionIfAbsent(Mockito.argThat(action ->
                iun.equals(action.getIun()) &&
                        recIndex.equals(action.getRecipientIndex()) &&
                        dateToSchedule.equals(action.getNotBefore()) &&
                        actionType.equals(action.getType()) &&
                        timelineEventId.equals(action.getTimelineId()) &&
                        communicationType.equals(action.getCommunicationType()) &&
                        action.getActionId() != null
        ));
    }


}