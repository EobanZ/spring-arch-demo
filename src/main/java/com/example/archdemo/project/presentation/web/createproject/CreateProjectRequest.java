package com.example.archdemo.project.presentation.web.createproject;

import java.math.BigDecimal;

public record CreateProjectRequest(String name, String client, BigDecimal budgetAmount, String budgetCurrency) {
}
