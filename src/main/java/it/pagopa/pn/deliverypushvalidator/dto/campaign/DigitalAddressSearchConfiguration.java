package it.pagopa.pn.deliverypushvalidator.dto.campaign;

import it.pagopa.pn.deliverypushvalidator.action.searchaddress.DigitalAddressSourceInt;
import lombok.*;
import java.util.List;

@EqualsAndHashCode
@ToString
@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class DigitalAddressSearchConfiguration {
    private List<DigitalAddressSourceInt> pec;
    private List<DigitalAddressSourceInt> sms;
    private List<DigitalAddressSourceInt> email;
    private boolean sercqEnabled;
    private String source;
}
