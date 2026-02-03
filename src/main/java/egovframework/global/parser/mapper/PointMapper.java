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
        if (juso == null) {
            throw new CustomException(ParserErrorCode.PARSE_ADDRESS_POINT_ERROR);
        }
        JsonNode buildX = juso.path("buildX");
        JsonNode buildY = juso.path("buildY");

        if (!buildX.isMissingNode() && !buildY.isMissingNode()
            && !buildX.isNull() && !buildY.isNull()) {

            return geometryFactory.createPoint(
                new Coordinate(buildX.asDouble(), buildY.asDouble())
            );
        }
        JsonNode parcelX = juso.path("parcelX");
        JsonNode parcelY = juso.path("parcelY");

        if (!parcelX.isMissingNode() && !parcelY.isMissingNode()
            && !parcelX.isNull() && !parcelY.isNull()) {

            return geometryFactory.createPoint(
                new Coordinate(parcelX.asDouble(), parcelY.asDouble())
            );
        }
        return null;
    }
}