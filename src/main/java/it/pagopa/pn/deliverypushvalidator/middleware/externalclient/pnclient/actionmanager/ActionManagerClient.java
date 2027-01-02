package it.pagopa.pn.deliverypushvalidator.middleware.externalclient.pnclient.actionmanager;

import it.pagopa.pn.commons.log.PnLogger;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.actionmanager.model.NewAction;

public interface ActionManagerClient {
    String CLIENT_NAME = PnLogger.EXTERNAL_SERVICES.PN_ACTION_MANAGER;
    String ADD_ONLY_ACTION_IF_ABSENT_PROCESS_NAME = "ADD ONLY ACTION IF ABSENT";

    /**
     * Calls the action-manager API to add an action. If the action already existed, it returns true; otherwise, it returns false.
     */
    boolean addOnlyActionIfAbsent(NewAction action);
}
