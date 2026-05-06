package virality_engine.assignment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class NotificationScheduler {

    private final StringRedisTemplate redisTemplate;

    @Scheduled(fixedRate = 300000)
    public void processPendingNotifications() {

        Set<String> keys = redisTemplate.keys("user:*:pending_notifs");

        if (keys == null || keys.isEmpty()) {
            return;
        }

        for (String key : keys) {

            List<String> notifications = new java.util.ArrayList<>();
            while (true) {
                String notif = redisTemplate.opsForList().leftPop(key);
                if (notif == null) break;
                notifications.add(notif);
            }

            if (notifications.isEmpty()) {
                continue;
            }

            String firstNotification = notifications.get(0);
            String botName = firstNotification;
            if (firstNotification.contains(" replied")) {
                botName = firstNotification.split(" replied")[0];
            }

            int others = notifications.size();

            System.out.println(
                    "Summarized Push Notification: "
                            + botName
                            + " and "
                            + others
                            + " others interacted with your posts.");
        }
    }
}