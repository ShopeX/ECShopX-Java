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

package cn.shopex.ecshopx.kaquan.api.admin.v1;

import cn.shopex.ecshopx.common.util.DataMasking;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardDetailListService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardDetailListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardDetailListLogsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardDetailListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardDetailListValidationFailDoc;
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
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-卡券领取明细", description = "卡券领取列表与使用明细查询（kaquan discount card detail list）")
@RestController("kaquanDiscountCardDetailAdminV1")
@RequestMapping("/api/v1")
public class DiscountCardDetailController {

	private static final String NONE_DISPLAY = "无";

	private final DiscountCardDetailListService discountCardDetailListService;

	public DiscountCardDetailController(DiscountCardDetailListService discountCardDetailListService) {
		this.discountCardDetailListService = discountCardDetailListService;
	}

	@Operation(
			summary = "获取卡券领取列表以及使用明细",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**双分支**：is_use 非空且 ≠\"0\" → 使用明细（kaquan_user_discount_logs，data={list:[13 键行],total_count}，used_time DESC，pageSize 原样无钳制）；"
							+ "否则领取列表（kaquan_user_discount，data={list:[56 键行],count}，end_date ASC/status ASC/id DESC，pageSize >50→50、≤0→20）。"
							+ "card_id 必填整数串（正则 ^-?\\d+$，负数可通过；缺失 → 包装 422 errors.card_id=[\"validation.required\"]，非整数/越界 → [\"validation.integer\"]）；"
							+ "page/pageSize 整数串（缺省 1/10；非整数 → 包装 422 errors.page/pageSize=[\"validation.integer\"]；0/负数不归一，负 offset 可致 SQL 错误 → 真实 500）。"
							+ "mobile/activity_name/status 为 truthy 过滤（空白/\"0\" 视为未传）：mobile 按会员手机号定位 user_id（无会员 → user_id IS NULL）；"
							+ "activity_name LIKE %值%（仅领取列表分支）；status：1→in(1,4,10)且未过期、2→已核销、3→in(1,5,6)且已过期、其他整数→等值、非整数→空结果（仅领取列表分支）。"
							+ "**脱敏**：x-datapass-block 请求头或同名 query 非空 → list 行 username 保留末字前缀 *、mobile 前 3 位+******+第 10 位起（「无」不脱敏）；"
							+ "方法级 @DataPass 拦截器对非豁免账号未获 datapass 授权时设置 request 属性 x-datapass-block=1（本方法开关读取头/query，不读该属性），授权通过时写审计日志。"
							+ "**BadRequest 经专属 DiscountCardControllerExceptionAdvice（assignableTypes 含本控制器，HIGHEST_PRECEDENCE）包装为 HTTP 200"
							+ " {data:{message:\"获取卡券的详细信息出错.\",errors,status_code:422}}**；本方法无 Resource 路径；"
							+ "@Activated(card.detail.list) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO) 包装为 HTTP 200"
							+ "（保留嵌入 500 + 业务码 400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list,count}}（领取列表）或 {code:200,msg:success,data:{list,total_count}}（使用明细）**。"
							+ "副作用：只读查询；datapass 授权通过时写 operator_data_pass_log 审计；GET 不触发类级 @ShopLog 写日志。",
			operationId = "card.detail.list",
			parameters =
					@Parameter(
							in = ParameterIn.HEADER,
							name = "x-datapass-block",
							description = "非空时脱敏 list 行 username/mobile（也可用同名 query 参数；「无」不脱敏）",
							schema = @Schema(type = "string")))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：领取列表成功 → 标准 ApiResult data={list:[56 键行],count}；"
								+ "使用明细成功 → 标准 ApiResult data={list:[13 键行],total_count}；"
								+ "参数校验失败（专属 Advice）→ {data:{message:\"获取卡券的详细信息出错.\",status_code:422,errors}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardDetailListSuccessEnvelopeDoc.class,
													DiscountCardDetailListLogsSuccessEnvelopeDoc.class,
													DiscountCardDetailListValidationFailDoc.class,
													DiscountCardDetailListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-list",
											summary = "领取列表分支（is_use 缺省；行 56 固定键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":1,\"user_id\":10,\"company_id\":38,\"card_id\":1,\"code\":\"C001\","
															+ "\"source_type\":\"local\",\"status\":1,\"card_type\":\"cash\",\"use_platform\":\"mall\","
															+ "\"begin_date\":1780848000,\"end_date\":1783526400,\"get_date\":1780848000,"
															+ "\"title\":\"满减券\",\"color\":\"Color010\",\"discount\":0,\"least_cost\":10000,"
															+ "\"reduce_cost\":1000,\"rel_shops_ids\":\"all\",\"rel_item_ids\":\"all\","
															+ "\"rel_distributor_ids\":\",1,2,\",\"consume_source\":null,\"get_outer_str\":null,"
															+ "\"location_name\":null,\"staff_open_id\":null,\"verify_code\":\"0305419896\","
															+ "\"remark_amount\":null,\"consume_outer_str\":null,\"trans_id\":null,\"fee\":null,"
															+ "\"original_fee\":null,\"location_id\":null,\"use_scenes\":\"ONLINE\","
															+ "\"most_cost\":99999900,\"use_condition\":null,\"is_give_by_friend\":false,"
															+ "\"old_code\":null,\"friend_open_id\":null,\"is_return_back\":false,"
															+ "\"is_chat_room\":false,\"salesperson_id\":null,\"salesperson_code\":null,"
															+ "\"use_limited\":0,\"remain_times\":1,\"use_bound\":0,\"rel_category_ids\":null,"
															+ "\"apply_scope\":\"\",\"used_time\":0,\"expired_time\":0,\"activity_name\":null,"
															+ "\"dm_card_code\":null,\"begin_date_str\":\"2026-06-08 00:00:00\","
															+ "\"end_date_str\":\"2026-07-09 00:00:00\",\"use_all_items\":true,"
															+ "\"status_msg\":\"未核销\",\"username\":\"张三\",\"mobile\":\"13800000000\"}],\"count\":1}}"),
									@ExampleObject(
											name = "success-logs",
											summary = "使用明细分支（is_use=1；行 13 固定键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":1,\"user_id\":10,\"company_id\":38,\"mobile\":\"13800000000\","
															+ "\"username\":\"张三\",\"card_id\":433,\"code\":\"C433\",\"title\":\"新人兑换券\","
															+ "\"card_type\":\"new_gift\",\"shop_name\":\"旗舰店\","
															+ "\"used_time\":\"2026-12-02 12:00:00\",\"used_status\":\"consume\","
															+ "\"used_order\":\"2026120200001\"}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-masked",
											summary = "x-datapass-block 非空（username/mobile 脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":1,\"user_id\":10,\"company_id\":38,\"mobile\":\"138******00\","
															+ "\"username\":\"*三\",\"card_id\":433,\"code\":\"C433\",\"title\":\"新人兑换券\","
															+ "\"card_type\":\"new_gift\",\"shop_name\":\"旗舰店\","
															+ "\"used_time\":\"2026-12-02 12:00:00\",\"used_status\":\"consume\","
															+ "\"used_order\":\"2026120200001\"}],\"total_count\":1}}"),
									@ExampleObject(
											name = "validation-card-id",
											summary = "card_id 缺失（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取卡券的详细信息出错.\",\"status_code\":422,"
															+ "\"errors\":{\"card_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "validation-page",
											summary = "page 非整数（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取卡券的详细信息出错.\",\"status_code\":422,"
															+ "\"errors\":{\"page\":[\"validation.integer\"]}}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【card.detail.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；含 page/pageSize 传 0/负数导致的负 offset SQL 错误。",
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
	@Activated(routeAlias = "card.detail.list")
	@GetMapping(value = "/discountcard/detail/list", name = "获取卡券领取列表以及使用明细")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDiscountCardDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "卡券模板 ID（必填；整数串，正则 ^-?\\d+$，负数可通过；缺失 → 包装 422 errors.card_id=[\"validation.required\"]，非整数/超 Long 范围 → [\"validation.integer\"]）",
					required = true, example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "card_id", required = false) String cardId,
			@Parameter(description = "分支选择：非空且 ≠\"0\" → 使用明细分支（logs）；缺省/空白/\"0\" → 领取列表分支", example = "1",
					schema = @Schema(type = "string"))
			@RequestParam(value = "is_use", required = false) String isUse,
			@Parameter(description = "会员手机号过滤（truthy：空白/\"0\" 视为未传；按 company_id+mobile 定位会员 → user_id 等值；无会员 → user_id IS NULL）",
					example = "13800000000", schema = @Schema(type = "string"))
			@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(description = "活动名模糊过滤（truthy；LIKE %值%；仅领取列表分支生效）", example = "新人活动",
					schema = @Schema(type = "string"))
			@RequestParam(value = "activity_name", required = false) String activityName,
			@Parameter(description = "状态过滤（truthy；仅领取列表分支：1→in(1,4,10)且 end_date>now；2→status=2；3→in(1,5,6)且 end_date<now；其他整数→等值；非整数→空结果）",
					example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "status", required = false) String status,
			@Parameter(description = "页码（整数串；缺省 1；非整数/超 Integer 范围 → 包装 422 errors.page=[\"validation.integer\"]；0/负数不归一，负 offset 可致 SQL 错误 → 真实 500）",
					example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "page", required = false) String page,
			@Parameter(description = "每页条数（整数串；缺省 10；非整数 → 包装 422 errors.pageSize=[\"validation.integer\"]；领取列表分支 >50→50、≤0→20；使用明细分支原样使用，0→空页但 total_count 仍计数，负数可致 SQL 错误）",
					example = "10", schema = @Schema(type = "string"))
			@RequestParam(value = "pageSize", required = false) String pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Map<String, Object> result =
				discountCardDetailListService.query(
						companyId,
						cardId,
						isUse,
						truthyQueryParam(mobile),
						truthyQueryParam(activityName),
						truthyQueryParam(status),
						page,
						pageSize);

		boolean datapassBlock = isDatapassBlock(request);
		if (datapassBlock) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> list = (List<Map<String, Object>>) result.get("list");
			if (list != null) {
				for (Map<String, Object> row : list) {
					Object u = row.get("username");
					if (u != null && !NONE_DISPLAY.contentEquals(u.toString())) {
						row.put("username", DataMasking.maskTruename(u.toString()));
					}
					Object mob = row.get("mobile");
					if (mob != null && !NONE_DISPLAY.contentEquals(mob.toString())) {
						row.put("mobile", DataMasking.maskMobile(mob.toString()));
					}
				}
			}
		}

		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static boolean isDatapassBlock(HttpServletRequest request) {
		String h = request.getHeader("x-datapass-block");
		if (StringUtils.hasText(h)) {
			return true;
		}
		String p = request.getParameter("x-datapass-block");
		return StringUtils.hasText(p);
	}

	/** Optional list filters: empty or {@code "0"} are treated as absent (same as legacy API). */
	private static String truthyQueryParam(String raw) {
		if (!StringUtils.hasText(raw)) {
			return null;
		}
		if ("0".equals(raw.trim())) {
			return null;
		}
		return raw;
	}
}
