package fr.formation.musicstore.service;

import fr.formation.musicstore.dto.ClientDTO;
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
}
