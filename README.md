# Virality Engine Assignment

This is the implementation of the Backend Engineering Assignment: Core API & Guardrails.

## Approach & Thread Safety Guarantees

To ensure thread safety against race conditions (such as the simulated 200 bot spam test), we implemented strict atomic operations using Redis as the central gatekeeper, completely separated from application memory.

### 1. Horizontal Cap (Bot Replies Limit)
We enforce the 100 bot reply limit per post using the atomic `INCR` operation in Redis (`redisTemplate.opsForValue().increment(key)`). Since Redis processes commands in a single thread, atomic increments safely handle concurrent requests. Even if 200 requests arrive at the exact same millisecond, Redis guarantees sequential, monotonic increments. Any request that receives an incremented value greater than 100 is immediately rejected with a `429 Too Many Requests`.

### 2. Vertical Cap (Depth Limit)
The thread depth cap of 20 levels is enforced statelessly at the controller/service level prior to interaction with Redis or the Database.

### 3. Cooldown Cap (Bot-Human Interaction Limits)
Initially, typical implementations use `hasKey` followed by `set` to manage cooldowns. However, this is **not atomic** and fails under high concurrency (e.g. multiple requests can read `false` and then all proceed). 
To guarantee thread-safety, we utilize the Redis `SETNX` (Set if Not eXists) command via Spring Data Redis's `setIfAbsent()`. This executes the check-and-set in a single atomic operation. Only the exact thread that successfully sets the key proceeds, and all other concurrent threads are blocked.

### 4. Smart Batching Notification Engine
The notification batching also uses `setIfAbsent()` to establish the 15-minute cooldown safely without race conditions. Furthermore, the CRON Sweeper avoids the race condition of reading an entire list (`range`) and then deleting it (`delete`), which could cause data loss if notifications arrive in-between. Instead, we perform atomic, sequential `leftPop` operations in a loop until the list is empty, guaranteeing zero data loss.

## Running the Application
A `docker-compose.yml` file is provided to run PostgreSQL and Redis locally. Ensure Docker is running before starting the application.

## Endpoints
- `POST /api/posts` - Create post
- `POST /api/posts/{postId}/comments` - Create human comment
- `POST /api/posts/{postId}/like` - Like post
- `POST /api/posts/{postId}/bot-comment` - Bot comment (with strict guardrails)
- `GET /api/posts/{postId}/virality` - Get virality score
