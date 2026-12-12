package com.example.atlas.dao;

import com.example.atlas.model.Cliente;
import com.example.atlas.model.Envio;
import com.example.atlas.model.EnvioEstandar;
import com.example.atlas.model.EnvioFragil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EnvioDAOImpl implements EnvioDAO {

    @Override
    public List<Cliente> listarClientes() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, rut, nombre, telefono FROM clientes ORDER BY nombre";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getInt("id"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar clientes: " + e.getMessage());
        }
        return clientes;
    }

    @Override
    public int insertarCliente(Cliente cliente) {
        String sql = "INSERT INTO clientes (rut, nombre, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, cliente.getRut());
            stmt.setString(2, cliente.getNombre());
            stmt.setString(3, cliente.getTelefono());
            int filas = stmt.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar cliente: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public List<Envio> listarEnvios() {
        List<Envio> envios = new ArrayList<>();
        String sql = """
                SELECT e.id, e.codigo, e.destino, e.peso_kg, e.tipo_envio, e.estado,
                       e.dato_extra_num, e.dato_extra_bool,
                       c.id AS cliente_id, c.rut, c.nombre, c.telefono
                FROM envios e
                INNER JOIN clientes c ON e.cliente_id = c.id
                ORDER BY e.id DESC
                """;
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("cliente_id"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );
                String tipo = rs.getString("tipo_envio");
                int id = rs.getInt("id");
                String codigo = rs.getString("codigo");
                String destino = rs.getString("destino");
                double pesoKg = rs.getDouble("peso_kg");
                String estado = rs.getString("estado");
                int extraNum = rs.getInt("dato_extra_num");
                boolean extraBool = rs.getBoolean("dato_extra_bool");

                if ("FRAGIL".equalsIgnoreCase(tipo)) {
                    envios.add(new EnvioFragil(id, codigo, destino, pesoKg, estado, cliente, extraNum, extraBool));
                } else {
                    envios.add(new EnvioEstandar(id, codigo, destino, pesoKg, estado, cliente, extraNum, extraBool));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar envíos: " + e.getMessage());
        }
        return envios;
    }

    @Override
    public boolean insertarEnvio(Envio envio) {
        String sql = """
                INSERT INTO envios (codigo, destino, peso_kg, tipo_envio, estado, dato_extra_num, dato_extra_bool, cliente_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, envio.getCodigo());
            stmt.setString(2, envio.getDestino());
            stmt.setDouble(3, envio.getPesoKg());
            stmt.setString(4, obtenerTipo(envio));
            stmt.setString(5, envio.getEstado());
            stmt.setInt(6, obtenerDatoExtraNum(envio));
            stmt.setBoolean(7, obtenerDatoExtraBool(envio));
            stmt.setInt(8, envio.getCliente().getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar envío: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean actualizarEnvio(Envio envio) {
        String sql = """
                UPDATE envios
                SET destino = ?, peso_kg = ?, estado = ?, dato_extra_num = ?, dato_extra_bool = ?, cliente_id = ?
                WHERE id = ?
                """;
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, envio.getDestino());
            stmt.setDouble(2, envio.getPesoKg());
            stmt.setString(3, envio.getEstado());
            stmt.setInt(4, obtenerDatoExtraNum(envio));
            stmt.setBoolean(5, obtenerDatoExtraBool(envio));
            stmt.setInt(6, envio.getCliente().getId());
            stmt.setInt(7, envio.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar envío: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminarEnvio(int id) {
        String sql = "DELETE FROM envios WHERE id = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar envío: " + e.getMessage());
            return false;
        }
    }

    private String obtenerTipo(Envio envio) {
        return (envio instanceof EnvioFragil) ? "FRAGIL" : "ESTANDAR";
    }

    private int obtenerDatoExtraNum(Envio envio) {
        if (envio instanceof EnvioFragil fragil) {
            return fragil.getNivelCuidado();
        }
        return ((EnvioEstandar) envio).getDiasEstimados();
    }

    private boolean obtenerDatoExtraBool(Envio envio) {
        if (envio instanceof EnvioFragil fragil) {
            return fragil.isRequiereCajaMadera();
        }
        return ((EnvioEstandar) envio).isRetiroSucursal();
    }
}