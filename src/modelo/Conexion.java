package modelo;

import java.sql.*;

public class Conexion {

    public static Connection conectar() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/?useSSL=false", "root", "");
            Statement st = con.createStatement();
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS paint");
            st.executeUpdate("USE paint");

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS dibujo(
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nombre VARCHAR(100)
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS figura(
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    tipo VARCHAR(50),
                    color VARCHAR(20),
                    relleno BOOLEAN,
                    orden INT,
                    dibujo_id INT
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS punto(
                    id_figura INT,
                    x INT,
                    y INT
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS linea(
                    id_figura INT,
                    x1 INT,
                    y1 INT,
                    x2 INT,
                    y2 INT
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS circulo(
                    id_figura INT,
                    cx INT,
                    cy INT,
                    r INT
                )
            """);

            DatabaseMetaData meta = con.getMetaData();
            ResultSet tables = meta.getTables(null, null, "poligono", null);
            if (tables.next()) {
                ResultSet columns = meta.getColumns(null, null, "poligono", "cx");
                if (!columns.next()) {
                    st.executeUpdate("ALTER TABLE poligono ADD COLUMN cx INT");
                    st.executeUpdate("ALTER TABLE poligono ADD COLUMN cy INT");
                    st.executeUpdate("ALTER TABLE poligono ADD COLUMN r INT");
                }
                columns.close();
            } else {
                st.executeUpdate("""
                    CREATE TABLE poligono(
                        id_figura INT,
                        cx INT,
                        cy INT,
                        r INT,
                        lados INT,
                        regular BOOLEAN
                    )
                """);
            }
            tables.close();

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS vertice(
                    id_figura INT,
                    x INT,
                    y INT,
                    orden INT
                )
            """);
            return con;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
