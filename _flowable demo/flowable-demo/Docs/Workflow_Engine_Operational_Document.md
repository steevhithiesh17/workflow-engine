OPERATIONAL DOCUMENT

**Workflow Engine --- Deployment, Configuration, Execution, Monitoring,
and Maintenance Guide**

*Built on Spring Boot, Flowable BPMN Engine, PostgreSQL, Docker, Maven,
Java 17, and REST APIs*

Table of Contents

1\. Document Information

This section defines the identity, purpose, and scope of the Operational
Document, and establishes the audience for whom it is intended.

  -----------------------------------------------------------------------
  **Field**             **Details**
  --------------------- -------------------------------------------------
  Document Title        Workflow Engine --- Operational Document

  Document Type         Operational / Deployment and Maintenance Guide

  Version               1.0

  Status                Final

  Purpose               To describe how the Workflow Engine application
                        is deployed, configured, executed, monitored, and
                        maintained in an operational environment.

  Scope                 Covers environment setup, startup procedures,
                        workflow deployment, execution flow, REST API
                        operations, database operations, monitoring,
                        troubleshooting, maintenance, and security for
                        the Workflow Engine application.

  Intended Audience     Deployment teams, system administrators, support
                        engineers, and operations personnel responsible
                        for running and maintaining the application.
  -----------------------------------------------------------------------

Document Revision History

  ------------------------------------------------------------------------
  **Version**   **Date**      **Description of Change**
  ------------- ------------- --------------------------------------------
  1.0           August 2026   Initial release of the Operational Document.

  ------------------------------------------------------------------------

2\. Introduction

What the Workflow Engine Is

The Workflow Engine is a business process automation application that
enables organizations to model, execute, and manage approval-driven
workflows in a digital environment. It uses the Flowable BPMN engine to
interpret standardized Business Process Model and Notation (BPMN)
definitions and automatically drive the execution of tasks, decisions,
and approvals according to predefined business rules.

Why It Is Used

Manual approval processes are often slow, inconsistent, and difficult to
audit. The Workflow Engine addresses these limitations by automating
task routing, enforcing consistent business rules, and maintaining a
complete, queryable record of every process instance. This reduces
administrative overhead, shortens approval cycles, and improves
accountability across the organization.

Operational Objectives

-   Ensure the application is deployed reliably and consistently across
    environments.

-   Provide clear procedures for starting, stopping, and verifying the
    application.

-   Establish repeatable processes for deploying and updating workflow
    definitions.

-   Enable administrators to monitor process execution and detect issues
    early.

-   Define maintenance routines that preserve data integrity and system
    performance.

Business Benefits

-   Reduced manual effort in approval and routing tasks.

-   Improved transparency and traceability of business decisions.

-   Faster turnaround time for approvals across departments.

-   A scalable foundation that can support additional workflow types
    over time.

System Overview

The application is built on Spring Boot and embeds the Flowable BPMN
engine to execute process definitions authored in BPMN 2.0 format.
Workflow state, task assignments, process variables, and historical
execution data are persisted in a PostgreSQL database. External systems
and users interact with the engine exclusively through REST APIs, which
expose operations for starting processes, retrieving tasks, and
completing approvals or rejections. The application and its supporting
services are containerized using Docker to ensure consistent behavior
across development, testing, and production environments.

3\. Operational Architecture

The operational architecture describes how the runtime components of the
Workflow Engine interact during normal execution. Each component has a
distinct responsibility, and together they form the end-to-end path a
request follows from initiation to completion.

Runtime Components

-   User --- Initiates a workflow or responds to an assigned task
    through a client application or API consumer.

-   REST API Layer --- Exposes endpoints for starting processes, listing
    tasks, and submitting approval or rejection decisions.

-   Spring Boot Application --- Hosts the business logic, REST
    controllers, and embeds the Flowable engine at runtime.

-   Flowable Workflow Engine --- Interprets BPMN process definitions and
    manages the lifecycle of process instances and tasks.

