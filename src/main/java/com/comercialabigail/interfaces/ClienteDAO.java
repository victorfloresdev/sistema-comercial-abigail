package com.comercialabigail.interfaces;

import com.comercialabigail.dto.ClienteDTO;
import java.util.List;

public interface ClienteDAO extends DataAccessObject<ClienteDTO, String> {

    List<ClienteDTO> findAll();

    List<ClienteDTO> buscarPorCriterio(String criterio);
}
