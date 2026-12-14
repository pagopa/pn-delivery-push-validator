package it.pagopa.pn.deliverypushvalidator.service.mapper;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.Channel;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.DesiredFeedback;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignInt;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.WorkflowEntity;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.Campaign;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.Workflow;

import java.time.Duration;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;

public final class CampaignMapper {

    private CampaignMapper() {
    }

    public static CampaignInt toInternalCampaign(Campaign campaignEntity) {
        if (campaignEntity == null) {
            return null;
        }

        return CampaignInt.builder()
                .campaignId(campaignEntity.getCampaignId())
                .senderId(campaignEntity.getSenderId().toString())
                .title(campaignEntity.getTitle())
                .startDate(campaignEntity.getStartDate())
                .endDate(campaignEntity.getEndDate())
                .status(campaignEntity.getStatus() == null ? null : it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignStatus.valueOf(campaignEntity.getStatus().name()))
                .serviceId(campaignEntity.getServiceId())
                .taxonomyCode(campaignEntity.getTaxonomyCode())
                .workflow(campaignEntity.getWorkflow() == null
                        ? Collections.emptyList()
                        : campaignEntity.getWorkflow().stream()
                        .filter(Objects::nonNull)
                        .map(CampaignMapper::toInternalWorkflowEntity)
                        .toList())
                .build();
    }

    private static WorkflowEntity toInternalWorkflowEntity(Workflow workflowEntity) {
        return WorkflowEntity.builder()
                .channel(workflowEntity.getChannel() == null ? null : Channel.valueOf(workflowEntity.getChannel().name()))
                .recipientType(workflowEntity.getRecipientType() == null
                        ? Collections.emptySet()
                        : workflowEntity.getRecipientType().stream()
                        .filter(Objects::nonNull)
                        .map(type -> it.pagopa.pn.deliverypushvalidator.dto.ext.datavault.RecipientTypeInt.valueOf(type.name()))
                        .collect(Collectors.toSet()))
                .timeout(Duration.parse(workflowEntity.getTimeout()))
                .desiredFeedback(workflowEntity.getDesiredFeedback() == null
                        ? Collections.emptySet()
                        : workflowEntity.getDesiredFeedback().stream()
                        .filter(Objects::nonNull)
                        .map(df -> DesiredFeedback.valueOf(df.name()))
                        .collect(Collectors.toSet()))
                .includeAttachment(workflowEntity.getIncludeAttachment())
                .build();
    }
}
