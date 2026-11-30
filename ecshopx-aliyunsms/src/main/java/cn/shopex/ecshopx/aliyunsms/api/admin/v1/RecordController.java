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
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsRecordListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc.AliyunsmsServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.common.util.DataMasking;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsRecordListDatapassService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsRecordListService;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsRecordListService.RecordListQuery;
import cn.shopex.ecshopx.aliyunsms.service.AliyunsmsShopRoutePermissionService;
import cn.shopex.ecshopx.aliyunsms.web.AliyunsmsDatapassBlockResolver;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Aliyunsms 短信发送记录（管理端）", description = "短信发送记录分页查询（DataPass 脱敏）")
@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO
)
@RestController("aliyunsmsRecordAdminV1")
@RequestMapping("/api/v1/aliyunsms")
public class RecordController {

	private final CompanysActivationService companysActivationService;
	private final AliyunsmsShopRoutePermissionService aliyunsmsShopRoutePermissionService;
	private final AliyunsmsRecordListDatapassService aliyunsmsRecordListDatapassService;
	private final AliyunsmsRecordListService aliyunsmsRecordListService;

	public RecordController(
			CompanysActivationService companysActivationService,
			AliyunsmsShopRoutePermissionService aliyunsmsShopRoutePermissionService,
			AliyunsmsRecordListDatapassService aliyunsmsRecordListDatapassService,
			AliyunsmsRecordListService aliyunsmsRecordListService) {
		this.companysActivationService = companysActivationService;
		this.aliyunsmsShopRoutePermissionService = aliyunsmsShopRoutePermissionService;
		this.aliyunsmsRecordListDatapassService = aliyunsmsRecordListDatapassService;
		this.aliyunsmsRecordListService = aliyunsmsRecordListService;
	}

