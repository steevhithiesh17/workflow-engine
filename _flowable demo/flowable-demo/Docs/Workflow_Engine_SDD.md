# Software Design Document

## Workflow Engine using Flowable BPMN with Spring Boot and PostgreSQL


## Table of Contents

1. Introduction
2. Project Overview
3. Problem Statement
4. Objectives
5. Scope
6. System Architecture
7. Workflow Design
8. Workflow Scenarios
9. BPMN Design
10. Actor Design
11. Functional Requirements
12. Non-Functional Requirements
13. Process Variables
14. Database Design
15. Workflow Execution Flow
16. UML Diagrams
17. Split and Merge Design
18. Assumptions
19. Constraints
20. Future Enhancements
21. Conclusion

---

## 1. Introduction

A workflow engine is a software component responsible for defining, executing, and managing business processes according to a predefined set of rules. It interprets a process model — typically expressed using a standardized notation — and drives the execution of that model at runtime, coordinating tasks between human participants and automated systems. Workflow engines abstract the control logic of a business process away from application code, allowing the sequence of activities, decision points, and responsible parties to be modeled visually rather than hardcoded into the application.

Workflow automation has become increasingly important in modern organizations because manual, paper-based, or ad-hoc approval systems are slow, error-prone, and difficult to audit. As organizations grow, the number of approval chains, escalation paths, and cross-department handoffs increases in complexity. Automating these processes reduces turnaround time, enforces consistency, provides visibility into the status of ongoing work, and creates a reliable audit trail of who approved or rejected a request and when.

Flowable is an open-source, lightweight business process engine written in Java that implements the BPMN 2.0 (Business Process Model and Notation) standard. It allows developers to design process models as BPMN diagrams and deploy them directly into a Java application, where the engine manages process instances, user tasks, gateways, and process variables. Flowable integrates naturally with the Spring Boot ecosystem through its Spring Boot starter, which simplifies engine configuration, dependency injection, and integration with a relational database such as PostgreSQL for persisting process state.

This document describes the design of a workflow engine built using Flowable BPMN, Spring Boot, and PostgreSQL. It focuses exclusively on the design of the system — its architecture, workflow models, actor responsibilities, and data structures — and intentionally excludes implementation and deployment details, which fall outside the scope of this document.

---

## 2. Project Overview

The objective of this project is to design and develop a workflow engine capable of automating business approval processes using the Flowable BPMN engine, integrated with a Spring Boot application layer and backed by a PostgreSQL database. The system is intended to replace manual, email-driven, or spreadsheet-based approval tracking with a structured, engine-driven process that enforces the correct sequence of approvals, captures decisions, and maintains a persistent record of process state.

At a high level, the application exposes REST APIs that allow a workflow to be started, tasks to be listed and claimed by users, and decisions (approve or reject) to be submitted. Each of these actions is translated into an operation against the Flowable process engine, which advances the underlying BPMN process instance according to its defined flow. The engine evaluates process variables at gateways to determine the next task or the termination of the process, and persists all runtime and historical data to PostgreSQL.

The system is designed to support multiple workflow models simultaneously — for example, a simple sequential approval chain as well as a more complex workflow involving parallel approvals and synchronization — by deploying multiple BPMN definitions into the same engine instance. This design allows the platform to be reused across different approval scenarios without requiring separate infrastructure for each.

---

## 3. Problem Statement

Manual approval systems, whether based on physical paperwork, email threads, or informal verbal confirmation, present several recurring challenges in organizational settings:

| Challenge | Description |
|---|---|
| Lack of visibility | Requesters and managers have no reliable way to see where a request currently stands in the approval chain. |
| Inconsistent process enforcement | Approval steps can be skipped, reordered, or forgotten because there is no system enforcing the defined sequence. |
| Delayed turnaround | Requests can sit unnoticed in an inbox or on a desk for extended periods without any escalation mechanism. |
| No audit trail | It is difficult to reconstruct who approved or rejected a request, and when, after the fact. |
| Difficulty handling complex flows | Processes that require parallel approvals from multiple stakeholders, followed by synchronization, are very hard to coordinate manually. |
| Poor scalability | As the number of requests grows, manual tracking becomes increasingly unmanageable and error-prone. |

These challenges motivate the need for a workflow automation system that formally models approval processes, enforces their execution through a dedicated engine, and persists all state and history in a queryable data store.

