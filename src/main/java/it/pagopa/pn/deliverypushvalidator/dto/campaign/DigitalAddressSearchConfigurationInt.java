package it.pagopa.pn.deliverypushvalidator.dto.campaign;

import lombok.*;

import java.util.List;

@EqualsAndHashCode
@ToString
@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class DigitalAddressSearchConfigurationInt {
    private List<DigitalAddressSource> pec;
    private List<DigitalAddressSource> sms;
    private List<DigitalAddressSource> email;
    private Boolean sercqEnabled;
    private String source;
}

