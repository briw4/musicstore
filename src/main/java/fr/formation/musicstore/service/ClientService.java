package fr.formation.musicstore.service;

import java.util.List;

import fr.formation.musicstore.dto.ClientDTO;
import fr.formation.musicstore.exception.ResourceNotFoundException;
import fr.formation.musicstore.mapper.ClientMapper;
import fr.formation.musicstore.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository repository;
    private final ClientMapper mapper;

    public ClientDTO creer(ClientDTO dto) {
        return mapper.toDto(repository.create(mapper.toEntity(dto)));
    }

    public ClientDTO modifier(Long id, ClientDTO dto) {
        return repository.update(id, mapper.toEntity(dto))
                .map(mapper::toDto)
                .orElseThrow(() -> notFound(id));
    }

    public ClientDTO consulter(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> notFound(id));
    }

    public List<ClientDTO> consulterTous() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    private ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("Client introuvable : " + id);
    }
}
