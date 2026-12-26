package server.monitor.backend.services;

import org.springframework.stereotype.Service;
import server.monitor.backend.controllers.UserController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;

import java.util.List;


@Service
public class UserService {
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }
    public List<User> getAll() {
        return userRepository.findAll();
    }
    public UserController.Profile getProfile(String sub) {
        User user = userRepository.findByKeycloakId(sub)
                .orElseThrow(() -> new BusinessException(BusinessExceptionReason.USER_NOT_FOUND));
        return new UserController.Profile(user.getUsername(), user.getEmail(), user.getMoney_spend(), user.getNickname(), user.getCode() != null ? user.getCode() : "Already authorized");
    }
}