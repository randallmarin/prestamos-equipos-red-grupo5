package pe.edu.uni.fiee.prestamosequiposredgrupo5;

import pe.edu.uni.fiee.prestamosequiposredgrupo5.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PruebaConexionBD {

    public static void main(String[] args) {

        String sql = """
                SELECT codigo_inventario, tipo, marca, disponible
                FROM dbo.vw_DisponibilidadEquipos
                ORDER BY codigo_inventario
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("CONEXION EXITOSA A SQL SERVER");
            System.out.println("--------------------------------");

            int total = 0;
            int disponibles = 0;

            while (rs.next()) {

                String codigo = rs.getString("codigo_inventario");
                String tipo = rs.getString("tipo");
                String marca = rs.getString("marca");
                boolean disponible = rs.getBoolean("disponible");

                System.out.println(
                        codigo + " | " +
                                tipo + " | " +
                                marca + " | " +
                                (disponible ? "DISPONIBLE" : "NO DISPONIBLE")
                );

                total++;

                if (disponible) {
                    disponibles++;
                }
            }

            System.out.println("--------------------------------");
            System.out.println("Total de equipos: " + total);
            System.out.println("Disponibles: " + disponibles);
            System.out.println("No disponibles: " + (total - disponibles));

        } catch (SQLException e) {
            System.out.println("ERROR DE CONEXION O CONSULTA");
            e.printStackTrace();
        }
    }
}