**TECHNICAL DESIGN DOCUMENT**

**Table of Contents**

**1. Document Information**

  -----------------------------------------------------------------------
  **Field**          **Details**
  ------------------ ----------------------------------------------------
  Document Title     Technical Design Document -- Workflow Engine using
                     Flowable BPMN

  Project Name       flowable-demo (Workflow Engine using Flowable BPMN,
                     Spring Boot, PostgreSQL)

  Version            0.0.1-SNAPSHOT

  Author             Software Engineering Intern, Project Team IIT

  Date               August 2026

  Purpose of the     To describe the technical design, architecture,
  Document           installation, implementation approach, and
                     validation strategy of the Workflow Engine built on
                     the Flowable BPMN process engine, Spring Boot, and
                     PostgreSQL, so that developers, reviewers, and
                     stakeholders have a single authoritative reference
                     for the system.
  -----------------------------------------------------------------------

**2. Project Overview**

**2.1 What is the Workflow Engine**

The Workflow Engine is a Spring Boot backend service that embeds the
Flowable BPMN process engine to automate multi-step approval processes.
Business processes are modelled visually as BPMN 2.0 diagrams, deployed
into the application at startup, and driven at runtime through a set of
REST APIs. The engine tracks process instances, assigns and completes
user tasks, evaluates decision conditions, and persists all state to a
PostgreSQL database.

**2.2 Why Flowable BPMN Was Chosen**

-   Open-source, Apache-2.0-licensed BPMN 2.0 engine with an active
    community and first-class Spring Boot integration
    (flowable-spring-boot-starter-process).

-   Supports the full BPMN 2.0 specification, including gateways,
    events, and user/service tasks, without requiring a proprietary
    runtime.

-   Ships a visual Flowable Modeler for designing and exporting process
    diagrams as portable .bpmn20.xml files.

-   Persists process and task history automatically, which removes the
    need to hand-roll audit tables.

-   Lightweight enough to embed directly inside a Spring Boot JAR,
    avoiding a separate workflow server.

**2.3 Business Problem Solved**

Manual, ad-hoc approval processes (for example, multi-level manager and
admin sign-off) are error-prone, hard to audit, and difficult to change
once implemented in application code. The Workflow Engine externalises
this logic into a BPMN diagram, so business rules such as approval
order, parallel review, and rejection handling can be updated by
redeploying a diagram rather than rewriting Java code, while every step
remains auditable in the database.

**2.4 Objectives of the Project**

-   Stand up a Spring Boot service that embeds the Flowable process
    engine.

-   Design and deploy a BPMN workflow covering sequential approval,
    parallel (split/merge) approval, and rejection paths.

-   Expose REST APIs to start processes, list tasks, and complete tasks.

-   Persist all engine and history tables in PostgreSQL.

-   Validate the implementation with automated tests (JUnit) and manual
    REST testing (Postman).

**2.5 Scope of Implementation**

In scope: process definition and deployment, REST-driven process
instantiation, task listing and completion, decision-based routing,
parallel gateway split/merge, and a PostgreSQL persistence layer. Out of
scope for the current version: user authentication/authorization, a
front-end UI, email notifications, and multi-tenant deployment --- these
are captured as future enhancements in Section 18.

**3. Technology Stack**

