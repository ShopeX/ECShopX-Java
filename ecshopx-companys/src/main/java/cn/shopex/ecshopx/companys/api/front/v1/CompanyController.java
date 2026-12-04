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

package cn.shopex.ecshopx.companys.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.PrivacySettingData;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.service.companylogistics.CompanyLogisticsEnableListService;
import cn.shopex.ecshopx.companys.service.companylogistics.CompanyLogisticsListService;
import cn.shopex.ecshopx.companys.service.privacy.CompanysPrivacySettingService;
import cn.shopex.ecshopx.companys.service.setting.H5CompanySettingService;
import cn.shopex.ecshopx.companys.service.setting.ItemPriceSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.LanguageSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.NostoresSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.TradeRateSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.WebUrlSettingRedisService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontRateStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysLogisticsEnableListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysLogisticsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysPrivacySettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysH5CompanySettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysH5CompanySettingBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysNostoresStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysNostoresStatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysItemPriceSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysItemPriceSettingBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysLanguageSwitchSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysWebUrlSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysWebUrlSettingBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@Tag(name = "H5-店铺设置", description = "H5 店铺公开设置查询（companys front）")
@RestController("companysFrontV1CompanyWxapp")
@RequestMapping("/api/v1/h5app")
public class CompanyController {

	private static final String MSG_H5_COMPANY_UNAUTHORIZED = "无权访问该API,非法访问！";

	private final CompanyLogisticsEnableListService companyLogisticsEnableListService;
	private final CompanyLogisticsListService companyLogisticsListService;
	private final TradeRateSettingRedisService tradeRateSettingRedisService;
	private final CompanysPrivacySettingService companysPrivacySettingService;
	private final H5CompanySettingService h5CompanySettingService;
	private final LangueProperties langueProperties;
	private final NostoresSettingRedisService nostoresSettingRedisService;
	private final ItemPriceSettingRedisService itemPriceSettingRedisService;
	private final WebUrlSettingRedisService webUrlSettingRedisService;
	private final LanguageSettingRedisService languageSettingRedisService;

	public CompanyController(
			CompanyLogisticsEnableListService companyLogisticsEnableListService,
			CompanyLogisticsListService companyLogisticsListService,
			TradeRateSettingRedisService tradeRateSettingRedisService,
			CompanysPrivacySettingService companysPrivacySettingService,
			H5CompanySettingService h5CompanySettingService,
			LangueProperties langueProperties,
			NostoresSettingRedisService nostoresSettingRedisService,
			ItemPriceSettingRedisService itemPriceSettingRedisService,
			WebUrlSettingRedisService webUrlSettingRedisService,
			LanguageSettingRedisService languageSettingRedisService) {
		this.companyLogisticsEnableListService = companyLogisticsEnableListService;
		this.companyLogisticsListService = companyLogisticsListService;
		this.tradeRateSettingRedisService = tradeRateSettingRedisService;
		this.companysPrivacySettingService = companysPrivacySettingService;
		this.h5CompanySettingService = h5CompanySettingService;
		this.langueProperties = langueProperties;
		this.nostoresSettingRedisService = nostoresSettingRedisService;
		this.itemPriceSettingRedisService = itemPriceSettingRedisService;
		this.webUrlSettingRedisService = webUrlSettingRedisService;
		this.languageSettingRedisService = languageSettingRedisService;
	}