---

## 4. Objectives

The design of the workflow engine is guided by the following objectives:

- **Automating approval workflows**: Replace manual coordination of approval steps with an engine-driven process that automatically advances requests through the correct sequence of tasks.
- **Reducing manual intervention**: Minimize the need for participants to manually track, forward, or remind others about pending approvals.
- **Supporting multiple workflow models**: Allow different BPMN process definitions to be deployed and executed concurrently, so the platform can serve more than one type of approval scenario.
- **Maintaining workflow state**: Persist the current state of every process instance so that in-progress workflows can be resumed, queried, and monitored at any time.
- **Tracking approvals and rejections**: Record every decision made at each task, along with the identity of the approver and the outcome, to support auditing and reporting.
- **Improving scalability**: Design the system so that additional workflow definitions, task types, and participants can be added without requiring structural changes to the core engine integration.

---

## 5. Scope

### 5.1 In Scope

- Design of BPMN 2.0 process models representing sequential, parallel, and conditional approval workflows.
- Design of the Spring Boot application layer that interfaces with the Flowable process engine.
- Design of the database schema and data persistence strategy using PostgreSQL, leveraging Flowable's runtime and history tables.
- Design of REST API endpoints for starting workflows, retrieving tasks, and submitting decisions, at a conceptual/interface level.
- Design of actor roles and their responsibilities within the workflow.
- Design of process variables used to drive decision-based routing.
- Design of split (parallel) and merge (synchronization) workflow patterns.

### 5.2 Out of Scope

- Deployment architecture, containerization, and infrastructure provisioning.
- Detailed source code, class-level implementation, or API request/response payload specifications.
- User interface (UI) design and front-end implementation.
- Authentication and authorization implementation details (though security is addressed conceptually under non-functional requirements).
- Integration with external notification systems (email, SMS), which is identified only as a future enhancement.

---

## 6. System Architecture

The system follows a layered architecture in which each component has a clearly defined responsibility, and communication between layers occurs through well-defined interfaces. The major components of the architecture are described below.

| Component | Responsibility |
|---|---|
| User | Initiates workflow requests and interacts with assigned tasks (approve/reject) through client applications. |
| REST APIs | Expose endpoints for starting process instances, querying tasks, and submitting task decisions; act as the entry point into the Spring Boot application. |
| Spring Boot Application | Hosts the business logic layer, mediates between REST APIs and the Flowable engine, and manages application configuration. |
| Flowable Process Engine | Interprets deployed BPMN models, creates and advances process instances, manages task assignment, and evaluates gateway conditions. |
| BPMN Models | Define the structure of each workflow — the sequence of tasks, gateways, and events — and are deployed into the process engine. |
| PostgreSQL Database | Persists runtime and historical data for process instances, tasks, variables, and deployments, managed through Flowable's schema. |

### 6.1 Component Interaction

The user interacts with the system through the REST API layer, which is the single point of entry into the application. When a user submits a request to start a workflow, the Spring Boot application receives the request and invokes the Flowable Runtime Service, which starts a new process instance based on the relevant deployed BPMN model. The process engine evaluates the model's start event and advances execution to the first user task, creating a task instance that is persisted to PostgreSQL.

When a task is completed — for example, when a manager approves or rejects a request — the client sends a decision to the REST API, which forwards the decision, along with any relevant process variables, to the Flowable Task Service. The engine evaluates the decision, updates the process variables, and advances the process instance along the appropriate sequence flow, which may involve evaluating an exclusive gateway to determine the next task, or an end event to terminate the process.

Throughout execution, the Flowable engine writes runtime state (active process instances, active tasks, variable values) and historical state (completed process instances, completed tasks, audit records) to PostgreSQL. This separation between runtime and history tables allows the system to efficiently query currently active work while retaining a complete historical record for reporting and auditing purposes.

*[Insert System Architecture Diagram here]*

---

## 7. Workflow Design

The workflow design is expressed using BPMN 2.0, a standardized graphical notation for modeling business processes. The following BPMN concepts form the building blocks of the workflows designed for this system.

