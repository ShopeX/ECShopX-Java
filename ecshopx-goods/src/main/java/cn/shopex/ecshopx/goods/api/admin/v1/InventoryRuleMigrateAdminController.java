package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleMigrateLog;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleAdminRequestGate;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleMigrateService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 库存规则历史数据迁移（ECX-11192，F-237）：手动触发按公司迁移 + 留痕查询。
 *
 * <p>幂等：已迁移（success/partial）的公司重复触发直接返回既有留痕；failed 可重试。
 */
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("goodsAdminV1InventoryRuleMigrate")
@RequestMapping("/api/v1/goods/inventory-rule/migrate")
public class InventoryRuleMigrateAdminController {

	private final InventoryRuleMigrateService migrateService;

	private final InventoryRuleAdminRequestGate requestGate;

	public InventoryRuleMigrateAdminController(
			InventoryRuleMigrateService migrateService, InventoryRuleAdminRequestGate requestGate) {
		this.migrateService = migrateService;
		this.requestGate = requestGate;
	}

	@Activated(routeAlias = "goods.inventory.rule.migrate.run")
	@PostMapping(value = "/run", name = "执行库存规则历史数据迁移")
	public ResponseEntity<ApiResult<Map<String, Object>>> runMigrate(HttpServletRequest request) {
		requestGate.assertCanMigrate(request);
		long companyId = readCompanyId(request);
		InventoryRuleMigrateLog log = migrateService.migrateCompany(companyId);
		return ResponseEntity.ok(ApiResult.ok(toMap(log)));
	}

	@Activated(routeAlias = "goods.inventory.rule.migrate.status")
	@GetMapping(value = "/status", name = "库存规则迁移状态查询")
	public ResponseEntity<ApiResult<Map<String, Object>>> migrateStatus(HttpServletRequest request) {
		long companyId = readCompanyId(request);
		InventoryRuleMigrateLog log = migrateService.migrateCompany(companyId);
		return ResponseEntity.ok(ApiResult.ok(toMap(log)));
	}

	private static Map<String, Object> toMap(InventoryRuleMigrateLog log) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("company_id", log.getCompanyId());
		out.put("status", log.getStatus());
		out.put("global_rule_id", log.getGlobalRuleId());
		out.put("override_rule_count", log.getOverrideRuleCount());
		out.put("pair_count", log.getPairCount());
		out.put("skipped_count", log.getSkippedCount());
		out.put("error_detail", log.getErrorDetail());
		out.put("updated", log.getUpdated());
		return out;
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
