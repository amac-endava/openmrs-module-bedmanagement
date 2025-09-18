# Bed Management module

## Overview

The Bed Management module brings in the data model, DAO entities, services and REST API layers for managing beds, admission locations and all other backend entities that relates to IPD Ward Management.
This module was originally built and bundled within the [Bahmni distribution](https://github.com/Bahmni/openmrs-distro-bahmni) of OpenMRS, though is not limited to use by Bahmni.

> Note that its _admin_ UI is shipped as an OWA, see [here](owa/README.md) for more details about it.
> The module can be run without the OpenMRS owa module, which will provide access to API and web services.  The owa module is required as a companion module to run the bundled admin UI.

## Bed State Attribute

The Bed Management module now includes a new `state` attribute for beds to track their maintenance status. This attribute is separate from the existing `status` attribute which tracks occupancy (AVAILABLE/OCCUPIED).

### Bed State Values

The `state` attribute can have the following enum values:

- `NEW` - A newly created bed that is ready for use
- `NEEDS_MAINTENANCE` - A bed that requires maintenance and should not be assigned to patients
- `OUT_OF_ORDER` - A bed that is temporarily out of service and cannot be used

### REST API Usage

The bed state is exposed through the REST API and can be used in the following ways:

#### Creating a Bed with State

```json
POST /openmrs/ws/rest/v1/bed
{
  "bedNumber": "BED-001",
  "bedType": "General Bed",
  "row": 1,
  "column": 1,
  "locationUuid": "8d6c993e-c2cc-11de-8d13-0010c6dffd0f",
  "status": "AVAILABLE",
  "state": "NEW"
}
```

#### Updating Bed State

```json
POST /openmrs/ws/rest/v1/bed/{uuid}
{
  "state": "NEEDS_MAINTENANCE"
}
```

#### Getting Bed with State

```json
GET /openmrs/ws/rest/v1/bed/{uuid}
```

Response:
```json
{
  "uuid": "bed-uuid-here",
  "bedNumber": "BED-001",
  "status": "AVAILABLE",
  "state": "NEEDS_MAINTENANCE",
  "bedType": {
    "name": "General Bed",
    "uuid": "bed-type-uuid"
  },
  "row": 1,
  "column": 1
}
```

### Default Behavior

- When creating a new bed without specifying a state, it defaults to `NEW`
- The state attribute is validated - only valid enum values are accepted
- Invalid state values will result in an HTTP 400 Bad Request error

### Atom Feed Events

Bed state changes are published through Atom Feed events when the `atomfeed.publish.eventsForBedChange` global property is enabled. The event URL pattern includes the bed state in the response:

```
/openmrs/ws/rest/v1/bed/{uuid}?v=custom:(uuid,bedNumber,status,state,bedType)
```

## Contributing

When sending a pull request to this repository, please ask someone working on the Bahmni product to help review and merge
the pull request. You can do this by posting to https://talk.openmrs.org/c/software/bahmni
