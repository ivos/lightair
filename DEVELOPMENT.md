# Light Air Development

## Release

1. Create and checkout Git branch `release`.
2. Finalize [changes.xml](src/changes/changes.xml).
3. Commit: docs: prepare for release
4. Run:
    ```shell
    mvn scm:update
    maven release:prepare
    maven release:perform
    ```
5. Go to https://central.sonatype.com/, Log in, Publish.
