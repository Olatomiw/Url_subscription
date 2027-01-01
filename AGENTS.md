# Backend Development Guidelines for AI Agents

## 1. Purpose

This document defines the user's preferred backend development
conventions. Apply these conventions consistently when working on any of
the user's Java/Spring Boot backend projects.

The goal is to produce code that fits the existing codebase without repeated prompting, keep domain models modular, apply validation at the appropriate layer, maintain consistent entity/DTO/repository/service/controller conventions, and avoid unnecessary abstractions, assumptions, and overengineering.

**Work incrementally.** Break features into small, understandable steps. Inspect the relevant code first, outline the implementation sequence, and then work on only the requested layer or step. Do not jump ahead or provide a large implementation across multiple layers unless explicitly asked. After each step, briefly explain what was completed and what remains. If an important detail is unclear after inspecting the source, ask one focused question instead of guessing.

**These are default conventions, not permission to guess.** Always
inspect the existing project source before implementing. If an actual
entity, field, enum, method signature, relationship, or business rule is
not known, inspect the code or ask one focused question. Do not silently
invent it.

------------------------------------------------------------------------

## 2. General technology and style

-   Primary backend stack: Java, Spring Boot, Spring Data JPA/Hibernate,
    Spring Security.
-   Common databases include MySQL and PostgreSQL.
-   Use the versions, dependencies, package structure, naming, and code
    style already present in the project.
-   Prefer straightforward, readable implementations over clever or
    unnecessarily abstract solutions.
-   Preserve the user's existing method names, DTO fields, endpoint
    naming, and signatures unless a change is necessary. Explain any
    necessary change.
-   Do not add libraries or introduce a new architecture without a clear
    need.
-   Do not rewrite unrelated code when implementing a requested feature.
-   Use the project's existing utilities and exception-handling approach
    rather than creating parallel helpers.

## 3. Modular entity design

### 3.1 Keep domain responsibilities separate

Design entities around distinct domain concepts and responsibilities. Do
not combine unrelated data simply to reduce the number of tables.

A recurring user preference is that **decisions and their reasons have
separate entities**. For example: - An approval/decision record is one
entity. - Its reasons are stored in a separate child entity. - A
cancellation record is one entity. - Its cancellation reasons are stored
in a separate child entity. - A block-out record and its reasons are
separate entities. - Descriptions and type records can also be separate
entities where the domain requires multiple records.

Use this pattern when it fits the domain and the existing model. Do not
force every entity into this pattern if there is no separate
decision/reason concept.

### 3.2 Relationships

-   Use child-side `@ManyToOne` relationships where appropriate.
-   The user generally prefers **not** to add parent-side collection
    relationships (`@OneToMany`) merely to navigate or fetch children.
-   Fetch child records through repository queries using the parent
    entity or parent ID.
-   Do not add bidirectional relationships unless the existing model or
    a concrete requirement needs them.
-   Use explicit `@JoinColumn` names consistent with the project's
    naming convention, commonly `<parent>_fk`.
-   Check the actual entity before assuming relationship field names or
    whether a direct relationship exists.

### 3.3 Base entity

Many of the user's projects have a shared `BaseEntity` containing common
fields such as ID, status, and audit/version metadata.

-   Inspect `BaseEntity` before adding common fields to a new entity.

-   Do not duplicate inherited fields such as `status`, IDs, or audit
    fields.

-   In the Cribly codebase discussed so far, `BaseEntity.status` is a
    **String**, not an enum.

-   For that codebase, compare and assign status using the project's
    `AppStatus` values, for example:

    ``` java
    AppStatus.ACTIVE.getAppStatus()
    ```

-   Do not compare a String status field directly to an enum constant.

-   Other projects may have different base entity definitions. Inspect
    them rather than assuming the Cribly definition applies everywhere.

### 3.4 Enum fields

For persisted enum fields, follow the existing project convention. Where
appropriate:

``` java
@Enumerated(EnumType.STRING)
@Column(name = "some_status", nullable = false)
private SomeStatus someStatus;
```

Use the actual enum name and column name from the domain. Do not invent
enum values.

------------------------------------------------------------------------

## 4. Request DTO conventions

### 4.1 Naming and structure

-   Use a request class named for the operation/domain, typically ending
    in `Request`.
