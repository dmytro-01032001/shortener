# Start the app
Create `.env` file and put in there:
```
DB_USERNAME=username
DB_PASSWORD=password
DB_NAME=dbname
JWT_SECRET_KEY=32_symbols_long_secret_key
```
and then execute
`docker compose up --build`

To run locally:
`SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/<db_name> SPRING_DATASOURCE_USERNAME=<user> SPRING_DATASOURCE_PASSWORD=<password> JWT_SECRET_KEY=<sercet_key> ./gradlew bootRun`

# Docs with UI by Swagger
`http://localhost:8080/swagger-ui.html`

# Docs in JSON
`http://localhost:8080/v1/api-docs`

# Run tests
`./gradlew test`

# CI
Create a pull request and github will run test automatically.
