package uz.java.tenzorsoft.subscribe_master.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import uz.java.tenzorsoft.subscribe_master.util.SessionUser;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class CacheManagerService {

    private final RedisTemplate<String, Object> redisTemplate;


    public Object get(String key, String cachePrefix) {
        return redisTemplate.opsForValue().get(generateKey(key, cachePrefix));
    }

    public void put(Object key, String cachePrefix, Object data) {
        redisTemplate.opsForValue().set(generateKey(cachePrefix, key), data);
    }

    private String generateKey(String cachePrefix, Object key) {
        Long id = SessionUser.getCurrentUser().getUserId();
        return String.format("%s/%s/%s", cachePrefix, id, key);
    }

    public void deleteAll(String cachePrefix) {
        Long id = SessionUser.getCurrentUser().getUserId();
        Set<String> allKeys = redisTemplate.keys(cachePrefix + "/" + id + "*");
        if (!allKeys.isEmpty()) {
            redisTemplate.delete(allKeys);
        }
    }

    public void deleteOne(String cachePrefix, Object key) {
        Long id = SessionUser.getCurrentUser().getUserId();
        Set<String> allKeys = redisTemplate.keys(cachePrefix + "/" + id + "/" + key);
        if (!allKeys.isEmpty()) {
            redisTemplate.delete(allKeys);
        }
    }

//    public void deleteMultiple(List<String> cachePrefixes) {
//        User user = UserSession.getCurrentUser().getUser();
//        Set<String> set = user.getRoles().stream().map(Role::getCode).collect(Collectors.toSet());
//        Set<String> allKeys = redisTemplate.keys("*");
//        for (String cachePrefix : cachePrefixes) {
//            if (set.containsAll(List.of("ROLE_SUPERADMIN", "ROLE_REKTOR"))) {
//                if (!allKeys.isEmpty()) {
//                    redisTemplate.delete(allKeys.stream()
//                            .filter(deletedKey -> deletedKey.startsWith(cachePrefix))
//                            .collect(Collectors.toSet()));
//                }
//            } else {
//                if (!allKeys.isEmpty()) {
//                    redisTemplate.delete(allKeys.stream()
//                            .filter(deletedKey -> deletedKey.startsWith(cachePrefix)
//                                    && deletedKey.endsWith(user.getId().toString()))
//                            .collect(Collectors.toSet()));
//                }
//            }
//        }
//    }
}
