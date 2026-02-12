# Kwertie Project – Tech Stack Branch

Deze branch bevat de eerste versie van de tech stack voor het project:
- Maven backend (Java + Javalin)
- SQL Server container met een voorgeïnstalleerde "Hello World" database
- Docker setup via `docker-compose.yml`

---

## **Aan de slag**

Als je direct wilt starten met deze branch, volg dan de volgende stappen:

```bash
# Clone de repository
git clone https://dev.azure.com/HU-HBO-ICT/2526-AD-SD-FEB-F2-06/_git/TypingGame

# Ga naar de projectmap
cd Kwertie

# Compileer het Maven-project
mvn compile

# Start de database container
docker-compose up -d