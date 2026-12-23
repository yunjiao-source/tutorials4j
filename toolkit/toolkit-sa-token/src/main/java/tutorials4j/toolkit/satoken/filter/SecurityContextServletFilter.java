package tutorials4j.toolkit.satoken.filter;

import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.router.SaRouterStaff;
import cn.dev33.satoken.util.SaTokenConsts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.core.model.UserModel;
import tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils;
import tutorials4j.toolkit.webmvc.util.HeaderUtils;

/**
 * 安全上下文过滤器：对命中拦截范围的请求，从请求头读取登录 ID 并从 Sa-Token 会话还原 Spring Security 上下文，请求处理结束后清理该上下文。
 *
 * @author YunJiao Yang
 */
@Order(SaTokenConsts.ASSEMBLY_ORDER + 1)
public class SecurityContextServletFilter extends OncePerRequestFilter {
  /** 拦截路由 */
  private List<String> includeList = new ArrayList<>();

  /** 放行路由 */
  private List<String> excludeList = new ArrayList<>();

  /**
   * 追加需要拦截的路径。
   *
   * @param paths 需拦截的路径
   * @return 当前过滤器实例
   */
  public SecurityContextServletFilter addInclude(String... paths) {
    includeList.addAll(Arrays.asList(paths));
    return this;
  }

  /**
   * 追加需要放行的路径。
   *
   * @param paths 需放行的路径
   * @return 当前过滤器实例
   */
  public SecurityContextServletFilter addExclude(String... paths) {
    excludeList.addAll(Arrays.asList(paths));
    return this;
  }

  /**
   * 设置需要拦截的路径列表。
   *
   * @param pathList 路径列表
   * @return 当前过滤器实例
   */
  public SecurityContextServletFilter setIncludeList(List<String> pathList) {
    includeList = pathList;
    return this;
  }

  /**
   * 设置需要放行的路径列表。
   *
   * @param pathList 路径列表
   * @return 当前过滤器实例
   */
  public SecurityContextServletFilter setExcludeList(List<String> pathList) {
    excludeList = pathList;
    return this;
  }

  /**
   * 在命中拦截范围的请求中设置 Spring Security 上下文，并保证请求结束后清理上下文。
   *
   * @param request 当前 HTTP 请求
   * @param response 当前 HTTP 响应
   * @param filterChain 过滤器链
   * @throws ServletException 过滤器链处理发生 Servlet 异常时抛出
   * @throws IOException 过滤器链处理发生 I/O 异常时抛出
   */
  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    boolean isContextSet = false;
    try {
      SaRouterStaff saRouterStaff = SaRouter.match(includeList).notMatch(excludeList);
      if (saRouterStaff.isHit) {
        // 从请求头中获取登录id
        String loginId = HeaderUtils.getHeader(request, DefaultConsts.HTTP_HEADER_LOGIN_ID);
        if (StringUtils.isNotBlank(loginId)) {
          isContextSet = setContext(loginId);
        }
      }
      filterChain.doFilter(request, response);
    } finally {
      if (isContextSet) {
        SecurityContextHolder.clearContext();
      }
    }
  }

  private boolean setContext(String loginId) {
    UserModel userModel = SaTokenToolkitUtils.getUserFromSession(loginId);
    if (userModel != null) {

      List<GrantedAuthority> grantedAuthorities =
          SaTokenToolkitUtils.getGrantedAuthorityList(loginId);

      SecurityContext context = SecurityContextHolder.createEmptyContext();
      context.setAuthentication(
          new UsernamePasswordAuthenticationToken(
              userModel.getUsername(), userModel.getPassword(), grantedAuthorities));
      SecurityContextHolder.setContext(context);
      return true;
    }

    return false;
  }
}
