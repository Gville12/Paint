package modelo;

import java.awt.*;

public class Circulo extends Figura {

    int cx, cy, r;

    public Circulo(int cx, int cy, int r, Color c, boolean relleno) {
        super(c, relleno);
        this.cx = cx;
        this.cy = cy;
        this.r = r;
    }

    public void dibujar(Graphics g) {
        g.setColor(color);
        if (relleno)
            g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
        else
            g.drawOval(cx - r, cy - r, 2 * r, 2 * r);
    }
}