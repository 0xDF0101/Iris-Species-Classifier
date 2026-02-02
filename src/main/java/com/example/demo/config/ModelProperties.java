package com.example.demo.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 얘를 내가 따로 생성하는게 맞는지 모르겠음
 */

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "iris")
public class ModelProperties {
    private String modelPath;
    // ---> properties에 의해서 초기화됨
}
