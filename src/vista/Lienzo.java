package vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import modelo.*;

public class Lienzo extends JPanel {

    int coordX1, coordY1;
    boolean primerClickListo = true;
    public ArrayList<Figura> figuras = new ArrayList<>();
    public VentanaPrincipal referenciaVentana;
    int posRatonX = -1;
    int posRatonY = -1;
    int toleranciaCierre = 12;
    ArrayList<Point> puntosPoligono = new ArrayList<>();
    Figura figuraPreview = null;

    public Lienzo() {
        setBackground(Color.WHITE);
    }

    public void establecerVentana(VentanaPrincipal v) {
        this.referenciaVentana = v;
    }

    public void procesarClick(MouseEvent ev) {
        if (referenciaVentana == null) return;

        String tipoFigura = referenciaVentana.cajaFiguras.getSelectedItem().toString();
        int xRaton = ev.getX();
        int yRaton = ev.getY();

        if (tipoFigura.equals("Punto")) {
            figuras.add(new Punto(xRaton, yRaton, referenciaVentana.colorSeleccionado));
        } else if (tipoFigura.equals("Linea")) {
            if (primerClickListo) {
                coordX1 = xRaton;
                coordY1 = yRaton;
                primerClickListo = false;
            } else {
                figuras.add(new Linea(coordX1, coordY1, xRaton, yRaton, referenciaVentana.colorSeleccionado));
                figuraPreview = null;
                primerClickListo = true;
            }
        } else if (tipoFigura.equals("Circulo")) {
            if (primerClickListo) {
                coordX1 = xRaton;
                coordY1 = yRaton;
                primerClickListo = false;
            } else {
                int radio = (int) Math.sqrt(Math.pow(xRaton - coordX1, 2) + Math.pow(yRaton - coordY1, 2));
                figuras.add(new Circulo(coordX1, coordY1, radio, referenciaVentana.colorSeleccionado, referenciaVentana.rellenoActivo));
                figuraPreview = null;
                primerClickListo = true;
            }
        } else if (tipoFigura.equals("Poligono Regular")) {
            if (primerClickListo) {
                coordX1 = xRaton;
                coordY1 = yRaton;
                primerClickListo = false;
            } else {
                int radio = (int) Math.sqrt(Math.pow(xRaton - coordX1, 2) + Math.pow(yRaton - coordY1, 2));
                figuras.add(new PoligonoRegular(coordX1, coordY1, radio, referenciaVentana.controlLados.getValue(),
                        referenciaVentana.colorSeleccionado, referenciaVentana.rellenoActivo));
                figuraPreview = null;
                primerClickListo = true;
            }
        } else if (tipoFigura.equals("Poligono Irregular")) {
            if (!puntosPoligono.isEmpty()) {
                Point primerPunto = puntosPoligono.get(0);
                if (distanciaEntrePuntos(xRaton, yRaton, primerPunto.x, primerPunto.y) < toleranciaCierre && puntosPoligono.size() > 2) {
                    figuras.add(new PoligonoIrregular(new ArrayList<>(puntosPoligono),
                            referenciaVentana.colorSeleccionado, referenciaVentana.rellenoActivo));
                    puntosPoligono.clear();
                    figuraPreview = null;
                    posRatonX = -1;
                    posRatonY = -1;
                } else {
                    puntosPoligono.add(new Point(xRaton, yRaton));
                }
            } else {
                puntosPoligono.add(new Point(xRaton, yRaton));
            }
        }
        repaint();
    }

    public void procesarMovimiento(MouseEvent ev) {
        if (referenciaVentana == null) return;

        String tipoFigura = referenciaVentana.cajaFiguras.getSelectedItem().toString();
        posRatonX = ev.getX();
        posRatonY = ev.getY();

        if (!primerClickListo && tipoFigura.equals("Linea")) {
            figuraPreview = new Linea(coordX1, coordY1, posRatonX, posRatonY, referenciaVentana.colorSeleccionado);
        } else if (!primerClickListo && tipoFigura.equals("Circulo")) {
            int radio = (int) Math.sqrt(Math.pow(posRatonX - coordX1, 2) + Math.pow(posRatonY - coordY1, 2));
            figuraPreview = new Circulo(coordX1, coordY1, radio, referenciaVentana.colorSeleccionado, false);
        } else if (!primerClickListo && tipoFigura.equals("Poligono Regular")) {
            int radio = (int) Math.sqrt(Math.pow(posRatonX - coordX1, 2) + Math.pow(posRatonY - coordY1, 2));
            figuraPreview = new PoligonoRegular(coordX1, coordY1, radio, referenciaVentana.controlLados.getValue(),
                    referenciaVentana.colorSeleccionado, referenciaVentana.rellenoActivo);
        }
        repaint();
    }

    private double distanciaEntrePuntos(int xa, int ya, int xb, int yb) {
        return Math.sqrt(Math.pow(xb - xa, 2) + Math.pow(yb - ya, 2));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (Figura f : figuras) {
            f.dibujar(g);
        }

        if (figuraPreview != null) {
            figuraPreview.dibujar(g);
        }

        for (int i = 0; i < puntosPoligono.size() - 1; i++) {
            g.setColor(referenciaVentana.colorSeleccionado);
            g.drawLine(puntosPoligono.get(i).x, puntosPoligono.get(i).y,
                       puntosPoligono.get(i + 1).x, puntosPoligono.get(i + 1).y);
        }

        if (referenciaVentana != null
                && referenciaVentana.cajaFiguras.getSelectedItem().toString().equals("Poligono Irregular")
                && !puntosPoligono.isEmpty()) {
            g.setColor(referenciaVentana.colorSeleccionado);
            Point ultimo = puntosPoligono.get(puntosPoligono.size() - 1);
            if (posRatonX != -1 && posRatonY != -1) {
                g.drawLine(ultimo.x, ultimo.y, posRatonX, posRatonY);
            }
        }
    }
}