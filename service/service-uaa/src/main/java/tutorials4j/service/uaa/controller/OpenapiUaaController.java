package tutorials4j.service.uaa.controller;

import cn.dev33.satoken.oauth2.processor.SaOAuth2ServerProcessor;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.feature.core.event.local.AuthEvent;
import tutorials4j.feature.core.model.AuthStatus;
import tutorials4j.service.uaa.component.LoginEventCreatorComponent;
import tutorials4j.toolkit.core.model.UserModel;
import tutorials4j.toolkit.core.util.SpringUtils;
import tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils;

/**
 * UAA OAuth2 开放接口控制器，提供授权、令牌签发与刷新、令牌撤销、客户端令牌、登录确认及注销接口。
 *
 * <p>除注销接口外，各接口直接委托 Sa-Token 的 OAuth2 Server 处理器完成协议流程，请求参数由 Sa-Token 从查询字符串或
 * application/x-www-form-urlencoded 表单中读取；异常响应由全局异常处理统一转换为 ProblemDetail。
 *
 * @author YunJiao Yang
 */
@Tag(name = "UAA-OAuth2", description = "UAA 提供的 OAuth2/OIDC 开放接口：授权、令牌获取与刷新、令牌撤销、客户端令牌、登录确认和注销。")
@RestController
@RequestMapping("openapi")
@RequiredArgsConstructor
public class OpenapiUaaController {
  private final LoginEventCreatorComponent loginEventCreatorComponent;

