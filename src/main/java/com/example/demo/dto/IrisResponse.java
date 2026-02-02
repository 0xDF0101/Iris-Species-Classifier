package com.example.demo.dto;

import lombok.Value;

import java.util.Map;

/**
 * 서버가 돌려주는 예측 결과
 */

@Value
public class IrisResponse {
    String predictedSpecies; // 예측된 품종 명
    Map<String, Double> probabilities; // 각 품종별 확률
}
