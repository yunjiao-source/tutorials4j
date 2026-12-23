package tutorials4j.toolkit.cache.redis.script;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;

/**
 * Redis Lua 脚本类型枚举，维护脚本类型与类路径脚本文件的映射。
 *
 * @author YunJiao Yang
 */
public enum ScriptType {
  /** 键不存在时设置值并指定过期时间。 */
  SET_IF_ABSENT("lua/set_if_absent.lua"),

  /** 值匹配时设置新值。 */
  CHECK_AND_SET("lua/check_and_set.lua"),

  /** 值相同时删除键。 */
  DELETE_IF_SAME("lua/delete_if_same.lua"),

  /** 自增并设置过期时间。 */
  INCR_AND_EXPIRE("lua/incr_and_expire.lua"),

  /** 校验值并重置过期时间。 */
  CHECK_AND_RESET_EXPIRE("lua/check_and_reset_expire.lua");

  private final String path;

  /**
   * 创建脚本类型。
   *
   * @param path 脚本在类路径下的位置
   */
  ScriptType(String path) {
    this.path = path;
  }

  /**
   * 获取返回值为 {@code Long} 的 Redis 脚本。
   *
   * @return 返回值类型为 {@code Long} 的 Redis 脚本
   */
  public RedisScript<Long> getScriptWithLong() {
    return getScript(Long.class);
  }

  private <T> RedisScript<T> getScript(Class<T> clazz) {
    Resource resource = new ClassPathResource(path);
    DefaultRedisScript<T> script = new DefaultRedisScript<>();
    script.setLocation(resource);
    script.setResultType(clazz);
    return script;
  }
}
