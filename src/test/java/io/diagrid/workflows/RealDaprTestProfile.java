package io.diagrid.workflows;

import java.util.Map;

import io.quarkus.test.junit.QuarkusTestProfile;

/**
 * Runs the app against a real Dapr runtime started by the quarkus-dapr dev services,
 * with the real DaprWorkflowClient and the extension's workflow registration.
 *
 * The daprd tag comes from env DAPR_IMAGE_TAG (default 1.19.2, set by the shared CI
 * workflow). The dashboard dev service (and its Postgres) is off: neither image can be
 * pinned. The extension can't configure the placement and scheduler images, so
 * they stay on its default.
 */
public class RealDaprTestProfile implements QuarkusTestProfile {

    static final String DAPR_IMAGE_TAG = System.getenv().getOrDefault("DAPR_IMAGE_TAG", "1.19.2");

    @Override
    public Map<String, String> getConfigOverrides() {
        return Map.of(
                "app.mock-dapr-client", "false",
                "quarkus.dapr.devservices.enabled", "true",
                "quarkus.dapr.workflow.enabled", "true",
                "quarkus.dapr.devservices.dashboard.enabled", "false",
                "quarkus.dapr.devservices.daprd-image", "daprio/daprd:" + DAPR_IMAGE_TAG);
    }
}
