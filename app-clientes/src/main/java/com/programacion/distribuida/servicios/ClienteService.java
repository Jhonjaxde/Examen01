package com.programacion.distribuida.servicios;


import com.programacion.distribuida.db.Cliente;
import com.programacion.distribuida.dto.ClienteDTO;
import com.programacion.distribuida.repo.ClienteRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ClienteService {

    @Inject
    ClienteRepository clienteRepository;

    @Inject
    ModelMapper mapper;

    public List<ClienteDTO> listar() {
        return clienteRepository.listAll()
                .stream()
                .map(c -> mapper.map(c, ClienteDTO.class))
                .toList();
    }

    public ClienteDTO buscarPorId(Integer id) {
        return clienteRepository.findByIdOptional(id)
                .map(c -> mapper.map(c, ClienteDTO.class))
                .orElse(null);
    }

    @Transactional
    public ClienteDTO crear(ClienteDTO dto) {
        Cliente entity = mapper.map(dto, Cliente.class);
        clienteRepository.persist(entity);
        return mapper.map(entity, ClienteDTO.class);
    }
}