	@Operation(
			summary = "商城配置",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。无业务入参；语言=R"
					+ "equestLangTag。data=wxShopsSetting:{sha1(companyId)} 语言切片 putAll（写侧固定键 logo/intro/brand_n"
					+ "ame/background 透传；切片空无这些键）+ customer_switch 恒写入（base setting intValue 否则 0）+ open_divide"
					+ "d 恒写入（内层透传 + status 仅字符串 true → true；缺省 {status:false,template_id:0}）。失败（422）：langue.lis"
					+ "t 空且 loaded 非空 → 不存在的多语言配置，请在多语言模块（langue）中补齐后再试；open_divided Redis IO/解析失败 → 店铺隔离白名单设置读"
					+ "写失败。只读。",
			operationId = "h5app.wxapp.company.setting",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=切片条件键 + customer_switch + open_divided。失败：data.status_code=422（多语言配置缺失 / 白名单读写失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysH5CompanySettingSuccessEnvelopeDoc.class,
													CompanysH5CompanySettingBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有语言切片（logo/intro/brand_name/background + 恒 2 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"logo\":\"https://img.example.com/logo.png\",\"intro\":\"示例店铺\",\"brand_name\":\"示例品牌\",\"background\":null,\"customer_switch\":0,\"open_divided\":{\"status\":false,\"template_id\":0}}}"),
									@ExampleObject(
											name = "success-minimal",
											summary = "无切片（仅恒 2 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"customer_switch\":0,\"open_divided\":{\"status\":false,\"template_id\":0}}}"),
									@ExampleObject(
											name = "fail-lang",
											summary = "多语言配置缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"不存在的多语言配置，请在多语言模块（langue）中补齐后再试\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；wxShopsSetting Redis 读取异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/company/setting", name = "商城配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCompanySetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data = h5CompanySettingService.getCompanySetting(companyId, requestLang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "外部链接配置",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。query myco"
					+ "ach/aftersales 可选（**仅作 Redis 无值时的默认回显子集**，键存在才出现）；登录 claims.mobile 非空 → arranged/classho"
					+ "ur/mycoach 三键追加 &userData={URLEncode(Base64(mobile))}（aftersales 不追加）。**data 多态**：无值 → q"
					+ "uery 子集；JSON 对象透传（写侧固定 4 键 mycoach/aftersales/classhour/arranged）；非法 JSON/null JSON → da"
					+ "ta=null（NON_NULL 省略）；非对象原值。Redis IO 异常 → 422 读取外部链接配置失败。只读。",
			operationId = "h5app.wxapp.setting.weburl",
			parameters = {
				@Parameter(name = "mycoach", in = ParameterIn.QUERY,
						description = "我的教练链接（仅 Redis 无值时回显）", schema = @Schema(type = "string")),
				@Parameter(name = "aftersales", in = ParameterIn.QUERY,
						description = "售后链接（仅 Redis 无值时回显）", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=4 键对象（登录追加 userData）/query 子集/原值（非法 JSON → data 省略）。失败：data.status_code=422（读取外部链接配置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWebUrlSettingSuccessEnvelopeDoc.class,
													CompanysWebUrlSettingBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有配置（4 键；匿名不追加 userData）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"mycoach\":\"https://example.com/coach\",\"aftersales\":\"https://example.com/as\",\"classhour\":null,\"arranged\":null}}"),
									@ExampleObject(
											name = "success-default",
											summary = "无配置（query 子集回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"mycoach\":\"https://fallback.example.com\"}}"),
									@ExampleObject(
											name = "success-null",
											summary = "非法 JSON（data 省略）",
											value = "{\"code\":200,\"msg\":\"success\"}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis IO 异常（嵌入 422）",
											value = "{\"data\":{\"message\":\"读取外部链接配置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/setting/weburl", name = "外部链接配置")
	public ResponseEntity<ApiResult<Object>> getWebUrlSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		Map<String, Object> defaults = buildWebUrlDefaultQuerySubset(request);
		String mobile = resolveH5MobileForWebUrl(request);
		Object data = webUrlSettingRedisService.getWebUrlSettingForH5(companyId, defaults, mobile);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "公司物流列表",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001；company_id"
					+ " 超 int → 嵌入 400 参数错误。distributor_id/supplier_id 可选 Integer（缺省 0）→ 关联过滤维度。**无分页**：superad"
					+ "min logistics 全表（11 列）合并本租户+店铺+供应商关联行（id ASC；命中 → id/company_id 有值，否则 null）。front 路径 cor"
					+ "pName/status 筛选恒 null 不生效。data 恒 2 键 {total_count,list}（行恒 13 键）。只读。",
			operationId = "h5app.wxapp.company.logistics.list",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（缺省 0=平台；关联过滤维度）", example = "0", schema = @Schema(type = "integer", defaultValue = "0")),
				@Parameter(name = "supplier_id", in = ParameterIn.QUERY,
						description = "供应商 id（缺省 0；关联过滤维度）", example = "0", schema = @Schema(type = "integer", defaultValue = "0")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行恒 13 键；id/company_id 未启用 null）。失败：data.status_code=400（参数错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysLogisticsListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（启用行 id/company_id 有值 + 未启用行 null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":[{\"corp_id\":1,\"corp_code\":\"SF\",\"kuaidi_code\":\"shunfeng\",\"full_name\":\"顺丰速运\",\"corp_name\":\"顺丰\",\"order_sort\":0,\"custom\":0,\"created\":1767225600,\"updated\":null,\"phone\":null,\"logo\":null,\"id\":10,\"company_id\":1},{\"corp_id\":2,\"corp_code\":\"YTO\",\"kuaidi_code\":\"yuantong\",\"full_name\":\"圆通速递\",\"corp_name\":\"圆通\",\"order_sort\":0,\"custom\":0,\"created\":1767225600,\"updated\":null,\"phone\":null,\"logo\":null,\"id\":null,\"company_id\":null}]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/company/logistics/list", name = "公司物流列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCompanyLogisticsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) Integer distributorId,
			@Parameter(hidden = true) @RequestParam(value = "supplier_id", required = false) Integer supplierId) {
		long companyId = requirePositiveH5CompanyId(request);
		Map<String, Object> data =
				companyLogisticsListService.getCompanyLogisticsList(
						companyId,
						distributorId == null ? 0 : distributorId,
						supplierId == null ? 0 : supplierId,
						null,
						null);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "评价状态",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：FrontNoAuth 拦截器匿名 company_id 解析链（appid query/h"
					+ "eader → 固定公司配置 → query company_id → Origin 域名），全失败或方法内 H5_COMPANY_ID 缺失/非数字/≤0 → 真实 401 "
					+ "Dingo {code:401001}（类级 unauthorized=true 原文不透传）。无业务入参。Redis TradeRateSetting:{companyId}"
					+ "：JSON 对象**全量透传**（固定可证键 rate_status，写入分支唯一键）；无值/数组/非对象/非法 JSON → 仅 {rate_status:false}。只读"
					+ "无业务失败分支。",
			operationId = "h5app.traderate.getstatus",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid（匿名解析第一优先；也可 authorizer-appid header）", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id（匿名解析第三优先）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=评价设置（rate_status + 历史透传键；无配置仅 rate_status=false）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontRateStatusSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已开启评价",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"rate_status\":true}}"),
									@ExampleObject(
											name = "success-default",
											summary = "无配置/非法 JSON（rate_status=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"rate_status\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/traderate/getstatus", name = "评价状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRateSettingStatus(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		Map<String, Object> data = tradeRateSettingRedisService.getRateSettingStatus(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "无店铺状态",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。无业务入参。Redi"
					+ "s JSON 对象全量透传 + nostores_status 规范化覆盖（**仅存储字符串 true → true**；缺失/null/其他 → false；无值 → 仅 {"
					+ "nostores_status:false}）。Redis IO/JSON 解析失败 → 422 无店铺展示设置读写失败。只读。",
			operationId = "h5app.wxapp.nostores.getstatus",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=nostores_status + 历史透传键。失败：data.status_code=422（无店铺展示设置读写失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysNostoresStatusSuccessEnvelopeDoc.class,
													CompanysNostoresStatusBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "无配置（nostores_status=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"nostores_status\":false}}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 读写失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"无店铺展示设置读写失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/nostores/getstatus", name = "无店铺状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> getNostoresStatus(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		Map<String, Object> data = nostoresSettingRedisService.getNostoresStatus(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "启用物流列表",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001；**company_"
					+ "id 超 int → 嵌入 400 参数错误**。page 缺省 1（<1 钳 1）；pageSize 缺省 -1（**≤0 → 全量返回**；>0 分页）。**data 直接"
					+ "为行数组**（本租户 company_rel_logistics 仅 corp_code/corp_name 两列；**末尾恒追加 {OTHER,其他}，空租户也有 1 行**"
					+ "）。只读无其他业务失败分支。",
			operationId = "h5app.wxapp.company.logistics.enableList",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 钳 1；pageSize≤0 时忽略）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 -1=全量；>0 分页）", example = "20", schema = @Schema(type = "integer")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid（匿名解析第一优先）", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id（匿名解析第三优先）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=行数组（恒 2 键；末行 OTHER/其他）。失败：data.status_code=400（参数错误，company_id 超 int）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysLogisticsEnableListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（末行恒 OTHER）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"corp_code\":\"SF\",\"corp_name\":\"顺丰\"},{\"corp_code\":\"OTHER\",\"corp_name\":\"其他\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空租户（仅 OTHER 行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"corp_code\":\"OTHER\",\"corp_name\":\"其他\"}]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/company/logistics/enableList", name = "启用物流列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getLogisticsEnableList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) Integer page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) Integer pageSize) {
		long companyId = requirePositiveH5CompanyId(request);
		int p = page != null ? page : 1;
		p = Math.max(1, p);
		int ps = pageSize != null ? pageSize : -1;
		List<Map<String, Object>> data = companyLogisticsEnableListService.getLogisticsEnableList(companyId, p, ps);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商品价格显示设置",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。无业务入参。**da"
					+ "ta 多态**：Redis 无值 → 默认 3 页面结构（cart_page/order_page {market_price:true}；item_page {market_"
					+ "price:true,member_price:false,svip_price:false}）；JSON 对象全量透传；**非法 JSON/null JSON → data="
					+ "null（NON_NULL 序列化省略 data 键）**；非对象 JSON 原值透传。Redis IO 异常 → 422 读取商品价格显示配置失败。只读。",
			operationId = "h5app.wxapp.setting.itemPrice",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=默认/透传对象（非法 JSON → data 省略）。失败：data.status_code=422（读取商品价格显示配置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysItemPriceSettingSuccessEnvelopeDoc.class,
													CompanysItemPriceSettingBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "无配置（默认 3 页面结构）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"cart_page\":{\"market_price\":true},\"order_page\":{\"market_price\":true},\"item_page\":{\"market_price\":true,\"member_price\":false,\"svip_price\":false}}}"),
									@ExampleObject(
											name = "success-null",
											summary = "非法 JSON（data=null → NON_NULL 省略 data 键）",
											value = "{\"code\":200,\"msg\":\"success\"}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis IO 异常（嵌入 422）",
											value = "{\"data\":{\"message\":\"读取商品价格显示配置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/setting/itemPrice", name = "商品价格显示设置")
	public ResponseEntity<ApiResult<Object>> getItemPriceSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		Object data = itemPriceSettingRedisService.getItemPriceSettingForH5(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "已启用语言列表",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：company_id 双源（H5_COMPANY_ID 优先 → **Operator JW"
					+ "T 属性兜底**；均无效 → 401 Dingo 401001）。无业务入参。data：defaultLanguage + enabledLanguages（仅 enabled"
					+ " 且部署支持的语言，FIXED_ORDER zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU；行恒 3 键 code/name/sort）+ update"
					+ "dAt 条件键。只读无业务失败分支。",
			operationId = "h5app.wxapp.setting.language",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id（H5 优先，Operator JWT 兜底）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={defaultLanguage,enabledLanguages[,updatedAt]}。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysLanguageSwitchSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "默认中文（行 3 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"defaultLanguage\":\"zh-CN\",\"enabledLanguages\":[{\"code\":\"zh-CN\",\"name\":\"简体中文\",\"sort\":0}]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或 company_id 双源均无效 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/setting/language", name = "已启用语言列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getLanguageSwitchSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveCompanyIdForLanguageSwitch(request);
		Map<String, Object> data = languageSettingRedisService.getSwitchSetting(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "隐私设置",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。无业务入参；语言=R"
					+ "equestLangTag（Accept-Language）。Redis 按 companyId+lang：data 恒 2 键 pc_privacy_content/h5_p"
					+ "rivacy_content（既有 DTO；无值/非法 JSON/null → 双空串；String.valueOf 规范化）。只读无业务失败分支。",
			operationId = "h5app.wxapp.company.privacy_setting_ck",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={pc_privacy_content,h5_privacy_content}（无配置双空串）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysPrivacySettingSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"pc_privacy_content\":\"PC 隐私政策\",\"h5_privacy_content\":\"H5 隐私政策\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "无配置（双空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"pc_privacy_content\":\"\",\"h5_privacy_content\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/company/privacy_setting_ck", name = "隐私设置")
	public ResponseEntity<ApiResult<PrivacySettingData>> getPrivacySetting(@Parameter(hidden = true) HttpServletRequest request) {
		String lang = RequestLangTag.current(langueProperties);
		long companyId = requirePositiveH5CompanyId(request);
		PrivacySettingData out = companysPrivacySettingService.getPrivacySetting(companyId, lang);
		return ResponseEntity.ok(ApiResult.ok(out));
	}

	private static Map<String, Object> buildWebUrlDefaultQuerySubset(HttpServletRequest request) {
		LinkedHashMap<String, Object> out = new LinkedHashMap<>(2);
		var names = request.getParameterMap();
		if (names.containsKey("mycoach")) {
			out.put("mycoach", request.getParameter("mycoach"));
		}
		if (names.containsKey("aftersales")) {
			out.put("aftersales", request.getParameter("aftersales"));
		}
		return out;
	}

	private static String resolveH5MobileForWebUrl(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> m)) {
			return "";
		}
		Object mobileObj = m.get("mobile");
		if (mobileObj == null) {
			return "";
		}
		return String.valueOf(mobileObj).trim();
	}

	private static long requirePositiveCompanyIdForLanguageSwitch(HttpServletRequest request) {
		long fromH5 = tryPositiveCompanyId(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		if (fromH5 > 0L) {
			return fromH5;
		}
		long fromOperator =
				tryCompanyIdFromOperatorJwt(
						request.getAttribute(
								"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA"));
		if (fromOperator > 0L) {
			return fromOperator;
		}
		throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
	}

	private static long tryCompanyIdFromOperatorJwt(Object raw) {
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			return 0L;
		}
		return tryPositiveCompanyId(ud.get("company_id"));
	}

	private static long tryPositiveCompanyId(Object companyAttr) {
		if (companyAttr instanceof Number n) {
			long id = n.longValue();
			return id > 0L ? id : 0L;
		}
		if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				long id = Long.parseLong(s.trim());
				return id > 0L ? id : 0L;
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		return 0L;
	}

	private static long requirePositiveH5CompanyId(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
			}
		} else {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		return companyId;
	}

}
