package com.company.project.event;

import com.company.project.domain.WorkflowExecutedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
public class WorkflowExecutedEventListener {

    @Async("applicationTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleWorkflowExecuted(WorkflowExecutedEvent event) {
        log.info("WorkflowExecutedEvent: workflowId={}, executionId={}, status={}, occurredAt={}",
                event.workflowId(), event.executionId(), event.status(), event.occurredAt());
    }
}