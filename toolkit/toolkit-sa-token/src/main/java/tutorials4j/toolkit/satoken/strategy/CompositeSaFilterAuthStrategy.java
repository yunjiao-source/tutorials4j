package tutorials4j.toolkit.satoken.strategy;

import cn.dev33.satoken.filter.SaFilterAuthStrategy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

/**
 * 组合鉴权策略，按名称从已注册的命名策略中筛选，并按顺序依次执行。
 *
 * @author YunJiao Yang
 */
@Getter
@Slf4j
public class CompositeSaFilterAuthStrategy implements SaFilterAuthStrategy {
  private final List<NamedSaFilterAuthStrategy> strategies;

  /**
   * 创建组合鉴权策略。
   *
   * @param pointcutSaFilterAuthStrategies 命名鉴权策略集合，不能为 null
   */
  public CompositeSaFilterAuthStrategy(
      Collection<? extends NamedSaFilterAuthStrategy> pointcutSaFilterAuthStrategies) {
    Assert.notNull(
        pointcutSaFilterAuthStrategies, "pointcutSaFilterAuthStrategies must not be null");

    this.strategies = new ArrayList<>(pointcutSaFilterAuthStrategies);
  }

  /**
   * 按名称列表创建新的组合鉴权策略，仅包含名称匹配的已有策略。
   *
   * @param authStrategyNames 需要启用的策略名称，不能为 null
   * @return 仅包含指定策略的新组合
   */
  public CompositeSaFilterAuthStrategy newInstanceBy(List<String> authStrategyNames) {
    Assert.notNull(authStrategyNames, "authStrategyNames must not be null");

    var newStrategies = new ArrayList<NamedSaFilterAuthStrategy>();
    authStrategyNames.forEach(
        name -> {
          for (NamedSaFilterAuthStrategy strategy : this.strategies) {
            if (Objects.equals(strategy.getName(), name)) {
              newStrategies.add(strategy);
              break;
            }
          }
        });
    return new CompositeSaFilterAuthStrategy(newStrategies);
  }

  /**
   * 依次执行组合内的鉴权策略。
   *
   * @param o 传递给各策略的对象
   */
  @Override
  public void run(Object o) {
    strategies.forEach(
        e -> {
          if (log.isDebugEnabled()) {
            log.debug("执行SaFilterAuthStrategy：{}", e.getClass().getSimpleName());
          }
          e.run(o);
        });
  }
}
