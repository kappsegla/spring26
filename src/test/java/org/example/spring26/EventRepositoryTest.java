package org.example.spring26;

import org.geolatte.geom.G2D;
import org.geolatte.geom.Point;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.geolatte.geom.builder.DSL.g;
import static org.geolatte.geom.builder.DSL.point;
import static org.geolatte.geom.crs.CoordinateReferenceSystems.WGS84;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class EventRepositoryTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgis/postgis:18-master")
            .asCompatibleSubstituteFor("postgres");

    @Autowired
    private EventRepository eventRepository;

    @Test
    void calculatesSphericalDistanceFromSelectedEvent() {
        Event paris = event("Paris", 2.3522, 48.8566);
        Event london = event("London", -0.1278, 51.5074);
        Event withoutLocation = event("No location", null, null);
        eventRepository.saveAll(List.of(paris, london, withoutLocation));
        eventRepository.flush();

        List<EventDistanceProjection> distances = eventRepository.findAllWithDistanceTo(paris.getId());

        assertThat(distances).hasSize(3);
        assertThat(distances.get(0).getDistanceInMeters()).isCloseTo(0.0, within(0.01));
        assertThat(distances.get(1).getDistanceInMeters()).isCloseTo(343_556.0, within(1_000.0));
        assertThat(distances.get(2).getDistanceInMeters()).isNull();
    }

    @Test
    void leavesDistancesEmptyWhenNoReferenceIsSelected() {
        eventRepository.save(event("Paris", 2.3522, 48.8566));
        eventRepository.flush();

        List<EventDistanceProjection> distances = eventRepository.findAllWithDistanceTo(null);

        assertThat(distances).hasSize(1);
        assertThat(distances.getFirst().getDistanceInMeters()).isNull();
    }

    private Event event(String name, Double longitude, Double latitude) {
        Event event = new Event();
        event.setName(name);
        if (longitude != null && latitude != null) {
            Point<G2D> location = point(WGS84, g(longitude, latitude));
            event.setLocation(location);
        }
        return event;
    }
}