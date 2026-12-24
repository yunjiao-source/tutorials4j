package tutorials4j.service.uaa.controller;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.oauth2.consts.SaOAuth2Consts;
import cn.dev33.satoken.oauth2.data.model.AccessTokenModel;
import cn.dev33.satoken.oauth2.error.SaOAuth2ErrorCode;
import cn.dev33.satoken.oauth2.exception.SaOAuth2Exception;
import cn.dev33.satoken.oauth2.processor.SaOAuth2ServerProcessor;
import cn.dev33.satoken.oauth2.strategy.SaOAuth2Strategy;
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
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.feature.upms.model.DefaultScopes;
import tutorials4j.feature.upms.service.UserService;
import tutorials4j.toolkit.core.exception.UnauthorizedException;
import tutorials4j.toolkit.core.model.UserInfo;
import tutorials4j.toolkit.core.model.UserModel;
import tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils;

/**
 * UAA 账户接口控制器，提供当前登录用户的权限码、OIDC 用户信息以及 OAuth2 授权重定向地址查询。
 *
 * <p>接口基于 Sa-Token 的登录会话与 OAuth2 访问令牌工作：权限码和当前登录用户来源于会话， 用户信息根据 access_token 对应的 scope
 * 返回，授权重定向地址则根据授权请求参数即时生成。
 *
 * @author YunJiao Yang
 */
@Tag(name = "UAA-账户", description = "UAA 账户相关接口：当前用户权限码、OIDC 用户信息、OAuth2 授权重定向地址。")
@RestController
@RequestMapping("accounts")
@RequiredArgsConstructor
public class AccountUaaController {
  private final UserService userService;

