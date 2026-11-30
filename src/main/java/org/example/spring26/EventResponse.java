package org.example.spring26;

import org.geolatte.geom.G2D;
import org.geolatte.geom.Point;

public record EventResponse(Long id, String name, Point<G2D> location) {
}
