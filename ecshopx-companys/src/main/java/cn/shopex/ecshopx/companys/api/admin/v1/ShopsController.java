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

package cn.shopex.ecshopx.companys.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsDetailGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsDetailGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsDetailGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetDefaultActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetDefaultBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetDefaultBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetDefaultSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetResourceActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetResourceBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetResourceBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetResourceSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetShopStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetShopStatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetShopStatusBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSetShopStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSettingSetBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSyncActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsSyncBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWxShopsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.setting.WxShopsSettingGetService;
import cn.shopex.ecshopx.companys.service.setting.WxShopsSettingSetService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsCreateService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsDeleteService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsSetDefaultService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsUpdateService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsSetResourceService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsDetailService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsJwtShopIdWhitelist;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsListService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsSetShopStatusService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsSyncService;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-微信门店", description = "微信门店（wxshops）增删改查、同步、默认/资源/状态设置")
@RestController("companysAdminV1Shops")
@RequestMapping("/api/v1/shops/wxshops")
public class ShopsController {

	/** 与 Dingo 411 错误响应对齐：必选门店参数缺失或无效时写入 {@code data.status_code}。 */
	private static final int WX_SHOP_ID_REQUIRED_DINGO_STATUS_CODE = 411;

	private static final int RESOURCE_ID_REQUIRED_DINGO_STATUS_CODE = 411;

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final WxShopsCreateService wxShopsCreateService;
	private final WxShopsUpdateService wxShopsUpdateService;
	private final WxShopsSetDefaultService wxShopsSetDefaultService;
	private final WxShopsSetResourceService wxShopsSetResourceService;
	private final WxShopsSetShopStatusService wxShopsSetShopStatusService;
	private final WxShopsSettingSetService wxShopsSettingSetService;
	private final WxShopsSettingGetService wxShopsSettingGetService;
	private final WxShopsListService wxShopsListService;
	private final WxShopsDetailService wxShopsDetailService;
	private final WxShopsJwtShopIdWhitelist wxShopsJwtShopIdWhitelist;
	private final WxShopsSyncService wxShopsSyncService;
	private final WxShopsDeleteService wxShopsDeleteService;
	private final ObjectMapper objectMapper;

	public ShopsController(
			WxShopsCreateService wxShopsCreateService,
			WxShopsUpdateService wxShopsUpdateService,
			WxShopsSetDefaultService wxShopsSetDefaultService,
			WxShopsSetResourceService wxShopsSetResourceService,
			WxShopsSetShopStatusService wxShopsSetShopStatusService,
			WxShopsSettingSetService wxShopsSettingSetService,
			WxShopsSettingGetService wxShopsSettingGetService,
			WxShopsListService wxShopsListService,
			WxShopsDetailService wxShopsDetailService,
			WxShopsJwtShopIdWhitelist wxShopsJwtShopIdWhitelist,
			WxShopsSyncService wxShopsSyncService,
			WxShopsDeleteService wxShopsDeleteService,
			ObjectMapper objectMapper) {
		this.wxShopsCreateService = wxShopsCreateService;
		this.wxShopsUpdateService = wxShopsUpdateService;
		this.wxShopsSetDefaultService = wxShopsSetDefaultService;
		this.wxShopsSetResourceService = wxShopsSetResourceService;
		this.wxShopsSetShopStatusService = wxShopsSetShopStatusService;
		this.wxShopsSettingSetService = wxShopsSettingSetService;
		this.wxShopsSettingGetService = wxShopsSettingGetService;
		this.wxShopsListService = wxShopsListService;
		this.wxShopsDetailService = wxShopsDetailService;
		this.wxShopsJwtShopIdWhitelist = wxShopsJwtShopIdWhitelist;
		this.wxShopsSyncService = wxShopsSyncService;
		this.wxShopsDeleteService = wxShopsDeleteService;
		this.objectMapper = objectMapper;
	}

