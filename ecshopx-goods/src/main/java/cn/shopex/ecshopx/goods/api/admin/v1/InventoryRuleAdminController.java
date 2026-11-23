package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.service.inventoryrule.GlobalInventoryRuleService;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleAdminRequestGate;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺全局库存规则设置（ECX-11183，F-232）：
 *
 * <ul>
 *   <li>GET /api/v1/goods/inventory-rule/global — 读取（无规则返回默认值 + 未自定义，AC-001；
 *       读取异常直接报错，不用默认值掩盖，AC-005）
 *   <li>POST /api/v1/goods/inventory-rule/global — 保存（线上至少一来源 AC-002、双来源必带
 *       优先级 AC-003、线下门店库存恒开 AC-004；按店铺 + config_version 幂等，并发冲突提示刷新）
 * </ul>
 *
 * <p>菜单权限：超管默认放行（{@code common.check-superadmin-permission} 未开启时 admin 直通）；
 * 正式菜单节点由 ECX-11184（admin 设置页）登记 goods.inventory.rule.global.* 别名。
 * 写路径保存前复核见 ECX-11195 / F-238 AC-001。
 */
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("goodsAdminV1InventoryRule")
@RequestMapping("/api/v1/goods/inventory-rule")
public class InventoryRuleAdminController {

	private final GlobalInventoryRuleService globalInventoryRuleService;

	private final InventoryRuleAdminRequestGate requestGate;

	public InventoryRuleAdminController(
			GlobalInventoryRuleService globalInventoryRuleService, InventoryRuleAdminRequestGate requestGate) {
		this.globalInventoryRuleService = globalInventoryRuleService;
		this.requestGate = requestGate;
	}

	@Activated(routeAlias = "goods.inventory.rule.global.get")
	@GetMapping(value = "/global", name = "店铺全局库存规则读取")
	public ResponseEntity<ApiResult<Map<String, Object>>> getGlobalRule(HttpServletRequest request) {
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(globalInventoryRuleService.getGlobalRule(companyId)));
	}

	@Activated(routeAlias = "goods.inventory.rule.global.save")
	@PostMapping(value = "/global", name = "店铺全局库存规则保存")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveGlobalRule(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		requestGate.assertCanSaveGlobal(request);
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(globalInventoryRuleService.saveGlobalRule(companyId, body)));
	}

	private static long readCompanyId(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v instanceof Number n) {
			return n.longValue();
		}
		throw new UnauthorizedException("未登录");
	}
}