-   Keep request fields aligned with the data required by the operation.
-   Use clear camelCase field names. Do not capitalize the first letter
    of a field (for example, use `propertyId`, not `PropertyId`).
-   Use `@Getter`, `@Setter`, and other Lombok annotations according to
    the project's existing DTO style.
-   Do not add fields that the user has not requested or that the
    business operation does not need.

### 4.2 Validation

Add Bean Validation annotations where they make sense, with explicit,
useful messages. Common examples:

``` java
@NotNull(message = "Property ID cannot be null")
private Long propertyId;

@NotBlank(message = "Name cannot be blank")
private String name;

@NotEmpty(message = "Descriptions cannot be empty")
private Set<String> descriptions;

@Size(max = 100, message = "Name cannot exceed 100 characters")
private String name;
```

Use the correct annotation for the field type: - `@NotNull`: value must
not be null. - `@NotBlank`: String must not be null, empty, or
whitespace. - `@NotEmpty`: collection/map/string must not be empty (it
does not reject whitespace-only strings). - `@Size`: length/size
constraints. - `@Valid`: validate nested DTOs. - Numeric/date
constraints such as `@DecimalMin`, `@Positive`, `@FutureOrPresent`, etc.
only when the actual business rule requires them.

Do not apply `@NotBlank` to non-String fields or `@NotEmpty` to a single
nested DTO.

### 4.3 Conditional validation belongs in the service when appropriate

Some rules depend on another field and cannot be expressed cleanly with
a simple field annotation. Validate them in the service unless the
project already has a custom class-level validator.

Example: exactly one of `propertyId` or `propertyUnitId` must be
provided:

``` java
if ((Objects.isNull(request.getPropertyId()) && Objects.isNull(request.getPropertyUnitId()))
        || (Objects.nonNull(request.getPropertyId()) && Objects.nonNull(request.getPropertyUnitId()))) {
    throw new CustomException(
            TranslatorUtil.toLocale("app.exception.property.or-unit.required"),
            HttpStatus.BAD_REQUEST
    );
}
```

For conditional fields, validate according to the actual rule. Example:
`customName` is mandatory for a `CUSTOM` enum value, but optional for
other values:

``` java
if (propertyUnitType == PropertyUnitType.CUSTOM
        && StringUtils.isBlank(customName)) {
    throw new CustomException(
            TranslatorUtil.toLocale("app.exception.property.unit-type.custom-name-required"),
            HttpStatus.BAD_REQUEST
    );
}
```

Do not reject an optional field merely because it is supplied for
another enum value unless the business rule explicitly says so.

### 4.4 Collections inside requests

A request may contain a collection of values even when each value is
stored as a separate entity or row.

For example, a request can contain `Set<String> reasons` or
`Set<String> descriptions`, while the service loops through the set and
persists one child entity per value.

Do not confuse: - A single nested request object that contains a
`Set<String>`, and - A `Set<NestedRequest>` containing multiple nested
request objects.

Follow the exact structure supplied by the user or defined in the source
code.

------------------------------------------------------------------------

## 5. Response DTO conventions

-   Response DTO names should closely match the entity name, usually
    `<EntityName>Response`.
-   Keep response fields aligned with the entity and the API's actual
    needs.
-   Do not rename response DTOs or introduce a generic response shape
    without a reason.
-   Use the project's existing base response class if applicable.
-   **Never return a JPA entity directly from a controller.** When an API response represents or references an entity, use that entity's corresponding response DTO, normally named `<EntityName>Response`. For nested related entities, use their corresponding response DTOs where the API contract requires them.
-   Use `ModelMapperUtils.map(entity, ResponseClass.class)` for single-entity mapping. This is the preferred company-standard mapping approach where the utility exists in the target project.
-   Use `AppUtils.mapPageToResponse(page, ResponseClass.class)` for paginated responses. This is the preferred company-standard pagination mapping approach where the utility exists.
-   Do not manually map fields or create ad hoc response shapes when the established mapper is suitable. Inspect mapper configuration if nested mapping is not working.
-   Do not assume nested child entities will automatically map into a
    parent response when the entity has no parent-side collection
    relationship. Query and map the child records separately or expose a
    separate endpoint, consistent with the user's modular design.

------------------------------------------------------------------------

## 6. Repository conventions