	@Activated(routeAlias = "shops.create")
	@PostMapping(name = "添加微信门店")
	public ResponseEntity<ApiResult<Map<String, Object>>> createWxShops(
			HttpServletRequest request, @FlexibleBody Map<String, Object> body) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> result = wxShopsCreateService.createWxShop(merged, jwt, companyId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "同步微信门店到本地",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。无显式入参；"
							+ "JWT authorizer_appid 必需（缺失/空白 → HTTP 200 + data.status_code=400"
							+ "「当前账号未绑定公众号或小程序，请先授权绑定」）。成功 **HTTP 204 无响应体**。"
							+ "流程：微信门店小程序审核状态校验（0 未提交 / 2 审核中 / 3 审核失败 / 4 管理员拒绝 → 422；"
							+ "API 失败/errcode 非 0 → 422 查询门店小程序失败.）→ 分页拉取门店列表"
							+ "（每页 10，至多 100 页）→ 按 poi_id 全局查找 upsert wxshops"
							+ "（存在则更新并置 company_id 为当前企业；不存在则新增，distributor_id=0）。"
							+ "副作用：第三方微信 API 调用 + wxshops 批量写入；图片序列化失败 → 422 门店数据序列化失败；"
							+ "DB 异常未捕获 → 500。"
							+ "@Activated(shops.sync) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "shops.sync")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "同步成功，无响应体（ResponseEntity.noContent）。"),
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 仅失败形态：data.message + data.status_code=400（未绑定授权）/"
								+ " 422（查询门店小程序失败. / 未提交门店小程序申请. / 审核中 / 审核失败(原因) /"
								+ " 管理员拒绝(原因) / 门店数据序列化失败）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxShopsSyncBizFailEnvelopeDoc.class,
													CompanysWxShopsSyncActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-unbound-400",
											summary = "JWT 未绑定 authorizer_appid（嵌入 400）",
											value =
													"{\"data\":{\"message\":\"当前账号未绑定公众号或小程序，请先授权绑定\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-auditing",
											summary = "门店小程序审核中（422）",
											value =
													"{\"data\":{\"message\":\"门店小程序正在审核中，暂时不能做门店相关操作，请耐心等待.\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-query",
											summary = "微信 API 失败/errcode 非 0（422）",
											value = "{\"data\":{\"message\":\"查询门店小程序失败.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shops.sync】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shops.sync")
	@GetMapping(value = "/sync", name = "同步微信门店到本地")
	public ResponseEntity<Void> syncWxShops(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Object rawAid = jwt.get("authorizer_appid");
		if (rawAid == null || rawAid.toString().trim().isEmpty()) {
			throw new BadRequestException("当前账号未绑定公众号或小程序，请先授权绑定", 400);
		}
		String authorizerAppid = rawAid.toString().trim();
		wxShopsSyncService.syncWxShops(companyId, authorizerAppid);
		return ResponseEntity.noContent().build();
	}

