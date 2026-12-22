package it.pagopa.pn.deliverypushvalidator.dto.campaign;

import it.pagopa.pn.deliverypushvalidator.action.searchaddress.DigitalAddressSourceInt;
import lombok.*;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

@EqualsAndHashCode
@ToString
@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class DigitalAddressSearchConfiguration {
    @NotNull
    private Instant validFrom;

    private List<DigitalAddressSourceInt> pec;
    private List<DigitalAddressSourceInt> sms;
    private List<DigitalAddressSourceInt> email;
    private boolean sercqEnabled;
    @NotNull
    private String source;
}
