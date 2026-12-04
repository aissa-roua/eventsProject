package tn.esprit.eventsproject.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.eventsproject.dto.EventDTO;
import tn.esprit.eventsproject.dto.LogisticsDTO;
import tn.esprit.eventsproject.dto.ParticipantDTO;
import tn.esprit.eventsproject.entities.Event;
import tn.esprit.eventsproject.entities.Logistics;
import tn.esprit.eventsproject.entities.Participant;
import tn.esprit.eventsproject.entities.Tache;
import tn.esprit.eventsproject.services.IEventServices;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventRestControllerTest {

    @Mock
    private IEventServices eventServices;

    @InjectMocks
    private EventRestController controller;

    @Test
    void addParticipantUsesDto() {
        Participant saved = new Participant();
        when(eventServices.addParticipant(any(Participant.class))).thenReturn(saved);

        Participant result = controller.addParticipant(
                new ParticipantDTO("Aissa", "Roua", Tache.values()[0]));

        assertSame(saved, result);
        verify(eventServices).addParticipant(any(Participant.class));
    }

    @Test
    void addEventPartUsesDto() {
        Event saved = new Event();
        when(eventServices.addAffectEvenParticipant(any(Event.class), anyInt())).thenReturn(saved);

        Event result = controller.addEventPart(
                new EventDTO("Conf", LocalDate.now(), LocalDate.now().plusDays(1), 10f), 1);

        assertSame(saved, result);
    }

    @Test
    void addEventUsesDto() {
        Event saved = new Event();
        when(eventServices.addAffectEvenParticipant(any(Event.class))).thenReturn(saved);

        Event result = controller.addEvent(
                new EventDTO("Conf", LocalDate.now(), LocalDate.now().plusDays(1), 10f));

        assertSame(saved, result);
    }

    @Test
    void addAffectLogUsesDto() {
        Logistics saved = new Logistics();
        when(eventServices.addAffectLog(any(Logistics.class), anyString())).thenReturn(saved);

        Logistics result = controller.addAffectLog(new LogisticsDTO("Chaises", true, 5f, 2), "Conf");

        assertSame(saved, result);
    }

    @Test
    void getLogistiquesDates() {
        LocalDate d1 = LocalDate.of(2026, 1, 1);
        LocalDate d2 = LocalDate.of(2026, 12, 31);
        when(eventServices.getLogisticsDates(d1, d2)).thenReturn(Collections.emptyList());

        List<Logistics> result = controller.getLogistiquesDates(d1, d2);

        assertEquals(0, result.size());
    }
}