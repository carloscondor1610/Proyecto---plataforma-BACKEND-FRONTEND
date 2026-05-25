package com.company.project.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WorkflowEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public void publishSpringEvent(Object event) {
        applicationEventPublisher.publishEvent(event);
    }
}
