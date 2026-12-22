package it.pagopa.pn.deliverypushvalidator.middleware.externalclient.pnclient.campaign;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignInt;
import it.pagopa.pn.deliverypushvalidator.exception.PnCampaignNotFoundException;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.api.CampaignsApi;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.GetCampaign200Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CampaignClientImplTest {

    private static final String CAMPAIGN_ID = "campaign-id";
    private static final UUID SENDER_ID = UUID.randomUUID();

    @Mock
    private CampaignsApi campaignsApi;

    @InjectMocks
    private CampaignClientImpl client;

    @Test
    void getCampaignReturnsMappedCampaign() {
        GetCampaign200Response campaign = new GetCampaign200Response()
                .campaignId(CAMPAIGN_ID)
                .senderId(SENDER_ID)
                .title("title")
                .serviceId("service")
                .startDate(Instant.parse("2026-01-01T00:00:00Z"))
                .endDate(Instant.parse("2026-12-31T23:59:59Z"));
        when(campaignsApi.getCampaign(CAMPAIGN_ID, SENDER_ID, true)).thenReturn(campaign);

        CampaignInt result = client.getCampaign(CAMPAIGN_ID, SENDER_ID, true);

        assertEquals(CAMPAIGN_ID, result.getCampaignId());
        assertEquals(SENDER_ID.toString(), result.getSenderId());
        assertEquals("title", result.getTitle());
        assertEquals("service", result.getServiceId());
        assertNull(result.getStatus());
        verify(campaignsApi).getCampaign(CAMPAIGN_ID, SENDER_ID, true);
    }

    @Test
    void getCampaignThrowsNotFoundWhenApiFails() {
        when(campaignsApi.getCampaign(CAMPAIGN_ID, SENDER_ID, false))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        PnCampaignNotFoundException exception = assertThrows(PnCampaignNotFoundException.class,
                () -> client.getCampaign(CAMPAIGN_ID, SENDER_ID, false));

        assertEquals(String.format("Campaign with campaignId=%s and senderId=%s not found", CAMPAIGN_ID, SENDER_ID),
                exception.getMessage());
    }
}
