package egovframework.global.parser.mapper;

import com.fasterxml.jackson.databind.JsonNode;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.ParserErrorCode;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Component;

@Component
public class PointMapper {

    private final GeometryFactory geometryFactory = new GeometryFactory();

    public Point toPoint(JsonNode juso) {
        if (juso == null || juso.path("buildX").isMissingNode() || juso.path("buildY").isMissingNode()) {
            throw new CustomException(ParserErrorCode.PARSE_ADDRESS_POINT_ERROR);
        }

        double x = juso.path("buildX").asDouble();
        double y = juso.path("buildY").asDouble();
        return geometryFactory.createPoint(new Coordinate(x, y));
    }
}