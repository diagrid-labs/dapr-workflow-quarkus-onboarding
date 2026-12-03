package io.diagrid.workflows;

import static io.restassured.RestAssured.given;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.dapr.workflows.client.DaprWorkflowClient;
import io.dapr.workflows.client.WorkflowRuntimeStatus;
import io.dapr.workflows.client.WorkflowState;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class WorkflowsResourceTest {

    DaprWorkflowClient client = MockDaprWorkflowClientProducer.MOCK;

    @BeforeEach
    void resetMock() {
        reset(client);
    }

    @Test
    void startReturns202WithInstanceIdInBodyAndHeader() {
        when(client.scheduleNewWorkflow(SimpleWorkflow.class)).thenReturn("abc-123");

        given().when().post("/workflows/start")
                .then()
                .statusCode(202)
                .header("Workflow-Instance-Id", "abc-123")
                .contentType("text/plain")
                .body(org.hamcrest.Matchers.equalTo("abc-123"));

        verify(client).scheduleNewWorkflow(SimpleWorkflow.class);
    }

    @Test
    void statusOfCompletedWorkflowReturnsSerializedOutputExactly() {
        WorkflowState state = mock(WorkflowState.class);
        when(state.getRuntimeStatus()).thenReturn(WorkflowRuntimeStatus.COMPLETED);
        when(state.getSerializedOutput()).thenReturn("\"Workflow completed\"");
        when(client.getWorkflowState("abc-123", true)).thenReturn(state);

        given().when().get("/workflows/abc-123/status")
                .then()
                .statusCode(200)
                .contentType("text/plain")
                .body(org.hamcrest.Matchers.equalTo("\"Workflow completed\""));
    }

    @Test
    void statusOfRunningWorkflowReturnsStatusName() {
        WorkflowState state = mock(WorkflowState.class);
        when(state.getRuntimeStatus()).thenReturn(WorkflowRuntimeStatus.RUNNING);
        when(client.getWorkflowState(anyString(), anyBoolean())).thenReturn(state);

        given().when().get("/workflows/xyz/status")
                .then()
                .statusCode(200)
                .contentType("text/plain")
                .body(org.hamcrest.Matchers.equalTo("RUNNING"));
    }

    @Test
    void getOnStartIsNotAllowed() {
        given().when().get("/workflows/start").then().statusCode(405);
    }
}
