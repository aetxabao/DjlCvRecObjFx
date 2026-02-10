/*
 * Copyright 2019 Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"). You may not use this file except in compliance
 * with the License. A copy of the License is located at
 *
 * http://aws.amazon.com/apache2.0/
 *
 * or in the "license" file accompanying this file. This file is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES
 * OR CONDITIONS OF ANY KIND, either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */
package edu.masanz.da.dcrof.djl;

import ai.djl.Application;
import ai.djl.ModelException;
import ai.djl.inference.Predictor;
import ai.djl.modality.Classifications;
import ai.djl.modality.cv.Image;
import ai.djl.modality.cv.ImageFactory;
import ai.djl.modality.cv.output.BoundingBox;
import ai.djl.modality.cv.output.DetectedObjects;
import ai.djl.modality.cv.translator.YoloV5Translator;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ZooModel;
import ai.djl.training.util.ProgressBar;
import ai.djl.translate.TranslateException;
import edu.masanz.da.dcrof.dto.ObjetoDetectado;
import edu.masanz.da.dcrof.dto.Rect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * An example of inference using an object detection model.
 *
 * <p>See this
 * <a href="https://github.com/deepjavalibrary/djl/blob/master/examples/docs/object_detection.md">doc</a>
 * for information about this example.
 */
public final class ObjectDetection {

    private static final Logger logger = LoggerFactory.getLogger(ObjectDetection.class);

    public static double threshold = 0.4;
    public static String inputImagePath;
    public static String outputImagePath;

    public static Image imageDjl;

    public static DetectedObjects detection;
    public static List<ObjetoDetectado> objetosDetectados = new ArrayList<>();

    private ObjectDetection() {}

    public static void main(String[] args) throws IOException, ModelException, TranslateException {
        String pathSrc = "imgs/src/trafico1.png";
        List<ObjetoDetectado> objetosDetectados = getObjetosDetectados(pathSrc);

        for (ObjetoDetectado objetosDetectado : objetosDetectados) {
            logger.info("Objeto detectado: {}", objetosDetectado.desc());
        }

        String pathDst = "imgs/dst/detected-trafico1.jpg";
        saveBoundingBoxImage(pathDst);
    }

    public static List<ObjetoDetectado> getObjetosDetectados(String pathImageSrc) throws IOException, ModelException, TranslateException {
        inputImagePath = pathImageSrc;
        Path imageFilePath = Paths.get(pathImageSrc);
        imageDjl = ImageFactory.getInstance().fromFile(imageFilePath);

        predict(imageDjl);

        ObjetoDetectado.reset();
        objetosDetectados = new ArrayList<>();

        for (Classifications.Classification item : detection.items()) {
            String className = item.getClassName();
            double probability = item.getProbability();
            Rect rect = new Rect();
            BoundingBox bb = ((DetectedObjects.DetectedObject) item).getBoundingBox();
            rect.setPointSize(bb.getBounds().getX(), bb.getBounds().getY(), bb.getBounds().getWidth(), bb.getBounds().getHeight());

            ObjetoDetectado od = new ObjetoDetectado(className, probability, rect);
            objetosDetectados.add(od);

            //logger.info("Objeto detectado: {}", od);
        }

        return objetosDetectados;
    }

    public static void predict(Image img) throws IOException, ModelException, TranslateException {

        System.out.println(ai.djl.engine.Engine.getAllEngines());

        Criteria<Image, DetectedObjects> criteria = Criteria.builder()
                .setTypes(Image.class, DetectedObjects.class)
                .optModelUrls("djl://ai.djl.pytorch/yolov8n")
                .optArgument("rescale", true)
                .optArgument("threshold", threshold)
                .optProgress(new ProgressBar())
                .build();

        try (ZooModel<Image, DetectedObjects> model = criteria.loadModel();
             Predictor<Image, DetectedObjects> predictor = model.newPredictor()) {
            detection = predictor.predict(img);
        }
    }

    private static void saveBoundingBoxImage(String pathImageDst) throws IOException {
        outputImagePath = pathImageDst;
        Path imageFilePath = Paths.get(pathImageDst);

        imageDjl.drawBoundingBoxes(detection);

        // OpenJDK can't save jpg with alpha channel
        imageDjl.save(Files.newOutputStream(imageFilePath), "png");
        //logger.info("Detected objects image has been saved in: {}", outputImagePath);
    }

}