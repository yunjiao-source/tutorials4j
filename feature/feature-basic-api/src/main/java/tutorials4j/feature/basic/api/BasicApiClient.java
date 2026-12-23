package tutorials4j.feature.basic.api;

import java.util.List;
import java.util.Set;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import tutorials4j.feature.basic.model.DictDataVO;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 基础功能 HTTP 服务客户端，用于查询字典数据。
 *
 * @author Yun Jiao
 */
@HttpExchange
public interface BasicApiClient {
  /**
   * 按字典类型标识查询字典数据。
   *
   * @param id 字典类型标识
   * @param allEnabled 启用状态过滤集合，可为空
   * @return 字典数据列表
   */
  @GetExchange("basic/dict-type/by-id/{id}/dict-data")
  List<DictDataVO> getDictDataById(
      @PathVariable("id") String id,
      @RequestParam(name = "allEnabled", required = false) Set<YesNoEnum> allEnabled);

  /**
   * 按字典类型编码查询字典数据。
   *
   * @param code 字典类型编码
   * @param allEnabled 启用状态过滤集合，可为空
   * @return 字典数据列表
   */
  @GetExchange("basic/dict-type/by-code/{code}/dict-data")
  List<DictDataVO> getDictDataByCode(
      @PathVariable("code") String code,
      @RequestParam(name = "allEnabled", required = false) Set<YesNoEnum> allEnabled);
}