The table below lists every technology used in the project, sourced
directly from the project\'s pom.xml and toolchain, and the reason it
was selected.

  ---------------------------------------------------------------------------------------------
  **Technology**      **Version**                              **Purpose**
  ------------------- ---------------------------------------- --------------------------------
  Java                17                                       Core programming language; LTS
                                                               release used for compilation and
                                                               runtime (source/target 17 in
                                                               maven-compiler-plugin).

  Spring Boot         2.7.18                                   Application framework providing
                                                               dependency injection,
                                                               auto-configuration, and an
                                                               embedded servlet container; this
                                                               version is used specifically for
                                                               compatibility with Flowable
                                                               6.8.0.

  Flowable BPMN       6.8.0                                    Embedded BPMN 2.0 process engine
  Engine              (flowable-spring-boot-starter-process)   that executes deployed
                                                               workflows, manages tasks, and
                                                               stores process/history data.

  Flowable Modeler    Web-based design tool                    Used to visually design BPMN
                                                               diagrams (start/end events,
                                                               tasks, gateways) and export them
                                                               as .bpmn20.xml for deployment.

  Docker Desktop      Container runtime                        Used to pull and run the
                                                               official flowable/all-in-one
                                                               image, hosting Flowable Modeler,
                                                               the Task Application, and
                                                               Administration without a manual
                                                               installation.

  PostgreSQL          Runtime driver via                       Relational database that
                      org.postgresql:postgresql                persists Flowable\'s runtime and
                                                               history tables (ACT\_\* schema)
                                                               as well as application data.

  Maven               via mvnw / mvnw.cmd wrapper              Build automation tool used to
                                                               compile, test, and package the
                                                               application
                                                               (spring-boot-starter-parent
                                                               2.7.18).

  REST API (Spring    spring-boot-starter-web                  Exposes HTTP endpoints for
  Web)                                                         starting processes, retrieving
                                                               tasks, and completing tasks.

  Postman             Client tool                              Used to manually exercise and
                                                               validate the REST endpoints
                                                               during development and testing.

  pgAdmin             Client tool                              Used to inspect PostgreSQL
                                                               tables, verify Flowable schema
                                                               creation, and debug persisted
                                                               data.

  IntelliJ IDEA       IDE                                      Primary development environment
                                                               for writing, running, and
                                                               debugging the Spring Boot
                                                               application.

  Lombok              org.projectlombok:lombok (optional)      Reduces boilerplate in Java
                                                               classes
                                                               (getters/setters/constructors)
                                                               via annotations.

  JUnit 5 / Spring    spring-boot-starter-test                 Automated testing framework used
  Boot Test                                                    for the FlowableControllerTest
                                                               test class.

  Git                 Optional                                 Version control for source
                                                               management; project includes
                                                               .gitignore and .gitattributes.
  ---------------------------------------------------------------------------------------------

**4. Flowable Installation and Environment Setup**

Flowable was not installed manually on the host machine. Instead, the
environment was set up by pulling the official Flowable Docker image and
running it as a container, giving access to the Flowable Modeler, Task
Application, and Administration console through the browser. BPMN
process models were designed inside this containerised environment,
exported as .bpmn20.xml files, and integrated into the Spring Boot
application described elsewhere in this document. This section documents
that setup end-to-end.

**4.1 Purpose**

Docker was chosen as the deployment mechanism for Flowable instead of a
manual, host-level installation. This decision was driven by the
following considerations:

-   Simplified installation: the entire Flowable stack (engine, Modeler,
    Task Application, and Administration UI) is packaged into a single
    image, avoiding manual configuration of application servers,
    dependencies, or a database schema by hand.

-   Consistent environment: the containerised Flowable instance behaves
    identically regardless of the host operating system, eliminating
    "works on my machine" discrepancies between development sessions.

-   Portability: the same image can be pulled and run on any machine
    with Docker installed, making the setup reproducible across laptops
    or team members without re-following a lengthy installation guide.

-   Easy deployment and teardown: the container can be started, stopped,
    or removed with a single command, which is well suited to an
    evaluation and development workflow where Flowable is only needed to
    design and export BPMN models.

**4.2 Prerequisites**

Before setting up the project and the Flowable environment, the
following software was installed and configured on the development
machine:

-   Java JDK 17 --- required to compile and run the Spring Boot
    application.

-   Apache Maven --- build automation tool used to compile, test, and
    package the project (invoked via the mvnw wrapper).

-   Spring Boot --- the application framework the workflow engine is
    built on.

-   PostgreSQL --- the relational database used for both Flowable\'s
    runtime/history schema and application data.

-   pgAdmin --- GUI client used to inspect and verify PostgreSQL tables.

-   IntelliJ IDEA --- primary IDE used for development, running, and
    debugging the Spring Boot application.

-   Docker Desktop --- container runtime used to pull and run the
    Flowable image.

-   Postman --- REST client used to exercise the deployed workflow
    endpoints.

-   Git (optional) --- version control for source management.

**4.3 Docker Installation**

Docker Desktop was installed and configured on the development machine
as the container runtime that would host Flowable. Once installed, the
setup was verified using the Docker CLI before proceeding:

docker \--version\
docker ps

The docker \--version command confirms that the Docker engine is
installed and reports its version, while docker ps lists any currently
running containers (returning an empty table on a fresh installation). A
successful response from both commands confirms that Docker Desktop is
installed correctly and the Docker daemon is running, which is a
prerequisite for pulling and starting the Flowable image in the next
step.

**4.4 Pulling the Flowable Image**

With Docker confirmed to be working, the official Flowable image was
downloaded from Docker Hub:

