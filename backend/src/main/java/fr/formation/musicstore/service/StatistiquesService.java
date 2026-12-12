package fr.formation.musicstore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.TreeMap;
import java.util.stream.Collectors;
import fr.formation.musicstore.dto.StatistiquesCatalogueDTO;
import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.mapper.InstrumentMapper;
import fr.formation.musicstore.repository.InstrumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatistiquesService {
    private final InstrumentRepository instruments;
    private final InstrumentMapper mapper;

    public StatistiquesCatalogueDTO catalogue() {
        var catalogue = instruments.findAll();
        var totalPrix = catalogue.stream().map(Instrument::getPrix).reduce(BigDecimal.ZERO, BigDecimal::add);
        var moyenne = catalogue.isEmpty() ? BigDecimal.ZERO
                : totalPrix.divide(BigDecimal.valueOf(catalogue.size()), 2, RoundingMode.HALF_UP);
        var parMarque = catalogue.stream().collect(Collectors.groupingBy(Instrument::getMarque,
                TreeMap::new, Collectors.counting()));
        var valeurs = catalogue.stream().collect(Collectors.groupingBy(Instrument::getMarque, TreeMap::new,
                Collectors.reducing(BigDecimal.ZERO, this::valeur, BigDecimal::add)));
        return new StatistiquesCatalogueDTO(catalogue.size(),
                catalogue.stream().mapToLong(Instrument::getQuantiteStock).sum(),
                catalogue.stream().map(this::valeur).reduce(BigDecimal.ZERO, BigDecimal::add), moyenne,
                catalogue.stream().max(Comparator.comparing(Instrument::getPrix).thenComparing(Instrument::getId))
                        .map(mapper::toDto).orElse(null), parMarque,
                catalogue.stream().filter(item -> item.getQuantiteStock() == 0).count(),
                catalogue.stream().filter(item -> item.getQuantiteStock() < 5).count(), valeurs);
    }

    private BigDecimal valeur(Instrument instrument) {
        return instrument.getPrix().multiply(BigDecimal.valueOf(instrument.getQuantiteStock()));
    }
}
