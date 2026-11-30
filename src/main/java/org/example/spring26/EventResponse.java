package org.example.spring26;

import org.geolatte.geom.G2D;
import org.geolatte.geom.Point;
import tools.jackson.databind.annotation.JsonSerialize;

public record EventResponse(Long id, String name, @JsonSerialize(using = Point2DSerializer.class) Point<G2D> location) {
}
