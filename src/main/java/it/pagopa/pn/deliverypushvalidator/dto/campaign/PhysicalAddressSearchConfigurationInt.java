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
public class PhysicalAddressSearchConfigurationInt {
    private PhysicalAddressSearchMode mode;
    private List<PhysicalAddressSource> sources;
}

