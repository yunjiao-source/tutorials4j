package tutorials4j.feature.upms.service;

import java.time.Instant;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import tutorials4j.feature.upms.entity.OidcUserIdentityEntity;
import tutorials4j.feature.upms.model.OidcUserOpenIdCreateDTO;
import tutorials4j.feature.upms.model.OidcUserUnionIdCreateDTO;
import tutorials4j.feature.upms.repository.OidcUserIdentityRepository;
import tutorials4j.toolkit.cache.redis.lock.RedisLockable;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * OIDC 用户身份业务服务，负责 OpenID 与 UnionID 身份绑定记录的创建。
 *
 * @author YunJiao Yang
 */
@Getter
@Service
@RequiredArgsConstructor
public class OidcUserIdentityService implements BaseService<OidcUserIdentityEntity, String> {
  private final OidcUserIdentityRepository oidcUserIdentityRepository;

  /**
   * 获取 OIDC 用户身份仓储。
   *
   * @return OIDC 用户身份仓储
   */
  @Override
  public BaseRepository<OidcUserIdentityEntity, String> getRepository() {
    return oidcUserIdentityRepository;
  }

  /**
   * 根据 OpenID 创建用户身份绑定记录，相同用户与客户端的并发创建由 Redis 锁保护。
   *
   * @param model OpenID 创建信息
   * @return 保存后的身份实体
   * @throws IllegalArgumentException 当 model 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当必填字段为空时抛出
   */
  @RedisLockable(
      prefix = "openid:",
      key = "#model.userId + '-' + #model.clientId",
      expireTime = 5000L)
  @Transactional(rollbackFor = Exception.class)
  public synchronized OidcUserIdentityEntity createOpenId(OidcUserOpenIdCreateDTO model) {
    Assert.notNull(model, "model must not be null");
    model.validate();

    OidcUserIdentityEntity entity = new OidcUserIdentityEntity();
    entity.setUserId(model.getUserId());
    entity.setClientId(model.getClientId());
    entity.setPrefix(model.getPrefix());
    entity.setOpenId(model.getOpenId());
    entity.setAttrMap(model.getAttrMap());
    entity.setCreateTime(Instant.now());
    return oidcUserIdentityRepository.save(entity);
  }

  /**
   * 根据 UnionID 创建用户身份绑定记录，相同用户与主体标识的并发创建由 Redis 锁保护。
   *
   * @param model UnionID 创建信息
   * @return 保存后的身份实体
   * @throws IllegalArgumentException 当 model 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当必填字段为空时抛出
   */
  @RedisLockable(
      prefix = "unionid:",
      key = "#model.userId + '-' + #model.subjectId",
      expireTime = 5000L)
  @Transactional(rollbackFor = Exception.class)
  public synchronized OidcUserIdentityEntity createUnionId(OidcUserUnionIdCreateDTO model) {
    Assert.notNull(model, "model must not be null");
    model.validate();

    OidcUserIdentityEntity entity = new OidcUserIdentityEntity();
    entity.setUserId(model.getUserId());
    entity.setSubjectId(model.getSubjectId());
    entity.setPrefix(model.getPrefix());
    entity.setUnionId(model.getUnionId());
    entity.setAttrMap(model.getAttrMap());
    entity.setCreateTime(Instant.now());
    return oidcUserIdentityRepository.save(entity);
  }
}
