package com.faultline.service;

import com.faultline.dto.ExperimentRequest;
import com.faultline.dto.ExperimentResult;
import com.faultline.enums.ExperimentType;

public interface ExperimentRunner {

    ExperimentType getType();

    ExperimentResult execute(ExperimentRequest request);
}