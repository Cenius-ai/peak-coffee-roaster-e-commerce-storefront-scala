## 1. Prerequisites

- Scala and sbt must be installed on your system.

## 2. Get the Code

Clone the repository or download the source code to your local machine.

```bash
git clone <repository-url>
cd peak
```

## 3. Compile and Fetch Dependencies

Navigate to the project root and run the compilation command. This will automatically resolve and fetch all required libraries.

```bash
sbt compile
```

## 4. Environment Configuration

A `.env.example` file is provided. Copy it to `.env` and adjust any variables as needed.

```bash
cp .env.example .env
```

## 5. Run the Development Server

Start the application using sbt.

```bash
sbt run
```

The server will start on `http://localhost:9000` by default.

## 6. Production Build

To compile the project for a production‑ready artifact, use:

```bash
sbt compile
```

(Additional packaging steps, like `sbt dist`, may be available but are not specified.)

## 7. Troubleshooting

- **Port `9000` already in use**: Stop the conflicting process or change the port via `play.server.http.port` in `conf/application.conf`.
- **SBT runs out of memory**: Increase heap size by setting `JAVA_OPTS` or `SBT_OPTS`, e.g., `export SBT_OPTS="-Xmx2G"`.
- **Missing dependencies**: Ensure you have an internet connection and that the sbt launcher can access Maven Central or the configured repositories.