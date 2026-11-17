package fr.formation.musicstore.repository;

import java.util.List;
import java.util.Optional;

import fr.formation.musicstore.entity.Client;
import fr.formation.musicstore.mapper.ClientPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaClientRepository implements ClientRepository {

    private final SpringDataClientRepository records;
    private final ClientPersistenceMapper mapper;

    @Override
    @Transactional
    public Client create(Client client) {
        return mapper.toDomain(records.saveAndFlush(mapper.toEntity(client)));
    }

    @Override
    public Optional<Client> findById(Long id) {
        return records.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        return records.findByEmail(mapper.normaliserEmail(email)).map(mapper::toDomain);
    }

    @Override
    public List<Client> findAll() {
        return records.findAll(Sort.by("id")).stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public Optional<Client> update(Long id, Client client) {
        return records.findById(id).map(entity -> {
            mapper.updateEntity(entity, client);
            records.flush();
            return mapper.toDomain(entity);
        });
    }
}
