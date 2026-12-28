# Version targets and release jar naming

Use `xxlenderchest-<loader>-<minecraft>-<mod-version>.jar` for a single
Minecraft release, or `xxlenderchest-<loader>-<first>-<last>-<mod-version>.jar`
for a verified compatibility group. The jar metadata, not the filename,
is authoritative. Existing 26.4 filenames stay unchanged.

The root build collects release jars only. Grouped targets require matching
jar payloads except for the manifest and loader metadata. Fabric compares
remapped jars for Minecraft 1.x and unremapped jars for Minecraft 26.x.
NeoForge compares the ModDevGradle target jars. Runtime storage probes
are run against each Minecraft release, including each member of a group.
NeoForge 1.20.x uses one jar per target.

For a future multi-project cleanup, keep loader-independent gameplay and
configuration in `core/`, Minecraft API differences in named adapter source
sets, and Gradle target definitions under `targets/<loader>-<minecraft>/`.
Keep version/dependency matrices declarative and entrypoint classes thin.
Keep the isolated Gradle 8 NeoForge build for 1.20.x separate from modern
ModDevGradle targets. Move existing projects in a separate change so that
directory churn does not obscure compatibility fixes.
