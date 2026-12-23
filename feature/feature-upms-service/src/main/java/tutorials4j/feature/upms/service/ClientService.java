package tutorials4j.feature.upms.service;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import tutorials4j.feature.upms.UpmsFeatureManager;
import tutorials4j.feature.upms.entity.ClientEntity;
import tutorials4j.feature.upms.exception.UpmsFeatureErrorCode;
import tutorials4j.feature.upms.model.ClientCreateDTO;
import tutorials4j.feature.upms.model.ClientUpdateDTO;
import tutorials4j.feature.upms.repository.ClientRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * 客户端业务服务，负责客户端的创建、更新、删除与查询。
 *
 * @author YunJiao Yang
 */
@Getter
@Service
@Validated
@RequiredArgsConstructor
public class ClientService implements BaseService<ClientEntity, String> {
  private final ClientRepository clientRepository;

  /**
   * 获取客户端仓储。
   *
   * @return 客户端仓储
   */
  @Override
  public BaseRepository<ClientEntity, String> getRepository() {
    return clientRepository;
  }

  /**
   * 创建客户端，并补充客户端默认值。
   *
   * @param dto 客户端创建信息
   * @return 保存后的客户端实体
   * @throws IllegalArgumentException 当 dto 为 null 时抛出
   */
  public ClientEntity create(@Valid ClientCreateDTO dto) {
    Assert.notNull(dto, "dto must not be null");
    ClientEntity entity = new ClientEntity();
    BeanUtils.copyProperties(dto, entity);
    UpmsFeatureManager.getInstance().setClientEntityDefaultValue.accept(entity);
    return clientRepository.save(entity);
  }

  /**
   * 更新客户端，并补充客户端默认值。
   *
   * @param id 客户端主键
   * @param dto 客户端更新信息
   * @return 更新后的客户端实体
   * @throws IllegalArgumentException 当 dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当客户端不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public ClientEntity update(String id, @Valid ClientUpdateDTO dto) {
    Assert.notNull(dto, "model must not be null");

    ClientEntity entity = fetchById(id);
    BeanUtils.copyProperties(dto, entity);
    UpmsFeatureManager.getInstance().setClientEntityDefaultValue.accept(entity);
    return clientRepository.save(entity);
  }

  /**
   * 删除指定客户端，客户端不存在时忽略。
   *
   * @param id 客户端主键
   */
  @Transactional(rollbackFor = Exception.class)
  public void delete(String id) {
    clientRepository.findById(id).ifPresent(clientRepository::delete);
  }

  /**
   * 根据客户端标识查询客户端。
   *
   * @param clientId 客户端标识
   * @return 客户端实体
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当客户端不存在时抛出
   */
  public ClientEntity findByClientId(String clientId) {
    return clientRepository
        .findByClientId(clientId)
        .orElseThrow(
            () -> UpmsFeatureErrorCode.CLIENT_NOT_FOUND.throwed().param("clientId", clientId));
  }
}