-   BPMN Process Definitions --- Declarative XML files that describe the
    sequence, branching, and parallel structure of a workflow.

-   PostgreSQL Database --- Persists process definitions, runtime and
    historic process data, tasks, and variables.

-   Docker Containers --- Provide isolated, reproducible runtime
    environments for the Flowable engine and its dependent services.

Interaction Flow

A typical operational flow begins when a user or external system submits
a request through the REST API to start a new process instance. The
Spring Boot application forwards this request to the embedded Flowable
engine, which loads the relevant BPMN process definition and begins
execution. As the process advances, the engine creates tasks and assigns
them to the appropriate users or roles. Task holders retrieve their
pending tasks through the REST API and submit approval or rejection
decisions, which the engine evaluates against the configured routing
rules. Every state change, task assignment, and variable update is
persisted to PostgreSQL, ensuring that the current and historical state
of each process instance can be reconstructed at any time. The process
continues through this cycle of task creation, decision submission, and
state persistence until it reaches a defined end event.

Deployment Topology

In an operational environment, the Spring Boot application and the
Flowable engine run within the same application process, while
PostgreSQL and any auxiliary Flowable services run as separate Docker
containers. This separation allows the database and supporting services
to be scaled, backed up, or restarted independently of the application
layer, and keeps the operational footprint of each component clearly
defined.

4\. System Requirements

This section defines the minimum hardware and software requirements
needed to operate the Workflow Engine reliably.

Hardware Requirements

  -----------------------------------------------------------------------
  **Component**     **Minimum Requirement**  **Recommended**
  ----------------- ------------------------ ----------------------------
  CPU               2 cores                  4 or more cores

  RAM               4 GB                     8 GB or more

  Storage           10 GB free disk space    20 GB or more, on SSD
  -----------------------------------------------------------------------

Software Requirements

  -----------------------------------------------------------------------
  **Software**             **Purpose**
  ------------------------ ----------------------------------------------
  Java 17                  Runtime and compilation environment for the
                           Spring Boot application.

  Maven                    Build automation and dependency management for
                           the project.

  PostgreSQL               Relational database used to persist workflow
                           and process data.

  Docker Desktop           Container runtime used to host the Flowable
                           engine and supporting services.

  Spring Boot              Application framework hosting REST controllers
                           and business logic.

  Flowable Engine          BPMN process engine responsible for executing
                           workflow definitions.

  Postman                  Tool used to test and validate REST API
                           operations.

  IDE (IntelliJ IDEA or VS Development environment used for configuration
  Code)                    and troubleshooting.
  -----------------------------------------------------------------------

5\. Environment Setup

Before the Workflow Engine can be operated, the supporting environment
must be prepared. The following activities describe the operational
setup process at a procedural level.

Installing Core Software

-   Install Java 17 and configure the JAVA_HOME environment variable so
    that the application build and runtime can locate the correct Java
    version.

-   Install Maven and verify that it is accessible from the command
    line, as it is used to build and package the application.

-   Install PostgreSQL and ensure the database service is running and
    accessible on its configured port.

-   Install Docker Desktop and confirm that the Docker daemon starts
    successfully, as it is required to run the Flowable container.

Preparing the Flowable Environment

-   Pull the designated Flowable Docker image from the container
    registry.

-   Run the Flowable container with the appropriate port mappings and
    environment variables so that it can communicate with the Spring
    Boot application.

Preparing the Database

-   Create a dedicated PostgreSQL database instance for the Workflow
    Engine.

-   Create a database user with the privileges required to create and
    modify Flowable\'s schema objects.

Configuring the Application

-   Configure the application.properties file with the database
    connection details, including host, port, database name, and
    credentials.

-   Confirm that the Flowable-related configuration properties, such as
    history level and async executor settings, are set according to the
    operational requirements of the environment.

Building and Running the Application

-   Build the project using Maven to produce a deployable application
    artifact.

-   Run the application and confirm that it starts without configuration
    or connectivity errors.

