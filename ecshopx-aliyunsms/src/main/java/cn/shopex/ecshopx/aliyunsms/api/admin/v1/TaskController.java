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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1;

import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsTaskAddBodyDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsTaskInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsTaskListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsTaskModifyBodyDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsTaskRevokeBodyDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsTaskWriteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsShopRoutePermissionService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTaskAddService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTaskInfoService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTaskListService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTaskListService.TaskListQuery;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTaskModifyService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsTaskRevokeService;
import cn.shopex.ecshopx.aliyunsms.web.AliyunsmsAdminFlexibleInputMerge;
import cn.shopex.ecshopx.aliyunsms.web.AliyunsmsAdminSignInfoQueryId;
import cn.shopex.ecshopx.aliyunsms.web.AliyunsmsTaskUserIdList;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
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
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Aliyunsms 群发任务（管理端）", description = "推广短信群发任务的增改查与撤销")
@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422
)
@RestController("aliyunsmsTaskAdminV1")
@RequestMapping("/api/v1/aliyunsms")
public class TaskController {

	private final CompanysActivationService companysActivationService;
	private final AliyunsmsShopRoutePermissionService aliyunsmsShopRoutePermissionService;
	private final AliyunsmsTaskAddService aliyunsmsTaskAddService;
	private final AliyunsmsTaskModifyService aliyunsmsTaskModifyService;
	private final AliyunsmsTaskRevokeService aliyunsmsTaskRevokeService;
	private final AliyunsmsTaskInfoService aliyunsmsTaskInfoService;
	private final AliyunsmsTaskListService aliyunsmsTaskListService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public TaskController(
			CompanysActivationService companysActivationService,
			AliyunsmsShopRoutePermissionService aliyunsmsShopRoutePermissionService,
			AliyunsmsTaskAddService aliyunsmsTaskAddService,
			AliyunsmsTaskModifyService aliyunsmsTaskModifyService,
			AliyunsmsTaskRevokeService aliyunsmsTaskRevokeService,
			AliyunsmsTaskInfoService aliyunsmsTaskInfoService,
			AliyunsmsTaskListService aliyunsmsTaskListService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.companysActivationService = companysActivationService;
		this.aliyunsmsShopRoutePermissionService = aliyunsmsShopRoutePermissionService;
		this.aliyunsmsTaskAddService = aliyunsmsTaskAddService;
		this.aliyunsmsTaskModifyService = aliyunsmsTaskModifyService;
		this.aliyunsmsTaskRevokeService = aliyunsmsTaskRevokeService;
		this.aliyunsmsTaskInfoService = aliyunsmsTaskInfoService;
		this.aliyunsmsTaskListService = aliyunsmsTaskListService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "添加群发任务",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.task.add（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 5 键（见 body schema）：Content-Type 含 application/json 时 query/form 与 body 合并"
							+ "（body 优先），否则仅取 body。校验：task_name 键必填非空；sign_id/template_id 整数 ≥1；"
							+ "send_at 毫秒去尾 3 位转秒（缺省立即）；user_id 空值语义=全员。"
							+ " 门槛：模板须本公司 status=1 且 template_type=2 推广类（「模板无效」）；签名须本公司 status=1"
							+ "（「签名无效」）；定时早于当前报「定时发送时间不能小于当前时间」。"
							+ " 副作用：目标会员（指定或本公司全员）按每 1000 人拆块，逐块插入 task 行"
							+ "（status=1 等待中、user_id 逗号串、template_name 快照、total_num 块内人数）；"
							+ "写操作员日志（失败静默忽略）。发送由后台任务扫描执行，本方法不调用第三方。"
							+ " 成功 data 固定 {status:true}。参数/业务失败 HTTP 200 + data.status_code=422。",
			operationId = "aliyunsms.task.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "群发任务字段（JSON 时 query/form 合并 body 优先，否则仅 body）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AliyunsmsTaskAddBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "add-targeted",
														summary = "指定会员定时群发",
														value =
																"{\"task_name\":\"会员日推广\",\"sign_id\":1,\"template_id\":1,"
																		+ "\"send_at\":1700000000000,\"user_id\":[5,6]}"),
												@ExampleObject(
														name = "add-all-now",
														summary = "全员立即群发（send_at/user_id 省略）",
														value =
																"{\"task_name\":\"会员日推广\",\"sign_id\":1,\"template_id\":1}")
											})),
			parameters =
					@Parameter(
							name = "user_id[]",
							in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
							description = "目标会员 id 数组（query/form 别名；仅 user_id 键未出现时生效，语义同 user_id）",
							example = "5"))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（参数/门槛）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsTaskWriteSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（按 1000 人拆块建任务）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-task-name-key",
											summary = "task_name 键缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"缺少必填字段: task_name\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-task-name",
											summary = "任务名称空白",
											value = "{\"data\":{\"message\":\"任务名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-sign",
											summary = "签名 id 缺失/非法",
											value = "{\"data\":{\"message\":\"签名必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-template-invalid",
											summary = "模板非本公司已通过推广类",
											value = "{\"data\":{\"message\":\"模板无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-send-at",
											summary = "发送时间格式错误",
											value = "{\"data\":{\"message\":\"发送时间格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-send-at-past",
											summary = "定时早于当前",
											value = "{\"data\":{\"message\":\"定时发送时间不能小于当前时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-user-id-format",
											summary = "user_id 为对象/深层嵌套",
											value = "{\"data\":{\"message\":\"参数格式错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.task.add】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（含 user_id 元素非整数的 NumberFormatException）：GlobalExceptionHandler.handleException"
								+ " → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.task.add")
	@PostMapping(value = "/task/add", name = "添加群发任务")
	public ResponseEntity<ApiResult<Map<String, Object>>> addTask(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		aliyunsmsShopRoutePermissionService.assertTaskAdd(user);

		Map<String, Object> merged = AliyunsmsAdminFlexibleInputMerge.merge(request, body);

		if (!merged.containsKey("task_name")) {
			throw new BadRequestException("缺少必填字段: task_name");
		}
		Object taskNameRaw = merged.get("task_name");
		String taskName =
				taskNameRaw == null
						? ""
						: (taskNameRaw instanceof String s ? s.trim() : String.valueOf(taskNameRaw).trim());
		if (taskName.isEmpty()) {
			throw new BadRequestException("任务名称必填");
		}

		int signId =
				parseRequiredMinInt(
						merged,
						"sign_id",
						1,
						"签名必填",
						"签名id必须是大于等于1的整数");
		int templateId =
				parseRequiredMinInt(
						merged,
						"template_id",
						1,
						"模板必填",
						"模板id必须是大于等于1的整数");

		long sendAtSeconds;
		if (!merged.containsKey("send_at") || isEmptySendAt(merged.get("send_at"))) {
			sendAtSeconds = java.time.Instant.now().getEpochSecond();
		} else {
			Object sendRaw = merged.get("send_at");
			String s = sendAtRawToString(sendRaw);
			String prefix = s.substring(0, Math.max(0, s.length() - 3));
			sendAtSeconds = parseLongSecondsOrBadRequest(prefix);
		}

		List<Long> userIdsOrNull = AliyunsmsTaskUserIdList.parseForTaskAdd(merged);

		aliyunsmsTaskAddService.addTask(companyId, taskName, signId, templateId, sendAtSeconds, userIdsOrNull);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliyunsms/task/add");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "添加群发任务");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "编辑群发任务",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.task.modify（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 5 键（见 body schema）：Content-Type 含 application/json 时 query/form 与 body 合并"
							+ "（body 优先），否则仅取 body。id 必填正整数；task_name 键必填非空；sign_id/template_id ≥1；"
							+ "send_at 毫秒去尾转秒（缺省立即）。"
							+ " 门槛：仅本公司已撤销（status=4）任务可编辑（「已撤销的任务才能编辑」）；"
							+ "模板须已通过推广类、签名须已通过；定时早于当前报错。"
							+ " 副作用：更新 task_name/sign_id/template_id/send_at 并重置 status=1 等待中重新排队"
							+ "（**不更新 template_name 快照与会员名单**；0 行「未查询到更新数据」）；"
							+ "写操作员日志（失败静默忽略）。本方法不调用第三方。"
							+ " 成功 data 固定 {status:true}。参数/业务失败 HTTP 200 + data.status_code=422。",
			operationId = "aliyunsms.task.modify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "任务编辑字段（JSON 时 query/form 合并 body 优先，否则仅 body；仅已撤销任务可编辑）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AliyunsmsTaskModifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "modify-task",
															summary = "重新编辑已撤销任务",
															value =
																	"{\"id\":1,\"task_name\":\"会员日推广\",\"sign_id\":1,"
																			+ "\"template_id\":1,\"send_at\":1700000000000}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（参数/门槛）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsTaskWriteSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑成功（重置等待中）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 缺失/非法/≤0（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "非已撤销任务",
											value = "{\"data\":{\"message\":\"已撤销的任务才能编辑\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "模板非本公司已通过推广类",
											value = "{\"data\":{\"message\":\"模板无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-send-at-past",
											summary = "定时早于当前",
											value = "{\"data\":{\"message\":\"定时发送时间不能小于当前时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.task.modify】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.task.modify")
	@PostMapping(value = "/task/modify", name = "编辑群发任务")
	public ResponseEntity<ApiResult<Map<String, Object>>> modifyTask(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		aliyunsmsShopRoutePermissionService.assertTaskModify(user);

		Map<String, Object> merged = AliyunsmsAdminFlexibleInputMerge.merge(request, body);

		int idInt = parseRequiredIntField(merged, "id", "id必填");
		long taskId = idInt;
		if (taskId <= 0) {
			throw new BadRequestException("id必填");
		}

		if (!merged.containsKey("task_name")) {
			throw new BadRequestException("缺少必填字段: task_name");
		}
		Object taskNameRaw = merged.get("task_name");
		String taskName =
				taskNameRaw == null
						? ""
						: (taskNameRaw instanceof String s ? s.trim() : String.valueOf(taskNameRaw).trim());
		if (taskName.isEmpty()) {
			throw new BadRequestException("任务名称必填");
		}

		int signId =
				parseRequiredMinInt(
						merged,
						"sign_id",
						1,
						"签名必填",
						"签名id必须是大于等于1的整数");
		int templateId =
				parseRequiredMinInt(
						merged,
						"template_id",
						1,
						"模板必填",
						"模板id必须是大于等于1的整数");

		long sendAtSeconds;
		if (!merged.containsKey("send_at") || isEmptySendAt(merged.get("send_at"))) {
			sendAtSeconds = java.time.Instant.now().getEpochSecond();
		} else {
			Object sendRaw = merged.get("send_at");
			String s = sendAtRawToString(sendRaw);
			String prefix = s.substring(0, Math.max(0, s.length() - 3));
			sendAtSeconds = parseLongSecondsOrBadRequest(prefix);
		}

		aliyunsmsTaskModifyService.modifyTask(companyId, taskId, taskName, signId, templateId, sendAtSeconds);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliyunsms/task/modify");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "编辑群发任务");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "群发任务列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.task.list（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 分页：page 缺省/非法按 1，**≤0 时全量不分页**（负数不纠正）；pageSize 优先于 page_size"
							+ "（键出现即生效），非法/≤0 按 10，无上限；pagSize 为签名占位参数，服务端不消费。"
							+ " 过滤：task_name/template_name 键出现且非空非\"0\"才启用模糊（% _ \\ 转义）；"
							+ "status 键出现即精确（1 等待中/2 发送成功/3 发送失败/4 已撤销）；"
							+ "时间按 **send_at** 闭区间：time_start[] 优先于 time_start（可重复），单值取 time_end[]/time_end"
							+ " 补第二界，仍单界报「时间筛选条件不完整」；元素空报「time_start 元素不可为空」；"
							+ "支持 Unix 秒/ISO/yyyy-MM-dd HH:mm:ss/yyyy-MM-dd，非法报「time_start 时间格式无效: {值}」。"
							+ " 行 8 键（created 倒序，total_num/failed_num null→0）。只读无副作用。"
							+ " 分页参数 Integer 绑定，非数字触发类型不匹配 → HTTP 400 plain {code:400,msg:参数类型错误: {参数名}}。",
			operationId = "aliyunsms.task.list",
			parameters = {
				@Parameter(
						name = "time_start[]",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "发送时间下界（数组形态，优先于 time_start；可重复，与第二值构成闭区间）",
						example = "1700000000"),
				@Parameter(
						name = "time_end[]",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "发送时间上界（数组形态，优先于 time_end；仅 time_start 单值时生效）",
						example = "1700086400"),
				@Parameter(
						name = "time_end",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "发送时间上界（仅 time_start 单值且无 time_end[] 时生效）",
						example = "1700086400")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（时间参数）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsTaskListSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 条等待中任务）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"task_n"
																+ "ame\":\"会员日推广\",\"template_name\":null,\"send_at\":1700000000,\"total_num\":2,\"failed_num"
																+ "\":0,\"status\":\"1\",\"created\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-time-incomplete",
											summary = "时间仅单界（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"时间筛选条件不完整\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"分页参数类型不匹配（page/pagSize/pageSize/page_size 绑定 Integer，非数字由 Spring 抛出）："
								+ "GlobalExceptionHandler.handleTypeMismatch → HTTP 400 plain ApiResult {code:400,msg:参数类型错误: {参数名}}。",
				content =
						@Content(
								mediaType = "application/json",
								examples =
										@ExampleObject(
												name = "bad-page-type",
												summary = "page 非数字",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.task.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.task.list")
	@GetMapping(value = "/task/list", name = "群发任务列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（缺省/非法按 1；≤0 全量不分页；非数字触发类型不匹配 HTTP 400）", example = "1")
					@RequestParam(value = "page", required = false) Integer pageIgnored,
			@Parameter(description = "签名占位参数（服务端不消费；非数字仍触发类型不匹配 HTTP 400）", example = "10")
					@RequestParam(value = "pagSize", required = false) Integer pagSizeIgnored,
			@Parameter(description = "每页条数（优先于 page_size；容错缺省/非法/≤0 按 10，无上限）", example = "10")
					@RequestParam(value = "pageSize", required = false) Integer pageSizeIgnored,
			@Parameter(description = "每页条数（下划线别名；仅 pageSize 键未出现时生效）", example = "10")
					@RequestParam(value = "page_size", required = false) Integer pageSizeUnderscoreIgnored,
			@Parameter(description = "任务名模糊过滤（键出现且非空非\"0\"才生效；% _ \\ 转义）", example = "会员日")
					@RequestParam(value = "task_name", required = false) String taskNameIgnored,
			@Parameter(description = "模板名模糊过滤（键出现且非空非\"0\"才生效）", example = "推广模板")
					@RequestParam(value = "template_name", required = false) String templateNameIgnored,
			@Parameter(description = "发送状态（键出现即精确过滤）：1 等待中 / 2 发送成功 / 3 发送失败 / 4 已撤销", example = "1")
					@RequestParam(value = "status", required = false) String statusIgnored,
			@Parameter(
							description = "发送时间下界（可重复；单值取 time_end[]/time_end 补上界，仍单界报「时间筛选条件不完整」；支持 Unix 秒/ISO/日期时间格式）",
							example = "1700000000")
					@RequestParam(value = "time_start", required = false) String timeStartIgnored) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		aliyunsmsShopRoutePermissionService.assertTaskGetList(user);

		TaskListQuery q = new TaskListQuery();
		q.setPage(parsePageRawForTaskList(request.getParameter("page")));
		q.setPageSize(resolvePageSize(request));
		applyTaskNameToQuery(request, q);
		applyTemplateNameToQuery(request, q);
		var pm = request.getParameterMap();
		q.setStatusKeyPresent(pm.containsKey("status"));
		q.setStatusValue(request.getParameter("status"));
		q.setTimeStartParts(resolveTimeStart(request));

		Map<String, Object> data = aliyunsmsTaskListService.getList(companyId, q);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "aliyunsms.task.info",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.task.info（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 query id（取最后非空 trim 值）：缺失/空/非整数 → data=[]（成功空数组，不报错）；"
							+ "查无/跨公司同样 data=[]。命中为 14 键（user_id 为建任务时的逗号串名单、"
							+ "template_name 快照、status 1 等待中/2 发送成功/3 发送失败/4 已撤销）。只读无副作用。",
			operationId = "aliyunsms.task.info",
			parameters =
					@Parameter(
							name = "id",
							in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
							description = "任务 id（取最后一个非空 trim 值；缺失/空/非整数返回 data=[]）",
							required = true,
							example = "1"))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=任务详情 14 键或空数组 []；"
								+ "未激活/权限失败也走 HTTP 200：Dingo 信封 data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsTaskInfoSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中本公司任务",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"task_name\":\"会员日推"
																+ "广\",\"user_id\":\"5,6\",\"sign_id\":1,\"template_id\":1,\"template_name\":null,\"total_num"
																+ "\":2,\"failed_num\":0,\"status\":\"1\",\"send_at\":1700000000,\"is_send\":0,\"created\":17"
																+ "00000000,\"updated\":null}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "id 缺失/非法/查无/跨公司（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.task.info】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.task.info")
	@GetMapping(value = "/task/info", name = "aliyunsms.task.info")
	public ResponseEntity<ApiResult<Object>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		aliyunsmsShopRoutePermissionService.assertTaskGetInfo(user);

		Optional<Long> idOpt = AliyunsmsAdminSignInfoQueryId.resolveSignInfoPrimaryKey(request);
		Long id = idOpt.orElse(null);
		Map<String, Object> data = aliyunsmsTaskInfoService.getInfo(companyId, id);
		if (data.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "群发任务撤销",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.task.revoke（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 入参 1 键 id（必填正整数）：Content-Type 含 application/json 时 query/form 与 body 合并"
							+ "（body 优先），否则仅取 body。"
							+ " 门槛：须本公司等待中（status=1）任务（「当前任务不能撤销」）；"
							+ "send_at 距当前不足 300 秒报「发送前5分钟不能撤销」。"
							+ " 副作用：任务置 status=4 已撤销（按 id 更新，0 行「未查询到更新数据」）；"
							+ "写操作员日志（失败静默忽略）。本方法不调用第三方。撤销后可经 task/modify 重新编辑。"
							+ " 成功 data 固定 {status:true}。参数/业务失败 HTTP 200 + data.status_code=422。",
			operationId = "aliyunsms.task.revoke",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "撤销任务 id（JSON 时 query/form 合并 body 优先，否则仅 body）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AliyunsmsTaskRevokeBodyDoc.class),
											examples =
													@ExampleObject(
															name = "revoke",
															summary = "撤销等待中任务",
															value = "{\"id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（参数/门槛）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsTaskWriteSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "撤销成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 缺失/非法/≤0（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "非等待中任务",
											value = "{\"data\":{\"message\":\"当前任务不能撤销\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-window",
											summary = "距发送不足 5 分钟",
											value = "{\"data\":{\"message\":\"发送前5分钟不能撤销\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）走 plain ApiResult：{\"code\":401,\"msg\":\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsAuthFailDingoEnvelopeDoc.class,
													AliyunsmsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain ApiResult）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。控制器/服务层 ForbiddenException 不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.task.revoke】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliyunsmsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aliyunsms.task.revoke")
	@PostMapping(value = "/task/revoke", name = "群发任务撤销")
	public ResponseEntity<ApiResult<Map<String, Object>>> revokeTask(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		aliyunsmsShopRoutePermissionService.assertTaskRevoke(user);

		Map<String, Object> merged = AliyunsmsAdminFlexibleInputMerge.merge(request, body);

		int idInt = parseRequiredIntField(merged, "id", "id必填");
		long taskId = idInt;
		if (taskId <= 0) {
			throw new BadRequestException("id必填");
		}

		aliyunsmsTaskRevokeService.revokeTask(companyId, taskId);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/aliyunsms/task/revoke");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "群发任务撤销");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static boolean isEmptySendAt(Object v) {
		if (v == null) {
			return true;
		}
		if (v instanceof Boolean b) {
			return !b;
		}
		if (v instanceof Number n) {
			return n.doubleValue() == 0.0;
		}
		if (v instanceof String s) {
			String t = s.trim();
			return t.isEmpty() || "0".equals(t);
		}
		if (v instanceof Collection<?> c) {
			return c.isEmpty();
		}
		if (v instanceof Map<?, ?> m) {
			return m.isEmpty();
		}
		return false;
	}

	private static String sendAtRawToString(Object raw) {
		if (raw == null) {
			return "";
		}
		if (raw instanceof String s) {
			return s.trim();
		}
		return String.valueOf(raw);
	}

	private static long parseLongSecondsOrBadRequest(String prefix) {
		String t = prefix == null ? "" : prefix.trim();
		if (t.isEmpty()) {
			throw new BadRequestException("发送时间格式错误");
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException("发送时间格式错误");
		}
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	/**
	 * Resolves list query parameters for the time range: {@code time_start[]=…&time_start[]=…}, repeated
	 * {@code time_start=…}, and optional {@code time_end[]} / {@code time_end} when only one {@code time_start}
	 * value is supplied (paired with end as the second bound). Bracketed keys are read from the raw parameter map.
	 */
	private static List<String> resolveTimeStart(HttpServletRequest request) {
		Map<String, String[]> pm = request.getParameterMap();
		List<String> parts = new ArrayList<>();
		if (pm.containsKey("time_start[]")) {
			addParamValues(parts, request.getParameterValues("time_start[]"));
		} else {
			addParamValues(parts, request.getParameterValues("time_start"));
		}
		if (parts.isEmpty()) {
			return null;
		}
		if (parts.size() == 1) {
			String end = firstParameterValue(request, pm, "time_end[]", "time_end");
			if (end != null) {
				parts.add(end);
			}
		}
		if (parts.size() > 2) {
			return List.of(parts.get(0), parts.get(1));
		}
		return Collections.unmodifiableList(parts);
	}

	private static void addParamValues(List<String> target, String[] values) {
		if (values == null) {
			return;
		}
		for (String s : values) {
			if (s != null) {
				target.add(s);
			}
		}
	}

	private static String firstParameterValue(
			HttpServletRequest request, Map<String, String[]> pm, String bracketKey, String plainKey) {
		String[] raw =
				pm.containsKey(bracketKey) ? request.getParameterValues(bracketKey) : request.getParameterValues(plainKey);
		if (raw == null || raw.length == 0) {
			return null;
		}
		return raw[0];
	}

	private static int resolvePageSize(HttpServletRequest request) {
		var pm = request.getParameterMap();
		if (pm.containsKey("pagSize")) {
			return parsePositiveIntOrDefault(request.getParameter("pagSize"), 10);
		}
		if (pm.containsKey("pageSize")) {
			return parsePositiveIntOrDefault(request.getParameter("pageSize"), 10);
		}
		if (pm.containsKey("page_size")) {
			return parsePositiveIntOrDefault(request.getParameter("page_size"), 10);
		}
		return 10;
	}

	private static int parsePositiveIntOrDefault(String raw, int def) {
		if (raw == null) {
			return def;
		}
		try {
			int v = Integer.parseInt(raw.trim());
			return v > 0 ? v : def;
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static int parsePageRawForTaskList(String p) {
		if (p == null) {
			return 1;
		}
		try {
			return Integer.parseInt(p.trim());
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static void applyTaskNameToQuery(HttpServletRequest request, TaskListQuery q) {
		var pm = request.getParameterMap();
		if (!pm.containsKey("task_name")) {
			q.setTaskNameContainsActive(false);
			return;
		}
		String raw = request.getParameter("task_name");
		if (raw == null || !StringUtils.hasText(raw) || "0".equals(raw.trim())) {
			q.setTaskNameContainsActive(false);
			return;
		}
		q.setTaskNameContainsActive(true);
		q.setTaskNameContains(raw);
	}

	private static void applyTemplateNameToQuery(HttpServletRequest request, TaskListQuery q) {
		var pm = request.getParameterMap();
		if (!pm.containsKey("template_name")) {
			q.setTemplateNameContainsActive(false);
			return;
		}
		String raw = request.getParameter("template_name");
		if (raw == null || !StringUtils.hasText(raw) || "0".equals(raw.trim())) {
			q.setTemplateNameContainsActive(false);
			return;
		}
		q.setTemplateNameContainsActive(true);
		q.setTemplateNameContains(raw);
	}

	private static int parseRequiredIntField(Map<String, Object> merged, String key, String message) {
		if (!merged.containsKey(key)) {
			throw new BadRequestException(message);
		}
		Object v = merged.get(key);
		if (v == null) {
			throw new BadRequestException(message);
		}
		String s = String.valueOf(v).trim();
		if (s.isEmpty()) {
			throw new BadRequestException(message);
		}
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException e) {
			throw new BadRequestException(message);
		}
	}

	private static int parseRequiredMinInt(
			Map<String, Object> merged, String key, int min, String emptyMessage, String belowMinMessage) {
		int v = parseRequiredIntField(merged, key, emptyMessage);
		if (v < min) {
			throw new BadRequestException(belowMinMessage);
		}
		return v;
	}
}
