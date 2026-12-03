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

package cn.shopex.ecshopx.promotions.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsExtraPointInvalidActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsExtraPointInvalidBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsExtraPointInvalidBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsExtraPointInvalidSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.ExtraPointActivityCreateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-额外积分活动写操作", description = "额外积分活动修改/失效（promotions extrapoint put）")
@RestController("promotionsAdminV1ExtraPointActivityPut")
@RequestMapping("/api/v1/promotions/extrapoint")
public class ExtraPointActivityPutController {

	private final ExtraPointActivityCreateService extraPointActivityCreateService;
	private final LangueProperties langueProperties;

	public ExtraPointActivityPutController(
			ExtraPointActivityCreateService extraPointActivityCreateService,
			LangueProperties langueProperties) {
		this.extraPointActivityCreateService = extraPointActivityCreateService;
		this.langueProperties = langueProperties;
	}

	@Activated(routeAlias = "promotions.extrapoints.update")
	@PutMapping(name = "修改额外积分活动", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateActivity(
			@FlexibleBody Map<String, Object> body, HttpServletRequest request) {
		Map<String, Object> merged = ExtraPointActivityAdminSupport.mergeInput(request, body);
		Map<String, Object> jwt = ExtraPointActivityAdminSupport.readOperatorJwtMap(request);
		long companyId = ExtraPointActivityAdminSupport.readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		String countryCodeTrimmed = Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Map<String, Object> row = extraPointActivityCreateService.createActivity(merged, langTag, false, true);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "额外积分失效",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：@FlexibleBody Map（required=false）；**query 首个非空白值先取，body 同名键覆盖**；仅读取 activity_id。"
							+ "activity_id 空白 → 422「未查询到更新数据」；非数字字符串 → 422「参数「activity_id」格式不正确」（本地化）；"
							+ "company_id+activity_id 查无 / 回读 null → 同「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=失效后回读行（16 键基础，activity_status=end、updated=now；无 storeLists）。"
							+ "副作用：UPDATE activity_status=invalid + updated=now → selectById 回读（不带 company 条件）；**无 @Transactional**；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(promotions.extrapoints.invalid) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.extrapoints.invalid",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "失效请求体（activity_id；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsExtraPointInvalidBodyDoc.class),
											examples = @ExampleObject(name = "body", value = "{\"activity_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=失效后行（16 键基础，end 态）。"
								+ "业务失败：data.status_code=422（未查询到更新数据 / 参数「activity_id」格式不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsExtraPointInvalidSuccessEnvelopeDoc.class,
													PromotionsExtraPointInvalidBizFailEnvelopeDoc.class,
													PromotionsExtraPointInvalidActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "失效成功（16 键，end 态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"company_id\":1,\"type\":\"shop\",\"title\":\"额外积分\",\"tri" +
													"gger_condition\":{},\"condition_value\":2,\"condition_type\":null,\"valid_grade\":[],\"use_shop\":\"0\",\"shop_i" +
													"ds\":[],\"begin_time\":\"2026-12-10 00:00:00\",\"end_time\":\"2026-12-13 00:00:00\",\"created\":\"2026-12-04 08:" +
													"00:00\",\"updated\":\"2026-12-04 09:00:00\",\"activity_status\":\"end\",\"is_forever\":false}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "activity_id 空白/查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.extrapoints.invalid】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态（无事务）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "promotions.extrapoints.invalid")
	@PutMapping(
			value = "/invalid",
			name = "额外积分失效",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateStatusInvalid(
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(hidden = true) HttpServletRequest request) {
		if (body == null) {
			body = Map.of();
		}
		Map<String, Object> merged = ExtraPointActivityAdminSupport.mergeInput(request, body);
		long companyId =
				ExtraPointActivityAdminSupport.readCompanyIdFromOperatorJwtMap(
						ExtraPointActivityAdminSupport.readOperatorJwtMap(request));
		Map<String, Object> row = extraPointActivityCreateService.updateStatusInvalid(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(row));
	}
}
