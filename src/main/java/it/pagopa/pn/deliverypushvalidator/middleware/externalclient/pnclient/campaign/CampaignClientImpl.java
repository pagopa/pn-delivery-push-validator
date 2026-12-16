package it.pagopa.pn.deliverypushvalidator.middleware.externalclient.pnclient.campaign;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignInt;
import it.pagopa.pn.deliverypushvalidator.exception.PnCampaignNotFoundException;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.api.CampaignsApi;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.GetCampaign200Response;
import it.pagopa.pn.deliverypushvalidator.service.mapper.CampaignMapper;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import java.util.UUID;

@Component
@CustomLog
@RequiredArgsConstructor
public class CampaignClientImpl implements CampaignClient {
    private final CampaignsApi campaignsApi;

    @Override
    public CampaignInt getCampaign(String campaignId, UUID senderId, Boolean strongly) {
        log.logInvokingExternalService(CLIENT_NAME, INITIALIZE_CAMPAIGN);
        try {
            GetCampaign200Response campaign = campaignsApi.getCampaign(campaignId, senderId, strongly);
            return CampaignMapper.toInternalCampaign(campaign);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 404) {
                log.error("Campaign with campaignId={} and senderId={} not found", campaignId, senderId);
                throw new PnCampaignNotFoundException(
                        String.format("Campaign with campaignId=%s and senderId=%s not found", campaignId, senderId),
                        String.format("Campaign with campaignId=%s and senderId=%s not found", campaignId, senderId)
                );
            }
            throw e;
        }
    }
}
