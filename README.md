# Introduction

This project is used for calculating road accessibility given certain traffic sign restrictions based on vehicle
characteristics.
Its main functional modules are a rest api service called backend and a jobs module subdivided into multiple more specialised submodules.

[Techincal details](docs/technical-details.md)

Module setup :

* Specification (API YAML definition)
* [Backend REST API](backend/README.md)
* accessibility shared core module
* Job module for various jobs that need to be in the background.

## GitHub vs Azure DevOps

This project is maintained by Nationaal Dataportaal Wegverkeer (NDW)

* It is primarily maintained within Azure Devops and mirrored to https://github.com/ndwnu/nls-accessibility-map
* It works within NDW infrastructure, with some of its constraints;
* This repository contains functionality only, data is gathered from APIs/database, but not included;
* Pipelines are not designed to be used within GitHub;
* GitHub wiki and issues aren't enabled.

## Structure

The specification module only versions the
[API YAML](specification/src/main/resources/nu/ndw/nls/accessibilitymap/specification/v2.yaml) and this JAR is used by
the `openapi-generator-maven-plugin` to generate controllers for the backend application.

## Development

1. Execute `make start-infra`.
2. Run the backend and the jobs from IntelliJ. Make sure to use at least the profile `dev`.
3. Run any component test.

## Running with representative data locally

A common pitfall is to connect your dev environment to the staging database, but this should not be done, as this will also update the
active cache versions in the staging database, which will then break the staging environment. It's better to copy the staging disk caches
to your local caches and then point to it in your local database:
1. Copy staging `cache` directory. From the repo root, run `kubectl cp --retries 5 nls-accessibility-map-api-<some-pod-id>:cache ./cache`.
2. Copy staging `active_version` table. The local table already exists (created by the infra started with `make start-infra`), so only copy
   the data.
   ```shell
   PGPASSWORD=nls-maps psql -h localhost -p 5432 -U nls-maps -d nls-maps -c 'TRUNCATE accessibility_map.active_version'
   pg_dump -h nls-postgres-staging.postgres.database.azure.com -p 5432 -U nls -d nls-maps --data-only -t accessibility_map.active_version \
     | PGPASSWORD=nls-maps psql -h localhost -p 5432 -U nls-maps -d nls-maps
   ```
   Verify that the timestamps in your local `cache` directory and `active_version` table now match.
3. In `src/main/resources/data`, copy `municipalities.yml` to `municipalities-<your-profile>.yml` and `road-operators.yml` to
   `road-operators-<your-profile>.yml`. Don't check these copies into Git.
4. Run the backend application from IntelliJ using profiles `dev,<your-profile>`.

## Window Times

In the traffic sign API, traffic signs have text signs and some text signs are of type 'TIJD' and they have a field
called 'openingHours'. This field will be using the OSM standard for opening hours:
https://wiki.openstreetmap.org/wiki/Key:opening_hours

## Pretty printing geojson

jq . c6WindowTimeSegments.geojson | sponge c6WindowTimeSegments.geojson

## Resetting the nwb updates tracking key

For receiving nwb network updates there is an event stream configured.
By renaming stream-tracking-name in the application yaml, all events will be received again.
Example:

```yaml
nu:
  ndw:
    nls:
      accessibilitymap:
        messaging:
          stream-queues:
            updateRoadSection:
              stream-tracking-name: nls-accessibility-map-api-listener-20260528
```

Also the 'MessagingBeansRegistrarTest' class MESSAGE_LISTENER_NAME property needs to be updated

## Caches

The `backend` application and the analysis jobs require the following caches to be available:

- network
- speedLimits
- trafficSigns

Without them, the backend application will start, but will not become healthy until the caches become available. The `jobs` module contains
jobs that keep the caches up to date, `InitializeCacheCommand` should always run after deployment as it will verify that the required
caches are available and will rebuild any missing caches. Caches are stored on a shared persistent volume claim and database table
`active_version` points to the active `version` on disk.

### Incompatible cache versions

When using rolling updates, there will be a brief moment where the old and new application will run alongside of each other. By incrementing
the `cache-version`, you isolate the caches and prevent that the old and new deployment use each others caches. If the cache format changes,
the `cache-version` should be incremented in the `application.yaml` configuration of the `jobs` and `backend` applications. A new
`PersistentVolumeClaim` should be used for the deployment to separate the old caches from the new caches. After deployment, the
`InitializeCacheCommand` should automatically run and initialize the new caches after which the `backend` should become healthy.
With rolling updates, this should cause zero downtime. Don't forget to delete the old persistent storage.



