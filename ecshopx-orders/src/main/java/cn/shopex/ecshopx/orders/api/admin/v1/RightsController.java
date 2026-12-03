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

package cn.shopex.ecshopx.orders.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.DateExpressionParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.members.service.admin.MembersUserIdByMobileLookupService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsCreateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsDelayActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsDelayBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsDelaySuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsEmbedded412EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsGetdataActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsGetdataSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsGetdataValidationFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsTransferActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsTransferBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsTransferListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsTransferListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsTransferSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.admin.RightsAdminCreateRightsService;
import cn.shopex.ecshopx.orders.service.admin.RightsAdminDelayRightsService;
import cn.shopex.ecshopx.orders.service.admin.RightsAdminGetRightsInfoService;
import cn.shopex.ecshopx.orders.service.admin.RightsAdminGetRightsListDataService;
import cn.shopex.ecshopx.orders.service.admin.RightsAdminGetRightsListService;
import cn.shopex.ecshopx.orders.service.admin.RightsAdminTransferRightsListService;
import cn.shopex.ecshopx.orders.service.admin.RightsAdminTransferRightsService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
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
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-权益", description = "用户权益数据/列表/新增/转赠/核销详情/延期（orders rights）")
@RestController("ordersAdminV1Rights")
@RequestMapping("/api/v1")
public class RightsController {

	private final RightsAdminCreateRightsService rightsAdminCreateRightsService;
	private final RightsAdminDelayRightsService rightsAdminDelayRightsService;
	private final RightsAdminTransferRightsService rightsAdminTransferRightsService;
	private final RightsAdminGetRightsListDataService rightsAdminGetRightsListDataService;
	private final RightsAdminGetRightsListService rightsAdminGetRightsListService;
	private final RightsAdminTransferRightsListService rightsAdminTransferRightsListService;
	private final RightsAdminGetRightsInfoService rightsAdminGetRightsInfoService;
	private final MembersUserIdByMobileLookupService membersUserIdByMobileLookupService;
	private final ObjectMapper objectMapper;

