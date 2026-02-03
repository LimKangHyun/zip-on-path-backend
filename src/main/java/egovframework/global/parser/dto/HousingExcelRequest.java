package egovframework.global.parser.dto;

import org.locationtech.jts.geom.Point;

public record HousingExcelRequest(

    String housingName,
    String roadAddr,
    Point point,
    Integer roomNo,
    Integer personNumber,
    Double exclusiveArea,
    String housingType,
    Double commonArea,
    Integer roomCount,
    Integer floor,
    Boolean hasElevator,
    String heatingType,

    Long firstDeposit, Long firstFee,
    Long secondDeposit, Long secondFee,
    Long thirdDeposit, Long thirdFee

) { }