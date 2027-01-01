## Change log
----------------------

Version 3.2-SNAPSHOT
-------------

Version 3.1
-------------

FIXED:

- `InstanceFactory.newInstanceWithClass` makes a concrete map or collection with its constructor; it threw a
  `NullPointerException` for each of them, and without arguments `newInstance` and `newOptionalInstance` therefore gave
  back an object no constructor had made: an `ArrayList`, a `HashSet` or a `TreeSet` failed with its first element. For
  an interface that has no default here, `Collection`, `Deque` or `SortedMap` for example, it throws the
  `NoSuchMethodException` it documents instead of the `NullPointerException`
- `InstanceFactory.newArray` gives an array of the given class; for an array of objects it gave an array of such
  arrays, a `String[][]` for `String[].class`
- `InstanceFactory.newGenericOptionalInstance` gives an empty map or collection of the class of the given one, or, when
  its constructor without arguments is missing or cannot be called, an empty one of the same kind; it gave an
  `ArrayList` for a `TreeSet`, and a `HashMap` for a `ConcurrentHashMap`
- `ReflectionExtensions.copyFieldValue` and `setFieldValue` copy an array or an enum field that is null; they threw a
  `NullPointerException`
- `InstanceFactory.newInstance` gives null, and `newOptionalInstance` and `newGenericOptionalInstance` an empty
  `Optional`, when no instance can be made: for an abstract class, an annotation, a primitive type or an interface other
  than `Map`, `Set`, `List` and `Queue`, for arguments whose classes are not exactly those a constructor declares, and
  for a constructor that throws on the given arguments. They threw an `ObjenesisException` or an
  `IllegalArgumentException`; code that caught these has to look at the result now. Without arguments, a class whose
  constructor is missing or throws still gives an object made without a constructor

CHANGED:

- the runtime dependency modjenesis is 2.0, up from 1.2. It needs Java 25, as this library does, and comes under the
  Apache License 2.0. **Note:** raise both together. jobj-reflect 3 makes an object without a constructor through methods
  that modjenesis 2.0 no longer has, and jobj-reflect 3.1 through methods that modjenesis 1.2 does not have yet. A
  project that uses modjenesis itself reads what its CHANGELOG lists under BREAKING
- the runtime dependency jobj-core is 10.0, up from 9.1. Nothing in the public API of jobj-reflect changes with it.
  **Note:** jobj-core 10.0 removes types and changes the answers of some methods; a project that also uses jobj-core
  itself, directly or through another library, reads its BREAKING CHANGES
- `InstanceFactory.newInstanceWithModjenesis` refuses constructor arguments itself. It ended in an `ObjenesisException`
  before as well; now the message names the class and says that `newInstanceWithClass` calls a constructor, and the
  exception has no cause any more
- the javadoc jar holds no web fonts any more, which made it about 4 MB larger; the pages use the fonts of the system
- built with Gradle 9.9.4; the build compares the public API with the last release and fails on a javadoc warning

Version 3
-------------

BREAKING:

