package nu.ndw.nls.accessibilitymap.jobs.test.component.glue;

import io.cucumber.java.en.Given;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nu.ndw.nls.accessibilitymap.jobs.test.component.glue.data.dto.NwbRoadSection;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.accessibilitymap.AccessibilityMapServicesClient;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.database.entity.NwbRoadSectionPrimaryKey;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.database.entity.RoadSection;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.database.repository.RoadSectionRepository;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.graphhopper.GraphHopperDriver;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.graphhopper.GraphHopperTestDataService;
import nu.ndw.nls.data.api.nwb.helpers.types.CarriagewayTypeCode;
import nu.ndw.nls.geometry.crs.CrsTransformer;
import nu.ndw.nls.geometry.factories.GeometryFactoryRijksdriehoek;
import nu.ndw.nls.geometry.factories.GeometryFactoryWgs84;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.LineString;

@Slf4j
@RequiredArgsConstructor
public class GraphHopperStepDefinitions {

    private final GeometryFactoryRijksdriehoek geometryFactoryRijksdriehoek;

    private final CrsTransformer crsTransformer;

    private final RoadSectionRepository roadSectionRepository;

    private final GraphHopperTestDataService graphHopperTestDataService;

    private final GeometryFactoryWgs84 geometryFactoryWgs84 = new GeometryFactoryWgs84();

    private final AccessibilityMapServicesClient accessibilityMapServicesClient;


    @Given("a simple network")
    public void graphHopperNetwork() {

        graphHopperTestDataService.buildSimpleNetwork()
                .insertNwbData()
                .rebuildCache();
        accessibilityMapServicesClient.reloadCaches();
    }

    @Given("a simple network with road operator code {word}")
    public void graphHopperNetworkWithRoadOperatorCode(String roadOperatorCode) {

        graphHopperTestDataService.buildSimpleNetwork()
                .insertNwbDataWithRoadOperatorCode(roadOperatorCode)
                .rebuildCache();
        accessibilityMapServicesClient.reloadCaches();
    }

    @Given("a simple network with nwb version {word}")
    public void graphHopperNetworkWithNwbVersion(String version) {

        graphHopperTestDataService.buildSimpleNetwork()
                .insertNwbDataWithVersion(version)
                .rebuildCache();
        accessibilityMapServicesClient.reloadCaches();
    }

    @Given("a simple network with uni-directional road sections and car inaccessible carriageway types")
    public void graphHopperNetworkWithUniDirectionalRoadSectionsAndCarInaccessibleCarriagewayType() {
        GraphHopperDriver graphHopperDriver = graphHopperTestDataService.buildDirectionalNetworkWithCarInaccessibleLinks()
                .insertNwbDataWithCarriagewayOverrides(Map.of(3L, CarriagewayTypeCode.FP));
        graphHopperDriver.rebuildCache();
        accessibilityMapServicesClient.reloadCaches();
    }

    @Given("a simple network with an island that only has a car inaccessible road section")
    public void graphHopperNetworkWithCarInaccessibleIsland() {
        GraphHopperDriver graphHopperDriver = graphHopperTestDataService.buildSimpleNetwork()
                .createNode(12, 30, 30)
                .createNode(13, 30, 30.001)
                .createRoad(12, 13)
                .insertNwbDataWithCarriagewayOverrides(Map.of(14L, CarriagewayTypeCode.VP));
        graphHopperDriver.rebuildCache();
        accessibilityMapServicesClient.reloadCaches();
    }

    @Given("a simple network with uni-directional road sections and bike path on shortest route")
    public void graphHopperNetworkWithUniDirectionalRoadSectionsAndCarInaccessibleCarriagewayShortestRoute() {
        GraphHopperDriver graphHopperDriver = graphHopperTestDataService.buildDirectionalNetworkWithCarInaccessibleLinks()
                .insertNwbDataWithCarriagewayOverrides(Map.of(13L, CarriagewayTypeCode.FP));
        graphHopperDriver.rebuildCache();
        accessibilityMapServicesClient.reloadCaches();
    }

    @Given("a simple network with unroutable road sections")
    public void graphHopperNetworkWithUnroutableRoadSections(List<NwbRoadSection> nwbRoadSections) {

        GraphHopperDriver graphHopperDriver = graphHopperTestDataService.buildSimpleNetwork()
                .insertNwbData();

        nwbRoadSections.forEach(nwbRoadSection -> roadSectionRepository.save(RoadSection.builder()
                .primaryKey(new NwbRoadSectionPrimaryKey(graphHopperDriver.getLastBuiltGraphVersion(), nwbRoadSection.id()))
                .junctionIdFrom(nwbRoadSection.junctionIdFrom())
                .junctionIdTo(nwbRoadSection.junctionIdTo())
                .roadOperatorType("Municipality")
                .carriagewayTypeCode("RB")
                .geometry(createRijksdriehoekLineString(geometryFactoryWgs84.createLineString(
                        new Coordinate[]{
                                new Coordinate(50, 51),
                                new Coordinate(51, 51)
                        }
                )))
                .build()));

        graphHopperDriver.rebuildCache();
        accessibilityMapServicesClient.reloadCaches();
    }

    @Given("a simple unidirectional network")
    public void graphHopperUniDirectionalNetwork() {

        GraphHopperDriver graphHopperDriver = graphHopperTestDataService.buildUniDirectionalNetwork()
                .insertNwbData();

        graphHopperDriver.rebuildCache();
        accessibilityMapServicesClient.reloadCaches();
    }

    public LineString createRijksdriehoekLineString(LineString latLongLineString) {

        return geometryFactoryRijksdriehoek.createLineString(
                new Coordinate[]{
                        crsTransformer.transformFromWgs84ToRdNew(latLongLineString).getCoordinates()[0],
                        crsTransformer.transformFromWgs84ToRdNew(latLongLineString).getCoordinates()[1]
                }
        );
    }
}
