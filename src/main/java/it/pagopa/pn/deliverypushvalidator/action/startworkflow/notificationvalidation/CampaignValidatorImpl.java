package it.pagopa.pn.deliverypushvalidator.action.startworkflow.notificationvalidation;

import it.pagopa.pn.commons.exceptions.dto.ProblemError;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignInt;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignStatus;
import it.pagopa.pn.deliverypushvalidator.dto.ext.delivery.notification.NotificationInt;
import it.pagopa.pn.deliverypushvalidator.exception.PnCampaignNotFoundException;
import it.pagopa.pn.deliverypushvalidator.exception.PnCampaignValidationException;
import it.pagopa.pn.deliverypushvalidator.exception.PnDeliveryPushValidatorExceptionCodes.NotificationRefusedErrorCodeInt;
import it.pagopa.pn.deliverypushvalidator.service.CampaignService;
import it.pagopa.pn.deliverypushvalidator.service.CampaignValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class CampaignValidatorImpl implements CampaignValidator {

    private static final String CAMPAIGN_ELEMENT = "campaignId";
    private final CampaignService campaignService;

    @Override
    public CampaignInt validateAndGetCampaign(NotificationInt notification) {
        String campaignId = notification.getCampaignId();
        String senderId = notification.getSender().getPaId();

        log.debug("Validating internalCampaign [campaignId={}] for sender [senderId={}]", campaignId, senderId);

        CampaignInt internalCampaign = fetchCampaign(campaignId, senderId);
        validateCampaignSender(internalCampaign, campaignId, senderId);
        validateCampaignStatus(internalCampaign, campaignId);

        log.debug("CampaignInt validated successfully [campaignId={}]", campaignId);
        return internalCampaign;
    }

    private CampaignInt fetchCampaign(String campaignId, String senderId) {
        try {
            return campaignService.getCampaignByCampaignIdAndSenderId(campaignId, senderId);
        } catch (PnCampaignNotFoundException ex) {
            throw handleValidationException(
                    NotificationRefusedErrorCodeInt.CAMPAIGN_NOT_FOUND,
                    String.format("CampaignInt with id %s not found", campaignId)
            );
        }
    }

    private void validateCampaignSender(CampaignInt internalCampaign, String campaignId, String senderId) {
        if (!Objects.equals(senderId, internalCampaign.getSenderId())) {
            throw handleValidationException(
                    NotificationRefusedErrorCodeInt.CAMPAIGN_NOT_FOUND,
                    String.format("CampaignInt with id %s not found", campaignId)
            );
        }
    }

    private void validateCampaignStatus(CampaignInt internalCampaign, String campaignId) {
        if (!CampaignStatus.IN_PROGRESS.equals(internalCampaign.getStatus())) {
            throw handleValidationException(
                    NotificationRefusedErrorCodeInt.CAMPAIGN_INVALID_STATUS,
                    String.format("CampaignInt %s has %s status", campaignId, internalCampaign.getStatus())
            );
        }
    }

    private PnCampaignValidationException handleValidationException(NotificationRefusedErrorCodeInt errorCode, String detail) {
        ProblemError problemError = ProblemError.builder()
                .code(errorCode.getValue())
                .element(CAMPAIGN_ELEMENT)
                .detail(detail)
                .build();
        return new PnCampaignValidationException(detail, List.of(problemError));
    }
}