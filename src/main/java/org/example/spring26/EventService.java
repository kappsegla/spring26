package org.example.spring26;

import org.geolatte.geom.G2D;
import org.geolatte.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.geolatte.geom.builder.DSL.g;
import static org.geolatte.geom.builder.DSL.point;
import static org.geolatte.geom.crs.CoordinateReferenceSystems.WGS84;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findAll() {
        return eventRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventPageResponse> findAllForPage(Long referenceId) {
        return eventRepository.findAllWithDistanceTo(referenceId).stream()
                .map(event -> new EventPageResponse(event.getId(), event.getName(),
                        event.getLatitude(), event.getLongitude(), event.getDistanceInMeters()))
                .toList();
    }

    @Transactional
    public void create(EventRequest request) {
        Event event = new Event();
        event.setName(request.name());
        event.setLocation(point(WGS84, g(request.longitude(), request.latitude())));
        eventRepository.save(event);
    }

    private EventResponse toResponse(Event event) {
        Point<G2D> location = event.getLocation();
        if (location == null) {
            return new EventResponse(event.getId(), event.getName(), null);
        }

        return new EventResponse(event.getId(), event.getName(),
                location);
    }
}
