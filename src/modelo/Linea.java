package modelo;

import java.awt.*;

public class Linea extends Figura {

    int x1, y1, x2, y2;

    public Linea(int x1, int y1, int x2, int y2, Color c) {
        super(c, false);
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    public void dibujar(Graphics g) {
        g.setColor(color);
        g.drawLine(x1, y1, x2, y2);
    }
}