package com.example.archdemo.project.application.consumebudget;

import com.example.archdemo.timetracking.TimeEntryLoggedEvent;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class TimeEntryLoggedHandler {

    private final ConsumeBudgetUseCase consumeBudgetUseCase;

    TimeEntryLoggedHandler(ConsumeBudgetUseCase consumeBudgetUseCase) {
        this.consumeBudgetUseCase = consumeBudgetUseCase;
    }

    @ApplicationModuleListener
    void on(TimeEntryLoggedEvent event) {
        consumeBudgetUseCase.execute(new ConsumeBudgetCommand(
                event.projectId(),
                event.costAmount(),
                event.costCurrency()
        ));
    }
}
