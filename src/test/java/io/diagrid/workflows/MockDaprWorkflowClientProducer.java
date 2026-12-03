package io.diagrid.workflows;

import static org.mockito.Mockito.mock;

import io.dapr.workflows.client.DaprWorkflowClient;
import io.quarkus.arc.profile.IfBuildProfile;
import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Alternative;
import jakarta.inject.Singleton;
import jakarta.enterprise.inject.Produces;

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
    @IfBuildProfile("test")
    DaprWorkflowClient client() {
        return MOCK;
    }
}
