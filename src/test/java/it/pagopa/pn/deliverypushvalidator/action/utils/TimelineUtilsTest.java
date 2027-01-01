package it.pagopa.pn.deliverypushvalidator.action.utils;

import it.pagopa.pn.deliverypushvalidator.dto.address.LegalDigitalAddressInt;
import it.pagopa.pn.deliverypushvalidator.dto.address.PhysicalAddressInt;
import it.pagopa.pn.deliverypushvalidator.dto.ext.delivery.notification.*;
import it.pagopa.pn.deliverypushvalidator.dto.ext.publicregistry.NationalRegistriesResponse;
import it.pagopa.pn.deliverypushvalidator.dto.timeline.*;
import it.pagopa.pn.deliverypushvalidator.dto.timeline.details.*;
import it.pagopa.pn.deliverypushvalidator.service.TimelineService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.mock;

@ExtendWith(SpringExtension.class)
class TimelineUtilsTest {

    private TimelineService timelineService;

    private TimelineUtils timelineUtils;

    @BeforeEach
    void setUp() {
        timelineService = mock(TimelineService.class);
        timelineUtils = new TimelineUtils(timelineService);
    }

    @Test
    void buildTimeline() {

        NotificationRequestAcceptedDetailsInt detailsInt = new NotificationRequestAcceptedDetailsInt();
        TimelineElementInternal actual = timelineUtils.buildTimeline(buildNotificationInt(), TimelineElementCategoryInt.REQUEST_ACCEPTED, "001", detailsInt);
        Assertions.assertEquals("001", actual.getIun());
        Assertions.assertEquals("001", actual.getElementId());
        Assertions.assertEquals("pa_02", actual.getPaId());
        Assertions.assertEquals(TimelineElementCategoryInt.REQUEST_ACCEPTED, actual.getCategory());
        Assertions.assertEquals(detailsInt, actual.getDetails());
        Assertions.assertEquals(CommunicationType.INFORMAL, actual.getCommunicationType());
    }

    @Test
    void buildTimelineWithNullCommunicationType() {
        NotificationRequestAcceptedDetailsInt detailsInt = new NotificationRequestAcceptedDetailsInt();
        NotificationInt notification = buildNotificationInt().toBuilder()
                .communicationType(null)
                .build();

        TimelineElementInternal actual = timelineUtils.buildTimeline(
                notification,
                TimelineElementCategoryInt.REQUEST_ACCEPTED,
                "001",
                detailsInt
        );

        Assertions.assertAll(
                () -> Assertions.assertEquals("001", actual.getIun()),
                () -> Assertions.assertEquals("001", actual.getElementId()),
                () -> Assertions.assertNull(actual.getCommunicationType())
        );
    }

    @Test
    void buildAcceptedRequestTimelineElement() {
        NotificationInt notification = buildNotification();
        TimelineElementInternal actual = timelineUtils.buildAcceptedRequestTimelineElement(notification, "001");
        String timelineEventIdExpected = "REQUEST_ACCEPTED#IUN_Example_IUN_1234_Test".replace("#", TimelineEventIdBuilder.DELIMITER);
        Assertions.assertAll(
                () -> Assertions.assertEquals("Example_IUN_1234_Test", actual.getIun()),
                () -> Assertions.assertEquals(timelineEventIdExpected, actual.getElementId()),
                () -> Assertions.assertEquals("TEST_PA_ID", actual.getPaId()),
                () -> Assertions.assertEquals(CommunicationType.INFORMAL, actual.getCommunicationType())
        );
    }

    private NotificationSenderInt createSender() {
        return NotificationSenderInt.builder()
                .paId("TEST_PA_ID")
                .paTaxId("TEST_TAX_ID")
                .paDenomination("TEST_PA_DENOMINATION")
                .build();
    }

    private NotificationInt buildNotification() {
        return NotificationInt.builder()
                .sender(createSender())
                .sentAt(Instant.now().minus(Duration.ofDays(1).minus(Duration.ofMinutes(10))))
                .iun("Example_IUN_1234_Test")
                .communicationType(CommunicationType.INFORMAL)
                .subject("notification test subject")
                .documents(Collections.singletonList(
                                NotificationDocumentInt.builder()
                                        .ref(NotificationDocumentInt.Ref.builder()
                                                .key("doc00")
                                                .versionToken("v01_doc00")
                                                .build()
                                        )
                                        .digests(NotificationDocumentInt.Digests.builder()
                                                .sha256((Base64.getEncoder().encodeToString("sha256_doc01".getBytes())))
                                                .build()
                                        )
                                        .build()
                        )
                )
                .recipients(buildRecipients())
                .build();
    }