| BPMN Element | Description |
|---|---|
| Start Event | Marks the point at which a process instance begins execution; triggered when a workflow is initiated. |
| End Event | Marks the point at which a process instance (or a branch of it) terminates. |
| User Task | Represents a unit of work that must be performed by a human participant, such as reviewing and approving a request. |
| Sequence Flow | Defines the directional connection between two elements, representing the order in which activities occur. |
| Exclusive Gateway | Evaluates a condition and routes execution along exactly one of several possible outgoing sequence flows, used for approve/reject branching. |
| Parallel Gateway (Split) | Splits a single flow into multiple concurrent branches that execute independently. |
| Parallel Gateway (Merge) | Synchronizes multiple concurrent branches, waiting for all incoming flows to arrive before continuing execution. |
| Split Gateway | Used generically to describe the point at which a process divides into multiple paths, whether exclusive or parallel. |
| Merge Gateway | Used generically to describe the point at which multiple paths converge back into a single flow. |
| Process Variables | Named values associated with a process instance that carry data (such as decisions and identifiers) between tasks and gateways. |
| Decision-based Routing | The mechanism by which gateways use process variable values to determine which outgoing sequence flow to follow. |

Each workflow modeled in this system begins with a start event that captures initial request data, proceeds through one or more user tasks representing approval steps, and uses exclusive gateways to branch based on the outcome of each approval (approved or rejected). Where multiple approvals must occur independently of one another, parallel gateways are used to split the flow into concurrent branches, which are later synchronized using a corresponding merge gateway before the process reaches its end event.

---

## 8. Workflow Scenarios

This section describes the workflow scenarios supported by the system design.

### 8.1 Sequential Approval Workflow

In a sequential approval workflow, a request passes through a fixed, ordered chain of approvers, where each approver's decision determines whether the request proceeds to the next approver or is terminated. A typical example is a **manager approval** followed by a **Dean/Admin approval**: the request is first routed to the manager's task list; if approved, it is routed to the Dean or Admin's task list for final approval; if rejected at either stage, the process follows the rejection path directly to an end event, and no further approval steps are executed.

- **Approval path**: Each stage's exclusive gateway routes the process to the next user task in the chain when the decision variable indicates approval.
- **Rejection path**: Each stage's exclusive gateway routes the process directly to a terminating end event when the decision variable indicates rejection, short-circuiting any remaining approval steps.

### 8.2 Split Workflow (Parallel Approval)

In scenarios where a request requires input from multiple independent stakeholders — for example, both a finance reviewer and a technical reviewer — the process uses a parallel gateway immediately after the initiating task to split execution into concurrent branches. Each branch contains its own user task, and the branches execute independently, meaning the order in which the finance and technical reviewers complete their tasks does not affect the outcome of the other branch.

### 8.3 Merge Workflow (Synchronization)

Following a split, the concurrent branches must be reconciled before the process can proceed. A corresponding parallel gateway configured as a merge point waits for all incoming branches to complete before allowing execution to continue. This ensures that a subsequent task — such as a final sign-off — only occurs once every parallel approval has been recorded, preventing the process from advancing prematurely on partial input.

### 8.4 Parallel Approvals with Conditional Outcome

A more advanced variation combines parallel approval with conditional routing: after the merge point, an exclusive gateway evaluates the combined outcome of the parallel branches (for example, requiring that both reviewers approved) to determine whether the process proceeds to completion or is routed to a rejection path.

---

## 9. BPMN Design

BPMN diagrams for this system are designed using the Flowable Modeler, a browser-based modeling tool that allows process designers to construct BPMN 2.0 diagrams visually by dragging and connecting elements such as events, tasks, and gateways onto a canvas. The Modeler produces a standards-compliant BPMN XML definition, which is subsequently deployed into the Flowable process engine.

Each workflow scenario described in Section 8 corresponds to a distinct BPMN diagram designed in the Modeler:

- A diagram representing the sequential manager-then-admin approval chain, with exclusive gateways controlling the approval and rejection paths.
- A diagram representing the split/merge parallel approval scenario, using parallel gateways at both the divergence and convergence points.
- A diagram representing the combined parallel-approval-with-conditional-outcome scenario.

*[Insert BPMN Diagram – Sequential Approval Workflow here]*

*[Insert BPMN Diagram – Split and Merge Parallel Approval Workflow here]*

*[Insert Screenshot of Flowable Modeler Canvas here]*

---

## 10. Actor Design

The system defines the following actors, each with distinct responsibilities within the workflow.