  @PostMapping("token")
  @Operation(
      summary = "获取 OAuth2 访问令牌",
      description =
          "处理 OAuth2 令牌请求，根据 grant_type 选择授权码、密码等授权模式签发访问令牌。"
              + "密码模式会校验账号状态、账号与密码有效期、登录失败次数和密码，并发布登录事件。"
              + "成功返回 SaResult，data 包含 token_type、access_token、refresh_token、expires_in、"
              + "refresh_expires_in、client_id、scope 等字段，并按 scope 附加扩展数据（例如 profile scope 返回 profile 用户资料）。"
              + "参数可通过查询字符串或 application/x-www-form-urlencoded 表单提交。")
  @Parameters({
    @Parameter(
        name = "grant_type",
        in = ParameterIn.QUERY,
        description = "授权类型，常用值为 authorization_code（授权码模式）和 password（密码模式）",
        required = true,
        example = "password"),
    @Parameter(
        name = "client_id",
        in = ParameterIn.QUERY,
        description = "客户端标识；也可使用 HTTP Basic Authorization 传递 client_id:client_secret",
        required = true,
        example = "1001"),
    @Parameter(
        name = "client_secret",
        in = ParameterIn.QUERY,
        description = "客户端密钥；也可使用 HTTP Basic Authorization 传递 client_id:client_secret",
        required = true,
        example = "aaaa-bbbb-cccc-dddd-eeee"),
    @Parameter(
        name = "code",
        in = ParameterIn.QUERY,
        description = "授权码模式的授权码，由授权接口生成",
        required = false,
        example = "code-123456"),
    @Parameter(
        name = "redirect_uri",
        in = ParameterIn.QUERY,
        description = "授权码模式使用的回调地址，必须与授权请求中的 redirect_uri 一致",
        required = false,
        example = "https://client.example.com/callback"),
    @Parameter(
        name = "username",
        in = ParameterIn.QUERY,
        description = "密码模式的用户名",
        required = false,
        example = "admin"),
    @Parameter(
        name = "password",
        in = ParameterIn.QUERY,
        description = "密码模式的明文密码",
        required = false,
        example = "123456"),
    @Parameter(
        name = "scope",
        in = ParameterIn.QUERY,
        description = "申请的授权范围，多个范围使用逗号分隔，例如 profile,email",
        required = false,
        example = "profile,email"),
    @Parameter(
        name = "remember-me",
        in = ParameterIn.QUERY,
        description = "“记住我”标记，密码模式下可通过查询参数或同名请求头传递",
        required = false,
        example = "true")
  })
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description =
            "令牌签发成功。SaResult.data 包含 token_type、access_token、refresh_token、expires_in、"
                + "refresh_expires_in、client_id、scope，以及按 scope 附加的扩展数据。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = SaResult.class))),
    @ApiResponse(
        responseCode = "422",
        description =
            "令牌请求校验失败：grant_type 不支持、授权码无效、客户端或密钥无效、账号不存在、账号非活动、" + "账号或密码已过期、密码错误、登录失败次数过多等。")
  })
  public Object token() {
    return SaOAuth2ServerProcessor.instance.token();
  }

  @GetMapping("authorize")
  @Operation(
      summary = "OAuth2 授权入口",
      description =
          "处理 OAuth2 授权请求。当前用户未登录时返回登录页 HTML；需要用户确认授权且客户端未开启自动确认时返回"
              + "授权确认页 HTML；用户已登录且无需确认或已确认时，按 response_type 生成授权码（code）或访问令牌"
              + "（token），并通过服务端重定向跳转至 redirect_uri。response_type、client_id、redirect_uri 为必填参数，"
              + "scope 为申请的授权范围，state 与 nonce 会原样回传。")
  @Parameters({
    @Parameter(
        name = "response_type",
        in = ParameterIn.QUERY,
        description = "授权类型，支持 code（授权码式）或 token（隐藏式）",
        required = true,
        example = "code"),
    @Parameter(
        name = "client_id",
        in = ParameterIn.QUERY,
        description = "客户端标识",
        required = true,
        example = "1001"),
    @Parameter(
        name = "redirect_uri",
        in = ParameterIn.QUERY,
        description = "授权回调地址，必须与客户端配置的回调地址一致",
        required = true,
        example = "https://client.example.com/callback"),
    @Parameter(
        name = "scope",
        in = ParameterIn.QUERY,
        description = "申请的授权范围，多个范围使用逗号分隔",
        required = false,
        example = "profile,email,role"),
    @Parameter(
        name = "state",
        in = ParameterIn.QUERY,
        description = "客户端状态值，授权成功后原样附加到重定向地址中",
        required = false,
        example = "abc123"),
    @Parameter(
        name = "nonce",
        in = ParameterIn.QUERY,
        description = "OIDC 随机值，用于防止重放攻击并关联身份令牌",
        required = false,
        example = "n-123456")
  })
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "未登录或需要用户确认授权时返回登录页或授权确认页 HTML。",
        content =
            @Content(mediaType = MediaType.TEXT_HTML_VALUE, schema = @Schema(type = "string"))),
    @ApiResponse(
        responseCode = "302",
        description = "授权成功，响应头 Location 为携带授权码或访问令牌的 redirect_uri 重定向地址。"),
    @ApiResponse(
        responseCode = "422",
        description = "response_type 无效、客户端不存在、redirect_uri 不合法、scope 未签约等 OAuth2 授权校验失败。")
  })
  public Object authorize() {
    return SaOAuth2ServerProcessor.instance.authorize();
  }

  @PostMapping("refresh")
  @Operation(
      summary = "刷新 OAuth2 访问令牌",
      description =
          "使用 refresh_token 刷新访问令牌。grant_type 必须为 refresh_token，同时校验客户端标识与密钥。"
              + "成功返回 SaResult，data 的字段与获取令牌接口一致，包含新的 access_token、refresh_token"
              + "（是否轮换 refresh_token 取决于服务端 isNewRefresh 配置）、expires_in 等。")
  @Parameters({
    @Parameter(
        name = "grant_type",
        in = ParameterIn.QUERY,
        description = "授权类型，必须为 refresh_token",
        required = true,
        example = "refresh_token"),
    @Parameter(
        name = "client_id",
        in = ParameterIn.QUERY,
        description = "客户端标识",
        required = true,
        example = "1001"),
    @Parameter(
        name = "client_secret",
        in = ParameterIn.QUERY,
        description = "客户端密钥",
        required = true,
        example = "aaaa-bbbb-cccc-dddd-eeee"),
    @Parameter(
        name = "refresh_token",
        in = ParameterIn.QUERY,
        description = "刷新令牌",
        required = true,
        example = "rt-123456")
  })
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description =
            "刷新成功。SaResult.data 包含 token_type、access_token、refresh_token、expires_in、"
                + "refresh_expires_in、client_id、scope 等字段。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = SaResult.class))),
    @ApiResponse(
        responseCode = "422",
        description = "grant_type 不是 refresh_token、refresh_token 无效或已过期、客户端信息校验失败等。")
  })
  public Object refresh() {
    return SaOAuth2ServerProcessor.instance.refresh();
  }

  @PostMapping("revoke")
  @Operation(
      summary = "撤销 OAuth2 访问令牌",
      description =
          "根据 access_token 撤销访问令牌。请求需同时提供 client_id 与 client_secret，用于校验令牌归属。"
              + "如果 access_token 不存在，直接返回 SaResult.ok 并提示 access_token 不存在；存在时校验客户端后撤销。")
  @Parameters({
    @Parameter(
        name = "client_id",
        in = ParameterIn.QUERY,
        description = "客户端标识",
        required = true,
        example = "1001"),
    @Parameter(
        name = "client_secret",
        in = ParameterIn.QUERY,
        description = "客户端密钥",
        required = true,
        example = "aaaa-bbbb-cccc-dddd-eeee"),
    @Parameter(
        name = "access_token",
        in = ParameterIn.QUERY,
        description = "需要撤销的访问令牌",
        required = true,
        example = "xKJYqFTtnOqvMY57pYJriSkEfpkycAqQ4tFH61epvAD8OIgJ4wzCtAVhC25e")
  })
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "撤销请求处理完成。access_token 存在时已撤销，不存在时 SaResult.msg 会提示 access_token 不存在。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = SaResult.class))),
    @ApiResponse(responseCode = "401", description = "access_token 无效或已过期。"),
    @ApiResponse(responseCode = "422", description = "client_id、client_secret 缺失或不匹配等客户端校验失败。")
  })
  public Object revoke() {
    return SaOAuth2ServerProcessor.instance.revoke();
  }

  @PostMapping("client-token")
  @Operation(
      summary = "获取客户端凭证令牌",
      description =
          "以客户端凭证模式获取 Client-Token。grant_type 必须为 client_credentials，会校验系统与客户端是否开启"
              + "客户端凭证模式、client_id/client_secret 以及 scope 是否已签约。成功返回 SaResult，data 包含 "
              + "token_type、client_token、expires_in、client_id、scope；当服务端开启 mode4ReturnAccessToken 时还会返回 access_token。")
  @Parameters({
    @Parameter(
        name = "grant_type",
        in = ParameterIn.QUERY,
        description = "授权类型，必须为 client_credentials",
        required = true,
        example = "client_credentials"),
    @Parameter(
        name = "client_id",
        in = ParameterIn.QUERY,
        description = "客户端标识；也可使用 HTTP Basic Authorization 传递 client_id:client_secret",
        required = true,
        example = "1001"),
    @Parameter(
        name = "client_secret",
        in = ParameterIn.QUERY,
        description = "客户端密钥；也可使用 HTTP Basic Authorization 传递 client_id:client_secret",
        required = true,
        example = "aaaa-bbbb-cccc-dddd-eeee"),
    @Parameter(
        name = "scope",
        in = ParameterIn.QUERY,
        description = "申请的授权范围，多个范围使用逗号分隔",
        required = false,
        example = "profile")
  })
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description =
            "客户端令牌签发成功。SaResult.data 包含 token_type、client_token、expires_in、client_id、scope，"
                + "以及按服务端配置可能返回的 access_token。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = SaResult.class))),
    @ApiResponse(
        responseCode = "422",
        description =
            "grant_type 不是 client_credentials、客户端未开启凭证模式、client_id/client_secret 无效、scope 未签约等。")
  })
  public Object clientToken() {
    return SaOAuth2ServerProcessor.instance.clientToken();
  }

  @PostMapping("doLogin")
  @Operation(
      summary = "OAuth2 登录处理",
      description =
          "读取登录表单中的 name（账号）和 pwd（密码），调用已注册的 SaOAuth2 登录处理函数完成登录。"
              + "登录时校验账号状态、账号与密码有效期、登录失败次数和密码，登录成功后写入 Sa-Token 会话并保存用户信息，"
              + "同时发布登录成功或失败事件。成功返回 SaResult，业务码 200，消息为“登录成功”。")
  @Parameters({
    @Parameter(
        name = "name",
        in = ParameterIn.QUERY,
        description = "登录账号",
        required = true,
        example = "admin"),
    @Parameter(
        name = "pwd",
        in = ParameterIn.QUERY,
        description = "登录密码",
        required = true,
        example = "123456"),
    @Parameter(
        name = "remember-me",
        in = ParameterIn.QUERY,
        description = "“记住我”标记，可通过查询参数或同名请求头传递",
        required = false,
        example = "true")
  })
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "登录成功，返回 SaResult，msg 为“登录成功”。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = SaResult.class))),
    @ApiResponse(responseCode = "422", description = "账号不存在、账号非活动、账号或密码已过期、登录失败次数过多、密码错误等认证失败。")
  })
  public Object doLogin() {
    return SaOAuth2ServerProcessor.instance.doLogin();
  }

  @PostMapping("doConfirm")
  @Operation(
      summary = "确认 OAuth2 授权",
      description =
          "保存当前登录用户对指定客户端与 scope 的授权，并根据 build_redirect_uri 决定响应形式。"
              + "build_redirect_uri 为 true（默认）时按 response_type 生成授权码或访问令牌，返回 SaResult 的"
              + "data.redirect_uri；为 false 时仅返回 SaResult.ok()。该接口仅支持 POST 请求，且要求当前用户已登录。")
  @Parameters({
    @Parameter(
        name = "client_id",
        in = ParameterIn.QUERY,
        description = "客户端标识",
        required = true,
        example = "1001"),
    @Parameter(
        name = "response_type",
        in = ParameterIn.QUERY,
        description = "授权类型，支持 code 或 token",
        required = true,
        example = "code"),
    @Parameter(
        name = "redirect_uri",
        in = ParameterIn.QUERY,
        description = "授权回调地址，必须与客户端配置一致",
        required = true,
        example = "https://client.example.com/callback"),
    @Parameter(
        name = "scope",
        in = ParameterIn.QUERY,
        description = "用户确认的授权范围，多个范围使用逗号分隔",
        required = false,
        example = "profile,email"),
    @Parameter(
        name = "state",
        in = ParameterIn.QUERY,
        description = "客户端状态值，授权成功后原样回传",
        required = false,
        example = "abc123"),
    @Parameter(
        name = "nonce",
        in = ParameterIn.QUERY,
        description = "OIDC 随机值",
        required = false,
        example = "n-123456"),
    @Parameter(
        name = "build_redirect_uri",
        in = ParameterIn.QUERY,
        description = "是否在响应中返回最终重定向地址，默认 true；为 false 时只返回 SaResult 成功结果",
        required = false,
        example = "true")
  })
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description =
            "授权确认成功。build_redirect_uri 为 true 时 SaResult.data.redirect_uri 为最终回调地址；"
                + "为 false 时仅返回成功结果。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = SaResult.class))),
    @ApiResponse(responseCode = "401", description = "当前用户未登录。"),
    @ApiResponse(
        responseCode = "422",
        description = "客户端不存在、scope 未签约、response_type 无效、redirect_uri 不合法等授权校验失败。")
  })
  public Object doConfirm() {
    return SaOAuth2ServerProcessor.instance.doConfirm();
  }

  @PostMapping("logout")
  @Operation(
      summary = "退出登录",
      description =
          "从当前 Sa-Token 会话读取登录用户信息，存在用户信息时注销当前登录状态并发布注销登录事件；" + "会话中不存在用户信息时不做处理。当前未登录时返回 401。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "退出登录处理完成，无响应体。"),
    @ApiResponse(responseCode = "401", description = "当前用户未登录。")
  })
  public void logout() {
    UserModel userModel = SaTokenToolkitUtils.getUserFromSession();
    if (userModel != null) {
      StpUtil.logout();

      AuthEvent authEvent = loginEventCreatorComponent.create(userModel);
      authEvent.setStatus(AuthStatus.logout);
      SpringUtils.getApplicationContext().publishEvent(authEvent);
    }
  }
}
