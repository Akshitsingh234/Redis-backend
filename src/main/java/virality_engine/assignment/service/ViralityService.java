package virality_engine.assignment.service;

import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ViralityService {

    private final StringRedisTemplate redisTemplate;

    public void incrementScore(Long postId, int points) {

        String key = "post:" + postId + ":virality_score";

        redisTemplate.opsForValue().increment(key, points);
    }

    public String getScore(Long postId) {

        String key = "post:" + postId + ":virality_score";

        return redisTemplate.opsForValue().get(key);
    }

    public Long incrementBotCount(Long postId) {

        String key = "post:" + postId + ":bot_count";

        return redisTemplate.opsForValue().increment(key);
    }

    public boolean isCooldownActive(
            Long botId,
            Long humanId) {

        String key = "cooldown:bot_" +
                botId +
                ":human_" +
                humanId;

        Boolean isSet = redisTemplate.opsForValue().setIfAbsent(
                key,
                "ACTIVE",
                10,
                TimeUnit.MINUTES);

        return !Boolean.TRUE.equals(isSet);
    }
}