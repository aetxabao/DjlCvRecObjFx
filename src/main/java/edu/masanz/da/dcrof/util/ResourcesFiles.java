package edu.masanz.da.dcrof.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ResourcesFiles {


    public static List<String> load(String fileName) {
        List<String> list = new ArrayList<>();
        try {
            InputStream is = ResourcesFiles.class.getClassLoader().getResourceAsStream(fileName);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                list.add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void main(String[] args) {
        List<String> lista = ResourcesFiles.load("classes-en.txt");
        for (String s : lista) {
            System.out.println(s);
        }
    }

}