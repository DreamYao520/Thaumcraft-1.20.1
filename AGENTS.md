# Agent Instructions — Independent Thaumcraft 1.20.1 Port

This is an independent Minecraft Forge 1.20.1 project with its own Git history,
release process, issue tracking, and build. A successful build is not gameplay
parity.

## Sources of truth

Read `AGENTS.md`, `build.gradle`, `Dockerfile`, and
`docs/migration/1.20.1-roadmap.md` before changing code.

- `src/main/**` is the active 1.20.1 implementation.
- Historical TC4 and 1.12.2 material may be inspected outside this repository
  as read-only behavior reference.
- Reuse lawfully available original assets when required for visual parity and
  retain applicable attribution.

## Hard rules

- Keep the `thaumcraft` mod id and original package boundaries.
- Preserve registry names, NBT keys, config keys, packet ids, GUI ids, and
  dimension identities unless a migration note documents why that is
  impossible.
- Inspect original behavior before porting gameplay-critical code.
- Do not add placeholder behavior and describe it as ported functionality.
- Keep client-only code out of common/server class-loading paths.
- Do not perform broad formatting-only cleanup or unrelated dependency changes.
- Do not claim parity from compile, build, or load success alone.
- Do not add repository URLs, remotes, CI integrations, or issue links that
  associate this project with an external source repository.

## Project stack

- Minecraft `1.20.1`
- Forge `47.4.10`
- ForgeGradle `6.x`
- Gradle `8.8`
- Java `17`
- Official Mojang mappings
- Curios `5.14.1+1.20.1`

Curios is the selected replacement for Baubles. Preserve original equipment
semantics when mapping slot types and equip/unequip behavior.

## Required workflow

1. Start with `git status --short`.
2. Inspect matching historical behavior outside this repository when needed.
3. Make small reversible changes under `src/main/**`.
4. Run `./gradlew compileJava` after each checkpoint.
5. Run `./gradlew build` before handoff.
6. Run a dedicated-server smoke test for registry, lifecycle, data, networking,
   world-generation, or other runtime-affecting changes.
7. Update `docs/migration/1.20.1-roadmap.md`.

Windows equivalents use `gradlew.bat`.

## Validation

```text
./gradlew compileJava
./gradlew build
./scripts/dev.sh smoke-server
./scripts/dev.sh validate
```

Final reports must list validation results, runtime-smoke result, known
limitations, and commit hash if a commit was created.