	@Operation(
			summary = "aliyunsms.record.getList",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT 属性（POS-only 会话按「未登录」plain 401）。"
							+ "company_id 缺失/≤0「未激活」、公司查无/禁用「未激活或者被禁止登入」、菜单权限"
							+ " aliyunsms.record.getList（同 config 直通规则），均 HTTP 200 + data.status_code=403。"
							+ " 分页容错：page 缺省/非法/≤0 按 1；pageSize 优先于 page_size（键出现即生效），非法/≤0 按 10，无上限。"
							+ " 过滤：status/template_type 以「键出现」生效（精确）；template_code/sms_content 模糊"
							+ "（% _ \\ 转义；空白/「0」视为未填）；mobile 加密后精确比对密文列；"
							+ "task_name 模糊查任务收敛（查无返回 {count:0,list:[]}——count 键名例外）；"
							+ "task_id 逗号分隔多值（非法元素忽略，全非法返回空；task_name 命中时优先）。"
							+ " 时间：time_start[] 优先于 time_start（可重复），仅 1 个值时取 time_end[]/time_end 补第二界；"
							+ "仍单界报「时间筛选条件不完整」；>2 取前两个；元素空报「time_start 元素不可为空」；"
							+ "支持 Unix 秒/ISO LocalDateTime/yyyy-MM-dd HH:mm:ss/yyyy-MM-dd（系统时区），"
							+ "非法报「time_start 时间格式无效: {值}」。排序 created DESC。"
							+ " @DataPass：ShopOperatorDatapassApplyPort 应用后，X-Datapass-Block 头/请求属性/query 参数"
							+ "任一 truthy（非空非\"0\"非 false）→ data.datapass_block=1 且行 mobile 脱敏（138******00）；"
							+ "否则 0。datapass_block 恒追加。"
							+ " 行：8 固定键 + 条件 scene_id/scene_name；mobile 解密明文。只读无副作用。"
							+ " 注意：分页/时间参数为 Integer 绑定，非数字触发 Spring 类型不匹配 → HTTP 400 plain"
							+ " {code:400,msg:参数类型错误: page}（GlobalExceptionHandler.handleTypeMismatch）。",
			operationId = "aliyunsms.record.getList",
			parameters = {
				@Parameter(
						name = "time_start[]",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "创建时间下界（数组形态，优先于 time_start；可重复，与第二值构成闭区间）",
						example = "1700000000"),
				@Parameter(
						name = "time_start",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description =
								"创建时间下界（可重复；仅 1 值时取 time_end[]/time_end 补上界，仍单界报「时间筛选条件不完整」；"
										+ "支持 Unix 秒/ISO/yyyy-MM-dd HH:mm:ss/yyyy-MM-dd）",
						example = "1700000000"),
				@Parameter(
						name = "time_end[]",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "创建时间上界（数组形态，优先于 time_end；仅 time_start 单值时生效）",
						example = "1700086400"),
				@Parameter(
						name = "time_end",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "创建时间上界（仅 time_start 单值且无 time_end[] 时生效）",
						example = "1700086400"),
				@Parameter(
						name = "x-datapass-block",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description =
								"DataPass 屏蔽开关（同名请求头 X-Datapass-Block/请求属性等价；非空非\"0\"非 false 即生效）："
										+ "生效时 datapass_block=1 且行 mobile 脱敏",
						example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list,datapass_block}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.status_code=403（未激活/权限）或 422（时间参数）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliyunsmsRecordListSuccessEnvelopeDoc.class,
													AliyunsmsForbiddenDingoEnvelopeDoc.class,
													AliyunsmsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 条验证码发送成功记录）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":\"1\",\"co"
																+ "mpany_id\":1,\"mobile\":\"13800138000\",\"scene_id\":1,\"template_code\":\"SMS_123456\",\""
																+ "template_type\":\"0\",\"sms_content\":\"您的验证码为123456，5分钟内有效。\",\"status\":\"3\",\"created"
																+ "\":1700000000,\"scene_name\":\"注册验证码\"}],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "success-empty-by-task-name",
											summary = "task_name 查无任务（count 键名例外）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"count\":0,\"list\":[],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-time-incomplete",
											summary = "时间仅单界（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"时间筛选条件不完整\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-time-format",
											summary = "时间格式无效",
											value =
													"{\"data\":{\"message\":\"time_start 时间格式无效: abc\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"分页参数类型不匹配（page/pageSize/page_size 绑定 Integer，非数字由 Spring 抛出）："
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
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aliyunsms.record.getList】\"}"))),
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
	@DataPass
	@Activated(routeAlias = "aliyunsms.record.getList")
	@GetMapping(value = "/record/list", name = "aliyunsms.record.getList")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（容错：缺省/非法/≤0 按 1；非数字触发类型不匹配 HTTP 400）", example = "1")
					@RequestParam(value = "page", required = false) Integer page,
			@Parameter(description = "每页条数（优先于 page_size；容错缺省/非法/≤0 按 10，无上限）", example = "10")
					@RequestParam(value = "pageSize", required = false) Integer pageSize,
			@Parameter(description = "每页条数（下划线别名；仅 pageSize 键未出现时生效）", example = "10")
					@RequestParam(value = "page_size", required = false) Integer pageSizeUnderscore,
			@Parameter(description = "发送状态（键出现即精确过滤）：1 发送中 / 2 发送失败 / 3 发送成功", example = "3")
					@RequestParam(value = "status", required = false) String status,
			@Parameter(description = "短信类型（键出现即精确过滤）：0 验证码 / 1 短信通知 / 2 推广短信", example = "0")
					@RequestParam(value = "template_type", required = false) String templateType,
			@Parameter(description = "模板 code 模糊过滤（空白/\"0\" 视为未填；% _ \\ 转义）", example = "SMS_123456")
					@RequestParam(value = "template_code", required = false) String templateCode,
			@Parameter(description = "手机号（明文；服务端加密后精确比对密文列；空白/\"0\" 视为未填）", example = "13800138000")
					@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(description = "短信内容模糊过滤（空白/\"0\" 视为未填）", example = "验证码")
					@RequestParam(value = "sms_content", required = false) String smsContent,
			@Parameter(
							description = "任务名模糊查任务收敛（查无返回 {count:0,list:[]}；命中时优先于 task_id）",
							example = "注册提醒")
					@RequestParam(value = "task_name", required = false) String taskName,
			@Parameter(description = "任务 id（逗号分隔多值；非法元素忽略，全非法返回空列表）", example = "1,2")
					@RequestParam(value = "task_id", required = false) String taskId) {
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
		aliyunsmsShopRoutePermissionService.assertRecordGetList(user);
		aliyunsmsRecordListDatapassService.apply(request, user);

		RecordListQuery q = new RecordListQuery();
		q.setPage(parsePage(request.getParameter("page")));
		q.setPageSize(resolvePageSize(request));
		var pm = request.getParameterMap();
		q.setStatusKeyPresent(pm.containsKey("status"));
		q.setStatusValue(status);
		q.setTemplateTypeKeyPresent(pm.containsKey("template_type"));
		q.setTemplateTypeValue(templateType);
		q.setTemplateCode(templateCode);
		q.setMobile(mobile);
		q.setSmsContent(smsContent);
		q.setTaskName(taskName);
		q.setTaskId(taskId);
		q.setTimeStart(resolveTimeStart(request));

		Map<String, Object> data = aliyunsmsRecordListService.getList(companyId, q);
		boolean blocked = AliyunsmsDatapassBlockResolver.isBlocked(request);
		data.put("datapass_block", blocked ? 1 : 0);
		if (blocked) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> list = (List<Map<String, Object>>) data.get("list");
			if (list != null && !list.isEmpty()) {
				List<Map<String, Object>> masked = new ArrayList<>(list.size());
				for (Map<String, Object> row : list) {
					Map<String, Object> copy = new LinkedHashMap<>(row);
					Object m = copy.get("mobile");
					if (m != null) {
						copy.put("mobile", DataMasking.maskMobile(m.toString()));
					}
					masked.add(copy);
				}
				data.put("list", masked);
			}
		}

		return ResponseEntity.ok(ApiResult.ok(data));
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

	private static int parsePage(String p) {
		if (p == null) {
			return 1;
		}
		try {
			int v = Integer.parseInt(p.trim());
			return v > 0 ? v : 1;
		} catch (NumberFormatException e) {
			return 1;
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
}
