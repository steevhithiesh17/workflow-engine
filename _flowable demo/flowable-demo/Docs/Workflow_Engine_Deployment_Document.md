# DEPLOYMENT DOCUMENT

**Workflow Engine — Deployment Guide**

*Built on Java 17, Spring Boot, Flowable BPMN Engine, PostgreSQL, Docker, Maven, and REST APIs*

---

## Table of Contents

1. [Document Information](#1-document-information)
2. [Introduction](#2-introduction)
3. [Deployment Architecture](#3-deployment-architecture)
4. [Deployment Environment](#4-deployment-environment)
5. [Hardware Requirements](#5-hardware-requirements)
6. [Software Requirements](#6-software-requirements)
7. [Pre-Deployment Checklist](#7-pre-deployment-checklist)
8. [Installation Steps](#8-installation-steps)
9. [Application Configuration](#9-application-configuration)
10. [BPMN Deployment Process](#10-bpmn-deployment-process)
11. [Database Deployment](#11-database-deployment)
12. [Application Deployment Process](#12-application-deployment-process)
13. [Deployment Validation](#13-deployment-validation)
14. [Rollback Procedure](#14-rollback-procedure)
15. [Deployment Troubleshooting](#15-deployment-troubleshooting)
16. [Post-Deployment Activities](#16-post-deployment-activities)
17. [Deployment Best Practices](#17-deployment-best-practices)
18. [Maintenance After Deployment](#18-maintenance-after-deployment)
19. [Conclusion](#19-conclusion)

---

## 1. Document Information

| Field | Details |
|---|---|
| Document Title | Workflow Engine — Deployment Document |
| Document Type | Deployment Guide |
| Version | 1.0 |
| Status | Final |
| Purpose | To describe the complete deployment lifecycle of the Workflow Engine application, from preparing the deployment environment to successfully deploying and validating the application. |
| Scope | Covers deployment architecture, environment preparation, installation, configuration, BPMN and database deployment, deployment validation, rollback, troubleshooting, and post-deployment activities. This document does not cover internal application code or day-to-day operational procedures, which are addressed in separate documents. |
| Intended Audience | Deployment engineers, DevOps engineers, and system administrators responsible for installing and deploying the application. |

### Revision History

| Version | Date | Description of Change |
|---|---|---|
| 1.0 | August 2026 | Initial release of the Deployment Document. |

---

## 2. Introduction

### Purpose of the Deployment Document

This document provides a structured, step-by-step guide for deploying the Workflow Engine application into a running environment. It is intended to give deployment engineers and system administrators a single, authoritative reference covering everything required to move the application from source code to a validated, running deployment.

### Project Overview

The Workflow Engine is a business process automation application that executes BPMN-defined approval workflows. It is built on Spring Boot and embeds the Flowable BPMN engine, using PostgreSQL for persistence and exposing all functionality through REST APIs. The application is packaged and deployed using standard Java build tooling, with the Flowable engine's supporting services deployed as Docker containers.

### Deployment Objectives

- Establish a repeatable, predictable deployment process across environments.
- Ensure all required dependencies and services are correctly installed and configured before deployment.
- Provide a clear method for validating that a deployment has succeeded.
- Provide a defined rollback path in the event of a failed or problematic deployment.

### Deployment Environment Overview

The application is deployed as a Java executable artifact running on a Java 17 runtime, connected to a PostgreSQL database and, where applicable, to Docker-hosted supporting services. Deployment may target a local development machine, a shared testing environment, a staging environment, or a production environment, with the same core deployment steps applying across all of them, differing primarily in configuration and access control.

---

## 3. Deployment Architecture

The deployment architecture describes how each component of the Workflow Engine is physically or logically deployed, and how these components communicate once running.

### Components

- **Client / User** — Interacts with the system exclusively through HTTP requests to the REST API layer; no direct access to internal components is required or permitted.
- **REST API** — The externally exposed interface of the Spring Boot application, through which all process and task operations are initiated.
- **Spring Boot Application** — The deployed application artifact, running as a Java process, that hosts the REST layer and embeds the Flowable engine.
- **Flowable Workflow Engine** — Runs embedded within the Spring Boot application process and executes deployed BPMN definitions.
- **BPMN Process Definitions** — Deployed as part of the application's resources and registered with the Flowable engine at startup.
- **PostgreSQL Database** — Deployed as a separate service, either as a native installation or a Docker container, and accessed by the application over the network.
- **Docker Container** — Hosts the Flowable engine's supporting services and, depending on the environment, may also host PostgreSQL.
- **Network Communication** — All communication between the client, the application, and the database occurs over standard TCP/IP, using HTTP for client-to-application traffic and the PostgreSQL wire protocol for application-to-database traffic.

### Component Interaction

Once deployed, the Spring Boot application listens for incoming REST requests on its configured port. When a request is received, the application interacts with the embedded Flowable engine, which in turn reads from and writes to the PostgreSQL database to persist process and task state. Any Docker-hosted supporting services are addressed by the application over the container's exposed network port, configured during deployment. This architecture keeps the deployment footprint modular: the application, the database, and any containerized services can each be deployed, restarted, or scaled independently.

---

## 4. Deployment Environment

Different environments are used throughout the software lifecycle, each serving a distinct purpose in the path from development to production.

### Development Environment

Used by developers to build and test features locally. Configuration in this environment favors fast iteration, verbose logging, and relaxed access restrictions. Data in this environment is disposable and not relied upon for business continuity.

### Testing Environment

Used to execute functional and integration tests against a deployment that mirrors production more closely than the development environment. This environment validates that newly built artifacts behave correctly before being promoted further.

### Staging Environment

A close replica of the production environment, used to validate deployment procedures themselves as well as application behavior under production-like configuration, data volumes, and network conditions. Deployments are always validated in staging before being promoted to production.

### Production Environment

The live environment in which the application serves real business processes. Access is tightly controlled, configuration is hardened, and all deployments to this environment follow the validated procedures established in staging.

---

## 5. Hardware Requirements

| Component | Minimum | Recommended |
|---|---|---|
| CPU | 2 cores | 4 or more cores |
| RAM | 4 GB | 8 GB or more |
| Disk Space | 10 GB free | 20 GB or more, on SSD |
| Network Connectivity | Stable network connection with access to required ports | Dedicated network segment with monitored bandwidth and low latency to the database |

Production deployments should scale these figures based on expected concurrent process volume, with particular attention to database I/O capacity as historic workflow data accumulates over time.

---

## 6. Software Requirements

| Software | Purpose |
|---|---|
| Operating System | Provides the base runtime environment for Java, Docker, and PostgreSQL. A 64-bit Linux, Windows, or macOS distribution supported by all other required components is expected. |
| Java 17 | Runtime and compilation environment required to build and run the Spring Boot application. |
| Maven | Build automation tool used to compile the project and produce the deployable artifact. |
| Docker Desktop | Container runtime used to host the Flowable engine's supporting services and, where applicable, PostgreSQL. |
| PostgreSQL | Relational database used to persist all process, task, and historical workflow data. |
| Spring Boot | Application framework hosting the REST layer and business logic of the deployed application. |
| Flowable Engine | BPMN process engine embedded within the application, responsible for executing deployed workflow definitions. |
| Postman | Tool used to test and validate REST API operations following deployment. |
| Git | Version control system used to retrieve the application source code for building the deployment artifact. |
| IDE | Development environment used to inspect configuration and troubleshoot deployment-related issues. |

---

## 7. Pre-Deployment Checklist

Before beginning deployment, confirm the following:

- Java 17 is installed and correctly referenced by the environment's JAVA_HOME setting.
- Maven is installed and accessible from the command line.
- PostgreSQL is installed or otherwise available and running.
- Docker is installed and the Docker daemon is running.
- The required Flowable Docker image has been pulled and is available locally.
- The target database has been created and is accessible with the intended credentials.
- The application source code is available and at the correct version or branch for deployment.
- All required BPMN files have been prepared, validated, and are ready to be included in the deployment artifact.
- The application configuration for the target environment has been reviewed and verified.
- All ports required by the application, the database, and any Docker containers are available and not in use by other processes.

Deployment should not proceed until every item on this checklist has been confirmed.

---

## 8. Installation Steps

### Installing Core Software

1. Install Java 17 and configure the JAVA_HOME environment variable.
2. Install Maven and confirm it is accessible from the command line.
3. Install PostgreSQL and confirm the database service starts successfully.
4. Install Docker Desktop and confirm the Docker daemon starts without error.

### Preparing the Flowable Runtime

5. Pull the designated Flowable Docker image from the container registry.
6. Run the Flowable container with the appropriate port mappings and environment variables required for the target environment.

### Preparing the Application

7. Retrieve the application source code from version control at the correct version for deployment.
8. Install project dependencies by running the Maven dependency resolution process.
9. Build the application, compiling the source code and running any configured build-time checks.
10. Generate the executable JAR artifact that will be used to run the application in the target environment.

Each of these steps should be completed in sequence, and any failure at a given step should be resolved before proceeding to the next.

---

## 9. Application Configuration

Correct configuration is essential to a successful deployment. The following configuration areas must be reviewed and set appropriately for the target environment before the application is started.

### application.properties

The primary configuration file for the application, containing environment-specific settings that control how the application connects to its dependencies and behaves at runtime.

### Database Configuration

Includes the database host, port, database name, and credentials required for the application to establish a connection to PostgreSQL. These values must match the database instance prepared for the target environment.

### Server Port

The network port on which the Spring Boot application listens for incoming REST requests. This must be confirmed available and consistent with any load balancer, gateway, or firewall rules configured for the environment.

### Flowable Configuration

Settings that control the behavior of the embedded Flowable engine, including the history level, whether the asynchronous executor is enabled, and the location from which BPMN process definitions are loaded at startup.

### Datasource Configuration

Connection pool settings, including minimum and maximum pool size and connection timeout values, tuned appropriately for the expected load of the target environment.

### Logging Configuration

Controls the verbosity and destination of application logs. Production environments typically use a less verbose logging level than development or testing environments, along with log rotation and retention policies.

### Environment-Specific Configurations

Where configuration values differ between development, testing, staging, and production, these should be maintained as distinct configuration profiles or externalized configuration sources, rather than being hardcoded into a single shared file.

---

## 10. BPMN Deployment Process

1. **Creating the BPMN Workflow** — Process definitions are designed visually using the Flowable Modeler, representing the workflow's tasks, gateways, and sequence flows in standard BPMN notation.
2. **Exporting BPMN XML** — The completed process model is exported from the modeler as a BPMN XML file.
3. **Copying BPMN into the Resources Folder** — The exported file is placed into the designated resources location within the application project so that it is packaged as part of the deployment artifact.
4. **Automatic Deployment During Application Startup** — When the application starts, it automatically scans the configured resources location and deploys any BPMN files found there to the embedded Flowable engine.
5. **Process Registration Inside the Flowable Engine** — The engine registers each deployed process definition under its process definition key and assigns it a version number, incrementing the version automatically if a definition with the same key already exists.
6. **Deployment Verification** — Successful registration is confirmed by querying the Flowable repository service through the REST API and confirming that the expected process definition key and version are present.

---

## 11. Database Deployment

### Database Creation

A dedicated PostgreSQL database instance is created for the Workflow Engine, isolated from databases used by other applications to avoid schema or naming conflicts.

### Schema Initialization

On first startup against a new database, the Flowable engine initializes its required schema automatically, provided the configured database user has sufficient privileges to create tables.

### Flowable Table Creation

The Flowable engine creates its full set of runtime and historic tables during schema initialization, covering process definitions, process instances, tasks, variables, and history.

### Database Connection

The application establishes its connection to the database using the datasource configuration defined for the target environment, and this connection is validated as part of the application startup sequence.

### Verification of Created Tables

After the first successful startup, database administrators should confirm that the expected Flowable tables have been created by querying the database schema directly, ensuring the deployment has initialized correctly before proceeding further.

---

## 12. Application Deployment Process

The following sequence describes the end-to-end deployment of the application into a target environment:

1. Build the project to produce the deployable artifact.
2. Start PostgreSQL and confirm it is accepting connections.
3. Start Docker and confirm the Docker daemon is running.
4. Run the Flowable container and confirm it has started successfully.
5. Run the Spring Boot application using the generated executable artifact.
6. Allow BPMN process definitions to deploy automatically as part of application startup.
7. Verify that the deployment has completed successfully, as described in the following section.
8. Access the REST APIs to confirm the application is ready to accept operational traffic.

---

## 13. Deployment Validation

A deployment is not considered complete until each of the following has been verified:

- **Application Startup Logs** — Confirm the application logs report a successful startup with no unresolved errors or configuration warnings.
- **Database Verification** — Confirm the application has established a working connection to PostgreSQL and that expected tables are present.
- **Flowable Deployment Verification** — Confirm all expected BPMN process definitions have been registered with the correct process definition keys and versions.
- **REST API Testing** — Confirm core REST endpoints respond as expected, using a tool such as Postman to issue representative requests.
- **Workflow Execution Testing** — Start a test process instance and confirm it progresses through the expected sequence of the BPMN definition.
- **Task Creation Verification** — Confirm that tasks are created and assigned as expected when a test process reaches a user task.
- **Task Completion Verification** — Confirm that submitting a decision against a test task correctly advances the process instance along the expected path.

Only once all validation steps have passed should the deployment be considered successful and the environment made available for use.

---

## 14. Rollback Procedure

In the event that a deployment fails validation or introduces unexpected issues, the following rollback procedure should be followed:

1. **Stop the Application** — Halt the currently running instance of the newly deployed application to prevent further use of a faulty deployment.
2. **Restore the Previous Version** — Redeploy the previously known-good application artifact.
3. **Restore the Database Backup** — If the failed deployment made incompatible changes to the database schema or data, restore the database from the most recent verified backup taken before the deployment began.
4. **Restart Services** — Restart the application, and any associated Docker containers, using the restored artifact and database.
5. **Validate the Application** — Repeat the deployment validation steps described in Section 13 against the restored deployment to confirm the environment has returned to a known-good state.

A rollback should always be preceded by taking a backup of the failed state where feasible, so that the cause of the failure can be investigated after the environment has been restored to service.

---

## 15. Deployment Troubleshooting

| Issue | Possible Cause | Resolution |
|---|---|---|
| Application startup failure | Missing or incorrect configuration, or an incompatible Java version. | Review startup logs for the specific error, correct the configuration, and confirm the correct Java version is in use. |
| Port already in use | Another process is bound to the port required by the application or a supporting service. | Identify and stop the conflicting process, or reconfigure the application to use an alternate port. |
| Database connection failure | PostgreSQL is not running, or connection details are misconfigured. | Confirm the database service is running and verify host, port, and credential settings. |
| Docker container not running | The container failed to start or was stopped manually. | Restart the container and review its logs to identify the underlying cause. |
| Flowable deployment failure | The BPMN resources location is misconfigured, or a BPMN file is malformed. | Verify the configured resources path and validate the BPMN file for schema errors. |
| No process definition found | The process definition key used in a request does not match any deployed definition. | Confirm the correct key through the Flowable repository service and correct the request. |
| REST API errors | Invalid request payloads or incorrect endpoint usage. | Review the API response and correct the request according to the expected operation. |
| BPMN deployment issues | The BPMN file was not placed in the correct location before the application was built or started. | Confirm file placement and redeploy by rebuilding and restarting the application. |
| Configuration errors | Environment-specific values were not updated for the target environment. | Review all configuration files against the requirements of the target environment before redeploying. |

---

## 16. Post-Deployment Activities

Following a successful deployment, the following activities should be completed:

- Verify overall application health through startup logs and REST API status checks.
- Execute a sample workflow end-to-end to confirm the deployed environment behaves as expected under realistic conditions.
- Verify that database records for the sample workflow were created and updated correctly.
- Verify that tasks were created and assigned as expected during the sample workflow execution.
- Monitor application logs for a defined period following deployment to catch any delayed or intermittent issues.
- Validate all core REST APIs against expected request and response behavior.
- Take a backup of the newly deployed, validated environment to serve as a rollback point for future deployments.
- Document the deployment status, including the version deployed, the date of deployment, and the outcome of validation activities.

---

## 17. Deployment Best Practices

- Use version control for all application source code and BPMN process definitions.
- Validate BPMN files before including them in a deployment.
- Back up the database before beginning any deployment.
- Keep configuration externalized from the application artifact rather than hardcoded.
- Monitor application logs closely during and immediately after deployment.
- Maintain up-to-date deployment documentation reflecting the current procedure.
- Test every deployment in a staging environment before promoting it to production.
- Keep Docker images updated to receive stability and security improvements.
- Use consistent, meaningful versioning for both the application and its deployed workflow definitions.

---

## 18. Maintenance After Deployment

Once an environment has been deployed and validated, ongoing maintenance ensures continued reliability:

- **Application Updates** — Apply future application updates using the same validated deployment and rollback procedures described in this document.
- **Workflow Updates** — Manage updates to BPMN process definitions through controlled versioning to avoid disrupting in-flight process instances.
- **Database Maintenance** — Perform routine database maintenance tasks, including periodic backups and monitoring of storage growth.
- **Log Monitoring** — Continue to review application logs on an ongoing basis to detect emerging issues.
- **Backup Strategy** — Maintain a defined backup schedule and periodically verify that backups can be successfully restored.
- **Dependency Upgrades** — Periodically review and upgrade application and container dependencies to address known issues and vulnerabilities.
- **Performance Monitoring** — Track key performance indicators, such as process throughput and task completion time, to detect degradation over time.
- **Security Patch Updates** — Apply security patches to the operating system, Java runtime, Docker images, and database in a timely manner.

---

## 19. Conclusion

This Deployment Document has described the complete deployment lifecycle of the Workflow Engine application, from preparing the target environment through installation, configuration, BPMN and database deployment, validation, and post-deployment activity. Following the procedures defined here, together with the rollback and troubleshooting guidance provided, ensures that the application can be deployed consistently and reliably across development, testing, staging, and production environments. Combined with the project's Design, Technical, and Operational documents, this Deployment Document completes a full set of professional documentation supporting the Workflow Engine from initial design through to a maintained, production-ready deployment.
