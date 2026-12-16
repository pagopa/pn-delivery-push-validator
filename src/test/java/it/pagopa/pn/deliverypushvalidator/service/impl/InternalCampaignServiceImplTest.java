package it.pagopa.pn.deliverypushvalidator.service.impl;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignInt;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignStatus;
import it.pagopa.pn.deliverypushvalidator.exception.PnCampaignNotFoundException;
import it.pagopa.pn.deliverypushvalidator.middleware.externalclient.pnclient.campaign.CampaignClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InternalCampaignServiceImplTest {

    private static final String CAMPAIGN_ID = "campaign-id";
    private static final UUID SENDER_ID = UUID.randomUUID();

    @Mock
    private CampaignClient campaignClient;

    @InjectMocks
    private CampaignServiceImpl campaignService;

    @Test
    void getCampaignByCampaignIdAndSenderIdReturnsCampaignFromClient() {
        CampaignInt campaign = CampaignInt.builder()
                .campaignId(CAMPAIGN_ID)
                .senderId(SENDER_ID.toString())
                .status(CampaignStatus.IN_PROGRESS)
                .build();
        when(campaignClient.getCampaign(CAMPAIGN_ID, SENDER_ID, false)).thenReturn(campaign);

        CampaignInt result = campaignService.getCampaignByCampaignIdAndSenderId(CAMPAIGN_ID, SENDER_ID.toString());

        assertEquals(campaign, result);
        verify(campaignClient).getCampaign(CAMPAIGN_ID, SENDER_ID, false);
    }

    @Test
    void getCampaignByCampaignIdAndSenderIdPropagatesNotFoundException() {
        when(campaignClient.getCampaign(CAMPAIGN_ID, SENDER_ID, false))
                .thenThrow(new PnCampaignNotFoundException("not found", "not found"));

        String senderId = SENDER_ID.toString();
        assertThrows(PnCampaignNotFoundException.class,
                () -> campaignService.getCampaignByCampaignIdAndSenderId(CAMPAIGN_ID, senderId));
    }
}
