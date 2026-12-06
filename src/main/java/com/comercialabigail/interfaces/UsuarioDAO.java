package com.comercialabigail.interfaces;

import com.comercialabigail.modelo.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioDAO extends DataAccessObject<Usuario, Integer> {

    Optional<Usuario> buscarPorUsername(String username);

    List<Usuario> findAll();
}
