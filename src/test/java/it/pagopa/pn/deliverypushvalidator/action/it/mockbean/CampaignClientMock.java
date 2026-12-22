package it.pagopa.pn.deliverypushvalidator.action.it.mockbean;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.*;
import it.pagopa.pn.deliverypushvalidator.dto.ext.datavault.RecipientTypeInt;
import it.pagopa.pn.deliverypushvalidator.exception.PnCampaignNotFoundException;
import it.pagopa.pn.deliverypushvalidator.middleware.externalclient.pnclient.campaign.CampaignClient;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static it.pagopa.pn.deliverypushvalidator.action.it.mockbean.AbstractCachedSsmParameterConsumerMock.*;

public class CampaignClientMock implements CampaignClient {

    @Override
    public CampaignInt getCampaign(String campaignId, UUID senderId, Boolean strongly) {
        if (DEFAULT_CAMPAIGN_SENDER_ID.equals(String.valueOf(senderId))) {
            if (CAMPAIGN_ID_DIGITAL_WORKFLOW.equals(campaignId)) {
                return build(campaignId, CampaignStatus.IN_PROGRESS,
                        workflow(Channel.IO, RecipientTypeInt.PF), workflow(Channel.PEC, RecipientTypeInt.PG));
            }
            if (CAMPAIGN_ID_ANALOG_WORKFLOW.equals(campaignId)) {
                return build(campaignId, CampaignStatus.IN_PROGRESS, workflow(Channel.ANALOG, RecipientTypeInt.PF, RecipientTypeInt.PG));
            }
            if (CAMPAIGN_ID_CLOSED.equals(campaignId)) {
                return build(campaignId, CampaignStatus.CONCLUDED, workflow(Channel.IO, RecipientTypeInt.PF));
            }
        }
        String message = String.format("Campaign with campaignId=%s and senderId=%s not found", campaignId, senderId);
        throw new PnCampaignNotFoundException(message, message);
    }

    private CampaignInt build(String campaignId, CampaignStatus status, WorkflowEntity... workflow) {
        return CampaignInt.builder()
                .campaignId(campaignId)
                .senderId(DEFAULT_CAMPAIGN_SENDER_ID)
                .title("campaign for test")
                .startDate(Instant.parse("2026-02-01T00:00:00Z"))
                .endDate(Instant.parse("2027-12-31T23:59:59Z"))
                .status(status)
                .serviceId("service789")
                .taxonomyCode("taxonomy")
                .workflow(WorkflowInt.builder().steps(List.of(workflow)).build())
                .build();
    }

    private WorkflowEntity workflow(Channel channel, RecipientTypeInt... recipientTypes) {
        return WorkflowEntity.builder()
                .channel(channel)
                .recipientType(Set.of(recipientTypes))
                .timeout(Duration.ofHours(2))
                .desiredFeedback(Set.of(channel == Channel.ANALOG ? DesiredFeedback.RECEIVED : DesiredFeedback.READ))
                .sensitiveContent(Boolean.FALSE)
                .build();
    }
}
