package vista;

import controlador.Controlador;
import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {

    public Lienzo areaDibujo;
    public JComboBox<String> cajaFiguras;
    public JSlider controlLados;
    public JLabel textoLados;
    public JButton botonColor;
    public JCheckBox rellenoCheck;
    public JComboBox<String> listaDibujos;
    public JButton guardarBtn;
    public JButton limpiarBtn;
    public JButton eliminarBtn;
    public JButton exportarBtn;

    public Color colorSeleccionado = Color.BLACK;
    public boolean rellenoActivo = false;

    public VentanaPrincipal() {
        setTitle("Paint MVC");
        setSize(1200, 900);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        areaDibujo = new Lienzo();
        areaDibujo.establecerVentana(this);
        add(areaDibujo, BorderLayout.CENTER);

        Controlador gestor = new Controlador(areaDibujo);
        areaDibujo.addMouseListener(gestor);
        areaDibujo.addMouseMotionListener(gestor);

        JPanel panelSuperior = new JPanel();

        cajaFiguras = new JComboBox<>(new String[]{
                "Punto",
                "Linea",
                "Circulo",
                "Poligono Regular",
                "Poligono Irregular"
        });

        controlLados = new JSlider(3, 12, 5);
        controlLados.setMajorTickSpacing(1);
        controlLados.setPaintTicks(true);
        controlLados.setPaintLabels(true);

        textoLados = new JLabel("Lados:");

        botonColor = new JButton("Color");
        rellenoCheck = new JCheckBox("Relleno");
        guardarBtn = new JButton("Guardar");
        limpiarBtn = new JButton("Limpiar");
        eliminarBtn = new JButton("Eliminar dibujo");
        exportarBtn = new JButton("Exportar SVG");
        listaDibujos = new JComboBox<>();

        exportarBtn.addActionListener(e -> {
            JFileChooser seleccionador = new JFileChooser();
            int respuesta = seleccionador.showSaveDialog(null);
            if (respuesta == JFileChooser.APPROVE_OPTION) {
                String rutaArchivo = seleccionador.getSelectedFile().getAbsolutePath();
                if (!rutaArchivo.endsWith(".svg")) {
                    rutaArchivo += ".svg";
                }
                modelo.ExportadorSVG.exportar(rutaArchivo, areaDibujo.figuras);
                JOptionPane.showMessageDialog(null, "SVG exportado correctamente");
            }
        });

        eliminarBtn.addActionListener(e -> {
            String nombreSel = (String) listaDibujos.getSelectedItem();
            if (nombreSel != null) {
                modelo.FormaDAO.eliminarDibujo(nombreSel);
                listaDibujos.removeItem(nombreSel);
                areaDibujo.figuras.clear();
                areaDibujo.repaint();
            }
        });

        limpiarBtn.addActionListener(e -> {
            areaDibujo.figuras.clear();
            areaDibujo.repaint();
        });

        botonColor.addActionListener(e -> {
            Color nuevoColor = JColorChooser.showDialog(null, "Selecciona color", colorSeleccionado);
            if (nuevoColor != null) {
                colorSeleccionado = nuevoColor;
            }
        });

        rellenoCheck.addActionListener(e -> {
            rellenoActivo = rellenoCheck.isSelected();
        });

        cajaFiguras.addActionListener(e -> {
            String tipoActual = cajaFiguras.getSelectedItem().toString();
            boolean esRegular = tipoActual.equals("Poligono Regular");
            controlLados.setVisible(esRegular);
            textoLados.setVisible(esRegular);
        });

        controlLados.setVisible(false);
        textoLados.setVisible(false);

        guardarBtn.addActionListener(e -> {
            String nombre = JOptionPane.showInputDialog("Nombre dibujo");
            if (nombre == null || nombre.isBlank()) {
                return;
            }
            modelo.FormaDAO.guardarDibujo(nombre, areaDibujo.figuras);
            refrescarLista();
        });

        listaDibujos.addActionListener(e -> {
            String nombreSel = (String) listaDibujos.getSelectedItem();
            if (nombreSel != null) {
                areaDibujo.figuras = modelo.FormaDAO.cargarDibujo(nombreSel);
                areaDibujo.repaint();
            }
        });

        panelSuperior.add(cajaFiguras);
        panelSuperior.add(textoLados);
        panelSuperior.add(controlLados);
        panelSuperior.add(botonColor);
        panelSuperior.add(rellenoCheck);
        panelSuperior.add(guardarBtn);
        panelSuperior.add(limpiarBtn);
        panelSuperior.add(eliminarBtn);
        panelSuperior.add(exportarBtn);
        panelSuperior.add(new JLabel("Dibujos:"));
        panelSuperior.add(listaDibujos);

        add(panelSuperior, BorderLayout.NORTH);

        refrescarLista();
        setVisible(true);
    }

    public void refrescarLista() {
        listaDibujos.removeAllItems();
        for (String nombre : modelo.FormaDAO.obtenerDibujos()) {
            listaDibujos.addItem(nombre);
        }
    }
}