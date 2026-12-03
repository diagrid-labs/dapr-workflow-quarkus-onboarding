package io.diagrid.workflows.activities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import io.diagrid.workflows.services.CounterService;
import io.dapr.workflows.WorkflowActivityContext;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
class FirstActivityTest {

    @Inject
    FirstActivity activity;

    @Inject
    CounterService counterService;

    @Test
    void returnsNullAndIncrementsCounterByOnePerRun() {
        WorkflowActivityContext ctx = org.mockito.Mockito.mock(WorkflowActivityContext.class);
        int before = counterService.getCounter();

        assertNull(activity.run(ctx));
        assertEquals(before + 1, counterService.getCounter());

        assertNull(activity.run(ctx));
        assertEquals(before + 2, counterService.getCounter());
    }
}
