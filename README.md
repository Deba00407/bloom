# Username Bloom filter (single instance)

    docker compose up -d
    mvn spring-boot:run          # creates the table; stop it once started
    docker compose exec db psql -U bloom -d bloom -c \
      "INSERT INTO usernames SELECT 'user' || g FROM generate_series(1,10000000) g ON CONFLICT DO NOTHING"
    mvn spring-boot:run          # loads the filter

    curl localhost:8080/usernames/user42
    curl localhost:8080/usernames/someone_new
    curl -X POST localhost:8080/usernames/someone_new

Until loading finishes, checks go to the database.
Not handled: several instances (shared Redis filter or event sync), deletes, rebuilds, metrics, rate limits.
Names written straight to the database while the app runs are not added to the filter.
