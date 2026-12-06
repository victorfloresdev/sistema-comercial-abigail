package com.comercialabigail.interfaces;

import com.comercialabigail.dto.ProveedorDTO;
import java.util.List;

public interface ProveedorDAO extends DataAccessObject<ProveedorDTO, String> {

    List<ProveedorDTO> findAll();

    List<ProveedorDTO> findActivos();
}
