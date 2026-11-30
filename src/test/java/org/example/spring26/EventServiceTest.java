package org.example.spring26;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EventServiceTest {

    @Test
    void createStoresLongitudeAndLatitudeInTheCorrectOrder() {
        EventRepository eventRepository = mock(EventRepository.class);
        AtomicReference<Event> savedEvent = new AtomicReference<>();
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> {
            Event event = invocation.getArgument(0);
            event.setId(1L);
            savedEvent.set(event);
            return event;
        });
        when(eventRepository.findAll()).thenAnswer(invocation -> List.of(savedEvent.get()));
        EventService eventService = new EventService(eventRepository);

        eventService.create(new EventRequest("Demo", 59.3, 18.0));
        EventResponse response = eventService.findAll().getFirst();

        assertEquals(1L, response.id());
        assertEquals("Demo", response.name());
        assertEquals(59.3, response.latitude(), 0.000001);
        assertEquals(18.0, response.longitude(), 0.000001);
    }
}