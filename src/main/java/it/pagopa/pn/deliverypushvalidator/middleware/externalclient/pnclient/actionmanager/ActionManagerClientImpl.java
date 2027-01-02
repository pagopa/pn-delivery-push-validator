package it.pagopa.pn.deliverypushvalidator.middleware.externalclient.pnclient.actionmanager;

import it.pagopa.pn.commons.exceptions.PnHttpResponseException;

import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.actionmanager.api.ActionApi;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.actionmanager.model.NewAction;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;


import static it.pagopa.pn.deliverypushvalidator.exception.PnDeliveryPushValidatorExceptionCodes.ERROR_CODE_DELIVERYPUSH_ACTION_CONFLICT;


@RequiredArgsConstructor
@CustomLog
@Component
public class ActionManagerClientImpl implements ActionManagerClient {
    private final ActionApi actionManagerApi;

    @Override
    public boolean addOnlyActionIfAbsent(NewAction action) {
        log.logInvokingAsyncExternalService(CLIENT_NAME, ADD_ONLY_ACTION_IF_ABSENT_PROCESS_NAME, action.getActionId());
        try {
            actionManagerApi.insertAction(action);
        } catch (PnHttpResponseException pnHttpResponseException) {
            if (pnHttpResponseException.getStatusCode() == HttpStatus.CONFLICT.value()
                    && pnHttpResponseException.getProblem().getErrors().getFirst().getCode().equals(ERROR_CODE_DELIVERYPUSH_ACTION_CONFLICT)) {
                log.warn("Exception code ConditionalCheckFailed is expected for retry, letting flow continue actionId={}", action.getActionId());
                return true;
            }
            else {
                throw pnHttpResponseException;
            }
        }
        return false;
    }
}
