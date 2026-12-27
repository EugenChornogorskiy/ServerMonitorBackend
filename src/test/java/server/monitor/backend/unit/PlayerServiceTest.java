package server.monitor.backend.unit;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.redis.core.StringRedisTemplate;
import server.monitor.backend.controllers.PlayerController;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.db.users.User;
import server.monitor.backend.db.users.UserRepository;
import server.monitor.backend.services.PlayerService;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;


public class PlayerServiceTest {

    private final UserRepository userRepository = Mockito.mock(UserRepository.class);
    private final PlayerService playerService = new PlayerService(userRepository,30,Mockito.mock(StringRedisTemplate.class), Mockito.mock(ObjectMapper.class));
    private final User user = new User(1L,null,0L,"Riven","player@email.com","1111");


    @Test
    void authorizeUnknownPlayer() {
        UUID id = UUID.randomUUID();
        when(userRepository.findByCode("1111")).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class, () ->
                playerService.authorizePlayer(new PlayerController.AuthorizePlayer(id, "1111","Riven"))
        );

        assertEquals("User not found", ex.getMessage());
    }
    @Test
    void authorizePlayer() {
        UUID id = UUID.randomUUID();
        when(userRepository.findByCode("1111")).thenReturn(Optional.of(user));
        playerService.authorizePlayer(new PlayerController.AuthorizePlayer(id,user.getCode(),"Riven"));
        assertEquals(id,user.getPlayerId());
    }
}