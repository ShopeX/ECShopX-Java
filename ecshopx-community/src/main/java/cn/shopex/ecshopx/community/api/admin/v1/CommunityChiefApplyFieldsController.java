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

package cn.shopex.ecshopx.community.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefApplyFieldCreateBodyDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefApplyFieldListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefApplyFieldStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefApplyFieldUpdateBodyDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefApplyFieldWriteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.espier.service.config.ConfigRequestFieldsApplicationService;
import cn.shopex.ecshopx.espier.service.config.ConfigRequestFieldsConstants;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Community 团长申请字段配置（管理端）", description = "团长申请动态字段的列表、创建、开关、修改与删除")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false
)
@AdminAuth
@ShopLog
@RestController("communityAdminV1ChiefApplyFields")
@RequestMapping("/api/v1/community")
public class CommunityChiefApplyFieldsController {

	private final ConfigRequestFieldsApplicationService configRequestFieldsApplicationService;
	private final LangueProperties langueProperties;

	public CommunityChiefApplyFieldsController(
			ConfigRequestFieldsApplicationService configRequestFieldsApplicationService,
			LangueProperties langueProperties) {
		this.configRequestFieldsApplicationService = configRequestFieldsApplicationService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "配置字段列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非整数经 unauthorized=true"
							+ " 包装为 401001）。模块固定 module_type=2 社区团购团长信息。"
							+ " 分页：page 缺省 1、page_size 缺省 10（int 绑定，非整数 → HTTP 400「参数类型错误: {name}」；"
							+ "无上下限校验）；distributor_id 仅 distributor JWT（宽松解析缺省 0，非 distributor 恒 0）。"
							+ " **懒初始化副作用**：查询前校验预置字段数（must keys + 配置 is_open 真值默认项），"
							+ "数量不符时按配置重建/补齐预置字段行（create/updateInfo/updateSwitch，失败仅记日志）。"
							+ " data={total_count,list:[行 24 键（同创建/修改）]}；id 倒序；"
							+ "行 label/validate_condition/alert_required_message 按请求语言从多语言分片表覆盖"
							+ "（RequestLangTag，缺省语言由 LangueProperties 配置）。",
			operationId = "community.chief.apply_field.list",
			parameters = {
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT 读取；宽松整数解析，缺失/非法按 0；决定字段维度与懒初始化目标）",
						example = "12")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}（行 24 键见"
								+ " CommunityChiefApplyFieldRow）；业务失败也走 HTTP 200：data.status_code=422"
								+ "（配置字段数据解析失败等）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefApplyFieldListSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 个字段（行 24 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"id\":101,\"company_id\":1,"
															+ "\"distributor_id\":0,\"module_type\":2,\"label\":\"紧急联系人\","
															+ "\"key_name\":\"9e107d9d372bb6826bd81d3542a419d6\","
															+ "\"is_preset\":0,\"is_open\":1,\"is_required\":1,\"is_edit\":1,"
															+ "\"field_type\":1,\"validate_condition\":[],"
															+ "\"alert_required_message\":\"请填写紧急联系人\","
															+ "\"alert_validate_message\":\"格式不正确\","
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"field_type_desc\":\"文本\","
															+ "\"created_desc\":\"2023-11-15 06:13:20\","
															+ "\"updated_desc\":\"2023-11-15 06:13:20\","
															+ "\"is_must_start_required\":0,\"is_default\":0,"
															+ "\"module_type_desc\":\"社区团购团长信息\","
															+ "\"range\":[],\"radio_list\":[]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无字段（无预置配置时）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"分页参数类型绑定失败（MethodArgumentTypeMismatchException）：HTTP 400"
								+ " ApiResult.fail(400, \"参数类型错误: {name}\")（NON_NULL，data 省略；schema 同 plain code/msg 形态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-page",
												summary = "page 非整数（code 为 400）",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value =
														"{\"code\":403,\"msg\":\"您没有操作权限【community.chief.apply_field.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.apply_field.list")
	@GetMapping(value = "/chief/apply_fields", name = "配置字段列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> list(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（缺省 1；int 绑定，非整数 HTTP 400；无下限校验）", example = "1")
					@RequestParam(value = "page", defaultValue = "1") int page,
			@Parameter(description = "每页条数（缺省 10；int 绑定，非整数 HTTP 400；无上限校验）", example = "10")
					@RequestParam(value = "page_size", defaultValue = "10") int pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		int companyId = parseCompanyId(cid);

		String operatorType = stringVal(ud.get("operator_type"));
		int distributorId = 0;
		if ("distributor".equals(operatorType)) {
			distributorId = parseIntLoose(request.getParameter("distributor_id"), 0);
		}

		Map<String, Object> data =
				configRequestFieldsApplicationService.listPaginatedForAdmin(
						companyId,
						ConfigRequestFieldsConstants.MODULE_TYPE_CHIEF_INFO,
						distributorId,
						page,
						pageSize,
						RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "创建字段",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非整数经 unauthorized=true"
							+ " 包装为 401001）。双通道：@FlexibleBody(required=false)，JSON 时 query 与 body 合并"
							+ "（body 同名键优先），distributor_id 缺失再兜底读 query（仅 distributor JWT，宽松解析缺省 0；"
							+ "非 distributor 恒 0）。模块固定 module_type=2 社区团购团长信息。"
							+ " 校验（控制器内 @ExceptionHandler(BadRequestException) 写出，HTTP 200+422）："
							+ "label trim 非空「字段信息必填！」；field_type ∈1–7「字段信息格式有误！」；"
							+ "alert_required_message trim 非空「提示信息必填」；field_type=4/5 时 radio_list 须对象数组"
							+ "且每项 label/is_checked 非 null「操作失败！验证的数据格式有误！」。"
							+ " 预置匹配：key_name 空时按 label 匹配配置默认字段；命中预置则 is_preset=1、label 用配置名、"
							+ "key 查重「操作失败！该模块下【{key}】已存在！」；label 查重同文案；"
							+ "「必须开启且必填」key 强制 is_open/is_required=1。"
							+ " 副作用（事务）：插入 config_request_fields + 多语言快照同步 + 非预置 key_name 改写为"
							+ " md5(\"config_request_field_{id}\") + 删除 Redis prevention 缓存。"
							+ " 成功 data=字段对象 24 键（16 实体 + 8 派生：field_type_desc/created_desc/updated_desc/"
							+ "is_must_start_required/is_default/module_type_desc/range/radio_list）。",
			operationId = "community.chief.apply_field.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"配置字段（11 个被读取键；label/field_type/alert_required_message 必填；"
											+ "field_type=4/5 时 radio_list 必填；JSON 时同名 query 与 body 等价、body 优先）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityChiefApplyFieldCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "create-text",
														summary = "文本字段（开启+必填+可编辑）",
														value =
																"{\"label\":\"紧急联系人\",\"field_type\":1,\"alert_required_message\":\"请填写紧急联系人\",\"alert_validate_message\":\"格式不正确\",\"is_open\":1,\"is_required\":1,\"is_edit\":1}"),
												@ExampleObject(
														name = "create-radio",
														summary = "单选项字段（radio_list 每项须 label/is_checked）",
														value =
																"{\"label\":\"性别\",\"field_type\":4,\"alert_required_message\":\"请选择性别\",\"radio_list\":[{\"label\":\"男\",\"is_checked\":0},{\"label\":\"女\",\"is_checked\":0}]}"),
												@ExampleObject(
														name = "create-number-range",
														summary = "数字字段带取值范围",
														value =
																"{\"label\":\"年龄\",\"field_type\":2,\"alert_required_message\":\"请填写年龄\",\"range\":{\"start\":\"1\",\"end\":\"100\"}}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=字段对象 24 键；"
								+ "校验/业务失败也走 HTTP 200：data.status_code=422（字段信息必填！/ 字段信息格式有误！/"
								+ " 提示信息必填 / 操作失败！验证的数据格式有误！/ 操作失败！该模块下【…】已存在！/"
								+ " 配置字段校验条件序列化失败 / 配置字段数据解析失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefApplyFieldWriteSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-text",
											summary = "创建文本字段（24 键全量；非预置 key_name 为 md5）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":101,\"company_id\":1,"
															+ "\"distributor_id\":0,\"module_type\":2,\"label\":\"紧急联系人\","
															+ "\"key_name\":\"9e107d9d372bb6826bd81d3542a419d6\","
															+ "\"is_preset\":0,\"is_open\":1,\"is_required\":1,\"is_edit\":1,"
															+ "\"field_type\":1,\"validate_condition\":[],"
															+ "\"alert_required_message\":\"请填写紧急联系人\","
															+ "\"alert_validate_message\":\"格式不正确\","
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"field_type_desc\":\"文本\","
															+ "\"created_desc\":\"2023-11-15 06:13:20\","
															+ "\"updated_desc\":\"2023-11-15 06:13:20\","
															+ "\"is_must_start_required\":0,\"is_default\":0,"
															+ "\"module_type_desc\":\"社区团购团长信息\","
															+ "\"range\":[],\"radio_list\":[]}}"),
									@ExampleObject(
											name = "fail-label",
											summary = "label 缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"字段信息必填！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "同模块店铺下重名",
											value =
													"{\"data\":{\"message\":\"操作失败！该模块下【紧急联系人】已存在！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value =
														"{\"code\":403,\"msg\":\"您没有操作权限【community.chief.apply_field.create】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.apply_field.create")
	@PostMapping(value = "/chief/apply_field", name = "创建字段")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		int companyId = parseCompanyId(cid);

		String operatorType = stringVal(ud.get("operator_type"));
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		int distributorId = 0;
		if ("distributor".equals(operatorType)) {
			Object d = merged.get("distributor_id");
			if (d == null && StringUtils.hasText(request.getParameter("distributor_id"))) {
				d = request.getParameter("distributor_id");
			}
			distributorId = parseIntLoose(d, 0);
		}
		LinkedHashMap<String, Object> params = new LinkedHashMap<>(merged);
		params.put("distributor_id", distributorId);

		validateChiefApplyFieldWritePayload(params);

		Map<String, Object> data =
				configRequestFieldsApplicationService.create(companyId, ConfigRequestFieldsConstants.MODULE_TYPE_CHIEF_INFO, params);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingo422(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	private static ResponseEntity<?> dingo422(String message, Map<String, List<String>> errors, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		if (errors != null && !errors.isEmpty()) {
			data.put("errors", errors);
		}
		return ResponseEntity.ok(Map.of("data", data));
	}

	private static void validateChiefApplyFieldWritePayload(Map<String, Object> merged) {
		String label = stringVal(merged.get("label")).trim();
		if (!StringUtils.hasText(label)) {
			throw new BadRequestException("字段信息必填！");
		}
		merged.put("label", label);
		Object ftRaw = merged.get("field_type");
		if (ftRaw == null) {
			throw new BadRequestException("字段信息格式有误！");
		}
		int fieldType = parseIntLoose(ftRaw, -1);
		if (!ConfigRequestFieldsConstants.FIELD_TYPE_MAP.containsKey(fieldType)) {
			throw new BadRequestException("字段信息格式有误！");
		}
		String arm = stringVal(merged.get("alert_required_message")).trim();
		if (!StringUtils.hasText(arm)) {
			throw new BadRequestException("提示信息必填");
		}
		merged.put("alert_required_message", arm);
	}

	private static int parseCompanyId(Object v) {
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

	private static int parseIntLoose(Object v, int defaultVal) {
		if (v == null) {
			return defaultVal;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static String stringVal(Object v) {
		return v == null ? "" : String.valueOf(v);
	}

	/**
	 * 解析查询参数 {@code switch}：未提交该键、值为 null、去空白后为空、或等于 {@code "0"} 时为 false；其余非空且不等于 {@code "0"} 时为 true。
	 */
	private static boolean parseSwitchQueryParam(HttpServletRequest request) {
		if (!request.getParameterMap().containsKey("switch")) {
			return false;
		}
		String raw = request.getParameter("switch");
		if (raw == null) {
			return false;
		}
		String s = raw.trim();
		if (s.isEmpty()) {
			return false;
		}
		return !"0".equals(s);
	}

	@Operation(
			summary = "配置字段开关",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非整数经 unauthorized=true"
							+ " 包装为 401001）。**本方法无 @Activated 路由别名**（仅拦截器登录/激活校验）。"
							+ " 路径 id 宽松整数解析（非数字/≤0 **幂等返回 {status:true}**）；"
							+ "query：type 开关列（宽松整数缺省 0：1 is_open / 2 is_required / 3 is_edit / 4 is_preset，"
							+ "其他值报「操作失败！更新的字段有误！」HTTP 200+422）；switch 目标值"
							+ "（键缺失/null/空白/\"0\" → false，其余非空非\"0\" → true）；"
							+ "distributor_id 仅 distributor JWT（宽松解析缺省 0，参与行定位）。"
							+ " 行查无报「无法查询到该数据」（200+422）；关闭 is_open/is_required 时若 key 属"
							+ "「必须开启且必填」配置报「操作失败！该模块下【{key}】必须开启且必须是必填！」。"
							+ " 副作用：更新对应开关列 + updated，**is_preset 每次按配置默认 key 重算覆盖**；"
							+ "删除 Redis prevention 缓存。成功 data={status:true}。",
			operationId = "community.chief.apply_field.switch",
			parameters = {
				@Parameter(name = "type", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "开关列（宽松整数缺省 0：1 is_open / 2 is_required / 3 is_edit / 4 is_preset；其他值报「操作失败！更新的字段有误！」）",
						example = "1"),
				@Parameter(name = "switch", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "目标值（键缺失/null/空白/\"0\" → false；其余非空非\"0\" → true）", example = "1"),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT 读取；宽松整数解析，缺失/非法按 0；参与行定位）",
						example = "12")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}（含 id 非法幂等）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（无法查询到该数据 /"
								+ " 操作失败！更新的字段有误！/ 操作失败！该模块下【{key}】必须开启且必须是必填！）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefApplyFieldStatusSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "开关更新成功（或 id 非法幂等）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "行不存在（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"无法查询到该数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-must",
											summary = "关闭必须开启且必填字段",
											value =
													"{\"data\":{\"message\":\"操作失败！该模块下【chief_name】必须开启且必须是必填！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-activation",
												summary = "激活校验失败（拦截器；本方法无路由别名权限校验）",
												value = "{\"code\":403,\"msg\":\"未激活\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/chief/apply_field/switch/{id}", name = "配置字段开关")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateSwitch(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "字段行 id（宽松整数解析；非数字/≤0 幂等返回 {status:true}）", required = true, example = "101")
					@PathVariable("id") String id) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		int companyId = parseCompanyId(cid);

		String operatorType = stringVal(ud.get("operator_type"));
		int distributorId = 0;
		if ("distributor".equals(operatorType)) {
			distributorId = parseIntLoose(request.getParameter("distributor_id"), 0);
		}

		int rowId = parseIntLoose(id, 0);
		if (rowId <= 0) {
			return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
		}

		int type = parseIntLoose(request.getParameter("type"), 0);
		boolean sw = parseSwitchQueryParam(request);
		configRequestFieldsApplicationService.updateSwitch(companyId, rowId, type, sw, distributorId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "修改字段",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非整数经 unauthorized=true"
							+ " 包装为 401001）。双通道：@FlexibleBody(required=false)，JSON 时 query 与 body 合并"
							+ "（body 同名键优先）；distributor_id 仅 distributor JWT（宽松解析缺省 0，参与行定位）。"
							+ " 路径 id 宽松整数解析（非数字按 0 → 查无报「操作失败！不存在该数据！」HTTP 200+422）。"
							+ " 校验与 create 同款（字段信息必填！/字段信息格式有误！/提示信息必填/"
							+ "操作失败！验证的数据格式有误！，控制器内 advice 写出 200+422）；"
							+ "label 与其他行重名报「操作失败！该模块下【{label}】已存在！」。"
							+ " **仅更新 label/field_type/validate_condition/alert_required_message"
							+ "（alert_validate_message 键出现且非 null 才更新）**；is_open/is_required/is_edit/key_name"
							+ " 入参不生效（开关走 switch 接口）；validate_condition 每次按本次 range/radio_list 重建"
							+ "（未传清空）；不做预置名覆盖（预置 key 行回显仍用配置名）。"
							+ " 副作用（事务）：更新 config_request_fields + 多语言快照同步（zh-CN）+ 删除 Redis prevention 缓存。"
							+ "成功 data=字段对象 24 键（同创建）。",
			operationId = "community.chief.apply_field.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"修改字段（11 个被读取键；label/field_type/alert_required_message 必填；"
											+ "开关与 key_name 入参不生效；JSON 时同名 query 与 body 等价、body 优先）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityChiefApplyFieldUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "update-text",
														summary = "改名称与提示文案",
														value =
																"{\"label\":\"紧急联系人电话\",\"field_type\":1,\"alert_required_message\":\"请填写紧急联系人电话\",\"alert_validate_message\":\"格式不正确\"}"),
												@ExampleObject(
														name = "update-radio",
														summary = "改为单选项（radio_list 重建 validate_condition）",
														value =
																"{\"label\":\"性别\",\"field_type\":4,\"alert_required_message\":\"请选择性别\",\"radio_list\":[{\"label\":\"男\",\"is_checked\":0},{\"label\":\"女\",\"is_checked\":0}]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=字段对象 24 键；"
								+ "校验/业务失败也走 HTTP 200：data.status_code=422（字段信息必填！/ 字段信息格式有误！/"
								+ " 提示信息必填 / 操作失败！验证的数据格式有误！/ 操作失败！不存在该数据！/"
								+ " 操作失败！该模块下【…】已存在！/ 未查询到更新数据 / 配置字段校验条件序列化失败 /"
								+ " 配置字段数据解析失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefApplyFieldWriteSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（24 键全量；开关列保持库值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":101,\"company_id\":1,"
															+ "\"distributor_id\":0,\"module_type\":2,\"label\":\"紧急联系人电话\","
															+ "\"key_name\":\"9e107d9d372bb6826bd81d3542a419d6\","
															+ "\"is_preset\":0,\"is_open\":1,\"is_required\":1,\"is_edit\":1,"
															+ "\"field_type\":1,\"validate_condition\":[],"
															+ "\"alert_required_message\":\"请填写紧急联系人电话\","
															+ "\"alert_validate_message\":\"格式不正确\","
															+ "\"created\":1700000000,\"updated\":1700086400,"
															+ "\"field_type_desc\":\"文本\","
															+ "\"created_desc\":\"2023-11-15 06:13:20\","
															+ "\"updated_desc\":\"2023-11-16 06:13:20\","
															+ "\"is_must_start_required\":0,\"is_default\":0,"
															+ "\"module_type_desc\":\"社区团购团长信息\","
															+ "\"range\":[],\"radio_list\":[]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "行不存在/id 非法（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"操作失败！不存在该数据！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "与其他行重名",
											value =
													"{\"data\":{\"message\":\"操作失败！该模块下【紧急联系人电话】已存在！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value =
														"{\"code\":403,\"msg\":\"您没有操作权限【community.chief.apply_field.update】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.apply_field.update")
	@PostMapping(value = "/chief/apply_field/{id}", name = "修改字段")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "字段行 id（宽松整数解析；非数字按 0 → 查无报「操作失败！不存在该数据！」HTTP 200+422）",
					required = true, example = "101")
					@PathVariable("id") String id,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		int companyId = parseCompanyId(cid);

		String operatorType = stringVal(ud.get("operator_type"));
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		int distributorId = 0;
		if ("distributor".equals(operatorType)) {
			Object d = merged.get("distributor_id");
			if (d == null && StringUtils.hasText(request.getParameter("distributor_id"))) {
				d = request.getParameter("distributor_id");
			}
			distributorId = parseIntLoose(d, 0);
		}
		LinkedHashMap<String, Object> params = new LinkedHashMap<>(merged);
		params.put("distributor_id", distributorId);

		validateChiefApplyFieldWritePayload(params);

		int rowId = parseIntLoose(id, 0);
		Map<String, Object> data = configRequestFieldsApplicationService.updateInfo(companyId, rowId, params);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除字段",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非整数经 unauthorized=true"
							+ " 包装为 401001）。路径 id 宽松整数解析（**非数字/≤0 直接幂等返回 {status:true}，不报错）；"
							+ "query distributor_id 仅 distributor JWT 读取（宽松解析缺省 0，非 distributor 恒 0），"
							+ "参与行定位（company_id+id+distributor_id）。"
							+ " 查无匹配行**幂等成功**；key_name 属配置默认字段时报"
							+ "「操作失败！该模块下【{key}】是默认项，无法删除！」（HTTP 200+422）。"
							+ " 副作用：删除 config_request_fields 行 + 删除 Redis prevention 缓存。"
							+ "成功 data={status:true}。",
			operationId = "community.chief.apply_field.delete",
			parameters = {
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT 读取；宽松整数解析，缺失/非法按 0；参与行定位）",
						example = "12")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}（含 id 非法/查无幂等）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（操作失败！该模块下【{key}】是默认项，无法删除！）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefApplyFieldStatusSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（或幂等成功）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-default",
											summary = "默认配置项不可删（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"操作失败！该模块下【chief_name】是默认项，无法删除！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value =
														"{\"code\":403,\"msg\":\"您没有操作权限【community.chief.apply_field.delete】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.apply_field.delete")
	@DeleteMapping(value = "/chief/apply_field/{id}", name = "删除字段")
	public ResponseEntity<ApiResult<Map<String, Object>>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "字段行 id（宽松整数解析；非数字/≤0 幂等返回 {status:true}；查无同样幂等成功）",
					required = true, example = "101")
					@PathVariable("id") String id) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		int companyId = parseCompanyId(cid);

		String operatorType = stringVal(ud.get("operator_type"));
		int distributorId = 0;
		if ("distributor".equals(operatorType)) {
			distributorId = parseIntLoose(request.getParameter("distributor_id"), 0);
		}

		int rowId = parseIntLoose(id, 0);
		if (rowId <= 0) {
			return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
		}

		configRequestFieldsApplicationService.deleteForChiefApplyField(companyId, rowId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
