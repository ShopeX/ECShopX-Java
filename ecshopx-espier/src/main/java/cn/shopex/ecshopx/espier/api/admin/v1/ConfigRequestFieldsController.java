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

package cn.shopex.ecshopx.espier.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.espier.service.config.ConfigRequestFieldsApplicationService;
import cn.shopex.ecshopx.espier.service.config.ConfigRequestFieldsConstants;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldSettingActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldSettingSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldSettingSaveBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsCreateBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsDeleteBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsSwitchActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsSwitchBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsSwitchSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsUpdateInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsUpdateInfoBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierRequestFieldsUpdateInfoSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-配置请求字段", description = "配置请求字段（会员/团长信息）列表与开关（espier config request fields）")
@RestController("espierAdminV1ConfigRequestFields")
@RequestMapping("/api/v1/espier/config")
public class ConfigRequestFieldsController {

	private final ConfigRequestFieldsApplicationService configRequestFieldsApplicationService;
	private final LangueProperties langueProperties;

	public ConfigRequestFieldsController(
			ConfigRequestFieldsApplicationService configRequestFieldsApplicationService,
			LangueProperties langueProperties) {
		this.configRequestFieldsApplicationService = configRequestFieldsApplicationService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "获取配置的请求字段列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（extractCompanyIdAllowingZero 允许 0，不抛 403）。"
							+ "query 参数（经 request 读取）：module_type 选模块（缺省 1=会员个人信息，2=团长信息）；id 可选过滤（缺省 -1 不过滤，空白 → 0）；"
							+ "page 缺省 1；page_size 缺省 10（>0 分页，否则全部）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count + list（字段行 24 键，按 id DESC，含多语言切片）。"
							+ "副作用：checkIsNeedInit 可能初始化默认字段（写库）+ 只读分页查询；handleData 解析失败 → 422「配置字段数据解析失败」。"
							+ "@Activated(espier.config.request_fields.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.config.request_fields.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count + list（字段行 24 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（配置字段数据解析失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierRequestFieldsListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierRequestFieldsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data.total_count + list）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"module_type\":1,\"label\":\"手机号\","
															+ "\"key_name\":\"mobile\",\"is_preset\":1,\"is_open\":1,\"is_required\":1,\"is_edit\":1,"
															+ "\"field_type\":6,\"validate_condition\":[],\"alert_required_message\":\"请填写手机号\","
															+ "\"alert_validate_message\":\"手机号格式不正确\",\"created\":1700000000,\"updated\":1700000000,"
															+ "\"field_type_desc\":\"手机号\",\"range\":[],\"radio_list\":[],\"created_desc\":\"2023-11-15 06:13:20\","
															+ "\"updated_desc\":\"2023-11-15 06:13:20\",\"is_must_start_required\":1,\"is_default\":1,"
															+ "\"module_type_desc\":\"会员个人信息\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-parse",
											summary = "配置字段数据解析失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"配置字段数据解析失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.config.request_fields.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "module_type", required = false,
			description = "模块类型（缺省 1=会员个人信息，2=社区团购团长信息）",
			schema = @Schema(type = "integer", format = "int32", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "id", required = false,
			description = "字段主键 ID 过滤（可选；缺省不过滤，空白 → 0；钳位 int）",
			schema = @Schema(type = "integer", format = "int32"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1）",
			schema = @Schema(type = "integer", format = "int32", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
			description = "每页条数（缺省 10；>0 分页，否则全部）",
			schema = @Schema(type = "integer", format = "int32", defaultValue = "10"), example = "10")
	@Activated(routeAlias = "espier.config.request_fields.get")
	@GetMapping(value = "/request_fields", name = "获取配置的请求字段列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> list(
			@Parameter(hidden = true) HttpServletRequest request) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));

		int companyId = extractCompanyIdAllowingZero(request);
		int moduleType = parseModuleTypeForListRequest(request);

		String idParam = request.getParameter("id");
		int idFilter;
		if (idParam == null) {
			idFilter = -1;
		} else {
			String t = idParam.trim();
			if (t.isEmpty()) {
				idFilter = 0;
			} else {
				long pl = LeadingNumberParser.parseAsLong(t);
				if (pl > Integer.MAX_VALUE) {
					idFilter = Integer.MAX_VALUE;
				} else if (pl < Integer.MIN_VALUE) {
					idFilter = Integer.MIN_VALUE;
				} else {
					idFilter = (int) pl;
				}
			}
		}

		int page = parseIntFromMergedBody(merged, "page", 1);
		int pageSize = parseIntFromMergedBody(merged, "page_size", 10);

		Map<String, Object> data = configRequestFieldsApplicationService.listEspierAdminPaginated(
				companyId, moduleType, idFilter, page, pageSize, RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseModuleTypeForListRequest(HttpServletRequest request) {
		String raw = request.getParameter("module_type");
		if (raw == null) {
			return 0;
		}
		String s = raw.trim();
		if (s.isEmpty()) {
			return 0;
		}
		long parsed = LeadingNumberParser.parseAsLong(s);
		if (parsed > Integer.MAX_VALUE) {
			return Integer.MAX_VALUE;
		}
		if (parsed < Integer.MIN_VALUE) {
			return Integer.MIN_VALUE;
		}
		return (int) parsed;
	}

	private static int parseIntFromMergedBody(
			Map<String, Object> merged, String key, int defaultWhenKeyAbsent) {
		if (merged == null || !merged.containsKey(key)) {
			return defaultWhenKeyAbsent;
		}
		Object raw = merged.get(key);
		if (raw == null) {
			return 0;
		}
		if (raw instanceof Number n) {
			long ln = n.longValue();
			if (ln > Integer.MAX_VALUE) {
				return Integer.MAX_VALUE;
			}
			if (ln < Integer.MIN_VALUE) {
				return Integer.MIN_VALUE;
			}
			return (int) ln;
		}
		if (raw instanceof Boolean b) {
			return b ? 1 : 0;
		}
		String s = String.valueOf(raw).trim();
		if (s.isEmpty()) {
			return 0;
		}
		long pl = LeadingNumberParser.parseAsLong(s);
		if (pl > Integer.MAX_VALUE) {
			return Integer.MAX_VALUE;
		}
		if (pl < Integer.MIN_VALUE) {
			return Integer.MIN_VALUE;
		}
		return (int) pl;
	}

	@Operation(
			summary = "创建配置的请求字段",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（extractCompanyId 不允许 0："
							+ "user 缺失 → 422「未登录」，company_id 缺失 → 422「无法获取公司ID」）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "module_type 必填正整数；label 必填 ≤50 码点；field_type 必填且在 FIELD_TYPE_MAP（1 文本/2 数字/3 日期/4 单选/5 多选/6 手机号/7 图片）；"
							+ "alert_required_message 必填非空白；is_open/is_required/is_edit 可选 0/1；key_name/distributor_id/alert_validate_message 可选；"
							+ "range 仅 field_type=2/3 读取（{start,end} 对象或数组），radio_list 仅 field_type=4/5 读取（数组，每元素 label/is_checked 非 null）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为新建字段行对象（24 键，与列表行同形）。"
							+ "副作用：INSERT config_request_fields + 多语言同步 + 非预设回写 md5 key_name + 删 Redis prevention 缓存；"
							+ "key_name/label 重复 → 422「操作失败！该模块下【%s】已存在！」；radio_list 格式有误 → 422「操作失败！验证的数据格式有误！」。"
							+ "@Activated(espier.config.request_fields.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.config.request_fields.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "创建配置的请求字段入参（@FlexibleBody；module_type/label/field_type/alert_required_message 必填，其余可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierRequestFieldsCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"module_type\":1,\"label\":\"手机号\",\"field_type\":6,"
																			+ "\"alert_required_message\":\"请填写手机号\",\"key_name\":\"mobile\","
																			+ "\"is_open\":1,\"is_required\":1,\"is_edit\":1,"
																			+ "\"alert_validate_message\":\"手机号格式不正确\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为新建字段行对象（24 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 模块类型必填！ /"
								+ " 字段信息必填且长度不能超过50个字符！ / 字段信息格式有误！ / 提示信息必填 / 是否启用的参数有误！ / 操作失败！该模块下【XX】已存在！ /"
								+ " 操作失败！验证的数据格式有误！ / 配置字段校验条件序列化失败 / 配置字段数据解析失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierRequestFieldsCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierRequestFieldsCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 为新建字段行 24 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"module_type\":1,\"label\":\"手机号\","
															+ "\"key_name\":\"mobile\",\"is_preset\":1,\"is_open\":1,\"is_required\":1,\"is_edit\":1,"
															+ "\"field_type\":6,\"validate_condition\":[],\"alert_required_message\":\"请填写手机号\","
															+ "\"alert_validate_message\":\"手机号格式不正确\",\"created\":1700000000,\"updated\":1700000000,"
															+ "\"field_type_desc\":\"手机号\",\"range\":[],\"radio_list\":[],\"created_desc\":\"2023-11-15 06:13:20\","
															+ "\"updated_desc\":\"2023-11-15 06:13:20\",\"is_must_start_required\":1,\"is_default\":1,"
															+ "\"module_type_desc\":\"会员个人信息\"}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "键名/标识重复（嵌入 422）",
											value = "{\"data\":{\"message\":\"操作失败！该模块下【mobile】已存在！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-label",
											summary = "字段标识校验失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"字段信息必填且长度不能超过50个字符！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.config.request_fields.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.config.request_fields.create")
	@PostMapping(value = "/request_fields", name = "创建配置的请求字段")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		long companyIdLong = extractCompanyId(request);
		int companyId = Math.toIntExact(companyIdLong);

		int moduleType = parseRequiredPositiveInt(merged.get("module_type"), "模块类型必填！");

		Object labelRaw = merged.get("label");
		if (labelRaw == null) {
			throw new BadRequestException("字段信息必填且长度不能超过50个字符！");
		}
		String label = String.valueOf(labelRaw).trim();
		if (!StringUtils.hasText(label)) {
			throw new BadRequestException("字段信息必填且长度不能超过50个字符！");
		}
		if (label.codePointCount(0, label.length()) > 50) {
			throw new BadRequestException("字段信息必填且长度不能超过50个字符！");
		}

		Object fieldTypeRaw = merged.get("field_type");
		if (fieldTypeRaw == null) {
			throw new BadRequestException("字段信息格式有误！");
		}
		int fieldType = parseStrictInt(fieldTypeRaw, "字段信息格式有误！");
		if (!ConfigRequestFieldsConstants.FIELD_TYPE_MAP.containsKey(fieldType)) {
			throw new BadRequestException("字段信息格式有误！");
		}

		Object alertReqRaw = merged.get("alert_required_message");
		if (alertReqRaw == null) {
			throw new BadRequestException("提示信息必填");
		}
		String alertRequired = String.valueOf(alertReqRaw).trim();
		if (!StringUtils.hasText(alertRequired)) {
			throw new BadRequestException("提示信息必填");
		}

		validateOptional01(merged, "is_open", "是否启用的参数有误！");
		validateOptional01(merged, "is_required", "是否必填的参数有误！");
		validateOptional01(merged, "is_edit", "是否可修改的参数有误！");

		Map<String, Object> result = configRequestFieldsApplicationService.create(companyId, moduleType, merged);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static void validateOptional01(Map<String, Object> merged, String key, String errMsg) {
		if (!merged.containsKey(key) || merged.get(key) == null) {
			return;
		}
		if (!canNormalizeTo01(merged.get(key))) {
			throw new BadRequestException(errMsg);
		}
	}

	private static boolean canNormalizeTo01(Object v) {
		if (v instanceof Boolean) {
			return true;
		}
		if (v instanceof Number n) {
			int i = n.intValue();
			return i == 0 || i == 1;
		}
		String s = String.valueOf(v).trim();
		return "0".equals(s) || "1".equals(s);
	}

	private static int parseRequiredPositiveInt(Object raw, String errMsg) {
		if (raw == null) {
			throw new BadRequestException(errMsg);
		}
		if (raw instanceof String s && !StringUtils.hasText(s.trim())) {
			throw new BadRequestException(errMsg);
		}
		int v;
		if (raw instanceof Number n) {
			v = n.intValue();
		} else {
			try {
				v = Integer.parseInt(String.valueOf(raw).trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException(errMsg);
			}
		}
		if (v <= 0) {
			throw new BadRequestException(errMsg);
		}
		return v;
	}

	private static int parseStrictInt(Object raw, String errMsg) {
		if (raw instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(String.valueOf(raw).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException(errMsg);
		}
	}

	@SuppressWarnings("unchecked")
	private long extractCompanyId(HttpServletRequest request) {
		Map<String, Object> user = (Map<String, Object>) request.getAttribute(
				OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (user == null) {
			throw new ResourceException("未登录");
		}
		Object v = user.get("company_id");
		if (v == null) {
			throw new ResourceException("无法获取公司ID");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(v.toString());
	}

	@SuppressWarnings("unchecked")
	private int extractCompanyIdAllowingZero(HttpServletRequest request) {
		Map<String, Object> user = (Map<String, Object>) request.getAttribute(
				OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (user == null) {
			return 0;
		}
		Object v = user.get("company_id");
		if (v == null) {
			return 0;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		return (int) LeadingNumberParser.parseAsLong(String.valueOf(v).trim());
	}

	private static int parseModuleTypeFromRequestOrBody(HttpServletRequest request, Map<String, Object> merged) {
		if (!merged.containsKey("module_type")) {
			return ConfigRequestFieldsConstants.MODULE_TYPE_MEMBER_INFO;
		}
		Object raw = merged.get("module_type");
		if (raw == null) {
			return ConfigRequestFieldsConstants.MODULE_TYPE_MEMBER_INFO;
		}
		if (raw instanceof String s && !StringUtils.hasText(s.trim())) {
			return ConfigRequestFieldsConstants.MODULE_TYPE_MEMBER_INFO;
		}
		String asStr = String.valueOf(raw).trim();
		if (!StringUtils.hasText(asStr)) {
			return ConfigRequestFieldsConstants.MODULE_TYPE_MEMBER_INFO;
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		return (int) LeadingNumberParser.parseAsLong(asStr);
	}

	@Operation(
			summary = "更新配置的请求字段的开关",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（extractCompanyIdAllowingZero 允许 0，不抛 403/422）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "id 定位行（缺失/null/空白 → 0；≤0 跳过更新幂等返回 status:true）；"
							+ "type 开关列（仅 id>0 时读取；1 is_open/2 is_required/3 is_edit/4 is_preset，缺失/非法 → 422「操作失败！更新的字段有误！」）；"
							+ "switch 宽松布尔（null/空白/false/0/数字 0 → 关，其余 → 开）。"
							+ "行不存在 → 422「无法查询到该数据」；关闭 is_open/is_required 且 key 在「必须开启且必填」列表 → 422「操作失败！该模块下【%s】必须开启且必须是必填！」；"
							+ "is_preset 最终按默认配置重算（type=4 时 switch 值被配置覆盖）。distributor_id 固定 0。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：UPDATE 开关列 + updated + 删 Redis prevention 缓存（仅 id>0 且行存在）。"
							+ "@Activated(espier.config.request_fields.switch) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.config.request_fields.switch",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新配置的请求字段开关入参（@FlexibleBody；id ≤0 幂等无操作，id >0 时 type 必须为 1-4）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierRequestFieldsSwitchBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"id\":1,\"type\":1,\"switch\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（id ≤0 幂等无操作也 true）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（无法查询到该数据 / 操作失败！更新的字段有误！ /"
								+ " 操作失败！该模块下【XX】必须开启且必须是必填！）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierRequestFieldsSwitchSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierRequestFieldsSwitchActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "开关更新成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "行不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"无法查询到该数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-must-required",
											summary = "必须开启且必填字段不可关（嵌入 422）",
											value = "{\"data\":{\"message\":\"操作失败！该模块下【mobile】必须开启且必须是必填！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.config.request_fields.switch】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.config.request_fields.switch")
	@PutMapping(value = "/request_fields/switch", name = "更新配置的请求字段的开关")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateSwitch(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		int companyId = extractCompanyIdAllowingZero(request);
		int id = parseUpdateInfoIdFromMerged(merged);

		if (id > 0) {
			int type = parseSwitchTypeFromMerged(merged);
			boolean switchOn = parseLooseBoolean(merged.get("switch"));
			configRequestFieldsApplicationService.updateSwitch(companyId, id, type, switchOn, 0);
		}

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新配置的请求字段的内容",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（extractCompanyId 不允许 0："
							+ "user 缺失 → 422「未登录」，company_id 缺失 → 422「无法获取公司ID」）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "id 定位行（缺失/无效 → 0 → 422「操作失败！不存在该数据！」）；label 必填 ≤50 码点；"
							+ "field_type 必填且在 FIELD_TYPE_MAP（1 文本/2 数字/3 日期/4 单选/5 多选/6 手机号/7 图片）；alert_required_message 必填非空白；"
							+ "distributor_id 可选（缺省 0，参与行匹配）；alert_validate_message 仅键存在且非 null 时更新；"
							+ "range 仅 field_type=2/3 读取，radio_list 仅 field_type=4/5 读取（数组，每元素 label/is_checked 非 null）。"
							+ "不更新 is_open/is_required/is_edit/key_name/module_type（开关走 /request_fields/switch，module_type 取自行数据）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为更新后的字段行对象（24 键，与列表行同形）。"
							+ "副作用：UPDATE config_request_fields + 多语言同步 + 删 Redis prevention 缓存；"
							+ "label 同模块重复 → 422「操作失败！该模块下【%s】已存在！」；更新 0 行/回读缺失 → 422「未查询到更新数据」。"
							+ "@Activated(espier.config.request_fields.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.config.request_fields.info",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新配置的请求字段内容入参（@FlexibleBody；id/label/field_type/alert_required_message 必填，其余可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierRequestFieldsUpdateInfoBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"id\":1,\"label\":\"手机号\",\"field_type\":6,"
																			+ "\"alert_required_message\":\"请填写手机号\","
																			+ "\"alert_validate_message\":\"手机号格式不正确\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后的字段行对象（24 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 操作失败！不存在该数据！ /"
								+ " 字段信息必填且长度不能超过50个字符！ / 字段信息格式有误！ / 提示信息必填 / 操作失败！该模块下【XX】已存在！ /"
								+ " 操作失败！验证的数据格式有误！ / 未查询到更新数据 / 配置字段校验条件序列化失败 / 配置字段数据解析失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierRequestFieldsUpdateInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierRequestFieldsUpdateInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 为更新后字段行 24 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"id\":1,\"company_id\":1,\"distributor_id\":0,\"module_type\":1,\"label\":\"手机号\","
															+ "\"key_name\":\"mobile\",\"is_preset\":1,\"is_open\":1,\"is_required\":1,\"is_edit\":1,"
															+ "\"field_type\":6,\"validate_condition\":[],\"alert_required_message\":\"请填写手机号\","
															+ "\"alert_validate_message\":\"手机号格式不正确\",\"created\":1700000000,\"updated\":1700000000,"
															+ "\"field_type_desc\":\"手机号\",\"range\":[],\"radio_list\":[],\"created_desc\":\"2023-11-15 06:13:20\","
															+ "\"updated_desc\":\"2023-11-15 06:13:20\",\"is_must_start_required\":1,\"is_default\":1,"
															+ "\"module_type_desc\":\"会员个人信息\"}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "行不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"操作失败！不存在该数据！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "标识同模块重复（嵌入 422）",
											value = "{\"data\":{\"message\":\"操作失败！该模块下【手机号】已存在！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.config.request_fields.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.config.request_fields.info")
	@PutMapping(value = "/request_fields/info", name = "更新配置的请求字段的内容")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		long companyIdLong = extractCompanyId(request);
		int companyId = Math.toIntExact(companyIdLong);

		int id = parseUpdateInfoIdFromMerged(merged);

		Object labelRaw = merged.get("label");
		if (labelRaw == null) {
			throw new BadRequestException("字段信息必填且长度不能超过50个字符！");
		}
		String label = String.valueOf(labelRaw).trim();
		if (!StringUtils.hasText(label)) {
			throw new BadRequestException("字段信息必填且长度不能超过50个字符！");
		}
		if (label.codePointCount(0, label.length()) > 50) {
			throw new BadRequestException("字段信息必填且长度不能超过50个字符！");
		}

		Object fieldTypeRaw = merged.get("field_type");
		if (fieldTypeRaw == null) {
			throw new BadRequestException("字段信息格式有误！");
		}
		int fieldType = parseStrictInt(fieldTypeRaw, "字段信息格式有误！");
		if (!ConfigRequestFieldsConstants.FIELD_TYPE_MAP.containsKey(fieldType)) {
			throw new BadRequestException("字段信息格式有误！");
		}

		Object alertReqRaw = merged.get("alert_required_message");
		if (alertReqRaw == null) {
			throw new BadRequestException("提示信息必填");
		}
		String alertRequired = String.valueOf(alertReqRaw).trim();
		if (!StringUtils.hasText(alertRequired)) {
			throw new BadRequestException("提示信息必填");
		}

		Map<String, Object> result = configRequestFieldsApplicationService.updateInfo(companyId, id, merged);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static int parseUpdateInfoIdFromMerged(Map<String, Object> merged) {
		if (!merged.containsKey("id")) {
			return 0;
		}
		Object v = merged.get("id");
		if (v == null) {
			return 0;
		}
		if (v instanceof String s && !StringUtils.hasText(s.trim())) {
			return 0;
		}
		if (v instanceof Number n) {
			long ln = n.longValue();
			if (ln > Integer.MAX_VALUE) {
				return Integer.MAX_VALUE;
			}
			if (ln < Integer.MIN_VALUE) {
				return Integer.MIN_VALUE;
			}
			return (int) ln;
		}
		long parsed = LeadingNumberParser.parseAsLong(String.valueOf(v).trim());
		if (parsed > Integer.MAX_VALUE) {
			return Integer.MAX_VALUE;
		}
		if (parsed < Integer.MIN_VALUE) {
			return Integer.MIN_VALUE;
		}
		return (int) parsed;
	}

	private static int parseSwitchTypeFromMerged(Map<String, Object> merged) {
		if (!merged.containsKey("type")) {
			return 0;
		}
		Object raw = merged.get("type");
		if (raw == null) {
			return 0;
		}
		if (raw instanceof String s && !StringUtils.hasText(s.trim())) {
			return 0;
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		long parsed = LeadingNumberParser.parseAsLong(String.valueOf(raw).trim());
		if (parsed > Integer.MAX_VALUE) {
			return Integer.MAX_VALUE;
		}
		if (parsed < Integer.MIN_VALUE) {
			return Integer.MIN_VALUE;
		}
		return (int) parsed;
	}

	private static boolean parseLooseBoolean(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw instanceof Number n) {
			return n.intValue() != 0;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return false;
			}
			String lower = t.toLowerCase(Locale.ROOT);
			if ("false".equals(lower) || "0".equals(lower)) {
				return false;
			}
			if ("true".equals(lower) || "1".equals(lower)) {
				return true;
			}
			return true;
		}
		String t = String.valueOf(raw).trim();
		if (!StringUtils.hasText(t)) {
			return false;
		}
		String lower = t.toLowerCase(Locale.ROOT);
		if ("false".equals(lower) || "0".equals(lower)) {
			return false;
		}
		if ("true".equals(lower) || "1".equals(lower)) {
			return true;
		}
		return true;
	}

	@Operation(
			summary = "删除配置的请求字段",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（extractCompanyIdAllowingZero 允许 0，不抛 403）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）：id 可选（缺失/null/空白 → 0 → 无匹配行幂等返回）；"
							+ "行不存在 → 幂等 status:true；默认配置项 key 不可删 → 422「操作失败！该模块下【%s】是默认项，无法删除！」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：DELETE config_request_fields 行 + 删 Redis prevention 缓存（仅非默认项且行存在）。"
							+ "@Activated(espier.config.request_fields.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.config.request_fields.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除配置的请求字段入参（@FlexibleBody；id 可选，缺失/无效 → 幂等无操作）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierRequestFieldsDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（行不存在也 true）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（操作失败！该模块下【XX】是默认项，无法删除！）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierRequestFieldsDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierRequestFieldsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-default",
											summary = "默认项不可删（嵌入 422）",
											value = "{\"data\":{\"message\":\"操作失败！该模块下【truename】是默认项，无法删除！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.config.request_fields.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.config.request_fields.delete")
	@DeleteMapping(value = "/request_fields", name = "删除配置的请求字段")
	public ResponseEntity<ApiResult<Map<String, Object>>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		int companyId = extractCompanyIdAllowingZero(request);
		int id = parseUpdateInfoIdFromMerged(merged);

		configRequestFieldsApplicationService.deleteForChiefApplyField(companyId, id, 0);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "设置配置请求字段的配置项",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（extractCompanyIdAllowingZero 允许 0，不抛 403）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）：module_type 选模块（缺省 1=会员个人信息，2=团长信息）；"
							+ "**仅 switch_first_auth_force_validation 键持久化**（0/1，写 Redis hash），其余键忽略。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：写 Redis hash（hash:ConfigRequestFieldsSetting_{moduleType}_0:{sha1(companyId)}）。"
							+ "@Activated(espier.config.request_field_setting.post) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.config.request_field_setting.post",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "设置配置请求字段的配置项入参（@FlexibleBody；仅 switch_first_auth_force_validation 生效，module_type 选模块）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierRequestFieldSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"module_type\":1,\"switch_first_auth_force_validation\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "@Activated 失败也走 HTTP 200（Dingo {data:{message,status_code=500,code}}）。本方法无业务校验失败形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierRequestFieldSettingSaveSuccessEnvelopeDoc.class,
													EspierRequestFieldSettingSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.config.request_field_setting.post】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/摘要异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.config.request_field_setting.post")
	@PostMapping(value = "/request_field_setting", name = "设置配置请求字段的配置项")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		int companyId = extractCompanyIdAllowingZero(request);
		int moduleType = parseModuleTypeFromRequestOrBody(request, merged);
		configRequestFieldsApplicationService.updateConfig(companyId, moduleType, merged, 0);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取配置请求字段的配置项",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（extractCompanyIdAllowingZero 允许 0，不抛 403）。"
							+ "**GET 双通道**：module_type 可经 query 或 @FlexibleBody body 传入（body 覆盖 query；OAS 不输出 GET requestBody，按等价 query 表达）；"
							+ "缺省 1（会员个人信息），2=社区团购团长信息；LeadingNumberParser 解析。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 switch_first_auth_force_validation（Integer 0/1，缺省 0）。"
							+ "副作用：只读 Redis hash（hash:ConfigRequestFieldsSetting_{moduleType}_0:{sha1(companyId)}），无写库。"
							+ "@Activated(espier.config.request_field_setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.config.request_field_setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 switch_first_auth_force_validation（Integer 0/1）。"
								+ "@Activated 失败也走 HTTP 200（Dingo {data:{message,status_code=500,code}}）。本方法无业务校验失败形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierRequestFieldSettingSuccessEnvelopeDoc.class,
													EspierRequestFieldSettingActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "配置项成功（data.switch_first_auth_force_validation）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"switch_first_auth_force_validation\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.config.request_field_setting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/摘要异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "module_type", required = false,
			description = "模块类型（GET 双通道：query 或 body 等价，body 覆盖；缺省 1=会员个人信息，2=社区团购团长信息）",
			schema = @Schema(type = "integer", format = "int32", defaultValue = "1"), example = "1")
	@Activated(routeAlias = "espier.config.request_field_setting.get")
	@GetMapping(value = "/request_field_setting", name = "获取配置请求字段的配置项")
	public ResponseEntity<ApiResult<Map<String, Object>>> getConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		int companyId = extractCompanyIdAllowingZero(request);
		int moduleType = parseModuleTypeFromRequestOrBody(request, merged);
		Map<String, Object> payload = configRequestFieldsApplicationService.getConfig(companyId, moduleType, 0);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}
}