| Actor | Responsibilities |
|---|---|
| Employee | Initiates a workflow request by providing the required request data; monitors the status of submitted requests. |
| Manager | Reviews requests routed to them, and records an approval or rejection decision, which determines whether the request proceeds to the next stage. |
| Dean | Performs a higher-level or final review for requests that have already received manager approval, acting as a subsequent stage in the sequential approval chain. |
| Admin | Holds administrative oversight of the workflow system, and in certain workflow models, performs the final approval step in place of, or alongside, the Dean. |
| Workflow Engine | Acts as the automated coordinator of the process: creates process instances, generates and assigns tasks, evaluates gateway conditions, and persists process state; does not make approval decisions itself but enforces the structure within which human actors make them. |

---

## 11. Functional Requirements

The following functional requirements define the behavior the system must support at the design level.

| ID | Requirement | Description |
|---|---|---|
| FR-01 | Start workflow | The system shall allow an authorized user to initiate a new process instance for a given workflow definition. |
| FR-02 | View tasks | The system shall allow a user to retrieve the list of tasks currently assigned to them. |
| FR-03 | Approve task | The system shall allow a user to submit an approval decision for a task assigned to them, advancing the process instance accordingly. |
| FR-04 | Reject task | The system shall allow a user to submit a rejection decision for a task assigned to them, routing the process instance to the appropriate rejection path. |
| FR-05 | Move to next approval | Upon an approval decision, the system shall automatically advance the process instance to the next user task defined in the workflow model. |
| FR-06 | Stop workflow on rejection | Upon a rejection decision, the system shall terminate the relevant branch of the process instance without creating further approval tasks. |
| FR-07 | Split workflow execution | The system shall support dividing a process instance into multiple concurrent branches at a defined parallel gateway. |
| FR-08 | Merge workflow execution | The system shall support synchronizing multiple concurrent branches at a defined parallel gateway before continuing execution. |
| FR-09 | Store workflow data | The system shall persist all process instance data, task data, and process variables associated with a workflow to the underlying database. |

---

## 12. Non-Functional Requirements

| Category | Description |
|---|---|
| Performance | The system shall process task transitions and gateway evaluations with minimal latency, ensuring that workflow advancement feels immediate to end users. |
| Reliability | The system shall ensure that process state is durably persisted, so that in-progress workflows are not lost in the event of an application restart. |
| Maintainability | The design shall allow BPMN process definitions to be updated or versioned independently of the Spring Boot application code. |
| Scalability | The system shall be designed to accommodate an increasing number of concurrent process instances and workflow definitions without structural redesign. |
| Availability | The system shall be designed so that the workflow engine and its underlying database remain accessible during normal operating hours with minimal downtime. |
| Security | The system shall restrict task visibility and decision submission to the users or roles to whom a task is assigned. |
| Usability | The task and decision submission interfaces shall present clear, unambiguous information about the current stage and required action for each request. |

---

## 13. Process Variables

Process variables are named values attached to a process instance that carry information between tasks, gateways, and the underlying data store. They are central to the decision-based routing used throughout the workflow models.

| Variable | Description |
|---|---|
| `approved` | A boolean value indicating whether the most recent task decision was an approval; evaluated by exclusive gateways to determine routing. |
| `decision` | A descriptive value capturing the outcome of a task, used where more than a simple boolean distinction is required (e.g., approved, rejected, returned for revision). |
| `assignee` | Identifies the user or role responsible for completing the current or next task in the process. |
| `processDefinitionKey` | Identifies which deployed BPMN process definition a given process instance was created from, allowing the engine to distinguish between multiple concurrently deployed workflow models. |
| `taskId` | Uniquely identifies a specific task instance within a process, used to reference the task when submitting a decision. |

These variables are set either when a process instance is started (initial request data) or when a task is completed (decision data), and they persist as part of the process instance's state for the duration of its execution, remaining queryable in the historical data even after the process completes.

---

## 14. Database Design

PostgreSQL serves as the persistence layer for the workflow engine, storing both the runtime state of active process instances and the historical record of completed activity. Rather than requiring a custom-designed schema, the system relies on Flowable's own runtime and history table structure, which is automatically created and managed by the engine when it connects to the configured PostgreSQL instance.

Conceptually, the database stores the following categories of information:

