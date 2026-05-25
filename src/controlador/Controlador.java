package controlador;

import java.awt.event.*;
import vista.Lienzo;

public class Controlador extends MouseAdapter implements MouseMotionListener {

    private Lienzo lienzoRef;

    public Controlador(Lienzo l) {
        this.lienzoRef = l;
    }

    @Override
    public void mouseClicked(MouseEvent ev) {
        lienzoRef.procesarClick(ev);
    }

    @Override
    public void mouseMoved(MouseEvent ev) {
        lienzoRef.procesarMovimiento(ev);
    }
}