package tutorials4j.feature.upms.service;

import static tutorials4j.feature.upms.UpmsFeatureConsts.CACHEABLE_USER;

import jakarta.validation.Valid;
import java.time.Instant;
import java.util.Collection;
import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import tutorials4j.feature.core.properties.UpmsFeatureProperties;
import tutorials4j.feature.upms.entity.RoleEntity;
import tutorials4j.feature.upms.entity.UserEntity;
import tutorials4j.feature.upms.exception.UpmsFeatureErrorCode;
import tutorials4j.feature.upms.model.UserCreateDTO;
import tutorials4j.feature.upms.model.UserUpdateDTO;
import tutorials4j.feature.upms.repository.RoleRepository;
import tutorials4j.feature.upms.repository.UserRepository;
import tutorials4j.feature.upms.util.ConverterUtils;
import tutorials4j.toolkit.core.model.UserModel;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * 用户业务服务，负责用户的创建、更新、删除、查询以及角色分配。
 *
 * @author YunJiao Yang
 */
@Getter
@Service
@Validated
@RequiredArgsConstructor
public class UserService implements BaseService<UserEntity, String> {
  private final UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final PasswordEncoder passwordEncoder;
  private final UpmsFeatureProperties properties;

  /**
   * 获取用户仓储。
   *
   * @return 用户仓储
   */
  @Override
  public BaseRepository<UserEntity, String> getRepository() {
    return userRepository;
  }

  /**
   * 创建用户。密码为空时随机生成密码；未指定时补充账号与凭据过期时间，密码统一加密后保存。
   *
   * @param model 用户创建信息
   * @return 保存后的用户实体
   * @throws IllegalArgumentException 当 model 为 null 时抛出
   */
  public UserEntity create(@Valid UserCreateDTO model) {
    Assert.notNull(model, "model must not be null");
    UserEntity entity = new UserEntity();
    BeanUtils.copyProperties(model, entity);

    Instant now = Instant.now();
    String password = model.getPassword();
    if (StringUtils.isBlank(password)) {
      password = RandomStringUtils.secure().nextAlphabetic(6);
    }
    entity.setPassword(passwordEncoder.encode(password));
    if (entity.getCredentialsExpireAt() == null) {
      entity.setCredentialsExpireAt(now.plus(properties.getCredentialsExpire()));
    }
    if (entity.getAccountExpireAt() == null) {
      entity.setAccountExpireAt(now.plus(properties.getAccountExpire()));
    }

    return userRepository.save(entity);
  }

  /**
   * 更新用户信息。
   *
   * @param id 用户主键
   * @param dto 用户更新信息
   * @return 更新后的用户实体
   * @throws IllegalArgumentException 当 dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当用户不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public UserEntity update(String id, @Valid UserUpdateDTO dto) {
    Assert.notNull(dto, "dto must not be null");

    UserEntity entity = fetchById(id);
    BeanUtils.copyProperties(dto, entity);
    return userRepository.save(entity);
  }

  /**
   * 删除指定用户，用户不存在时忽略。
   *
   * @param id 用户主键
   */
  @Transactional(rollbackFor = Exception.class)
  public void delete(String id) {
    userRepository.findById(id).ifPresent(userRepository::delete);
  }

  /**
   * 根据用户名查询用户。
   *
   * @param username 用户名
   * @return 用户实体
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当用户不存在时抛出
   */
  public UserEntity findByUsername(String username) {
    Assert.hasText("username", "username must not be null or empty");
    return userRepository
        .findByUsername(username)
        .orElseThrow(
            () -> UpmsFeatureErrorCode.ACCOUNT_NOT_FOUND.throwed().param("username", username));
  }

  /**
   * 根据用户名查询用户并转换为用户模型，查询结果按用户名缓存。
   *
   * @param username 用户名
   * @return 用户模型
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当用户不存在时抛出
   */
  @Cacheable(value = CACHEABLE_USER, key = "#username")
  public UserModel findUserModelByUserName(String username) {
    UserEntity entity = findByUsername(username);
    return ConverterUtils.getInstance().convertUserEntity.apply(entity);
  }

  /**
   * 为用户覆盖设置角色集合。
   *
   * @param id 用户主键
   * @param roles 角色编码集合
   * @return 更新后的用户实体
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当用户不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public UserEntity addRoles(String id, Collection<String> roles) {
    UserEntity entity = fetchById(id);

    Set<RoleEntity> roleEntities = roleRepository.findByCodeIn(roles);
    entity.setRoles(roleEntities);
    return userRepository.save(entity);
  }
}
