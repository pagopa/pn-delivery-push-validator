package it.pagopa.pn.deliverypushvalidator.service.impl;

import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.actionmanager.model.NewAction;
import it.pagopa.pn.deliverypushvalidator.middleware.externalclient.pnclient.actionmanager.ActionManagerClient;
import it.pagopa.pn.deliverypushvalidator.middleware.queue.producer.abstractions.actionspool.Action;
import it.pagopa.pn.deliverypushvalidator.service.mapper.ActionManagerMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActionServiceImplTest {
    @Mock
    private ActionManagerClient actionManagerClient;
    @Mock
    private ActionManagerMapper actionManagerMapper;

    private ActionServiceImpl actionServiceRest;

    @BeforeEach
    void setUp() {
        actionManagerClient = mock(ActionManagerClient.class);
        actionManagerMapper = mock(ActionManagerMapper.class);
        actionServiceRest = new ActionServiceImpl(actionManagerClient, actionManagerMapper);
    }

    @Test
    void addOnlyActionIfAbsent_shouldCallClient() {
        Action action = Action.builder()
            .iun("testIun")
            .actionId("testActionId")
            .notBefore(Instant.parse("2022-08-30T16:04:13.913859900Z"))
            .build();
        NewAction actionDto = mock(NewAction.class);

        when(actionManagerMapper.fromActionInternalToActionDto(any())).thenReturn(actionDto);
        when(actionManagerClient.addOnlyActionIfAbsent(actionDto)).thenReturn(true);

        assertTrue(actionServiceRest.addOnlyActionIfAbsent(action));
        ArgumentCaptor<Action> argCapture = ArgumentCaptor.forClass(Action.class);
        verify(actionManagerMapper, times(1)).fromActionInternalToActionDto(argCapture.capture());
        Assertions.assertNotNull(argCapture);
        Action capturedAction = argCapture.getValue();
        Assertions.assertEquals("testIun", capturedAction.getIun());
        Assertions.assertEquals("testActionId", capturedAction.getActionId());
        Assertions.assertEquals("2022-08-30T16:04", capturedAction.getTimeslot());

        verify(actionManagerClient, times(1)).addOnlyActionIfAbsent(actionDto);

    }
}
