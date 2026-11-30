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
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.distribution.api.admin.v1.dto.SetDistributionConfigRequest;
import cn.shopex.ecshopx.distribution.service.DistributionConfigRedisReadService;
import cn.shopex.ecshopx.distribution.service.DistributionConfigSetService;
import cn.shopex.ecshopx.distribution.service.DistributionStoreEntryRuleRedisService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionConfigGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionConfigGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionConfigInRuleGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionConfigInRuleSaveBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionConfigInRuleSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionConfigSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionConfigSetBodyDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-分销分润配置", description = "分润配置与店铺进店规格读取/保存（distribution config）")
@RestController("distributionAdminV1DistributionConfig")
@RequestMapping("/api/v1")
public class DistributionConfigController {

	private final DistributionConfigRedisReadService distributionConfigRedisReadService;
	private final DistributionConfigSetService distributionConfigSetService;
	private final DistributionStoreEntryRuleRedisService distributionStoreEntryRuleRedisService;

	public DistributionConfigController(
			DistributionConfigRedisReadService distributionConfigRedisReadService,
			DistributionConfigSetService distributionConfigSetService,
			DistributionStoreEntryRuleRedisService distributionStoreEntryRuleRedisService) {
		this.distributionConfigRedisReadService = distributionConfigRedisReadService;
		this.distributionConfigSetService = distributionConfigSetService;
		this.distributionStoreEntryRuleRedisService = distributionStoreEntryRuleRedisService;
	}

