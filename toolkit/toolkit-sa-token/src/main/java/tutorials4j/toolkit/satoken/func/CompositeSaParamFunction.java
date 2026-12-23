package tutorials4j.toolkit.satoken.func;

import cn.dev33.satoken.fun.SaParamFunction;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

/**
 * 组合参数函数，按名称从已注册的命名参数函数中筛选，并按顺序依次执行。
 *
 * @author YunJiao Yang
 */
@Getter
@Slf4j
public class CompositeSaParamFunction implements SaParamFunction<Object> {
  private final List<NamedSaParamFunction> functions;

  /**
   * 创建组合参数函数。
   *
   * @param saParamFunctions 命名参数函数集合，不能为 null
   */
  public CompositeSaParamFunction(Collection<? extends NamedSaParamFunction> saParamFunctions) {
    Assert.notNull(saParamFunctions, "saParamFunctions must not be null");
    this.functions = new ArrayList<>(saParamFunctions);
  }

  /**
   * 按名称列表创建新的组合参数函数，仅包含名称匹配的已有参数函数。
   *
   * @param paramFunctionNames 需要启用的参数函数名称，不能为 null
   * @return 仅包含指定参数函数的新组合
   */
  public CompositeSaParamFunction newInstanceBy(List<String> paramFunctionNames) {
    Assert.notNull(paramFunctionNames, "authStrategyNames must not be null");

    var newFunctions = new ArrayList<NamedSaParamFunction>();
    paramFunctionNames.forEach(
        name -> {
          for (NamedSaParamFunction function : this.functions) {
            if (Objects.equals(function.getName(), name)) {
              newFunctions.add(function);
              break;
            }
          }
        });
    return new CompositeSaParamFunction(newFunctions);
  }

  /**
   * 依次执行组合内的参数函数。
   *
   * @param r 传递给各参数函数的对象
   */
  @Override
  public void run(Object r) {
    functions.forEach(
        e -> {
          if (log.isDebugEnabled()) {
            log.debug("执行参数函数：{}", e.getClass().getName());
          }
          e.run(r);
        });
  }
}
