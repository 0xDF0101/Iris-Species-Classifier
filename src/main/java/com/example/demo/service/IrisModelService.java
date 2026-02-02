package com.example.demo.service;

import com.example.demo.config.ModelProperties;
import com.example.demo.dto.IrisRequest;
import com.example.demo.dto.IrisResponse;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.deeplearning4j.datasets.iterator.impl.IrisDataSetIterator;
import org.deeplearning4j.nn.conf.MultiLayerConfiguration;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.nn.weights.WeightInit;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.dataset.api.iterator.DataSetIterator;
import org.nd4j.linalg.factory.Nd4j;
import org.nd4j.linalg.learning.config.Sgd;
import org.nd4j.linalg.lossfunctions.LossFunctions;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class IrisModelService {
    private final ModelProperties modelProperties;

    @Setter
    private MultiLayerNetwork model;

    /**
     * 중복 학습 방지를 위한 이벤트 리스너
     * 애플리케이션 구동이 완료된 시점에 자동으로 호출됨
     * @throws IOException
     */
//    @EventListener(ApplicationReadyEvent.class)
    // ---> MultiLayerNetwork Bean이 등록되면서 자동으로 호출이 됨
    public void initModel() throws IOException {
        File modelFile = new File(modelProperties.getModelPath());

        if(modelFile.exists()) {
            log.info("학습된 모델이 이미 존재합니다. 자동 학습을 건너뜁니다.");
            return;
        }

        log.info("모델 파일이 없습니다. 학습을 시작합니다 ... ");
        trainAndSaveModel();
    }

    private void trainAndSaveModel() throws IOException {
        DataSetIterator trainIter = new IrisDataSetIterator(150, 150);

        MultiLayerConfiguration conf = new NeuralNetConfiguration.Builder()
                .seed(123)
                .activation(Activation.RELU) // 활성화 함수
                .weightInit(WeightInit.XAVIER)
                .updater(new Sgd(0.1)) // 학습률
                .list()
                .layer(new DenseLayer.Builder().nIn(4).nOut(10).build())
                .layer(new OutputLayer.Builder(LossFunctions.LossFunction.NEGATIVELOGLIKELIHOOD)
                        .activation(Activation.SOFTMAX)
                        .nIn(10).nOut(3).build())
                .build();

        model = new MultiLayerNetwork(conf);
        model.init();

        for(int i = 0; i < 300; i++) {
            model.fit(trainIter);
        }


        ModelSerializer.writeModel(model, new File(modelProperties.getModelPath()), true);
        log.info("모델 학습 및 저장이 완료되었습니다. : {}", modelProperties.getModelPath());

    }

    public IrisResponse predict(IrisRequest request) {

        INDArray input = Nd4j.create(
                new double[] {request.getSepalLength(), request.getSepalWidth(), request.getPetalLength(), request.getPetalWidth()},
                new int[]{1, 4}
        );

        INDArray output = model.output(input);

        log.info("확률 분포 : {}", output);

        int predictedClass = Nd4j.argMax(output, 1).getInt(0);

        // 원래 이 순서임
        String[] speciesNames = {"Setosa", "Versicolor", "Virginica"};
        Map<String, Double> probabilities = new HashMap<>();

        probabilities.put(speciesNames[0], output.getDouble(0));
        probabilities.put(speciesNames[1], output.getDouble(1));
        probabilities.put(speciesNames[2], output.getDouble(2));

        String result = speciesNames[predictedClass];

        return new IrisResponse(result, probabilities);
    }

}
