package it.pagopa.pn.deliverypushvalidator.service;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignInt;

public interface CampaignService {

    CampaignInt getCampaignByCampaignIdAndSenderId(String campaignId, String senderId );
}
