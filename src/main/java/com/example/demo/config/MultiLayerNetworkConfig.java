package com.example.demo.config;


import com.example.demo.service.IrisModelService;
import lombok.RequiredArgsConstructor;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.util.ModelSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.IOException;

@Configuration
@RequiredArgsConstructor
public class MultiLayerNetworkConfig {
    private final IrisModelService irisModelService;
    private final ModelProperties modelProperties;

    @Bean
    public MultiLayerNetwork multiLayerNetwork() throws IOException {
        irisModelService.initModel();

        File modelFile = new File(modelProperties.getModelPath());

        MultiLayerNetwork model = null;
        if(modelFile.exists()) {
            model = ModelSerializer.restoreMultiLayerNetwork(modelFile);
            // ----> 저장된 모델 파일을 읽어와서 객체로 복원(역직렬화)
        }
        irisModelService.setModel(model);
        return model;
    }
}
