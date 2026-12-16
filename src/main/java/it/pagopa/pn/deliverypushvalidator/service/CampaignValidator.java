package it.pagopa.pn.deliverypushvalidator.service;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignInt;
import it.pagopa.pn.deliverypushvalidator.dto.ext.delivery.notification.NotificationInt;

public interface CampaignValidator {

    CampaignInt validateAndGetCampaign(NotificationInt notification);
}