| Data Category | Description |
|---|---|
| Process instances | Records representing each running or completed execution of a BPMN process definition, including its current state and associated variables. |
| Tasks | Records representing individual user tasks that have been created, including their assignment, status, and the process instance they belong to. |
| Executions | Internal records tracking the active execution path(s) of a process instance, including concurrent branches created by parallel gateways. |
| History | A durable, queryable record of completed process instances, completed tasks, and variable changes, retained after runtime data would otherwise be cleaned up. |
| Variables | Records storing the current or historical value of each process variable, associated with either a process instance or an individual task. |
| Deployments | Records representing each BPMN process definition that has been deployed into the engine, including its version and associated resources. |

At a conceptual level, Flowable separates its schema into runtime tables — which reflect only currently active process instances, executions, and tasks — and history tables, which retain a complete audit record regardless of whether the associated process instance is still active. This separation keeps runtime queries efficient while still supporting comprehensive reporting and auditing over historical data. No implementation-level table names, columns, or SQL are addressed in this design document, as schema management is handled internally by the Flowable engine.

---

## 15. Workflow Execution Flow

The end-to-end execution flow of a workflow, from deployment to completion, proceeds through the following stages:

1. **BPMN deployment**: A BPMN 2.0 process definition, designed in the Flowable Modeler, is deployed into the Flowable process engine, making it available for new process instances to be started from it.
2. **Process start**: A user initiates a workflow through the REST API, which invokes the engine's runtime service to create a new process instance from the specified deployed process definition, along with any initial process variables.
3. **Task creation**: The engine advances execution from the start event to the first user task, creating a task instance and assigning it to the appropriate actor based on the workflow model.
4. **User approval**: The assigned actor retrieves their pending task and submits a decision (approve or reject), which is passed to the engine along with any relevant process variables.
5. **Decision evaluation**: The engine evaluates the submitted decision at the corresponding exclusive gateway, determining which outgoing sequence flow to follow based on the current value of the relevant process variable.
6. **Next task generation**: If the decision routes the process forward, the engine creates the next task instance in the chain (or splits into parallel branches, if applicable) and assigns it to the appropriate actor.
7. **Process completion**: Once the process instance reaches an end event — whether through successful completion of all approval stages or early termination via a rejection path — the engine marks the process instance as completed and moves its data into the historical record.

---

## 16. UML Diagrams

The following UML diagrams supplement the BPMN process models by describing the system from complementary structural and behavioral perspectives. Diagrams are to be inserted at the indicated placeholders.

- **Use Case Diagram**: Depicts the interactions between the actors (Employee, Manager, Dean, Admin) and the system's primary use cases, such as "Start Workflow," "Approve Task," and "Reject Task."

  *[Insert Use Case Diagram here]*

- **Activity Diagram**: Illustrates the flow of activities within a single workflow scenario (e.g., the sequential approval workflow) from initiation to completion, including decision points.

  *[Insert Activity Diagram here]*

- **Sequence Diagram**: Shows the interaction sequence between the User, REST API, Spring Boot Application, and Flowable Process Engine during a task approval operation.

  *[Insert Sequence Diagram here]*

- **Component Diagram**: Depicts the major software components of the system (REST API layer, Spring Boot service layer, Flowable engine, PostgreSQL database) and the dependencies between them.

  *[Insert Component Diagram here]*

- **Workflow Diagram**: Provides a simplified, high-level view of a complete workflow scenario, intended for non-technical stakeholders.

  *[Insert Workflow Diagram here]*

---

## 17. Split and Merge Design

The split and merge pattern is central to supporting workflows that require independent, concurrent approvals. This section describes the design of that pattern in detail.

### 17.1 Parallel Gateway (Split)

At the point in the process where independent approvals must occur, a parallel gateway is placed with a single incoming sequence flow and multiple outgoing sequence flows, one for each concurrent branch. Unlike an exclusive gateway, the parallel split does not evaluate any condition — every outgoing branch is activated simultaneously when the gateway is reached. Each branch then proceeds to its own user task, assigned to a different actor.

### 17.2 Workflow Splitting and Multiple Parallel Approvals

Once split, each branch of the process instance executes independently. The engine tracks each branch as a separate execution within the same process instance, meaning that an actor completing their branch's task does not affect the state or timing of the other branch. This design allows, for example, a finance approval and a technical approval to occur in any order, or even simultaneously, without one blocking the other.