6\. Application Startup Procedure

This section describes the correct sequence of operations required to
bring the Workflow Engine into a running, operational state.

Startup Sequence

-   Start the PostgreSQL database service and confirm it is accepting
    connections.

-   Start Docker Desktop and confirm the Docker daemon is running.

-   Run the Flowable container and confirm it has started without
    errors.

-   Start the Spring Boot application using the Maven run command or the
    packaged application artifact.

-   Observe the application startup logs to confirm that the embedded
    server has initialized successfully.

Post-Startup Verification

-   Verify server startup by confirming that the application reports a
    successful startup message and is listening on its configured port.

-   Verify the database connection by confirming that the application
    logs show a successful connection pool initialization with no
    connectivity errors.

-   Verify BPMN deployment by confirming that the configured process
    definitions were loaded and registered with the Flowable engine
    during startup.

Only after all startup and verification steps complete successfully
should the application be considered ready to accept operational
traffic.

7\. Workflow Deployment Process

This section describes how new or updated workflow definitions are
introduced into the operational environment.

Designing the Workflow

Workflow definitions are designed visually using the Flowable Modeler,
which allows process designers to represent tasks, gateways, and
sequence flows using standard BPMN notation. This visual approach
ensures that business stakeholders and technical teams share a common,
unambiguous representation of the process.

Exporting and Integrating the Definition

-   Export the completed process model from the Flowable Modeler as a
    BPMN XML file.

-   Copy the exported BPMN file into the designated resources location
    within the Spring Boot project.

Deployment

-   The Spring Boot application automatically deploys any BPMN files
    present in the configured resources location when the application
    starts.

-   No manual deployment step is required once the BPMN file is placed
    correctly, provided the application is restarted or a redeployment
    mechanism is triggered.

Verifying Deployment

-   Confirm through the REST API or the Flowable repository service that
    the process definition has been registered with a valid process
    definition key and version.

-   Confirm that the process definition version has incremented
    correctly if the deployment replaces a previous version of the same
    workflow.

8\. Application Execution Process

This section describes the complete runtime flow of a workflow instance
from initiation to completion, using the Leave Request Approval workflow
as an illustrative example.

Starting a Workflow

A workflow is initiated when a request is submitted through the REST API
to start a new process instance, referencing the process definition key
of the target workflow, for example the Leave Request Approval process,
along with any required initial process variables such as the requester
and leave duration.

Process Instance Creation

The Flowable engine creates a new process instance based on the
referenced BPMN definition and begins executing the process from its
designated start event, advancing through the modeled sequence flow.

Task Creation and Assignment

As the process reaches a user task, such as a manager approval step, the
engine creates a corresponding runtime task and assigns it to the
configured user, role, or candidate group defined in the BPMN model.

Approval or Rejection

The assigned approver retrieves the task through the REST API and
submits a decision, typically expressed as a process variable indicating
approval or rejection. The engine evaluates this variable against the
routing conditions defined in the workflow to determine the next path,
which may lead to further approval stages, a rejection end event, or
completion of the process.

Workflow Completion

Once the process reaches an end event, the engine marks the process
instance as completed and moves its data from the runtime tables into
the historic tables, preserving a permanent record of the execution for
audit and reporting purposes.

Database Updates

Throughout execution, every task creation, task completion, and variable
change is recorded in the underlying PostgreSQL database, ensuring that
the state of the Leave Request Approval process, and any other workflow,
can be reconstructed and audited at any point in time.

9\. REST API Operations

