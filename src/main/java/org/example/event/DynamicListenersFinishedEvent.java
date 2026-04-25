package org.example.event;

import org.springframework.context.ApplicationEvent;

public class DynamicListenersFinishedEvent extends ApplicationEvent {
    
    public DynamicListenersFinishedEvent(Object source) {
        super(source);
    }
}
