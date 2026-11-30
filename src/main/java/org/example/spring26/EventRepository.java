package org.example.spring26;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query(value = """
            SELECT e.id AS id,
                   e.name AS name,
                   ST_Y(e.location) AS latitude,
                   ST_X(e.location) AS longitude,
                   ST_DistanceSphere(e.location, reference.location) AS "distanceInMeters"
            FROM event e
            LEFT JOIN event reference ON reference.id = :referenceId
            ORDER BY e.id
            """, nativeQuery = true)
    List<EventDistanceProjection> findAllWithDistanceTo(@Param("referenceId") Long referenceId);
}
