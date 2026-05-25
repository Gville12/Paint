package modelo;

import java.awt.*;

public abstract class Figura {
    public Color color;
    public boolean relleno;

    public Figura(Color c, boolean r) {
        color = c;
        relleno = r;
    }

    public abstract void dibujar(Graphics g);
}