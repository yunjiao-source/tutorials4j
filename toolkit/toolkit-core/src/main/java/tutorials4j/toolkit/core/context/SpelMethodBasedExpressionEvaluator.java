package tutorials4j.toolkit.core.context;

import java.lang.reflect.Method;
import java.util.Map;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.context.EmbeddedValueResolverAware;
import org.springframework.context.expression.BeanFactoryResolver;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.BeanResolver;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.MapAccessor;
import org.springframework.util.Assert;
import org.springframework.util.ConcurrentReferenceHashMap;
import org.springframework.util.StringValueResolver;

/**
 * 基于 Spring SpEL 的方法表达式求值器。
 *
 * <p>以方法参数名为变量构建调用上下文，支持引用 Spring Bean、解析占位符并缓存已解析的表达式。
 *
 * @author YunJiao Yang
 */
public class SpelMethodBasedExpressionEvaluator
    implements MethodBasedExpressionEvaluator, EmbeddedValueResolverAware, BeanFactoryAware {
  private static final MapAccessor MAP_ACCESSOR = new MapAccessor();
  private final Map<String, Expression> expressionCache = new ConcurrentReferenceHashMap<>(16);
  private final ExpressionParser expressionParser = new SpelExpressionParser();
  private final ParameterNameDiscoverer parameterNameDiscoverer =
      new DefaultParameterNameDiscoverer();
  private BeanResolver beanResolver;

  private StringValueResolver embeddedValueResolver;

  /**
   * 设置 BeanFactory，用于在表达式中通过 Bean 名称引用 Bean。
   *
   * @param beanFactory Spring BeanFactory
   * @throws BeansException 设置 BeanFactory 失败时抛出
   */
  @Override
  public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
    beanResolver = new BeanFactoryResolver(beanFactory);
  }

  /**
   * 设置占位符解析器，用于在解析表达式前替换其中的占位符。
   *
   * @param resolver 字符串值解析器
   */
  @Override
  public void setEmbeddedValueResolver(StringValueResolver resolver) {
    this.embeddedValueResolver = resolver;
  }

  /**
   * 计算方法参数上下文中的表达式值。
   *
   * @param method 表达式关联的方法
   * @param arguments 方法参数值
   * @param expression 待计算的表达式
   * @param resultType 结果类型
   * @param variables 附加变量，可在表达式中通过变量名引用
   * @param <T> 结果类型
   * @return 表达式计算结果
   */
  @Override
  public <T> T getValue(
      Method method,
      Object[] arguments,
      String expression,
      Class<T> resultType,
      Map<String, Object> variables) {
    EvaluationContext context = createEvaluationContext(method, arguments);
    if (!variables.isEmpty()) {
      variables.forEach(context::setVariable);
    }
    Expression exp = parseExpression(expression, expressionParser);
    return exp.getValue(context, resultType);
  }

  /**
   * 创建方法调用上下文，注入参数名、Bean 解析器与 Map 属性访问器。
   *
   * @param method 目标方法
   * @param args 方法参数值
   * @return SpEL 求值上下文
   */
  protected EvaluationContext createEvaluationContext(Method method, Object[] args) {
    MethodBasedEvaluationContext context =
        new MethodBasedEvaluationContext(
            new MethodArgsHolder(args, method), method, args, parameterNameDiscoverer);
    context.setBeanResolver(beanResolver);
    context.addPropertyAccessor(MAP_ACCESSOR);
    return context;
  }

  /**
   * 解析表达式并缓存结果，解析前会先替换其中的占位符。
   *
   * @param expression 表达式字符串
   * @param parser 表达式解析器
   * @return 解析后的表达式
   * @throws IllegalArgumentException 当占位符解析结果为 null 时抛出
   */
  protected Expression parseExpression(String expression, ExpressionParser parser) {
    return expressionCache.computeIfAbsent(
        expression,
        exp -> {
          exp = embeddedValueResolver.resolveStringValue(exp);
          Assert.notNull(exp, "Expression must not be null");
          return parser.parseExpression(exp);
        });
  }

  /**
   * 方法参数持有者，作为 SpEL 求值上下文的根对象暴露参数与方法信息。
   *
   * @param args 方法参数值
   * @param methodName 目标方法
   */
  public record MethodArgsHolder(Object[] args, Object methodName) {}
}
