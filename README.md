# Maven 2 Repository Downloader

A Gradle-based tool for downloading all artifacts from a Maven 2 repository hosted on Nexus. The project provides both a Gradle plugin and a command-line application, sharing the same business logic.

## Features

- Downloads all Maven 2 repository artifacts from Nexus
- Downloads JAR, POM, and all hash files (MD5, SHA1, SHA256, SHA512)
- Uses Nexus REST API v1 for artifact discovery
- Supports authentication (username/password)
- Handles pagination for large repositories
- Optional SNAPSHOT filtering
- Progress logging

## Project Structure

The project consists of three subprojects:

- **shared** - Core business logic library
- **plugin** - Gradle plugin for integration with Gradle builds
- **cli** - Command-line application for standalone execution

## Building the Project

```bash
./gradlew build
```

## Gradle Plugin

### Installation

#### Using Gradle Plugin Portal (after publishing)

Add to your `settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}
```

Add to your `build.gradle.kts`:

```kotlin
plugins {
    id("com.example.download-maven2-repository") version "1.0.0"
}
```

#### Using Local Build

First, publish the plugin to your local Maven repository:

```bash
./gradlew :plugin:publishToMavenLocal
```

Then in your project's `settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        mavenLocal()
        gradlePluginPortal()
    }
}
```

And in your `build.gradle.kts`:

```kotlin
plugins {
    id("com.example.download-maven2-repository") version "1.0.0"
}
```

### Configuration

Configure the plugin in your `build.gradle.kts`:

```kotlin
downloadMaven2Repository {
    nexusUrl.set("https://your-nexus-server.com")
    username.set("your-username")          // Optional
    password.set("your-password")          // Optional
    repositoryName.set("maven-releases")
    outputDirectory.set("maven-repository") // Default: "maven-repository"
    includeSnapshots.set(true)              // Default: true
}
```

### Usage

Run the download task:

```bash
./gradlew downloadRepository
```

### Example

```kotlin
// build.gradle.kts
plugins {
    id("com.example.download-maven2-repository") version "1.0.0"
}

downloadMaven2Repository {
    nexusUrl.set("https://nexus.example.com")
    username.set(System.getenv("NEXUS_USERNAME"))
    password.set(System.getenv("NEXUS_PASSWORD"))
    repositoryName.set("maven-releases")
    outputDirectory.set("downloaded-artifacts")
    includeSnapshots.set(false)
}
```

Run:
```bash
./gradlew downloadRepository
```

## Command-Line Application

### Building the Distribution

Create a standalone distribution:

```bash
./gradlew :cli:installDist
```

This creates an executable in `cli/build/install/cli/bin/`

### Usage

#### Using Gradle Run

```bash
./gradlew :cli:run --args="[OPTIONS]"
```

#### Using Standalone Distribution

After building the distribution:

```bash
./cli/build/install/cli/bin/cli [OPTIONS]
```

### Command-Line Options

#### Required Options

| Option | Short | Description |
|--------|-------|-------------|
| `--url` | `-u` | Nexus server URL |
| `--repository` | `-r` | Repository name to download |

#### Optional Options

| Option | Description | Default |
|--------|-------------|---------|
| `--username` | Nexus username for authentication | None |
| `--password` | Nexus password for authentication | None |
| `--output` `-o` | Output directory | `maven-repository` |
| `--no-snapshots` | Skip SNAPSHOT artifacts | Include snapshots |
| `--help` `-h` | Show help message | - |

### Examples

#### Basic Usage (No Authentication)

```bash
./gradlew :cli:run --args="--url https://nexus.example.com --repository maven-releases"
```

#### With Authentication

```bash
./gradlew :cli:run --args="--url https://nexus.example.com --username admin --password secret --repository maven-releases"
```

#### Custom Output Directory

```bash
./gradlew :cli:run --args="--url https://nexus.example.com --repository maven-releases --output ./downloaded-repo"
```

#### Short Options

```bash
./gradlew :cli:run --args="-u https://nexus.example.com -r maven-releases -o ./repo"
```

#### Skip SNAPSHOT Artifacts

```bash
./gradlew :cli:run --args="--url https://nexus.example.com --repository maven-releases --no-snapshots"
```

#### Using Standalone Distribution

```bash
# Build the distribution first
./gradlew :cli:installDist

# Run the executable
./cli/build/install/cli/bin/cli \
  --url https://nexus.example.com \
  --username admin \
  --password secret \
  --repository maven-releases \
  --output ./maven-repo
```

#### Using Environment Variables for Credentials

```bash
export NEXUS_USER="admin"
export NEXUS_PASS="secret"

./cli/build/install/cli/bin/cli \
  --url https://nexus.example.com \
  --username $NEXUS_USER \
  --password $NEXUS_PASS \
  --repository maven-releases
```

### Creating a Zip Distribution

To create a redistributable zip file:

```bash
./gradlew :cli:distZip
```

The distribution will be available at `cli/build/distributions/cli.zip`

Extract and run:

```bash
unzip cli/build/distributions/cli.zip
cd cli
./bin/cli --url https://nexus.example.com -r maven-releases
```

## Output Structure

Downloaded artifacts maintain the Maven repository structure:

```
maven-repository/
├── com/
│   └── example/
│       └── myapp/
│           └── 1.0.0/
│               ├── myapp-1.0.0.jar
│               ├── myapp-1.0.0.jar.md5
│               ├── myapp-1.0.0.jar.sha1
│               ├── myapp-1.0.0.jar.sha256
│               ├── myapp-1.0.0.jar.sha512
│               ├── myapp-1.0.0.pom
│               ├── myapp-1.0.0.pom.md5
│               ├── myapp-1.0.0.pom.sha1
│               ├── myapp-1.0.0.pom.sha256
│               └── myapp-1.0.0.pom.sha512
└── ...
```

## Requirements

- Java 17 or higher
- Gradle 9.1
- Network access to Nexus server

## Configuration

### Nexus API Access

The tool uses the Nexus REST API v1 search endpoint:
```
{nexusUrl}/service/rest/v1/search/assets?repository={repositoryName}
```

Ensure your Nexus instance has:
- API access enabled
- Appropriate user permissions (if using authentication)
- Network accessibility from the machine running the tool

### Authentication

Authentication is optional. If your Nexus repository:
- **Is public**: Omit `--username` and `--password`
- **Requires authentication**: Provide both username and password

## Troubleshooting

### Connection Timeout

The tool uses these timeout settings:
- Connect timeout: 30 seconds
- Read timeout: 60 seconds
- Write timeout: 60 seconds

If you experience timeouts with large files, these can be adjusted in the `RepositoryDownloader` class.

### Missing Hash Files

Not all artifacts have all hash file types. The tool attempts to download all hash types (MD5, SHA1, SHA256, SHA512) but will continue if some are not found.

### Large Repositories

For repositories with many artifacts:
- The tool shows progress every 10 artifacts
- All pages are processed automatically via continuation tokens
- Consider using `--no-snapshots` to reduce download size

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Contributing

Contributions are welcome! Please submit pull requests or open issues for bugs and feature requests.