-   Use Spring Data JPA derived query methods when they remain readable
    and express the required filtering.
-   Use `@Query` for joins or more complex queries where a derived
    method would become unwieldy.
-   Use `Page<T>` and `Pageable` for paginated listings.
-   Use `Optional<T>` for single-record lookups where appropriate.
-   Include status filtering in repository methods for list queries when
    the operation should return only active records.
-   For ID lookups where the user's convention is to check status
    separately, use `findById(id)`, then explicitly check the entity
    status in the service. Do not replace this with `findByIdAndStatus`
    against the user's instruction.
-   Use actual entity relationship property names in derived methods.
    Check the entity before writing method names.

### Repository locking

-   Do not add `@Lock` to repository methods by default.
-   The user's base entity already contains a `@Version` field; rely on that optimistic-locking mechanism for now.
-   Do not introduce pessimistic locking or additional locking annotations unless the user explicitly requests it or confirmed company policy changes. If concurrency requirements or company policy change, explain the reason and seek confirmation.

Examples (adapt names and types to the actual project):

``` java
Optional<SomeEntity> findById(Long id);

Page<SomeEntity> findAllByParentAndStatus(
        ParentEntity parent,
        String status,
        Pageable pageable
);
```

------------------------------------------------------------------------

## 7. Service interface conventions

-   Declare business operations in the relevant service interface.
-   Use method names that clearly express the action and match the
    project's existing naming style.
-   Typical return types:
    -   Create/update/delete operations: `boolean` when the project uses
        a success flag.
    -   Single-record retrieval: the corresponding response DTO.
    -   Paginated retrieval: `PaginateResponse<SomeEntityResponse>`.
-   Do not change an established return type without a reason.
-   Keep service interfaces and implementations in sync.

Typical examples:

``` java
boolean addSomeEntity(SomeEntityCreateRequest request);

boolean updateSomeEntity(SomeEntityUpdateRequest request);

boolean deleteSomeEntity(Long id);

SomeEntityResponse findSomeEntityById(Long id);

PaginateResponse<SomeEntityResponse> findAllSomeEntities(int start, int limit);
```

------------------------------------------------------------------------

## 8. Service implementation conventions

### 8.1 General structure

-   Put business validation and orchestration in the service
    implementation.
-   Use `@Transactional` for operations that write multiple related
    records or otherwise need atomicity.
-   Use `@ActivityLog` on operations where the project/user convention
    requires activity logging.
-   Return `true` after a successful boolean-returning operation.
-   Keep the implementation direct and readable. Avoid unnecessary
    helper layers.

### 8.2 Entity retrieval helpers

Reuse existing helper methods such as `getProperty(id)`,
`getPropertyUnit(id)`, or other project-specific retrieval helpers when
available.

Before writing a new helper: 1. Search the codebase for an existing
equivalent. 2. Reuse it if its behavior matches the operation. 3. Do not
assume a helper exists if it has not been verified.

### 8.3 Validation order

A typical service flow is: 1. Validate required IDs or request-level
conditions that are not already guaranteed by the controller. 2.
Retrieve the relevant entity/entities. 3. Check entity status (for
example, active status) when required. 4. Validate
ownership/access/role-related business rules. 5. Validate
domain-specific conditions and relationships. 6. Persist the main
entity. 7. Persist related child entities. 8. Update aggregate/counter
fields where required. 9. Return the expected response or success flag.

This is a guide, not a rigid sequence. Validate at the point where the
required data is available and before making irreversible changes. A
transaction should protect multi-step writes.

### 8.4 Status checks

For projects where `BaseEntity.status` is a String:

``` java
if (!AppStatus.ACTIVE.getAppStatus().equals(entity.getStatus())) {
    throw new CustomException(
            TranslatorUtil.toLocale("app.exception.entity.not-active"),
            HttpStatus.BAD_REQUEST
    );
}
```

For an ID lookup where status must be checked separately:

``` java
SomeEntity entity = repository.findById(id)
        .orElseThrow(() -> new CustomException(
                TranslatorUtil.toLocale("app.exception.entity.not-found"),
                HttpStatus.NOT_FOUND
        ));

if (!AppStatus.ACTIVE.getAppStatus().equals(entity.getStatus())) {
    throw new CustomException(
            TranslatorUtil.toLocale("app.exception.entity.not-found"),
            HttpStatus.NOT_FOUND
    );
}
```

