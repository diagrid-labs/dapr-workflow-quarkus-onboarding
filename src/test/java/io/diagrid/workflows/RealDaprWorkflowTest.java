package io.diagrid.workflows;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.response.Response;

/**
 * Starts SimpleWorkflow through the real HTTP endpoint against a real daprd and checks it
 * completes with the expected output.
 */
@QuarkusTest
@TestProfile(RealDaprTestProfile.class)
class RealDaprWorkflowTest {

    static final Duration TIMEOUT = Duration.ofSeconds(90);

    @Test
    void workflowRunsToCompletionOnARealDaprRuntime() throws InterruptedException {
        Instant deadline = Instant.now().plus(TIMEOUT);

        // The sidecar and the workflow runtime may need a moment after the app is up,
        // so retry the start until the workflow is scheduled.
        String instanceId = null;
        while (instanceId == null) {
            try {
                Response start = given().when().post("/workflows/start");
                if (start.statusCode() == 202) {
                    instanceId = start.getHeader("Workflow-Instance-Id");
                }
            } catch (RuntimeException e) {
                // not ready yet
            }
            if (instanceId == null) {
                if (Instant.now().isAfter(deadline)) {
                    fail("The workflow could not be scheduled within " + TIMEOUT);
                }
                Thread.sleep(1000);
            }
        }

        String body = "";
        while (Instant.now().isBefore(deadline)) {
            Response status = given().when().get("/workflows/" + instanceId + "/status");
            if (status.statusCode() == 200) {
                body = status.asString();
                if (!body.equals("RUNNING") && !body.equals("PENDING")) {
                    break;
                }
            }
            Thread.sleep(500);
        }
        assertEquals("\"Workflow completed\"", body, "Workflow " + instanceId + " output");
    }
}
