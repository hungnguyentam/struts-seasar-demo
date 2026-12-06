# Project Instructions (GitHub Copilot & Claude Code)

> Shared source of truth for AI agents. Copilot reads this file directly;
> Claude Code imports it from `CLAUDE.md`.

## Purpose

This repository is a small Java Maven web application using Struts2 and Seasar2. It implements simple web functionality such as login, registration, and hello actions with JSP views.

The application is packaged as a WAR and deployed to a servlet container.

Preserve the existing Struts2 + Seasar2 architecture unless an explicit task requires an architectural change.

---

## Quick Facts

Start by inspecting these files when investigating a change:

1. `pom.xml` — authoritative source for Java version, dependency versions, Maven plugins, and test configuration.
2. `src/main/resources/struts.xml` — Struts2 action mappings, results, namespaces, and interceptors.
3. `src/main/resources/app.dicon` — Seasar2 component configuration and dependency injection.
4. `src/main/resources/struts.properties` — Struts2 configuration overrides.
5. `src/main/java/com/demo/` — application Java source code.
6. `src/test/java/` — tests, if present.
7. `src/main/webapp/` — JSP pages and web resources.
8. `src/main/webapp/WEB-INF/` — web application configuration and protected resources.
9. `install.sh` — repository bootstrap helper, if present and required.

The repository is Maven-based. There is no Gradle build.

`target/` contains generated build output and should not be modified manually.

Known stack (verify in `pom.xml` before relying on it): Java 8, Struts2 2.3.37, Seasar2 (s2-framework) 2.4.48, Servlet API 2.5, JSTL 1.2, Apache Derby 10.14.2.0, JUnit 4.13.2, Mockito 3.12.4. Packaged as `target/struts-seasar-demo.war` and deployed to Tomcat 8.5 by `install.sh`.

---

## Development Practices

- Write tests before code (TDD). For bugs, write a failing test first, then fix (Prove-It pattern).
- Test at the lowest level that captures the behavior: unit > integration > end-to-end.
- Run `mvn test` after every change; run `mvn clean package` before considering work done.
- Build in small, verifiable increments: implement → test → verify → commit.
- Never mix formatting changes with behavior changes.
- Review changes across five axes: correctness, readability, architecture, security, performance.
- Always: validate user input, run tests before commits.
- Ask first: database schema changes, new dependencies, framework/Java version changes.
- Never: commit secrets, remove or skip failing tests, skip verification.

---

## Agent Skills and Custom Agents

- Skills live in `.claude/skills/<name>/SKILL.md` (installed from `addyosmani/agent-skills`, pinned in `skills-lock.json`). Both Copilot and Claude Code discover this folder; load the matching skill before starting a task it covers (e.g. `test-driven-development`, `debugging-and-error-recovery`, `code-review-and-quality`, `security-and-hardening`).
- Custom agents exist for both tools with the same names and behavior:
  - Copilot: `.github/agents/<name>.agent.md`
  - Claude Code: `.claude/agents/<name>.md`
  - Agents: `code-reviewer`, `unit-test-writer`, `bug-fixer`, `security-auditor`.
- When changing an agent, update both copies.
- Feature workflow prompt (Discovery → Spec → Plan → Implement → Review, MANUAL gates): single source `.github/prompts/feature-workflow.prompt.md`.
  - Copilot: `/feature-workflow` in Copilot Chat.
  - Claude Code: `/feature-workflow <requirement>` (`.claude/commands/feature-workflow.md` imports the same file).

---

## Environment

The actual project configuration is the source of truth.

Before building or diagnosing environment-related problems, check:

```bash
java -version
mvn -version
```

Inspect `pom.xml` for:

- Java source and target versions.
- Maven compiler configuration.
- Struts2 version.
- Seasar2 version.
- Servlet API version.
- JUnit version.
- Mockito version.
- PowerMock version, if present.
- Maven Surefire/Failsafe configuration.
- Any Tomcat, Jetty, or other servlet-container Maven plugins.

Do not assume a Java, Maven, Tomcat, or dependency version when it is not confirmed by the repository configuration.

---

## Project Layout

The important project structure is approximately:

```text
pom.xml

src/
├── main/
│   ├── java/
│   │   └── com/demo/
│   │       ├── action/
│   │       ├── service/
│   │       ├── dao/
│   │       ├── model/
│   │       └── util/
│   │
│   ├── resources/
│   │   ├── struts.xml
│   │   ├── struts.properties
│   │   └── app.dicon
│   │
│   └── webapp/
│       ├── *.jsp
│       └── WEB-INF/
│
└── test/
    └── java/
```

