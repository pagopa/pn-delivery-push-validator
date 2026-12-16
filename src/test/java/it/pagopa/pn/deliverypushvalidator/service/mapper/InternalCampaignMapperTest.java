package it.pagopa.pn.deliverypushvalidator.service.mapper;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.Channel;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignInt;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.Campaign;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.CampaignStatus;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.ChannelType;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.DesiredFeedbackType;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.RecipientType;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.Workflow;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.WorkflowStep;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class InternalCampaignMapperTest {

    @Test
    void shouldMapCampaignToInternalCampaign() {
        UUID senderId = UUID.randomUUID();
        Campaign campaign = new Campaign()
                .campaignId("camp-1")
                .senderId(senderId)
                .title("Title")
                .startDate(Instant.parse("2026-01-01T00:00:00Z"))
                .endDate(Instant.parse("2026-12-31T23:59:59Z"))
                .status(CampaignStatus.IN_PROGRESS)
                .serviceId("service-1")
                .taxonomyCode("taxonomy")
                .workflow(new Workflow().addStepsItem(new WorkflowStep()
                        .channel(ChannelType.IO)
                        .recipientType(Set.of(RecipientType.PF))
                        .timeout("PT1H")
                        .desiredFeedback(Set.of(DesiredFeedbackType.READ))
                        .sensitiveContent(Boolean.TRUE)));

        CampaignInt internalCampaign = CampaignMapper.toInternalCampaign(campaign);

        assertNotNull(internalCampaign);
        assertEquals("camp-1", internalCampaign.getCampaignId());
        assertEquals(senderId.toString(), internalCampaign.getSenderId());
        assertEquals("Title", internalCampaign.getTitle());
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), internalCampaign.getStartDate());
        assertEquals(Instant.parse("2026-12-31T23:59:59Z"), internalCampaign.getEndDate());
        assertEquals(it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignStatus.IN_PROGRESS, internalCampaign.getStatus());
        assertEquals("service-1", internalCampaign.getServiceId());
        assertEquals("taxonomy", internalCampaign.getTaxonomyCode());

        assertEquals(1, internalCampaign.getWorkflow().getSteps().size());
        assertEquals(Duration.ofHours(1), internalCampaign.getWorkflow().getSteps().getFirst().getTimeout());
        assertEquals(Set.of(it.pagopa.pn.deliverypushvalidator.dto.ext.datavault.RecipientTypeInt.PF), internalCampaign.getWorkflow().getSteps().getFirst().getRecipientType());
        assertEquals(Set.of(it.pagopa.pn.deliverypushvalidator.dto.campaign.DesiredFeedback.READ), internalCampaign.getWorkflow().getSteps().getFirst().getDesiredFeedback());
        assertEquals(Boolean.TRUE, internalCampaign.getWorkflow().getSteps().getFirst().getSensitiveContent());
        assertEquals(Channel.IO, internalCampaign.getWorkflow().getSteps().getFirst().getChannel());
    }

    @Test
    void shouldReturnNullWhenCampaignIsNull() {
        assertNull(CampaignMapper.toInternalCampaign((Campaign) null));
    }

    @Test
    void shouldMapNullWorkflowAndStatus() {
        Campaign campaign = new Campaign().campaignId("camp-2").senderId(UUID.randomUUID());
        campaign.setWorkflow(null);

        CampaignInt internalCampaign = CampaignMapper.toInternalCampaign(campaign);

        assertNull(internalCampaign.getStatus());
        assertNull(internalCampaign.getWorkflow());
    }
}