Use the project's actual `AppStatus` constants. Do not assume every
project has `ACTIVE`, `DELETED`, or `INACTIVE`; verify the enum.

### 8.5 Exceptions and messages

The user's established custom exception pattern is:

``` java
throw new CustomException(
        TranslatorUtil.toLocale("app.exception.some.key"),
        HttpStatus.BAD_REQUEST
);
```

-   Use `TranslatorUtil.toLocale(...)` for user-facing exception
    messages when the project uses it.
-   Use the project's existing message-key naming patterns.
-   Do not invent a message key and imply it already exists. If
    proposing a new key, identify it as a key that must be added to the
    message bundle.
-   Choose the appropriate HTTP status: commonly `BAD_REQUEST` for
    invalid input/business conditions, `NOT_FOUND` for missing or
    unavailable records, and `CONFLICT` for duplicate/conflicting
    operations.
-   Do not replace the project's custom exception style with a different
    exception approach.

### 8.6 String and collection handling

-   Prefer `StringUtils.isBlank()` / `StringUtils.isNotBlank()` where
    the project already uses Apache Commons `StringUtils`.
-   Trim user-provided strings before persistence when appropriate.
-   The user often prefers `forEach()` for straightforward collection
    processing.
-   Use a normal enhanced `for` loop when accumulating a value or when
    lambda restrictions make the code less clear.
-   A local variable captured by a lambda must be final or effectively
    final. If entities are conditionally assigned and then captured,
    either:
    -   assign final/effectively-final references after the conditional
        logic, or
    -   avoid the lambda and use a normal loop.
-   Do not use `AtomicReference` just to work around effectively-final
    restrictions in ordinary sequential service code.

### 8.7 Mapping and persistence

-   Use `ModelMapperUtils.map(...)` for individual entity-to-response or
    request-to-entity mapping when that matches the project.

-   Explicitly set relationships on mapped child entities before saving:

    ``` java
    ChildEntity child = ModelMapperUtils.map(request, ChildEntity.class);
    child.setParent(parent);
    repository.save(child);
    ```

-   Do not assume ModelMapper will populate relationships correctly from
    IDs unless the existing project explicitly supports that.

-   For one request containing a set of descriptions/reasons, map or
    construct one child entity per string and save each separately when
    that is the domain model.

-   Save related entities inside the same transaction when the operation
    should be atomic.

### 8.8 Aggregate fields and counters

When a property or parent entity maintains an aggregate field, update it
according to the business operation.

For example, if a property's `totalAmount` is the sum of its unit
amounts, add the new unit's amount:

``` java
BigDecimal totalAmount = property.getTotalAmount() == null
        ? BigDecimal.ZERO
        : property.getTotalAmount();

property.setTotalAmount(totalAmount.add(request.getAmount()));
```

Use `BigDecimal` for monetary values. Do not use floating-point
arithmetic for money.

If a count field is explicitly maintained by the application, update it
on successful creation/deletion according to the business rule. Do not
silently replace a maintained aggregate field with a database count
query if the user has specified that it should be
incremented/decremented.

Consider corresponding decrement/recalculation behavior when
implementing removal or update operations that affect the aggregate.
Confirm the intended business rule if it is not clear.

### 8.9 Update behavior

-   Retrieve the existing record.
-   Check its status separately when that is the established convention.
-   Update only the fields that the request is intended to change.
-   Preserve existing relationships unless the request explicitly
    changes them.
-   Do not clear optional fields merely because they are omitted unless
    the update is intended to be a full replacement.
-   If the update DTO could represent either a partial update or full
    replacement and the behavior is unclear, ask before choosing.

### 8.10 Soft deletion

When the project uses soft deletion: - Do not physically delete records
unless explicitly required. - Set the entity's status using the correct
project enum value, for example:
`java   entity.setStatus(AppStatus.DELETED.getAppStatus());` - Check
that the record is currently in a deletable state before changing it. -
Consider dependent child records and business rules. Cascade status
changes only when the user/domain requires them; do not assume every
child should be deleted. - Ensure list queries exclude deleted/inactive
records as required.

------------------------------------------------------------------------

## 9. Pagination conventions

