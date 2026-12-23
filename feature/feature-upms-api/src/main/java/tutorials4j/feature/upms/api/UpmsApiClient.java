package tutorials4j.feature.upms.api;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import tutorials4j.feature.upms.model.UserVO;

/**
 * UPMS 功能 HTTP 接口声明，供其他服务通过 Spring HTTP Interface 远程调用用户查询能力。
 *
 * @author Yun Jiao
 */
@HttpExchange
public interface UpmsApiClient {
  /**
   * 按用户主键查询用户。
   *
   * @param id 用户主键
   * @return 用户视图
   */
  @GetExchange("upms/users/{id}")
  UserVO getById(@PathVariable("id") String id);

  /**
   * 按用户名查询用户。
   *
   * @param username 用户名
   * @return 用户视图
   */
  @GetExchange("upms/users/by-username/{username}")
  UserVO getByUsername(@PathVariable("username") String username);
}
