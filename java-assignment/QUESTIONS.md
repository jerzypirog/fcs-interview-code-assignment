# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
Three styles coexist: active record (Store), repository (Product), and hexagonal (Warehouse).

I wouldn't do a big-bang unification — nothing is broken, and refactoring working persistence code is high-risk/low-reward. Instead I'd agree on one 
default for new code and migrate, when a feature touches those files anyway.

My default: the repository style. Hexagonal earns its extra layers only where real business rules live (warehouse capacity and replacement semantics — its 
port let me unit-test all validations with an in-memory fake, no database). For simple CRUD like Product it's overkill; a plain repository is still mockable.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
Contract-first (Warehouse) makes the spec the source of truth: it can be reviewed before any code exists, consumers can generate clients, and the  
implementation can't drift from it. The cost is generator friction — e.g. POST /warehouse declares 201 in the yaml, but the generated interface carries no 
status annotation, so I needed a response filter just to return the documented status.

Code-first (Product/Store) iterates faster with full framework flexibility, but the docs are an afterthought and nothing stops the API from drifting.

My choice depends on the audience: contract-first for APIs with external consumers or multiple teams; code-first for single-team internal APIs, but with a 
spec still published automatically (quarkus-smallrye-openapi) so there's always an accurate contract.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
I'd prioritize by business risk, which is what I did here:
1. Pure unit tests for the domain rules (warehouse create/replace/archive validations) —  cheapest to write and run (no container, no DB), covering the 
logic that costs money when wrong.
2. @QuarkusTest endpoint tests for the wiring: status codes, error payloads, and behavior unit tests can't see — e.g. that the legacy-system sync fires only 
after a successful commit, never on rollback.
3. A thin @QuarkusIntegrationTest layer as a smoke test that the packaged artifact boots and serves.

To keep coverage effective over time: a gate that fails the build (JaCoCo on mvn verify, 80% line minimum, generated code excluded), and treating that 
number as a signal, not a target — new business rules must land with tests for their failure cases, not just the happy path.
```
