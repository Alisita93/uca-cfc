package edu.udb.ucacfc.seguridad;

import java.util.List;

public interface UsuarioService {

    Usuario registrar(Usuario usuario);

    Usuario buscarPorId(Long id);

    Usuario buscarPorEmail(String email);

    List<Usuario> listar();

    Usuario actualizar(Long id, Usuario datos);

    void desactivar(Long id);
}
