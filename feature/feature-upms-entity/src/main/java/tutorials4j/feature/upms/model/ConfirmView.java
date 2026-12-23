package tutorials4j.feature.upms.model;

import java.util.Map;
import lombok.Builder;

/**
 * 授权确认页视图模型：用于在授权确认页展示应用信息及申请的授权范围名称。
 *
 * @param clientId 客户端标识
 * @param clientName 客户端名称
 * @param scopeNames 授权范围名称与描述的映射
 * @author YunJiao Yang
 */
@Builder
public record ConfirmView(String clientId, String clientName, Map<String, String> scopeNames) {}
