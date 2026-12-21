# Independent Makers Marketplace (Spring Boot Lab 02)

A directory of sellers (`SellerProfile`) and the products (`Product`) they list.
Built with Java 17, Spring Boot 4.2.1, Spring Data JPA, Bean Validation and H2.

## Setup
- Requirements: JDK 17+, Maven (or the included `mvnw` wrapper)
- Database: H2 file database at `./data/makersdb`, created automatically on first start. Data survives restarts.
- Run: `mvnw.cmd spring-boot:run` (Windows) or `./mvnw spring-boot:run`, or run `IndependentMakersMarketplaceApplication` from the IDE
- Base URL: `http://localhost:8080`
- To reset the data: stop the app and delete the `data/` folder

## Project structure
`edu.sst.independentmakersmarketplace` contains `controller`, `service`, `repository`, `entity`, `dto` and `exception`.

## Endpoints

### Profiles: `/api/profiles`
| Method | Path | Java method | Success |
|---|---|---|---|
| POST | /api/profiles | create | 201 |
| GET | /api/profiles | findAll | 200 |
| GET | /api/profiles/{id} | findById | 200 |
| PUT | /api/profiles/{id} | replace | 200 |
| PATCH | /api/profiles/{id} | patch | 200 |
| GET | /api/profiles/search?tag=... | searchByTag | 200 |

### Listings: `/api/listings`
| Method | Path | Java method | Success |
|---|---|---|---|
| POST | /api/listings | create | 201 |
| GET | /api/listings | findAll | 200 |
| GET | /api/listings/{id} | findById | 200 |
| PUT | /api/listings/{id} | replace | 200 |
| PATCH | /api/listings/{id} | patch | 200 |
| GET | /api/listings/search?tag=... | searchByTag | 200 |
| GET | /api/listings/by-owner/{ownerId} | findByOwnerId | 200 |

### Examples

Create a profile:
```http
POST /api/profiles
Content-Type: application/json

{"shopName":"Clay Studio","email":"clay@example.test","description":"Makes ceramic kitchenware","categories":["ceramics"]}
```
Response `201`:
```json
{"id":1,"shopName":"Clay Studio","email":"clay@example.test","description":"Makes ceramic kitchenware","categories":["ceramics"]}
```

Create a product under that profile:
```http
POST /api/listings
Content-Type: application/json

{"name":"Glazed tea mug","description":"Handmade blue stoneware mug","tags":["drinkware"],"ownerId":1}
```
Response `201`:
```json
{"id":1,"name":"Glazed tea mug","description":"Handmade blue stoneware mug","tags":["drinkware"],"ownerId":1}
```

Search (case-insensitive, whole tag): `GET /api/listings/search?tag=DrinkWare` returns the mug. No match returns `[]`.

Listings of an owner: `GET /api/listings/by-owner/1` returns the mug. An unknown owner returns `404`.

Patch one field: `PATCH /api/profiles/1` with `{"description":"Handmade ceramics"}` changes only the description.

### Error format
```json
{"timestamp":"2026-12-19T15:00:00Z","status":404,"error":"Not Found","message":"Seller profile 9999 not found"}
```
| Status | When |
|---|---|
| 400 | Invalid input, malformed JSON, blank search tag |
| 404 | Missing profile or product, unknown owner |
| 409 | Duplicate contact email (compared ignoring case) |

## DTO decisions
- Separate Create, Replace, Patch and Response DTOs for both resources (Java records). Entities never leave the service layer.
- Create and Replace (PUT): every field is required except `description`. PUT replaces the whole editable state.
- Patch: every field is optional. Only the supplied fields change, the rest are preserved.
- Explicit `null` in PATCH is treated the same as an omitted field, so nothing changes. To clear `description`, send `""`. To clear tags or categories, send `[]`.
- Responses include the generated `id`. A product exposes `ownerId` instead of the full owner object.
- Validation: `@NotBlank`, `@Email`, `@NotNull` on request DTOs. Tags are trimmed, blanks dropped, duplicates removed.
- The relationship is `Product.owner` (`@ManyToOne` to `SellerProfile`), so `findByOwner_Id` works without a custom query.
- Tag search uses custom JPQL with a bound parameter, `lower(tag) = lower(:tag)` and `distinct`, so it matches a complete tag ignoring case and returns each record once.
- Contact email is unique at the database level and also checked in the service (ignoring case), which gives a clean 409.

## Verification results
Run with Postman (`requests.http` is the same checklist for the IntelliJ HTTP client).

Result: **25 requests, 43 assertions, 43 passed, 0 failed.**

| Check | Result |
|---|---|
| Create, list, retrieve, replace, patch, search for both modules | Pass |
| GET responses contain DTO fields only | Pass |
| Mixed-case tag search (`CERAMICS`, `DrinkWare`) | Pass |
| Search with no matches returns `[]` | Pass |
| PUT replaces the full state | Pass |
| PATCH changes one field and preserves the rest | Pass |
| PATCH with explicit `null` changes nothing | Pass |
| Invalid input returns 400 | Pass |
| Missing record returns 404 | Pass |
| Duplicate email (create, different case, and PUT) returns 409 | Pass |
| Product with unknown owner returns 404 | Pass |
| Listings for an existing owner / unknown owner | 200 / 404 |
| Data survives an application restart | Pass |