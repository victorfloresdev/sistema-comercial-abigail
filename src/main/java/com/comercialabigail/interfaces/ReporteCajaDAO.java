package com.comercialabigail.interfaces;

import com.comercialabigail.modelo.ReporteCaja;
import java.util.List;

public interface ReporteCajaDAO extends DataAccessObject<ReporteCaja, Integer> {

    List<ReporteCaja> findAll();
}
