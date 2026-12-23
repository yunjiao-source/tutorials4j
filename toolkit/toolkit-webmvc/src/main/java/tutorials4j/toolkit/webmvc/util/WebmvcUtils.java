package tutorials4j.toolkit.webmvc.util;

import static tutorials4j.toolkit.core.constant.DefaultConsts.HTTP_HEADER_IP_LIST;

import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Spring MVC 请求工具类，提供当前请求、客户端真实 IP 解析以及私有或保留地址判断等静态方法。
 *
 * @author YunJiao Yang
 */
public interface WebmvcUtils {
  /**
   * 获取当前请求的 Servlet 请求属性。
   *
   * @return Servlet 请求属性，不存在或类型不符时返回 null
   */
  static ServletRequestAttributes getRequestAttributes() {
    try {
      RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
      return (ServletRequestAttributes) attributes;
    } catch (Exception e) {
      return null;
    }
  }

  /**
   * 获取当前请求的 HttpServletRequest。
   *
   * @return 当前请求，不存在时返回 null
   */
  static HttpServletRequest getRequest() {
    try {
      return getRequestAttributes().getRequest();
    } catch (Exception e) {
      return null;
    }
  }

  /**
   * 获取客户端真实 IP，优先从代理请求头读取，取不到时回退到直连地址。
   *
   * @param request HTTP 请求
   * @return 客户端 IP
   */
  static String getClientIp(HttpServletRequest request) {
    for (String header : HTTP_HEADER_IP_LIST) {
      String ip = request.getHeader(header);
      if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
        // 多级代理时，第一个是真实客户端 IP
        if (ip.contains(",")) {
          ip = ip.split(",")[0].trim();
        }
        return ip;
      }
    }
    // 如果以上 header 都没有，则回退到直接连接的 IP
    return request.getRemoteAddr();
  }

  /**
   * 判断 IP 是否为私有或保留地址（站点本地、回环、链路本地、通配或组播地址）。
   *
   * @param ip IP 地址
   * @return 属于私有或保留地址时返回 true，地址无法解析时返回 false
   */
  static boolean isPrivateOrReserved(String ip) {
    try {
      InetAddress addr = InetAddress.getByName(ip);
      return addr.isSiteLocalAddress() // 私有地址
          || addr.isLoopbackAddress() // 回环地址
          || addr.isLinkLocalAddress() // 链路本地地址
          || addr.isAnyLocalAddress() // 通配地址
          || addr.isMulticastAddress(); // 组播地址
    } catch (UnknownHostException e) {
      return false;
    }
  }
}
