package modelo;

import java.awt.*;
import java.util.ArrayList;

public class PoligonoIrregular extends Figura {

    ArrayList<Point> vertices;

    public PoligonoIrregular(ArrayList<Point> puntos, Color c, boolean relleno) {
        super(c, relleno);
        this.vertices = puntos;
    }

    @Override
    public void dibujar(Graphics g) {
        g.setColor(color);
        int n = vertices.size();
        if (n < 2) return;

        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int idx = 0; idx < n; idx++) {
            xs[idx] = vertices.get(idx).x;
            ys[idx] = vertices.get(idx).y;
        }

        if (relleno && n > 2)
            g.fillPolygon(xs, ys, n);
        else
            g.drawPolygon(xs, ys, n);
    }
}