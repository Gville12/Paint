package modelo;

import java.io.FileWriter;
import java.util.ArrayList;

public class ExportadorSVG {

    public static void exportar(String ruta, ArrayList<Figura> figuras) {
        try {
            FileWriter fw = new FileWriter(ruta);
            fw.write("""
                <svg xmlns="http://www.w3.org/2000/svg"
                     width="1200"
                     height="900">
            """);

            for (Figura f : figuras) {
                if (f instanceof Punto p) {
                    fw.write(String.format(
                        "<circle cx='%d' cy='%d' r='3' fill='%s' />\n",
                        p.x, p.y, colorHex(p.color)
                    ));
                }

                if (f instanceof Linea l) {
                    fw.write(String.format(
                        "<line x1='%d' y1='%d' x2='%d' y2='%d' stroke='%s' stroke-width='2'/>\n",
                        l.x1, l.y1, l.x2, l.y2, colorHex(l.color)
                    ));
                }

                if (f instanceof Circulo c) {
                    String fill = c.relleno ? colorHex(c.color) : "none";
                    fw.write(String.format(
                        "<circle cx='%d' cy='%d' r='%d' stroke='%s' fill='%s'/>\n",
                        c.cx, c.cy, c.r, colorHex(c.color), fill
                    ));
                }

                if (f instanceof PoligonoRegular pr) {
                    int lados = pr.lados;
                    String puntos = "";
                    for (int i = 0; i < lados; i++) {
                        double ang = 2 * Math.PI * i / lados;
                        int x = (int)(pr.centroX + pr.radio * Math.cos(ang));
                        int y = (int)(pr.centroY + pr.radio * Math.sin(ang));
                        puntos += x + "," + y + " ";
                    }
                    String fill = pr.relleno ? colorHex(pr.color) : "none";
                    fw.write(String.format(
                        "<polygon points='%s' stroke='%s' fill='%s'/>\n",
                        puntos, colorHex(pr.color), fill
                    ));
                }

                if (f instanceof PoligonoIrregular pi) {
                    String puntos = "";
                    for (java.awt.Point pt : pi.vertices) {
                        puntos += pt.x + "," + pt.y + " ";
                    }
                    String fill = pi.relleno ? colorHex(pi.color) : "none";
                    fw.write(String.format(
                        "<polygon points='%s' stroke='%s' fill='%s'/>\n",
                        puntos, colorHex(pi.color), fill
                    ));
                }
            }

            fw.write("</svg>");
            fw.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String colorHex(java.awt.Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}