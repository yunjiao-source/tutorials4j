package tutorials4j.toolkit.satoken.support;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.stp.StpInterface;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.satoken.autoconfigure.SaTokenSecurityToolkitProperties.PermissionOptions;

/**
 * Sa-Token 权限数据接口基类，按角色缓存权限列表、按登录 ID 缓存角色列表， 实际权限与角色数据由子类实现提供。
 *
 * @author YunJiao Yang
 */
@RequiredArgsConstructor
public abstract class ToolkitStpInterface implements StpInterface {
  /** 权限缓存配置 */
  protected final PermissionOptions permissionOptions;

  /**
   * 获取系统全部权限码。
   *
   * @return 全部权限码列表
   */
  protected abstract List<String> getAllPermissions();

  /**
   * 获取指定角色拥有的权限码。
   *
   * @param role 角色标识
   * @return 该角色的权限码列表
   */
  protected abstract List<String> getPermissionsByRole(String role);

  /**
   * 获取指定用户名拥有的角色。
   *
   * @param username 用户名
   * @return 该用户的角色列表
   */
  protected abstract List<String> getRoleByUsername(String username);

  /**
   * 获取登录账号的权限码列表，先查角色权限缓存，未命中时按角色加载并写入缓存。
   *
   * @param loginId 登录 ID
   * @param loginType 登录类型
   * @return 权限码列表
   */
  @Override
  @SuppressWarnings("unchecked")
  public List<String> getPermissionList(Object loginId, String loginType) {
    // 1. 声明权限码集合
    var set = new HashSet<String>();

    // 2. 遍历角色列表，查询拥有的权限码
    for (String roleId : getRoleList(loginId, loginType)) {
      var roleKey = permissionOptions.getRoleKeyPrefix() + roleId;
      var permissionList = (List<String>) SaManager.getSaTokenDao().getObject(roleKey);
      if (permissionList == null) {
        // 从数据库查询这个角色 id 所拥有的权限列表
        if (DefaultConsts.ADMIN_NAME.equals(roleId)) {
          // 超级角色
          permissionList = getAllPermissions();
        } else {
          permissionList = getPermissionsByRole(roleId);
        }

        // 查好后，set 到缓存中
        SaManager.getSaTokenDao()
            .setObject(
                roleKey,
                new ArrayList<>(permissionList),
                permissionOptions.getRoleKeyExpired().toSeconds());
      }
      set.addAll(permissionList);
    }

    // 3. 返回权限码集合
    return new ArrayList<>(set);
  }

  /**
   * 获取登录账号的角色列表，先查缓存，未命中时加载并写入缓存。
   *
   * @param loginId 登录 ID
   * @param loginType 登录类型
   * @return 角色列表
   */
  @Override
  @SuppressWarnings("unchecked")
  public List<String> getRoleList(Object loginId, String loginType) {
    var userKey = permissionOptions.getUserKeyPrefix() + loginId;
    var roleList = (List<String>) SaManager.getSaTokenDao().getObject(userKey);
    if (roleList == null) {
      // 从数据库查询这个账号id拥有的角色列表，
      roleList = getRoleByUsername(loginId.toString());
      // 查好后，set 到缓存中
      SaManager.getSaTokenDao()
          .setObject(
              userKey,
              new ArrayList<>(roleList),
              permissionOptions.getUserKeyDuration().toSeconds());
    }
    return roleList;
  }
}
