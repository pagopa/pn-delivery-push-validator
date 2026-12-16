package it.pagopa.pn.deliverypushvalidator.middleware.externalclient.pnclient.campaign;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignInt;

import java.util.UUID;

public interface CampaignClient {
    //TODO referenziare la commons quando il microservizio è disponibile nell'enum
    String CLIENT_NAME = "PN_CAMPAIGN";
    String INITIALIZE_CAMPAIGN = "INITIALIZE CAMPAIGN";

    CampaignInt getCampaign(String campaignId, UUID senderId, Boolean strongly);
}
