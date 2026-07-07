package com.negocio.service;

import com.negocio.dto.DashboardDTO;
import com.negocio.repository.ProductoRepository;
import com.negocio.repository.VentaRepository;
import com.negocio.util.HorarioPeru;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;

/**
 * Calcula los indicadores que se muestran en las tarjetas del panel principal
 * (dashboard) del administrador.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final ProductoRepository productoRepository;
    private final VentaRepository ventaRepository;

    // Umbral por debajo del cual un producto se considera "bajo stock" en el dashboard
    @Value("${dashboard.stock-bajo-umbral:5}")
    private int umbralStockBajo;

    public DashboardDTO obtenerIndicadores() {
        LocalDate hoy = HorarioPeru.hoy();

        LocalDateTime inicioDia = hoy.atStartOfDay();
        LocalDateTime finDia = hoy.atTime(LocalTime.MAX);

        YearMonth mesActual = YearMonth.from(hoy);
        LocalDateTime inicioMes = mesActual.atDay(1).atStartOfDay();
        LocalDateTime finMes = mesActual.atEndOfMonth().atTime(LocalTime.MAX);

        long totalProductos = productoRepository.countByActivoTrue();
        long productosStockBajo = productoRepository.countByActivoTrueAndStockLessThanEqual(umbralStockBajo);

        long ventasDelDia = ventaRepository.contarEntreFechas(inicioDia, finDia);
        long ventasDelMes = ventaRepository.contarEntreFechas(inicioMes, finMes);

        return DashboardDTO.builder()
                .totalProductos(totalProductos)
                .productosStockBajo(productosStockBajo)
                .ventasDelDia(ventasDelDia)
                .ingresosDelDia(ventaRepository.sumarTotalEntreFechas(inicioDia, finDia))
                .ventasDelMes(ventasDelMes)
                .ingresosDelMes(ventaRepository.sumarTotalEntreFechas(inicioMes, finMes))
                .build();
    }
}
