package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleAdminRequestGate;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleOverrideService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门店+商品库存覆盖规则（ECX-11185，F-233）：
 *
 * <ul>
 *   <li>GET /override/effective — 按（门店， 商品）读生效规则与来源（AC-001）
 *   <li>GET /override/list、GET /override/detail — admin 管理与弹窗回显
 *   <li>POST /override/save — 新建/乐观锁编辑；编辑移出商品（移空删规则）即恢复全局语义（AC-006）
 *   <li>DELETE /override/{id} — 整条删除（含全商品规则），全部关联对恢复读全局（AC-006）
 * </ul>
 *
 * <p>冲突校验（AC-003/004/005）按同门店 (门店, SPU) 或全商品覆盖报「设置重复」；版本并发（AC-007）与 11183 全局规则同口径。
 */
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("goodsAdminV1InventoryRuleOverride")
@RequestMapping("/api/v1/goods/inventory-rule/override")
public class InventoryRuleOverrideAdminController {

	private final InventoryRuleOverrideService overrideService;

	private final InventoryRuleAdminRequestGate requestGate;

	public InventoryRuleOverrideAdminController(
			InventoryRuleOverrideService overrideService, InventoryRuleAdminRequestGate requestGate) {
		this.overrideService = overrideService;
		this.requestGate = requestGate;
	}

	@Activated(routeAlias = "goods.inventory.rule.override.effective")
	@GetMapping(value = "/effective", name = "门店商品生效库存规则读取")
	public ResponseEntity<ApiResult<Map<String, Object>>> getEffectiveRule(
			HttpServletRequest request,
			@RequestParam(value = "distributor_id") long distributorId,
			@RequestParam(value = "item_id") long itemId) {
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(
				ApiResult.ok(overrideService.getEffectiveRule(companyId, distributorId, itemId)));
	}

	@Activated(routeAlias = "goods.inventory.rule.override.list")
	@GetMapping(value = "/list", name = "门店商品库存规则列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> listRules(
			HttpServletRequest request,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "page_size", defaultValue = "20") int pageSize) {
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(overrideService.listRules(companyId, page, pageSize)));
	}

	@Activated(routeAlias = "goods.inventory.rule.override.detail")
	@GetMapping(value = "/detail", name = "门店商品库存规则详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRuleDetail(
			HttpServletRequest request, @RequestParam(value = "rule_id") long ruleId) {
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(overrideService.getRuleDetail(companyId, ruleId)));
	}

	@Activated(routeAlias = "goods.inventory.rule.override.distributors")
	@GetMapping(value = "/distributors", name = "库存规则参与门店分页")
	public ResponseEntity<ApiResult<Map<String, Object>>> listRuleDistributors(
			HttpServletRequest request,
			@RequestParam(value = "rule_id") long ruleId,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "page_size", defaultValue = "20") int pageSize) {
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(
				ApiResult.ok(overrideService.listRuleDistributors(companyId, ruleId, page, pageSize)));
	}

	@Activated(routeAlias = "goods.inventory.rule.override.items")
	@GetMapping(value = "/items", name = "库存规则适用产品分页")
	public ResponseEntity<ApiResult<Map<String, Object>>> listRuleGoods(
			HttpServletRequest request,
			@RequestParam(value = "rule_id") long ruleId,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "page_size", defaultValue = "20") int pageSize,
			@RequestParam(value = "item_name", required = false) String itemName,
			@RequestParam(value = "goods_bn", required = false) String goodsBn) {
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(
				ApiResult.ok(overrideService.listRuleGoods(companyId, ruleId, page, pageSize, itemName, goodsBn)));
	}

	@Activated(routeAlias = "goods.inventory.rule.override.distributors.remove")
	@PostMapping(value = "/distributors/remove", name = "库存规则批量移出门店")
	public ResponseEntity<ApiResult<Map<String, Object>>> batchRemoveRuleDistributors(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		requestGate.assertCanSaveOverride(request, body);
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(overrideService.batchRemoveRuleDistributors(companyId, body)));
	}

	@Activated(routeAlias = "goods.inventory.rule.override.goods.remove")
	@PostMapping(value = "/goods/remove", name = "库存规则批量移出产品")
	public ResponseEntity<ApiResult<Map<String, Object>>> batchRemoveRuleGoods(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		requestGate.assertCanSaveOverride(request, body);
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(overrideService.batchRemoveRuleGoods(companyId, body)));
	}

	@Activated(routeAlias = "goods.inventory.rule.override.save")
	@PostMapping(value = "/save", name = "门店商品库存规则保存")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveRule(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		requestGate.assertCanSaveOverride(request, body);
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(overrideService.saveRule(companyId, body)));
	}

	@Activated(routeAlias = "goods.inventory.rule.override.delete")
	@DeleteMapping(value = "/{ruleId}", name = "门店商品库存规则删除")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteRule(
			HttpServletRequest request, @PathVariable("ruleId") long ruleId) {
		requestGate.assertCanDeleteOverride(request);
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(overrideService.deleteRule(companyId, ruleId)));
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
