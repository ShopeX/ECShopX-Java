/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.service.ItemsAttributesCreateService;
import cn.shopex.ecshopx.goods.service.ItemsAttributesDeleteService;
import cn.shopex.ecshopx.goods.service.ItemsAttributesQueryService;
import cn.shopex.ecshopx.goods.service.ItemsAttributesUpdateService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsAttributesDeletePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsAttributesDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsAttributesUpdateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsAttributesUpdatePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsAttributesUpdateSuccessEnvelopeDoc;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-商品属性", description = "商品属性新增/列表/更新/删除（goods items attributes）")
@RestController("goodsAdminV1ItemsAttributes")
@RequestMapping("/api/v1/goods/attributes")
public class ItemsAttributesController {

	private static final String[] UPDATE_WHITELIST_KEYS = { "attribute_type", "attribute_category_id", "category_id", "attribute_name",
			"attribute_memo", "attribute_sort", "is_show", "image_url", "is_image" };

	private final ItemsAttributesCreateService itemsAttributesCreateService;
	private final ItemsAttributesUpdateService itemsAttributesUpdateService;
	private final ItemsAttributesDeleteService itemsAttributesDeleteService;
	private final ItemsAttributesQueryService itemsAttributesQueryService;
	private final ObjectMapper objectMapper;
	private final LangueProperties langueProperties;

	public ItemsAttributesController(ItemsAttributesCreateService itemsAttributesCreateService,
			ItemsAttributesUpdateService itemsAttributesUpdateService, ItemsAttributesDeleteService itemsAttributesDeleteService,
			ItemsAttributesQueryService itemsAttributesQueryService, ObjectMapper objectMapper,
			LangueProperties langueProperties) {
		this.itemsAttributesCreateService = itemsAttributesCreateService;
		this.itemsAttributesUpdateService = itemsAttributesUpdateService;
		this.itemsAttributesDeleteService = itemsAttributesDeleteService;
		this.itemsAttributesQueryService = itemsAttributesQueryService;
		this.objectMapper = objectMapper;
		this.langueProperties = langueProperties;
	}

