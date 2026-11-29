package es.ligasfutbol.services;

import java.util.List;

import es.ligasfutbol.entities.Torneo;
import es.ligasfutbol.repositories.TorneoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TorneoService {

    @Autowired
    private TorneoRepository torneoRepository;

    @Transactional(readOnly = true)
    public List<Torneo> listarTorneos() {
        return torneoRepository.findAllByOrderByNombreAscIdAsc();
    }
}
