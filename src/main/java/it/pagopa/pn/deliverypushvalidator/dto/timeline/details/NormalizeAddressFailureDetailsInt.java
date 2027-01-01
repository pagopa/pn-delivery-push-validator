package it.pagopa.pn.deliverypushvalidator.dto.timeline.details;

import it.pagopa.pn.deliverypushvalidator.dto.address.PhysicalAddressInt;
import lombok.*;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@ToString
public class NormalizeAddressFailureDetailsInt extends CategoryTypeTimelineElementDetailsInt implements PhysicalAddressRelatedTimelineElement, TimelineElementDetailsInt {
    private int recIndex;
    private AnalogAddressSourceInt analogAddressSource;
    private PhysicalAddressInt physicalAddress;
    private String errorDetails;

    public String toLog() {
        return String.format(
                "recIndex=%d analogAddressSource=%s , physicalAddress=%s , errorDetails=%s",
                recIndex, analogAddressSource, physicalAddress, errorDetails
        );
    }
}