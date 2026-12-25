package cn.shopex.ecshopx.orders.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.orders.service.remarkpreset.OrderRemarkPresetAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理端-订单备注预设", description = "订单备注预设维护与下拉选项")
@AdminAuth
@DingoResponse(unauthorized = true)
@RestController
@RequestMapping("/api/v1/order/remark-presets")
public class OrderRemarkPresetController {

	private final OrderRemarkPresetAdminService service;
	private final LangueProperties langueProperties;

	public OrderRemarkPresetController(
			OrderRemarkPresetAdminService service, LangueProperties langueProperties) {
		this.service = service;
		this.langueProperties = langueProperties;
	}

	@Operation(summary = "订单备注预设分页列表")
	@Activated(routeAlias = "order.remark.presets.list")
	@GetMapping(value = "", name = "订单备注预设列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> list(
			@RequestParam(value = "content", required = false) String content,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
			HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		String lang = RequestLangTag.current(langueProperties);
		return ApiResult.ok(service.list(companyId, content, page, pageSize, lang));
	}

	@Operation(summary = "订单备注预设下拉选项")
	@Activated(routeAlias = "order.remark.presets.options")
	@GetMapping(value = "/options", name = "订单备注预设选项", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<List<Map<String, Object>>> options(HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		String lang = RequestLangTag.current(langueProperties);
		return ApiResult.ok(service.options(companyId, lang));
	}

	@Operation(summary = "新增订单备注预设")
	@ShopLog
	@Activated(routeAlias = "order.remark.presets.create")
	@PostMapping(value = "", name = "新增订单备注预设", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> create(
			@FlexibleBody(required = false) Map<String, Object> body, HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> merged = mergeParams(request, body);
		String content = merged.get("content") == null ? "" : String.valueOf(merged.get("content"));
		String lang = RequestLangTag.current(langueProperties);
		return ApiResult.ok(service.create(companyId, content, lang));
	}

	@Operation(summary = "编辑订单备注预设")
	@ShopLog
	@Activated(routeAlias = "order.remark.presets.update")
	@PutMapping(value = "/{id}", name = "编辑订单备注预设", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> update(
			@PathVariable("id") long id,
			@FlexibleBody(required = false) Map<String, Object> body,
			HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> merged = mergeParams(request, body);
		String content = merged.get("content") == null ? "" : String.valueOf(merged.get("content"));
		String lang = RequestLangTag.current(langueProperties);
		return ApiResult.ok(service.update(companyId, id, content, lang));
	}

	@Operation(summary = "删除订单备注预设")
	@ShopLog
	@Activated(routeAlias = "order.remark.presets.delete")
	@DeleteMapping(value = "/{id}", name = "删除订单备注预设", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> delete(
			@PathVariable("id") long id, HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(service.delete(companyId, id));
	}

	@Operation(summary = "调整订单备注预设顺序")
	@ShopLog
	@Activated(routeAlias = "order.remark.presets.move")
	@PutMapping(value = "/{id}/move", name = "调整订单备注预设顺序", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> move(
			@PathVariable("id") long id,
			@FlexibleBody(required = false) Map<String, Object> body,
			HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> merged = mergeParams(request, body);
		String direction =
				merged.get("direction") == null ? "" : String.valueOf(merged.get("direction"));
		return ApiResult.ok(service.move(companyId, id, direction));
	}

	private static Map<String, Object> mergeParams(
			HttpServletRequest request, Map<String, Object> body) {
		Map<String, Object> merged =
				new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		return merged;
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> jwt)) {
			throw new UnauthorizedException("未登录");
		}
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			long companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
			if (companyId <= 0L) {
				throw new UnauthorizedException("未登录");
			}
			return companyId;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}