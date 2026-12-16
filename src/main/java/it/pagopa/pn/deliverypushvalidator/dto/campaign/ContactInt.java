package it.pagopa.pn.deliverypushvalidator.dto.campaign;

import lombok.*;

@EqualsAndHashCode
@ToString
@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class ContactInt {
    private String email;
    private String pec;
    private String phone;
    private String web;
}