### 17.3 Merge Synchronization

A corresponding parallel gateway, configured as a merge point, is placed where the concurrent branches reconverge. This gateway has multiple incoming sequence flows (one from each branch) and a single outgoing sequence flow. The engine holds execution at this gateway until every incoming branch has arrived — that is, until every parallel task has been completed — before allowing the process to continue past the merge point. This guarantees that any subsequent step, such as a final decision or sign-off, is only reached once all required parallel input has been collected.

### 17.4 Workflow Termination on Rejection

Where a rejection can occur within one of the parallel branches, the design must account for how that rejection affects the overall process. Depending on the workflow model, a rejection within a single branch may either be recorded as an input to a later, gateway-based decision at the merge point (allowing the other branches to complete before the overall outcome is evaluated), or, in stricter models, trigger early termination of the entire process instance, canceling any branches still in progress. The choice between these behaviors is a design decision made per workflow scenario, based on whether partial completion of parallel branches has any value once one branch has resulted in rejection.

---

## 18. Assumptions

- All actors (Employee, Manager, Dean, Admin) are assumed to have valid, pre-provisioned identities within the system; identity and access management setup is assumed to exist outside this design.
- Each workflow scenario is assumed to be represented by a single, self-contained BPMN process definition, without cross-process calls to other deployed definitions.
- Process variables such as `approved` and `decision` are assumed to be supplied reliably by the task-completion interface at the time a decision is submitted.
- The PostgreSQL database is assumed to be dedicated to the workflow engine's schema and not shared with unrelated application data.
- Network connectivity between the Spring Boot application and the PostgreSQL database is assumed to be reliable during normal operation.

---

## 19. Constraints

- The design is limited to the BPMN 2.0 constructs supported by the Flowable engine; constructs outside this standard are not considered.
- The system is designed around synchronous, human-driven task completion and does not address automated service tasks or external system callbacks.
- Workflow definitions must be deployed prior to process instances being started from them; the design does not include dynamic, runtime generation of new BPMN models.
- The design assumes a single PostgreSQL instance as the persistence backend and does not address multi-database or distributed persistence scenarios.
- This document addresses design only; performance under actual production load has not been benchmarked as part of this design phase.

---

## 20. Future Enhancements

| Enhancement | Description |
|---|---|
| Dynamic workflow creation | Allow new BPMN process definitions to be created or modified at runtime through an administrative interface, rather than requiring redeployment. |
| Role-based access control | Introduce fine-grained access control so that task visibility and decision authority are governed by defined roles rather than direct user assignment. |
| Email notifications | Notify assignees automatically when a new task is created or when a request they submitted changes status. |
| Dashboard | Provide a visual dashboard summarizing active process instances, pending tasks, and historical approval statistics. |
| REST integration | Expand the REST API surface to support integration with external systems, such as HR or finance platforms, as sources of workflow requests. |
| File attachments | Allow supporting documents to be attached to a process instance or task, and retrieved by downstream approvers. |
| Analytics | Introduce reporting capabilities over historical data, such as average approval turnaround time per workflow stage. |
| Multi-level approvals | Extend the sequential approval pattern to support a configurable number of approval levels rather than a fixed chain. |

---

## 21. Conclusion

This document has presented the design of a workflow engine built on Flowable BPMN, integrated with a Spring Boot application layer and backed by a PostgreSQL database. The design centers on a clear separation of responsibilities: BPMN process definitions capture the structure of each approval workflow, the Flowable engine interprets and executes those definitions, the Spring Boot application exposes this functionality through REST APIs, and PostgreSQL persists both runtime and historical state.

By modeling approval processes using standardized BPMN constructs — user tasks, exclusive gateways for approve/reject branching, and parallel gateways for split and merge patterns — the system is able to represent both simple sequential approval chains and more complex workflows requiring independent, concurrent approvals. The use of process variables to drive decision-based routing keeps the workflow logic declarative and centered in the process model itself, rather than scattered throughout application code.

This architecture supports scalable workflow automation because new workflow definitions can be designed and deployed without altering the core application logic, and because the underlying engine is designed to manage a growing number of concurrent process instances. The result is a design that directly addresses the shortcomings of manual approval systems identified in this document — visibility, consistency, auditability, and scalability — while remaining extensible toward the future enhancements outlined in Section 20.

---

*End of Document*
