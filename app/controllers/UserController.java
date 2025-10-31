package controllers;

import com.fasterxml.jackson.databind.JsonNode;
import models.UserData;
import play.libs.Json;
import play.mvc.*;
import reactor.core.publisher.Mono;
import repo.UserRepository;

import javax.inject.Inject;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/**
 * This controller contains an action to handle HTTP requests
 * to the application's home page.
 */
public class UserController extends Controller {

    private final UserRepository userRepository;

    @Inject
    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * An action that renders an HTML page with a welcome message.
     * The configuration in the <code>routes</code> file means that
     * this method will be called when the application receives a
     * <code>GET</code> request with a path of <code>/</code>.
     */
    public Result index() {
        return ok(views.html.index.render());
    }

    public CompletionStage<Result> createUser(Http.Request request) {
        JsonNode requestJson = request.body().asJson();
        if(requestJson == null) {
            return CompletableFuture.completedFuture(badRequest("Expecting Json data"));
        }
        UserData user = Json.fromJson(requestJson, UserData.class);
        return userRepository.save(user)
                .map(savedUser -> created(Json.toJson(savedUser)))
                .toFuture();
    }

    public CompletionStage<Result> getUsers() {
        return userRepository.getAllUsers()
                .collectList()
                .map(userData -> ok(Json.toJson(userData))).toFuture();
    }

    public CompletionStage<Result> getUserById(Integer id) {
        return userRepository.getUserById(id)
                .map(userData -> ok(Json.toJson(userData)))
                .switchIfEmpty(Mono.just(notFound(Json.newObject().put("error", "User not found") )))
                .toFuture();
    }

    public CompletionStage<Result> deleteUserById(Integer id) {
        return userRepository.deleteUser(id)
                .map(row -> row > 0 ? ok("User Deleted Successfully") :
                        notFound(Json.newObject().put("error", "User not found"))).toFuture();
    }

    public CompletionStage<Result> updateUser(Integer id, Http.Request request) {
        JsonNode json = request.body().asJson();
        UserData user = Json.fromJson(json, UserData.class);
        return userRepository.getUserById(id)
                .flatMap(savedUser -> userRepository.save(updateUserData(savedUser, user)))
                .map(savedUser -> ok(Json.toJson(savedUser)))
                .switchIfEmpty(Mono.just(notFound(Json.newObject().put("error", "User Not Found"))))
                .toFuture();
    }

    private static UserData updateUserData(UserData existingUserData, UserData userData) {
        existingUserData.setFirstName(userData.getFirstName() != null ? userData.getFirstName() : existingUserData.getFirstName());
        existingUserData.setLastName(userData.getLastName() != null ? userData.getLastName() : existingUserData.getLastName());
        existingUserData.setEmail(userData.getEmail() != null ? userData.getEmail() : existingUserData.getEmail());
        return userData;
    }


}
