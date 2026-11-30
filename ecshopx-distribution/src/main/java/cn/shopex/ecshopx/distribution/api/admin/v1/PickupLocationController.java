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

package cn.shopex.ecshopx.distribution.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.ActivatedRequestAttributes;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.distribution.api.admin.v1.dto.CancelRelDistributorRequest;
import cn.shopex.ecshopx.distribution.api.admin.v1.dto.CreatePickupLocationRequest;
import cn.shopex.ecshopx.distribution.api.admin.v1.dto.RelDistributorRequest;
import cn.shopex.ecshopx.distribution.api.admin.v1.dto.CreatePickupLocationRequestValidator;
import cn.shopex.ecshopx.distribution.service.PickupLocationCreateService;
import cn.shopex.ecshopx.distribution.service.PickupLocationListService;
import cn.shopex.ecshopx.distribution.service.PickupLocationRelDistributorService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Validator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationUpdateBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationRelActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationRelBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationRelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationCancelRelActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationCancelRelBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPickupLocationCancelRelSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-自提点", description = "自提点增删改查/关联店铺（distribution pickup location）")
@RestController("distributionAdminV1PickupLocation")
@RequestMapping("/api/v1/pickuplocation")
public class PickupLocationController {

	private final PickupLocationCreateService pickupLocationCreateService;

	private final PickupLocationRelDistributorService pickupLocationRelDistributorService;

	private final PickupLocationListService pickupLocationListService;

	private final MessageSource messageSource;

	private final Validator validator;
	private final LangueProperties langueProperties;

