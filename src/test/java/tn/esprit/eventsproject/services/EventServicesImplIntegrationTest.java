package tn.esprit.eventsproject.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.esprit.eventsproject.entities.Logistics;
import tn.esprit.eventsproject.entities.Participant;
import tn.esprit.eventsproject.entities.Tache;
import tn.esprit.eventsproject.repositories.ParticipantRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class EventServicesImplIntegrationTest {

    @Autowired
    private IEventServices eventServices;

    @Autowired
    private ParticipantRepository participantRepository;

    @Test
    void addParticipant_enregistreVraimentEnBase() {
        Participant p = new Participant();
        p.setNom("Ben Ali");
        p.setPrenom("Sami");
        p.setTache(Tache.INVITE);

        Participant saved = eventServices.addParticipant(p);

        assertTrue(saved.getIdPart() > 0);
        assertTrue(participantRepository.findById(saved.getIdPart()).isPresent());
    }

    @Test
    void getLogisticsDates_sansEvenement_retourneListeVide() {
        List<Logistics> result = eventServices.getLogisticsDates(
                LocalDate.of(2030, 1, 1), LocalDate.of(2030, 12, 31));

        assertTrue(result.isEmpty());
    }
}