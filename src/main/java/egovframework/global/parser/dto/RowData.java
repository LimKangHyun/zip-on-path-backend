package egovframework.global.parser.dto;

public record RowData(
    int rowIdx,
    String housingName,
    String roadAddr,
    Integer roomNo,
    Integer personNumber,
    Double exclusiveArea,
    Double commonArea,
    Integer roomCount,
    Integer floor,
    Boolean hasElevator,
    String heatingType,
    String housingType,

    Long firstDeposit, Long firstFee,
    Long secondThirdDeposit, Long secondThirdFee
) { }