docker pull flowable/all-in-one

This command downloads the flowable/all-in-one image --- which bundles
the Flowable process engine together with the Modeler, Task Application,
and Administration web applications --- from the public Docker Hub
registry to the local machine. Pulling the image is a one-time step
(repeated only when a newer image version is required); once present
locally, the image can be used to start a container at any time without
re-downloading it, unless it is explicitly removed.

**4.5 Running the Flowable Container**

After the image was pulled, a container was created and started from it.
Starting the container involves the following concerns:

-   Container creation: a new container instance is created from the
    flowable/all-in-one image, giving an isolated, self-contained
    runtime for the Flowable applications separate from the host system.

-   Port mapping: the container\'s internal web port is mapped to a port
    on the host machine, which is what makes the Flowable UI reachable
    from a browser running on the host.

-   Background execution: the container is run in detached mode so that
    it continues running in the background without occupying a terminal
    session, allowing normal development work to continue in parallel.

-   Accessing the application through the browser: once the container
    has finished starting, the Flowable applications become reachable at
    the mapped host port through any standard web browser.

After the container starts successfully, all Flowable services --- the
Modeler, the Task Application, and the Administration console --- become
available together, since they are all part of the same all-in-one
image.

**4.6 Accessing Flowable UI**

With the container running, the Flowable web interface was accessed from
the browser using the configured URL for the mapped host port. The
all-in-one image exposes three applications from this single entry
point:

-   Flowable Modeler --- the visual design surface used to create BPMN
    process diagrams by dragging and connecting elements such as events,
    tasks, and gateways.

-   Task Application --- the interface used to view and interact with
    running process instances and their user tasks directly from the
    browser.

-   Administration --- the console used to inspect deployments, process
    definitions, and engine-level configuration.

**4.7 Creating BPMN Workflows**

BPMN workflows for this project were designed inside Flowable Modeler
using standard BPMN 2.0 notation. The elements used to build the
diagrams include:

-   Start Event --- marks the entry point and creation of a new process
    instance.

-   User Tasks --- human-performed approval steps such as Manager
    Approval and Admin Approval.

-   Sequence Flows --- directional connectors that define the order of
    execution between elements.

-   Exclusive Gateways --- decision points where exactly one outgoing
    path is taken based on a process variable.

-   Parallel Gateways (Split) --- fork execution into concurrent
    branches that begin at the same time.

-   Parallel Gateways (Merge) --- synchronise all incoming branches from
    a prior split before execution continues.

-   End Event --- marks completion of the process instance.

Using these elements, three workflow variants were modelled and
validated inside Flowable Modeler:

-   A sequential approval workflow (Manager → Admin).

-   A split and merge approval workflow, where Manager and Admin review
    run concurrently.

-   Approval and rejection logic driven by process variables evaluated
    at exclusive gateways.

**4.8 Exporting BPMN Files**

Once a diagram was validated inside Flowable Modeler --- checking that
every gateway was correctly wired and no sequence flow was left dangling
--- it was exported as a .bpmn20.xml file. This exported file is the
portable process definition artifact that is later handed off to the
Spring Boot application for deployment; it is not tied to the Docker
container once exported.

**4.9 Spring Boot Integration**

The exported BPMN file was integrated into the Spring Boot application
through the following steps:

-   Copying the exported .bpmn20.xml file into
    src/main/resources/processes, the folder that Flowable\'s Spring
    Boot starter scans for process definitions.

-   Adding the Flowable dependency
    (flowable-spring-boot-starter-process) to pom.xml, alongside the
    PostgreSQL driver dependency.

-   Configuring PostgreSQL connection properties (URL, username,
    password, and Hibernate/Flowable database settings) in
    application.properties.

-   Running the application using Maven (via the mvnw wrapper), which
    builds and launches the Spring Boot service.

-   Automatic deployment of the BPMN workflow by the Flowable Process
    Engine: on startup, flowable-spring-boot-starter-process detects the
    file under src/main/resources/processes and deploys it into
    PostgreSQL without any manual deployment call.

**4.10 Testing and Verification**

Once the Spring Boot application was running with the BPMN workflow
deployed, the setup was verified end-to-end:

-   Starting workflow instances through the REST APIs exposed by the
    application (see Section 9 for endpoint details).

-   Viewing and completing tasks using Postman, calling the Get Tasks
    and Complete Task endpoints against the running process instances.

