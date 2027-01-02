package it.pagopa.pn.deliverypushvalidator.middleware.externalclient.pnclient.actionmanager;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.pagopa.pn.common.rest.error.v1.dto.Problem;
import it.pagopa.pn.common.rest.error.v1.dto.ProblemError;
import it.pagopa.pn.deliverypushvalidator.MockAWSObjectsTest;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.actionmanager.model.ActionType;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.actionmanager.model.NewAction;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.model.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.util.Collections;

import static it.pagopa.pn.deliverypushvalidator.exception.PnDeliveryPushValidatorExceptionCodes.ERROR_CODE_DELIVERYPUSH_ACTION_CONFLICT;
import static org.mockserver.integration.ClientAndServer.startClientAndServer;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "pn.delivery-push-validator.action-manager-base-url=http://localhost:9999"
})
class ActionManagerClientImplTest extends MockAWSObjectsTest {
    @Autowired
    private ActionManagerClientImpl actionManagerClient;

    @Test
    void testAddOnlyActionIfAbsentSuccess() throws JsonProcessingException {
        try (ClientAndServer ignored = startClientAndServer(9999);
             MockServerClient mockServerClient = new MockServerClient("localhost", 9999)) {
            NewAction actionRequest = new NewAction();
            actionRequest.setActionId("action456");
            actionRequest.setTimelineId("timeline123");
            actionRequest.setIun("iun123");
            actionRequest.setNotBefore(Instant.parse("2024-11-28T23:26:33.841637462Z"));
            actionRequest.setRecipientIndex(0);
            actionRequest.setType(ActionType.valueOf(ActionType.ANALOG_WORKFLOW.name()));

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());

            String requestJson = mapper.writeValueAsString(actionRequest);

            mockServerClient
                    .when(request()
                            .withMethod("POST")
                            .withPath("/action-manager-private/action")
                            .withBody(requestJson)
                    )
                    .respond(response()
                            .withStatusCode(200)
                            .withContentType(MediaType.APPLICATION_JSON)
                    );
            Assertions.assertFalse(actionManagerClient.addOnlyActionIfAbsent(actionRequest));
        }
    }

    @Test
    void testAddOnlyActionIfAbsentFailSilently() throws JsonProcessingException {
        try (ClientAndServer ignored = startClientAndServer(9999);
             MockServerClient mockServerClient = new MockServerClient("localhost", 9999)) {
            NewAction actionRequest = new NewAction();
            actionRequest.setActionId("action456");
            actionRequest.setTimelineId("timeline123");
            actionRequest.setIun("iun123");
            actionRequest.setNotBefore(Instant.parse("2024-11-28T23:26:33.841637462Z"));
            actionRequest.setRecipientIndex(0);
            actionRequest.setType(ActionType.valueOf(ActionType.ANALOG_WORKFLOW.name()));

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());

            ProblemError problemError = new ProblemError();
            problemError.setCode(ERROR_CODE_DELIVERYPUSH_ACTION_CONFLICT);
            problemError.setDetail("");
            problemError.setElement("");

            Problem problem = new Problem();
            problem.setErrors(Collections.singletonList(problemError));

            String requestJson = mapper.writeValueAsString(actionRequest);

            String responseJson = mapper.writeValueAsString(problem);

            mockServerClient
                    .when(request()
                            .withMethod("POST")
                            .withPath("/action-manager-private/action")
                            .withBody(requestJson)
                    )
                    .respond(response()
                            .withStatusCode(409)
                            .withContentType(MediaType.APPLICATION_JSON)
                            .withBody(responseJson)
                    );

            Assertions.assertTrue(actionManagerClient.addOnlyActionIfAbsent(actionRequest));
        }
    }

    @Test
    void testAddOnlyActionIfAbsentFails() throws JsonProcessingException {
        try (ClientAndServer ignored = startClientAndServer(9999);
             MockServerClient mockServerClient = new MockServerClient("localhost", 9999)) {
            NewAction actionRequest = new NewAction();
            actionRequest.setActionId("action456");
            actionRequest.setTimelineId("timeline123");
            actionRequest.setIun("iun123");
            actionRequest.setNotBefore(Instant.parse("2024-11-28T23:26:33.841637462Z"));
            actionRequest.setRecipientIndex(0);
            actionRequest.setType(ActionType.valueOf(ActionType.ANALOG_WORKFLOW.name()));

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());

            ProblemError problemError = new ProblemError();
            problemError.setCode(ERROR_CODE_DELIVERYPUSH_ACTION_CONFLICT);
            problemError.setDetail("");
            problemError.setElement("");

            Problem problem = new Problem();
            problem.setErrors(Collections.singletonList(problemError));

            String requestJson = mapper.writeValueAsString(actionRequest);

            String responseJson = mapper.writeValueAsString(problem);

            mockServerClient
                    .when(request()
                            .withMethod("POST")
                            .withPath("/action-manager-private/action")
                            .withBody(requestJson)
                    )
                    .respond(response()
                            .withStatusCode(404)
                            .withContentType(MediaType.APPLICATION_JSON)
                            .withBody(responseJson)
                    );

            Assertions.assertThrows(Exception.class, () -> actionManagerClient.addOnlyActionIfAbsent(actionRequest));
        }
    }
}
