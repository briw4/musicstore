package fr.formation.musicstore.service;

import java.math.BigDecimal;

import fr.formation.musicstore.dto.InstrumentDTO;
import fr.formation.musicstore.entity.TypeInstrument;
import fr.formation.musicstore.exception.ResourceNotFoundException;
import fr.formation.musicstore.mapper.InstrumentMapper;
import fr.formation.musicstore.repository.InMemoryInstrumentRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InstrumentServiceTests {

    private final InstrumentService service = new InstrumentService(
            new InMemoryInstrumentRepository(), new InstrumentMapper());

    @Test
    void ajouterGeneratesAnIdAndPreservesAllFields() {
        InstrumentDTO input = instrument(99L, 3);

        InstrumentDTO created = service.ajouter(input);

        assertThat(created.id()).isPositive().isNotEqualTo(input.id());
        assertThat(created).usingRecursiveComparison().ignoringFields("id").isEqualTo(input);
        assertThat(service.consulter(created.id())).isEqualTo(created);
    }

    @Test
    void consulterReturnsAvailableStock() {
        InstrumentDTO created = service.ajouter(instrument(null, 3));

        assertThat(service.consulter(created.id()).quantiteStock()).isEqualTo(3);
    }

    @Test
    void consulterTousReturnsAllInstruments() {
        assertThat(service.consulterTous()).isEmpty();
        InstrumentDTO first = service.ajouter(instrument(null, 3));
        InstrumentDTO second = service.ajouter(instrument(null, 0));

        assertThat(service.consulterTous()).containsExactly(first, second);
    }

    @Test
    void modifierReplacesFieldsWhileKeepingThePathId() {
        InstrumentDTO created = service.ajouter(instrument(null, 3));
        InstrumentDTO input = new InstrumentDTO(99L, "Piano numerique", "Roland", TypeInstrument.PIANO,
                new BigDecimal("599.00"), 8, "Clavier 88 touches");

        InstrumentDTO updated = service.modifier(created.id(), input);

        assertThat(updated.id()).isEqualTo(created.id());
        assertThat(updated).usingRecursiveComparison().ignoringFields("id").isEqualTo(input);
        assertThat(service.consulter(created.id())).isEqualTo(updated);
        assertThat(service.consulterTous()).hasSize(1);
    }

    @Test
    void supprimerRemovesAnInstrument() {
        InstrumentDTO created = service.ajouter(instrument(null, 3));

        service.supprimer(created.id());

        assertThat(service.consulterTous()).isEmpty();
        assertThatThrownBy(() -> service.consulter(created.id()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void consulterAnUnknownInstrumentFails() {
        assertThatThrownBy(() -> service.consulter(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void modifierAnUnknownInstrumentFailsWithoutCreatingIt() {
        assertThatThrownBy(() -> service.modifier(99L, instrument(null, 3)))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThat(service.consulterTous()).isEmpty();
    }

    @Test
    void supprimerAnUnknownInstrumentFails() {
        assertThatThrownBy(() -> service.supprimer(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private InstrumentDTO instrument(Long id, int stock) {
        return new InstrumentDTO(id, "Guitare acoustique", "Yamaha", TypeInstrument.GUITARE,
                new BigDecimal("199.90"), stock, "Guitare pour debutant");
    }
}
