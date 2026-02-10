package edu.masanz.da.dcrof.dao;

import edu.masanz.da.dcrof.djl.ObjectDetection;
import edu.masanz.da.dcrof.dto.ObjetoDetectado;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ObjDetDao {

    public static List<String> getNombresObjetosDetectados() {
        List<ObjetoDetectado> objetosDetectados = ObjectDetection.objetosDetectados;
        List<String> lista = new ArrayList<>();
        // TODO: getNombresObjetosDetectados()
        return lista;
    }

    public static List<ObjetoDetectado> getObjetosDetectados(int id) {
        List<ObjetoDetectado> objetosDetectados = ObjectDetection.objetosDetectados;
        List<ObjetoDetectado> lista = new ArrayList<>();
        // TODO: getObjetosDetectados(int id)
        return lista;
    }

    public static List<ObjetoDetectado> getObjetosDetectados(String clase) {
        List<ObjetoDetectado> objetosDetectados = ObjectDetection.objetosDetectados;
        List<ObjetoDetectado> lista = new ArrayList<>();
        // TODO: getObjetosDetectados(String clase)
        return lista;
    }

    public static List<String> getNombresClasesDetectadas() {
        List<ObjetoDetectado> objetosDetectados = ObjectDetection.objetosDetectados;
        List<String> lista = new ArrayList<>();
        // TODO: getNombresClasesDetectadas()
        return lista;
    }

}
