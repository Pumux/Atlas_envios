package com.example.atlas.dao;

import com.example.atlas.model.Cliente;
import com.example.atlas.model.Envio;
import java.util.List;

public interface EnvioDAO {
    List<Cliente> listarClientes();
    int insertarCliente(Cliente cliente);
    List<Envio> listarEnvios();
    boolean insertarEnvio(Envio envio);
    boolean actualizarEnvio(Envio envio);
    boolean eliminarEnvio(int id);
}