	@Operation(
			summary = "获取门店通用配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。只读为主，无写副作用。"
							+ "country_code 经 query 并入读取（非签名参数）：String 原样 / 其他 String.valueOf /"
							+ " null/空白回落 zh-CN，否则 trim 作语言切片键。"
							+ "读 Redis wxShopsSetting:sha1(companyId)：未命中/JSON 非法 → 空（此时会调用店铺隔离"
							+ "白名单读取，结果丢弃，其 Redis IO/解析失败 → 422「店铺隔离白名单设置读写失败」）；"
							+ "命中 → 语言切片（loaded[lang] 为 Map）或平铺回退（intro/logo/brand_name 任一非 Map）。"
							+ "data：company_name 恒有；切片命中时 logo/intro/brand_name/background（写侧 4 键，值透传，"
							+ "遗留/外部写入可引入其余键）；自营店行存在且 data 非空 → brand_name/logo 被自营店值覆盖。"
							+ "Redis 读取异常（load）/DB 异常未捕获 → 500。"
							+ "@Activated(shops.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "shops.setting.get",
			parameters =
					@Parameter(
							name = "country_code",
							in = ParameterIn.QUERY,
							required = false,
							description =
									"语言标签（可选；query 读取，null/空白回落 zh-CN，否则 trim 作切片键；"
											+ "切片不存在且无平铺回退时 data 仅 company_name）",
							example = "zh-CN",
							schema = @Schema(type = "string")))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data company_name 恒有 + 条件切片 4 键。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（店铺隔离白名单设置读写失败，仅未命中分支）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxShopsSettingGetSuccessEnvelopeDoc.class,
													CompanysWxShopsSettingGetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-configured",
											summary = "切片命中（写侧 4 键 + company_name；自营店存在时 brand_name/logo 为覆盖值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"logo\":\"https://example.com/logo.png\",\"intro\":\"欢迎光临示例门店\","
															+ "\"brand_name\":\"示例品牌\",\"background\":\"\","
															+ "\"company_name\":\"示例企业\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未设置/切片不存在（仅 company_name）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_name\":\"示例企业\"}}"),
									@ExampleObject(
											name = "fail-422",
											summary = "未命中分支店铺隔离白名单读取失败（HTTP 仍 200）",
											value =
													"{\"data\":{\"message\":\"店铺隔离白名单设置读写失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shops.setting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
								+ "Redis 读取异常（load 未捕获 DataAccessException）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shops.setting.get")
	@GetMapping(value = "/setting", name = "获取门店通用配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getWxShopsSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> merged =
				CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, Collections.emptyMap());
		Object countryRaw = merged.get("country_code");
		String countryCodeRaw;
		if (countryRaw == null) {
			countryCodeRaw = null;
		} else if (countryRaw instanceof String s) {
			countryCodeRaw = s;
		} else {
			countryCodeRaw = String.valueOf(countryRaw);
		}
		Map<String, Object> data = wxShopsSettingGetService.getWxShopsSetting(companyId, countryCodeRaw);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/**
	 * Updates tenant-wide WeChat shop display defaults from the request body and query; persists settings
	 * after optional self-distributor brand and logo sync delegated to {@link WxShopsSettingSetService}.
	 */
	@Operation(
			summary = "配置门店通用配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。双通道：query 首个非空白值并入、"
							+ "body 覆盖。请求体为原始 JSON 字符串（@RequestBody String）：null/空白 → 仅 query 生效；"
							+ "解析失败 → 422「请求体格式错误」；非对象根（数组/标量）→ 仅 query 生效。"
							+ "仅 country_code/logo/intro/brand_name/background 五键生效，其余键忽略；"
							+ "logo/intro/brand_name 缺失重置 null、background 缺失重置空串。"
							+ "副作用：整键覆盖写 Redis wxShopsSetting:sha1(companyId) 当前语言切片"
							+ "（**其他语言切片丢失**；country_code toString trim 空白 → zh-CN）；"
							+ "自营分销店存在时同步其 name/logo 并触发 distribution edit / distributor update 事件"
							+ "（事务提交后发布）；序列化失败 → 422「配置序列化失败」；Redis 写异常未捕获 → 500。"
							+ "@Activated(shops.setting.set) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "shops.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysWxShopsSettingSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "full",
														summary = "完整配置（zh-CN 切片）",
														value =
																"{\"country_code\":\"zh-CN\",\"logo\":\"https://example.com/logo.png\","
																		+ "\"intro\":\"欢迎光临示例门店\",\"brand_name\":\"示例品牌\","
																		+ "\"background\":\"\"}"),
												@ExampleObject(
														name = "partial-reset",
														summary = "仅传 logo（intro/brand_name 重置 null、background 重置空串）",
														value = "{\"logo\":\"https://example.com/logo.png\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体格式错误 / 配置序列化失败）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxShopsSettingSetSuccessEnvelopeDoc.class,
													CompanysWxShopsSettingSetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-body-format",
											summary = "请求体 JSON 解析失败（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"请求体格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-serialize",
											summary = "配置序列化失败",
											value = "{\"data\":{\"message\":\"配置序列化失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shops.setting.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
								+ "Redis 写异常（DataAccessException）/自营店同步 DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shops.setting.set")
	@PutMapping(value = "/setting", name = "配置门店通用配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> setWxShopsSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestBody(required = false) String rawJsonBody) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> bodyMap =
				CompanysAdminRequestMerge.parseWxShopsSettingJsonBodyToBodyMap(objectMapper, rawJsonBody);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, bodyMap);
		Map<String, Object> normalizedMerged =
				CompanysAdminRequestMerge.buildWxShopsSettingNormalizedMerged(merged);
		wxShopsSettingSetService.setWxShopsSetting(companyId, normalizedMerged);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "shops.lists")
	@GetMapping(name = "获取微信门店列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getWxShopsList(
			HttpServletRequest request,
			@RequestParam(name = "page", defaultValue = "1") int page,
			@RequestParam(name = "pageSize", required = false, defaultValue = "1000") Integer pageSize,
			@RequestParam(name = "isValid", required = false) String isValid,
			@RequestParam(name = "is_valid", required = false) String isValidUnderscore,
			@RequestParam(name = "name", required = false) String name,
			@RequestParam(name = "distributor_id", required = false) Long distributorId,
			@RequestParam(name = "province", required = false) String province,
			@RequestParam(name = "city", required = false) String city,
			@RequestParam(name = "area", required = false) String area,
			@RequestParam(name = "poi_id", required = false) String poiId,
			@RequestParam(name = "wx_shop_id", required = false) String wxShopId,
			@RequestParam(name = "is_direct_store", required = false) String isDirectStore) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> data =
				wxShopsListService.getWxShopsList(
						companyId,
						jwt,
						page,
						pageSize,
						isValid,
						isValidUnderscore,
						name,
						distributorId,
						province,
						city,
						area,
						poiId,
						wxShopId,
						isDirectStore);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "设置默认门店",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。双通道：query 首个非空白值并入、"
							+ "body 覆盖。仅读 wx_shop_id 一键（缺失类/非数值/≤0 → HTTP 200 + data.status_code=411"
							+ "「门店必选！」），其余键忽略。JWT shop_ids 白名单越权 → HTTP 200 + data.status_code=403。"
							+ "副作用（@Transactional）：JWT company_id 全部门店 is_default 置 false → 目标门店"
							+ " is_default=true、updated 置当前秒；**目标行无 company_id 归属校验**（与更新/删除不同）。"
							+ "@Activated(shops.defaultshop.set) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "shops.defaultshop.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysWxShopsSetDefaultBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-default",
															summary = "指定门店为默认",
															value = "{\"wx_shop_id\":101}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=411（门店必选！）/"
								+ " 422（需要更新的门店不存在 / wx_shop_id={id}的微信店铺不存在）/"
								+ " 403（JWT shop_ids 白名单越权）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxShopsSetDefaultSuccessEnvelopeDoc.class,
													CompanysWxShopsSetDefaultBizFailEnvelopeDoc.class,
													CompanysWxShopsSetDefaultActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-411",
											summary = "wx_shop_id 缺失/无效（嵌入 411）",
											value = "{\"data\":{\"message\":\"门店必选！\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-not-exist",
											summary = "门店不存在（422）",
											value = "{\"data\":{\"message\":\"需要更新的门店不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-whitelist-403",
											summary = "JWT shop_ids 白名单越权（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此项操作权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shops.defaultshop.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意白名单越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shops.defaultshop.set")
	@PostMapping(value = "/setDefaultShop", name = "设置默认门店")
	public ResponseEntity<ApiResult<Map<String, Object>>> setDefaultShop(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object wxShopIdRaw = merged.get("wx_shop_id");
		long wxShopId = parsePositiveWxShopIdOrThrow(wxShopIdRaw);
		wxShopsSetDefaultService.setDefaultWxShop(companyId, wxShopId, jwt);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", true);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "激活门店",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。双通道：query 首个非空白值并入、"
							+ "body 覆盖。仅读 wx_shop_id/resource_id 两键（均必填；缺失类/非数值/≤0 → HTTP 200 +"
							+ " data.status_code=411「门店必选！」/「资源包必选」），其余键忽略。"
							+ "JWT shop_ids 白名单越权 → HTTP 200 + data.status_code=403。"
							+ "副作用（@Transactional）：换绑资源包（与门店现 resource_id 不同）时更新门店"
							+ " resource_id/expired_at/updated → 资源包余量条件减 1（不足 → 422）；"
							+ "同资源包重复激活不减余量；每次成功插 resources_op_log（occupy，op_num=1）。"
							+ "成功 data.status 恒 15 键资源包状态（换绑为减后重查值）。"
							+ "@Activated(shops.shopresource.set) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "shops.shopresource.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysWxShopsSetResourceBodyDoc.class),
											examples =
													@ExampleObject(
															name = "activate",
															summary = "为门店绑定资源包",
															value = "{\"wx_shop_id\":101,\"resource_id\":5}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status（15 键资源包状态）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=411（门店必选！/资源包必选）/"
								+ " 422（需要更新的门店不存在 / 资源包不在 / resource_id为{rid}的资源包不存在 /"
								+ " resource_id为{rid}的资源包店铺限制已达上限）/ 403（JWT shop_ids 白名单越权）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxShopsSetResourceSuccessEnvelopeDoc.class,
													CompanysWxShopsSetResourceBizFailEnvelopeDoc.class,
													CompanysWxShopsSetResourceActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "激活成功（status 恒 15 键；换绑后 left_shop_num 为减 1 值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{"
															+ "\"resource_id\":5,\"resource_name\":\"门店资源包\",\"company_id\":100,"
															+ "\"eid\":null,\"passport_uid\":null,\"shop_num\":10,\"left_shop_num\":9,"
															+ "\"source\":\"purchased\",\"available_days\":365,"
															+ "\"active_at\":1700000000,\"expired_at\":4701945600,"
															+ "\"active_code\":null,\"issue_id\":null,\"goods_code\":null,"
															+ "\"product_code\":null}}}"),
									@ExampleObject(
											name = "fail-411-shop",
											summary = "wx_shop_id 缺失/无效（嵌入 411）",
											value = "{\"data\":{\"message\":\"门店必选！\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-411-resource",
											summary = "resource_id 缺失/无效（嵌入 411）",
											value = "{\"data\":{\"message\":\"资源包必选\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-quota",
											summary = "资源包余量不足（422）",
											value =
													"{\"data\":{\"message\":\"resource_id为5的资源包店铺限制已达上限\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-whitelist-403",
											summary = "JWT shop_ids 白名单越权（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此项操作权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shops.shopresource.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意白名单越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shops.shopresource.set")
	@PostMapping(value = "/setShopResource", name = "激活门店")
	public ResponseEntity<ApiResult<Map<String, Object>>> setResource(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long wxShopId = parsePositiveWxShopIdOrThrow(merged.get("wx_shop_id"));
		long resourceId = parsePositiveResourceIdOrThrow(merged.get("resource_id"));
		Map<String, Object> status =
				wxShopsSetResourceService.setShopResource(companyId, wxShopId, resourceId, jwt);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", status);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取单个微信门店详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。只读，无副作用。"
							+ "JWT shop_ids 白名单非空且路径 id 不在其中（含非整数）→ **成功 data=[]（空数组，非错误）**。"
							+ "路径校验：空白 → 422 errors validation.required；非整数 → validation.integer；"
							+ "<1 → validation.min.numeric。详情恒 30 键 + 条件 resource_name"
							+ "（资源包有效：resource_id>0 且 expired_at>当前秒；资源包行缺失 → 422；"
							+ "无有效资源包时 resource_id 覆盖为 null）。行不存在/company_id 缺失・不可解析・与 JWT 不一致 →"
							+ " 422「获取门店信息有误，请确认您的门店的ID.」。is_open 归一后恒 true；"
							+ "qqmapimg 为服务端拼接腾讯地图静态图 URL。"
							+ "@Activated(shops.detail) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "shops.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 为详情对象（恒 30 键 + 条件"
								+ " resource_name）或 []（白名单拦截）。业务失败也走 HTTP 200：data.message +"
								+ " data.status_code=422（路径校验伴 errors；获取门店信息有误，请确认您的门店的ID. /"
								+ " resource_id={rid}的资源包不存在！）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxShopsDetailGetSuccessEnvelopeDoc.class,
													CompanysWxShopsDetailGetBizFailEnvelopeDoc.class,
													CompanysWxShopsDetailGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-detail",
											summary = "详情（无有效资源包：resource_id 覆盖 null，无 resource_name）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"wx_shop_id\":101,\"map_poi_id\":\"1234567890\","
															+ "\"store_name\":\"示例门店\",\"poi_id\":\"123456789\","
															+ "\"lng\":\"121.473701\",\"lat\":\"31.230416\","
															+ "\"address\":\"上海市黄浦区示例路100号\",\"category\":\"生活服务\","
															+ "\"pic_list\":[\"https://example.com/shop-1.jpg\"],"
															+ "\"contract_phone\":\"021-12345678\",\"distributor_id\":0,"
															+ "\"hour\":\"09:00-21:00\",\"add_type\":3,\"credential\":null,"
															+ "\"company_name\":null,\"qualification_list\":null,\"card_id\":null,"
															+ "\"status\":5,\"errmsg\":null,\"company_id\":100,"
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"resource_id\":null,\"expired_at\":null,\"is_domestic\":1,"
															+ "\"country\":\"中国\",\"city\":\"上海\",\"is_direct_store\":1,"
															+ "\"is_open\":true,"
															+ "\"qqmapimg\":\"http://apis.map.qq.com/ws/staticmap/v2/?key=&size=500x249&zoom=16"
															+ "&center=31.230416,121.473701&markers=color:blue|label:A|31.230416,121.473701\"}}"),
									@ExampleObject(
											name = "success-resource",
											summary = "有效资源包（第 31 键 resource_name 出现）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"wx_shop_id\":101,"
															+ "\"resource_id\":5,\"expired_at\":4701945600,"
															+ "\"resource_name\":\"门店资源包\",\"company_id\":100}}"),
									@ExampleObject(
											name = "success-whitelist-empty",
											summary = "JWT shop_ids 白名单拦截（成功 data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-path-integer",
											summary = "wx_shop_id 非整数（422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取门店详情出错.\",\"status_code\":422,"
															+ "\"errors\":{\"wx_shop_id\":[\"validation.integer\"]}}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "门店不存在/归属不一致（422）",
											value =
													"{\"data\":{\"message\":\"获取门店信息有误，请确认您的门店的ID.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shops.detail】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shops.detail")
	@GetMapping(value = "/{wx_shop_id}", name = "获取单个微信门店详情")
	public ResponseEntity<ApiResult<Object>> getWxShopsDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"微信门店自增 id（trim 后 Long.parseLong，须整数且 ≥1；空白 → 422 errors"
									+ " validation.required；非整数 → validation.integer；<1 → validation.min.numeric；"
									+ "JWT shop_ids 白名单非空且不在其中（含非整数）→ 成功 data=[]）",
					required = true,
					example = "101",
					schema = @Schema(type = "string"))
			@PathVariable("wx_shop_id") String wxShopIdPath) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		List<Long> allowed = wxShopsJwtShopIdWhitelist.allowedShopIds(jwt.get("shop_ids"));
		if (!allowed.isEmpty()) {
			Long pathId = null;
			try {
				String trimmed = wxShopIdPath == null ? "" : wxShopIdPath.trim();
				if (!trimmed.isEmpty()) {
					pathId = Long.parseLong(trimmed);
				}
			} catch (NumberFormatException e) {
				pathId = null;
			}
			if (pathId == null || !allowed.contains(pathId)) {
				return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
			}
		}
		String t = wxShopIdPath == null ? "" : wxShopIdPath.trim();
		if (t.isEmpty()) {
			throw new ResourceException(
					"获取门店详情出错.", Map.of("wx_shop_id", List.of("validation.required")));
		}
		long wxShopId;
		try {
			wxShopId = Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new ResourceException(
					"获取门店详情出错.", Map.of("wx_shop_id", List.of("validation.integer")));
		}
		if (wxShopId < 1L) {
			throw new ResourceException(
					"获取门店详情出错.", Map.of("wx_shop_id", List.of("validation.min.numeric")));
		}
		Map<String, Object> result = wxShopsDetailService.getWxShopsDetail(wxShopId);
		Object cidObj = result.get("company_id");
		if (cidObj == null) {
			throw new ResourceException("获取门店信息有误，请确认您的门店的ID.");
		}
		long rowCompanyId;
		try {
			rowCompanyId = cidObj instanceof Number n ? n.longValue() : Long.parseLong(cidObj.toString().trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("获取门店信息有误，请确认您的门店的ID.");
		}
		if (companyId != rowCompanyId) {
			throw new ResourceException("获取门店信息有误，请确认您的门店的ID.");
		}
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "删除微信门店",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。"
							+ "成功 **HTTP 204 无响应体**；业务失败仍 HTTP 200（data.status_code=422/400/500）。"
							+ "校验顺序：路径 wx_shop_id 整数≥1 → JWT shop_ids 白名单（越权 500+400500，无开关条件）→"
							+ " 门店存在 → company_id 归属 → authorizer_appid 已绑定（缺失 400）→ poi_id 非空 →"
							+ " 微信 delStore（任何失败 → 422 删除微信门店失败.）→ 资源包校验/释放 → 本地删除。"
							+ "副作用：第三方微信 delStore 调用；条件资源包释放（left_shop_num+1 + resources_op_log"
							+ " release 日志）；wxshops 行删除（本地部分 @Transactional）。"
							+ "@Activated(shops.delete) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "shops.delete")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "删除成功，无响应体（ResponseEntity.noContent）。"),
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 仅失败形态：data.message + data.status_code=422（路径校验伴 errors："
								+ "wx_shop_id → validation.integer/validation.min.numeric；门店不存在/越公司/"
								+ "poi_id 空/微信删除失败/资源包不存在/配额上限）/ 400（未绑定公众号或小程序）/"
								+ " 500 + code=400500（JWT shop_ids 白名单越权）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxShopsDeleteBizFailEnvelopeDoc.class,
													CompanysWxShopsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-path-integer",
											summary = "wx_shop_id 非整数（422 + errors）",
											value =
													"{\"data\":{\"message\":\"删除门店出错.\",\"status_code\":422,"
															+ "\"errors\":{\"wx_shop_id\":[\"validation.integer\"]}}}"),
									@ExampleObject(
											name = "fail-path-min",
											summary = "wx_shop_id 小于 1（422 + errors）",
											value =
													"{\"data\":{\"message\":\"删除门店出错.\",\"status_code\":422,"
															+ "\"errors\":{\"wx_shop_id\":[\"validation.min.numeric\"]}}}"),
									@ExampleObject(
											name = "fail-not-exist",
											summary = "门店不存在（422）",
											value =
													"{\"data\":{\"message\":\"wx_shop_id=101的微信店铺不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定公众号或小程序（嵌入 400）",
											value =
													"{\"data\":{\"message\":\"当前账号未绑定公众号或小程序，请先授权绑定\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-whitelist",
											summary = "JWT shop_ids 白名单越权（500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有此项操作权限\",\"status_code\":500,\"code\":400500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shops.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shops.delete")
	@DeleteMapping(value = "/{wx_shop_id}", name = "删除微信门店")
	public ResponseEntity<Void> deleteWxShops(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"微信门店自增 id（trim 后 Long.parseLong，须整数且 ≥1；"
									+ "非整数 → 422 errors wx_shop_id:[validation.integer]；"
									+ "小于 1 → 422 errors wx_shop_id:[validation.min.numeric]）",
					required = true,
					example = "101",
					schema = @Schema(type = "string"))
			@PathVariable("wx_shop_id") String wxShopId) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		String t = wxShopId == null ? "" : wxShopId.trim();
		long parsedId;
		try {
			parsedId = Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new ResourceException(
					"删除门店出错.", Map.of("wx_shop_id", List.of("validation.integer")));
		}
		if (parsedId < 1L) {
			throw new ResourceException(
					"删除门店出错.", Map.of("wx_shop_id", List.of("validation.min.numeric")));
		}
		wxShopsDeleteService.deleteWxShops(parsedId, jwt, companyId);
		return ResponseEntity.noContent().build();
	}

	@Operation(
			summary = "更新微信门店",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。双通道：query 首个非空白值并入、"
							+ "body 覆盖。路径 wx_shop_id 缺失类（null/false/空白/\"0\"/0/空容器）/非数值/≤0 →"
							+ " HTTP 200 + data.status_code=411「门店必选！」。JWT shop_ids 白名单越权 →"
							+ " HTTP 200 + data.status_code=403（ForbiddenException，非真实 403）。"
							+ "必填 6 键 store_name/address/pic_list/contract_phone/hour/add_type；add_type=2 追加"
							+ " company_name/qualification_list；可选键仅 truthy 时更新。resource_id 携带且现资源包"
							+ "缺失/过期 → 续费校验（归属/未过期/余量>0），通过覆盖 expired_at。"
							+ "副作用：wxshops 行更新（updated 置当前秒，company_id 强制 JWT 值）；无第三方调用。"
							+ "成功 data 恒 28 键回显（pic_list/qualification_list 为存储字符串原样）。"
							+ "@Activated(shops.update) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "shops.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysWxShopsUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "full-update",
														summary = "必填 6 键 + 可选更新键",
														value =
																"{\"store_name\":\"示例门店\",\"address\":\"上海市黄浦区示例路100号\","
																		+ "\"pic_list\":[\"https://example.com/shop-1.jpg\"],"
																		+ "\"contract_phone\":\"021-12345678\",\"hour\":[\"09:00\",\"21:00\"],"
																		+ "\"add_type\":3,\"lng\":\"121.473701\",\"lat\":\"31.230416\","
																		+ "\"category\":\"生活服务\",\"country\":\"中国\",\"city\":\"上海\","
																		+ "\"is_direct_store\":1,\"is_open\":true}"),
												@ExampleObject(
														name = "add-type-2",
														summary = "相关主体（company_name/qualification_list 追加必填）",
														value =
																"{\"store_name\":\"示例门店\",\"address\":\"上海市黄浦区示例路100号\","
																		+ "\"pic_list\":[\"https://example.com/shop-1.jpg\"],"
																		+ "\"contract_phone\":\"021-12345678\",\"hour\":[\"09:00\",\"21:00\"],"
																		+ "\"add_type\":2,\"company_name\":\"示例经营主体\","
																		+ "\"qualification_list\":[\"https://example.com/qualification-1.jpg\"],"
																		+ "\"credential\":\"91310000MA1FL0XXXX\"}"),
												@ExampleObject(
														name = "renewal",
														summary = "携带 resource_id 续费（现资源包缺失/过期时校验并覆盖 expired_at）",
														value =
																"{\"store_name\":\"示例门店\",\"address\":\"上海市黄浦区示例路100号\","
																		+ "\"pic_list\":[\"https://example.com/shop-1.jpg\"],"
																		+ "\"contract_phone\":\"021-12345678\",\"hour\":[\"09:00\",\"21:00\"],"
																		+ "\"add_type\":3,\"resource_id\":5}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 28 键更新后回显。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=411（门店必选！）/"
								+ " 422（参数校验/门店不存在/归属不一致/资源包不可用）/ 403（JWT shop_ids 白名单越权）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxShopsUpdateSuccessEnvelopeDoc.class,
													CompanysWxShopsUpdateBizFailEnvelopeDoc.class,
													CompanysWxShopsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（恒 28 键回显；pic_list 为存储 JSON 字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"wx_shop_id\":101,\"map_poi_id\":\"1234567890\","
															+ "\"store_name\":\"示例门店\",\"poi_id\":\"123456789\","
															+ "\"lng\":\"121.473701\",\"lat\":\"31.230416\","
															+ "\"address\":\"上海市黄浦区示例路100号\",\"category\":\"生活服务\","
															+ "\"pic_list\":\"[\\\"https://example.com/shop-1.jpg\\\"]\","
															+ "\"contract_phone\":\"021-12345678\",\"hour\":\"09:00 - 21:00\","
															+ "\"add_type\":3,\"credential\":null,\"company_name\":null,"
															+ "\"qualification_list\":null,\"card_id\":null,\"status\":5,"
															+ "\"company_id\":100,\"created\":1700000000,\"updated\":1700086400,"
															+ "\"expired_at\":null,\"resource_id\":null,\"is_domestic\":1,"
															+ "\"distributor_id\":0,\"is_open\":true,\"country\":\"中国\","
															+ "\"city\":\"上海\",\"is_direct_store\":1}}"),
									@ExampleObject(
											name = "fail-path-411",
											summary = "路径门店 id 缺失/无效（嵌入 411）",
											value = "{\"data\":{\"message\":\"门店必选！\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填键缺失（422）",
											value = "{\"data\":{\"message\":\"请填写门店名称\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-whitelist-403",
											summary = "JWT shop_ids 白名单越权（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此项操作权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-resource",
											summary = "续费资源包不可用（422）",
											value =
													"{\"data\":{\"message\":\"resource_id=5的资源包不可用！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shops.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意白名单越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shops.update")
	@PutMapping(value = "/{wx_shop_id}", name = "更新微信门店")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateWxShops(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"微信门店自增 id（缺失类 null/false/空白/\"0\"/0/空容器、非数值、≤0 →"
									+ " HTTP 200 + data.status_code=411「门店必选！」）",
					required = true,
					example = "101",
					schema = @Schema(type = "string"))
			@PathVariable("wx_shop_id") String wxShopIdPath,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		long wxShopId = parsePositiveWxShopIdOrThrow(wxShopIdPath);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> result = wxShopsUpdateService.updateWxShops(wxShopId, merged, jwt, companyId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "设置门店状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。双通道：query 首个非空白值并入、"
							+ "body 覆盖。仅读 wx_shop_id/status 两键，其余键忽略。wx_shop_id 缺失类/非数值/≤0 →"
							+ " HTTP 200 + data.status_code=411「门店必选！」。JWT shop_ids 白名单越权 →"
							+ " HTTP 200 + data.status_code=500 + code=400500（ResourceException，无开关条件，"
							+ "与更新/默认/激活接口的 403 不同）。status 归一：true/\"true\" → 营业，false/\"false\" → 停业"
							+ "（字符串区分大小写）；数值原样；其他字符串按 MySQL CAST AS SIGNED 前缀整数规则；"
							+ "**缺失/null → is_open 置 null**。副作用（@Transactional）：按 wx_shop_id + company_id"
							+ " 双条件更新 is_open 与 updated（当前秒）；门店不存在/归属不一致 → 422。"
							+ "@Activated(shops.status.set) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "shops.status.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysWxShopsSetShopStatusBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "open",
														summary = "营业",
														value = "{\"wx_shop_id\":101,\"status\":true}"),
												@ExampleObject(
														name = "close",
														summary = "停业",
														value = "{\"wx_shop_id\":101,\"status\":false}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=411（门店必选！）/"
								+ " 422（wx_shop_id={id}的门店不存在 / 请确认您的门店信息后再提交.）/"
								+ " 500 + code=400500（JWT shop_ids 白名单越权）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxShopsSetShopStatusSuccessEnvelopeDoc.class,
													CompanysWxShopsSetShopStatusBizFailEnvelopeDoc.class,
													CompanysWxShopsSetShopStatusActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-411",
											summary = "wx_shop_id 缺失/无效（嵌入 411）",
											value = "{\"data\":{\"message\":\"门店必选！\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-not-exist",
											summary = "门店不存在（422）",
											value =
													"{\"data\":{\"message\":\"wx_shop_id=101的门店不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-whitelist",
											summary = "JWT shop_ids 白名单越权（500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有此项操作权限\",\"status_code\":500,\"code\":400500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shops.status.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。注意白名单越权走 HTTP 200 + data.status_code=500 + code，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shops.status.set")
	@PostMapping(value = "/setShopStatus", name = "设置门店状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> setShopStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		wxShopsSetShopStatusService.setShopStatus(
				merged.get("wx_shop_id"), merged.get("status"), jwt, companyId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", true);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Map<String, Object> readOperatorJwtMap(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			Object k = e.getKey();
			if (k != null) {
				out.put(k.toString(), e.getValue());
			}
		}
		return out;
	}

	private static long parsePositiveWxShopIdOrThrow(Object v) {
		if (isMissingWxShopIdLikeInput(v)) {
			throw new BadRequestException("门店必选！", WX_SHOP_ID_REQUIRED_DINGO_STATUS_CODE);
		}
		try {
			long id;
			if (v instanceof Number n) {
				id = n.longValue();
			} else {
				id = Long.parseLong(v.toString().trim());
			}
			if (id <= 0L) {
				throw new BadRequestException("门店必选！", WX_SHOP_ID_REQUIRED_DINGO_STATUS_CODE);
			}
			return id;
		} catch (NumberFormatException e) {
			throw new BadRequestException("门店必选！", WX_SHOP_ID_REQUIRED_DINGO_STATUS_CODE);
		}
	}

	private static long parsePositiveResourceIdOrThrow(Object v) {
		if (isMissingResourceIdLikeInput(v)) {
			throw new BadRequestException("资源包必选", RESOURCE_ID_REQUIRED_DINGO_STATUS_CODE);
		}
		try {
			long id;
			if (v instanceof Number n) {
				id = n.longValue();
			} else {
				id = Long.parseLong(v.toString().trim());
			}
			if (id <= 0L) {
				throw new BadRequestException("资源包必选", RESOURCE_ID_REQUIRED_DINGO_STATUS_CODE);
			}
			return id;
		} catch (NumberFormatException e) {
			throw new BadRequestException("资源包必选", RESOURCE_ID_REQUIRED_DINGO_STATUS_CODE);
		}
	}

	private static boolean isMissingResourceIdLikeInput(Object v) {
		if (v == null) {
			return true;
		}
		if (Boolean.FALSE.equals(v)) {
			return true;
		}
		if (v instanceof String s) {
			String t = s.trim();
			return t.isEmpty() || "0".equals(t);
		}
		if (v instanceof Number n) {
			return n.longValue() == 0L;
		}
		if (v instanceof Collection<?> c) {
			return c.isEmpty();
		}
		if (v instanceof Map<?, ?> m) {
			return m.isEmpty();
		}
		return false;
	}

	private static boolean isMissingWxShopIdLikeInput(Object v) {
		if (v == null) {
			return true;
		}
		if (Boolean.FALSE.equals(v)) {
			return true;
		}
		if (v instanceof String s) {
			String t = s.trim();
			return t.isEmpty() || "0".equals(t);
		}
		if (v instanceof Number n) {
			return n.longValue() == 0L;
		}
		if (v instanceof Collection<?> c) {
			return c.isEmpty();
		}
		if (v instanceof Map<?, ?> m) {
			return m.isEmpty();
		}
		return false;
	}

	private static long readCompanyIdFromOperatorJwtMap(Map<String, Object> ud) {
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}
}
