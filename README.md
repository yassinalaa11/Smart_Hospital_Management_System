# Smart Hospital Management System

Balto is a desktop hospital management system built with JavaFX. It brings patient records, appointments, consultations, pharmacy, billing, and revenue reporting into one application. The project is implemented in Java and stores application data as JSON files in the local `data/` directory.

## Features

- Manage patients and their medical history.
- Schedule and manage doctor appointments.
- Check patients in, manage doctor queues, and record consultations.
- Create prescriptions and manage pharmacy inventory.
- Create invoices and record payments.
- Automatically create an invoice from the appointment service when a doctor completes a visit.
- View billing and revenue reports.
- Provide role-based access for administrators, doctors, receptionists, pharmacists, and accountants.

## Requirements

- JDK 21 or later
- Apache Maven

JavaFX dependencies are managed by Maven through `pom.xml`.

## Run the application

Clone the repository and open a terminal in the project directory. Start the desktop application with:

```bash
mvn clean javafx:run
```

On first launch, the application creates demo users and supporting data under `data/`. Keep the working directory at the repository root when launching, because the application reads and writes its JSON data relative to that directory.

## Demo login

The initial administrator login created by the data seeder is:

| Field | Value |
| --- | --- |
| Username | `yarahazem2001@yahoo.com` |
| Password | `20102001` |
| Role | Administrator |

This is a demo account defined in the source code. Change or remove demo credentials before using the application with real data.

## Project structure

```text
src/main/java/       Java application, controllers, and business logic
src/main/resources/  JavaFX FXML views and styles
data/                Local JSON data files
docs/uml/            UML diagrams in draw.io format
pom.xml              Maven dependencies and JavaFX run configuration
```

## UML diagrams

The UML and design diagrams are available under [`docs/uml`](docs/uml/). Open the `.drawio` files with [diagrams.net](https://app.diagrams.net/) to view or edit them.

## Data storage

Application records are stored locally as JSON files under `data/`. Back up this directory to preserve local demo data. Do not commit real patient or account data to a public repository.

## License

No license has been specified yet.
