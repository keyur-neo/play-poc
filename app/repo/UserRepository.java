package repo;

import io.r2dbc.spi.ConnectionFactory;
import models.UserData;
import org.springframework.r2dbc.core.DatabaseClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.inject.Inject;

public class UserRepository {

    private final DatabaseClient databaseClient;

    @Inject
    public UserRepository(ConnectionFactory connectionFactory) {
        this.databaseClient = DatabaseClient.create(connectionFactory);
        databaseClient.sql("CREATE TABLE IF NOT EXISTS users (" +
                "id IDENTITY PRIMARY KEY, first_name VARCHAR(255)" +
                ",last_name VARCHAR(255)" +
                ",email VARCHAR(255) NOT NULL UNIQUE )").then().subscribe();
    }

    public Mono<UserData> save(UserData user) {
        return databaseClient.sql("INSERT INTO users (first_name, last_name, email) VALUES (:firstName, :lastName, :email)")
                .bind("firstName", user.getFirstName())
                .bind("lastName", user.getLastName())
                .bind("email", user.getEmail())
                .fetch().rowsUpdated()
                .flatMap(val -> databaseClient
                        .sql("SELECT id, firstName, last_name, email FROM users WHERE email = :email")
                        .bind("email", user.getEmail())
                        .map(row -> new UserData(
                                row.get("id", Integer.class),
                                row.get("first_name", String.class),
                                row.get("last_name", String.class),
                                row.get("email", String.class)
                        )).one());
    }

    public Mono<UserData> getUserById(int id) {
        return databaseClient.sql("SELECT id, first_name, last_name, email FROM users WHERE id = :id")
                .bind("id", id)
                .map(row -> new UserData(
                        row.get("id", Integer.class),
                        row.get("first_name", String.class),
                        row.get("last_name", String.class),
                        row.get("email", String.class)
                )).one();
    }

    public Flux<UserData> getAllUsers() {
        return databaseClient.sql("SELECT id, first_name, last_name, email FROM users")
                .map(row -> new UserData(
                        row.get("id", Integer.class),
                        row.get("first_name", String.class),
                        row.get("last_name", String.class),
                        row.get("email", String.class)
                )).all();

    }

    public Mono<Long> deleteUser(int id) {
        return databaseClient.sql("DELETE FROM users WHERE id: id").bind("id", id).fetch().rowsUpdated();

    }

}
