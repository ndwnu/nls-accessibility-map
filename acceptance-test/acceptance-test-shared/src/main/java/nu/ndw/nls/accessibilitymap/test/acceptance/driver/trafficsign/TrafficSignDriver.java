package nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.or;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.matching.StringValuePattern;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.trafficsign.TrafficSignType;
import nu.ndw.nls.accessibilitymap.test.acceptance.core.util.FileService;
import nu.ndw.nls.accessibilitymap.test.acceptance.data.geojson.dto.PointTrafficSignProperties;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.DriverGeneralConfiguration;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.FeatureV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.MainSignFeatureCollectionV5Json;
import nu.ndw.nls.geojson.geometry.mappers.JtsPointJsonMapper;
import nu.ndw.nls.springboot.test.component.driver.job.JobDriver;
import nu.ndw.nls.springboot.test.component.state.StateManagement;
import nu.ndw.nls.springboot.test.graph.exporter.geojson.dto.Feature;
import nu.ndw.nls.springboot.test.graph.exporter.geojson.dto.FeatureCollection;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@RequiredArgsConstructor
@Component
@Order()
public class TrafficSignDriver implements StateManagement {

    private final DriverGeneralConfiguration driverGeneralConfiguration;

    private final FileService fileService;

    private final JsonMapper jsonMapper = new JsonMapper();

    private final JtsPointJsonMapper jtsPointJsonMapper;

    private final GeometryFactory geometryFactory = new GeometryFactory();

    private final JobDriver jobDriver;

    @SuppressWarnings("java:S3658")
    public void stubTrafficSignRequest(List<FeatureV5Json> trafficSigns) {

        writeTrafficSignsGeoJsonToDisk(trafficSigns);
        StringValuePattern[] stringValuePatterns = Arrays.stream(TrafficSignType.values())
                .map(TrafficSignType::getRvvCode)
                .sorted()
                .collect(Collectors.toCollection(LinkedHashSet::new)).stream()
                .map(WireMock::equalTo).toArray(StringValuePattern[]::new);
        StringValuePattern stringValuePattern = stringValuePatterns.length == 1 ? stringValuePatterns[0] : or(stringValuePatterns);

        MainSignFeatureCollectionV5Json mainSignFeatureCollectionV5Json = MainSignFeatureCollectionV5Json.builder()
                .features(trafficSigns)
                .build();

        stubFor(
                get(urlPathMatching(
                        "/api/rest/static-road-data/traffic-signs/v5/current-state"))
                        .withQueryParam("rvvCode", stringValuePattern)
                        .withQueryParam("status", equalTo("PLACED"))
                        .withHeader(HttpHeaders.ACCEPT, containing(MediaType.APPLICATION_JSON_VALUE))
                        .willReturn(aResponse()
                                .withStatus(HttpStatus.OK.value())
                                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .withBody(jsonMapper.writeValueAsString(mainSignFeatureCollectionV5Json))));

    }

    @SuppressWarnings("java:S3658")
    private void writeTrafficSignsGeoJsonToDisk(List<FeatureV5Json> trafficSigns) {

        AtomicLong idSupplier = new AtomicLong(1);
        FeatureCollection featureCollection = FeatureCollection.builder()
                .features(trafficSigns.stream()
                        .map(trafficSign -> Feature.builder()
                                .id(idSupplier.getAndIncrement())
                                .geometry(jtsPointJsonMapper.map(geometryFactory.createPoint(new Coordinate(
                                        trafficSign.getGeometry().getCoordinates()
                                                .getFirst().doubleValue(),
                                        trafficSign.getGeometry().getCoordinates()
                                                .getLast().doubleValue()
                                ))))
                                .properties(PointTrafficSignProperties.builder()
                                        .trafficSignId(trafficSign.getId())
                                        .roadSectionId(trafficSign.getProperties().getRoadSectionId())
                                        .fraction(trafficSign.getProperties().getFraction())
                                        .rvvCode(trafficSign.getProperties().getRvvCode())
                                        .drivingDirection(trafficSign.getProperties().getDrivingDirection().toString())
                                        .build())
                                .build())
                        .toList())
                .build();

        JsonMapper mapper = JsonMapper.builder().build();

        fileService.writeDataToFile(
                driverGeneralConfiguration.getDebugFolder().resolve("trafficSigns.geojson").toFile(),
                mapper.writeValueAsString(featureCollection));

    }

    @Override
    public void clearState() {
        // create empty traffic signs cache
        jobDriver.run("job", "rebuildTrafficSignCache");
    }
}
