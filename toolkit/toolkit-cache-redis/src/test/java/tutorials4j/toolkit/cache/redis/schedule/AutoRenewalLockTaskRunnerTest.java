package tutorials4j.toolkit.cache.redis.schedule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tutorials4j.toolkit.cache.redis.lock.RedisLockServiceTestFixture;
import tutorials4j.toolkit.cache.redis.script.RedisScriptExecutor;
import tutorials4j.toolkit.core.constant.DefaultConsts;

/**
 * {@link AutoRenewalLockTaskRunner} 单元测试：自动续期锁下的任务执行与异常处理。
 *
 * @author YunJiao Yang
 */
class AutoRenewalLockTaskRunnerTest {
  private static final String LOCK_KEY = DefaultConsts.LOCKABLE_REDIS_KEY_PREFIX + "job:1";
  private static final long EXPIRE_MILLIS = 30_000L;

  private final RedisScriptExecutor scriptExecutor = mock(RedisScriptExecutor.class);

  @BeforeAll
  static void initScheduler() {
    RedisLockServiceTestFixture.initScheduler();
  }

  @BeforeEach
  void setUp() {
    RedisLockServiceTestFixture.useScriptExecutor(scriptExecutor);
  }

  @AfterEach
  void tearDown() {
    RedisLockServiceTestFixture.resetLocks();
  }

  /** 测试用自动续期锁任务执行器，记录执行参数并可按需抛出异常。 */
  static class TestRunner implements AutoRenewalLockTaskRunner {
    final List<Map<String, String>> executions = new ArrayList<>();
    boolean failing;

    @Override
    public String key(Map<String, String> params) {
      return "job:" + params.get("id");
    }

    @Override
    public void doRun(Map<String, String> params) {
      if (failing) {
        throw new IllegalStateException("boom");
      }
      executions.add(params);
    }
  }

  @Test
  @DisplayName("获取到锁时执行任务并释放锁")
  void shouldRunTaskUnderLock() {
    when(scriptExecutor.setIfAbsent(eq(LOCK_KEY), anyString(), eq(EXPIRE_MILLIS))).thenReturn(true);
    TestRunner runner = new TestRunner();

    runner.run(Map.of("id", "1"));

    assertThat(runner.executions).containsExactly(Map.of("id", "1"));
    verify(scriptExecutor).deleteIfSame(eq(LOCK_KEY), anyString());
  }

  @Test
  @DisplayName("未获取到锁时静默跳过任务")
  void shouldSkipTaskWhenLockNotAcquired() {
    when(scriptExecutor.setIfAbsent(eq(LOCK_KEY), anyString(), eq(EXPIRE_MILLIS)))
        .thenReturn(false);
    TestRunner runner = new TestRunner();

    assertThatCode(() -> runner.run(Map.of("id", "1"))).doesNotThrowAnyException();

    assertThat(runner.executions).isEmpty();
    verify(scriptExecutor, never()).deleteIfSame(anyString(), anyString());
  }

  @Test
  @DisplayName("任务异常被捕获记录，且锁仍被释放")
  void shouldSwallowTaskFailureAndReleaseLock() {
    when(scriptExecutor.setIfAbsent(eq(LOCK_KEY), anyString(), eq(EXPIRE_MILLIS))).thenReturn(true);
    TestRunner runner = new TestRunner();
    runner.failing = true;

    assertThatCode(() -> runner.run(Map.of("id", "1"))).doesNotThrowAnyException();

    assertThat(runner.executions).isEmpty();
    verify(scriptExecutor).deleteIfSame(eq(LOCK_KEY), anyString());
  }

  @Test
  @DisplayName("过期时间与等待时间均为 null（由自动续期策略接管）")
  void shouldNotDeclareExpireTimeAndWaitTime() {
    TestRunner runner = new TestRunner();

    assertThat(runner.expireTime()).isNull();
    assertThat(runner.waitTime()).isNull();
    assertThat(runner.prefix()).isEqualTo("");
    assertThat(runner.key(Map.of("id", "9"))).isEqualTo("job:9");
  }
}
