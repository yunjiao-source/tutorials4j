package tutorials4j.feature.upms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.feature.upms.entity.ClientEntity;
import tutorials4j.feature.upms.model.ClientCreateDTO;
import tutorials4j.feature.upms.model.ClientUpdateDTO;
import tutorials4j.feature.upms.service.ClientQuery;
import tutorials4j.feature.upms.service.ClientService;

/**
 * 客户端控制器，提供客户端配置的增删改查与分页查询接口。
 *
 * @author YunJiao Yang
 */
@RestController
@RequestMapping("/upms/clients")
@RequiredArgsConstructor
public class ClientUpmsController {
  private final ClientService clientService;

  /**
   * 创建客户端。
   *
   * @param dto 客户端创建参数
   * @return 创建后的客户端实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ClientEntity create(@Valid @RequestBody ClientCreateDTO dto) {
    return clientService.create(dto);
  }

  /**
   * 更新指定客户端。
   *
   * @param id 客户端主键
   * @param dto 客户端更新参数
   * @return 更新后的客户端实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 客户端不存在时抛出
   */
  @PutMapping("{menu-id}")
  public ClientEntity update(
      @PathVariable("menu-id") String id, @Valid @RequestBody ClientUpdateDTO dto) {
    return clientService.update(id, dto);
  }

  /**
   * 删除指定客户端。
   *
   * @param id 客户端主键
   */
  @DeleteMapping("{menu-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("menu-id") String id) {
    clientService.delete(id);
  }

  /**
   * 按主键查询客户端。
   *
   * @param id 客户端主键
   * @return 客户端实体
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 客户端不存在时抛出
   */
  @GetMapping("{menu-id}")
  public ClientEntity getById(@PathVariable("menu-id") String id) {
    return clientService.fetchById(id);
  }

  /**
   * 分页查询客户端。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 客户端分页结果
   */
  @GetMapping("page")
  public PagedModel<ClientEntity> getByPage(ClientQuery query, Pageable pageable) {
    var entities = clientService.findByPage(query, pageable);
    return new PagedModel<>(entities);
  }
}
