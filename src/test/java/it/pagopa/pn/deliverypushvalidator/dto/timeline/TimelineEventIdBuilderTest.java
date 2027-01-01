package it.pagopa.pn.deliverypushvalidator.dto.timeline;

import it.pagopa.pn.deliverypushvalidator.dto.timeline.details.AnalogAddressSourceInt;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TimelineEventIdBuilderTest {

    private static final String IUN = "KWKU-JHXN-HJXM-202304-U-1";


    @Test
    void buildSENDERACK_CREATION_REQUESTTest() {
        String timeLineEventIdExpected = "SENDERACK_LEGALFACT_CREATION_REQUEST.IUN_KWKU-JHXN-HJXM-202304-U-1";
        String timeLineEventIdActual = new TimelineEventIdBuilder()
                .withCategory(TimelineEventId.SENDERACK_CREATION_REQUEST.getValue())
                .withIun(IUN)
                .build();

        assertThat(timeLineEventIdActual).isEqualTo(timeLineEventIdExpected);

        String timeLineEventIdActualFromBuildEvent = TimelineEventId.SENDERACK_CREATION_REQUEST.buildEventId(EventId
                .builder()
                .iun(IUN)
                .build());


        assertThat(timeLineEventIdActualFromBuildEvent).isEqualTo(timeLineEventIdExpected);

    }

    @Test
    void buildVALIDATE_NORMALIZE_ADDRESSTest() {
        String timeLineEventIdExpected = "VALIDATE_NORMALIZE_ADDRESSES_REQUEST.IUN_KWKU-JHXN-HJXM-202304-U-1.SOURCE_GENERAL";
        String timeLineEventIdActual = new TimelineEventIdBuilder()
                .withCategory(TimelineEventId.VALIDATE_NORMALIZE_ADDRESSES_REQUEST.getValue())
                .withIun(IUN)
                .withAnalogAddressSource(AnalogAddressSourceInt.GENERAL)
                .build();

        assertThat(timeLineEventIdActual).isEqualTo(timeLineEventIdExpected);

        String timeLineEventIdActualFromBuildEvent = TimelineEventId.VALIDATE_NORMALIZE_ADDRESSES_REQUEST.buildEventId(
                EventId.builder()
                .iun(IUN)
                .analogAddressSource(AnalogAddressSourceInt.GENERAL)
                .build()
        );

        assertThat(timeLineEventIdActualFromBuildEvent).isEqualTo(timeLineEventIdExpected);
    }

    @Test
    void buildNORMALIZED_ADDRESSTest() {
        String timeLineEventIdExpected = "NORMALIZED_ADDRESS.IUN_KWKU-JHXN-HJXM-202304-U-1.RECINDEX_0";
        String timeLineEventIdActual = new TimelineEventIdBuilder()
                .withCategory(TimelineEventId.NORMALIZED_ADDRESS.getValue())
                .withIun(IUN)
                .withRecIndex(0)
                .build();

        assertThat(timeLineEventIdActual).isEqualTo(timeLineEventIdExpected);

        String timeLineEventIdActualFromBuildEvent = TimelineEventId.NORMALIZED_ADDRESS.buildEventId(EventId
                .builder()
                .iun(IUN)
                .recIndex(0)
                .build());

        assertThat(timeLineEventIdActualFromBuildEvent).isEqualTo(timeLineEventIdExpected);
    }

    @Test
    void buildREQUEST_ACCEPTEDTest() {
        String timeLineEventIdExpected = "REQUEST_ACCEPTED.IUN_KWKU-JHXN-HJXM-202304-U-1";
        String timeLineEventIdActual = new TimelineEventIdBuilder()
                .withCategory(TimelineEventId.REQUEST_ACCEPTED.getValue())
                .withIun(IUN)
                .build();

        assertThat(timeLineEventIdActual).isEqualTo(timeLineEventIdExpected);

        String timeLineEventIdActualFromBuildEvent = TimelineEventId.REQUEST_ACCEPTED.buildEventId(EventId
                .builder()
                .iun(IUN)
                .build());


        assertThat(timeLineEventIdActualFromBuildEvent).isEqualTo(timeLineEventIdExpected);

    }

    @Test
    void buildREQUEST_REFUSEDTest() {
        //vecchia versione 123456789_request_refused
        String timeLineEventIdExpected = "REQUEST_REFUSED.IUN_KWKU-JHXN-HJXM-202304-U-1";
        String timeLineEventIdActual = new TimelineEventIdBuilder()
                .withCategory(TimelineEventId.REQUEST_REFUSED.getValue())
                .withIun(IUN)
                .build();

        assertThat(timeLineEventIdActual).isEqualTo(timeLineEventIdExpected);

        String timeLineEventIdActualFromBuildEvent = TimelineEventId.REQUEST_REFUSED.buildEventId(EventId
                .builder()
                .iun(IUN)
                .build());


        assertThat(timeLineEventIdActualFromBuildEvent).isEqualTo(timeLineEventIdExpected);

    }

    @Test
    void buildNORMALIZE_ADDRESS_FAILURETest() {
        String timeLineEventIdExpected = "NORMALIZE_ADDRESS_FAILURE.IUN_KWKU-JHXN-HJXM-202304-U-1.RECINDEX_0.SOURCE_GENERAL";
        String timeLineEventIdActual = new TimelineEventIdBuilder()
                .withCategory(TimelineEventId.NORMALIZE_ADDRESS_FAILURE.getValue())
                .withIun(IUN)
                .withRecIndex(0)
                .withAnalogAddressSource(AnalogAddressSourceInt.GENERAL)
                .build();

        assertThat(timeLineEventIdActual).isEqualTo(timeLineEventIdExpected);

        String timeLineEventIdActualFromBuildEvent = TimelineEventId.NORMALIZE_ADDRESS_FAILURE.buildEventId(EventId
                .builder()
                .iun(IUN)
                .recIndex(0)
                .analogAddressSource(AnalogAddressSourceInt.GENERAL)
                .build());


        assertThat(timeLineEventIdActualFromBuildEvent).isEqualTo(timeLineEventIdExpected);
    }

    @Test
    void buildANALOG_DELIVERY_ADDRESSTest() {
        String timeLineEventIdExpected = "ANALOG_DELIVERY_ADDRESS.IUN_KWKU-JHXN-HJXM-202304-U-1.RECINDEX_0";
        String timeLineEventIdActual = new TimelineEventIdBuilder()
                .withCategory(TimelineEventId.ANALOG_DELIVERY_ADDRESS.getValue())
                .withIun(IUN)
                .withRecIndex(0)
                .build();

        assertThat(timeLineEventIdActual).isEqualTo(timeLineEventIdExpected);

        String timeLineEventIdActualFromBuildEvent = TimelineEventId.ANALOG_DELIVERY_ADDRESS.buildEventId(EventId
                .builder()
                .iun(IUN)
                .recIndex(0)
                .build());

        assertThat(timeLineEventIdActualFromBuildEvent).isEqualTo(timeLineEventIdExpected);
    }

}
