package com.example.atm.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class CostEstimator {

    private static final double MIN_COST = 0.5;
    private static final double MAX_COST = 8.0;

    public double estimate() {
        return ThreadLocalRandom.current().nextDouble(MIN_COST, MAX_COST);
    }
}
