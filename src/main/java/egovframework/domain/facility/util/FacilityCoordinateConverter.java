package egovframework.domain.facility.util;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.locationtech.proj4j.BasicCoordinateTransform;
import org.locationtech.proj4j.CRSFactory;
import org.locationtech.proj4j.CoordinateReferenceSystem;
import org.locationtech.proj4j.CoordinateTransform;
import org.locationtech.proj4j.ProjCoordinate;

public class FacilityCoordinateConverter {

    private static final CRSFactory crsFactory = new CRSFactory();
    private static final GeometryFactory factory5186 = new GeometryFactory(new PrecisionModel(), 5186);

    private static final CoordinateReferenceSystem epsg5179 = crsFactory.createFromName("EPSG:5179");
    private static final CoordinateReferenceSystem epsg5186 = crsFactory.createFromName("EPSG:5186");
    private static final CoordinateTransform transform =
        new BasicCoordinateTransform(epsg5179, epsg5186);

    public static Point convertTo5186(double x, double y) {
        ProjCoordinate srcCoord = new ProjCoordinate(x, y);
        ProjCoordinate tgtCoord = new ProjCoordinate();

        transform.transform(srcCoord, tgtCoord);

        Point point = factory5186.createPoint(new Coordinate(tgtCoord.x, tgtCoord.y));
        point.setSRID(5186);
        return point;
    }
}
