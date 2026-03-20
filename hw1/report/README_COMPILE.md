# WISE DOCS

## Prerequisites

* **Docker**
* **Docker Compose**
* **Make** (optional)

---

## Instructions

You have two ways to compile: using Make or directed commands.

### Quick Commands (Makefile)

| Command | Description |
| :--- | :--- |
| `make compile` | Compile the document and generate the PDF |
| `make watch` | Automatically recompile the document and generate the PDF when saving a file |
| `make clean` | Remove auxiliary files |

--- 

### Complete Commands (Docker Compose)

* **Single compilation:** 

  ```bash
  docker compose run --rm compile
  ```

* **Continuous compilation:** 

  ```bash
  docker compose --profile dev up watch
  ```

* **Clean up:** 

  ```bash
  docker compose --profile tools run --rm clean
  ```
