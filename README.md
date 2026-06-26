# WISE – Movie Rental Web Application

This repository contains a full-stack movie rental web application inspired by platform architectures like Letterboxd, designed and implemented as a university project. The system features role-based access control, a relational movie catalog, and an isolated local environment managed via containerization.

---

## Project Interface Preview

Below are key interfaces demonstrating the frontend presentation layer and user experience layout:

#### Welcome page and Registration
![Welcome page](./hw2/slides/Screenshots/MainPage.png)
![Register](./hw2/slides/Screenshots/Register.png)

#### Catalog and Movie Details
![Catalog](./hw2/slides/Screenshots/Catalog.png)
![Movie Details](./hw2/slides/Screenshots/MovieDetails.png)

#### Admin/Staff Management Example
![Management Console](./hw2/slides/Screenshots/MovieManagement.png)

---

## Repository Structure

The project was built incrementally across two main homeworks:

*   **`hw1/`**: Focuses on the initial backend core architecture, logical database design, and technical project documentation.
*   **`hw2/`**: Contains the complete, final version of the application. This folder includes the frontend user interface, the fully integrated backend, deployment slides, and the configurations required to run the application locally.

*Note: Specific technical guidelines, architectural details, installation prerequisites, and environment variable configurations are decoupled from this root file and can be found directly within the respective `hw1/` and `hw2/` subdirectories*

---

## Core Technical Features

*   **Architecture**: Developed using the Model-View-Controller (MVC) pattern utilizing Java Servlets and JSP.
*   **Database Management**: Backed by PostgreSQL 17 with healthcheck-based container initialization and data persistence.
*   **Security & Access Control**: Implements JWT-based authentication for discrete user roles: Regular Users, Staff, and Administrators.
*   **Business Logic**: Supports dynamic multi-category filtering, a simulated payment process, rental extension logic, and automated transactional email delivery via SMTP.
*   **DevOps**: Fully containerized environment using multi-stage Docker builds and Docker Compose for zero-dependency local deployment<.

---

## Project Context and Team

This web application was designed and developed by the **Web Interface & Servlet Engineers** (WISE) team:

*   Riccardo Cavalli - riccardo.cavalli@studenti.unipd.it
*   Gianmarco Fossato - gianmarco.fossato@studenti.unipd.it
*   Filippo Tiberio - filippo.tiberio@studenti.unipd.it
*   Riccardo Zanatta - riccardo.zanatta@studenti.unipd.it
*   Angelica Zonta - angelica.zonta@studenti.unipd.it