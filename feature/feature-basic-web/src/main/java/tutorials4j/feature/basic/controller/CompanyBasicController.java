package tutorials4j.feature.basic.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
import tutorials4j.feature.basic.entity.CompanyEntity;
import tutorials4j.feature.basic.model.CompanyDTO;
import tutorials4j.feature.basic.model.CompanyVO;
import tutorials4j.feature.basic.service.CompanyQuery;
import tutorials4j.feature.basic.service.CompanyService;

/**
 * 公司基础接口控制器，提供公司的增删改查、分页查询和按组织编码查询接口。
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("/basic/companies")
@RequiredArgsConstructor
public class CompanyBasicController {
  private final CompanyService companyService;

  /**
   * 创建公司。
   *
   * @param dto 公司传输对象
   * @return 创建后的公司视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CompanyVO create(@Valid @RequestBody CompanyDTO dto) {
    CompanyEntity entity = companyService.create(dto);
    return CompanyVO.of(entity);
  }

  /**
   * 更新指定公司。
   *
   * @param id 公司主键
   * @param dto 公司传输对象
   * @return 更新后的公司视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 公司不存在时抛出
   */
  @PutMapping("{company-id}")
  public CompanyVO update(
      @PathVariable("company-id") String id, @Valid @RequestBody CompanyDTO dto) {
    CompanyEntity entity = companyService.update(id, dto);
    return CompanyVO.of(entity);
  }

  /**
   * 删除指定公司。
   *
   * @param id 公司主键
   */
  @DeleteMapping("{company-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("company-id") String id) {
    companyService.delete(id);
  }

  /**
   * 按主键查询公司。
   *
   * @param id 公司主键
   * @return 公司视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 公司不存在时抛出
   */
  @GetMapping("{company-id}")
  public CompanyVO getById(@PathVariable("company-id") String id) {
    CompanyEntity entity = companyService.fetchById(id);
    return CompanyVO.of(entity);
  }

  /**
   * 分页查询公司。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 公司分页结果
   */
  @GetMapping("page")
  public PagedModel<CompanyVO> getByPage(CompanyQuery query, Pageable pageable) {
    Page<CompanyEntity> entities = companyService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(CompanyVO::of));
  }

  /**
   * 按组织编码查询公司。
   *
   * @param organizeCode 组织编码
   * @return 公司视图，不存在时返回 null
   */
  @GetMapping("/by-organize-code/{organize-code}")
  public CompanyVO getByOrganizeId(@PathVariable("organize-code") String organizeCode) {
    return companyService
        .getCompanyRepository()
        .findByOrganizeCode(organizeCode)
        .map(CompanyVO::of)
        .orElse(null);
  }
}