	@Operation(
			summary = "获取分润配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → badRequest=DINGO_422 → 200 嵌入 422「company_id 无效」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 company_id + distributor"
							+ "（默认 6 键 show/distributor/seller/popularize_seller/distributor_seller/plan_limit_time 缺省 0；Redis 深合并可覆盖/追加键）。"
							+ "无入参。只读，无副作用（ShopLogInterceptor 跳过 GET）。无嵌入 403（本端点不做激活/路由校验）。"
							+ "@Activated(distribution.config.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.config.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 company_id + distributor（6 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（company_id 无效）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionConfigGetSuccessEnvelopeDoc.class,
													DistributionConfigGetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "分润配置（data 2 键 + distributor 6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,"
															+ "\"distributor\":{\"show\":0,\"distributor\":0,\"seller\":0,"
															+ "\"popularize_seller\":0,\"distributor_seller\":0,\"plan_limit_time\":0}}}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.config.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.config.get")
	@GetMapping(value = "/distribution/config", name = "获取分润配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getConfig(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Map<String, Object> data = distributionConfigRedisReadService.getMergedDistributionConfig(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存分润配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → 嵌入 422「company_id 无效」。"
							+ "请求体 distributor 6 键均必填（服务校验，缺失 → BadRequestException → badRequest=DINGO_422 → 嵌入 422："
							+ "是否开启分润配置 / 拉新店铺分润配置必填 / 拉新导购分润配置必填 / 推广导购分润配置必填 / 门店开单分润配置必填 / 结算时间必填）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 company_id + distributor（保存后回读，6 键）。"
							+ "副作用：写 Redis distribution:config:{sha1(companyId)} + 按 popularize_seller 比例应用默认商品分润。"
							+ "DTO 无 bean-validation 注解，@Valid 不产生字段约束（无真实 422 校验形态）。"
							+ "@Activated(distribution.config.save) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.config.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(implementation = DistributionConfigSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save",
															summary = "保存分润配置（distributor 6 键必填）",
															value =
																	"{\"distributor\":{\"show\":1,\"distributor\":5,\"seller\":5,"
																			+ "\"popularize_seller\":5,\"distributor_seller\":5,\"plan_limit_time\":7}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 company_id + distributor（6 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（company_id 无效 / 是否开启分润配置 /"
								+ " 拉新店铺分润配置必填 / 拉新导购分润配置必填 / 推广导购分润配置必填 / 门店开单分润配置必填 / 结算时间必填）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionConfigGetSuccessEnvelopeDoc.class,
													DistributionConfigSetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 2 键 + distributor 6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,"
															+ "\"distributor\":{\"show\":1,\"distributor\":5,\"seller\":5,"
															+ "\"popularize_seller\":5,\"distributor_seller\":5,\"plan_limit_time\":7}}}"),
									@ExampleObject(
											name = "fail-show",
											summary = "show 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"是否开启分润配置\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.config.save】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.config.save")
	@PostMapping(value = "/distribution/config", name = "保存分润配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> setConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @Valid @FlexibleBody SetDistributionConfigRequest body) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Map<String, Object> data = distributionConfigSetService.setConfig(companyId, body);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取店铺进店规格",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → badRequest=DINGO_422 → 200 嵌入 422「company_id 无效」。"
							+ "无入参（仅 JWT）。**成功为标准 ApiResult {code:200,msg:success,data}**，data=进店规格："
							+ "保存态 8 键（distributor_code/shop_assistant/shop_white/shop_assistant_pro/shop_lbs/radio_type/default_shop/intro_page）；"
							+ "默认态 7 键（**无 shop_lbs**，各 block status Boolean、sort/express_time Integer，缺省 sort 1/2/3/4、radio_type=1、default_shop=0、intro_page=\"\"）。"
							+ "副作用：读 Redis distribution:config:inRule:{sha1(companyId)}；空/null/解析失败 → 默认形态并回写 Redis"
							+ "（DataAccessException → ResourceException「服务暂不可用」→ resource=DINGO → 200 嵌入 422）。"
							+ "本方法无 @Activated（不做激活/路由校验，无嵌入 403/500+code）。",
			operationId = "distribution.config.inrule.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=进店规格（保存态 8 键 / 默认态 7 键，无 shop_lbs）。"
								+ "失败也走 HTTP 200：data.status_code=422（company_id 无效 / 服务暂不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionConfigInRuleGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-saved",
											summary = "保存态（8 键，含 shop_lbs）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"distributor_code\":{\"status\":true,\"sort\":1},"
															+ "\"shop_assistant\":{\"status\":false,\"express_time\":0,\"sort\":2},"
															+ "\"shop_white\":{\"status\":false,\"sort\":3},"
															+ "\"shop_assistant_pro\":{\"status\":true,\"sort\":4},"
															+ "\"shop_lbs\":false,\"radio_type\":1,\"default_shop\":0,\"intro_page\":\"\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "默认态（7 键，无 shop_lbs）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"distributor_code\":{\"status\":true,\"sort\":1},"
															+ "\"shop_assistant\":{\"status\":false,\"express_time\":0,\"sort\":2},"
															+ "\"shop_white\":{\"status\":false,\"sort\":3},"
															+ "\"shop_assistant_pro\":{\"status\":true,\"sort\":4},"
															+ "\"radio_type\":1,\"default_shop\":0,\"intro_page\":\"\"}}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 不可用（嵌入 422）",
											value = "{\"data\":{\"message\":\"服务暂不可用\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "本端点不做激活/路由校验，无嵌入 403。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "JSON 序列化 IllegalStateException/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/distributor/config/inRule", name = "获取店铺进店规格")
	public ResponseEntity<ApiResult<Map<String, Object>>> getInRule(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Map<String, Object> data = distributionStoreEntryRuleRedisService.getInRule(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存店铺进店规格",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → badRequest=DINGO_422 → 200 嵌入 422「company_id 无效」。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：4 嵌套块 distributor_code/shop_assistant/shop_white/shop_assistant_pro **必填**"
							+ "（requireNestedMap：缺失 → 200 嵌入 422「缺少 X」；非对象 →「X 格式错误，应为对象」）；块内 status/sort/express_time 宽松强制"
							+ "（status 接受 Boolean/「true」字符串，sort/express_time 接受数字/数字字符串，缺省 sort 1/2/3/4、express_time 0）；"
							+ "shop_lbs/radio_type/default_shop/intro_page 可选（缺省 false/0/0/\"\"）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键（归一化 payload，含 shop_lbs）。"
							+ "副作用：写 Redis distribution:config:inRule:{sha1(companyId)}；DataAccessException → ResourceException「服务暂不可用」"
							+ "→ resource=DINGO → 200 嵌入 422。本方法无 @Activated。",
			operationId = "distribution.config.inrule.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存进店规格（@FlexibleBody；4 嵌套块必填，4 标量可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionConfigInRuleSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															summary = "保存进店规格（8 键）",
															value =
																	"{\"distributor_code\":{\"status\":true,\"sort\":1},"
																			+ "\"shop_assistant\":{\"status\":false,\"express_time\":0,\"sort\":2},"
																			+ "\"shop_white\":{\"status\":false,\"sort\":3},"
																			+ "\"shop_assistant_pro\":{\"status\":true,\"sort\":4},"
																			+ "\"shop_lbs\":false,\"radio_type\":1,\"default_shop\":0,\"intro_page\":\"\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键（归一化进店规格，含 shop_lbs）。"
								+ "失败也走 HTTP 200：data.status_code=422（company_id 无效 / 缺少 X / X 格式错误，应为对象 / 服务暂不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionConfigInRuleSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存后回读（data 8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"distributor_code\":{\"status\":true,\"sort\":1},"
															+ "\"shop_assistant\":{\"status\":false,\"express_time\":0,\"sort\":2},"
															+ "\"shop_white\":{\"status\":false,\"sort\":3},"
															+ "\"shop_assistant_pro\":{\"status\":true,\"sort\":4},"
															+ "\"shop_lbs\":false,\"radio_type\":1,\"default_shop\":0,\"intro_page\":\"\"}}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-missing-block",
											summary = "缺少必填块（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少 distributor_code\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-block-format",
											summary = "块非对象（嵌入 422）",
											value = "{\"data\":{\"message\":\"distributor_code 格式错误，应为对象\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 不可用（嵌入 422）",
											value = "{\"data\":{\"message\":\"服务暂不可用\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "本端点不做激活/路由校验，无嵌入 403。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "JSON 序列化 IllegalStateException/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/distributor/config/inRule", name = "保存店铺进店规格")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveInRule(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Map<String, Object> data = distributionStoreEntryRuleRedisService.saveInRule(companyId, body);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Map<String, Object> readOperatorJwtMap(HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		return toStringKeyMap(m);
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> m) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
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
