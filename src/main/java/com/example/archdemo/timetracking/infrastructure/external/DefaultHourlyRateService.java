package com.example.archdemo.timetracking.infrastructure.external;

import com.example.archdemo.timetracking.application.services.HourlyRateService;
import com.example.archdemo.timetracking.domain.HourlyRate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
class DefaultHourlyRateService implements HourlyRateService {

    @Override
    public HourlyRate getRate(String employeeName) {
        // In a real app: calls an external HR/payroll service via REST/gRPC
        // For demo: returns a hardcoded rate
        return new HourlyRate(new BigDecimal("150"), "CHF");
    }
}
