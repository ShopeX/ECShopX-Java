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

package cn.shopex.ecshopx.theme.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.CreatePagesAdPlaceRequest;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PagesAdPlaceAuditRequest;
import cn.shopex.ecshopx.theme.service.PagesAdPlaceAuditService;
import cn.shopex.ecshopx.theme.service.PagesAdPlaceCreateService;
import cn.shopex.ecshopx.theme.service.PagesAdPlaceDeleteService;
import cn.shopex.ecshopx.theme.service.PagesAdPlaceGetInfoService;
import cn.shopex.ecshopx.theme.service.PagesAdPlaceListService;
import cn.shopex.ecshopx.theme.service.PagesAdPlaceSubmitService;
import cn.shopex.ecshopx.theme.service.PagesAdPlaceUpdateService;
import cn.shopex.ecshopx.theme.service.PagesAdPlaceWithdrawService;
import cn.shopex.ecshopx.theme.service.dto.PagesAdPlaceListCriteria;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeValidationFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeAdPlaceCreateBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeAdPlaceCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeAdPlaceCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeAdPlaceCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeAdPlaceListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeAdPlaceListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeAdPlaceListActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RequiredArgsConstructor
@Tag(name = "管理端-广告位", description = "弹窗/轮播广告位增删改查/审核（theme pages adplace；popup 与 carousel 共用方法）")
@RestController("themeAdminV1PagesAdPlace")
@RequestMapping("/api/v1")
public class PagesAdPlaceController {

	private final PagesAdPlaceCreateService pagesAdPlaceCreateService;

	private final PagesAdPlaceSubmitService pagesAdPlaceSubmitService;

	private final PagesAdPlaceAuditService pagesAdPlaceAuditService;

	private final PagesAdPlaceWithdrawService pagesAdPlaceWithdrawService;

	private final PagesAdPlaceUpdateService pagesAdPlaceUpdateService;

	private final PagesAdPlaceListService pagesAdPlaceListService;

	private final PagesAdPlaceGetInfoService pagesAdPlaceGetInfoService;

	private final PagesAdPlaceDeleteService pagesAdPlaceDeleteService;

	private final MessageSource messageSource;