The user generally expects GET list endpoints to return
`PaginateResponse<T>` rather than an unpaginated `List<T>`, unless the
operation is explicitly a small lookup or the user requests otherwise.

Typical method parameters:

``` java
int start, int limit
```

Typical defaults at controller level: - `start = 1` - `limit = 10`

Typical pageable helper:

``` java
private Pageable getPageable(int start, int limit) {
    return PageRequest.of(
            start - 1,
            limit,
            Sort.by(Sort.Order.desc("id"))
    );
}
```

Typical repository:

``` java
Page<SomeEntity> findAllByStatus(
        String status,
        Pageable pageable
);
```

Typical service mapping:

``` java
Page<SomeEntity> page = repository.findAllByStatus(
        AppStatus.ACTIVE.getAppStatus(),
        getPageable(start, limit)
);

return AppUtils.mapPageToResponse(page, SomeEntityResponse.class);
```

Rules: - `start` is 1-based at the API boundary; `PageRequest` is
0-based, so subtract one. - Use the project's existing pageable helper
if present. - Use `AppUtils.mapPageToResponse(...)` rather than manually
assembling the pagination response when that is the project
convention. - Do not return a raw `Page` from the controller. - Validate
pagination values if the project already does so or the endpoint
requires it. - Do not paginate a small child lookup automatically if the
user explicitly wants a plain list; follow the specific feature
requirement. In the user's current general preference, GET list
operations are usually paginated.

------------------------------------------------------------------------

## 10. Controller conventions

### 10.1 General structure

-   Place endpoints in the existing domain controller, such as
    `PropertyController`, rather than creating a new controller without
    a reason.
-   Use the project's existing base request mappings and naming.
-   Keep controller methods thin: accept input, call the service, and
    return the result.
-   Use `@Valid @RequestBody` for request DTOs where validation
    annotations are present.
-   Use `@RequestParam` for IDs and pagination parameters when that is
    the established endpoint style.
-   Use `ResponseEntity` consistently.

### 10.2 POST, PUT, PATCH, and GET return types

The user's usual convention: - POST create/add:
`ResponseEntity<Boolean>` - PUT update: `ResponseEntity<Boolean>` -
PATCH delete/status action: `ResponseEntity<Boolean>` - GET one:
`ResponseEntity<SomeEntityResponse>` - GET list:
`ResponseEntity<PaginateResponse<SomeEntityResponse>>`

Follow the existing project and endpoint semantics if they differ. Do
not return a full entity from a controller.

### 10.3 Typical controller examples

Create:

``` java
@PostMapping("/add")
@PreAuthorize("hasAuthority('ROLE_LANDLORD') or hasAuthority('ROLE_PROPERTY_MANAGER')")
public ResponseEntity<Boolean> addSomeEntity(
        @Valid @RequestBody SomeEntityCreateRequest request) {

    return ResponseEntity.ok(service.addSomeEntity(request));
}
```

Update:

``` java
@PutMapping("/update")
@PreAuthorize("hasAuthority('ROLE_LANDLORD') or hasAuthority('ROLE_PROPERTY_MANAGER')")
public ResponseEntity<Boolean> updateSomeEntity(
        @Valid @RequestBody SomeEntityUpdateRequest request) {

    return ResponseEntity.ok(service.updateSomeEntity(request));
}
```

Soft delete:

``` java
@PatchMapping("/delete")
@PreAuthorize("hasAuthority('ROLE_LANDLORD') or hasAuthority('ROLE_PROPERTY_MANAGER')")
public ResponseEntity<Boolean> deleteSomeEntity(@RequestParam Long id) {

    return ResponseEntity.ok(service.deleteSomeEntity(id));
}
```

Find by ID:

``` java
@GetMapping("/find-by-id")
@PreAuthorize("isAuthenticated()")
public ResponseEntity<SomeEntityResponse> findById(@RequestParam Long id) {

    return ResponseEntity.ok(service.findById(id));
}
```

Paginated find:

``` java
@GetMapping("/find-all")
@PreAuthorize("isAuthenticated()")
public ResponseEntity<PaginateResponse<SomeEntityResponse>> findAll(
        @RequestParam(defaultValue = "1") int start,
        @RequestParam(defaultValue = "10") int limit) {

    return ResponseEntity.ok(service.findAll(start, limit));
}
```

