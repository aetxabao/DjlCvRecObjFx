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
        for (ObjetoDetectado od : objetosDetectados) {
            lista.add(od.toString());
        }
        return lista;
    }

    public static List<ObjetoDetectado> getObjetosDetectados(int id) {
        List<ObjetoDetectado> objetosDetectados = ObjectDetection.objetosDetectados;
        List<ObjetoDetectado> lista = new ArrayList<>();
        for (ObjetoDetectado od : objetosDetectados) {
            if (od.id == id) {
                lista.add(od);
            }
        }
        return lista;
    }

    public static List<ObjetoDetectado> getObjetosDetectados(String clase) {
        List<ObjetoDetectado> objetosDetectados = ObjectDetection.objetosDetectados;
        List<ObjetoDetectado> lista = new ArrayList<>();
        for (ObjetoDetectado od : objetosDetectados) {
            if (od.clase.equalsIgnoreCase(clase)) {
                lista.add(od);
            }
        }
        return lista;
    }

    public static List<String> getNombresClasesDetectadas() {
        List<ObjetoDetectado> objetosDetectados = ObjectDetection.objetosDetectados;
        List<String> lista = new ArrayList<>();
        Map<String, Integer> mapaClases = new HashMap<>();
        for (ObjetoDetectado od : objetosDetectados) {
            String clase = od.clase;
            if (mapaClases.containsKey(clase)) {
                mapaClases.put(clase, mapaClases.get(clase) + 1);
            } else {
                mapaClases.put(clase, 1);
            }
        }
        for (Map.Entry<String, Integer> entry : mapaClases.entrySet()) {
            String clase = entry.getKey();
            int count = entry.getValue();
            lista.add(clase + " (" + count + ")");
        }
        return lista;
    }

}
