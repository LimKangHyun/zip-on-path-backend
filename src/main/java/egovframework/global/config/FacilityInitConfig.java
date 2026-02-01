package egovframework.global.config;

import egovframework.domain.facility.dao.FacilityRepository;
import egovframework.domain.facility.entity.Facility;
import egovframework.domain.facility.util.FacilityCoordinateConverter;
import egovframework.global.errorcode.CustomException;
import egovframework.global.errorcode.FacilityErrorCode;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class FacilityInitConfig {

    private final FacilityRepository facilityRepository;

    @Bean
    public CommandLineRunner initFacility() {
        return args -> {
            if (facilityRepository.count() == 0) {
                List<Facility> facilities = new ArrayList<>();
                File facilityCsvFile = new File("excel/facility/facility.csv");

                if (!facilityCsvFile.exists()) {
                    throw new CustomException(FacilityErrorCode.FILE_NOT_FOUND);
                }

                try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(facilityCsvFile)
                        , Charset.forName("EUC-KR")))) {

                    String line;
                    boolean isFirstLine = true;

                    while ((line = br.readLine()) != null) {
                        if (isFirstLine) {
                            isFirstLine = false;
                            continue;
                        }

                        String[] data = line.split(",", -1);

                        String facilityCategory = data[8].trim();
                        String facilityCode = data[3].trim();
                        String facilityName = data[2].trim();
                        String roadAddr = data[4].trim();
                        String jibunAddr = data[5].trim();
                        double x = Double.parseDouble(data[6].trim());
                        double y = Double.parseDouble(data[7].trim());
                        Point facilityCoordinate = FacilityCoordinateConverter.convertTo5186(x, y);

                        Facility facility = new Facility(facilityCategory,
                            facilityCode, facilityName, roadAddr,
                            jibunAddr, facilityCoordinate);

                        facilities.add(facility);
                    }

                    if (!facilities.isEmpty()) {
                        facilityRepository.saveAll(facilities);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new CustomException(FacilityErrorCode.FACILITY_SERVER_ERROR);
                }

            }
        };
    }
}
