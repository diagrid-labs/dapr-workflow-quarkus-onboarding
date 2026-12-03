package io.diagrid.workflows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.slf4j.Logger;

import io.dapr.durabletask.Task;

import io.dapr.workflows.WorkflowContext;
import io.diagrid.workflows.activities.FirstActivity;

class SimpleWorkflowTest {

    @Test
    @SuppressWarnings("unchecked")
    void callsFirstActivityThenCompletesWithFixedOutput() {
        WorkflowContext ctx = mock(WorkflowContext.class);
        Logger logger = mock(Logger.class);
        Task<Void> activityTask = mock(Task.class);
        when(ctx.getInstanceId()).thenReturn("instance-1");
        when(ctx.getLogger()).thenReturn(logger);
        when(ctx.callActivity(FirstActivity.class.getName())).thenReturn(activityTask);

        new SimpleWorkflow().create().run(ctx);

        InOrder order = inOrder(ctx, activityTask);
        order.verify(ctx).callActivity("io.diagrid.workflows.activities.FirstActivity");
        order.verify(activityTask).await();
        order.verify(ctx).complete("Workflow completed");
        // No other activity is scheduled and nothing else is completed.
        org.mockito.Mockito.verify(ctx, org.mockito.Mockito.never()).callActivity(any(), any());
        org.mockito.Mockito.verify(ctx, org.mockito.Mockito.times(1)).complete(any());
        verifyNoMoreInteractions(activityTask);
    }
}
