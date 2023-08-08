Thank you for the very nice discussion during our initial coffee chat. We are excited to continue the interview process with you.

This is the design and coding challenge step we discussed.

Imagine the following **scenario**: we have 1000 API clients registered to our system, and at the full hour all of them send a Rest request to execute one job. For simplicity, executing a job means inserting a text log entry in the PostgreSQL database every 100ms for 10 seconds.

Please implement a distributed system that handles the job execution bursts.

More **guidelines and requirements**:
- Jobs are submitted individually to the orchestrator microservice as HTTP Rest requests
- Jobs have 2 states: `RUNNING` and `DONE`
- Jobs must be accepted by the orchestrator microservice, but executed by the worker microservice, which runs as a separate JVM process
- The system executes bursts of messages in such a way that downstream services and databases are protected from the load
- A job execution survives worker restarts and maintenance windows of 1 minute
- When the job is done, the worker microservice notifies the orchestrator microservice
- Offer a Rest API in the orchestrator to get the status of the job

We are mindful of your time, so to make sure you won’t spend hours with setting things up and writing boilerplate code, you will find in the attachment an archive containing:

- A Docker Compose file with pre-configured containers and their network
  - PostgreSQL (with the DBs created)
  - RabbitMQ
- A repository with 2 Maven modules (orchestrator and worker)
- The Spring Boot project skeleton for both modules
- JPA entities for Job and Log, the Hibernate DDL migration strategy set to “update”, and the data source preconfigured to connect to the PostgreSQL instance from the provided Docker Compose

Here’s the big picture of the systems involved:

![Components](components.png)

In your solution, we will be evaluating, among other aspects:
- General Java and Spring coding skills
- Adherence to Rest principles
- Architecting and coding distributed systems, queuing, and asynchronous processing
- Resiliency patterns
- State management in Postgres using Spring Data

Good luck, and we’re very much looking forward to reviewing your solution soon.