-   Monitoring the runtime and history tables (ACT_RU\_\* and
    ACT_HI\_\*) in PostgreSQL using pgAdmin to confirm state transitions
    were being persisted correctly.

-   Confirming successful execution of both the sequential approval
    workflow and the split/merge approval workflow, including their
    approval and rejection paths.

**4.11 Benefits of Docker-Based Deployment**

Deploying Flowable via Docker, rather than through a manual
installation, provided the following advantages throughout development:

-   Fast setup: the environment was ready after a single pull and run
    command, instead of a multi-step manual installation.

-   Environment consistency: the same image guarantees an identical
    Flowable environment every time the container is (re)started.

-   Easy deployment and maintenance: starting, stopping, and removing
    the Flowable environment is a single Docker command.

-   Simplified upgrades: moving to a newer Flowable version is a matter
    of pulling an updated image rather than reinstalling software by
    hand.

-   Isolation from the host system: the Flowable runtime and its
    dependencies remain inside the container, keeping the host machine
    free of extra installed software.

-   Better portability for development and testing: the identical setup
    can be reproduced on any machine with Docker installed, which is
    useful when the project is reviewed or continued by others.

**5. System Architecture**

The system follows a layered architecture in which a single Spring Boot
application embeds the Flowable engine and exposes it through REST
controllers. There is no separate workflow server: the Flowable engine
runs in-process and shares the application\'s PostgreSQL connection
pool. The Dockerised Flowable environment described in Section 4 is used
only for offline design and export of BPMN diagrams; it is not part of
the running application\'s request path.

**5.1 Component Interaction**

-   Flowable Modeler (Docker) --- used offline by the developer, inside
    the containerised Flowable environment, to design the BPMN diagram;
    the output is a .bpmn20.xml file, not a runtime dependency of the
    deployed application.

-   BPMN XML --- the process definition, placed under
    src/main/resources/processes, forming the input artifact deployed
    into the engine.

-   Spring Boot Application (FlowableDemoApplication) --- bootstraps the
    application context, auto-configures the Flowable engine via
    flowable-spring-boot-starter-process, and starts the embedded
    servlet container.

-   Flowable Engine --- parses and deploys the BPMN XML, executes
    process instances, manages task assignment, and evaluates gateway
    conditions.

-   REST APIs (Controller layer) --- translate HTTP requests into calls
    against Flowable\'s RuntimeService and TaskService.

-   PostgreSQL Database --- persists both Flowable\'s ACT\_\*
    runtime/history tables and any application-specific tables.

-   Postman Client --- the external caller that exercises the REST APIs
    during development, manual testing, and demonstration.

**5.2 High-Level Flow**

A typical request flows through the system as follows:

-   1\. The developer designs a BPMN diagram in the Dockerised Flowable
    Modeler and exports it as .bpmn20.xml into
    src/main/resources/processes.

-   2\. On application startup, Spring Boot auto-configures the Flowable
    engine, which scans that resources folder and deploys the process
    definition into PostgreSQL (ACT_RE_PROCDEF, ACT_RE_DEPLOYMENT,
    ACT_GE_BYTEARRAY).

-   3\. A client (Postman or another service) calls the Start Process
    REST endpoint; the controller invokes
    RuntimeService.startProcessInstanceByKey(\...), creating rows in
    ACT_RU_EXECUTION and ACT_HI_PROCINST.

-   4\. The engine advances the token through the BPMN graph until it
    reaches a User Task, creating a row in ACT_RU_TASK and assigning it
    to the configured assignee.

-   5\. A client calls the Get Tasks endpoint to retrieve pending tasks
    for a user via TaskService.createTaskQuery().

-   6\. A client calls the Complete Task endpoint with a decision
    variable (e.g. decision=approve); TaskService.complete(taskId,
    variables) resumes execution, the engine evaluates the outgoing
    sequence flow conditions, and the process advances (to the next
    task, a gateway, or the end event).

-   7\. All state transitions are written to PostgreSQL, and completed
    tasks/processes move from the runtime tables into the corresponding
    ACT_HI\_\* history tables for audit purposes.

**6. BPMN Workflow Design**

