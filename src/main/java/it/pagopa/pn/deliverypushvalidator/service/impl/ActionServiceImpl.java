package it.pagopa.pn.deliverypushvalidator.service.impl;


import it.pagopa.pn.deliverypushvalidator.middleware.externalclient.pnclient.actionmanager.ActionManagerClient;
import it.pagopa.pn.deliverypushvalidator.middleware.queue.producer.abstractions.actionspool.Action;
import it.pagopa.pn.deliverypushvalidator.service.ActionService;
import it.pagopa.pn.deliverypushvalidator.service.mapper.ActionManagerMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Slf4j
@AllArgsConstructor
@Service
public class ActionServiceImpl implements ActionService
 {
    private final ActionManagerClient actionManagerClient;
    private final ActionManagerMapper actionManagerMapper;

    @Override
    public boolean addOnlyActionIfAbsent(Action action) {
        log.info("Starting to add action with ID: {}", action.getActionId());
        final String timeSlot = computeTimeSlot( action.getNotBefore() );
        action = action.toBuilder()
                .timeslot( timeSlot)
                .build();
        return actionManagerClient.addOnlyActionIfAbsent(actionManagerMapper.fromActionInternalToActionDto(action));
    }

     private String computeTimeSlot(Instant instant) {
         OffsetDateTime nowUtc = instant.atOffset(ZoneOffset.UTC);
         return String.format("%04d-%02d-%02dT%02d:%02d",
                 nowUtc.getYear(),
                 nowUtc.getMonthValue(),
                 nowUtc.getDayOfMonth(),
                 nowUtc.getHour(),
                 nowUtc.getMinute());
     }

}