	public PickupLocationController(
			PickupLocationCreateService pickupLocationCreateService,
			PickupLocationRelDistributorService pickupLocationRelDistributorService,
			PickupLocationListService pickupLocationListService,
			MessageSource messageSource,
			Validator validator,
			LangueProperties langueProperties) {
		this.pickupLocationCreateService = pickupLocationCreateService;
		this.pickupLocationRelDistributorService = pickupLocationRelDistributorService;
		this.pickupLocationListService = pickupLocationListService;
		this.messageSource = messageSource;
		this.validator = validator;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "获取自提点列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "GET query（全可选）：page（默认 1）/pageSize（默认 20，蛇形 page_size 别名）、name/address 模糊、province/city/area 精确、"
							+ "rel_distributor_id（关联店铺过滤）、distributor_id（店铺范围）。"
							+ "店铺范围：distributor 传 rel 按关联查（强制当前登录店铺）、未传按当前店铺自建；平台端传 rel 按 rel、未传仅总部自建（distributor_id=0）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）/list（自提点行 18 键 + 附加 rel_distributor_name）。"
							+ "只读查询。@Activated(pickuplocation.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.pickuplocation.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 18 键 + rel_distributor_name）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionPickupLocationListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionPickupLocationListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,"
															+ "\"distributor_id\":0,\"rel_distributor_id\":1,\"name\":\"示例自提点\",\"rel_distributor_name\":\"示例店铺\","
															+ "\"workdays\":[\"1\",\"2\",\"3\",\"4\",\"5\"],\"created\":1700000000,\"updated\":1700000000}]}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pickuplocation.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "pickuplocation.list.get")
	@GetMapping(value = "/list", name = "获取自提点列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPickupLocationList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
					description = "页码（默认 1）", schema = @Schema(type = "string"), example = "1")
					@RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
					description = "每页条数（默认 20）", schema = @Schema(type = "string"), example = "20")
					@RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
					description = "pageSize 的蛇形别名（pageSize 缺省时生效）", schema = @Schema(type = "string"))
					@RequestParam(value = "page_size", required = false) String pageSizeSnakeRaw,
			@Parameter(in = ParameterIn.QUERY, name = "name", required = false,
					description = "自提点名称模糊过滤", schema = @Schema(type = "string"), example = "示例")
					@RequestParam(value = "name", required = false) String name,
			@Parameter(in = ParameterIn.QUERY, name = "province", required = false,
					description = "省精确过滤", schema = @Schema(type = "string"), example = "广东")
					@RequestParam(value = "province", required = false) String province,
			@Parameter(in = ParameterIn.QUERY, name = "city", required = false,
					description = "市精确过滤", schema = @Schema(type = "string"), example = "深圳")
					@RequestParam(value = "city", required = false) String city,
			@Parameter(in = ParameterIn.QUERY, name = "area", required = false,
					description = "区精确过滤", schema = @Schema(type = "string"), example = "南山区")
					@RequestParam(value = "area", required = false) String area,
			@Parameter(in = ParameterIn.QUERY, name = "address", required = false,
					description = "地址模糊过滤", schema = @Schema(type = "string"), example = "示例路")
					@RequestParam(value = "address", required = false) String address,
			@Parameter(in = ParameterIn.QUERY, name = "rel_distributor_id", required = false,
					description = "关联店铺 ID 过滤（>0 按关联查）", schema = @Schema(type = "string"), example = "1")
					@RequestParam(value = "rel_distributor_id", required = false) String relDistributorIdRaw,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "店铺 ID（店铺范围；缺省取 @Activated 注入）", schema = @Schema(type = "string"), example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorIdParam) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Object opType = jwt.get("operator_type");
		String operatorType = opType == null ? "" : String.valueOf(opType);

		String pageSizeEffective =
				StringUtils.hasText(pageSizeRaw) ? pageSizeRaw : pageSizeSnakeRaw;
		String effectiveDistributorId = resolveDistributorIdParam(request, distributorIdParam);
		Map<String, Object> data =
				pickupLocationListService.getPickupLocationList(
						companyId,
						operatorType,
						effectiveDistributorId,
						pageRaw,
						pageSizeEffective,
						name,
						province,
						city,
						area,
						address,
						relDistributorIdRaw,
						RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取自提点详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "路径 id（路由正则 [0-9]+，springdoc 输出 /{id}）：空白 → 422「自提点id必填」；≤0 → 422「自提点id参数格式不正确」。"
							+ "query distributor_id（可选；distributor 操作员非数字 → 422「店铺参数格式不正确」；缺省时取 @Activated 注入或 null）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 两形态：命中 → 自提点行（18 键）；未命中 → []（空数组，非错误）。"
							+ "只读查询。@Activated(pickuplocation.info.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.pickuplocation.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 命中 → 自提点行（18 键）/未命中 → []。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 无效 / 自提点id必填 / 自提点id参数格式不正确 / 店铺参数格式不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionPickupLocationInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionPickupLocationInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-row",
											summary = "命中自提点（data 18 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"rel_distributor_id\":0,\"name\":\"示例自提点\",\"contract_phone\":\"13800000000\","
															+ "\"workdays\":[\"1\",\"2\",\"3\",\"4\",\"5\"],\"wait_pickup_days\":\"0\",\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未命中自提点（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-id",
											summary = "自提点 id 格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"自提点id参数格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pickuplocation.info.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "pickuplocation.info.get")
	@GetMapping(value = "/{id:[0-9]+}", name = "获取自提点详情")
	public ResponseEntity<ApiResult<Object>> getPickupLocationInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "id",
							required = true,
							description = "自提点 ID（路由正则 [0-9]+；空白 → 422「自提点id必填」；≤0 → 422「自提点id参数格式不正确」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("id") String id,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "distributor_id",
							required = false,
							description = "店铺 ID（可选；distributor 操作员非数字 → 422「店铺参数格式不正确」；缺省取 @Activated 注入）",
							schema = @Schema(type = "string"),
							example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorIdParam) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Object opType = jwt.get("operator_type");
		String operatorType = opType == null ? "" : String.valueOf(opType);

		long pickupLocationId = parsePositivePickupLocationIdFromPath(id);
		String effectiveDistributorId = resolveDistributorIdParam(request, distributorIdParam);
		Object payload =
				pickupLocationListService.getPickupLocationInfo(
						companyId, operatorType, effectiveDistributorId, pickupLocationId);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@DataPass
	@Activated(routeAlias = "pickuplocation.create")
	@PostMapping(name = "新增自提点")
	public ResponseEntity<ApiResult<Map<String, Object>>> createPickupLocation(
			HttpServletRequest request, @FlexibleBody CreatePickupLocationRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Object opType = jwt.get("operator_type");
		String operatorType = opType == null ? "" : String.valueOf(opType);

		CreatePickupLocationRequestValidator.validate(validator, body);

		if ("distributor".equals(operatorType) && body.getDistributorId() == null) {
			Object attrId = request.getAttribute(ActivatedRequestAttributes.DISTRIBUTOR_ID);
			if (attrId instanceof Number n && n.longValue() > 0L) {
				body.setDistributorId(n.longValue());
			}
		}

		Map<String, Object> data =
				pickupLocationCreateService.createPickupLocation(companyId, operatorType, body);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新自提点",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "请求体 @FlexibleBody CreatePickupLocationRequest（操作级 requestBody 声明，参数 hidden）：13 键，10 必填（Bean Validation 失败 → 200 嵌入 422 对应约束文案）。"
							+ "路径 id：空白 → 422「自提点id必填」；非数字/≤0 → 422「自提点id参数格式不正确」。query distributor_id（distributor 操作员非数字 → 422「店铺参数格式不正确」）。"
							+ "营业时间重复/重叠 → 422「营业时间重复或重叠」；自提点不存在/更新 0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即更新后的自提点行（18 键）。"
							+ "副作用：按 company_id + 店铺范围 + id 更新 distribution_pickup_location（含地理编码 lng/lat）。@Activated(pickuplocation.update) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.pickuplocation.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新自提点入参（CreatePickupLocationRequest；10 必填字段）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionPickupLocationUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"name\":\"示例自提点\",\"province\":\"广东\",\"city\":\"深圳\",\"area\":\"南山区\","
																			+ "\"address\":\"示例路 1 号\",\"contract_phone\":\"13800000000\","
																			+ "\"hours\":[[\"09:00\",\"18:00\"]],\"workdays\":[1,2,3,4,5],"
																			+ "\"wait_pickup_days\":\"0\",\"latest_pickup_time\":\"18:00\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即更新后的自提点行（18 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 无效 / 约束校验文案 / 自提点id必填 / 自提点id参数格式不正确 / 店铺参数格式不正确 / 营业时间重复或重叠 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionPickupLocationUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionPickupLocationUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 18 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"rel_distributor_id\":0,\"name\":\"示例自提点\",\"contract_phone\":\"13800000000\","
															+ "\"hours\":[[\"09:00\",\"18:00\"]],\"workdays\":[\"1\",\"2\",\"3\",\"4\",\"5\"],"
															+ "\"wait_pickup_days\":\"0\",\"latest_pickup_time\":\"18:00\",\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "自提点不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-hours",
											summary = "营业时间重叠（嵌入 422）",
											value = "{\"data\":{\"message\":\"营业时间重复或重叠\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pickuplocation.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/地理编码异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "pickuplocation.update")
	@PutMapping(value = "/{id}", name = "更新自提点")
	public ResponseEntity<ApiResult<Map<String, Object>>> updatePickupLocation(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "id",
							required = true,
							description = "自提点 ID（空白 → 422「自提点id必填」；非数字/≤0 → 422「自提点id参数格式不正确」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("id") String id,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "distributor_id",
							required = false,
							description = "店铺 ID（可选；distributor 操作员非数字 → 422「店铺参数格式不正确」；缺省取 @Activated 注入或 body.distributor_id）",
							schema = @Schema(type = "string"),
							example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorIdParam,
			@Parameter(hidden = true) @FlexibleBody CreatePickupLocationRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Object opType = jwt.get("operator_type");
		String operatorType = opType == null ? "" : String.valueOf(opType);

		CreatePickupLocationRequestValidator.validate(validator, body);

		long pickupLocationId = parsePositivePickupLocationIdFromPath(id);

		long distributorScopeId =
				resolveDistributorScopeIdForPickupLocationWrite(
						request, operatorType, distributorIdParam, body.getDistributorId());

		Map<String, Object> data =
				pickupLocationCreateService.updatePickupLocation(
						companyId, distributorScopeId, pickupLocationId, body);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除自提点",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "路径 id：空白/非数字/非正 → 视为无匹配主键，**仍返回 status:true**（不报客户端错误，区别于详情接口）；命中则按 company_id + 店铺范围 + id 删除（无存在性校验）。"
							+ "query distributor_id（可选；distributor 操作员非数字 → 422「店铺参数格式不正确」；缺省取 @Activated 注入或 null）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：删除 distribution_pickup_location 行。@Activated(pickuplocation.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.pickuplocation.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（无匹配主键也 true）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 无效 / 店铺参数格式不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionPickupLocationDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionPickupLocationDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pickuplocation.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "pickuplocation.delete")
	@DeleteMapping(value = "/{id}", name = "删除自提点")
	public ResponseEntity<ApiResult<Map<String, Object>>> delPickupLocation(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "id",
							required = true,
							description = "自提点 ID（空白/非数字/非正 → 视为无匹配主键，仍 status:true；命中则删除）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("id") String id,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "distributor_id",
							required = false,
							description = "店铺 ID（可选；distributor 操作员非数字 → 422「店铺参数格式不正确」；缺省取 @Activated 注入）",
							schema = @Schema(type = "string"),
							example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorIdParam) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Object opType = jwt.get("operator_type");
		String operatorType = opType == null ? "" : String.valueOf(opType);

		// Delete: blank, non-numeric, or non-positive path ids imply no matching primary key; respond with the
		// same success payload as a delete that affects zero rows (no client error for this path shape).
		OptionalLong pickupLocationId = tryParsePositivePickupLocationIdPathForDelete(id);
		if (pickupLocationId.isEmpty()) {
			Map<String, Object> data = new LinkedHashMap<>();
			data.put("status", Boolean.TRUE);
			return ResponseEntity.ok(ApiResult.ok(data));
		}
		String effectiveDistributorId = resolveDistributorIdParam(request, distributorIdParam);
		pickupLocationListService.delPickupLocation(
				companyId, operatorType, effectiveDistributorId, pickupLocationId.getAsLong());

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "自提点关联门店",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "请求体 @FlexibleBody RelDistributorRequest（操作级 requestBody 声明，参数 hidden）：id 必填（自提点 ID 列表，空/含 null → 422「自提点id必填」）；"
							+ "rel_distributor_id 必填（null → 422「店铺id必填」）；distributor_id 可选。query distributor_id（distributor 操作员非数字 → 422「店铺参数格式不正确」，优先于 body）。"
							+ "distributor 操作员店铺范围≠关联店铺 → 422「仅允许关联当前店铺」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：按 company_id + 店铺范围 + id 逐个更新 rel_distributor_id。@Activated(pickuplocation.reldistributor) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.pickuplocation.rel",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "自提点关联门店入参（RelDistributorRequest；id、rel_distributor_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionPickupLocationRelBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"id\":[1,2],\"rel_distributor_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 无效 / 自提点id必填 / 店铺id必填 / 店铺参数格式不正确 / 仅允许关联当前店铺）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionPickupLocationRelSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionPickupLocationRelActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "关联成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "仅允许关联当前店铺（嵌入 422）",
											value = "{\"data\":{\"message\":\"仅允许关联当前店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pickuplocation.reldistributor】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "pickuplocation.reldistributor")
	@PostMapping(value = "/reldistributor", name = "自提点关联门店")
	public ResponseEntity<ApiResult<Map<String, Object>>> relDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "distributor_id",
							required = false,
							description = "店铺 ID（可选；distributor 操作员非数字 → 422「店铺参数格式不正确」；优先于 body.distributor_id）",
							schema = @Schema(type = "string"),
							example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorIdParam,
			@Parameter(hidden = true) @FlexibleBody RelDistributorRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Object opType = jwt.get("operator_type");
		String operatorType = opType == null ? "" : String.valueOf(opType);

		long distributorScopeId = 0L;
		if ("distributor".equals(operatorType)) {
			Long distributorFromRequest = null;
			if (StringUtils.hasText(distributorIdParam)) {
				try {
					distributorFromRequest = Long.parseLong(distributorIdParam.trim());
				} catch (NumberFormatException ex) {
					throw new BadRequestException(
							messageSource.getMessage(
									"distribution.pickupLocation.relDistributor.invalidDistributorId",
									null,
									LocaleContextHolder.getLocale()));
				}
			} else if (body.getDistributorId() != null) {
				distributorFromRequest = body.getDistributorId();
			}
			distributorScopeId = distributorFromRequest != null ? distributorFromRequest : 0L;
		}

		List<Long> ids = body.getId();
		if (ids == null || ids.isEmpty()) {
			throw new BadRequestException("自提点id必填");
		}
		if (body.getRelDistributorId() == null) {
			throw new BadRequestException("店铺id必填");
		}
		if (ids.stream().anyMatch(Objects::isNull)) {
			throw new BadRequestException("自提点id必填");
		}

		long rel = body.getRelDistributorId();
		pickupLocationRelDistributorService.relDistributor(companyId, distributorScopeId, ids, rel);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "自提点取消关联门店",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "请求体 @FlexibleBody CancelRelDistributorRequest（操作级 requestBody 声明，参数 hidden）：id 必填（自提点 ID 列表，空/含 null → 422「自提点id必填」）；"
							+ "rel_distributor_id 必填（取消关联的店铺 ID 条件；null → 422「店铺id必填」）；distributor_id 可选。query distributor_id（distributor 操作员非数字 → 422「店铺参数格式不正确」，优先于 body）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：将匹配 company_id + 店铺范围 + id IN + rel_distributor_id 的行的 rel_distributor_id 置 0（无匹配也成功）。@Activated(pickuplocation.reldistributor.cancel) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.pickuplocation.rel.cancel",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "自提点取消关联门店入参（CancelRelDistributorRequest；id、rel_distributor_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionPickupLocationCancelRelBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"id\":[1,2],\"rel_distributor_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 无效 / 自提点id必填 / 店铺id必填 / 店铺参数格式不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionPickupLocationCancelRelSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionPickupLocationCancelRelActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "取消关联成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "自提点 id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"自提点id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pickuplocation.reldistributor.cancel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "pickuplocation.reldistributor.cancel")
	@PostMapping(value = "/reldistributor/cancel", name = "自提点取消关联门店")
	public ResponseEntity<ApiResult<Map<String, Object>>> cancelRelDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "distributor_id",
							required = false,
							description = "店铺 ID（可选；distributor 操作员非数字 → 422「店铺参数格式不正确」；优先于 body.distributor_id）",
							schema = @Schema(type = "string"),
							example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorIdParam,
			@Parameter(hidden = true) @FlexibleBody CancelRelDistributorRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Object opType = jwt.get("operator_type");
		String operatorType = opType == null ? "" : String.valueOf(opType);

		long distributorScopeId = 0L;
		if ("distributor".equals(operatorType)) {
			Long distributorFromRequest = null;
			if (StringUtils.hasText(distributorIdParam)) {
				try {
					distributorFromRequest = Long.parseLong(distributorIdParam.trim());
				} catch (NumberFormatException ex) {
					throw new BadRequestException(
							messageSource.getMessage(
									"distribution.pickupLocation.relDistributor.invalidDistributorId",
									null,
									LocaleContextHolder.getLocale()));
				}
			} else if (body.getDistributorId() != null) {
				distributorFromRequest = body.getDistributorId();
			}
			distributorScopeId = distributorFromRequest != null ? distributorFromRequest : 0L;
		}

		List<Long> ids = body.getId();
		if (ids == null || ids.isEmpty()) {
			throw new BadRequestException("自提点id必填");
		}
		if (body.getRelDistributorId() == null) {
			throw new BadRequestException("店铺id必填");
		}
		if (ids.stream().anyMatch(Objects::isNull)) {
			throw new BadRequestException("自提点id必填");
		}

		long rel = body.getRelDistributorId();
		pickupLocationRelDistributorService.cancelRelDistributor(companyId, distributorScopeId, ids, rel);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String resolveDistributorIdParam(HttpServletRequest request, String queryParam) {
		if (StringUtils.hasText(queryParam)) {
			return queryParam;
		}
		Object attrId = request.getAttribute(ActivatedRequestAttributes.DISTRIBUTOR_ID);
		if (attrId != null) {
			return String.valueOf(attrId);
		}
		return null;
	}

	private long resolveDistributorScopeIdForPickupLocationWrite(
			HttpServletRequest request,
			String operatorType,
			String distributorIdParam,
			Long bodyDistributorId) {
		if (!"distributor".equals(operatorType)) {
			return 0L;
		}
		String effective = resolveDistributorIdParam(request, distributorIdParam);
		if (StringUtils.hasText(effective)) {
			try {
				return Long.parseLong(effective.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(
						messageSource.getMessage(
								"distribution.pickupLocation.relDistributor.invalidDistributorId",
								null,
								LocaleContextHolder.getLocale()));
			}
		}
		if (bodyDistributorId != null) {
			return bodyDistributorId;
		}
		return 0L;
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> m) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
	}

	/**
	 * DELETE-only path id parsing: blank, unparsable, or non-positive values are treated as no matching primary
	 * key, so callers can short-circuit to the same success response as a zero-row delete.
	 */
	private static OptionalLong tryParsePositivePickupLocationIdPathForDelete(String id) {
		if (!StringUtils.hasText(id)) {
			return OptionalLong.empty();
		}
		try {
			long v = Long.parseLong(id.trim());
			if (v <= 0L) {
				return OptionalLong.empty();
			}
			return OptionalLong.of(v);
		} catch (NumberFormatException ex) {
			return OptionalLong.empty();
		}
	}

	private long parsePositivePickupLocationIdFromPath(String id) {
		if (!StringUtils.hasText(id)) {
			throw new BadRequestException("自提点id必填");
		}
		long v;
		try {
			v = Long.parseLong(id.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException(
					messageSource.getMessage(
							"distribution.pickupLocation.invalidPickupLocationId",
							null,
							LocaleContextHolder.getLocale()));
		}
		if (v <= 0L) {
			throw new BadRequestException(
					messageSource.getMessage(
							"distribution.pickupLocation.invalidPickupLocationId",
							null,
							LocaleContextHolder.getLocale()));
		}
		return v;
	}

	private static long parsePositiveLongClaim(Map<String, Object> jwt, String key, String invalidMsg) {
		Object cid = jwt.get(key);
		if (cid == null) {
			throw new BadRequestException(invalidMsg);
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException(invalidMsg);
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		}
		if (result <= 0L) {
			throw new BadRequestException(invalidMsg);
		}
		return result;
	}
}
