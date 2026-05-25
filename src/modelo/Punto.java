package modelo;

import java.awt.*;

public class Punto extends Figura {

    int x, y;

    public Punto(int x, int y, Color c) {
        super(c, false);
        this.x = x;
        this.y = y;
    }

    public void dibujar(Graphics g) {
        g.setColor(color);
        g.fillOval(x, y, 5, 5);
    }
}