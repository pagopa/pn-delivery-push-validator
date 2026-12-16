package it.pagopa.pn.deliverypushvalidator.action.startworkflow.notificationvalidation;

import it.pagopa.pn.commons.exceptions.PnInternalException;
import it.pagopa.pn.deliverypushvalidator.action.searchaddress.SearchDigitalDomicileUtils;
import it.pagopa.pn.deliverypushvalidator.dto.address.LegalDigitalAddressInt;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.CampaignInt;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.Channel;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.WorkflowEntity;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.WorkflowInt;
import it.pagopa.pn.deliverypushvalidator.dto.ext.datavault.RecipientTypeInt;
import it.pagopa.pn.deliverypushvalidator.dto.ext.delivery.notification.NotificationInt;
import it.pagopa.pn.deliverypushvalidator.dto.ext.delivery.notification.NotificationRecipientInt;
import it.pagopa.pn.deliverypushvalidator.exception.PnValidationDigitalAddressMissingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DigitalAddressValidatorTest {

    private DigitalAddressValidator validator;
    private SearchDigitalDomicileUtils searchDigitalDomicileUtils;

    @BeforeEach
    void setUp() {
        searchDigitalDomicileUtils = mock(SearchDigitalDomicileUtils.class);
        validator = new DigitalAddressValidator(searchDigitalDomicileUtils);
    }

    @Test
    void validateDigitalAddress_noPecWorkflow_shouldNotThrow() {
        CampaignInt internalCampaign = CampaignInt.builder()
                .workflow(WorkflowInt.builder().steps(List.of(WorkflowEntity.builder().channel(Channel.IO).build())).build())
                .build();
        NotificationInt notification = NotificationInt.builder().build();

        assertDoesNotThrow(() -> validator.validateDigitalAddress(notification, internalCampaign));
    }

    @Test
    void validateDigitalAddress_nullRecipients_shouldThrow() {
        CampaignInt internalCampaign = CampaignInt.builder()
                .workflow(WorkflowInt.builder().steps(List.of(WorkflowEntity.builder().channel(Channel.PEC).build())).build())
                .build();
        NotificationInt notification = NotificationInt.builder().recipients(null).build();

        assertThrows(PnInternalException.class, () -> validator.validateDigitalAddress(notification, internalCampaign));
    }

    @Test
    void validateDigitalAddress_pgWithValidDigitalAddress_shouldNotThrow() {
        CampaignInt internalCampaign = CampaignInt.builder()
                .workflow(WorkflowInt.builder().steps(List.of(WorkflowEntity.builder().channel(Channel.PEC).build())).build())
                .build();
        NotificationRecipientInt recipient = NotificationRecipientInt.builder()
                .recipientType(RecipientTypeInt.PG)
                .digitalDomicile(LegalDigitalAddressInt.builder().address("test@pec.it").build())
                .build();
        NotificationInt notification = NotificationInt.builder().recipients(List.of(recipient)).build();

        assertDoesNotThrow(() -> validator.validateDigitalAddress(notification, internalCampaign));
    }

    @Test
    void validateDigitalAddress_pgWithNullDigitalAddress_shouldThrow() {
        CampaignInt internalCampaign = CampaignInt.builder()
                .workflow(WorkflowInt.builder().steps(List.of(WorkflowEntity.builder().channel(Channel.PEC).build())).build())
                .build();
        NotificationRecipientInt recipient = NotificationRecipientInt.builder()
                .recipientType(RecipientTypeInt.PG)
                .digitalDomicile(LegalDigitalAddressInt.builder().address(null).build())
                .build();
        NotificationInt notification = NotificationInt.builder().recipients(List.of(recipient)).build();

        assertThrows(PnValidationDigitalAddressMissingException.class, () -> validator.validateDigitalAddress(notification, internalCampaign));
    }

    @Test
    void validateDigitalAddress_pgWithBlankDigitalAddress_shouldThrow() {
        CampaignInt internalCampaign = CampaignInt.builder()
                .workflow(WorkflowInt.builder().steps(List.of(WorkflowEntity.builder().channel(Channel.PEC).build())).build())
                .build();
        NotificationRecipientInt recipient = NotificationRecipientInt.builder()
                .recipientType(RecipientTypeInt.PG)
                .digitalDomicile(LegalDigitalAddressInt.builder().address("   ").build())
                .build();
        NotificationInt notification = NotificationInt.builder().recipients(List.of(recipient)).build();

        assertThrows(PnValidationDigitalAddressMissingException.class, () -> validator.validateDigitalAddress(notification, internalCampaign));
    }

    @Test
    void validateDigitalAddress_notPgRecipient_shouldNotThrow() {
        CampaignInt internalCampaign = CampaignInt.builder()
                .workflow(WorkflowInt.builder().steps(List.of(WorkflowEntity.builder().channel(Channel.PEC).build())).build())
                .build();
        NotificationRecipientInt recipient = NotificationRecipientInt.builder()
                .recipientType(RecipientTypeInt.PF)
                .digitalDomicile(LegalDigitalAddressInt.builder().address(null).build())
                .build();
        NotificationInt notification = NotificationInt.builder().recipients(List.of(recipient)).build();

        assertDoesNotThrow(() -> validator.validateDigitalAddress(notification, internalCampaign));
    }

    @Test
    void validateDigitalAddress_multipleRecipients_someWithoutDigitalAddress_shouldThrow() {
        CampaignInt internalCampaign = CampaignInt.builder()
                .workflow(WorkflowInt.builder().steps(List.of(WorkflowEntity.builder().channel(Channel.PEC).build())).build())
                .build();
        NotificationRecipientInt recipient1 = NotificationRecipientInt.builder()
                .recipientType(RecipientTypeInt.PG)
                .digitalDomicile(LegalDigitalAddressInt.builder().address(null).build())
                .build();
        NotificationRecipientInt recipient2 = NotificationRecipientInt.builder()
                .recipientType(RecipientTypeInt.PG)
                .digitalDomicile(LegalDigitalAddressInt.builder().address("indirizzo@pec.it").build())
                .build();
        NotificationRecipientInt recipient3 = NotificationRecipientInt.builder()
                .recipientType(RecipientTypeInt.PG)
                .digitalDomicile(LegalDigitalAddressInt.builder().address("   ").build())
                .build();
        NotificationInt notification = NotificationInt.builder().recipients(List.of(recipient1, recipient2, recipient3)).build();

        assertThrows(PnValidationDigitalAddressMissingException.class, () -> validator.validateDigitalAddress(notification, internalCampaign));
    }

    @Test
    void validateDigitalAddress_pgWithNullDigitalDomicile_shouldThrow() {
        CampaignInt internalCampaign = CampaignInt.builder()
                .workflow(WorkflowInt.builder().steps(List.of(WorkflowEntity.builder().channel(Channel.PEC).build())).build())
                .build();
        NotificationRecipientInt recipient = NotificationRecipientInt.builder()
                .recipientType(RecipientTypeInt.PG)
                .digitalDomicile(null)
                .build();
        NotificationInt notification = NotificationInt.builder().recipients(List.of(recipient)).build();

        assertThrows(PnValidationDigitalAddressMissingException.class, () -> validator.validateDigitalAddress(notification, internalCampaign));
    }

    @Test
    void validateDigitalAddress_emptyRecipients_shouldThrow() {
        CampaignInt internalCampaign = CampaignInt.builder()
                .workflow(WorkflowInt.builder().steps(List.of(WorkflowEntity.builder().channel(Channel.PEC).build())).build())
                .build();
        NotificationInt notification = NotificationInt.builder().recipients(List.of()).build();

        assertThrows(PnInternalException.class, () -> validator.validateDigitalAddress(notification, internalCampaign));
    }

    @Test
    void validateDigitalAddress_pecWorkflowButFullSearchEnabled_shouldNotThrow() {
        CampaignInt internalCampaign = CampaignInt.builder()
                .workflow(WorkflowInt.builder().steps(List.of(WorkflowEntity.builder().channel(Channel.PEC).build())).build())
                .build();
        NotificationRecipientInt recipient = NotificationRecipientInt.builder()
                .recipientType(RecipientTypeInt.PG)
                .digitalDomicile(null)
                .build();
        NotificationInt notification = NotificationInt.builder().recipients(List.of(recipient)).build();
        when(searchDigitalDomicileUtils.isPecFullSearchEnabled(notification.getSentAt())).thenReturn(true);

        assertDoesNotThrow(() -> validator.validateDigitalAddress(notification, internalCampaign));
    }
}