The workflow is authored visually in Flowable Modeler using standard
BPMN 2.0 notation and exported as XML. Each element used in the design
is described below.

  -----------------------------------------------------------------------
  **BPMN Element**      **Description**
  --------------------- -------------------------------------------------
  Start Event           The entry point of the process, triggered when a
                        client calls the Start Process API. Marks the
                        creation of a new process instance.

  User Tasks            Human-performed steps in the process (e.g.
                        Manager Approval, Admin Approval) that appear in
                        a user\'s task list until explicitly completed
                        via the Complete Task API.

  Sequence Flow         Directional connectors between elements that
                        define the order of execution; can carry a
                        condition expression to control routing.

  Exclusive Gateway     A decision point where exactly one outgoing
                        sequence flow is taken, based on a process
                        variable such as decision (e.g. approve vs.
                        reject).

  Parallel Gateway      Forks execution into two or more concurrent
  (Split)               branches (e.g. simultaneous Manager and Admin
                        review) that all begin immediately.

  Parallel Gateway      Synchronises all incoming branches from a prior
  (Merge)               split; execution only continues once every
                        parallel branch has completed.

  End Event             Marks completion of the process instance; the
                        process moves from runtime tables into history
                        tables at this point.

  Process Variables     Named values (e.g. decision, requesterName,
                        amount) that travel with the process instance and
                        drive gateway conditions and task data.

  Assignee              Each User Task specifies an assignee (a fixed
  Configuration         user, an expression, or a candidate group)
                        determining who sees the task in their task list.

  Approval Flow         The sequence flow taken when decision ==
                        \'approve\', advancing the process to the next
                        approval step or the end event.

  Rejection Flow        The sequence flow taken when decision ==
                        \'reject\', typically routing the process to an
                        end event or a rework/notification step.
  -----------------------------------------------------------------------

**7. Process Deployment**

**7.1 Deployment Steps**

-   Design the process in Flowable Modeler and export it as a
    .bpmn20.xml file.

-   Place the exported file inside src/main/resources/processes so it is
    packaged on the application classpath.

-   On application startup, flowable-spring-boot-starter-process
    auto-detects files in this folder and deploys them automatically ---
    no manual deployment call is required for classpath-based processes.

-   The engine parses the XML, validates it against the BPMN 2.0 schema,
    and stores the raw XML bytes in ACT_GE_BYTEARRAY, with a
    corresponding row created in ACT_RE_DEPLOYMENT.

-   A new row is inserted into ACT_RE_PROCDEF representing the deployed
    Process Definition, including its process key and an
    auto-incremented version.

**7.2 Process Definition, Key, and Deployment Lifecycle**

