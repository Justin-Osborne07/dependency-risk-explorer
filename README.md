# Dependency Risk Explorer

Dependency Risk Explorer is a Java 21 and Spring Boot project that helps developers find known vulnerabilities in Maven dependencies and trace how affected packages enter a project. The first release is still in development.

## Justin Osborne

**Done.** Built and tested the Maven dependency graph importer, input validation, and depth-first search for finding reachable dependencies.

**Next.** Set up PostgreSQL and Flyway with Yosry, then build the database model for saving projects.

## Yosry Ahmed

**Done.** Built the initial OSV vulnerability lookup client, added tests using mocked responses, and started the scan models.

**Next.** Fix the scan class naming issue so the project can compile, finish pagination and timeout handling for OSV lookups, and connect the scan models to PostgreSQL.