- Java 25 is the minimum, up from 17: the family builds, tests and releases on JDK 25
  (astrapi69/mystic-crypt#234) (#12)
- the module requires `io.github.astrapisixtynine.jobj.core`, the module name jobj-core uses since 9;
  2.4 required `jobj.core.main`, the name of jobj-core 8, so on the module path this version needs
  jobj-core 9 or later (astrapi69/swing-table-components#14)
- the module is named `io.github.astrapisixtynine.jobj.reflect`, up from `jobj.reflect.main`: a module that
  requires this one changes its `requires` line

ADDED:

- new libs.versions.toml file for new automatic catalog versions update
- new method in class ReflectionExtensions for invoke a method from an object

CHANGED:

- built with Gradle 9.8.2; the grgit and hierynomus license plugins are gone: a release is tagged
  through git (`gradle/tagging.gradle`), and Spotless writes the license header from
  `src/main/resources/license-header.txt` (#12)
- `versionCatalogUpdate` chooses versions through a selector of its own: a stable version moves only to
  a stable one, and nothing to a snapshot; meanbean stays at 3.0.0-M9, its latest, a milestone with no
  stable 3.x release (#12)
- dependencies raised by `versionCatalogUpdate`: jobj-core 9 -> 9.1, lombok 1.18.34 -> 1.18.48, and for
  the tests junit-jupiter 5.11.0 -> 6.1.3, junit-platform-launcher 1.11.0 -> 6.1.3, silly-bean 2 -> 3.0,
  silly-collection 28 -> 28.2, test-object 9 -> 9.1; the plugins spotless 7.0.0.BETA2 -> 8.10.4, lombok
  8.10 -> 9.8.3, versions 0.51.0 -> 0.67.0 under its new id `io.github.ben-manes.versions`, and
  version-catalog-update 0.8.4 -> 1.1.2 (#12)
- releases go to Maven Central through the Central Portal, as in the rest of the family: the
  `com.gradleup.nmcp` plugin uploads, the maintainer releases each deployment in the Portal, and a
  `RELEASE-*` tag runs the new `publish.yml`, which signs with the signing subkey that the secret
  `GPG_KEY_ID` names. An upload leaves only from CI, a release only from its tag. The OSSRH staging
  endpoint this project published to is shut down; its settings are gone, among them the switch that
  held the checksums to md5 and sha1, and snapshots resolve from the Central Portal's snapshot
  repository (#11)
- `HELP.md`, the project template's help with the OSSRH setup, is removed (#14)

Version 2.4
-------------

ADDED:

- new dependency modjenesis in minor version 1.2
- new method that create new instance with modjenesis
- new required version info for dependency 'org.junit.platform:junit-platform-launcher' in current version 1.10.0

CHANGED:

- update of test dependency test-object to new minor version 8.2

Version 2.3
-------------

ADDED:

- new resolver class BeanMethodResolver for resolve method types in java beans
- new factory methods in InstanceFactory that return a new instance

CHANGED:

- update of test dependency test-object to new minor version 8.1
- rename of factory methods in InstanceFactory that return an optional

Version 2.2
-------------

ADDED:

- new factory class InstanceFactory for creating instances from class objects
- new method in class InstanceFactory that resolves an array class types of the given object array
- new test dependency silly-bean for unit testing

CHANGED:

- update of gradle-plugin dependency 'org.ajoberstar.grgit:grgit-gradle' to new version 5.2.1
- increase code coverage
- moved all factory methods from class ReflectionExtensions to new factory class InstanceFactory
- remove of unused dependency objenesis

Version 2.1
-------------

ADDED:

- new factory method for instantiation of an object with the fully qualified name of the class

CHANGED:

- update of gradle to new version 8.4
- update of gradle plugin dependency io.freefair.gradle:lombok-plugin to new version 8.4
- update of gradle plugin dependency com.github.ben-manes.versions.gradle.plugin to new version 0.49.0
- update of gradle-plugin dependency 'com.diffplug.spotless:spotless-plugin-gradle' to new version 6.22.0
- update of dependency jobj-core to new minor version 8.1
- update of test dependency test-object to new major version 8
- all factory methods for instantiation of an object return now an Optional object

Version 2
-------------

CHANGED:

- update of jdk to version 17
- update of gradle to new version 8.4-rc-1
- update of lombok version to 1.18.30
- update of gradle plugin dependency io.freefair.gradle:lombok-plugin to new version 8.3
- update of gradle plugin dependency com.github.ben-manes.versions.gradle.plugin to new version 0.48.0
- update of gradle-plugin dependency 'com.diffplug.spotless:spotless-plugin-gradle' to new version 6.21.0
- update of dependency jobj-core to new major version 8
- update of test dependency silly-collection to new major version 27
- update of test dependency junit-jupiter to new minor version 5.10.0

Version 1
-------------

ADDED:

- new CHANGELOG.md file created

Notable links:
[keep a changelog](http://keepachangelog.com/en/1.0.0/) Don’t let your friends dump git logs into changelogs