  @GetMapping("/codes")
  @Operation(
      summary = "获取当前用户权限码",
      description = "从当前 Sa-Token 登录会话中读取当前用户的权限码列表。未登录时返回空数组。" + "返回结果为权限标识字符串列表，可用于前端按钮级权限判断。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "当前登录用户的权限码列表；未登录时为空数组。")})
  public List<String> codes() {
    return SaTokenToolkitUtils.getPermissionList();
  }

  @PostMapping("userinfo")
  @Operation(
      summary = "获取 OIDC 用户信息",
      description =
          "根据本次请求携带的 OAuth2 access_token 解析登录用户并返回 OIDC 用户信息。"
              + "access_token 可从查询参数 access_token 或请求头 Authorization: Bearer <access_token> 读取。"
              + "响应中的 sub 始终返回；仅当 access_token 具备对应 scope 时，才返回 profile 资料字段、"
              + "email 邮箱、phone 手机号和 role 角色列表。access_token 无效、过期或对应用户不存在时返回错误。")
  @Parameters({
    @Parameter(
        name = "access_token",
        in = ParameterIn.QUERY,
        description = "OAuth2 访问令牌；也可以使用 Authorization: Bearer <access_token> 请求头传递",
        required = false,
        example = "xKJYqFTtnOqvMY57pYJriSkEfpkycAqQ4tFH61epvAD8OIgJ4wzCtAVhC25e"),
    @Parameter(
        name = "Authorization",
        in = ParameterIn.HEADER,
        description = "Bearer 形式的访问令牌，格式为 Bearer <access_token>",
        required = false,
        example = "Bearer xKJYqFTtnOqvMY57pYJriSkEfpkycAqQ4tFH61epvAD8OIgJ4wzCtAVhC25e")
  })
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description =
            "当前 access_token 对应用户的 OIDC 用户信息。sub 始终返回；profile scope 控制姓名、昵称、用户名、头像、"
                + "个人主页、性别、生日、时区、语言区域等资料字段，email scope 控制 email，"
                + "phone scope 控制 phoneNumber，role scope 控制 roles。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserInfo.class))),
    @ApiResponse(responseCode = "401", description = "未提供 access_token，或 access_token 无效、已过期。"),
    @ApiResponse(responseCode = "422", description = "access_token 对应的用户不存在，或用户数据校验失败。")
  })
  public UserInfo userinfo() {
    String accessToken = SaTokenToolkitUtils.OAuth2.getAccessToken();
    Object loginId = SaTokenToolkitUtils.OAuth2.getLoginIdByAccessToken(accessToken);

    UserModel userModel = userService.findUserModelByUserName(loginId.toString());
    UserInfo userInfo = new UserInfo();
    userInfo.setSub(userModel.getUserId());

    AccessTokenModel accessTokenModel = SaTokenToolkitUtils.OAuth2.getAccessToken(accessToken);
    if (accessTokenModel.getScopes().contains(DefaultScopes.profile.name())) {
      userInfo.fillByProfile(userModel);
    }

    if (accessTokenModel.getScopes().contains(DefaultScopes.email.name())) {
      userInfo.setEmail(userModel.getEmail());
    }

    if (accessTokenModel.getScopes().contains(DefaultScopes.phone.name())) {
      userInfo.setPhoneNumber(userModel.getPhoneNumber());
    }

    if (accessTokenModel.getScopes().contains(DefaultScopes.role.name())) {
      userInfo.setRoles(SaTokenToolkitUtils.getRoleList());
    }

    return userInfo;
  }

  @GetMapping("redirect-uri-and-code")
  @Operation(
      summary = "获取授权重定向地址",
      description =
          "处理 OAuth2 授权请求并生成最终的重定向地址。依次校验 response_type、当前用户登录状态、"
              + "客户端与 redirect_uri 的合法性以及申请的 scope 是否已签约；若用户尚未授权且客户端未开启自动确认，"
              + "返回业务码 411（msg 为 need confirm）提示需要用户到确认页面确认授权。"
              + "response_type=code 时生成授权码并拼接到 redirect_uri，response_type=token 时生成访问令牌并拼接到"
              + "重定向地址。成功时 SaResult 的 data.redirect_uri 为最终地址，state 会原样回传。")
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
        description = "申请的授权范围，多个范围使用逗号分隔，需为客户端已签约的 scope",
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
        description =
            "SaResult 包装的授权结果。业务码 code=200 时，data.redirect_uri 为完成授权后的重定向地址；"
                + "业务码 code=411 时表示需要用户手动确认授权，HTTP 状态码仍为 200。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = SaResult.class))),
    @ApiResponse(responseCode = "401", description = "当前用户未登录，需要先完成登录。"),
    @ApiResponse(
        responseCode = "422",
        description = "response_type 无效、客户端不存在、redirect_uri 不合法、scope 未签约等 OAuth2 授权校验失败。")
  })
  public SaResult getRedirectUriAndCode() {
    // 获取变量
    var req = SaHolder.getRequest();
    var cfg = SaOAuth2Manager.getServerConfig();
    var dataGenerate = SaOAuth2Manager.getDataGenerate();
    var oauth2Template = SaOAuth2Manager.getTemplate();
    var responseType = req.getParamNotNull(SaOAuth2Consts.Param.response_type);

    // 1、先判断是否开启了指定的授权模式
    SaOAuth2ServerProcessor.instance.checkAuthorizeResponseType(responseType, req, cfg);

    // 2、如果尚未登录, 则先去登录
    var loginId = SaOAuth2Manager.getStpLogic().getLoginId("");
    if (StringUtils.isBlank(loginId)) {
      throw new UnauthorizedException();
    }

    // 3、构建请求 Model
    var ra = SaOAuth2Manager.getDataResolver().readRequestAuthModel(req, loginId);

    // 4、开发者自定义的授权前置检查
    SaOAuth2Strategy.instance.userAuthorizeClientCheck.run(ra.loginId, ra.clientId);

    // 5、校验：重定向域名是否合法
    oauth2Template.checkRedirectUri(ra.clientId, ra.redirectUri);

    // 6、校验：此次申请的Scope，该Client是否已经签约
    oauth2Template.checkContractScope(ra.clientId, ra.scopes);

    // 7、判断：如果此次申请的Scope，该用户尚未授权，则转到授权页面
    var isNeedCarefulConfirm =
        oauth2Template.isNeedCarefulConfirm(ra.loginId, ra.clientId, ra.scopes);
    if (isNeedCarefulConfirm) {
      var cm = oauth2Template.checkClientModel(ra.clientId);
      if (!cm.getIsAutoConfirm()) {
        // code=411，需要用户手动确认授权
        return SaResult.get(411, "need confirm", null);
      }
    }

    // 8、判断授权类型，重定向到不同地址
    // 		如果是 授权码式，则：开始重定向授权，下放code
    if (SaOAuth2Consts.ResponseType.code.equals(ra.responseType)) {
      var codeModel = dataGenerate.generateCode(ra);
      var redirectUri = dataGenerate.buildRedirectUri(ra.redirectUri, codeModel.code, ra.state);
      return SaResult.ok().set("redirect_uri", redirectUri);
    }

    // 		如果是 隐藏式，则：开始重定向授权，下放 token
    if (SaOAuth2Consts.ResponseType.token.equals(ra.responseType)) {
      var at = dataGenerate.generateAccessToken(ra, false, null);
      var redirectUri =
          dataGenerate.buildImplicitRedirectUri(ra.redirectUri, at.accessToken, ra.state);
      return SaResult.ok().set("redirect_uri", redirectUri);
    }

    // 默认返回
    throw new SaOAuth2Exception("无效 response_type: " + ra.responseType)
        .setCode(SaOAuth2ErrorCode.CODE_30125);
  }
}
