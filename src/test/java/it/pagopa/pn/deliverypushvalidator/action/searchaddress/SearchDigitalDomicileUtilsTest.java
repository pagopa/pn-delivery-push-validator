package it.pagopa.pn.deliverypushvalidator.action.searchaddress;

import it.pagopa.pn.deliverypushvalidator.dto.campaign.Campaign;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.Channel;
import it.pagopa.pn.deliverypushvalidator.dto.campaign.DigitalAddressSearchConfiguration;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchDigitalDomicileUtilsTest {

    private static final Instant VALID_FROM =
            Instant.parse("2024-01-01T00:00:00Z");
    private static final Instant SENT_AT =
            Instant.parse("2024-01-02T00:00:00Z");
    private static final List<DigitalAddressSourceInt> FULL_PEC_SOURCES =
            List.of(DigitalAddressSourceInt.GENERAL,
                    DigitalAddressSourceInt.PLATFORM,
                    DigitalAddressSourceInt.SPECIAL);

    private final SearchDigitalDomicileUtils utils =
            new SearchDigitalDomicileUtils();

    @Test
    void isPecFullSearchEnabled_returnsFalseWhenConfigurationIsMissing() {
        assertFalse(utils.isPecFullSearchEnabled(
                SENT_AT, Campaign.builder().build()));
    }

    @Test
    void isPecFullSearchEnabled_returnsTrueForValidFullSearchConfiguration() {
        Campaign campaign = campaign(FULL_PEC_SOURCES);

        assertTrue(utils.isPecFullSearchEnabled(SENT_AT, campaign));
    }

    @Test
    void isPecFullSearchEnabled_returnsTrueAtExactValidFromBoundary() {
        Campaign campaign = campaign(FULL_PEC_SOURCES);

        assertTrue(utils.isPecFullSearchEnabled(VALID_FROM, campaign));
    }

    @Test
    void isPecFullSearchEnabled_returnsFalseWhenPecSourcesAreIncomplete() {
        Campaign campaign = campaign(
                List.of(DigitalAddressSourceInt.GENERAL));

        assertFalse(utils.isPecFullSearchEnabled(SENT_AT, campaign));
    }

    @Test
    void isPecFullSearchEnabled_returnsFalseBeforeValidFrom() {
        Campaign campaign = campaign(FULL_PEC_SOURCES);

        assertFalse(utils.isPecFullSearchEnabled(
                VALID_FROM.minusNanos(1), campaign));
    }

    @Test
    void isPecFullSearchEnabled_returnsFalseWhenPecSourcesAreNullOrEmpty() {
        assertFalse(utils.isPecFullSearchEnabled(
                SENT_AT, campaign(null)));
        assertFalse(utils.isPecFullSearchEnabled(
                SENT_AT, campaign(List.of())));
    }

    @Test
    void getSources_returnsSourcesForRequestedChannel() {
        var configuration = DigitalAddressSearchConfiguration.builder()
                .pec(FULL_PEC_SOURCES)
                .email(List.of(DigitalAddressSourceInt.SPECIAL,
                        DigitalAddressSourceInt.GENERAL))
                .sms(List.of(DigitalAddressSourceInt.PLATFORM))
                .build();
        Campaign campaign = Campaign.builder()
                .digitalAddressSearchConfiguration(configuration)
                .build();

        assertEquals(FULL_PEC_SOURCES, utils.getSources(campaign, Channel.PEC));
        assertEquals(
                List.of(DigitalAddressSourceInt.SPECIAL,
                        DigitalAddressSourceInt.GENERAL),
                utils.getSources(campaign, Channel.EMAIL));
        assertEquals(
                List.of(DigitalAddressSourceInt.PLATFORM),
                utils.getSources(campaign, Channel.SMS));
        assertTrue(utils.getSources(campaign, Channel.IO).isEmpty());
        assertTrue(utils.getSources(campaign, Channel.ANALOG).isEmpty());
    }

    private Campaign campaign(
            List<DigitalAddressSourceInt> pecSources
    ) {
        return Campaign.builder()
                .campaignId("campaignId")
                .senderId("senderId")
                .digitalAddressSearchConfiguration(
                        DigitalAddressSearchConfiguration.builder()
                                .validFrom(SearchDigitalDomicileUtilsTest.VALID_FROM)
                                .pec(pecSources)
                                .build())
                .build();
    }
}