    private List<NotificationRecipientInt> buildRecipients() {
        NotificationRecipientInt rec1 = NotificationRecipientInt.builder()
                .internalId("internalId")
                .taxId("CDCFSC11R99X001Z")
                .denomination("Galileo Bruno")
                .digitalDomicile(LegalDigitalAddressInt.builder()
                        .address("test@dominioPec.it")
                        .type(LegalDigitalAddressInt.LEGAL_DIGITAL_ADDRESS_TYPE.PEC)
                        .build())
                .physicalAddress(new PhysicalAddressInt(
                        "Galileo Bruno",
                        "Palazzo dell'Inquisizione",
                        "corso Italia 666",
                        "Piano Terra (piatta)",
                        "00100",
                        "Roma",
                        null,
                        "RM",
                        "IT"
                ))
                .build();

        return Collections.singletonList(rec1);
    }

    private PhysicalAddressInt buildPhysicalAddressInt() {
        return PhysicalAddressInt.builder()
                .addressDetails("001")
                .foreignState("002")
                .at("003")
                .province("004")
                .municipality("005")
                .zip("006")
                .municipalityDetails("007")
                .build();
    }

    private NotificationInt buildNotificationInt() {
        return NotificationInt.builder()
                .iun("001")
                .paProtocolNumber("protocol_01")
                .communicationType(CommunicationType.INFORMAL)
                .sender(NotificationSenderInt.builder()
                        .paId("pa_02")
                        .build()
                )
                .recipients(Collections.singletonList(
                        NotificationRecipientInt.builder()
                                .taxId("testIdRecipient")
                                .denomination("Nome Cognome/Ragione Sociale")
                                .build()
                ))
                .build();
    }

    @Test
    void checkIsNotificationCancellationRequested() {
        String iun = "IUN-checkIsNotificationCancellationRequested";

        Mockito.when(timelineService.isNotificationCancellationRequested(Mockito.eq(iun))).thenReturn(true);

        boolean isNotificationCancellationRequested = timelineUtils.checkIsNotificationCancellationRequested(iun);
        Assertions.assertTrue(isNotificationCancellationRequested);
    }

    @Test
    void buildNationalRegistryValidationCall() {
        NotificationInt notification = buildNotification();
        String eventId = TimelineEventId.NATIONAL_REGISTRY_VALIDATION_CALL.buildEventId(
                EventId.builder()
                        .iun("Example_IUN_1234_Test")
                        .deliveryMode(DeliveryModeInt.ANALOG)
                        .build());
        List<Integer> recIndexes = new ArrayList<>();
        TimelineElementInternal actual = timelineUtils.buildNationalRegistryValidationCall(eventId, notification, recIndexes, DeliveryModeInt.ANALOG);
        String timelineEventIdExpected = "NATIONAL_REGISTRY_VALIDATION_CALL.IUN_Example_IUN_1234_Test.DELIVERYMODE_ANALOG";

        Assertions.assertAll(
                () -> Assertions.assertEquals("Example_IUN_1234_Test", actual.getIun()),
                () -> Assertions.assertEquals(timelineEventIdExpected, actual.getElementId()),
                () -> Assertions.assertEquals("TEST_PA_ID", actual.getPaId()),
                () -> Assertions.assertEquals(CommunicationType.INFORMAL, actual.getCommunicationType())
        );
    }