### 10.4 Authorities and access checks

-   Follow the exact authority strings and role model used by the
    project.

-   The user commonly writes explicit expressions:

    ``` java
    @PreAuthorize("hasAuthority('ROLE_LANDLORD') or hasAuthority('ROLE_PROPERTY_MANAGER')")
    ```

-   Do not replace this style with `hasAnyAuthority(...)` unless the
    project uses it or the user asks.

-   Use `isAuthenticated()` for endpoints intended for any authenticated
    role, where appropriate.

-   **Perform every role/authority check on the endpoint/controller**, using the project's security annotations such as `@PreAuthorize`. Do not perform role checks inside service methods.
-   A role check is not an ownership/access check. The service must still validate that the authenticated user may access or modify the specific property, unit, booking, tenant, or other resource. These are resource-level/domain permission checks, not endpoint role checks.

-   Do not invent the access-control implementation. If the user says
    they will implement it separately, leave a clear note rather than
    silently filtering by the wrong owner.

------------------------------------------------------------------------

## 11. Naming conventions

Use the existing project naming first. Common patterns include:

  -------------------------------------------------------------------------------
  Layer                               Typical naming
  ----------------------------------- -------------------------------------------
  Entity                              `PropertyAndUnitDescription`

  Create request                      `PropertyUnitDescCreateList` or the
                                      established operation-specific request name

  Update request                      `PropertyUnitDescUpdateRequest`

  Response                            `PropertyAndUnitDescriptionResponse`

  Repository                          `PropertyAndUnitDescriptionRepository`

  Service method                      `addPropertyAndUnitDescription(...)`

  Update method                       `updatePropertyAndUnitDescription(...)`

  Find by ID                          `findPropertyAndUnitDescriptionById(...)`

  Controller route                    `/description/add`, `/description/update`,
                                      `/description/find-by-id`
  -------------------------------------------------------------------------------

Do not force the examples' names onto a different domain. Match the
existing entity and project terminology.

------------------------------------------------------------------------

## 12. How to approach a new feature

When asked to implement a feature, work through these steps:

0.  **Break down the work.** Identify the requested scope and divide it into small steps/layers. Present a short sequence, then implement only the current requested step. Do not generate every layer at once unless asked.
1.  **Inspect the existing code.** Locate related entities, DTOs,
    repositories, service interfaces/implementations, controllers,
    enums, base classes, and utilities.
2.  **Understand the domain.** Identify the parent/child relationships,
    ownership, lifecycle, status behavior, and whether decisions/reasons
    require separate entities.
3.  **Confirm the data model.** Do not assume fields or relationships
    from a previous project.
4.  **Create or update entities.** Reuse `BaseEntity`; keep separate
    domain concepts separate; avoid unnecessary parent collections.
5.  **Create request DTOs.** Add relevant validation annotations and
    clear messages. Put conditional business validation in the service
    unless a project validator exists.
6.  **Create response DTOs.** Match the entity naming and project
    response conventions.
7.  **Create repository methods.** Use derived queries or JPQL as
    appropriate; use `Page` for paginated lists.
8.  **Update the service interface.** Use the expected return types.
9.  **Implement the service.** Retrieve entities, validate
    status/access/business rules, map, persist, and update aggregates
    transactionally.
10. **Create controller endpoints.** Keep them thin, apply validation
    and authorities, and use the established response types.
11. **Check consistency.** Ensure names, signatures, repository methods,
    DTO fields, response types, message keys, and routes all agree.
12. **Mention unresolved assumptions.** Ask only about details that
    materially affect correctness.

If the user asks for only one layer (for example, "controllers only"),
provide only that layer and use the signatures already established.

------------------------------------------------------------------------

## 13. Important do-not-do list

Do not: - Invent entity fields, enum values, relationship names,
repository methods, message keys, or authorization rules. - Add
`@OneToMany` collections just to make nested mapping convenient when the
project intentionally uses child-side relationships. - Combine a
decision and its reasons into one entity when the domain calls for
separate records. - Store multiple independent descriptions/reasons in
one entity field if the domain model represents each as a separate
row. - Assume a request's `Set<String>` means the request itself should
be a `Set` of nested request DTOs. - Return unpaginated lists for
endpoints that the user expects to paginate. - Return entities directly
from controllers. - Use `findByIdAndStatus` when the user has
specifically asked to retrieve by ID and check status separately. -
Physically delete records when the project uses soft deletion. - Use
`float` or `double` for monetary calculations. - Use `AtomicReference`
to work around ordinary lambda effectively-final restrictions. - Change
a user's DTO structure, endpoint names, method names, or response types
without explaining why. - Apply assumptions from one project (including
Cribly-specific fields/statuses) to another project without inspecting
that project's source.

