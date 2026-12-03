package io.diagrid.workflows;

import static org.mockito.Mockito.mock;

import io.dapr.workflows.client.DaprWorkflowClient;
import io.quarkus.arc.properties.IfBuildProperty;
import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Alternative;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;


/**
 * Replaces the quarkus-dapr DaprWorkflowClient with a Mockito mock so the HTTP layer
 * can be tested without a Dapr sidecar.
 */
public class MockDaprWorkflowClientProducer {

    static final DaprWorkflowClient MOCK = mock(DaprWorkflowClient.class);

    @Produces
    @Singleton
    @Alternative
    @Priority(1)
    @IfBuildProperty(name = "app.mock-dapr-client", stringValue = "true")
    DaprWorkflowClient client() {
        return MOCK;
    }
}