	@Activated(routeAlias = "goods.attributes.add")
	@PostMapping(name = "新增属性")
	public ResponseEntity<ApiResult<Map<String, Object>>> addItemsAttributes(HttpServletRequest request,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long distributorIdFromJwt = readDistributorId(ud);

		Map<String, Object> input = mergeInputLikeFlexibleResolver(request, body);

		String countryCode = RequestCountryCode.resolve(langueProperties, input);

		Object nameObj = input.get("attribute_name");
		if (nameObj == null || !StringUtils.hasText(nameObj.toString().trim())) {
			throw new BadRequestException("请填写名称");
		}

		if (Objects.equals(stringValue(input.get("attribute_type")), "brand")) {
			input.put("distributor_id", distributorIdFromJwt);
		}
		input.put("company_id", companyId);

		normalizeAttributeValues(input);

		itemsAttributesCreateService.createAttr(companyId, input, countryCode);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static String stringValue(Object o) {
		return o == null ? null : o.toString();
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMapLikeResolver(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMapLikeResolver(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private void normalizeAttributeValues(Map<String, Object> input) {
		if (!input.containsKey("attribute_values")) {
			return;
		}
		Object val = input.get("attribute_values");
		if (val == null) {
			return;
		}
		if (val instanceof String s) {
			if (!StringUtils.hasText(s)) {
				return;
			}
			try {
				JsonNode node = objectMapper.readTree(s);
				if (!node.isArray()) {
					throw new BadRequestException("attribute_values 格式无效");
				}
				List<Map<String, Object>> out = new ArrayList<>();
				for (JsonNode el : node) {
					if (!el.isObject()) {
						throw new BadRequestException("attribute_values 格式无效");
					}
					out.add(objectMapper.convertValue(el, new TypeReference<Map<String, Object>>() {}));
				}
				input.put("attribute_values", out);
			} catch (JsonProcessingException e) {
				throw new BadRequestException("attribute_values 格式无效");
			}
			return;
		}
		if (val instanceof List<?> rawList) {
			List<Map<String, Object>> out = new ArrayList<>();
			for (Object o : rawList) {
				if (o instanceof Map<?, ?> m) {
					LinkedHashMap<String, Object> row = new LinkedHashMap<>();
					for (Map.Entry<?, ?> e : m.entrySet()) {
						row.put(String.valueOf(e.getKey()), e.getValue());
					}
					out.add(row);
				} else if (o != null) {
					try {
						out.add(objectMapper.convertValue(o, new TypeReference<Map<String, Object>>() {}));
					} catch (IllegalArgumentException ex) {
						throw new BadRequestException("attribute_values 格式无效");
					}
				} else {
					throw new BadRequestException("attribute_values 格式无效");
				}
			}
			input.put("attribute_values", out);
			return;
		}
		throw new BadRequestException("attribute_values 格式无效");
	}

	private static long readRequiredLong(Map<?, ?> ud, String key) {
		Object v = ud.get(key);
		if (v == null) {
			throw new BadRequestException(key + " 缺失或无效");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException(key + " 缺失或无效");
		}
	}

	private static long readDistributorId(Map<?, ?> ud) {
		Object v = ud.get("distributor_id");
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException("distributor_id 无效");
		}
	}

	@Operation(
			summary = "更新属性",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」；company_id 缺失/非数字 → 「company_id 缺失或无效」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "path 参数 attribute_id 非数字 → 真实 400「attribute_id 无效」。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：JSON 时 query/form + body 合并（body 覆盖），非 JSON 取 form 映射；"
							+ "**白名单差量**：attribute_type/attribute_name/attribute_memo/attribute_sort/is_show/image_url/is_image + attribute_values（其余键忽略）。"
							+ "attribute_name 必填非空白 → 否则真实 400「请填写名称」；attribute_values 可为 JSON 字符串（须对象数组）或数组，"
							+ "格式非法 → 真实 400「attribute_values 格式无效」。"
							+ "业务失败（真实 422）：行不存在「更新的数据不存在」；brand 名称重复「品牌名称不能重复」（brand 跳过属性值处理）；"
							+ "非 brand 已有旧值但缺 attribute_values 键 → 真实 400「attribute_values 不能为空」；>60 行「参数或规格值不能超过60个」；"
							+ "空列表且 is_show=\"true\"「请添加参数或者规格值」；行值空白「参数值不能为空」；删除旧值有关联商品「数值有关联商品，请先处理关联的商品」；"
							+ "新增无 id「创建属性值失败」。属性值差量：带 attribute_value_id 更新、无则新增、旧值不在列表删除；trim 重复跳过。"
							+ "country_code 可选（多语言切片同步，缺省回落请求语种/zh-CN）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：UPDATE items_attributes + 多语言同步；属性值 DELETE/UPDATE/INSERT（TransactionTemplate）+ 多语言。"
							+ "@Activated(goods.attributes.update) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.attributes.update】」/「未激活」）。",
			operationId = "goods.attributes.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新属性入参（@FlexibleBody；attribute_name 必填；白名单 7 键 + attribute_values 差量；country_code 可选；JSON 时同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsAttributesUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"attribute_name\":\"颜色\",\"attribute_type\":\"spec\",\"is_show\":\"true\","
																			+ "\"attribute_values\":[{\"attribute_value_id\":1,\"attribute_value\":\"红色\"},"
																			+ "{\"attribute_value\":\"蓝色\"}],\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsAttributesUpdateSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "更新成功（data.status=true）",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——company_id 缺失或无效 / attribute_id 无效 /"
								+ " attribute_values 格式无效 / 请填写名称 / attribute_values 不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsAttributesUpdatePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-name",
											value = "{\"code\":400,\"msg\":\"请填写名称\"}"),
									@ExampleObject(
											name = "fail-values-required",
											value = "{\"code\":400,\"msg\":\"attribute_values 不能为空\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsAttributesUpdatePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——更新的数据不存在 / 品牌名称不能重复 /"
								+ " 参数或规格值不能超过60个 / 请添加参数或者规格值 / 数值有关联商品，请先处理关联的商品 / 参数值不能为空 / 创建属性值失败；"
								+ "@Activated(goods.attributes.update) 失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsAttributesUpdatePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-not-found",
											value = "{\"code\":422,\"msg\":\"更新的数据不存在\"}"),
									@ExampleObject(
											name = "fail-brand-duplicate",
											value = "{\"code\":422,\"msg\":\"品牌名称不能重复\"}"),
									@ExampleObject(
											name = "fail-value-associated",
											value = "{\"code\":422,\"msg\":\"数值有关联商品，请先处理关联的商品\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.attributes.update】\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.attributes.update")
	@PutMapping(value = "/{attribute_id}", name = "更新属性")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateItemsAttributes(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "属性主键 ID（必填；trim 后须可解析为 long，否则真实 HTTP 400「attribute_id 无效」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("attribute_id") String attributeIdStr,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");

		long attributeId;
		try {
			attributeId = Long.parseLong(attributeIdStr.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("attribute_id 无效");
		}

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		if (merged.containsKey("attribute_values")) {
			normalizeAttributeValues(merged);
		}

		Map<String, Object> input = new LinkedHashMap<>();
		for (String k : UPDATE_WHITELIST_KEYS) {
			if (merged.containsKey(k)) {
				input.put(k, merged.get(k));
			}
		}
		if (merged.containsKey("attribute_values")) {
			input.put("attribute_values", merged.get("attribute_values"));
		}

		String countryCode = RequestCountryCode.resolve(langueProperties, merged);

		Object nameObj = input.get("attribute_name");
		if (nameObj == null || !StringUtils.hasText(nameObj.toString().trim())) {
			throw new BadRequestException("请填写名称");
		}

		itemsAttributesUpdateService.updateAttr(companyId, attributeId, input, countryCode);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Activated(routeAlias = "goods.attributes.list")
	@GetMapping(name = "属性列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsAttrList(HttpServletRequest request,
			@RequestParam(name = "attribute_type", required = false) String attributeType,
			@RequestParam(name = "is_show", required = false) String isShow,
			@RequestParam(name = "page") int page, @RequestParam(name = "pageSize") int pageSize,
			@RequestParam(name = "attribute_name", required = false) String attributeName,
			@RequestParam(name = "attribute_ids", required = false) String[] attributeIdsParam,
			@RequestParam(name = "distributor_id", required = false) String distributorIdQuery,
			@RequestParam(name = "attribute_category_id", required = false) Long attributeCategoryId,
			@RequestParam(name = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long jwtDistributorId = readDistributorId(ud);
		List<Long> attributeIdsParsed = parseAttributeIds(attributeIdsParam);
		Map<String, Object> data = itemsAttributesQueryService.getAttrList(companyId, jwtDistributorId, attributeType, isShow,
				attributeName, attributeIdsParsed, distributorIdQuery, attributeCategoryId, page, pageSize, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static List<Long> parseAttributeIds(String[] attributeIdsParam) {
		if (attributeIdsParam == null || attributeIdsParam.length == 0) {
			return null;
		}
		List<Long> out = new ArrayList<>();
		for (String raw : attributeIdsParam) {
			if (!StringUtils.hasText(raw)) {
				continue;
			}
			for (String part : raw.split(",")) {
				String t = part.trim();
				if (t.isEmpty()) {
					continue;
				}
				try {
					out.add(Long.parseLong(t));
				} catch (NumberFormatException e) {
					throw new BadRequestException("attribute_ids 无效");
				}
			}
		}
		return out.isEmpty() ? null : out;
	}

	@Operation(
			summary = "删除属性",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」；company_id 缺失/非数字 → BadRequestException「company_id 缺失或无效」。"
							+ "**本 Controller 无类级 @DingoResponse：上述失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（401/400，无 data）**。"
							+ "path 参数 attribute_id：Long.parseLong 失败 → 按 0 处理（不报错）。"
							+ "删除前校验关联：存在关联普通商品 → ResourceException「有关联商品，请先处理关联的商品」；"
							+ "存在关联积分商城商品 → 「有关联积分商城商品，请先处理关联的积分商城商品」；删除运行时异常 → 「删除失败」"
							+ "（均**真实 HTTP 422** 标准 ApiResult）。**无行数检查，幂等**：无匹配行也返回 status:true。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用（事务）：DELETE items_attributes 与 items_attribute_values（company_id + attribute_id）。"
							+ "@Activated(goods.attributes.delete) 失败 → ResourceException 走默认分支 → **真实 HTTP 422 plain**"
							+ "（msg 如「您没有操作权限【goods.attributes.delete】」/「未激活」；嵌入 500+业务码不体现在 HTTP/信封）。",
			operationId = "goods.attributes.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（无匹配行也幂等 true）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsAttributesDeleteSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "删除成功（data.status=true）",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：JWT company_id 缺失/非数字 → 标准 ApiResult（无 data），msg=「company_id 缺失或无效」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsAttributesDeletePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-company",
												value = "{\"code\":400,\"msg\":\"company_id 缺失或无效\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsAttributesDeletePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——有关联商品，请先处理关联的商品 /"
								+ " 有关联积分商城商品，请先处理关联的积分商城商品 / 删除失败；"
								+ "@Activated(goods.attributes.delete) 失败亦走此形态（msg 如「您没有操作权限【goods.attributes.delete】」/「未激活」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsAttributesDeletePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-associated-items",
											value = "{\"code\":422,\"msg\":\"有关联商品，请先处理关联的商品\"}"),
									@ExampleObject(
											name = "fail-pointsmall",
											value = "{\"code\":422,\"msg\":\"有关联积分商城商品，请先处理关联的积分商城商品\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.attributes.delete】\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获运行时异常也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.attributes.delete")
	@DeleteMapping(value = "/{attribute_id}", name = "删除属性")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteItemsAttributes(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "属性主键 ID（非数字按 0 处理，不报错；无匹配行幂等返回 status:true）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("attribute_id") String attributeIdStr) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long attributeId;
		try {
			attributeId = Long.parseLong(attributeIdStr.trim());
		} catch (NumberFormatException e) {
			attributeId = 0L;
		}
		itemsAttributesDeleteService.deleteAttr(companyId, attributeId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
