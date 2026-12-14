package it.pagopa.pn.deliverypushvalidator.service.impl;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignInt;
import it.pagopa.pn.deliverypushvalidator.middleware.externalclient.pnclient.campaign.CampaignClient;
import it.pagopa.pn.deliverypushvalidator.service.CampaignService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class CampaignServiceImpl implements CampaignService {

    private final CampaignClient campaignClient;

    @Override
    public CampaignInt getCampaignByCampaignIdAndSenderId(String campaignId, String senderId) {
        log.debug("Start getCampaignByCampaignIdAndSenderId for campaignId={} and senderId={}", campaignId, senderId);
        return campaignClient.getCampaign(campaignId, UUID.fromString(senderId), false);
    }
}
