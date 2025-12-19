package com.programacion.distribuida.servicio;


import com.programacion.distribuida.db.Prestamo;
import com.programacion.distribuida.db.Pago;
import com.programacion.distribuida.dto.PagoDTO;
import com.programacion.distribuida.dto.PrestamoDTO;
import com.programacion.distribuida.repo.PrestamoRepository;
import com.programacion.distribuida.repo.PagoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class PrestamoService {

    @Inject
    PrestamoRepository prestamoRepository;

    @Inject
    PagoRepository pagoRepository;

    @Inject
    ModelMapper mapper;

    public List<PrestamoDTO> listar() {
        return prestamoRepository.listAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public PrestamoDTO buscarPorId(Integer id) {
        Prestamo p = prestamoRepository.findById(id);
        return p != null ? toDTO(p) : null;
    }

    @Transactional
    public PrestamoDTO crear(PrestamoDTO dto) {
        Prestamo entity = mapper.map(dto, Prestamo.class);
        prestamoRepository.persist(entity);
        return toDTO(entity);
    }

    @Transactional
    public PagoDTO registrarPago(PagoDTO dto) {
        Prestamo prestamo = prestamoRepository.findById(dto.getPrestamoId());
        if (prestamo == null) {
            throw new IllegalArgumentException("Prestamo no existe");
        }

        Pago pago = new Pago();
        pago.setPrestamoId(dto.getPrestamoId());
        pago.setMontoPago(dto.getMonto());
        pago.setFechaPago(LocalDate.now());

        pagoRepository.persist(pago);

        return mapper.map(pago, PagoDTO.class);
    }

    // -------- lógica derivada ----------
    private PrestamoDTO toDTO(Prestamo p) {
        PrestamoDTO dto = mapper.map(p, PrestamoDTO.class);

        BigDecimal totalPagado = pagoRepository
                .find("prestamoId", p.getId())
                .stream()
                .map(Pago::getMontoPago)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        dto.setTotalPagado(totalPagado);
        dto.setSaldo(p.getMontoTotal().subtract(totalPagado));
        return dto;
    }
}