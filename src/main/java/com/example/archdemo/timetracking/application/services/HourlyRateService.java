package com.example.archdemo.timetracking.application.services;

import com.example.archdemo.timetracking.domain.HourlyRate;

public interface HourlyRateService {

    HourlyRate getRate(String employeeName);
}
