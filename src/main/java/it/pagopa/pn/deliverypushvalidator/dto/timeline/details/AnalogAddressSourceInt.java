package it.pagopa.pn.deliverypushvalidator.dto.timeline.details;

import lombok.Getter;

@Getter
public enum AnalogAddressSourceInt {
    SPECIAL("SPECIAL"),
    GENERAL("GENERAL");

    private final String value;

    AnalogAddressSourceInt(String value) {
        this.value = value;
    }
}