    @Test
    void buildNationalRegistryValidationResponse() {
        NotificationInt notification = buildNotification();
        PhysicalAddressInt physicalAddressInt = buildPhysicalAddressInt();
        NationalRegistriesResponse response = NationalRegistriesResponse.builder()
                .correlationId("CorrelationId")
                .physicalAddress(physicalAddressInt)
                .registry("ANPR")
                .recIndex(1)
                .error("Error")
                .build();
        TimelineElementInternal actual = timelineUtils.buildNationalRegistryValidationResponse(notification, response);
        String timelineEventIdExpected = "NATIONAL_REGISTRY_VALIDATION_RESPONSE.RECINDEX_1.CORRELATIONID_CorrelationId";

        PublicRegistryValidationResponseDetailsInt details = (PublicRegistryValidationResponseDetailsInt) actual.getDetails();
        Assertions.assertAll(
                () -> Assertions.assertEquals("Example_IUN_1234_Test", actual.getIun()),
                () -> Assertions.assertEquals(timelineEventIdExpected, actual.getElementId()),
                () -> Assertions.assertEquals("TEST_PA_ID", actual.getPaId()),
                () -> Assertions.assertEquals(CommunicationType.INFORMAL, actual.getCommunicationType()),
                () -> Assertions.assertEquals(physicalAddressInt, details.getPhysicalAddress()),
                () -> Assertions.assertEquals("ANPR", details.getRegistry()),
                () -> Assertions.assertEquals(1, details.getRecIndex()),
                () -> Assertions.assertEquals("Error", details.getErrorDetails())
        );
    }

    @Test
    void buildRefusedRequestTimelineElement_ShouldBuildCorrectTimelineElement() {
        NotificationInt notification = NotificationInt.builder()
                .iun("Test_IUN_123")
                .communicationType(CommunicationType.INFORMAL)
                .sender(NotificationSenderInt.builder().paId("TEST_PA_ID").build())
                .recipients(buildRecipients())
                .build();

        List<NotificationRefusedErrorInt> errors = List.of(
                NotificationRefusedErrorInt.builder().errorCode("ADDRESS_SEARCH_FAILED").detail("Address search for recipient index: 0, encountered an error").recIndex(0).build(),
                NotificationRefusedErrorInt.builder().errorCode("ADDRESS_SEARCH_FAILED").detail("Address search for recipient index: 1, encountered an error").recIndex(1).build()
        );

        TimelineElementInternal result = timelineUtils.buildRefusedRequestTimelineElement(notification, errors, 100);

        Assertions.assertAll(
                () -> Assertions.assertEquals("Test_IUN_123", result.getIun()),
                () -> Assertions.assertTrue(result.getElementId().contains("REQUEST_REFUSED")),
                () -> Assertions.assertEquals(TimelineElementCategoryInt.REQUEST_REFUSED, result.getCategory()),
                () -> Assertions.assertNotNull(result.getDetails()),
                () -> Assertions.assertEquals(errors, ((RequestRefusedDetailsInt) result.getDetails()).getRefusalReasons()),
                () -> Assertions.assertEquals(CommunicationType.INFORMAL, result.getCommunicationType())
        );
    }

    @Test
    void buildNotificationCostValidationRequestElementId() {
        String iun = "Test_IUN_456";
        String expectedElementId = "NOTIFICATION_COST_VALIDATION_REQUEST.IUN_Test_IUN_456";

        String actualElementId = TimelineUtils.buildNotificationCostValidationRequestElementId(iun);

        Assertions.assertEquals(expectedElementId, actualElementId);
    }

    @Test
    void buildNotificationCostValidationRequest() {
        NotificationInt notification = buildNotification();

        TimelineElementInternal actual = timelineUtils.buildNotificationCostValidationRequest(notification);
        String timelineEventIdExpected = "NOTIFICATION_COST_VALIDATION_REQUEST.IUN_Example_IUN_1234_Test";

        Assertions.assertAll(
                () -> Assertions.assertEquals(timelineEventIdExpected, actual.getElementId()),
                () -> Assertions.assertEquals(TimelineElementCategoryInt.NOTIFICATION_COST_VALIDATION_REQUEST, actual.getCategory()),
                () -> Assertions.assertNotNull(actual.getDetails()),
                () -> Assertions.assertInstanceOf(NotificationCostValidationRequestDetailsInt.class, actual.getDetails()),
                () -> Assertions.assertEquals(CommunicationType.INFORMAL, actual.getCommunicationType())
        );
    }

