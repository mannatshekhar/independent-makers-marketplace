# Independent Makers Marketplace (Spring Boot Lab 03)

A directory of sellers (`SellerProfile`) and the products (`Product`) they list.
Built with Java 17, Spring Boot 4.2.1, Spring Data JPA, Bean Validation and H2.
Lab 03 adds request validation, database pagination, custom exceptions and centralized error handling on top of Lab 02.

## Setup
- Requirements: JDK 17+, Maven (or the included `mvnw` wrapper)
- Database: H2 file database at `./data/makersdb`, created automatically on first start. Data survives restarts.
- Run: `mvnw.cmd spring-boot:run` (Windows) or `./mvnw spring-boot:run`, or run `IndependentMakersMarketplaceApplication` from the IDE
- Tests: `mvnw.cmd test`
- Base URL: `http://localhost:8080`
- To reset the data: stop the app and delete the `data/` folder

## Project structure
`edu.sst.independentmakersmarketplace` contains `controller`, `service`, `repository`, `entity`, `dto`, `exception` and `validation`.

## Endpoints

### Profiles: `/api/profiles`
| Method | Path | Java method | Success |
|---|---|---|---|
| POST | /api/profiles | create | 201 |
| GET | /api/profiles?page=&size= | findAll | 200 (page) |
| GET | /api/profiles/{id} | findById | 200 |
| PUT | /api/profiles/{id} | replace | 200 |
| PATCH | /api/profiles/{id} | patch | 200 |
| GET | /api/profiles/search?tag=&page=&size= | searchByTag | 200 (page) |

### Listings: `/api/listings`
| Method | Path | Java method | Success |
|---|---|---|---|
| POST | /api/listings | create | 201 |
| GET | /api/listings?page=&size= | findAll | 200 (page) |
| GET | /api/listings/{id} | findById | 200 |
| PUT | /api/listings/{id} | replace | 200 |
| PATCH | /api/listings/{id} | patch | 200 |
| GET | /api/listings/search?tag=&page=&size= | searchByTag | 200 (page) |
| GET | /api/listings/by-owner/{ownerId}?page=&size= | findByOwnerId | 200 (page) |

## Validation rules
| Data | Rule |
|---|---|
| Shop name, product name | Required, nonblank, 2 to 100 characters after trimming |
| Contact email | Required, valid format, at most 254 characters |
| Shop description, product description | Required, nonblank, 5 to 1000 characters after trimming |
| Categories / tags | Array required, 0 to 10 entries, each nonblank and 1 to 40 characters after trimming |
| Owner ID | Required on create and replace, positive |
| Path IDs and owner ID in the path | Positive |
| `page` | Default 0, minimum 0 |
| `size` | Default 10, 1 to 100 |
| Search `tag` | Required, nonblank, 1 to 40 characters after trimming |

Length rules after trimming use a custom constraint, `@TrimmedSize`, in the `validation` package.
Invalid requests return 400 before any data is changed.

### PATCH rules
- Omitted fields stay unchanged.
- `{}` is a valid no-op.
- An explicit `null` is rejected with 400 (the DTO setters use `@JsonSetter(nulls = Nulls.FAIL)`).
- `[]` clears the tags or categories.
- Supplied values follow the same rules as create.

## Pagination
Every collection endpoint returns:
```json
{
  "content": [ ... ],
  "page": 0,
  "size": 10,
  "totalElements": 2,
  "totalPages": 1,
  "first": true,
  "last": true
}
```
- Paging happens in the database through `Pageable`, sorted by generated ID ascending.
- Tag searches use JPQL with a bound parameter, a case-insensitive whole-tag match and `distinct`. An explicit count query keeps `totalElements` accurate for distinct results.
- An out-of-range page returns 200 with empty `content` and correct totals. With no matches, `totalPages` is 0 and both `first` and `last` are true.
- An owner ID that does not exist returns 404, and an existing owner with no products returns 200 with empty content.

## Error handling
`GlobalExceptionHandler` (`@RestControllerAdvice`) turns every failure into:
```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/profiles",
  "errors": { "shopName": "length after trimming must be between 2 and 100 characters" }
}
```
`errors` is `{}` for errors that are not about a field or parameter.

| Status | Exception or cause | Handler method |
|---|---|---|
| 404 | `SellerProfileNotFoundException` (profile or owner missing) | handleSellerProfileNotFound |
| 404 | `ProductNotFoundException` | handleProductNotFound |
| 409 | `DuplicateSellerProfileEmailException` | handleDuplicateSellerProfileEmail |
| 400 | `InvalidRequestException` | handleInvalidRequest |
| 400 | `MethodArgumentNotValidException` (body) | handleBodyValidation |
| 400 | `ConstraintViolationException`, `HandlerMethodValidationException` | handleParameterValidation |
| 400 | Unreadable body, wrong parameter type, missing parameter | handleMalformedRequest |
| 405, 415 | Unsupported method or media type (framework status kept) | dedicated handlers |
| 500 | Any other `Exception` | catchAll |

`catchAll` returns the message `Internal server error` with an empty `errors` object and logs the cause server-side.
Contact email uniqueness is enforced by a database unique constraint and also checked in the service (ignoring case); a conflict becomes the 409 error. Each request runs in a transaction, so a failed request leaves stored data unchanged.

## DTO decisions
- Separate Create, Replace, Patch and Response DTOs for both resources. Create, Replace and the response and page DTOs are Java records. The Patch DTOs are classes so that "field omitted" can be told apart from "field sent as null".
- Entities never leave the service layer. A product exposes `ownerId` instead of the owner object.
- Page DTOs: `SellerProfilePageResponse` and `ProductPageResponse`.
- Tags are trimmed, blanks are dropped and duplicates removed before saving.

## Verification results
Postman collection: `postman/makers-lab03.postman_collection.json` (run it on an empty database).

Result: **81 requests, 243 assertions, 243 passed, 0 failed.**

| Area | Checked |
|---|---|
| Valid Lab 02 requests | Create, list, get, PUT, PATCH and search on both modules |
| Invalid POST, PUT and PATCH | Blank, too short, too long, wrong email, too many tags, blank tags, missing fields, owner ID 0 |
| Invalid IDs and paging | ID 0, negative or non-numeric, `page=-1`, `size=0`, `size=101`, `size=abc`, missing, blank or 41-character tag |
| All five paginated routes | Defaults, first, middle and last page, `size=1`, out-of-range page |
| Empty and out-of-range results | `totalPages` 0, empty `content`, existing owner with no products |
| Tag search | Mixed case `CERAMICS` and `CeRaMiCs`; a product tagged `ceramics` and `CERAMICS` is returned once with correct totals |
| Missing resources | 404 for profile, product, unknown owner and unknown owner on create or PATCH |
| Duplicate email | 409 on create (different case), PUT and PATCH, with data unchanged afterwards |
| Malformed requests | Bad JSON, missing body, explicit `null` in PATCH, 405, 415 |
| Failed requests change nothing | Counts and field values re-checked after failures |
| `catchAll` | Unit test `GlobalExceptionHandlerTest` returns the safe 500 and logs the cause |