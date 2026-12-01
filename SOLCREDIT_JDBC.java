/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package solcredit_jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class SOLCREDIT_JDBC {

    private static final String URL = "jdbc:mysql://localhost:3306/SOLCREDIT?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "Ingenieria";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        try (Connection conn = conectar();
             Scanner sc = new Scanner(System.in)) {

            System.out.println("Conexion exitosa a la base de datos SOLCREDIT.");
            int opcion;

            do {
                System.out.println("\n=== MENU CRUD MANUAL - PERSONA ===");
                System.out.println("1. Crear multiples registros (INSERT en lote)");
                System.out.println("2. Consultar todos o por CEDULA (SELECT)");
                System.out.println("3. Actualizar registro por CEDULA (UPDATE)");
                System.out.println("4. Eliminar uno o multiples registros (DELETE)");
                System.out.println("0. Salir");
                System.out.print("Elige una opcion: ");

                while (!sc.hasNextInt()) {
                    System.out.print("Ingresa un numero valido: ");
                    sc.next();
                }
                opcion = sc.nextInt();
                sc.nextLine(); // Limpiar salto de linea pendiente

                switch (opcion) {
                    case 1 -> crearMultiplesPersonas(conn, sc);
                    case 2 -> consultarPersonas(conn, sc);
                    case 3 -> actualizarPersona(conn, sc);
                    case 4 -> eliminarPersonas(conn, sc);
                    case 0 -> System.out.println("Saliendo del programa...");
                    default -> System.out.println("Opcion no valida.");
                }

            } while (opcion != 0);

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 1. CREATE MULTIPLE (Lote manual con addBatch)
    private static void crearMultiplesPersonas(Connection conn, Scanner sc) throws SQLException {
        String sql = "INSERT INTO PERSONA (CEDULA, NOMBRE, APELLIDOS, DOMICILIO, TELEFONO, CORREO, PROFESION, SALARIO) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        int agregadosEnLote = 0;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String continuar;
            do {
                System.out.println("\n--- Nuevo registro ---");
                System.out.print("CEDULA: ");
                String cedula = sc.nextLine().trim();

                System.out.print("NOMBRE: ");
                String nombre = sc.nextLine().trim();

                System.out.print("APELLIDOS: ");
                String apellidos = sc.nextLine().trim();

                System.out.print("DOMICILIO: ");
                String domicilio = sc.nextLine().trim();

                System.out.print("TELEFONO: ");
                String telefono = sc.nextLine().trim();

                System.out.print("CORREO: ");
                String correo = sc.nextLine().trim();

                System.out.print("PROFESION: ");
                String profesion = sc.nextLine().trim();

                System.out.print("SALARIO: ");
                float salario = Float.parseFloat(sc.nextLine().trim().replace(",", "."));

                ps.setString(1, cedula);
                ps.setString(2, nombre);
                ps.setString(3, apellidos);
                ps.setString(4, domicilio);
                ps.setString(5, telefono);
                ps.setString(6, correo);
                ps.setString(7, profesion);
                ps.setFloat(8, salario);
                ps.addBatch();
                agregadosEnLote++;

                System.out.print("Deseas ingresar otra persona? (s/n): ");
                continuar = sc.nextLine().trim();
            } while (continuar.equalsIgnoreCase("s"));

            if (agregadosEnLote > 0) {
                int[] resultados = ps.executeBatch();
                int totalInsertadas = 0;
                for (int r : resultados) {
                    if (r >= 0) totalInsertadas += r;
                }
                System.out.println("CREATE -> Registros insertados en lote: " + totalInsertadas);
            }
        } catch (NumberFormatException e) {
            System.out.println("Error en el formato del SALARIO. Operacion cancelada.");
        }
    }

    // 2. READ (Todos o filtrado por CEDULA)
    private static void consultarPersonas(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Escribe una CEDULA para buscar, o deja en blanco para ver todos: ");
        String filtroCedula = sc.nextLine().trim();

        String sql = filtroCedula.isEmpty()
                ? "SELECT CEDULA, NOMBRE, APELLIDOS, DOMICILIO, TELEFONO, CORREO, PROFESION, SALARIO FROM PERSONA"
                : "SELECT CEDULA, NOMBRE, APELLIDOS, DOMICILIO, TELEFONO, CORREO, PROFESION, SALARIO FROM PERSONA WHERE CEDULA = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!filtroCedula.isEmpty()) {
                ps.setString(1, filtroCedula);
            }

            try (ResultSet rs = ps.executeQuery()) {
                boolean hayResultados = false;
                while (rs.next()) {
                    hayResultados = true;
                    System.out.println("  Cedula: " + rs.getString("CEDULA")
                            + " | Nombre: " + rs.getString("NOMBRE") + " " + rs.getString("APELLIDOS")
                            + " | Domicilio: " + rs.getString("DOMICILIO")
                            + " | Telefono: " + rs.getString("TELEFONO")
                            + " | Correo: " + rs.getString("CORREO")
                            + " | Profesion: " + rs.getString("PROFESION")
                            + " | Salario: " + rs.getFloat("SALARIO"));
                }
                if (!hayResultados) {
                    System.out.println("No se encontraron registros.");
                }
            }
        }
    }

    // 3. UPDATE (Manual por CEDULA)
    private static void actualizarPersona(Connection conn, Scanner sc) throws SQLException {
        System.out.print("CEDULA de la persona a actualizar: ");
        String cedula = sc.nextLine().trim();

        System.out.print("Nuevo TELEFONO: ");
        String telefono = sc.nextLine().trim();

        System.out.print("Nuevo DOMICILIO: ");
        String domicilio = sc.nextLine().trim();

        System.out.print("Nuevo SALARIO: ");
        float salario;
        try {
            salario = Float.parseFloat(sc.nextLine().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            System.out.println("Salario invalido. Actualizacion cancelada.");
            return;
        }

        String sql = "UPDATE PERSONA SET TELEFONO = ?, DOMICILIO = ?, SALARIO = ? WHERE CEDULA = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, telefono);
            ps.setString(2, domicilio);
            ps.setFloat(3, salario);
            ps.setString(4, cedula);

            int filas = ps.executeUpdate();
            System.out.println("UPDATE -> Filas actualizadas: " + filas);
        }
    }

    // 4. DELETE (Uno o multiples por CEDULA separados por coma)
    private static void eliminarPersonas(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Ingresa la CEDULA a eliminar (o varias separadas por coma, ej. 101,102,103): ");
        String entrada = sc.nextLine().trim();

        if (entrada.isEmpty()) {
            System.out.println("No ingresaste cedulas.");
            return;
        }

        String[] cedulas = entrada.split(",");
        System.out.print("Confirmas eliminar " + cedulas.length + " registro(s)? (s/n): ");
        String confirma = sc.nextLine().trim();
        if (!confirma.equalsIgnoreCase("s")) {
            System.out.println("Eliminacion cancelada.");
            return;
        }

        String sql = "DELETE FROM PERSONA WHERE CEDULA = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String c : cedulas) {
                String cedulaLimpia = c.trim();
                if (!cedulaLimpia.isEmpty()) {
                    ps.setString(1, cedulaLimpia);
                    ps.addBatch();
                }
            }
            int[] resultados = ps.executeBatch();
            int totalEliminadas = 0;
            for (int r : resultados) {
                if (r >= 0) totalEliminadas += r;
            }
            System.out.println("DELETE -> Filas eliminadas: " + totalEliminadas);
        }
    }
}