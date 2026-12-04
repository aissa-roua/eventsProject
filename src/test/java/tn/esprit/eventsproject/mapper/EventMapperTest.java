package tn.esprit.eventsproject.mapper;

import org.junit.jupiter.api.Test;
import tn.esprit.eventsproject.dto.EventDTO;
import tn.esprit.eventsproject.dto.LogisticsDTO;
import tn.esprit.eventsproject.dto.ParticipantDTO;
import tn.esprit.eventsproject.entities.Event;
import tn.esprit.eventsproject.entities.Logistics;
import tn.esprit.eventsproject.entities.Participant;
import tn.esprit.eventsproject.entities.Tache;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class EventMapperTest {

    @Test
    void participantDtoToEntity() {
        Tache tache = Tache.values()[0];
        ParticipantDTO dto = new ParticipantDTO("Aissa", "Roua", tache);

        Participant p = EventMapper.toEntity(dto);

        assertNotNull(p);
        assertEquals("Aissa", p.getNom());
        assertEquals("Roua", p.getPrenom());
        assertEquals(tache, p.getTache());
    }

    @Test
    void eventDtoToEntity() {
        LocalDate d1 = LocalDate.of(2026, 12, 1);
        LocalDate d2 = LocalDate.of(2026, 12, 5);
        EventDTO dto = new EventDTO("Conference", d1, d2, 150.0f);

        Event e = EventMapper.toEntity(dto);

        assertEquals("Conference", e.getDescription());
        assertEquals(d1, e.getDateDebut());
        assertEquals(d2, e.getDateFin());
        assertEquals(150.0f, e.getCout());
    }

    @Test
    void logisticsDtoToEntity() {
        LogisticsDTO dto = new LogisticsDTO("Chaises", true, 12.5f, 10);

        Logistics l = EventMapper.toEntity(dto);

        assertEquals("Chaises", l.getDescription());
        assertEquals(12.5f, l.getPrixUnit());
        assertEquals(10, l.getQuantite());
    }
}