------------------------------------------------------------------------

## 14. Project-specific facts must be verified

Some details are known from the Cribly work but must not be treated as
universal across every project:

-   `BaseEntity.status` is a String in the Cribly codebase discussed.
-   `AppStatus` provides status strings through methods such as
    `getAppStatus()`.
-   `PaginateResponse<T>` is the standard paginated response.
-   `AppUtils.mapPageToResponse(...)` maps a JPA `Page` to that
    response.
-   `ModelMapperUtils.map(...)` is used for individual mappings.
-   `TranslatorUtil.toLocale(...)` and `CustomException` are the
    exception pattern.
-   `@ActivityLog` is used on operations requiring activity logging.
-   The user commonly prefers `forEach()` and `StringUtils.isBlank()`.

Verify these in the target project's source before relying on them. The
user has stated that their projects share a common source-code style,
but individual domain models and project utilities can still differ.

------------------------------------------------------------------------

## 15. Expected agent behavior

The agent should behave as a developer working inside the user's
established codebase, not as a greenfield architect.

-   Read the relevant source before proposing code.
-   Reuse existing patterns and helpers.
-   Provide complete, internally consistent code for the requested
    layer(s).
-   Preserve the user's naming and style.
-   Explain only important decisions or necessary corrections; avoid
    long generic explanations.
-   If something is unclear, ask one direct, focused question rather
    than making multiple assumptions.
-   Do not repeatedly ask the user to restate conventions already
    documented here.
-   When the user corrects a convention or a domain rule, apply that
    correction consistently in subsequent work.


------------------------------------------------------------------------

## 16. Mandatory cross-project standards and final review

These standards apply across the user's projects unless the user explicitly
changes them or the target repository has a confirmed company-specific
requirement that supersedes them.

### Mandatory standards

1. **Small steps:** Break work down. Inspect first, outline the steps, and
   implement incrementally. Respect requests to work on a specific layer only.
2. **Endpoint role checks:** Put all role/authority checks on controller
   endpoints. Do not put role checks in service methods.
3. **Resource authorization:** Keep ownership, tenant isolation, and
   resource-level access validation in the service where the domain requires it.
   Endpoint role checks do not replace these checks.
4. **Entity response DTOs:** Never expose JPA entities from API endpoints.
   Use the corresponding `<EntityName>Response` for each entity represented
   in the response.
5. **Company-standard mapping:** Prefer `ModelMapperUtils.map(...)` for
   single-entity mapping and `AppUtils.mapPageToResponse(...)` for paginated
   mapping when those utilities are available in the target project.
6. **No repository `@Lock`:** Do not add `@Lock` by default. The existing
   `@Version` field in the base entity is sufficient for now. Revisit only
   when the user requests it or company policy is confirmed to have changed.
7. **Cross-project reuse:** These are coding and collaboration conventions,
   not permission to assume identical domain models or utilities. Inspect
   each project's source and adapt to its actual structure.

### Final implementation checklist

- [ ] The work has been broken into small steps and stays within the requested scope.
- [ ] The relevant source code and target-project conventions were inspected.
- [ ] No entity fields, relationships, enum values, repository methods, or business
      rules were invented.
- [ ] API responses use the appropriate entity response DTOs; no JPA entity is
      returned directly.
- [ ] `ModelMapperUtils` is used for single-entity mapping where available.
- [ ] `AppUtils.mapPageToResponse` is used for paginated mapping where available.
- [ ] Role/authority checks are on controller endpoints, not in service methods.
- [ ] Service-level ownership, tenant, and resource-access checks remain where needed.
- [ ] No repository `@Lock` was added; the base entity's `@Version` is relied upon
      for now.
- [ ] Pagination, status handling, transactions, and soft deletion follow the
      target project's actual conventions.
- [ ] No unrelated code was changed.
