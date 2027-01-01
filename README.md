# Overview

<div style="text-align: center">

[![Java CI with Gradle](https://github.com/astrapi69/jobj-reflect/actions/workflows/gradle.yml/badge.svg)](https://github.com/astrapi69/jobj-reflect/actions/workflows/gradle.yml)
[![Coverage Status](https://codecov.io/gh/astrapi69/jobj-reflect/branch/develop/graph/badge.svg)](https://codecov.io/gh/astrapi69/jobj-reflect)
[![Open Issues](https://img.shields.io/github/issues/astrapi69/jobj-reflect.svg?style=flat)](https://github.com/astrapi69/jobj-reflect/issues)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.astrapi69/jobj-reflect)](https://central.sonatype.com/artifact/io.github.astrapi69/jobj-reflect)
[![Javadocs](http://www.javadoc.io/badge/io.github.astrapi69/jobj-reflect.svg)](http://www.javadoc.io/doc/io.github.astrapi69/jobj-reflect)
[![MIT License](http://img.shields.io/badge/license-MIT-brightgreen.svg?style=flat)](http://opensource.org/licenses/MIT)
[![Donate](https://img.shields.io/badge/donate-❤-ff2244.svg)](https://www.paypal.com/cgi-bin/webscr?cmd=_s-xclick&hosted_button_id=GVBTWLRAZ7HB8)
[![Hits Of Code](https://hitsofcode.com/github/astrapi69/jobj-reflect?branch=develop)](https://hitsofcode.com/github/astrapi69/jobj-reflect/view?branch=develop)

</div>

Use of java reflection features

> Please support this project by simply putting a Github <a class="github-button" href="https://github.com/astrapi69/jobj-reflect" data-icon="octicon-star" aria-label="Star astrapi69/jobj-reflect on GitHub">
> Star ⭐</a>
>
> Share this library with friends on Twitter and everywhere else you can
>
> If you love this project
> [![Donation](https://img.shields.io/badge/donate-❤-ff2244.svg)](https://www.paypal.com/cgi-bin/webscr?cmd=_s-xclick&hosted_button_id=GVBTWLRAZ7HB8)

## Note

No animals were harmed in the making of this library.

## License

The source code comes under the liberal MIT License, making jobj-reflect great for all types of applications.

## Releasing

A release leaves only from CI: `publish.yml` runs on a `RELEASE-*` tag, signs with the release subkey and uploads to the
Central Portal, where the maintainer publishes it. In the order it is run:

1. **A snapshot run** of `publish.yml` by hand on `develop`, when that file, the plugins or the secrets it uses have changed
   since the last release.
2. **One pull request** into `develop` with the CHANGELOG entry and `projectVersion` without `-SNAPSHOT`. The release
   gate of the family then runs on its merge commit, with a library that uses jobj-reflect built against it.
3. **Tag the merge commit** with a tag `RELEASE-X.Y` that the maintainer signs, and push it. A pushed tag is never moved
   or deleted; a failed run is run again on the same tag.
4. **Verify on Central**: the jar, the POM, the `.module`, the `-sources.jar` and the `-javadoc.jar`, and the signature
   of each.
5. **GitHub release** from the CHANGELOG entry, a draft until every run of the tagged commit is green.
6. **`main` follows the release**: `git push origin "RELEASE-X.Y^{commit}:main"`, never a force push. Afterwards
   `git diff RELEASE-X.Y origin/main` is empty.
7. **Open the next cycle**: `projectVersion` to the next `-SNAPSHOT` and `apiBaselineVersion` to the release just made,
   so the build compares the public API with what is out.

## gradle dependency

Replace the variable ${latestVersion} with the current latest version: [![Maven Central](https://img.shields.io/maven-central/v/io.github.astrapi69/jobj-reflect)](https://central.sonatype.com/artifact/io.github.astrapi69/jobj-reflect)

You can first define the version in the ext section and add than the following gradle dependency to
your project `build.gradle` if you want to import the core functionality of jobj-reflect:

define version in file gradle.properties

```
jobjReflectVersion=${latestVersion}
```

or in build.gradle ext area

```
jobjReflectVersion = "${latestVersion}"
```

then add the dependency to the dependencies area

```
    implementation("io.github.astrapi69:jobj-reflect:$jobjReflectVersion")
```

## Maven dependency

The library is on Maven Central. Check out [Maven Central](https://central.sonatype.com/artifact/io.github.astrapi69/jobj-reflect) for the latest release.

Add the following maven dependency to your project `pom.xml` if you want to import the core
functionality of jobj-reflect:

Than you can add the dependency to your dependencies:

    <properties>
            ...
        <!-- jobj-reflect version -->
        <jobj-reflect.version>${latestVersion}</jobj-reflect.version>
            ...
    </properties>
            ...
        <dependencies>
            ...
            <!-- jobj-reflect DEPENDENCY -->
            <dependency>
                <groupId>io.github.astrapi69</groupId>
                <artifactId>jobj-reflect</artifactId>
                <version>${jobj-reflect.version}</version>
            </dependency>
            ...
        </dependencies>

## Support this project

If jobj-reflect is useful to you, a star on [GitHub](https://github.com/astrapi69/jobj-reflect) helps others find it.
Sharing it or reporting a bug helps just as much.

If you would like to contribute financially, the channels are on the repository's Sponsor button, which
reads [.github/FUNDING.yml](.github/FUNDING.yml): GitHub Sponsors, Liberapay, Ko-fi and PayPal.

## Semantic Versioning

The versions of jobj-reflect are maintained with the Semantic Versioning guidelines.

Release version numbers will be incremented in the following format:

`<major>.<minor>.<patch>`

For detailed information on versioning you can visit the [wiki page](https://github.com/lightblueseas/mvn-parent-projects/wiki/Semantic-Versioning).

## What can i do to support this project

You can donate or contribute solve issues or pull request. Every support are welcome.

## Want to Help and improve it? ###

The source code for jobj-reflect are on GitHub. Please feel free to fork and send pull requests!

Create your own fork of [astrapi69/jobj-reflect/fork](https://github.com/astrapi69/jobj-reflect/fork)

To share your changes, [submit a pull request](https://github.com/astrapi69/jobj-reflect/pull/new/develop).

Don't forget to add new units tests on your changes.

## Contacting the Developers

Do not hesitate to contact the jobj-reflect developers with your questions, concerns, comments, bug reports, or feature requests.
- Feature requests, questions and bug reports can be reported at the [issues page](https://github.com/astrapi69/jobj-reflect/issues).

## Similar projects

## Credits
