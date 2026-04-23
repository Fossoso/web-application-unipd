# WISE App (Movie Rent)

## Standard Prerequisites

* **Docker**
* **Docker Compose**

## Other Prerequisites (Dev Mode)

* **Java JDK 21 (Eclipse Temurin is recommended)**
* **Apache Maven 3.9+**

## Getting Started

### 1. Environment Configuration

Create an `.env` file in the root folder and, starting from the `env.example` template, customizes these variables:

- **PG_DB:** PostgreSQL database name
- **PG_PORT:** Host port mapping to the database container port
- **PG_USER:** PostgreSQL user 
- **PG_PASSWORD:** PostgreSQL password
- **TZ:** System time zone
- **PGTZ:** Time zone for PostgreSQL
- **APP_PORT:** Host port mapping to the Tomcat container port
- **APP_ARTIFACT_ID / APP_VERSION:** used by `docker-compose.dev.yml` to get your locally generated `.war` file (see `pom.xml`)
- **JWT_SECRET:** Secret key for JWT generation (at least 32 characters recommended)
- **MAIL_USER:** SMTP username (email address)
- **MAIL_PASS:** SMTP password or App Password
- **MAIL_HOST:** SMTP server hostname (e.g., `smtp.gmail.com`)
- **MAIL_PORT:** SMTP server port (e.g., `587`)

### 2. Running the Application

Depending on your needs, you can choose between two modes.

### Option A: Full Automated Build

Ideal if you want to run the application without installing anything (Java/Maven are not required). This mode uses a multi-stage `Dockerfile`: it compiles the source code inside a temporary container and then moves the result to a container running Tomcat.

From the root folder, choose the command that fits your needs:

- **Standard Run (Recommended):**

  ```bash
  docker compose up -d --build
  ```

- **Quick Restart:** 

  ```bash
  docker compose up -d
  ```

- **Fresh Start (Troubleshooting):**
  
  ```bash
  docker compose build --no-cache
  ```

### Option B: Local Development

Ideal for rapid and dynamic development. In this mode, you explicitly compile the .war file and mount it on the container running Tomcat. Requires a local installation of Maven and JDK.

  ```bash
  - mvn clean package
  - docker compose -f docker-compose.dev.yml up -d
  ```

### 3. Accessing the application

Once the application is up and running, you can access it at `http://localhost:8080`.

### 4. Troubleshooting

Use these commands to resolve common issues.

### Email Issues (TLS)

Sometimes antiviruses or firewalls try to block TLS when sending emails. If you encounter problems with email delivery, try disabling them temporarily to verify if they are causing the issue.

### Stop the Application

To stop and remove containers, launch:

  ```bash
  docker compose down
  ```

### Full reset

If you modify the `schema.sql` file and want to re-initialize the database from scratch, you must remove the persistent volumes (this will delete the data stored in the database!).

  ```bash
  docker compose down -v
  ```
