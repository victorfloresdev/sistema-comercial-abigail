package com.comercialabigail.interfaces;

import com.comercialabigail.modelo.ComprobantePago;
import java.util.List;

public interface ComprobantePagoDAO extends DataAccessObject<ComprobantePago, String> {

    ComprobantePago buscarPorCodigoVenta(Integer codigoVenta);

    List<ComprobantePago> findAll();

    long contarComprobantes();
}
