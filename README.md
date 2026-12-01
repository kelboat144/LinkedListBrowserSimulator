# Linked List Browser Simulator (Web)

A web-deployable Java application demonstrating custom data structures:
- Doubly linked page history
- Circular doubly linked tab manager
- Sorted singly linked bookmarks
- Linked stack of closed tabs

## Run locally
Install Java 17 and Maven. From this folder run:
```bash
mvn package
java -jar target/linked-list-browser-1.0.jar
```
Then open http://localhost:8080.

## Deployment
Deploy this repository to a Docker-compatible host (for example Render) using the Dockerfile. The service listens on PORT.