    @Test
    void buildNotificationCostValidationResponse() {
        NotificationInt notification = buildNotification();
        
        TimelineElementInternal actual = timelineUtils.buildNotificationCostValidationResponse(notification);
        String timelineEventIdExpected = "NOTIFICATION_COST_VALIDATION_RESPONSE.IUN_Example_IUN_1234_Test";

        Assertions.assertAll(
                () -> Assertions.assertEquals(timelineEventIdExpected, actual.getElementId()),
                () -> Assertions.assertEquals(TimelineElementCategoryInt.NOTIFICATION_COST_VALIDATION_RESPONSE, actual.getCategory()),
                () -> Assertions.assertNotNull(actual.getDetails()),
                () -> Assertions.assertInstanceOf(NotificationCostValidationResponseDetailsInt.class, actual.getDetails()),
                () -> Assertions.assertEquals(CommunicationType.INFORMAL, actual.getCommunicationType())
        );
    }

    @Test
    void buildValidateAndNormalizeAddressTimelineElement() {
        NotificationInt notification = buildNotification();
        String elementId = "VALIDATE_AND_NORMALIZE_ADDRESS.IUN_Example_IUN_1234_Test";
        TimelineElementInternal actual = timelineUtils.buildValidateAndNormalizeAddressTimelineElement(notification, elementId, AnalogAddressSourceInt.SPECIAL);

        Assertions.assertAll(
                () -> Assertions.assertEquals(elementId, actual.getElementId()),
                () -> Assertions.assertEquals(TimelineElementCategoryInt.VALIDATE_NORMALIZE_ADDRESSES_REQUEST, actual.getCategory()),
                () -> Assertions.assertNotNull(actual.getDetails()),
                () -> Assertions.assertInstanceOf(ValidateNormalizeAddressDetailsInt.class, actual.getDetails()),
                () -> Assertions.assertEquals(AnalogAddressSourceInt.SPECIAL, ((ValidateNormalizeAddressDetailsInt) actual.getDetails()).getAnalogAddressSource())
        );
    }

    @Test
    void buildNormalizeAddressFailure() {
        NotificationInt notification = buildNotification();
        PhysicalAddressInt physicalAddressInt = buildPhysicalAddressInt();
        String elementId = "NORMALIZE_ADDRESS_FAILURE.IUN_Example_IUN_1234_Test.RECINDEX_0.SOURCE_GENERAL";
        String error = "Address normalization failed due to invalid format";
        TimelineElementInternal actual = timelineUtils.buildNormalizeAddressFailure(notification, 0, physicalAddressInt, AnalogAddressSourceInt.GENERAL, error);
        NormalizeAddressFailureDetailsInt details = (NormalizeAddressFailureDetailsInt) actual.getDetails();
        Assertions.assertAll(
                () -> Assertions.assertEquals(elementId, actual.getElementId()),
                () -> Assertions.assertEquals(TimelineElementCategoryInt.NORMALIZE_ADDRESS_FAILURE, actual.getCategory()),
                () -> Assertions.assertNotNull(actual.getDetails()),
                () -> Assertions.assertEquals(physicalAddressInt, details.getPhysicalAddress()),
                () -> Assertions.assertEquals(AnalogAddressSourceInt.GENERAL, details.getAnalogAddressSource()),
                () -> Assertions.assertEquals(0, details.getRecIndex()),
                () -> Assertions.assertEquals(error, details.getErrorDetails())
        );
    }

    @Test
    void buildAnalogDeliveryAddress() {
        NotificationInt notification = buildNotification();
        PhysicalAddressInt physicalAddressInt = buildPhysicalAddressInt();
        String elementId = "ANALOG_DELIVERY_ADDRESS.IUN_Example_IUN_1234_Test.RECINDEX_0";
        String registry = "ANPR";
        TimelineElementInternal actual = timelineUtils.buildAnalogDeliveryAddress(notification, 0, physicalAddressInt, AnalogAddressSourceInt.GENERAL, registry);
        AnalogDeliveryAddressDetailsInt details = (AnalogDeliveryAddressDetailsInt) actual.getDetails();
        Assertions.assertAll(
                () -> Assertions.assertEquals(elementId, actual.getElementId()),
                () -> Assertions.assertEquals(TimelineElementCategoryInt.ANALOG_DELIVERY_ADDRESS, actual.getCategory()),
                () -> Assertions.assertNotNull(actual.getDetails()),
                () -> Assertions.assertEquals(physicalAddressInt, details.getPhysicalAddress()),
                () -> Assertions.assertEquals(AnalogAddressSourceInt.GENERAL, details.getAnalogAddressSource()),
                () -> Assertions.assertEquals(0, details.getRecIndex()),
                () -> Assertions.assertEquals(registry, details.getRegistry())
        );
    }
}