The exact layout may contain additional files or packages. Inspect the repository when a task involves an area not listed above.

---

## Build

Use Maven to build the project.

Normal build:

```bash
mvn clean package
```

The build should produce a WAR under:

```text
target/
```

Use:

```bash
mvn -U clean package
```

only when Maven dependency refresh is specifically required.

Do not use `-DskipTests` when validating a code change unless there is a specific reason to skip tests.

Useful commands:

```bash
mvn clean package
mvn test
mvn clean verify
mvn dependency:tree
```

When diagnosing a Maven failure, use Maven's detailed error output when necessary:

```bash
mvn -e
```

or:

```bash
mvn -X
```

---

## Tests

Run the complete test suite with:

```bash
mvn test
```

When diagnosing a failing test, run the specific test first when possible:

```bash
mvn -Dtest=<TestClassName> test
```

Follow the existing testing framework and conventions defined by `pom.xml` and the existing tests.

Do not introduce a new testing framework when the existing framework is sufficient.

Do not upgrade JUnit, Mockito, PowerMock, or other testing dependencies simply to make an individual test pass.

If a test framework dependency must be changed, verify compatibility with the other testing dependencies and run the complete test suite.

When tests fail, investigate the root cause before changing dependency versions.

---

## Struts2 Configuration

Struts2 configuration is primarily defined in:

```text
src/main/resources/struts.xml
src/main/resources/struts.properties
```

When modifying a Struts2 action, inspect the corresponding configuration in `struts.xml`.

Pay attention to:

- Action names.
- Namespaces.
- Result mappings.
- Interceptors.
- Request parameters.
- Existing action flow.

Do not rename or remove existing actions or result mappings unless the task explicitly requires it.

---

## Seasar2 Configuration

Seasar2 dependency injection and component configuration are defined in:

```text
src/main/resources/app.dicon
```

When changing a component, constructor, dependency, or injected property, inspect the corresponding Seasar2 configuration.

Pay attention to:

- Component definitions.
- Component names.
- Dependency injection.
- Constructor configuration.
- Lifecycle configuration.

Do not rename or remove Seasar2 components without checking their references and configuration.

Preserve the existing dependency-injection architecture.

---

## JSP and Web Application

JSP pages are located under:

```text
src/main/webapp/
```

They may depend on Struts2 action properties and the existing request flow.

When changing a JSP or web resource:

- Check the corresponding Struts2 action when relevant.
- Check result mappings when relevant.
- Preserve existing request parameters and form names unless the task requires a change.
- Avoid unrelated JSP or frontend refactoring.

When changing web configuration, inspect:

```text
src/main/webapp/WEB-INF/
```

and the applicable `web.xml` configuration.

---

## Unit Testing Guidelines

When adding or modifying tests:

- Follow the existing test structure.
- Follow the testing framework already configured in `pom.xml`.
- Reuse existing test utilities and patterns.
- Keep tests focused on one behavior.
- Test normal and error cases when relevant.
- Avoid external services and databases in unit tests unless the existing test architecture explicitly requires them.
- Do not introduce a new mocking or testing framework without a clear reason.

If Mockito, PowerMock, JUnit, or other bytecode-manipulation/testing libraries are present, preserve their existing compatibility unless a framework upgrade is explicitly requested.

---

## Architecture Rules

Preserve the existing architecture:

```text
Browser
   ↓
Servlet Container
   ↓
Struts2
   ↓
Action
   ↓
Service
   ↓
DAO
   ↓
Database
```

Seasar2 provides the existing dependency-injection configuration.

Do not introduce Spring, Spring Boot, or another application framework unless explicitly requested.

Do not perform unrelated architectural refactoring while implementing a feature or fixing a bug.

Prefer small, focused changes.

---

## Dependency Changes

Before changing a dependency:

1. Check its current version in `pom.xml`.
2. Check where it is used.
3. Check compatibility with the project's Java version.
4. Check compatibility with related dependencies.
5. Run the existing tests.
6. Make the smallest necessary change.
7. Run the complete test suite after the change.

Do not upgrade Struts2, Seasar2, servlet APIs, Java, JUnit, Mockito, PowerMock, or other core dependencies as part of an unrelated feature or bug fix.

Framework upgrades should normally be handled as separate, focused changes unless explicitly requested.

---

## Change Validation

For normal Java changes, run:

```bash
mvn clean package
mvn test
```

For changes affecting Struts2 configuration, Seasar2 configuration, JSPs, web configuration, or deployment behavior, perform additional application-level validation when the required runtime environment is available.

