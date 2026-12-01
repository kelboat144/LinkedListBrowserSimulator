# Linked List Browser Simulator (Web)

A web-deployable Java application demonstrating manually implemented data structures:

- **History:** doubly linked list (previous and next pointers)
- **Tabs:** circular doubly linked list
- **Bookmarks:** sorted singly linked list
- **Recently closed tabs:** linked stack (LIFO)

The frontend now displays pointer-style diagrams for all four structures. Entering a page records it in the simulator; it does **not** open an external website automatically. Use the **Open in Browser** button when you want to open the destination in a separate browser tab.

## Run locally

Install Java 17 and Maven, then run:

```bash
mvn package
java -jar target/linked-list-browser-1.0.jar
```

Open `http://localhost:8080`.

## Deploy

Deploy this repository to a Docker-compatible host such as Render using the included `Dockerfile`. The server reads the hosting platform's `PORT` environment variable.
