package tutorials4j.toolkit.cache.redis.script;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.util.Assert;
import tutorials4j.toolkit.cache.redis.component.RedisTemplateDecorator;

/**
 * Redis 脚本执行器，封装常用 Lua 脚本的执行并缓存脚本实例。
 *
 * @author YunJiao Yang
 */
@RequiredArgsConstructor
public class RedisScriptExecutor {
  private final RedisTemplateDecorator redisTemplateDecorator;

  /** 缓存脚本类型与对应 RedisScript 实例的映射，提高执行效率。 */
  private final ConcurrentMap<ScriptType, RedisScript<Long>> scripts = new ConcurrentHashMap<>();

  /**
   * 当键的当前值等于期望值时将其设置为新值。
   *
   * @param key 键
   * @param expectedValue 期望的当前值
   * @param newValue 新值
   * @return 设置成功时返回 {@code true}
   * @throws IllegalArgumentException 当 key 为 {@code null} 时
   */
  public boolean checkAndSet(String key, String expectedValue, String newValue) {
    String newKey = wrapKey(key);
    RedisScript<Long> script =
        scripts.computeIfAbsent(ScriptType.CHECK_AND_SET, ScriptType::getScriptWithLong);

    Long result =
        redisTemplateDecorator
            .getStringRedisTemplate()
            .execute(script, List.of(newKey), expectedValue, newValue);
    return result != null && result >= 1;
  }

  /**
   * 当键的值等于给定值时删除该键。
   *
   * @param key 键
   * @param value 待比较的值
   * @return 删除成功时返回 {@code true}
   * @throws IllegalArgumentException 当 key 为 {@code null} 时
   */
  public boolean deleteIfSame(String key, String value) {
    String newKey = wrapKey(key);
    RedisScript<Long> script =
        scripts.computeIfAbsent(ScriptType.DELETE_IF_SAME, ScriptType::getScriptWithLong);

    Long result =
        redisTemplateDecorator.getStringRedisTemplate().execute(script, List.of(newKey), value);
    return result != null && result >= 1;
  }

  /**
   * 键不存在时设置值并指定过期时间。
   *
   * @param key 键
   * @param value 值
   * @param expireMills 过期时间（毫秒）
   * @return 设置成功时返回 {@code true}
   * @throws IllegalArgumentException 当 key 为 {@code null} 时
   */
  public boolean setIfAbsent(String key, String value, long expireMills) {
    String newKey = wrapKey(key);
    RedisScript<Long> script =
        scripts.computeIfAbsent(ScriptType.SET_IF_ABSENT, ScriptType::getScriptWithLong);

    Long result =
        redisTemplateDecorator
            .getStringRedisTemplate()
            .execute(script, List.of(newKey), value, String.valueOf(expireMills));
    return result != null && result >= 1;
  }

  /**
   * 校验键的值并重置其过期时间。
   *
   * @param key 键
   * @param value 待比较的值
   * @param expireMills 过期时间（毫秒）
   * @return 重置成功时返回 {@code true}
   * @throws IllegalArgumentException 当 key 为 {@code null} 时
   */
  public boolean checkAndResetExpire(String key, String value, long expireMills) {
    String newKey = wrapKey(key);
    RedisScript<Long> script =
        scripts.computeIfAbsent(ScriptType.CHECK_AND_RESET_EXPIRE, ScriptType::getScriptWithLong);

    Long result =
        redisTemplateDecorator
            .getStringRedisTemplate()
            .execute(script, List.of(newKey), value, String.valueOf(expireMills));
    return result != null && result >= 1;
  }

  /**
   * 对键进行自增并设置过期时间。
   *
   * @param key 键
   * @param expireMills 过期时间（毫秒）
   * @return 自增后的值，执行失败时返回 0
   * @throws IllegalArgumentException 当 key 为 {@code null} 时
   */
  public long incrAndExpire(String key, long expireMills) {
    String newKey = wrapKey(key);
    RedisScript<Long> script =
        scripts.computeIfAbsent(ScriptType.INCR_AND_EXPIRE, ScriptType::getScriptWithLong);

    Long result =
        redisTemplateDecorator
            .getStringRedisTemplate()
            .execute(script, List.of(newKey), String.valueOf(expireMills));
    return result == null ? 0 : result;
  }

  private String wrapKey(String key) {
    Assert.notNull(key, "key must not be null");
    return key;
  }
}
