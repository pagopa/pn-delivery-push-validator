package it.pagopa.pn.deliverypushvalidator.action.searchaddress;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.Campaign;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.Channel;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.*;

@Component
@AllArgsConstructor
public class SearchDigitalDomicileUtils {

    private static final List<DigitalAddressSourceInt> FULL_PEC_SOURCES =
            List.of(DigitalAddressSourceInt.GENERAL,
                    DigitalAddressSourceInt.PLATFORM,
                    DigitalAddressSourceInt.SPECIAL);

    public boolean isPecFullSearchEnabled(Instant sentAt, Campaign campaign) {
        Objects.requireNonNull(sentAt, "sentAt cannot be null");
        Objects.requireNonNull(campaign, "campaign cannot be null");

        var configuration = campaign.getDigitalAddressSearchConfiguration();
        if (configuration == null) {
            return false;
        }

        var validFrom = Objects.requireNonNull(
                configuration.getValidFrom(),
                "validFrom cannot be null"
        );

        // Esclude la configurazione se validFrom > sentAt; accetta anche sentAt == validFrom.
        if (sentAt.isBefore(validFrom)) {
            return false;
        }

        EnumSet<DigitalAddressSourceInt> sources =
                EnumSet.noneOf(DigitalAddressSourceInt.class);
        sources.addAll(getSources(campaign, Channel.PEC));

        return sources.containsAll(FULL_PEC_SOURCES);
    }

    public List<DigitalAddressSourceInt> getSources(
            Campaign campaign,
            Channel channel
    ) {
        Objects.requireNonNull(campaign, "campaign cannot be empty");
        Objects.requireNonNull(channel, "channel cannot be empty");

        var configuration = Objects.requireNonNull(
                campaign.getDigitalAddressSearchConfiguration(),
                "digitalAddressSearchConfiguration cannot be empty"
        );

        List<DigitalAddressSourceInt> sources = switch (channel) {
            case PEC -> configuration.getPec();
            case EMAIL -> configuration.getEmail();
            case SMS -> configuration.getSms();
            default -> List.of(); //ToDo da verificare se dobbiamo tornare una lista vuota o errore o SPECIAL
        };

        if (sources == null) {
            return List.of(); //ToDo da verificare se dobbiamo tornare una lista vuota o errore o SPECIAL
        }
        return List.copyOf(sources);
    }
}
