package tutorials4j.feature.upms.service;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tutorials4j.feature.core.event.local.AuthEvent;
import tutorials4j.feature.core.properties.UpmsFeatureProperties;
import tutorials4j.feature.core.properties.UpmsFeatureProperties.ClearAuthHistoryOptions;
import tutorials4j.feature.upms.entity.AuthHistoryEntity;
import tutorials4j.feature.upms.repository.AuthHistoryRepository;
import tutorials4j.feature.upms.repository.UserRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;
import tutorials4j.toolkit.data.hibernate.domain.StringIdOnly;

/**
 * 认证历史业务服务，负责记录认证事件并清理过期历史数据。
 *
 * @author YunJiao Yang
 */
@Getter
@Service
@RequiredArgsConstructor
public class AuthHistoryService implements BaseService<AuthHistoryEntity, String> {
  private final AuthHistoryRepository authHistoryRepository;
  private final UserRepository userRepository;
  private final UpmsFeatureProperties properties;

  /**
   * 获取认证历史仓储。
   *
   * @return 认证历史仓储
   */
  @Override
  public BaseRepository<AuthHistoryEntity, String> getRepository() {
    return authHistoryRepository;
  }

  /**
   * 根据认证事件为已存在的用户记录认证历史，用户不存在时忽略。
   *
   * @param authEvent 认证事件
   */
  @Transactional(rollbackFor = Exception.class)
  public void createByAuthEvent(AuthEvent authEvent) {
    String userId = authEvent.getUserId();
    userRepository
        .findById(userId)
        .ifPresent(
            entity -> {
              AuthHistoryEntity authHistoryEntity = new AuthHistoryEntity();
              authHistoryEntity.setUser(entity);
              authHistoryEntity.setIpAddress(authEvent.getIpAddress());
              authHistoryEntity.setRegion(authEvent.getRegion());
              authHistoryEntity.setPlatform(authEvent.getPlatform());
              authHistoryEntity.setBrowser(authEvent.getBrowser());
              authHistoryEntity.setAuthStatus(authEvent.getStatus());
              authHistoryEntity.setCreatedTime(Instant.now());
              authHistoryRepository.save(authHistoryEntity);
            });
  }

  /**
   * 清理超过保留期限的认证历史数据，单次最多处理配置的批量大小。
   *
   * @return 本次删除的记录数
   */
  @Transactional(rollbackFor = Exception.class)
  public int clearExpireData() {
    ClearAuthHistoryOptions options = properties.getClearAuthHistory();
    Instant createTimeEnd = Instant.now().minus(options.getDataExpired());
    AuthHistoryQuery query = AuthHistoryQuery.builder().createdTimeEnd(createTimeEnd).build();

    Pageable pageable =
        PageRequest.of(0, options.getMaxSizePreLoop(), Sort.by("createdTime").descending());

    // 只查询主键信息，其他字段不查询
    Page<StringIdOnly> page =
        authHistoryRepository.findBy(
            query.buildSpecification(), q -> q.as(StringIdOnly.class).project("id").page(pageable));

    Objects.requireNonNull(page, "page must not be null");
    Set<String> ids =
        page.getContent().stream().map(StringIdOnly::getId).collect(Collectors.toSet());
    if (!ids.isEmpty()) {
      authHistoryRepository.deleteAllByIdInBatch(ids);
    }
    return ids.size();
  }
}
