# Docker Setup – Kwertie Database

Dit project maakt gebruik van Docker om de PostgreSQL database en de beheerinterface (pgAdmin) consistent te draaien.

## Vereisten

*   [Docker Desktop](https://www.docker.com) geïnstalleerd.
*   **Docker Compose** ingeschakeld.

## Start de Database & pgAdmin

Navigeer naar de `docker/kwertie-db` map en voer het volgende commando uit:

`docker compose up -d`

**Dit start de volgende services:**
*   **PostgreSQL**: Bereikbaar op poort `5432`
*   **pgAdmin**: Bereikbaar op poort `5050`

## Toegang tot pgAdmin

Open je browser en ga naar: [http://localhost:5050]

### Login Gegevens
*   **Email:** admin@admin.com
*   **Wachtwoord:** admin

### Server Verbinding (Nieuwe server toevoegen)
Rechterklik op 'servers' in de object explorer -> register -> server

Om verbinding te maken met de database binnen pgAdmin, gebruik je de volgende instellingen:
*   **Host:** kwertie-db
*   **Username:** admin
*   **Password:** admin
*   **Database:** kwertie_db

## Database Reset (Schone Rebuild)

Gebruik de volgende commando's als je de database volledig wilt resetten en alle data wilt wissen:

`docker compose down -v`
`docker compose up -d`

**Dit proces zal:**
1. Bestaande **volumes verwijderen**.
2. De database **opnieuw aanmaken**.
3. Het bestand `init.sql` **opnieuw uitvoeren**.
4. De tabellen **opnieuw vullen** (reseed).

## Database Initialisatie

Het bestand `init.sql` is de "single source of truth" voor de databaseopzet en bevat:
*   Tabeldefinities (Schema).
*   Seed data (Testgegevens).
*   Standaardbericht (helloworld).
*   Standaard woordenlijst.

> **Belangrijk:** Elke wijziging aan het schema of de initiële data moet worden toegevoegd aan `init.sql`.
