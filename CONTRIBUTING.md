# Contributing to BetterEnderchests

Thanks for helping out. Most contributions are bug reports, support for a new Minecraft version, or fixes to how chests open, save and sync.

By taking part you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Reporting bugs

Open a [bug report](https://github.com/theprodogy/BetterEnderchests/issues/new?template=bug_report.md) and include:

- your server software and version (Paper, Purpur, Leaf ...), Java version and the plugin jar you used
- your storage type (SQLite or MySQL) and other plugins that touch inventories or Ender Chests
- steps to reproduce, what you expected, and what happened
- your `latest.log` if the plugin failed to load or threw an error

Security problems go through [SECURITY.md](SECURITY.md), not public issues.

## Suggesting changes

Open a [feature request](https://github.com/theprodogy/BetterEnderchests/issues/new?template=feature_request.md) first for anything bigger than a bug fix. Anything that could lose or duplicate items needs a clear plan for how it saves.

## Development setup

You need JDK 25 and Git. The jars are Java 21 bytecode.

```sh
git clone https://github.com/theprodogy/BetterEnderchests.git
cd BetterEnderchests
./gradlew build
```

The jars land in `paper/build/libs` and `spigot/build/libs`. Drop one into a test server's `plugins` folder.

## Code rules

Every pull request has to meet these, or the build fails or the review will ask for changes:

- **Zero warnings.** The build runs `-Xlint:all -Werror`. Check with `./gradlew clean build --warning-mode all`.
- **No comments** in code or build scripts. Class and method names have to explain the code. Config files (`.yml`) may have comments.
- **One package per feature, one class per job.** A listener, a command node and a calculation each get their own `.java` file.
- **Compile low.** `core` compiles against the Spigot 1.21.4 API and must only use Bukkit API. Paper-only code (Brigadier, Adventure) goes in `paper`, Spigot-only code in `spigot`. Don't use API that only newer versions have without a runtime check.
- **Hot reload.** Every config value has to apply on `/ec admin reload`.

## Pull requests

1. Fork the repo and create a branch from `main`.
2. Keep each pull request to one logical change.
3. Write commit messages as short, lowercase, imperative lines with an area prefix, for example `chest: flush on world save` or `config: add guest limit`.
4. Build locally, check the newest APIs with `./gradlew compileJava --rerun-tasks -PpaperApi=26.4.build.64-alpha -PspigotApi=26.4-R0.1-SNAPSHOT -PjavaRelease=25`, and test on at least one server version.
5. Add your change to the `Unreleased` section of [CHANGELOG.md](CHANGELOG.md).
6. Open the pull request and fill in the template.

## License

By contributing, you agree that your contributions are covered by the [LICENSE](LICENSE) of this project and that theprodogy may distribute them as part of BetterEnderchests.
