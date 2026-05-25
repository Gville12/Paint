package modelo;

import java.awt.Color;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FormaDAO {

    public static void guardarDibujo(String nombre, List<Figura> figuras) {
        try {
            Connection conn = Conexion.conectar();

            PreparedStatement psVerificar = conn.prepareStatement(
                    "SELECT COUNT(*) FROM dibujo WHERE nombre=?");
            psVerificar.setString(1, nombre);
            ResultSet rsVerificar = psVerificar.executeQuery();
            rsVerificar.next();
            if (rsVerificar.getInt(1) > 0) {
                System.out.println("Ya existe un dibujo con ese nombre");
                return;
            }

            PreparedStatement psInsertDibujo = conn.prepareStatement(
                    "INSERT INTO dibujo(nombre) VALUES(?)",
                    Statement.RETURN_GENERATED_KEYS);
            psInsertDibujo.setString(1, nombre);
            psInsertDibujo.executeUpdate();

            ResultSet rsGenerados = psInsertDibujo.getGeneratedKeys();
            rsGenerados.next();
            int idDibujo = rsGenerados.getInt(1);

            int ordenActual = 0;
            for (Figura f : figuras) {
                PreparedStatement psFigura = conn.prepareStatement(
                        "INSERT INTO figura(tipo,color,relleno,orden,dibujo_id) VALUES(?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS);
                psFigura.setString(1, f.getClass().getSimpleName());
                psFigura.setString(2, "" + f.color.getRGB());
                psFigura.setBoolean(3, f.relleno);
                psFigura.setInt(4, ordenActual++);
                psFigura.setInt(5, idDibujo);
                psFigura.executeUpdate();

                ResultSet rsFiguraId = psFigura.getGeneratedKeys();
                rsFiguraId.next();
                int idFigura = rsFiguraId.getInt(1);

                if (f instanceof Punto p) {
                    PreparedStatement psPunto = conn.prepareStatement(
                            "INSERT INTO punto VALUES(?,?,?)");
                    psPunto.setInt(1, idFigura);
                    psPunto.setInt(2, p.x);
                    psPunto.setInt(3, p.y);
                    psPunto.executeUpdate();
                }

                if (f instanceof Linea l) {
                    PreparedStatement psLinea = conn.prepareStatement(
                            "INSERT INTO linea VALUES(?,?,?,?,?)");
                    psLinea.setInt(1, idFigura);
                    psLinea.setInt(2, l.x1);
                    psLinea.setInt(3, l.y1);
                    psLinea.setInt(4, l.x2);
                    psLinea.setInt(5, l.y2);
                    psLinea.executeUpdate();
                }

                if (f instanceof Circulo c) {
                    PreparedStatement psCirculo = conn.prepareStatement(
                            "INSERT INTO circulo VALUES(?,?,?,?)");
                    psCirculo.setInt(1, idFigura);
                    psCirculo.setInt(2, c.cx);
                    psCirculo.setInt(3, c.cy);
                    psCirculo.setInt(4, c.r);
                    psCirculo.executeUpdate();
                }

                if (f instanceof PoligonoIrregular pi) {
                    int ordenVertice = 0;
                    for (java.awt.Point pt : pi.vertices) {
                        PreparedStatement psVertice = conn.prepareStatement(
                                "INSERT INTO vertice VALUES(?,?,?,?)");
                        psVertice.setInt(1, idFigura);
                        psVertice.setInt(2, pt.x);
                        psVertice.setInt(3, pt.y);
                        psVertice.setInt(4, ordenVertice++);
                        psVertice.executeUpdate();
                    }
                }

                if (f instanceof PoligonoRegular pr) {
                    PreparedStatement psPoligono = conn.prepareStatement(
                            "INSERT INTO poligono VALUES(?,?,?,?,?,?)");
                    psPoligono.setInt(1, idFigura);
                    psPoligono.setInt(2, pr.centroX);
                    psPoligono.setInt(3, pr.centroY);
                    psPoligono.setInt(4, pr.radio);
                    psPoligono.setInt(5, pr.lados);
                    psPoligono.setBoolean(6, true);
                    psPoligono.executeUpdate();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<Figura> cargarDibujo(String nombre) {
        ArrayList<Figura> listaFiguras = new ArrayList<>();
        try {
            Connection conn = Conexion.conectar();

            PreparedStatement psDibujo = conn.prepareStatement(
                    "SELECT id FROM dibujo WHERE nombre=?");
            psDibujo.setString(1, nombre);
            ResultSet rsDibujo = psDibujo.executeQuery();
            rsDibujo.next();
            int idDibujo = rsDibujo.getInt("id");

            PreparedStatement psFiguras = conn.prepareStatement(
                    "SELECT * FROM figura WHERE dibujo_id=? ORDER BY orden");
            psFiguras.setInt(1, idDibujo);
            ResultSet rsFiguras = psFiguras.executeQuery();

            while (rsFiguras.next()) {
                int idFigura = rsFiguras.getInt("id");
                String tipo = rsFiguras.getString("tipo");
                Color color = new Color(Integer.parseInt(rsFiguras.getString("color")));
                boolean relleno = rsFiguras.getBoolean("relleno");

                if (tipo.equals("Punto")) {
                    PreparedStatement psPunto = conn.prepareStatement(
                            "SELECT * FROM punto WHERE id_figura=?");
                    psPunto.setInt(1, idFigura);
                    ResultSet rsPunto = psPunto.executeQuery();
                    rsPunto.next();
                    listaFiguras.add(new Punto(rsPunto.getInt("x"), rsPunto.getInt("y"), color));
                }

                if (tipo.equals("Linea")) {
                    PreparedStatement psLinea = conn.prepareStatement(
                            "SELECT * FROM linea WHERE id_figura=?");
                    psLinea.setInt(1, idFigura);
                    ResultSet rsLinea = psLinea.executeQuery();
                    rsLinea.next();
                    listaFiguras.add(new Linea(rsLinea.getInt("x1"), rsLinea.getInt("y1"),
                                               rsLinea.getInt("x2"), rsLinea.getInt("y2"), color));
                }

                if (tipo.equals("Circulo")) {
                    PreparedStatement psCirculo = conn.prepareStatement(
                            "SELECT * FROM circulo WHERE id_figura=?");
                    psCirculo.setInt(1, idFigura);
                    ResultSet rsCirculo = psCirculo.executeQuery();
                    rsCirculo.next();
                    listaFiguras.add(new Circulo(rsCirculo.getInt("cx"), rsCirculo.getInt("cy"),
                                                 rsCirculo.getInt("r"), color, relleno));
                }

                if (tipo.equals("PoligonoIrregular")) {
                    PreparedStatement psVertices = conn.prepareStatement(
                            "SELECT * FROM vertice WHERE id_figura=? ORDER BY orden");
                    psVertices.setInt(1, idFigura);
                    ResultSet rsVertices = psVertices.executeQuery();
                    ArrayList<java.awt.Point> puntos = new ArrayList<>();
                    while (rsVertices.next()) {
                        puntos.add(new java.awt.Point(rsVertices.getInt("x"), rsVertices.getInt("y")));
                    }
                    listaFiguras.add(new PoligonoIrregular(puntos, color, relleno));
                }

                if (tipo.equals("PoligonoRegular")) {
                    PreparedStatement psRegular = conn.prepareStatement(
                            "SELECT * FROM poligono WHERE id_figura=?");
                    psRegular.setInt(1, idFigura);
                    ResultSet rsRegular = psRegular.executeQuery();
                    if (rsRegular.next()) {
                        listaFiguras.add(new PoligonoRegular(
                                rsRegular.getInt("cx"),
                                rsRegular.getInt("cy"),
                                rsRegular.getInt("r"),
                                rsRegular.getInt("lados"),
                                color,
                                relleno
                        ));
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return listaFiguras;
    }

    public static ArrayList<String> obtenerDibujos() {
        ArrayList<String> nombres = new ArrayList<>();
        try {
            Connection conn = Conexion.conectar();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT nombre FROM dibujo");
            while (rs.next()) {
                nombres.add(rs.getString("nombre"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return nombres;
    }

    public static void eliminarDibujo(String nombre) {
        try {
            Connection conn = Conexion.conectar();

            PreparedStatement psBuscar = conn.prepareStatement(
                    "SELECT id FROM dibujo WHERE nombre=?");
            psBuscar.setString(1, nombre);
            ResultSet rs = psBuscar.executeQuery();
            if (!rs.next()) return;
            int idDibujo = rs.getInt("id");

            PreparedStatement psDelVertices = conn.prepareStatement(
                    "DELETE FROM vertice WHERE id_figura IN (SELECT id FROM figura WHERE dibujo_id=?)");
            psDelVertices.setInt(1, idDibujo);
            psDelVertices.executeUpdate();

            PreparedStatement psDelPoligonos = conn.prepareStatement(
                    "DELETE FROM poligono WHERE id_figura IN (SELECT id FROM figura WHERE dibujo_id=?)");
            psDelPoligonos.setInt(1, idDibujo);
            psDelPoligonos.executeUpdate();

            PreparedStatement psDelFiguras = conn.prepareStatement(
                    "DELETE FROM figura WHERE dibujo_id=?");
            psDelFiguras.setInt(1, idDibujo);
            psDelFiguras.executeUpdate();

            PreparedStatement psDelDibujo = conn.prepareStatement(
                    "DELETE FROM dibujo WHERE id=?");
            psDelDibujo.setInt(1, idDibujo);
            psDelDibujo.executeUpdate();

        } catch (Exception e) {
            System.err.println("ERROR AL ELIMINAR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}