	@Operation(
			summary = "广告位列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 无效 → 422）。**同方法服务 /adplace/popup/li"
					+ "st 与 /adplace/carousel/list（springdoc 生成两个 operation，契约一致）**。**page/pageSize 必填**（英文文案校验：缺失/非整数/<1 → 422；pageSize>100 →"
					+ " 422）。ad_type 仅 popup/carousel、audit_status 仅 submitting/processing/approved/rejected（非法"
					+ " → 英文 422）。**operator_type=distributor 时 source_id 过滤=distributor_id 参数（非整数 → 422「店铺 id "
					+ "无效」；缺省 0）**；其他操作员 source_id=0。regionauth_id/id 整数且非 0 才过滤（非法忽略）；name LIKE 模糊；pages **精确匹"
					+ "配**；distributor_id>0 另触发 rel_distributors JOIN 过滤（**多店铺关联可重复行**）；audit_status=submitting"
					+ "/processing 附加 end_time>now；**status 键存在时**：0=未开始（start>now）/1=进行中/2=已结束（end<now，且**抑制 a"
					+ "udit_status 等值过滤**）；其他值忽略。成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}"
					+ "；行恒 24 键（21 实体键+派生 status+rel_tags+rel_distributors）。ORDER BY sort DESC,id DESC。@Activat"
					+ "ed(pages.adplace.popup.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400"
					+ "002/42014）。类级 @ShopLog。",
			operationId = "pages.adplace.carousel.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = true,
						description = "页码（**必填整数≥1**；违规 → 422 英文文案）", example = "1",
						schema = @Schema(type = "string")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = true,
						description = "每页条数（**必填整数 1..100**；违规 → 422 英文文案）", example = "20",
						schema = @Schema(type = "string")),
				@Parameter(name = "regionauth_id", in = ParameterIn.QUERY,
						description = "区域授权ID（整数且非 0 才过滤；非法忽略）", example = "1",
						schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺ID（distributor 操作员：source_id 过滤（非整数 → 422「店铺 id 无效」）；任何操作员 >0 时另 JOIN rel_distributors 过滤）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(name = "id", in = ParameterIn.QUERY,
						description = "广告位ID（整数且非 0 才过滤；非法忽略）", example = "101",
						schema = @Schema(type = "string")),
				@Parameter(name = "name", in = ParameterIn.QUERY,
						description = "广告名称（trim 后 LIKE 模糊）", example = "轮播",
						schema = @Schema(type = "string")),
				@Parameter(name = "ad_type", in = ParameterIn.QUERY,
						description = "广告类型（仅 popup/carousel；非法 → 422「The selected ad type is invalid.」）",
						example = "carousel", schema = @Schema(type = "string", allowableValues = {"popup", "carousel"})),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "投放状态（**键存在即生效**：0=未开始/1=进行中/2=已结束（并抑制 audit_status 等值过滤）；其他值忽略）",
						example = "1", schema = @Schema(type = "string", allowableValues = {"0", "1", "2"})),
				@Parameter(name = "pages", in = ParameterIn.QUERY,
						description = "应用页面（**精确匹配**，非模糊）", example = "index,goods",
						schema = @Schema(type = "string")),
				@Parameter(name = "audit_status", in = ParameterIn.QUERY,
						description = "审核状态（仅 submitting/processing/approved/rejected；submitting/processing 附加 end_time>now；status=2 时等值过滤被抑制）",
						example = "approved", schema = @Schema(type = "string",
						allowableValues = {"submitting", "processing", "approved", "rejected"}))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行恒 24 键）。"
								+ "参数/业务失败：data.status_code=422（英文分页/枚举文案清单见 ThemeAdPlaceListBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeAdPlaceListSuccessEnvelopeDoc.class,
													ThemeAdPlaceListBizFailEnvelopeDoc.class,
													ThemeAdPlaceListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行（24 键含关联数组）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":101,\"co"
													+ "mpany_id\":1,\"regionauth_id\":0,\"use_bound\":1,\"ad_type\":\"carousel\",\"name\":\"首页轮"
													+ "播\",\"pages\":\"index,goods\",\"start_time\":1765000000,\"end_time\":1765600000,\"create"
													+ "d\":1764892800,\"updated\":1764892800,\"setting\":\"[{\\\"image\\\":\\\"https://cdn.exam"
													+ "ple.com/ad/1.jpg\\\",\\\"link\\\":\\\"/goods/3001\\\"}]\",\"auto_play\":1,\"play_interva"
													+ "l\":3,\"auto_close\":0,\"close_delay\":10,\"source_id\":0,\"audit_status\":\"approved\","
													+ "\"audit_remark\":null,\"sort\":0,\"tracking_code\":null,\"status\":1,\"rel_tags\":[{\"ta"
													+ "g_id\":3,\"tag_name\":\"高价值会员\"}],\"rel_distributors\":[{\"distributor_id\":12,\"distrib"
													+ "utor_name\":\"城东门店\"}]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失（嵌入 422 英文文案）",
											value = "{\"data\":{\"message\":\"The page field is required.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pages.adplace.popup.list】\",\"status_code\":500,\"code"
													+ "\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pages.adplace.popup.list")
	@GetMapping(value = { "/adplace/popup/list", "/adplace/carousel/list" }, name = "广告位列表")
	public ApiResult<Map<String, Object>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageParam,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeParam,
			@Parameter(hidden = true) @RequestParam(value = "regionauth_id", required = false) String regionauthIdParam,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdParam,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String idParam,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String nameParam,
			@Parameter(hidden = true) @RequestParam(value = "ad_type", required = false) String adTypeParam,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String statusParam,
			@Parameter(hidden = true) @RequestParam(value = "pages", required = false) String pagesParam,
			@Parameter(hidden = true) @RequestParam(value = "audit_status", required = false) String auditStatusParam) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Object opType = jwt.get("operator_type");
		String operatorType = opType == null ? "" : String.valueOf(opType);

		if (!StringUtils.hasText(pageParam)) {
			throw new BadRequestException("The page field is required.");
		}
		if (!StringUtils.hasText(pageSizeParam)) {
			throw new BadRequestException("The page size field is required.");
		}
		int page;
		int pageSize;
		try {
			page = Integer.parseInt(pageParam.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("The page must be an integer.");
		}
		try {
			pageSize = Integer.parseInt(pageSizeParam.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("The page size must be an integer.");
		}
		if (page < 1) {
			throw new BadRequestException("The page must be at least 1.");
		}
		if (pageSize < 1) {
			throw new BadRequestException("The page size must be at least 1.");
		}
		if (pageSize > 100) {
			throw new BadRequestException("The page size may not be greater than 100.");
		}
		if (StringUtils.hasText(adTypeParam)
				&& !"popup".equals(adTypeParam)
				&& !"carousel".equals(adTypeParam)) {
			throw new BadRequestException("The selected ad type is invalid.");
		}
		if (StringUtils.hasText(auditStatusParam)) {
			String trimmed = auditStatusParam.trim();
			if (!Set.of("submitting", "processing", "approved", "rejected").contains(trimmed)) {
				throw new BadRequestException("The selected audit status is invalid.");
			}
		}

		var b = PagesAdPlaceListCriteria.builder().companyId(companyId);
		if ("distributor".equals(operatorType)) {
			if (StringUtils.hasText(distributorIdParam)) {
				try {
					long parsed = Long.parseLong(distributorIdParam.trim());
					b.sourceId(parsed);
				} catch (NumberFormatException ex) {
					throw new BadRequestException(
							messageSource.getMessage(
									"theme.pages_ad_place.invalid_distributor_id",
									null,
									LocaleContextHolder.getLocale()));
				}
			} else {
				b.sourceId(0L);
			}
		} else {
			b.sourceId(0L);
		}
		if (StringUtils.hasText(regionauthIdParam)) {
			try {
				long value = Long.parseLong(regionauthIdParam.trim());
				if (value != 0L) {
					b.regionauthId(value);
				}
			} catch (NumberFormatException ignored) {
				// skip invalid optional filter
			}
		}
		if (StringUtils.hasText(idParam)) {
			try {
				long value = Long.parseLong(idParam.trim());
				if (value != 0L) {
					b.id(value);
				}
			} catch (NumberFormatException ignored) {
				// skip invalid optional filter
			}
		}
		if (StringUtils.hasText(nameParam)) {
			b.nameContains(nameParam.trim());
		}
		if (StringUtils.hasText(adTypeParam)) {
			b.adType(adTypeParam);
		}
		if (StringUtils.hasText(distributorIdParam)) {
			try {
				long d = Long.parseLong(distributorIdParam.trim());
				if (d > 0L) {
					b.distributorIdForJoin(d);
				}
			} catch (NumberFormatException ignored) {
				// skip invalid optional join filter
			}
		}
		if (StringUtils.hasText(pagesParam)) {
			b.pagesExact(pagesParam);
		}
		if (StringUtils.hasText(auditStatusParam)) {
			String auditForFilter = auditStatusParam.trim();
			if (Set.of("submitting", "processing").contains(auditForFilter)) {
				b.endTimeGt(Instant.now().getEpochSecond());
			}
		}
		boolean hasStatusKey = request.getParameterMap().containsKey("status");
		long now = Instant.now().getEpochSecond();
		if (hasStatusKey) {
			String sv = statusParam == null ? "" : statusParam;
			switch (sv) {
				case "0":
					b.startTimeGt(now);
					break;
				case "1":
					b.startTimeLte(now);
					b.endTimeGte(now);
					break;
				case "2":
					b.endTimeLt(now);
					break;
				default:
					break;
			}
		}
		boolean suppressAuditStatusEq =
				request.getParameterMap().containsKey("status") && "2".equals(statusParam);
		if (StringUtils.hasText(auditStatusParam) && !suppressAuditStatusEq) {
			b.auditStatus(auditStatusParam.trim());
		}
		PagesAdPlaceListCriteria criteria = b.build();
		Map<String, Object> data = pagesAdPlaceListService.getList(criteria, page, pageSize);
		return ApiResult.ok(data);
	}

	@Activated(routeAlias = "pages.adplace.popup.getInfo")
	@GetMapping(value = { "/adplace/popup/{id}", "/adplace/carousel/{id}" }, name = "广告位详情")
	public ApiResult<Object> getInfo(
			HttpServletRequest request,
			@PathVariable("id") String idParam,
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

		Long adPlaceIdResolved = tryParseStrictPositiveLongPathId(idParam);
		if (adPlaceIdResolved == null) {
			return ApiResult.ok(Collections.emptyList());
		}
		long adPlaceId = adPlaceIdResolved;

		Long sourceIdFilter;
		if ("distributor".equals(operatorType)) {
			if (StringUtils.hasText(distributorIdParam)) {
				try {
					sourceIdFilter = Long.parseLong(distributorIdParam.trim());
				} catch (NumberFormatException ex) {
					throw new BadRequestException(
							messageSource.getMessage(
									"theme.pages_ad_place.invalid_distributor_id",
									null,
									LocaleContextHolder.getLocale()));
				}
			} else {
				sourceIdFilter = null;
			}
		} else {
			sourceIdFilter = Long.valueOf(0L);
		}

		Object data = pagesAdPlaceGetInfoService.getInfo(companyId, adPlaceId, sourceIdFilter);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "广告位创建",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**同一方法服务 /adplace/popup 与 /adplace/carousel 两路径（广告类型由 body.ad_type 决定；@Activated 别名恒 pag"
					+ "es.adplace.popup.create）**；springdoc 对双路径映射生成两个 operation（另一路径 operationId 为派生形态），契约内容一致。"
					+ "**类型化 @Valid @FlexibleBody DTO（16 键）**：ad_type（popup|carousel"
					+ "）/name/start_time/end_time/pages 必填（校验失败 → **真实 422「{字段}: {消息}」**，zh_CN 文案见 BodyDoc；end_"
					+ "time 文案「结束时间比天」为原文 typo）；时间字段数字或数字字符串（LenientLong），非法 → 真实 400「请求体格式错误」。**operator_type="
					+ "distributor**：query distributor_id 优先（非整数 → 422「店铺 id 无效」），否则 body.distributor_id 首元素（nu"
					+ "ll → 同 422）；关联仅该店铺、source_id=店铺ID；**非 distributor**：body 数组全量、source_id=0。副作用（@Transacti"
					+ "onal）：INSERT pages_ad_place（**audit_status 恒 submitting**、use_bound 按剔除 null/0 后的店铺关联）+ "
					+ "rel_member_tags + rel_distributors；**服务 catch(Exception) 包装 ResourceException → 200 嵌入 4"
					+ "22（DB 异常文案透传）**。成功为标准 ApiResult {code:200,msg:success,data}（新增行恒 21 键；audit_remark 请求值不落"
					+ "库恒 null）。POST 触发 @ShopLog。",
			operationId = "pages.adplace.carousel.create",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺ID（**仅 operator_type=distributor 生效且优先于 body 数组**；非整数 → 422「店铺 id 无效」；其他操作员忽略）",
						example = "12", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemeAdPlaceCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "创建轮播广告位（限定店铺+人群）",
													value =
													"{\"ad_type\":\"carousel\",\"name\":\"首页轮播\",\"start_time\":1765000000,\"end_time\":17656"
													+ "00000,\"pages\":\"index,goods\",\"rel_tags\":[{\"tag_id\":3}],\"distributor_id\":[12],\""
													+ "setting\":\"[{\\\"image\\\":\\\"https://cdn.example.com/ad/1.jpg\\\",\\\"link\\\":\\\"/g"
													+ "oods/3001\\\"}]\",\"auto_play\":1,\"play_interval\":3}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 21 键新增行（audit_status=submitting）。"
								+ "业务失败：data.status_code=422（company_id 无效 / 店铺 id 无效 / DB 异常原文案）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeAdPlaceCreateSuccessEnvelopeDoc.class,
													ThemeAdPlaceCreateBizFailEnvelopeDoc.class,
													ThemeAdPlaceCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（21 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":101,\"company_id\":1,\"regionauth_id"
													+ "\":0,\"use_bound\":1,\"ad_type\":\"carousel\",\"name\":\"首页轮播\",\"pages\":\"index,goods"
													+ "\",\"start_time\":1765000000,\"end_time\":1765600000,\"created\":1764892800,\"updated\":"
													+ "1764892800,\"setting\":\"[{\\\"image\\\":\\\"https://cdn.example.com/ad/1.jpg\\\",\\\"li"
													+ "nk\\\":\\\"/goods/3001\\\"}]\",\"auto_play\":1,\"play_interval\":3,\"auto_close\":0,\"cl"
													+ "ose_delay\":10,\"source_id\":0,\"audit_status\":\"submitting\",\"audit_remark\":null,\"s"
													+ "ort\":0,\"tracking_code\":null}}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "店铺 id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺 id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pages.adplace.popup.create】\",\"status_code\":500,\"cod"
													+ "e\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：body 非法 JSON / 时间字段非法（LenientLong 解析失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThemeBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "422",
				description = "真实 HTTP 422（@Valid 校验失败）：{code:422,msg:\"{字段}: {消息}\"}（多字段分号拼接）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThemeValidationFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-validation",
												value = "{\"code\":422,\"msg\":\"adType: 广告类型必填\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（服务内异常已包装 422 嵌入）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pages.adplace.popup.create")
	@PostMapping(value = { "/adplace/popup", "/adplace/carousel" }, name = "广告位创建")
	public ApiResult<Map<String, Object>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdParam,
			@Parameter(hidden = true) @Valid @FlexibleBody CreatePagesAdPlaceRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Object opType = jwt.get("operator_type");
		String operatorType = opType == null ? "" : String.valueOf(opType);

		List<Long> distributorIdsForRel;
		long sourceIdForEntity;
		if ("distributor".equals(operatorType)) {
			Long distributorFromRequest = null;
			if (StringUtils.hasText(distributorIdParam)) {
				try {
					distributorFromRequest = Long.parseLong(distributorIdParam.trim());
				} catch (NumberFormatException ex) {
					throw new BadRequestException(
							messageSource.getMessage(
									"theme.pages_ad_place.invalid_distributor_id",
									null,
									LocaleContextHolder.getLocale()));
				}
			} else if (body.getDistributorId() != null && !body.getDistributorId().isEmpty()) {
				Long first = body.getDistributorId().get(0);
				if (first == null) {
					throw new BadRequestException(
							messageSource.getMessage(
									"theme.pages_ad_place.invalid_distributor_id",
									null,
									LocaleContextHolder.getLocale()));
				}
				distributorFromRequest = first;
			}
			distributorIdsForRel = new ArrayList<>();
			distributorIdsForRel.add(distributorFromRequest);
			sourceIdForEntity = distributorFromRequest != null ? distributorFromRequest : 0L;
		} else {
			distributorIdsForRel =
					body.getDistributorId() == null
							? Collections.emptyList()
							: new ArrayList<>(body.getDistributorId());
			sourceIdForEntity = 0L;
		}

		Map<String, Object> data =
				pagesAdPlaceCreateService.create(companyId, distributorIdsForRel, sourceIdForEntity, body);
		return ApiResult.ok(data);
	}

	@Activated(routeAlias = "pages.adplace.popup.update")
	@PutMapping(value = { "/adplace/popup/{id}", "/adplace/carousel/{id}" }, name = "广告位更新")
	public ApiResult<Map<String, Object>> update(
			HttpServletRequest request,
			@PathVariable("id") String idParam,
			@RequestParam(value = "distributor_id", required = false) String distributorIdParam,
			@Valid @FlexibleBody CreatePagesAdPlaceRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Object opType = jwt.get("operator_type");
		String operatorType = opType == null ? "" : String.valueOf(opType);

		long adPlaceId = parsePositiveLongPathId(idParam, "id 无效");

		List<Long> distributorIdsForRel;
		long sourceIdFilter;
		if ("distributor".equals(operatorType)) {
			Long distributorFromRequest = null;
			if (StringUtils.hasText(distributorIdParam)) {
				try {
					distributorFromRequest = Long.parseLong(distributorIdParam.trim());
				} catch (NumberFormatException ex) {
					throw new BadRequestException(
							messageSource.getMessage(
									"theme.pages_ad_place.invalid_distributor_id",
									null,
									LocaleContextHolder.getLocale()));
				}
			} else if (body.getDistributorId() != null && !body.getDistributorId().isEmpty()) {
				Long first = body.getDistributorId().get(0);
				if (first == null) {
					throw new BadRequestException(
							messageSource.getMessage(
									"theme.pages_ad_place.invalid_distributor_id",
									null,
									LocaleContextHolder.getLocale()));
				}
				distributorFromRequest = first;
			}
			distributorIdsForRel = new ArrayList<>();
			distributorIdsForRel.add(distributorFromRequest);
			sourceIdFilter = distributorFromRequest != null ? distributorFromRequest : 0L;
		} else {
			distributorIdsForRel =
					body.getDistributorId() == null
							? Collections.emptyList()
							: new ArrayList<>(body.getDistributorId());
			sourceIdFilter = 0L;
		}

		Map<String, Object> data =
				pagesAdPlaceUpdateService.update(companyId, adPlaceId, sourceIdFilter, distributorIdsForRel, body);
		return ApiResult.ok(data);
	}

	@Activated(routeAlias = "pages.adplace.popup.delete")
	@DeleteMapping(value = { "/adplace/popup/{id}", "/adplace/carousel/{id}" }, name = "广告位删除")
	public ApiResult<Map<String, Object>> delete(
			HttpServletRequest request,
			@PathVariable("id") String idParam,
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

		Long adPlaceId = tryParseStrictPositiveLongPathId(idParam);
		if (adPlaceId == null) {
			return ApiResult.ok(Map.of("status", Boolean.TRUE));
		}

		Long sourceIdFilter;
		if ("distributor".equals(operatorType)) {
			if (StringUtils.hasText(distributorIdParam)) {
				try {
					sourceIdFilter = Long.parseLong(distributorIdParam.trim());
				} catch (NumberFormatException ex) {
					throw new BadRequestException(
							messageSource.getMessage(
									"theme.pages_ad_place.invalid_distributor_id",
									null,
									LocaleContextHolder.getLocale()));
				}
			} else {
				sourceIdFilter = null;
			}
		} else {
			sourceIdFilter = 0L;
		}

		pagesAdPlaceDeleteService.delete(companyId, adPlaceId.longValue(), sourceIdFilter);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@Activated(routeAlias = "pages.adplace.popup.submit")
	@PostMapping(value = { "/adplace/popup/submit/{id}", "/adplace/carousel/submit/{id}" }, name = "广告位提交审核")
	public ApiResult<Map<String, Object>> submit(
			HttpServletRequest request,
			@PathVariable("id") String idParam,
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

		long adPlaceId = parsePositiveLongPathId(idParam, "id 无效");

		Long sourceIdFilter;
		if ("distributor".equals(operatorType)) {
			if (StringUtils.hasText(distributorIdParam)) {
				try {
					sourceIdFilter = Long.parseLong(distributorIdParam.trim());
				} catch (NumberFormatException ex) {
					throw new BadRequestException(
							messageSource.getMessage(
									"theme.pages_ad_place.invalid_distributor_id",
									null,
									LocaleContextHolder.getLocale()));
				}
			} else {
				sourceIdFilter = null;
			}
		} else {
			sourceIdFilter = 0L;
		}

		pagesAdPlaceSubmitService.submit(companyId, adPlaceId, sourceIdFilter);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@Activated(routeAlias = "pages.adplace.popup.audit")
	@PostMapping(value = { "/adplace/popup/audit/{id}", "/adplace/carousel/audit/{id}" }, name = "广告位审核")
	public ApiResult<Map<String, Object>> audit(
			HttpServletRequest request,
			@PathVariable("id") String idParam,
			@RequestParam(value = "distributor_id", required = false) String distributorIdParam,
			@Valid @FlexibleBody PagesAdPlaceAuditRequest body) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Object opType = jwt.get("operator_type");
		String operatorType = opType == null ? "" : String.valueOf(opType);

		long adPlaceId = parsePositiveLongPathId(idParam, "id 无效");

		Long sourceIdFilter;
		if ("distributor".equals(operatorType)) {
			if (StringUtils.hasText(distributorIdParam)) {
				try {
					sourceIdFilter = Long.parseLong(distributorIdParam.trim());
				} catch (NumberFormatException ex) {
					throw new BadRequestException(
							messageSource.getMessage(
									"theme.pages_ad_place.invalid_distributor_id",
									null,
									LocaleContextHolder.getLocale()));
				}
			} else {
				sourceIdFilter = null;
			}
		} else {
			sourceIdFilter = 0L;
		}

		Map<String, Object> data =
				pagesAdPlaceAuditService.audit(companyId, adPlaceId, sourceIdFilter, body);
		return ApiResult.ok(data);
	}

	@Activated(routeAlias = "pages.adplace.popup.withdraw")
	@PostMapping(value = { "/adplace/popup/withdraw/{id}", "/adplace/carousel/withdraw/{id}" }, name = "广告位撤回")
	public ApiResult<Map<String, Object>> withdraw(
			HttpServletRequest request,
			@PathVariable("id") String idParam,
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

		long adPlaceId = parsePositiveLongPathId(idParam, "id 无效");

		Long sourceIdFilter;
		if ("distributor".equals(operatorType)) {
			if (!StringUtils.hasText(distributorIdParam)) {
				throw new BadRequestException(
						messageSource.getMessage(
								"theme.pages_ad_place.invalid_distributor_id",
								null,
								LocaleContextHolder.getLocale()));
			}
			try {
				sourceIdFilter = Long.parseLong(distributorIdParam.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(
						messageSource.getMessage(
								"theme.pages_ad_place.invalid_distributor_id",
								null,
								LocaleContextHolder.getLocale()));
			}
		} else {
			sourceIdFilter = 0L;
		}

		Map<String, Object> data =
				pagesAdPlaceWithdrawService.withdraw(companyId, adPlaceId, sourceIdFilter);
		return ApiResult.ok(data);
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

	private static long parsePositiveLongPathId(String idParam, String invalidMsg) {
		if (idParam == null || !StringUtils.hasText(idParam)) {
			throw new BadRequestException(invalidMsg);
		}
		long result;
		try {
			result = Long.parseLong(idParam.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException(invalidMsg);
		}
		if (result <= 0L) {
			throw new BadRequestException(invalidMsg);
		}
		return result;
	}

	/**
	 * Path segment as decimal integer: strictly positive {@code long}, or {@code null} if blank,
	 * non-numeric, not positive, or out of range.
	 */
	private static Long tryParseStrictPositiveLongPathId(String idParam) {
		if (idParam == null || !StringUtils.hasText(idParam)) {
			return null;
		}
		try {
			long v = Long.parseLong(idParam.trim());
			return v > 0L ? v : null;
		} catch (NumberFormatException ex) {
			return null;
		}
	}
}
