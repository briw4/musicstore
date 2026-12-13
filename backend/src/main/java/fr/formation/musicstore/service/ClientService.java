package fr.formation.musicstore.service;

import java.util.List;

import fr.formation.musicstore.dto.ClientDTO;
import fr.formation.musicstore.exception.BusinessException;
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
        verifierEmailDisponible(dto.email(), null);
        return mapper.toDto(repository.create(mapper.toEntity(dto)));
    }

    public ClientDTO modifier(Long id, ClientDTO dto) {
        consulter(id);
        verifierEmailDisponible(dto.email(), id);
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

    public ClientDTO consulterParEmail(String email) {
        return repository.findByEmail(email).map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable pour cet email"));
    }

    private void verifierEmailDisponible(String email, Long id) {
        repository.findByEmail(email).filter(client -> !client.getId().equals(id)).ifPresent(client -> {
            throw new BusinessException("Cette adresse email est deja utilisee");
        });
    }

    private ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("Client introuvable : " + id);
    }
}
