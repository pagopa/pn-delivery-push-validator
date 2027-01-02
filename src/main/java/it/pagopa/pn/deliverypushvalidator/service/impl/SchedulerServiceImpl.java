package it.pagopa.pn.deliverypushvalidator.service.impl;


import it.pagopa.pn.deliverypushvalidator.action.details.DocumentCreationResponseActionDetails;
import it.pagopa.pn.deliverypushvalidator.action.utils.TimelineUtils;
import it.pagopa.pn.deliverypushvalidator.dto.documentcreation.DocumentCreationTypeInt;
import it.pagopa.pn.deliverypushvalidator.dto.ext.delivery.notification.CommunicationType;
import it.pagopa.pn.deliverypushvalidator.middleware.queue.producer.abstractions.actionspool.Action;
import it.pagopa.pn.deliverypushvalidator.middleware.queue.producer.abstractions.actionspool.ActionDetails;
import it.pagopa.pn.deliverypushvalidator.middleware.queue.producer.abstractions.actionspool.ActionType;
import it.pagopa.pn.deliverypushvalidator.service.ActionService;
import it.pagopa.pn.deliverypushvalidator.service.SchedulerService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@AllArgsConstructor
@Slf4j
public class SchedulerServiceImpl implements SchedulerService {
    private final ActionService actionService;
    private final TimelineUtils timelineUtils;

    @Override
    public boolean scheduleEvent(String iun, Instant dateToSchedule, ActionType actionType, CommunicationType communicationType) {
        return this.scheduleEvent(iun, null, dateToSchedule, actionType, null, null, communicationType);
    }

    @Override
    public boolean scheduleEvent(String iun, Instant dateToSchedule, ActionType actionType, ActionDetails actionDetails, CommunicationType communicationType) {
        return this.scheduleEvent(iun, null, dateToSchedule, actionType, null, actionDetails, communicationType);
    }

    @Override
    public boolean scheduleEvent(
            String iun,
            Integer recIndex,
            Instant dateToSchedule,
            ActionType actionType,
            String timelineEventId,
            ActionDetails actionDetails,
            CommunicationType communicationType
    ) {
        log.info("Schedule {} in schedulingDate={} - iun={}", actionType, dateToSchedule, iun);

        if (!timelineUtils.checkIsNotificationCancellationRequested(iun) || checkIsDocumentForNotificationCancelled(actionDetails)) {
            Action action = Action.builder()
                    .iun(iun)
                    .recipientIndex(recIndex)
                    .notBefore(dateToSchedule)
                    .type(actionType)
                    .timelineId(timelineEventId)
                    .details(actionDetails)
                    .communicationType(communicationType)
                    .build();

            action = action.toBuilder()
                    .actionId(action.getType().buildActionId(action))
                    .build();

            log.debug("ScheduleEvent iun={} recIndex={} dateToSchedule={} actionType={} timelineEventId={} actionId={}", iun, recIndex, dateToSchedule, actionType, timelineEventId, action.getActionId());
            return actionService.addOnlyActionIfAbsent(action);
        } else {
            log.info("Notification is cancelled, the action {} will not be scheduled - iun={}", actionType, iun);
        }

        return false;
    }

    private boolean checkIsDocumentForNotificationCancelled(ActionDetails actionDetails) {
        DocumentCreationResponseActionDetails documentCreationDetails = getDocumentCreationResponseActionDetails(actionDetails);
        return documentCreationDetails != null && DocumentCreationTypeInt.NOTIFICATION_CANCELLED.getValue().equals(documentCreationDetails.getDocumentCreationType());
    }

    private DocumentCreationResponseActionDetails getDocumentCreationResponseActionDetails(ActionDetails actionDetails) {
        DocumentCreationResponseActionDetails documentCreationDetails = null;

        if(actionDetails instanceof DocumentCreationResponseActionDetails)
            documentCreationDetails = (DocumentCreationResponseActionDetails) actionDetails;
        return documentCreationDetails;
    }
    
}
