package it.pagopa.pn.deliverypushvalidator.dto.campaign;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;
import java.util.List;

@EqualsAndHashCode
@ToString
@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class CampaignInt {

    @NotEmpty
    private String campaignId;

    @NotEmpty
    private String senderId;

    @NotEmpty
    private String title;

    @NotNull
    private Instant startDate;

    @NotNull
    private Instant endDate;

    private CampaignStatus status;

    @NotEmpty
    private String serviceId;

    private String taxonomyCode;

    private String descriptionScope;

    @Valid
    @NotNull
    private WorkflowInt workflow;

    private List<ContactInt> senderContacts;

    private Instant createdAt;

    private PhysicalAddressSearchConfigurationInt physicalAddressSearchConfiguration;

    private DigitalAddressSearchConfigurationInt digitalAddressSearchConfiguration;
}

