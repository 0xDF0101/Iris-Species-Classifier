package com.example.demo.dto;

import lombok.Value;

/**
 * 사용자가 입력하는 데이터
 */

@Value // 불변 객체 만들때 사용
public class IrisRequest {
    double sepalLength; // 꽃받침 길이
    double sepalWidth; // 꽃받침 너비
    double petalLength; // 꽃잎 길이
    double petalWidth; // 꽃잎 너비
}
