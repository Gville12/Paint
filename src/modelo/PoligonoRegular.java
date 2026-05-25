package modelo;

import java.awt.*;

public class PoligonoRegular extends Figura {

    int centroX, centroY, radio, lados;

    public PoligonoRegular(int cx, int cy, int r, int lados, Color c, boolean relleno) {
        super(c, relleno);
        this.centroX = cx;
        this.centroY = cy;
        this.radio = r;
        this.lados = lados;
    }

    public void dibujar(Graphics g) {
        int[] xs = new int[lados];
        int[] ys = new int[lados];

        for (int i = 0; i < lados; i++) {
            double ang = 2 * Math.PI * i / lados;
            xs[i] = (int)(centroX + radio * Math.cos(ang));
            ys[i] = (int)(centroY + radio * Math.sin(ang));
        }

        g.setColor(color);
        if (relleno)
            g.fillPolygon(xs, ys, lados);
        else
            g.drawPolygon(xs, ys, lados);
    }
}