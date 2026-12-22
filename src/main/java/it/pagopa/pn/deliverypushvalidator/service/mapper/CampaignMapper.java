package it.pagopa.pn.deliverypushvalidator.service.mapper;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.*;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.Campaign;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.Contact;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.DigitalAddressSearchConfigurationResponse;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.GetCampaign200Response;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.PhysicalAddressSearchConfigurationResponse;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.Workflow;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.WorkflowStep;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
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
                .senderId(campaignEntity.getSenderId() == null ? null : campaignEntity.getSenderId().toString())
                .title(campaignEntity.getTitle())
                .descriptionScope(campaignEntity.getDescriptionScope())
                .startDate(campaignEntity.getStartDate())
                .endDate(campaignEntity.getEndDate())
                .status(campaignEntity.getStatus() == null ? null : CampaignStatus.valueOf(campaignEntity.getStatus().name()))
                .serviceId(campaignEntity.getServiceId())
                .taxonomyCode(campaignEntity.getTaxonomyCode())
                .workflow(toInternalWorkflow(campaignEntity.getWorkflow()))
                .senderContacts(campaignEntity.getSenderContacts() == null
                        ? Collections.emptyList()
                        : campaignEntity.getSenderContacts().stream()
                        .filter(Objects::nonNull)
                        .map(CampaignMapper::toInternalContact)
                        .toList())
                .createdAt(campaignEntity.getCreatedAt())
                .physicalAddressSearchConfiguration(toInternalPhysicalAddressSearchConfiguration(campaignEntity.getPhysicalAddressSearchConfiguration()))
                .build();
    }

    public static CampaignInt toInternalCampaign(GetCampaign200Response response) {
        if (response == null) {
            return null;
        }

        Campaign campaign = new Campaign()
                .senderId(response.getSenderId())
                .campaignId(response.getCampaignId())
                .title(response.getTitle())
                .descriptionScope(response.getDescriptionScope())
                .startDate(response.getStartDate())
                .endDate(response.getEndDate())
                .status(response.getStatus())
                .serviceId(response.getServiceId())
                .taxonomyCode(response.getTaxonomyCode())
                .workflow(response.getWorkflow())
                .senderContacts(response.getSenderContacts())
                .createdAt(response.getCreatedAt())
                .physicalAddressSearchConfiguration(response.getPhysicalAddressSearchConfiguration());

        return toInternalCampaign(campaign).toBuilder()
                .digitalAddressSearchConfiguration(toInternalDigitalAddressSearchConfiguration(response.getDigitalAddressSearchConfiguration()))
                .build();
    }

    private static DigitalAddressSearchConfigurationInt toInternalDigitalAddressSearchConfiguration(DigitalAddressSearchConfigurationResponse config) {
        if (config == null) {
            return null;
        }
        return DigitalAddressSearchConfigurationInt.builder()
                .pec(toInternalDigitalSources(config.getPec()))
                .sms(toInternalDigitalSources(config.getSms()))
                .email(toInternalDigitalSources(config.getEmail()))
                .sercqEnabled(config.getSercqEnabled())
                .source(config.getSource())
                .build();
    }

    private static List<DigitalAddressSource> toInternalDigitalSources(List<it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.model.DigitalAddressSource> sources) {
        return sources == null
                ? Collections.emptyList()
                : sources.stream()
                .filter(Objects::nonNull)
                .map(source -> DigitalAddressSource.valueOf(source.name()))
                .toList();
    }

    private static WorkflowInt toInternalWorkflow(Workflow workflow) {
        if (workflow == null) {
            return null;
        }
        return WorkflowInt.builder()
                .workflowId(workflow.getWorkflowId())
                .stopOnViewed(workflow.getStopOnViewed())
                .stopOnPaid(workflow.getStopOnPaid())
                .steps(workflow.getSteps() == null
                        ? Collections.emptyList()
                        : workflow.getSteps().stream()
                        .filter(Objects::nonNull)
                        .map(CampaignMapper::toInternalWorkflowEntity)
                        .toList())
                .build();
    }

    private static ContactInt toInternalContact(Contact contact) {
        return ContactInt.builder()
                .email(contact.getEmail())
                .pec(contact.getPec())
                .phone(contact.getPhone())
                .web(contact.getWeb())
                .build();
    }

    private static PhysicalAddressSearchConfigurationInt toInternalPhysicalAddressSearchConfiguration(PhysicalAddressSearchConfigurationResponse config) {
        if (config == null) {
            return null;
        }
        return PhysicalAddressSearchConfigurationInt.builder()
                .mode(config.getMode() == null ? null : PhysicalAddressSearchMode.valueOf(config.getMode().name()))
                .sources(config.getSources() == null
                        ? Collections.emptyList()
                        : config.getSources().stream()
                        .filter(Objects::nonNull)
                        .map(source -> PhysicalAddressSource.valueOf(source.name()))
                        .toList())
                .build();
    }
    private static WorkflowEntity toInternalWorkflowEntity(WorkflowStep workflowEntity) {
        return WorkflowEntity.builder()
                .channel(workflowEntity.getChannel() == null ? null : Channel.valueOf(workflowEntity.getChannel().name()))
                .recipientType(workflowEntity.getRecipientType() == null
                        ? Collections.emptySet()
                        : workflowEntity.getRecipientType().stream()
                        .filter(Objects::nonNull)
                        .map(type -> it.pagopa.pn.deliverypushvalidator.dto.ext.datavault.RecipientTypeInt.valueOf(type.name()))
                        .collect(Collectors.toSet()))
                .timeout(workflowEntity.getTimeout() == null ? null : Duration.parse(workflowEntity.getTimeout()))
                .desiredFeedback(workflowEntity.getDesiredFeedback() == null
                        ? Collections.emptySet()
                        : workflowEntity.getDesiredFeedback().stream()
                        .filter(Objects::nonNull)
                        .map(df -> DesiredFeedback.valueOf(df.name()))
                        .collect(Collectors.toSet()))
                .sensitiveContent(workflowEntity.getSensitiveContent())
                .build();
    }
}
