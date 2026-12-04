package tn.esprit.eventsproject.mapper;

import tn.esprit.eventsproject.dto.EventDTO;
import tn.esprit.eventsproject.dto.LogisticsDTO;
import tn.esprit.eventsproject.dto.ParticipantDTO;
import tn.esprit.eventsproject.entities.Event;
import tn.esprit.eventsproject.entities.Logistics;
import tn.esprit.eventsproject.entities.Participant;

public final class EventMapper {

    private EventMapper() {
    }

    public static Participant toEntity(ParticipantDTO dto) {
        Participant participant = new Participant();
        participant.setNom(dto.getNom());
        participant.setPrenom(dto.getPrenom());
        participant.setTache(dto.getTache());
        return participant;
    }

    public static Event toEntity(EventDTO dto) {
        Event event = new Event();
        event.setDescription(dto.getDescription());
        event.setDateDebut(dto.getDateDebut());
        event.setDateFin(dto.getDateFin());
        event.setCout(dto.getCout());
        return event;
    }

    public static Logistics toEntity(LogisticsDTO dto) {
        Logistics logistics = new Logistics();
        logistics.setDescription(dto.getDescription());
        logistics.setReserve(dto.isReserve());
        logistics.setPrixUnit(dto.getPrixUnit());
        logistics.setQuantite(dto.getQuantite());
        return logistics;
    }
}