When a build or test fails:

1. Read the complete error message.
2. Check `java -version`.
3. Check `mvn -version`.
4. Inspect `pom.xml`.
5. Identify the root cause.
6. Make the smallest appropriate change.
7. Re-run the relevant test or build.
8. Run the complete test suite after the fix.

Do not change dependency versions as the first response to a build or test failure.

---

## Running the Web Application

The application is packaged as a WAR and requires a compatible servlet container.

Before deploying, inspect `pom.xml` and the web configuration to determine the required servlet/container version.

Typical deployment flow:

```bash
mvn clean package
```

Then deploy:

```text
target/*.war
```

to the configured servlet container.

Do not assume a specific Tomcat version unless it is confirmed by the project configuration or documented runtime environment.

---

## GitHub Actions / CI

Check the repository for:

```text
.github/workflows/
```

and other CI configuration before assuming how CI validates the project.

If CI configuration exists, reproduce the relevant validation steps locally when practical.

If no CI configuration exists, do not invent CI requirements.

---

## Common Failure Handling

### Java Version Problems

If the build fails because of a Java version mismatch:

1. Check:

```bash
java -version
```

2. Inspect the Java compiler configuration in `pom.xml`.
3. Use the Java version required by the project.
4. Do not change the project's Java version merely to make the current environment work.

### Maven Dependency Problems

If Maven cannot resolve a dependency:

1. Check the dependency coordinates and version in `pom.xml`.
2. Check the local Maven repository.
3. Inspect the dependency tree when necessary:

```bash
mvn dependency:tree
```

4. Use `-U` only when a repository refresh is actually required.
5. Do not arbitrarily replace or upgrade dependencies.

### Mockito / PowerMock / Test Framework Problems

If tests fail because of Mockito, PowerMock, JUnit, or bytecode manipulation:

1. Check the exact versions in `pom.xml`.
2. Check Java compatibility.
3. Reproduce the failure with the smallest failing test.
4. Do not upgrade the framework automatically.
5. Treat framework upgrades as a separate change unless explicitly requested.

### Struts2 / Seasar2 Runtime Problems

If an action receives a null dependency or fails during initialization:

1. Check `struts.xml`.
2. Check `app.dicon`.
3. Check component names and dependency configuration.
4. Check the action/service constructor and injected properties.
5. Verify the runtime configuration before changing dependencies.

---

## Safe Development Workflow

Before editing:

1. Read `pom.xml`.
2. Identify the affected application layer.
3. Inspect the relevant configuration files.
4. Inspect existing tests for the affected code.
5. Understand existing conventions before introducing new patterns.

After editing:

1. Review the changed files.
2. Run the relevant tests.
3. Run:

```bash
mvn clean package
mvn test
```

4. If the change affects web runtime behavior, deploy and validate the WAR when the required environment is available.
5. Check for unrelated modifications.

Keep pull requests focused and avoid unrelated refactoring.

---

## Cloud Agent Rules

- Preserve the existing Struts2 + Seasar2 architecture.
- Do not migrate the application to Spring or Spring Boot unless explicitly requested.
- Do not upgrade core frameworks or the Java version as part of an unrelated functional change.
- Do not change dependency versions merely to hide a build or test failure.
- Prefer the smallest change that solves the requested problem.
- Follow existing project conventions before introducing new patterns.
- Use the prioritized files above to reduce unnecessary repository exploration.
- Search additional files when the listed information is incomplete, contradictory, or when a build/test failure requires further investigation.
- Do not modify unrelated files.

---

## Source of Truth

Use this document as a guide to the repository.

When information in this document conflicts with the actual source code, `pom.xml`, CI configuration, or runtime configuration, verify the actual project configuration before proceeding.

The actual project files and configuration are the final source of truth.

If a significant discrepancy is discovered, do not blindly follow this document. Use the actual project configuration and update this document separately when appropriate.

---

## Final Checklist

Before considering a change complete:

- [ ] The relevant source code and configuration were inspected.
- [ ] `pom.xml` was checked when dependencies or build configuration were involved.
- [ ] Existing Struts2 configuration was checked when action flow changed.
- [ ] `app.dicon` was checked when Seasar2 dependency injection changed.
- [ ] Relevant tests were added or updated when appropriate.
- [ ] `mvn test` passes.
- [ ] `mvn clean package` passes.
- [ ] Web runtime behavior was validated when applicable.
- [ ] No unrelated files were modified.
- [ ] No unnecessary dependency or framework upgrades were introduced.
