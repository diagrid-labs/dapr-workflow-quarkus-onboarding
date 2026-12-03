# Dapr Workflow onboarding for Quarkus

Onboarding example showing how to build a Dapr Workflow application in Java with Quarkus, using the `quarkus-dapr` extension from the Quarkiverse. It targets developers learning Dapr Workflows on Quarkus and is intended to be used alongside Dapr University or a Dapr Workshop lesson.

## Prerequisites

- Java 21 or newer. The build stops with a clear message on an older JDK.
- Docker, which Quarkus uses for the Dapr dev services in `quarkus:dev`
- Dapr CLI 1.19 installed and initialized with Dapr runtime 1.19.2. If you have an older Dapr, reset it first:
  ```
  dapr uninstall --all
  dapr init --runtime-version 1.19.2
  dapr --version
  ```

The Quarkus dev services that `quarkus:dev` starts run their own Dapr containers. `application.properties` pins their daprd image to `daprio/daprd:1.19.2`, to match the runtime above. The extension can't configure the placement and scheduler images (quarkus-dapr 2.6.0), so those two run at its default, 1.18.0. daprd 1.19.2 works with them. `application.properties` also turns off the extension's dashboard dev service (`quarkus.dapr.devservices.dashboard.enabled=false`), because it starts `postgres:latest` and the old `diagrid-dashboard` container, whose tags can't be pinned. The Dapr Dev Dashboard below replaces it.

The `./mvnw` wrapper downloads the Maven version it needs, so you don't have to install Maven.

## Run locally

1. Build the project:
   ```
   ./mvnw package
   ```
2. Start the app with a Dapr sidecar:
   ```
   dapr run --app-id workflows --app-port 8080 -- ./mvnw quarkus:dev
   ```
3. The Quarkus Dapr extension auto-registers workflows and activities at startup. Trigger a workflow via the REST endpoints exposed by the app and inspect logs to confirm execution. For example, in a second terminal:
   ```
   curl -X POST http://localhost:8080/workflows/start
   curl http://localhost:8080/workflows/<instance-id>/status
   ```
   The first call returns the workflow instance ID, the second returns `"Workflow completed"` once the workflow has finished.

## Inspect the workflows with the Dapr Dev Dashboard

The [Dapr Dev Dashboard](https://github.com/diagridio/dev-dashboard) is a local dev tool that shows the Dapr apps running on your machine. Look at the `SimpleWorkflow` you started in the last step, its activities and their inputs and outputs.

Install it on macOS or Linux:

```sh
curl -sSL https://raw.githubusercontent.com/diagridio/dev-dashboard/main/scripts/install.sh | sh
```

Or on Windows (PowerShell):

```powershell
iwr -useb https://raw.githubusercontent.com/diagridio/dev-dashboard/main/scripts/install.ps1 | iex
```

Start it while the app is running:

```sh
diagrid-dev-dashboard
```

It opens your browser at `http://localhost:9090`. If another process already uses port 9090 (the Dapr sidecar metrics port is 9090 when it runs on your machine), start it on another port with `diagrid-dev-dashboard --port <port>`.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/diagridio/dev-dashboard/main/docs/images/workflow-overview-dark.png">
  <img alt="Dapr Dev Dashboard: workflow overview" src="https://raw.githubusercontent.com/diagridio/dev-dashboard/main/docs/images/workflow-overview-light.png">
</picture>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/diagridio/dev-dashboard/main/docs/images/workflow-detail-dark.png">
  <img alt="Dapr Dev Dashboard: workflow detail" src="https://raw.githubusercontent.com/diagridio/dev-dashboard/main/docs/images/workflow-detail-light.png">
</picture>

## Project structure

- `pom.xml`: Maven build with the Quarkus BOM (`3.40.1`) and the `io.quarkiverse.dapr:quarkus-dapr` extension (`2.6.0`, built on Dapr Java SDK 1.18.1).
- `src/main/java/io/diagrid/workflows/`: Workflow, activity, and REST endpoint sources.
- `src/main/resources/application.properties`: enables `quarkus.dapr.workflow` and pins the dev services daprd image and turns off the dashboard dev service.
- `src/test/`: `./mvnw verify` runs mocked tests and `RealDaprWorkflowTest`, which starts the dev services (Docker needed, daprd tag from `DAPR_IMAGE_TAG`, default `1.19.2`) and runs the workflow over HTTP. In that test, placement and scheduler run at 1.18.0 (the extension limit above) and daprd at the tag from `DAPR_IMAGE_TAG`.

## Related

- [Quarkiverse Dapr extension](https://docs.quarkiverse.io/quarkus-dapr/dev/)
- [Dapr Workflow docs](https://docs.dapr.io/developing-applications/building-blocks/workflow/)

---

Join the [Dapr Discord](https://diagrid.ws/dapr-discord) for Q&A and chat with other community members!
