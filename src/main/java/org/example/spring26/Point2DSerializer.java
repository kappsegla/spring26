package org.example.spring26;

import org.geolatte.geom.G2D;
import org.geolatte.geom.Point;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class Point2DSerializer extends ValueSerializer<Point<G2D>> {

    @Override
    public void serialize(Point<G2D> value, JsonGenerator gen, SerializationContext ctxt) {
        gen.writeStartObject();
        gen.writeNumberProperty("lat", value.getPosition().getLat());
        gen.writeNumberProperty("lng", value.getPosition().getLon());
        gen.writeEndObject();
    }
}