The Workflow Engine exposes its operational capabilities exclusively
through REST APIs. This section describes the purpose of each core
operation without reference to implementation-specific code.

  -----------------------------------------------------------------------
  **Operation**       **Purpose**
  ------------------- ---------------------------------------------------
  Start Workflow      Initiates a new process instance for a specified
                      process definition, optionally supplying initial
                      process variables.

  View Tasks          Retrieves the list of active tasks assigned to a
                      specific user or candidate group, allowing
                      approvers to see pending work.

  Complete Task       Submits the outcome of a task, advancing the
                      process instance to its next step according to the
                      workflow definition.

  Pass Process        Supplies contextual data, such as approval
  Variables           decisions or supporting values, that the engine
                      uses to evaluate routing conditions.

  Approve             A specific form of task completion in which the
                      process variable indicates that the request should
                      proceed along the approval path.

  Reject              A specific form of task completion in which the
                      process variable indicates that the request should
                      proceed along the rejection path.
  -----------------------------------------------------------------------

Each of these operations corresponds to a distinct stage in the workflow
lifecycle, and together they allow external systems to fully drive and
monitor process execution without direct access to the underlying engine
or database.

10\. Database Operations

PostgreSQL serves as the system of record for all workflow-related data.
This section describes the categories of information maintained by the
Flowable engine within the database during execution.

  -----------------------------------------------------------------------
  **Data Category**      **Description**
  ---------------------- ------------------------------------------------
  Process Definition     Stores the deployed BPMN definitions, including
  Storage                their keys, versions, and deployment metadata.

  Process Instances      Represents active and completed executions of a
                         process definition, tracking their current state
                         and position in the workflow.

  Runtime Tasks          Stores tasks that are currently active and
                         awaiting completion by an assigned user or
                         group.

  Historic Tasks         Preserves a record of all tasks that have been
                         completed, including who completed them and
                         when.

  Variables              Stores the process and task variables used to
                         carry data through the workflow and drive
                         routing decisions.

  Workflow History       Maintains a complete audit trail of process
                         instances, activities, and variable changes for
                         reporting and compliance purposes.
  -----------------------------------------------------------------------

Administrators should be familiar with the distinction between runtime
tables, which reflect the current in-progress state of the system, and
historic tables, which retain a permanent record even after a process
instance has completed. This separation allows the operational database
to remain performant while still preserving a complete audit history.

11\. Monitoring and Verification

Ongoing monitoring ensures that the Workflow Engine remains healthy and
that process execution is proceeding as expected.

Monitoring Sources

-   Application logs --- reviewed for startup errors, execution
    exceptions, and warnings related to task processing.

-   Console output --- used during operational checks to confirm the
    application is running and responding as expected.

-   REST API responses --- used to confirm that operations such as
    starting a process or completing a task return the expected results
    and status codes.

-   PostgreSQL verification --- used to directly inspect runtime and
    historic tables to confirm that process and task data is being
    recorded correctly.

-   Flowable deployment verification --- used to confirm that all
    expected process definitions are registered and available for
    execution.

-   Active task monitoring --- used to identify tasks that have remained
    unassigned or incomplete for longer than expected.

-   Process instance verification --- used to confirm that process
    instances are progressing through their expected stages and are not
    stalled.

Operational Checks

Administrators should periodically confirm that the number of active
process instances and pending tasks aligns with expected business
volumes, and should investigate any unexpected growth in pending tasks,
as this may indicate an assignment or routing issue within a deployed
workflow.

12\. Error Handling and Troubleshooting

