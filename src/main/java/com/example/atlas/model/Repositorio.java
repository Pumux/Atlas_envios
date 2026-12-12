package com.example.atlas.model;

import com.example.atlas.dao.EnvioDAO;
import java.util.List;

public class Repositorio {
    private final EnvioDAO envioDAO;

    public Repositorio(EnvioDAO envioDAO) {
        this.envioDAO = envioDAO;
    }

    public List<Cliente> obtenerClientes() {
        return envioDAO.listarClientes();
    }

    public int registrarCliente(Cliente cliente) {
        return envioDAO.insertarCliente(cliente);
    }

    public List<Envio> obtenerTodos() {
        return envioDAO.listarEnvios();
    }

    public boolean guardarEnvio(Envio envio) {
        return envioDAO.insertarEnvio(envio);
    }

    public boolean actualizarEnvio(Envio envio) {
        return envioDAO.actualizarEnvio(envio);
    }

    public boolean eliminarEnvio(int id) {
        return envioDAO.eliminarEnvio(id);
    }
}