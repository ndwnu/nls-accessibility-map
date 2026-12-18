Feature: Accessibility V2

  Scenario: Get - Vehicle width 2 meters - Destination reachable
    Given a simple network

    And with traffic sign conditions
      | name  | vehicleType                                                         | widthInM | heightInM |
      | C12   | bus,car,deliveryVan,moped,motorcycle,taxi,agriculturalVehicle,truck |          |           |
      | C18   |                                                                     | 1.9      |           |
      | C19   |                                                                     |          | 1.9       |
      | truck | truck                                                               |          |           |

    And with traffic signs
      | startNodeId | endNodeId | fraction | rvvCode | restrictions | exemptions | directionType | regulationOrderId | id                                   |
      | 5           | 11        | 0.5      | C12     | C12          |            | FORTH         |                   | 00000000-0000-4000-0000-000000000001 |
      | 6           | 1         | 0.9      | C18     | C18          |            | BACK          |                   | 00000000-0000-4000-0000-000000000002 |
      | 3           | 4         | 0.1      | C19     | C19          |            | BACK          |                   | 00000000-0000-4000-0000-000000000003 |
      | 3           | 4         | 0.9      | C19     | C19          |            | BACK          |                   | 00000000-0000-4000-0000-000000000004 |
      | 8           | 2         | 0.5      | C12     | C12          | truck      | BACK          |                   | 00000000-0000-4000-0000-000000000004 |
    And run TrafficSignUpdateCache
    And with speed limits
      | startNodeId | endNodeId | forwardAverageSpeedLimit | backwardAverageSpeedLimit |
      | 5           | 11        | 30                       | 20                        |
    And run SpeedLimitUpdateCache
    When request accessibility geojson for truck2MetersWide-destination3-7
    Then we expect accessibility geojson response truck2MetersWide-destination3-7

    When request accessibility geojson for truck2MetersWide-destination3-7-onlyAccessible
    Then we expect accessibility geojson response truck2MetersWide-destination3-7-onlyAccessible

    When request accessibility geojson for truck2MetersWide-destination3-7-onlyInaccessible
    Then we expect accessibility geojson response truck2MetersWide-destination3-7-onlyInaccessible

  Scenario: Get - Dynamic restriction on node should only block edges with the same road section id
    Given a simple network
    When request accessibility geojson for dynamicRestrictionOnNode
    Then we expect accessibility geojson response dynamicRestrictionOnNode

  Scenario: Get - Vehicle emission class euro 3 - Destination unreachable
    Given a simple network

    And with traffic signs
      | startNodeId | endNodeId | fraction | rvvCode | directionType | regulationOrderId | id                                   |
      | 6           | 1         | 0.1      | C22a    | FORTH         | zone-zero         | 00000000-0000-4000-0000-000000000001 |
      | 6           | 1         | 0.9      | C22a    | BACK          | zone-zero         | 00000000-0000-4000-0000-000000000002 |
      | 1           | 2         | 0.1      | C22a    | FORTH         | zone-zero         | 00000000-0000-4000-0000-000000000003 |
      | 1           | 2         | 0.9      | C22a    | BACK          | zone-zero         | 00000000-0000-4000-0000-000000000004 |
    And run TrafficSignUpdateCache
    When request accessibility geojson for truck-emissionEuro3-destination1-2-dynamicRestrictions
    Then we expect accessibility geojson response truck-emissionEuro3-destination1-2-unreachable

    When request accessibility geojson for truck-emissionEuro3-destination3-7-dynamicRestrictions
    Then we expect accessibility geojson response truck-emissionEuro3-destination3-7-unreachable

    When request accessibility geojson for truck-emissionEuro3-destination1-2-dynamicRestrictions-effectivelyAccessible
    Then we expect accessibility geojson response truck-emissionEuro3-destination1-2-unreachable-effectivelyAccessible

  Scenario: Get - Vehicle emission class euro 3 - Destination unreachable - road operator exemption url
    Given a simple network with road operator code WS14

    And with traffic signs
      | startNodeId | endNodeId | fraction | rvvCode | directionType | regulationOrderId | id                                   |
      | 6           | 1         | 0.1      | C22a    | FORTH         | zone-zero         | 00000000-0000-4000-0000-000000000001 |
      | 6           | 1         | 0.9      | C22a    | BACK          | zone-zero         | 00000000-0000-4000-0000-000000000002 |
      | 1           | 2         | 0.1      | C22a    | FORTH         | zone-zero         | 00000000-0000-4000-0000-000000000003 |
      | 1           | 2         | 0.9      | C22a    | BACK          | zone-zero         | 00000000-0000-4000-0000-000000000004 |
    And run TrafficSignUpdateCache
    When request accessibility geojson for truck-emissionEuro3-destination1-2-dynamicRestrictions
    Then we expect accessibility geojson response truck-emissionEuro3-destination1-2-unreachable-withExemptionUrl

  Scenario: Get - Vehicle emission class euro 3 - Destination effectively accessible
    Given a simple network
    And with traffic signs
      | startNodeId | endNodeId | fraction | rvvCode | directionType | regulationOrderId | id                                   |
      | 6           | 1         | 0.1      | C22a    | FORTH         | zone-zero         | 00000000-0000-4000-0000-000000000001 |
      | 6           | 1         | 0.9      | C22a    | BACK          | zone-zero         | 00000000-0000-4000-0000-000000000002 |
      | 1           | 2         | 0.1      | C22a    | FORTH         | zone-zero         | 00000000-0000-4000-0000-000000000003 |
    And run TrafficSignUpdateCache
    When request accessibility geojson for truck-emissionEuro3-destination1-2-dynamicRestrictions-effectivelyAccessible
    Then we expect accessibility geojson response truck-emissionEuro3-destination1-2-reachable-effectivelyAccessible
    When request accessibility geojson for truck-emissionEuro3-destination1-2-dynamicRestrictions
    Then we expect accessibility geojson response truck-emissionEuro3-destination1-2-unreachable-oneway

  Scenario: Get - Vehicle emission class euro 3 - Destination on junction node - Destination unreachable
    Given a simple network
    And with traffic signs
      | startNodeId | endNodeId | fraction | rvvCode | directionType | regulationOrderId | id                                   |
      | 6           | 1         | 0.1      | C22a    | FORTH         | zone-zero         | 00000000-0000-4000-0000-000000000001 |
      | 6           | 1         | 0.9      | C22a    | BACK          | zone-zero         | 00000000-0000-4000-0000-000000000002 |
      | 1           | 2         | 0.1      | C22a    | FORTH         | zone-zero         | 00000000-0000-4000-0000-000000000003 |
      | 1           | 2         | 0.9      | C22a    | BACK          | zone-zero         | 00000000-0000-4000-0000-000000000004 |
    And run TrafficSignUpdateCache
    When request accessibility geojson for truck-emissionEuro3-destination1-1-dynamicRestrictions
    Then we expect accessibility geojson response truck-emissionEuro3-destination1-1-unreachable-junction

  Scenario: Get - Vehicle emission class euro 3 - Destination on junction node - Destination reachable via another road section
    Given a simple network
    And with traffic signs
      | startNodeId | endNodeId | fraction | rvvCode | directionType | regulationOrderId | id                                   |
      | 6           | 1         | 0.1      | C22a    | FORTH         | zone-zero         | 00000000-0000-4000-0000-000000000001 |
      | 6           | 1         | 0.9      | C22a    | BACK          | zone-zero         | 00000000-0000-4000-0000-000000000002 |
      | 1           | 2         | 0.1      | C22a    | FORTH         | zone-zero         | 00000000-0000-4000-0000-000000000003 |
    And run TrafficSignUpdateCache
    When request accessibility geojson for truck-emissionEuro3-destination1-5-dynamicRestrictions
    Then we expect accessibility geojson response truck-emissionEuro3-destination1-5-reachable-junction

  Scenario: Get - Bounding box inner circle - Destination reachable
    Given a simple network
    When request accessibility geojson for boundingBox-destination3-7
    Then we expect accessibility geojson response boundingBox-destination3-7

  Scenario: Get - Bounding box inner circle - Custom restrictions - Destination unreachable
    Given a simple network
    When request accessibility geojson for boundingBox-destination3-7-unreachable
    Then we expect accessibility geojson response boundingBox-destination3-7-unreachable

  Scenario: Get - network with uni-directional roads and car inaccessible roads sections will not be included
    Given a simple network with uni-directional road sections and car inaccessible carriageway types
    When request accessibility geojson for truck2MetersWide-destination3-7
    Then we expect accessibility geojson response truck2MetersWide-destination3-7-network-has-missing-roads

  Scenario: Get - request with destination on footpath will be snapped to nearest car accessible road
    Given a simple network with uni-directional road sections and car inaccessible carriageway types
    When request accessibility geojson for truck2MetersWide-destination9-1
    Then we expect accessibility geojson response truck2MetersWide-destination9-1-snapped-to-2

  Scenario: Get - request with destination on an island with only car inaccessible road sections returns a bad request
    Given a simple network with an island that only has a car inaccessible road section
    When request accessibility geojson for truck2MetersWide-destination-on-car-inaccessible-island
    Then we expect accessibility error response with status 400 and message "Location could not be resolved at 30.0, 30.0005. Please try a different location that is closer to actual road sections in the network."

  Scenario: Get - request with unreachable destination on fastest route over bike path will be ignored by reasons routing
    Given a simple network with uni-directional road sections and bike path on shortest route
    And with traffic sign conditions
      | name | vehicleType |
      | C12  | truck       |
    And with traffic signs
      | startNodeId | endNodeId | fraction | rvvCode | restrictions | exemptions | directionType | regulationOrderId | id                                   |
      | 7           | 8         | 0.1      | C12     | C12          |            | FORTH         |                   | 00000000-0000-4000-0000-000000000001 |
      | 7           | 8         | 0.9      | C12     | C12          |            | BACK          |                   | 00000000-0000-4000-0000-000000000002 |
      | 11          | 7         | 0.1      | C12     | C12          |            | FORTH         |                   | 00000000-0000-4000-0000-000000000003 |
      | 11          | 7         | 0.9      | C12     | C12          |            | BACK          |                   | 00000000-0000-4000-0000-000000000004 |
    And run TrafficSignUpdateCache
    When request accessibility geojson for truck2MetersWide-destination5-4-unreachable
    Then we expect accessibility geojson response truck2MetersWide-destination5-4-unreachable

  Scenario: Get - request with unreachable destination on unidirectional road will return reasons
    Given a simple network with uni-directional road sections and bike path on shortest route
    And with traffic sign conditions
      | name | vehicleType |
      | C12  | truck       |
    And with traffic signs
      | startNodeId | endNodeId | fraction | rvvCode | restrictions | exemptions | directionType | regulationOrderId | id                                   |
      | 5           | 6         | 0.1      | C12     | C12          |            | BACK          |                   | 00000000-0000-4000-0000-000000000001 |
      | 1           | 2         | 0.9      | C12     | C12          |            | BACK          |                   | 00000000-0000-4000-0000-000000000002 |

    And run TrafficSignUpdateCache
    When request accessibility geojson for boundingBox-destination1-1
    Then we expect accessibility geojson response boundingBox-destination1-1

  Scenario: Get - request with unreachable destination on unidirectional network should return reasons
    Given a simple unidirectional network
    And with traffic sign conditions
      | name | vehicleType |
      | C12  | truck       |
    And with traffic signs
      | startNodeId | endNodeId | fraction | rvvCode | restrictions | exemptions | directionType | regulationOrderId | id                                   |
      | 3           | 4         | 0.5      | C12     | C12          |            | FORTH         |                   | 00000000-0000-4000-0000-000000000001 |
    And run TrafficSignUpdateCache
    When request accessibility geojson for boundingBox-from10-10-destination1-1
    Then we expect accessibility geojson response boundingBox-from10-10-destination1-1

  Scenario: Get - request with a visiting window only applies traffic signs that are valid during that window
    Given a simple network

    And with traffic sign conditions
      | name  | vehicleType                                                         | widthInM | heightInM | timeValidity      |
      | C12   | bus,car,deliveryVan,moped,motorcycle,taxi,agriculturalVehicle,truck |          |           | Mo-Fr 06:00-09:00 |
      | C18   |                                                                     | 1.9      |           | Mo-Fr 06:00-09:00 |
      | C19   |                                                                     |          | 1.9       | Mo-Fr 06:00-09:00 |
      | truck | truck                                                               |          |           | Mo-Fr 06:00-09:00 |

    And with traffic signs
      | startNodeId | endNodeId | fraction | rvvCode | restrictions | exemptions | directionType | regulationOrderId | id                                   |
      | 5           | 11        | 0.5      | C12     | C12          |            | FORTH         |                   | 00000000-0000-4000-0000-000000000001 |
      | 6           | 1         | 0.9      | C18     | C18          |            | BACK          |                   | 00000000-0000-4000-0000-000000000002 |
      | 3           | 4         | 0.1      | C19     | C19          |            | BACK          |                   | 00000000-0000-4000-0000-000000000003 |
      | 3           | 4         | 0.9      | C19     | C19          |            | BACK          |                   | 00000000-0000-4000-0000-000000000004 |
      | 8           | 2         | 0.5      | C12     | C12          | truck      | BACK          |                   | 00000000-0000-4000-0000-000000000004 |
    And run TrafficSignUpdateCache
    And with speed limits
      | startNodeId | endNodeId | forwardAverageSpeedLimit | backwardAverageSpeedLimit |
      | 5           | 11        | 30                       | 20                        |
    And run SpeedLimitUpdateCache
    When request accessibility geojson for truck2MetersWide-destination3-7-insideTimeValidity
    Then we expect accessibility geojson response truck2MetersWide-destination3-7

    When request accessibility geojson for truck2MetersWide-destination3-7-outsideTimeValidity
    Then we expect accessibility geojson response truck2MetersWide-destination3-7-outsideTimeValidity
