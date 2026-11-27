# Bundled Java Faker libraries

These unmodified Maven Central artifacts are part of the NetBeans project. Java Faker loads its packaged locale data through SnakeYAML and uses Generex and dk.brics automaton for regular-expression samples. The project pins desktop SnakeYAML 2.4 and Commons Lang 3.18.0. The smoke test exercises name lookup and regex generation with these versions.

| Artifact | SHA-256 of the included JAR | License |
| --- | --- | --- |
| [javafaker-1.0.2.jar](https://repo.maven.apache.org/maven2/com/github/javafaker/javafaker/1.0.2/javafaker-1.0.2.jar) | `ef95ae468097f378880be69a8c6756f8d15180e0f07547fb0a99617ff421b2ac` | Apache-2.0 (see accompanying Java Faker notice) |
| [commons-lang3-3.18.0.jar](https://repo.maven.apache.org/maven2/org/apache/commons/commons-lang3/3.18.0/commons-lang3-3.18.0.jar) | `4eeeae8d20c078abb64b015ec158add383ac581571cddc45c68f0c9ae0230720` | Apache-2.0 |
| [snakeyaml-2.4.jar](https://repo.maven.apache.org/maven2/org/yaml/snakeyaml/2.4/snakeyaml-2.4.jar) | `ef779af5d29a9dde8cc70ce0341f5c6f7735e23edff9685ceaa9d35359b7bb7f` | Apache-2.0 |
| [generex-1.0.2.jar](https://repo.maven.apache.org/maven2/com/github/mifmif/generex/1.0.2/generex-1.0.2.jar) | `8f8ce233c335e08e113a3f9579de1046fb19927e82468b1bbebcd6cba8760b81` | Apache-2.0 |
| [automaton-1.11-8.jar](https://repo.maven.apache.org/maven2/dk/brics/automaton/automaton/1.11-8/automaton-1.11-8.jar) | `a24475f6ccfe1cc7a4fe9e34e05ce687b0ce0c6e8cb781e0eced3b186482c61e` | BSD-3-Clause |

The build copies this directory into `dist/lib/`. When distributing the built application, keep that directory beside `FoodRescueNetwork.jar`. See `licenses/` for redistribution notices.