	public RightsController(
			RightsAdminCreateRightsService rightsAdminCreateRightsService,
			RightsAdminDelayRightsService rightsAdminDelayRightsService,
			RightsAdminTransferRightsService rightsAdminTransferRightsService,
			RightsAdminGetRightsListDataService rightsAdminGetRightsListDataService,
			RightsAdminGetRightsListService rightsAdminGetRightsListService,
			RightsAdminTransferRightsListService rightsAdminTransferRightsListService,
			RightsAdminGetRightsInfoService rightsAdminGetRightsInfoService,
			MembersUserIdByMobileLookupService membersUserIdByMobileLookupService,
			ObjectMapper objectMapper) {
		this.rightsAdminCreateRightsService = rightsAdminCreateRightsService;
		this.rightsAdminDelayRightsService = rightsAdminDelayRightsService;
		this.rightsAdminTransferRightsService = rightsAdminTransferRightsService;
		this.rightsAdminGetRightsListDataService = rightsAdminGetRightsListDataService;
		this.rightsAdminGetRightsListService = rightsAdminGetRightsListService;
		this.rightsAdminTransferRightsListService = rightsAdminTransferRightsListService;
		this.rightsAdminGetRightsInfoService = rightsAdminGetRightsInfoService;
		this.membersUserIdByMobileLookupService = membersUserIdByMobileLookupService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "用户权益数据",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query/form（GET 不读 body）。"
							+ "**严格校验（fieldErrors 收集，一次性返回全部错误）**：user_id/page/pageSize 必填整数（缺失 validation.required、"
							+ "非整数 validation.integer）；page ≥1（validation.min.numeric）；pageSize 1..100（min/max.numeric）；"
							+ "任一错误 → 嵌入 422「获取权益列表出错.」+ **errors 字段映射**。"
							+ "可选：rights_id（0/空白/非法 → 忽略；否则精确）、end_time（真值才生效，DateExpressionParser 解析失败 → "
							+ "422 errors.end_time=validation.date；生效 → end_time > 解析秒）、resource_level_id（资源等级 materialIds "
							+ "**全标签包含过滤**：label_infos 非空且任一 label_id 不在集合 → 剔除）。"
							+ "查询：rights 按 end_time ASC 分页（服务端再夹 page≥1/pageSize 1..100）→ **仅保留 is_valid 且 can_reservation=1 行**"
							+ "（限次权益剩余 0 或预约数〔前 100 条 system/success/not_to_shop/to_the_shop〕≥total_num → 剔除）→ "
							+ "追加首标签 label_id/label_name → valid 优先排序。**分页后过滤，list 行数可少于 pageSize，无 total_count**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 list（行 19 键 + 2 条件键，见 OrdersRightsGetdataRow）。"
							+ "副作用：**无**（只读 rights/reservation_record/资源等级）；GET 不触发 @ShopLog。"
							+ "@Activated(order.rights.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.rights.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 list（可预约权益行，valid 优先）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422[,errors]}}）：获取权益列表出错."
								+ "（errors：user_id/page/pageSize 的 required/integer/min.numeric/max.numeric；end_time 的 validation.date）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRightsGetdataSuccessEnvelopeDoc.class,
													OrdersRightsGetdataValidationFailEnvelopeDoc.class,
													OrdersRightsGetdataActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "权益数据（行 19+2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"rights_id\":1,\"user_id\":1,\"company_id\":1,"
															+ "\"can_reservation\":1,\"rights_name\":\"示例服务\",\"rights_subname\":\"\","
															+ "\"rights_from\":\"管理员手动添加\",\"mobile\":\"13800000000\",\"total_num\":10,"
															+ "\"total_consum_num\":2,\"start_time\":1700000000,\"end_time\":1735660800,"
															+ "\"order_id\":\"\",\"label_infos\":[{\"label_id\":1,\"label_name\":\"示例标签\"}],"
															+ "\"status\":\"valid\",\"is_not_limit_num\":2,\"is_valid\":true,\"total_surplus_num\":8,"
															+ "\"label_id\":1,\"label_name\":\"示例标签\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无可预约权益（list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[]}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "参数校验失败（嵌入 422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取权益列表出错.\",\"status_code\":422,"
															+ "\"errors\":{\"user_id\":[\"validation.required\"],\"pageSize\":[\"validation.max.numeric\"]}}}"),
									@ExampleObject(
											name = "fail-date",
											summary = "end_time 解析失败（嵌入 422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取权益列表出错.\",\"status_code\":422,"
															+ "\"errors\":{\"end_time\":[\"validation.date\"]}}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.rights.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = true,
			description = "用户 ID（**必填整数**；缺失 → errors.validation.required；非整数 → validation.integer）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填整数 ≥1**；缺失/非整数/<1 → errors required/integer/min.numeric）",
			schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填整数 1..100**；缺失/非整数/<1/>100 → errors required/integer/min/max.numeric）",
			schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "rights_id", required = false,
			description = "权益 ID（可选；0/空白/非法 → 忽略；否则精确匹配）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "end_time", required = false,
			description = "到期时间过滤（可选真值才生效；日期表达式解析 → end_time > 解析秒；**解析失败 → 422 errors.end_time=validation.date**）",
			schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "resource_level_id", required = false,
			description = "资源等级 ID（可选；对应 materialIds 全标签包含过滤：label_infos 非空且任一 label_id 不在集合 → 剔除该行）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "order.rights.list")
	@GetMapping(value = "/rights/getdata", name = "用户权益数据")
	public ResponseEntity<?> getRightsListData(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> merged = FlexibleHttpServletParameterMap.toObjectMap(request);
		long companyId = readCompanyIdFromJwt(request);

		LinkedHashMap<String, List<String>> fieldErrors = new LinkedHashMap<>();

		Long userId = null;
		Object userRaw = merged.get("user_id");
		if (userRaw == null || !StringUtils.hasText(String.valueOf(userRaw).trim())) {
			fieldErrors.put("user_id", List.of("validation.required"));
		} else {
			try {
				userId = Long.parseLong(String.valueOf(userRaw).trim());
			} catch (NumberFormatException e) {
				fieldErrors.put("user_id", List.of("validation.integer"));
			}
		}

		Integer page = null;
		Object pageRaw = merged.get("page");
		if (pageRaw == null || !StringUtils.hasText(String.valueOf(pageRaw).trim())) {
			fieldErrors.put("page", List.of("validation.required"));
		} else {
			try {
				page = Integer.parseInt(String.valueOf(pageRaw).trim());
			} catch (NumberFormatException e) {
				fieldErrors.put("page", List.of("validation.integer"));
			}
		}
		if (page != null && page < 1) {
			fieldErrors.put("page", List.of("validation.min.numeric"));
		}

		Integer pageSize = null;
		Object pageSizeRaw = merged.get("pageSize");
		if (pageSizeRaw == null || !StringUtils.hasText(String.valueOf(pageSizeRaw).trim())) {
			fieldErrors.put("pageSize", List.of("validation.required"));
		} else {
			try {
				pageSize = Integer.parseInt(String.valueOf(pageSizeRaw).trim());
			} catch (NumberFormatException e) {
				fieldErrors.put("pageSize", List.of("validation.integer"));
			}
		}
		if (pageSize != null && pageSize < 1) {
			fieldErrors.put("pageSize", List.of("validation.min.numeric"));
		}
		if (pageSize != null && pageSize > 100) {
			fieldErrors.put("pageSize", List.of("validation.max.numeric"));
		}

		if (!fieldErrors.isEmpty()) {
			throw new BadRequestException("获取权益列表出错.", fieldErrors);
		}

		Long optionalRightsId = parseOptionalRightsId(merged.get("rights_id"));

		Integer optionalEndTimeEpoch = null;
		Object endTimeRaw = merged.get("end_time");
		if (isTruthyOptionalFilterValue(endTimeRaw)) {
			Long sec = DateExpressionParser.parseToEpochSecond(endTimeRaw, ZoneId.systemDefault());
			if (sec == null) {
				throw new BadRequestException(
						"获取权益列表出错.", Map.of("end_time", List.of("validation.date")), 422);
			}
			optionalEndTimeEpoch = sec.intValue();
		}

		String resourceLevelIdRaw =
				merged.get("resource_level_id") == null
						? ""
						: String.valueOf(merged.get("resource_level_id")).trim();

		Map<String, Object> data =
				rightsAdminGetRightsListDataService.getRightsListData(
						companyId,
						userId,
						page,
						pageSize,
						optionalRightsId,
						optionalEndTimeEpoch,
						resourceLevelIdRaw);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Long parseOptionalRightsId(Object rRaw) {
		if (rRaw == null) {
			return null;
		}
		if (rRaw instanceof Number n) {
			if (n.longValue() == 0L) {
				return null;
			}
			return n.longValue();
		}
		String rs = String.valueOf(rRaw).trim();
		if (!StringUtils.hasText(rs) || "0".equals(rs)) {
			return null;
		}
		try {
			return Long.parseLong(rs);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * Whether an optional list filter should take effect: {@code true} only for a present,
	 * non-false boolean, a non-zero number, or a non-empty string that is not {@code "0"}.
	 */
	private static boolean isTruthyOptionalFilterValue(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Boolean b) {
			return b;
		}
		if (v instanceof Number n) {
			return n.longValue() != 0L;
		}
		String s = String.valueOf(v).trim();
		return !s.isEmpty() && !"0".equals(s);
	}

	@Operation(
			summary = "权益列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query/form（GET 不读 body）。"
							+ "分页：page 缺省 1（<1 归 1）；pageSize 缺省 20（≤0 归 20，**上限 1000**）；宽松 parseInt。"
							+ "过滤与导出权益端点共用（RightsExportFilterAssembler）：mobile（**纯数字非 0** 才生效：查会员 → user_id，查无 → 加密列匹配）、"
							+ "user_id（逗号多值 in/单值 eq）、valid（**键存在即生效**：1 → status=valid，0/非法 → 非 valid）、"
							+ "date_begin/date_end（**end_time 范围 gt/lt**，日期表达式 Asia/Shanghai，begin 非空非 \"0\" 才生效）、"
							+ "rights_from（非 \"0\" 精确）、order_id（非 \"0\" parseLong 精确）、shop_id（逗号多店铺会员交集；"
							+ "**交集为空 → {list:[],total_count:0}**）。"
							+ "查询：created DESC 分页；行 = 次卡视图 19 键 + operator_desc/created/updated + **order_id 覆写 Long（null → 0）**；"
							+ "**不做可预约/有效性过滤**（区别于 getdata）。"
							+ "**DataPass 遮罩**（属性/query x-datapass-block 真值）→ mobile 脱敏。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list/total_count（行 22 键，见 OrdersRightsListRow）。"
							+ "副作用：**无**（只读 + 会员/店铺 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(order.rights.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.rights.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list/total_count（行 22 键）。"
								+ "本方法无 BadRequest/Resource 路径（过滤全宽松）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRightsListSuccessEnvelopeDoc.class,
													OrdersRightsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "权益列表（行 22 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"rights_id\":1,\"user_id\":1,\"company_id\":1,"
															+ "\"can_reservation\":1,\"rights_name\":\"示例服务\",\"rights_subname\":\"\","
															+ "\"rights_from\":\"管理员手动添加\",\"mobile\":\"13800000000\",\"total_num\":10,"
															+ "\"total_consum_num\":2,\"start_time\":1700000000,\"end_time\":1735660800,"
															+ "\"order_id\":202311010001,\"label_infos\":[{\"label_id\":1,\"label_name\":\"示例标签\"}],"
															+ "\"status\":\"valid\",\"is_not_limit_num\":2,\"is_valid\":true,\"total_surplus_num\":8,"
															+ "\"operator_desc\":\"\",\"created\":1700000000,\"updated\":1700000000}],\"total_count\":25}}"),
									@ExampleObject(
											name = "success-empty-shop",
											summary = "店铺会员交集为空（list []，total_count 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.rights.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；宽松 parseInt，<1 归 1）", schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20；≤0 归 20；**上限 1000**）", schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "mobile", required = false,
			description = "会员手机号（**纯数字非 0** 才生效；查得会员 → user_id；查无 → 加密 mobile 列匹配）",
			schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
			description = "用户 ID（逗号分隔多值 in / 单值 eq）", schema = @Schema(type = "string"), example = "1,2")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "valid", required = false,
			description = "有效性过滤（**键存在即生效**：1 → status=valid；0/非法 → 非 valid；键缺失不过滤）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "date_begin", required = false,
			description = "到期时间起（**end_time > 解析秒**；日期表达式 Asia/Shanghai；非空非 \"0\" 才生效）",
			schema = @Schema(type = "string"), example = "2023-11-01")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "date_end", required = false,
			description = "到期时间止（end_time < 解析秒；仅 date_begin 生效时参与）", schema = @Schema(type = "string"), example = "2023-12-31")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "rights_from", required = false,
			description = "权益来源（非 \"0\" 精确匹配）", schema = @Schema(type = "string"), example = "管理员手动添加")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_id", required = false,
			description = "订单 ID（非 \"0\" parseLong 精确匹配）", schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "shop_id", required = false,
			description = "店铺 ID（逗号分隔；同时属于所有店铺的会员交集；**交集为空 → 空列表**）",
			schema = @Schema(type = "string"), example = "1,2")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "DataPass 遮罩开关（真值 → mobile 脱敏；亦可由 DataPass 拦截器写请求属性）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@Activated(routeAlias = "order.rights.list.get")
	@GetMapping(value = "/rights/list", name = "权益列表")
	public ApiResult<Map<String, Object>> getRightsList(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(rightsAdminGetRightsListService.getRightsList(companyId, request));
	}

	@Operation(
			summary = "新增权益",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参双通道：merged=query/form + @FlexibleBody body（**body 覆盖**）；仅读 mobile/itemids 2 键："
							+ "mobile trim 空白/\"0\" → **控制器直写嵌入 412「请填写手机号」**；公司内非会员 → 412「当前手机号不是会员」；"
							+ "itemids 支持 Number 单值/JSON 数组/数组字符串 \"[1,2]\"/单数字串（**裸逗号串 \"1,2\" 视为空** → 412「请选择新增权益的商品」；"
							+ "非法元素/JSON 解析失败 → 嵌入 422「商品ID格式错误」）。"
							+ "应用：商品查无 → 422「商品不存在」；**item_type≠services 静默跳过（仍返回成功）**；"
							+ "consume_type=all → 单条权益（FIX_TIME_RANGE 商品起止 / FIX_TERM 今天起 fixed_term 天；配置缺失 → 422「商品权益日期配置不完整」）；"
							+ "every → 按商品类型标签逐条权益（limit_time 天/标签次数/可预约）；其他 consume_type 静默跳过。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：逐商品 INSERT rights（rights_from=管理员手动添加，status=valid，每条 **REQUIRES_NEW 独立事务**，"
							+ "部分成功后失败不回滚已插入行）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.rights.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.rights.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "新增权益请求体（mobile/itemids 均必填；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersRightsCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"mobile\":\"13800000000\",\"itemids\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（非 services 商品静默跳过也成功）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：**412**（请填写手机号 / 请选择新增权益的商品 / 当前手机号不是会员，控制器直写）；"
								+ "422（商品ID格式错误 / 商品不存在 / 商品权益日期配置不完整）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRightsCreateSuccessEnvelopeDoc.class,
													OrdersRightsEmbedded412EnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersRightsCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号缺失（嵌入 412）",
											value = "{\"data\":{\"message\":\"请填写手机号\",\"status_code\":412}}"),
									@ExampleObject(
											name = "fail-not-member",
											summary = "非会员（嵌入 412）",
											value = "{\"data\":{\"message\":\"当前手机号不是会员\",\"status_code\":412}}"),
									@ExampleObject(
											name = "fail-itemids",
											summary = "itemids 格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品ID格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.rights.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；会员二次 lookup 竞态 IllegalStateException 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "order.rights.add")
	@PostMapping(value = "/rights", name = "新增权益", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> createRights(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);

		Object m0 = merged.get("mobile");
		String mobile = m0 == null ? null : String.valueOf(m0).trim();
		if (!StringUtils.hasText(mobile) || "0".equals(mobile)) {
			return dingoEmbeddedError(412, "请填写手机号");
		}

		List<Long> itemIds = parseItemIds(merged.get("itemids"));
		if (itemIds.isEmpty()) {
			return dingoEmbeddedError(412, "请选择新增权益的商品");
		}

		Long userId = membersUserIdByMobileLookupService.findUserIdByCompanyAndPlainMobile(companyId, mobile);
		if (userId == null) {
			return dingoEmbeddedError(412, "当前手机号不是会员");
		}

		rightsAdminCreateRightsService.createRights(companyId, itemIds, mobile);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "转赠权益",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参双通道：merged=query/form + @FlexibleBody body（**body 覆盖**）；仅读 4 键："
							+ "rights_id（**必填**：null/Number 0/空白/\"0\" → **控制器直写嵌入 412「权益id必填」**；"
							+ "非数字 → ResourceException「rights_id={值}的权益不存在」嵌入 422；查无同文案；公司不符 → 422「权益不存在」）、"
							+ "transfer_mobile（**实际必填**：trim 空白/\"0\" → 412「请填写转让手机号」；公司内非会员 → 412「当前转让手机号不是会员」）、"
							+ "mobile（可选，**通常被忽略**：该会员有权益行〔end_time ASC 首条〕时用其解密手机号记日志，仅无行时回退本值）、"
							+ "remark（可选，String.valueOf 原样不 trim 入日志）。权益 user_id null/0 → 412「请填写手机号」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：INSERT rights_transfer_logs + UPDATE rights SET mobile=转让手机号明文・user_id=转让会员・updated"
							+ "（0 行 → 422「权益不存在」；≠1 行 → 422「更新权益失败」）；**无 @Transactional**（日志先插入，UPDATE 失败不回滚日志）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(order.rights.transfer) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.rights.transfer",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "转赠权益请求体（rights_id/transfer_mobile 必填；mobile/remark 可选；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersRightsTransferBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"rights_id\":1,\"transfer_mobile\":\"13900139000\","
																			+ "\"mobile\":\"13800138000\",\"remark\":\"客户申请转让\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：**412**（权益id必填 / 请填写手机号 /"
								+ " 请填写转让手机号 / 当前转让手机号不是会员，控制器直写）；"
								+ "422（rights_id={值}的权益不存在 / 权益不存在 / 更新权益失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRightsTransferSuccessEnvelopeDoc.class,
													OrdersRightsEmbedded412EnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersRightsTransferActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "转赠成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-rightsid",
											summary = "权益id缺失（嵌入 412）",
											value = "{\"data\":{\"message\":\"权益id必填\",\"status_code\":412}}"),
									@ExampleObject(
											name = "fail-transfer-mobile",
											summary = "转让手机号缺失（嵌入 412）",
											value = "{\"data\":{\"message\":\"请填写转让手机号\",\"status_code\":412}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "权益非数字/查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"rights_id=abc的权益不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.rights.transfer】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Activated(routeAlias = "order.rights.transfer")
	@PutMapping(value = "/transfer/rights", name = "转赠权益", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> transferRights(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);

		Object rightsRaw = merged.get("rights_id");
		if (rightsRaw == null) {
			return dingoEmbeddedError(412, "权益id必填");
		}
		if (rightsRaw instanceof Number && ((Number) rightsRaw).longValue() == 0L) {
			return dingoEmbeddedError(412, "权益id必填");
		}
		String rightsStr = String.valueOf(rightsRaw).trim();
		if (!StringUtils.hasText(rightsStr) || "0".equals(rightsStr)) {
			return dingoEmbeddedError(412, "权益id必填");
		}
		long rightsId;
		try {
			rightsId = Long.parseLong(rightsStr);
		} catch (NumberFormatException e) {
			throw new ResourceException("rights_id=" + rightsStr + "的权益不存在");
		}

		String mobile = merged.get("mobile") == null ? null : String.valueOf(merged.get("mobile")).trim();
		String transferMobile =
				merged.get("transfer_mobile") == null
						? null
						: String.valueOf(merged.get("transfer_mobile")).trim();
		String remark = merged.get("remark") == null ? null : String.valueOf(merged.get("remark"));

		RightsAdminTransferRightsService.TransferRightsResult r =
				rightsAdminTransferRightsService.transferRights(
						companyId, rightsId, mobile, transferMobile, remark);
		if (r instanceof RightsAdminTransferRightsService.Embedded412 e) {
			return dingoEmbeddedError(412, e.message());
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "转赠权益列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query（GET 不读 body）。"
							+ "过滤：company_id + rights_id（真值且 parseLong 成功才精确，非法忽略）"
							+ "+ mobile（真值 → **加密后 (mobile=enc OR transfer_mobile=enc)**）"
							+ "+ user_id（真值且 parseLong 成功 → (user_id=uid OR transfer_user_id=uid)）；0/空白视为未传。"
							+ "分页：page 缺省 1（<1 归 1）；pageSize 缺省 20（≤0 归 20，**上限 1000**）；排序 created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list/total_count（Long；**list 在前**）；"
							+ "行恒 12 键：转赠日志 11 键（**无 updated**；mobile/transfer_mobile 存储值原样〔通常密文〕）"
							+ "+ rights_name（本页 rights_id 查 rights〔end_time ASC **上限 100**〕，null/查无/超上限 → null，见 OrdersRightsTransferListRow）。"
							+ "DataPass 遮罩（@DataPass；属性/query x-datapass-block 真值）：mobile/transfer_mobile 非 null → "
							+ "**先解密再 maskMobile**（前3+******+第10位起）。"
							+ "副作用：**无**（只读 + 权益名 lookup）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径（过滤全宽松）。"
							+ "@Activated(order.rights.transfer.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "order.rights.transfer.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list/total_count（行 12 键）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRightsTransferListSuccessEnvelopeDoc.class,
													OrdersRightsTransferListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "转赠日志列表（行 12 键；此例 DataPass 开启已掩码）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"rights_id\":1,\"user_id\":1,"
															+ "\"transfer_user_id\":2,\"mobile\":\"138******00\",\"transfer_mobile\":\"139******00\","
															+ "\"company_id\":1,\"remark\":\"客户申请转让\",\"operator_id\":null,\"operator\":null,"
															+ "\"created\":1700000000,\"rights_name\":\"示例权益\"}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-plain",
											summary = "DataPass 关闭（mobile 存储密文原样、transfer_mobile 明文）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"rights_id\":1,\"user_id\":1,"
															+ "\"transfer_user_id\":2,\"mobile\":\"enc:xxxx\",\"transfer_mobile\":\"13900139000\","
															+ "\"company_id\":1,\"remark\":\"客户申请转让\",\"operator_id\":null,\"operator\":null,"
															+ "\"created\":1700000000,\"rights_name\":\"示例权益\"}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录（list []，total_count=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【order.rights.transfer.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；<1 归 1；非法归缺省；无上限）", schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20；≤0 归 20；**上限 1000**）", schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "rights_id", required = false,
			description = "权益 ID（真值且 parseLong 成功才精确匹配；非法/0/空白忽略）", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "mobile", required = false,
			description = "手机号（真值 → 加密后 (mobile=enc OR transfer_mobile=enc) 双向匹配；0/空白忽略）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
			description = "用户 ID（真值且 parseLong 成功 → (user_id=uid OR transfer_user_id=uid) 双向匹配；非法/0/空白忽略）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "DataPass 遮罩开关（真值 → mobile/transfer_mobile 先解密再前3+******+第10位起；亦可由 DataPass 拦截器写请求属性）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@Activated(routeAlias = "order.rights.transfer.list")
	@GetMapping(value = "/transfer/rights/list", name = "转赠权益列表")
	public ApiResult<Map<String, Object>> transferRightsList(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(rightsAdminTransferRightsListService.transferRightsList(companyId, request));
	}

	@Operation(
			summary = "权益核销详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "**方法体不读 JWT company_id（无公司过滤，跨公司日志可读，仅拦截器鉴权）**。"
							+ "入参仅 query rights_id（可选：**键缺失 → rights_id IS NULL 条件**；纯数字串 → eq；非数字串 → 原串字符串匹配）。GET 不读 body。"
							+ "查询：rights_operate_logs created DESC，**固定前 100 条**（无分页参数）；total_count 超 int 截断。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 logs（恒 2 键 total_count/list；"
							+ "行恒 11 键操作日志，与权益延期返回同构，见 OrdersRightsInfoRow）。"
							+ "副作用：**无**（只读）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(rights.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "rights.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data.logs 恒 2 键 total_count/list（行 11 键）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRightsInfoSuccessEnvelopeDoc.class,
													OrdersRightsInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销详情（logs 2 键，行 11 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"logs\":{\"total_count\":1,\"list\":[{\"id\":1,"
															+ "\"rights_id\":1,\"user_id\":1,\"company_id\":1,\"remark\":\"客户申请延期\",\"operator_id\":1,"
															+ "\"operator\":null,\"original_date\":1700000000,\"delay_date\":1735660800,"
															+ "\"created\":1700000000,\"updated\":null}]}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无日志（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"logs\":{\"total_count\":0,\"list\":[]}}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【rights.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）。"
								+ "方法体不抛 UnauthorizedException（不读 JWT）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "rights_id", required = false,
			description = "权益 ID（可选：**键缺失 → 查 rights_id IS NULL 的日志**；纯数字 → 精确；非数字串 → 原串字符串匹配）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "rights.info")
	@GetMapping(value = "/rights/info", name = "权益核销详情")
	public ResponseEntity<?> getRightsInfo(@Parameter(hidden = true) HttpServletRequest request) {
		Object rightsRaw = FlexibleHttpServletParameterMap.toObjectMap(request).get("rights_id");
		Map<String, Object> logsPayload = rightsAdminGetRightsInfoService.getRightsInfo(rightsRaw);
		return ResponseEntity.ok(ApiResult.ok(Map.of("logs", logsPayload)));
	}

	@Operation(
			summary = "权益延期",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_id 宽松读（缺失/非法 → null，仅日志）。"
							+ "入参双通道：merged=query/form + @FlexibleBody body（**body 覆盖**）；3 键均必填："
							+ "rights_id（null/0/空白/\"0\"/非数字 → **嵌入 412「权益id必填」**）、delay_date（null/空白 → 412「请填写延期日期」；"
							+ "epoch 秒串/yyyy-MM-dd〔Asia/Shanghai 零点〕/ISO Instant；**解析失败/超 int 静默归 0（1970，置过期）**）、"
							+ "remark（trim 空白 → 412「请填写此次操作备注」）。"
							+ "校验链：权益查无（**selectById 不分公司**）→ 422「rights_id={id}的权益不存在」；公司匹配 UPDATE 0 行 → 422「权益不存在」；"
							+ "≠1 行 → 422「更新权益结束日期失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 11 键=新插入延期操作日志行（见 OrdersRightsDelayData；"
							+ "operator/updated 恒 null，original_date=原 end_time）。"
							+ "副作用（@Transactional）：UPDATE rights SET end_time/status=valid/updated + INSERT rights_operate_logs；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(rights.delay) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "rights.delay",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "权益延期请求体（rights_id/delay_date/remark 均必填；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersRightsDelayBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"rights_id\":1,\"delay_date\":\"2024-12-31\",\"remark\":\"客户申请延期\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 11 键延期日志行。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：**412**（权益id必填 / 请填写延期日期 / 请填写此次操作备注）；"
								+ "422（rights_id={id}的权益不存在 / 权益不存在 / 更新权益结束日期失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRightsDelaySuccessEnvelopeDoc.class,
													OrdersRightsEmbedded412EnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersRightsDelayActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "延期成功（data 11 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"rights_id\":1,\"user_id\":1,\"company_id\":1,"
															+ "\"remark\":\"客户申请延期\",\"operator_id\":1,\"operator\":null,\"original_date\":1700000000,"
															+ "\"delay_date\":1735660800,\"created\":1700000000,\"updated\":null}}"),
									@ExampleObject(
											name = "fail-rightsid",
											summary = "rights_id 无效（嵌入 412）",
											value = "{\"data\":{\"message\":\"权益id必填\",\"status_code\":412}}"),
									@ExampleObject(
											name = "fail-remark",
											summary = "备注缺失（嵌入 412）",
											value = "{\"data\":{\"message\":\"请填写此次操作备注\",\"status_code\":412}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "权益查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"rights_id=1的权益不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【rights.delay】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Activated(routeAlias = "rights.delay")
	@PostMapping(value = "/rights/delay", name = "权益延期", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> delayRights(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);

		Object rightsRaw = merged.get("rights_id");
		if (rightsRaw == null) {
			return dingoEmbeddedError(412, "权益id必填");
		}
		if (rightsRaw instanceof Number && ((Number) rightsRaw).longValue() == 0L) {
			return dingoEmbeddedError(412, "权益id必填");
		}
		String rightsStr = String.valueOf(rightsRaw).trim();
		if (!StringUtils.hasText(rightsStr) || "0".equals(rightsStr)) {
			return dingoEmbeddedError(412, "权益id必填");
		}
		long rightsId;
		try {
			rightsId = Long.parseLong(rightsStr);
		} catch (NumberFormatException e) {
			return dingoEmbeddedError(412, "权益id必填");
		}

		Object delayRaw = merged.get("delay_date");
		if (delayRaw == null) {
			return dingoEmbeddedError(412, "请填写延期日期");
		}
		String delayStr = String.valueOf(delayRaw).trim();
		if (!StringUtils.hasText(delayStr)) {
			return dingoEmbeddedError(412, "请填写延期日期");
		}

		String remark =
				merged.get("remark") == null ? "" : String.valueOf(merged.get("remark")).trim();
		if (!StringUtils.hasText(remark)) {
			return dingoEmbeddedError(412, "请填写此次操作备注");
		}

		Map<String, Object> data =
				rightsAdminDelayRightsService.delayRights(
						companyId,
						rightsId,
						delayStr,
						remark,
						readOptionalOperatorIdFromJwt(request));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static ResponseEntity<Map<String, Object>> dingoEmbeddedError(int statusCode, String message) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		return ResponseEntity.ok(Map.of("data", data));
	}

	private List<Long> parseItemIds(Object raw) {
		if (raw == null) {
			return List.of();
		}
		if (raw instanceof Number n) {
			return List.of(n.longValue());
		}
		if (raw instanceof List<?> list) {
			return parseItemIdListElements(list);
		}
		if (raw instanceof CharSequence) {
			String t = raw.toString().trim();
			if (t.isEmpty()) {
				return List.of();
			}
			if (t.contains(",") && !t.startsWith("[")) {
				return List.of();
			}
			if (t.startsWith("[")) {
				try {
					List<?> arr = objectMapper.readValue(t, new TypeReference<List<?>>() {});
					return parseItemIdListElements(arr);
				} catch (JsonProcessingException e) {
					throw new BadRequestException("商品ID格式错误");
				}
			}
			try {
				return List.of(Long.parseLong(t));
			} catch (NumberFormatException e) {
				throw new BadRequestException("商品ID格式错误");
			}
		}
		throw new BadRequestException("商品ID格式错误");
	}

	private List<Long> parseItemIdListElements(List<?> list) {
		List<Long> out = new ArrayList<>(list.size());
		for (Object el : list) {
			out.add(parseOneItemId(el));
		}
		return out;
	}

	private long parseOneItemId(Object el) {
		if (el == null) {
			throw new BadRequestException("商品ID格式错误");
		}
		if (el instanceof Number n) {
			return n.longValue();
		}
		String s = String.valueOf(el).trim();
		if (!StringUtils.hasText(s)) {
			throw new BadRequestException("商品ID格式错误");
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			throw new BadRequestException("商品ID格式错误");
		}
	}

	private static Long readOptionalOperatorIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> jwt)) {
			return null;
		}
		if (!jwt.containsKey("operator_id")) {
			return null;
		}
		Object op = jwt.get("operator_id");
		if (op == null) {
			return null;
		}
		try {
			return Long.parseLong(String.valueOf(op).trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
