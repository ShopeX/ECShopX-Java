package cn.shopex.ecshopx.goods.dispatch;

import cn.shopex.ecshopx.common.dispatch.DispatchListener;
import cn.shopex.ecshopx.goods.service.inventoryrule.GlobalInventoryRuleService;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 公司创建事件：初始化库存规则全局默认行（ECX-11192/F-237）。
 *
 * <p>保证每公司必有全局规则行（AC-001 首次打开即默认值 + 线上/线下扣减来源判定依赖）。
 * 与 {@code CompanyCreateInitDemoDataDispatchListener} 同事件同口径，失败仅记日志不阻断创建。
 */
@Slf4j
@Component
public class CompanyCreateInventoryRuleInitDispatchListener implements DispatchListener {

	private final GlobalInventoryRuleService globalInventoryRuleService;

	public CompanyCreateInventoryRuleInitDispatchListener(GlobalInventoryRuleService globalInventoryRuleService) {
		this.globalInventoryRuleService = globalInventoryRuleService;
	}

	@Override
	public void onEvent(Map<String, Object> payload) {
		Object raw = payload.get("company_id");
		if (raw == null) {
			return;
		}
		long companyId = ((Number) raw).longValue();
		try {
			globalInventoryRuleService.ensureDefaultGlobalRule(companyId);
			log.info("[company-create] inventory rule global default ensured companyId={}", companyId);
		} catch (Exception ex) {
			log.error("[company-create] inventory rule global default init failed companyId={}", companyId, ex);
		}
	}
}
