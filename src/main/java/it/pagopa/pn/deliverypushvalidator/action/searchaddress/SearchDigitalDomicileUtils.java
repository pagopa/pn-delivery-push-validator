package it.pagopa.pn.deliverypushvalidator.action.searchaddress;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.Campaign;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.Channel;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
@AllArgsConstructor
public class SearchDigitalDomicileUtils {

    private static final List<DigitalAddressSourceInt> FULL_PEC_SOURCES =
            List.of(DigitalAddressSourceInt.GENERAL,
                    DigitalAddressSourceInt.PLATFORM,
                    DigitalAddressSourceInt.SPECIAL);

    public boolean isPecFullSearchEnabled(Campaign campaign) {
        Objects.requireNonNull(campaign, "campaign cannot be null");

        var configuration = campaign.getDigitalAddressSearchConfiguration();
        if (configuration == null) {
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
            case PEC -> Objects.requireNonNull(configuration.getPec());
            case SMS -> Objects.requireNonNull(configuration.getSms());
            case EMAIL -> Objects.requireNonNull(configuration.getEmail());
            default -> List.of();
        };

        return List.copyOf(sources);
    }
}
