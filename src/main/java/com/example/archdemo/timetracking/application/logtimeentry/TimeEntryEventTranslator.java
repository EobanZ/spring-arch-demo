package com.example.archdemo.timetracking.application.logtimeentry;

import com.example.archdemo.timetracking.TimeEntryLoggedEvent;
import com.example.archdemo.timetracking.domain.events.TimeEntryLogged;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Translates the internal domain event {@link TimeEntryLogged} into the public
 * integration event {@link TimeEntryLoggedEvent} that other modules can consume.
 */
@Component
class TimeEntryEventTranslator {

    private final ApplicationEventPublisher publisher;

    TimeEntryEventTranslator(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @ApplicationModuleListener
    void on(TimeEntryLogged event) {
        publisher.publishEvent(new TimeEntryLoggedEvent(
                event.timeEntryId(),
                event.projectId(),
                event.employeeName(),
                event.costAmount(),
                event.costCurrency()
        ));
    }
}
