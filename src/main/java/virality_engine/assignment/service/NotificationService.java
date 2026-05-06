package virality_engine.assignment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final StringRedisTemplate redisTemplate;

    public void handleBotNotification(
            Long humanId,
            String message) {

        String cooldownKey = "user:" + humanId + ":notif_cooldown";

        Boolean isSet = redisTemplate.opsForValue().setIfAbsent(
                cooldownKey,
                "ACTIVE",
                15,
                TimeUnit.MINUTES);

        if (Boolean.TRUE.equals(isSet)) {

            System.out.println(
                    "Push Notification Sent to User: "
                            + message);

        } else {

            redisTemplate.opsForList().rightPush(
                    "user:" + humanId + ":pending_notifs",
                    message);
        }
    }
}