The process key is a stable, developer-assigned identifier (defined in
the BPMN XML\'s process id attribute) used by client code to start a
process without referencing a specific version, via
RuntimeService.startProcessInstanceByKey(key). Each redeployment of a
BPMN file with the same key creates a new version in ACT_RE_PROCDEF,
while previously started instances continue running against the process
definition version they were started with. This versioning allows
workflow changes to be rolled out without breaking in-flight processes.

**8. Spring Boot Implementation**

**8.1 Controller Layer**

REST controllers act as the boundary between HTTP clients and the
Flowable engine. Each endpoint delegates to a Flowable service
(RuntimeService or TaskService) and translates the result into a JSON
response, keeping the controller layer thin.

**8.2 RuntimeService**

RuntimeService is the Flowable API used to start and manage running
process instances. The controller uses
startProcessInstanceByKey(processKey, variables) to create a new
instance and pass in initial process variables supplied in the request
body.

**8.3 TaskService**

TaskService is used to query and act on user tasks: createTaskQuery()
(optionally filtered by assignee) retrieves pending tasks, and
complete(taskId, variables) finishes a task and resumes process
execution with the supplied decision/output variables.

**8.4 REST Endpoints, Request/Response, and Error Handling**

Endpoints accept and return JSON. Process variables are passed as a JSON
map and mapped directly onto Flowable\'s variables map. Errors --- such
as an unknown process key, a task ID that no longer exists, or a missing
required variable --- are caught at the controller boundary and
translated into meaningful HTTP status codes (for example 404 for an
unknown task, 400 for a malformed request) with a JSON error body,
rather than leaking raw Flowable exceptions to the client.

**9. REST API Design**

**9.1 Start Process**

  -----------------------------------------------------------------------
  **Field**          **Value**
  ------------------ ----------------------------------------------------
  URL                /api/process/start/{processKey}

  Method             POST

  Request            { \"variables\": { \"requesterName\": \"John Doe\",
                     \"amount\": 1500 } }

  Response           { \"processInstanceId\": \"\<generated-id\>\",
                     \"processKey\": \"\<processKey\>\", \"status\":
                     \"STARTED\" }

  Description        Starts a new instance of the named process
                     definition, seeding it with the supplied process
                     variables.
  -----------------------------------------------------------------------

**9.2 Get Tasks**

  -----------------------------------------------------------------------
  **Field**          **Value**
  ------------------ ----------------------------------------------------
  URL                /api/tasks?assignee={user}

  Method             GET

  Request            Query parameter: assignee (optional) --- filters
                     tasks assigned to a specific user.

  Response           \[ { \"taskId\": \"\<id\>\", \"taskName\": \"Manager
                     Approval\", \"processInstanceId\": \"\<id\>\",
                     \"assignee\": \"\<user\>\" } \]

  Description        Returns the list of currently pending user tasks,
                     optionally filtered by assignee.
  -----------------------------------------------------------------------

**9.3 Complete Task**

  -----------------------------------------------------------------------
  **Field**          **Value**
  ------------------ ----------------------------------------------------
  URL                /api/tasks/{taskId}/complete

  Method             POST

  Request            { \"variables\": { \"decision\": \"approve\" } }

  Response           { \"taskId\": \"\<id\>\", \"status\": \"COMPLETED\"
                     }

  Description        Completes the given task with the supplied output
                     variables, causing the process to advance along the
                     corresponding sequence flow.
  -----------------------------------------------------------------------

**10. Database Design**

Flowable automatically creates and manages its own schema of ACT\_\*
tables in PostgreSQL on first startup. These tables separate runtime
state (current, in-flight data) from history state (a permanent audit
trail).

  -----------------------------------------------------------------------
  **Table**           **Purpose**
  ------------------- ---------------------------------------------------
  ACT_RE_PROCDEF      Repository table storing deployed Process
                      Definitions --- one row per version of each process
                      key.

  ACT_RU_TASK         Runtime table storing currently active (not yet
                      completed) user tasks and their assignees.

  ACT_RU_EXECUTION    Runtime table tracking the current execution state
                      (token position) of every active process instance
                      and its sub-executions, including parallel
                      branches.

  ACT_HI_PROCINST     History table recording every process instance ever
                      started, including start/end time and outcome, for
                      audit and reporting.

  ACT_HI_TASKINST     History table recording every task instance ever
                      created, including who completed it, when, and with
                      what outcome.

  ACT_GE_BYTEARRAY    General table storing binary artifacts, including
                      the raw BPMN XML bytes for each deployment.

  ACT_RE_DEPLOYMENT   Repository table recording each deployment event (a
                      unit of one or more BPMN resources deployed
                      together).
  -----------------------------------------------------------------------

**11. Process Execution Flow**

A sequential approval instance of the workflow executes in the following
order:

**Start Process → Manager Approval → Admin Approval → End Process**

-   Start Process: a client call creates a new process instance and
    seeds initial variables.

-   Manager Approval: a User Task is created and assigned; the process
    waits until this task is completed with a decision variable.

-   Admin Approval: on approval, the sequence flow routes to a second
    User Task assigned to an admin; on rejection, the flow instead
    routes toward the end event.

-   End Process: once the final task is completed (or a rejection path
    is taken), the process instance reaches its End Event and moves into
    the history tables.

**11.1 Split and Merge Execution**

For processes that require simultaneous, independent review, the flow
instead passes through a Parallel Gateway Split immediately after the
Start Event, creating concurrent branches (for example, Manager Approval
and Admin Approval running at the same time rather than in sequence).
Each branch executes independently in its own sub-execution row in
ACT_RU_EXECUTION. Execution proceeds to the End Event only after a
Parallel Gateway Merge confirms that every branch created by the
corresponding split has completed.

**12. Split and Merge Implementation**

**12.1 Parallel Gateway Split**

When execution reaches the Parallel Gateway (Split), Flowable creates
one concurrent sub-execution per outgoing sequence flow. Each
sub-execution independently proceeds to its own User Task, so multiple
approvals (e.g. Manager and Admin) run at the same time rather than
waiting on one another.

**12.2 Parallel Gateway Merge**

The corresponding Parallel Gateway (Merge) is configured with the same
number of incoming sequence flows as the split had outgoing ones.
Flowable tracks how many of these incoming flows have arrived; execution
only passes through the merge --- synchronising the branches back into a
single execution --- once all of them have arrived.

**12.3 Outcome Scenarios**

-   Everyone approves: all parallel branches complete with
    decision=approve; the merge gateway synchronises, and execution
    proceeds to the End Event (or the next step).

-   One person rejects: depending on the process design, a rejection can
    either (a) still wait for the merge and then route via an Exclusive
    Gateway to a rejection End Event, or (b) be modelled with a
    cancelling boundary event that terminates the sibling branches
    immediately --- the latter requires an explicit cancelling event
    sub-process in the BPMN design.

-   Process terminates: reached when execution arrives at any End Event,
    at which point the instance is closed and moved to the ACT_HI\_\*
    history tables.

-   Process continues: occurs when the decision variable satisfies the
    condition on an outgoing sequence flow that leads to further tasks
    rather than directly to an End Event.

**13. Decision Management**

Routing decisions are driven by simple process variables set when a task
is completed. The most common variable in this workflow is decision,
which is set to either approve or reject by the client calling the
Complete Task API.

-   decision = approve --- satisfies the condition on the sequence flow
    leading toward the next approval step or the successful End Event.

-   decision = reject --- satisfies the condition on the alternate
    sequence flow leading toward a rejection End Event.

Each outgoing sequence flow from an Exclusive Gateway carries a
condition expression written in UEL (Unified Expression Language), such
as \${decision == \'approve\'}. When the gateway is reached, Flowable
evaluates each outgoing condition against the current process variables
and follows the first flow whose condition evaluates to true.

**14. Testing Strategy**

**14.1 Automated Testing**

The project includes a JUnit-based test class, FlowableControllerTest,
executed via the Maven Surefire plugin. The most recent verified build
ran this test suite successfully:

  -----------------------------------------------------------------------
  **Metric**               **Result**
  ------------------------ ----------------------------------------------
  Test class               com.iit.flowable.demo.FlowableControllerTest

  Tests run                1

  Failures / Errors /      0 / 0 / 0
  Skipped                  

  Elapsed time             4.216 s

  Overall build result     BUILD SUCCESS (Total time 03:31 min)
  -----------------------------------------------------------------------

**14.2 Manual / Tool-Based Testing**

-   Postman: used to call the Start Process, Get Tasks, and Complete
    Task endpoints directly, inspecting HTTP status codes and JSON
    response bodies.

-   PostgreSQL (via pgAdmin): used to confirm that ACT_RE_PROCDEF,
    ACT_RU_TASK, ACT_RU_EXECUTION, and the ACT_HI\_\* tables were
    populated correctly after each API call.

-   Flowable Task Application (Docker): cross-checked against
    TaskService query results returned by the Get Tasks API to confirm
    assignee correctness.

-   Flowable Modeler (Docker): used to visually re-validate the BPMN
    diagram (correct gateway wiring, no dangling flows) before each
    redeployment.

**14.3 Validation Approach**

Workflows were validated end-to-end by starting a process instance via
REST, retrieving the resulting task, completing it with each possible
decision value, and confirming --- both through the API response and by
inspecting the database --- that execution routed to the expected next
step or End Event.

**15. Error Handling**

The table below documents issues encountered during development and how
each was resolved.

  -----------------------------------------------------------------------
  **Issue**            **Cause / Resolution**
  -------------------- --------------------------------------------------
  Process definition   Raised when startProcessInstanceByKey is called
  not found            with a key that has not been deployed; resolved by
                       confirming the BPMN file\'s process id matches the
                       key used in the API call and that the file is
                       present under src/main/resources/processes.

  Wrong process key    A mismatch between the key in the BPMN XML and the
                       key passed by the client; resolved by
                       standardising the key naming convention across the
                       diagram and controller code.

  Task not found       Occurs when completing a taskId that has already
                       been completed or does not exist; handled by
                       returning a 404 response instead of propagating
                       the raw Flowable exception.

  Deployment issues    Occasionally caused by an invalid or malformed
                       BPMN file; resolved by re-validating the diagram
                       in Flowable Modeler before export.

  BPMN validation      Schema violations (e.g. an unconnected gateway)
  errors               detected at deployment time; resolved by
                       inspecting the engine\'s validation error message
                       and correcting the diagram.

  API errors           Malformed JSON or missing required variables in a
                       request body; handled with request validation and
                       a 400 Bad Request response.

  Database connection  Misconfigured PostgreSQL connection properties
  issues               preventing schema creation; resolved by verifying
                       datasource URL, credentials, and that the
                       PostgreSQL service was running.

  \'No plugin found    Encountered when the Maven wrapper was invoked
  for prefix\' build   with an invalid goal shorthand (\'RC\') not
  error                resolvable to any configured plugin group;
                       resolved by using the correct Maven goal (e.g.
                       mvnw test) instead of an unrecognised prefix,
                       after which the build completed successfully (see
                       Section 14.1).
  -----------------------------------------------------------------------

**15.1 Troubleshooting Method**

-   Re-run the failing Maven command with -e for a full stack trace, or
    -X for full debug logging.

-   Check the application startup log for Flowable-specific deployment
    errors before assuming a REST-layer bug.

-   Cross-check PostgreSQL tables via pgAdmin to confirm whether the
    issue is in the engine, the database, or the API layer.

-   Re-validate the BPMN diagram in Flowable Modeler whenever a
    deployment-time error is reported.

**16. Security Considerations**

-   User task assignment: tasks should be assigned using verified user
    identifiers or candidate groups so that only intended users can view
    or complete them.

-   Authentication possibilities: the current implementation does not
    enforce authentication; Spring Security (basic auth, JWT, or OAuth2)
    can be layered on the REST controllers to restrict access to
    authenticated users.

-   Authorization: task completion should be restricted so only the
    assigned user (or a member of the candidate group) can complete a
    given task, preventing unauthorized approvals.

-   Role-based workflow: BPMN assignee expressions can reference roles
    or groups rather than individual users, allowing role-based routing
    (e.g. any \'manager\' can claim a Manager Approval task).

-   API security recommendations: enforce HTTPS in production, validate
    and sanitise all request bodies, and avoid exposing internal
    Flowable exception details in API error responses.

-   Container access: the Dockerised Flowable environment used for
    modelling should be restricted to trusted developer machines and not
    exposed on a public network, since the all-in-one image is intended
    for design-time use rather than production hosting.

**17. Performance Considerations**

-   Workflow execution efficiency: keeping BPMN diagrams simple
    (avoiding unnecessary nested sub-processes) reduces the number of
    database writes per state transition.

-   Database optimization: indexing frequently queried columns
    (assignee, process instance ID) and periodically archiving old
    ACT_HI\_\* history rows keeps query performance stable as volume
    grows.

-   Concurrent workflows: Flowable\'s execution model supports many
    concurrent process instances; connection pool sizing (e.g. HikariCP
    settings) should be tuned to match expected concurrent load.

-   Scalability: the engine can be scaled horizontally by running
    multiple Spring Boot instances against the same PostgreSQL database,
    since Flowable supports clustered/job-executor-aware deployment.

-   Future improvements: introducing asynchronous continuations for
    long-running branches and caching frequently read process
    definitions can further reduce latency under load.

**18. Future Enhancements**

-   Dynamic workflow creation --- allow authorised users to upload new
    BPMN diagrams at runtime rather than only via classpath deployment.

-   Email notifications --- notify assignees automatically when a new
    task is created.

-   User authentication --- integrate Spring Security to authenticate
    API callers and task actions.

-   Dashboard --- a front-end view of running processes, pending tasks,
    and history.

-   File upload support --- allow documents to be attached to a process
    instance or task.

-   Role management --- formal role/group administration for task
    assignment.

-   Audit reports --- exportable reports built from the ACT_HI\_\*
    history tables.

-   Workflow versioning UI --- a way to compare and manage multiple
    deployed versions of a process definition.

-   ERP integration --- connecting process variables and completed tasks
    to external ERP systems via service tasks.

-   Production-grade Flowable hosting --- moving from the Docker-based
    design-time image to a hardened, production deployment of the
    Flowable engine if a standalone workflow server is required in
    future.

**19. Conclusion**

This project implements a working Workflow Engine by embedding the
Flowable BPMN process engine inside a Spring Boot application backed by
PostgreSQL. Flowable itself was set up without a manual installation, by
pulling and running the official flowable/all-in-one Docker image, which
provided the Modeler, Task Application, and Administration console used
to design and export the BPMN diagrams. A BPMN diagram --- covering
sequential approval, parallel split/merge approval, and decision-based
rejection handling --- is deployed automatically at startup and driven
through REST endpoints for starting processes, listing tasks, and
completing tasks. The implementation was verified through an automated
JUnit test suite (FlowableControllerTest, passing with 0 failures) and
manual REST/database validation using Postman and pgAdmin. The result is
an auditable, extensible foundation for approval-style business
processes, with a clear path toward authentication, notifications, and a
management dashboard as future enhancements.