This section outlines common operational issues that may arise during
the use of the Workflow Engine, along with their likely causes and
recommended resolutions.

  -----------------------------------------------------------------------
  **Issue**          **Possible Cause**         **Recommended Solution**
  ------------------ -------------------------- -------------------------
  BPMN not deployed  The BPMN file was not      Confirm the file location
                     placed in the correct      and redeploy by
                     resources location, or the restarting the
                     application was not        application or triggering
                     restarted after adding it. a manual deployment.

  No process         The process definition key Verify the correct
  definition found   referenced in the start    process definition key
                     request does not match any through the repository
                     deployed definition.       service and correct the
                                                request.

  Database           PostgreSQL is not running, Confirm the database
  connection failure or the connection          service is running and
                     properties are             validate the connection
                     misconfigured.             settings in the
                                                application
                                                configuration.

  Docker container   The Flowable container was Restart the container and
  stopped            stopped manually or        review container logs to
                     crashed due to a resource  identify the underlying
                     constraint.                cause.

  Task not found     The task ID referenced in  Confirm the task is still
                     a request has already been active by querying the
                     completed or does not      current task list before
                     exist.                     submitting a completion
                                                request.

  REST API errors    Invalid request payloads,  Review the API response
                     missing required fields,   details and correct the
                     or incorrect endpoint      request payload according
                     usage.                     to the expected
                                                operation.

  Port conflicts     Another process is already Identify the conflicting
                     using the port required by process and either stop
                     the application or a       it or reconfigure the
                     supporting container.      application to use an
                                                alternate port.

  Missing process    A required variable was    Confirm the workflow\'s
  variables          not supplied when starting variable requirements and
                     a process or completing a  supply all required
                     task.                      values in the request.

  Invalid BPMN XML   The exported process       Validate the BPMN file in
                     definition contains        the Flowable Modeler
                     structural or schema       before export and correct
                     errors.                    any reported errors.
  -----------------------------------------------------------------------

13\. Maintenance Activities

Routine maintenance ensures the continued reliability, performance, and
integrity of the Workflow Engine over time.

-   Database backup --- Perform regular backups of the PostgreSQL
    database to protect against data loss.

-   Log monitoring --- Periodically review application and container
    logs for recurring warnings or errors.

-   BPMN updates --- Manage updates to workflow definitions through a
    controlled versioning process to avoid disrupting in-flight process
    instances.

-   Application updates --- Apply updates to the Spring Boot application
    in a controlled manner, validating functionality after each update.

-   Workflow version management --- Track and manage multiple versions
    of deployed process definitions to ensure consistency between
    historical and active instances.

-   Performance monitoring --- Track key indicators such as task
    processing time and process completion rates to detect performance
    degradation.

-   Docker image updates --- Periodically update the Flowable and
    supporting container images to receive security and stability
    improvements.

-   Dependency updates --- Keep application dependencies up to date to
    address known vulnerabilities and maintain compatibility.

14\. Security Considerations

Operating the Workflow Engine securely requires attention to access
control, data protection, and the integrity of workflow execution.

-   API access control --- Restrict access to REST endpoints so that
    only authorized users and systems can start processes or complete
    tasks.

-   Database security --- Restrict database access to authorized
    application accounts and secure credentials appropriately.

-   Secure configuration --- Avoid storing sensitive configuration
    values, such as database credentials, in plain text within
    version-controlled files.

-   User authorization --- Ensure that task assignment and completion
    respect the roles and permissions defined for each user or group.

-   Workflow integrity --- Validate and review BPMN definitions before
    deployment to prevent unintended or unauthorized routing behavior.

-   Data protection --- Apply appropriate safeguards to process
    variables and historic data that may contain sensitive business
    information.

15\. Operational Best Practices

The following practices help ensure the Workflow Engine remains stable,
maintainable, and predictable in an operational setting.

-   Use version control for BPMN files to track changes and support
    rollback if needed.

-   Validate workflows before deployment to catch structural or logical
    errors early.

-   Backup the database regularly to protect against data loss.

-   Monitor logs continuously to detect issues before they affect
    operations.

-   Test workflows before production to confirm expected behavior across
    all paths, including rejection and parallel routes.

-   Maintain proper documentation for all deployed workflows and their
    operational procedures.

-   Use meaningful process IDs to make process definitions easier to
    identify and manage.

-   Keep dependencies updated to maintain security and compatibility.

16\. Conclusion

This Operational Document has outlined the procedures required to
deploy, configure, execute, monitor, and maintain the Workflow Engine in
an operational environment. By following the defined startup procedures,
deployment processes, and monitoring practices, operations teams can
ensure that the system runs reliably and that workflow data remains
accurate and auditable. The maintenance and security practices described
here further support the long-term stability of the application,
providing a solid operational foundation for the Workflow Engine as it
supports approval-based business processes such as leave requests,
purchase approvals, and other multi-level approval workflows.
