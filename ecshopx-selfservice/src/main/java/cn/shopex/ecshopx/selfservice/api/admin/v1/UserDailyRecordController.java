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

package cn.shopex.ecshopx.selfservice.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.selfservice.service.UserDailyRecordAllUserListService;
import cn.shopex.ecshopx.selfservice.service.UserDailyRecordDateListService;
import cn.shopex.ecshopx.selfservice.service.UserDailyRecordPersonalRecordService;
import cn.shopex.ecshopx.selfservice.service.UserDailyRecordPhysicalSettingService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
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
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalAllUserListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalDateListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalDateListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalDateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalUserDataActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalUserDataBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalUserDataSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalSettingSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalSettingGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalAllUserListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfservicePhysicalAllUserListActivatedFailEnvelopeDoc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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
@Tag(name = "管理端-体测数据", description = "体测表单配置/会员体测记录（selfservice physical）")
@RestController("selfserviceUserDailyRecordAdminV1")
@RequestMapping("/api/v1")
public class UserDailyRecordController {

	private final UserDailyRecordPhysicalSettingService userDailyRecordPhysicalSettingService;
	private final UserDailyRecordAllUserListService userDailyRecordAllUserListService;
	private final UserDailyRecordDateListService userDailyRecordDateListService;
	private final UserDailyRecordPersonalRecordService userDailyRecordPersonalRecordService;
	private final LangueProperties langueProperties;

	public UserDailyRecordController(
			UserDailyRecordPhysicalSettingService userDailyRecordPhysicalSettingService,
			UserDailyRecordAllUserListService userDailyRecordAllUserListService,
			UserDailyRecordDateListService userDailyRecordDateListService,
			UserDailyRecordPersonalRecordService userDailyRecordPersonalRecordService,
			LangueProperties langueProperties) {
		this.userDailyRecordPhysicalSettingService = userDailyRecordPhysicalSettingService;
		this.userDailyRecordAllUserListService = userDailyRecordAllUserListService;
		this.userDailyRecordDateListService = userDailyRecordDateListService;
		this.userDailyRecordPersonalRecordService = userDailyRecordPersonalRecordService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "配置体测表单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "入参为 **@RequestParam（query 或 form）**：temp_id/status 缺省 \\\"0\\\"；空/\\\"0\\\" 视为 0；非数字 → 各"
					+ "自 422「temp_id 格式不正确」/「status 格式不正确」。**status 真值（非空且非\\\"0\\\"）但 temp_id 空/\\\"0\\\" → 42"
					+ "2「请选择表单模板」**（Locale 消息）。副作用：**Redis SET settingPhysical:{company_id}={temp_id,status} JS"
					+ "ON（无过期，覆盖写）**；**先写缓存后校验模板**：status 真值且 temp_id≠0 时当前公司查无模板 → 422「模板不存在」，**缓存已写入不回滚（实现如此）"
					+ "**。成功为标准 ApiResult {code:200,msg:success,data:{temp_id,status}}（+条件键 temp_name：status 真值"
					+ "且 temp_id≠0 时模板名，多语言覆盖）。POST 触发 @ShopLog。@Activated(selfhelp.setting.physical.set) 失败 → "
					+ "HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.setting.physical.set",
			parameters = {
				@Parameter(name = "temp_id", in = ParameterIn.QUERY,
						description = "表单模板ID（query 或 form；严格 Long 解析；空/\"0\" → 0；非数字 → 422「temp_id 格式不正确」；status 真值时须非 0 且模板存在）",
						example = "1", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "启用状态（query 或 form；空/\"0\" → 0；否则严格 Long 解析（非数字 → 422「status 格式不正确」；负数接受）；真值=原始参数非空且非\"0\"）",
						example = "1", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={temp_id,status}（+条件键 temp_name）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SelfservicePhysicalSettingSetBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfservicePhysicalSettingSetSuccessEnvelopeDoc.class,
													SelfservicePhysicalSettingSetBizFailEnvelopeDoc.class,
													SelfservicePhysicalSettingSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "启用并绑定模板（含 temp_name）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"temp_id\":1,\"status\":1,\"temp_name\":\"通"
													+ "用体测表\"}}"),
									@ExampleObject(
											name = "success-off",
											summary = "关闭/清空配置（temp_id=0,status=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"temp_id\":0,\"status\":0}}"),
									@ExampleObject(
											name = "fail-select",
											summary = "status 真值但未选模板（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择表单模板\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "模板不存在（嵌入 422；缓存已写入）",
											value = "{\"data\":{\"message\":\"模板不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.setting.physical.set】\",\"status_code\":500,\""
													+ "code\":400500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.setting.physical.set")
	@PostMapping(value = "/selfhelp/setting/physical", name = "配置体测表单")
	public ResponseEntity<ApiResult<Map<String, Object>>> settingPhysical(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(value = "temp_id", required = false, defaultValue = "0") String tempId,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false, defaultValue = "0") String status) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		Locale locale = httpRequest.getLocale();
		String langTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				userDailyRecordPhysicalSettingService.settingPhysical(companyId, tempId, status, langTag, locale);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyId(Map<String, Object> jwt) {
		Object cid = jwt.get("company_id");
		if (cid == null) {
			throw new BadRequestException("company_id 无效");
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException("company_id 无效");
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException("company_id 无效");
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException("company_id 无效");
			}
		}
		if (result <= 0L) {
			throw new BadRequestException("company_id 无效");
		}
		return result;
	}

	@Operation(
			summary = "获取体测表单配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "无业务入参；只读，无写副作用。数据源 **Redis 键 settingPhysical:{company_id}**（由 POST 同路径「配置体测表单」写入，仅 temp_"
					+ "id/status 两键）；键缺失/空白/非法 JSON/非对象 → 默认 {status:0,temp_id:0}；缓存对象整体透传（status/temp_id 缺失补 0"
					+ "）。**temp_name 条件键**：temp_id 有效正整数且当前公司模板存在 → 模板名（请求语言多语言覆盖）；非法字符串/非数字类型/模板缺失 → 空串；temp_i"
					+ "d 为 0/\"0\"/空串/false → 缺失。成功为标准 ApiResult {code:200,msg:success,data}。@Activated(selfhel"
					+ "p.setting.physical.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/4"
					+ "2014）。",
			operationId = "selfhelp.setting.physical.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status,temp_id}（+条件键 temp_name）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfservicePhysicalSettingGetSuccessEnvelopeDoc.class,
													SelfservicePhysicalSettingGetBizFailEnvelopeDoc.class,
													SelfservicePhysicalSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已启用并绑定模板（含 temp_name）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"temp_id\":1,\"status\":1,\"temp_name\":\"通"
													+ "用体测表\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（Redis 键缺失，默认值）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":0,\"temp_id\":0}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.setting.physical.get】\",\"status_code\":500,\""
													+ "code\":400500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 连接异常未捕获走此形态（多语言覆盖读失败静默）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.setting.physical.get")
	@GetMapping(value = "/selfhelp/setting/physical", name = "获取体测表单配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSettingPhysical(
			@Parameter(hidden = true) HttpServletRequest httpRequest) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String langTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				userDailyRecordPhysicalSettingService.getSettingPhysical(companyId, langTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取体测数据所有会员（最近一次的记录）",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "入参 5 query：form_type（**须 physical，否则空结果**；缺省 physical）、mobile/username（**加密精确 eq 查会员转 ID 筛选**；"
							+ "username 覆盖 mobile；无命中 → 空）、page/pageSize（**接受但被忽略——固定第 1 页 20 条**）。"
							+ "体测配置 Redis settingPhysical:{company} 无 temp_id → 空结果。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list,total_count,colstitle}}**："
							+ "行 12 固定键 + 动态字段键（form_data key_index 宽松 true 的 field_name → 值字符串；colstitle 提供 prop/label 列定义）；"
							+ "**mobile/username 加密原样未解密**。只读（含 Redis）。"
							+ "@Activated(selfhelp.physical.alluserlist) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.physical.alluserlist")
	@Parameter(name = "form_type", in = ParameterIn.QUERY, required = false,
			description = "表单类型（**须 physical**；其他值 → 空结果；缺省 physical）",
			schema = @Schema(type = "string", defaultValue = "physical"), example = "physical")
	@Parameter(name = "mobile", in = ParameterIn.QUERY, required = false,
			description = "手机号（加密精确 eq 查会员转 user_id IN；无命中 → 空；被 username 覆盖）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(name = "username", in = ParameterIn.QUERY, required = false,
			description = "会员名（加密精确 eq 查 members_info；覆盖 mobile 筛选）",
			schema = @Schema(type = "string"), example = "张三")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（**接受但被忽略，固定第 1 页**）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
			description = "每页条数（**接受但被忽略，固定 20 条**）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 list/total_count/colstitle。"
								+ "参数失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfservicePhysicalAllUserListSuccessEnvelopeDoc.class,
													SelfservicePhysicalAllUserListBizFailEnvelopeDoc.class,
													SelfservicePhysicalAllUserListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 会员（动态键 height/weight + colstitle）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":10,\"company_id\":1,\"user"
															+ "_id\":1001,\"record_date\":1764892800,\"shop_id\":5,\"created\":1764892800,\"updated\":n"
															+ "ull,\"operator_id\":0,\"operator\":null,\"temp_id\":2,\"height\":\"175\",\"weight\":\"70"
															+ "\",\"mobile\":\"\",\"username\":\"\"}],\"total_count\":1,\"colstitle\":[{\"prop\":\"heig"
															+ "ht\",\"label\":\"身高\"},{\"prop\":\"weight\",\"label\":\"体重\"}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "无配置/无记录/筛选无命中",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0,\"colstitle\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.physical.alluserlist】\","
															+ "\"status_code\":500,\"code\":400500}}")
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
	@Activated(routeAlias = "selfhelp.physical.alluserlist")
	@SuppressWarnings("unused")
	@GetMapping(value = "/selfhelp/physical/alluserlist", name = "获取体测数据所有会员（最近一次的记录）")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAllUserList(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(value = "form_type", required = false, defaultValue = "physical") String formType,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "username", required = false) String username,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageIgnored,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeIgnored) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		Map<String, Object> body =
				userDailyRecordAllUserListService.getAllUserList(companyId, formType, mobile, username);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "获取指定会员最近5次的体测记录",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "入参 5 query：day（**返回记录条数上限**，缺省/非数字 → 5；负数钳 0）、user_id（**缺失/0/非数字 → 空双数组不报错**）、"
							+ "timeChoosed（yyyyMMdd 上界；缺省/0/undefined/非法 → 今天（系统时区））、form_type（须 physical）、shop_id（非数字 → 忽略；非 0 精确 eq）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list,keyindex}}**：按字段聚合（record_date DESC,id DESC），"
							+ "行 3 固定键（fieldname/fieldkey/fieldvalue Double 数组缺位 null）+ 条件 thisweek/lastweek（第 1/2 条值）；"
							+ "keyindex 为 key_index 宽松 truthy 子集。只读（含 Redis）。"
							+ "@Activated(selfhelp.physical.userlist) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.physical.userlist")
	@Parameter(name = "day", in = ParameterIn.QUERY, required = false,
			description = "返回记录条数上限（非日历天数；缺省/空白/非数字 → 5；负数钳 0）",
			schema = @Schema(type = "string", defaultValue = "5"), example = "5")
	@Parameter(name = "user_id", in = ParameterIn.QUERY, required = false,
			description = "会员用户 ID（缺失/0/非数字 → 空双数组不报错）",
			schema = @Schema(type = "string"), example = "1001")
	@Parameter(name = "timeChoosed", in = ParameterIn.QUERY, required = false,
			description = "记录日期上界（yyyyMMdd，含；缺省/0/undefined/非法 → 今天（系统时区））",
			schema = @Schema(type = "string"), example = "20261204")
	@Parameter(name = "form_type", in = ParameterIn.QUERY, required = false,
			description = "表单类型（须 physical；缺省 physical）",
			schema = @Schema(type = "string", defaultValue = "physical"), example = "physical")
	@Parameter(name = "shop_id", in = ParameterIn.QUERY, required = false,
			description = "门店 ID（非数字 → 忽略；非 0 精确 eq）",
			schema = @Schema(type = "string"), example = "5")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list/keyindex（字段聚合行）。"
								+ "参数失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfservicePhysicalUserDataSuccessEnvelopeDoc.class,
													SelfservicePhysicalUserDataBizFailEnvelopeDoc.class,
													SelfservicePhysicalUserDataActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "身高字段 2 次记录（thisweek/lastweek）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"fieldname\":\"身高\",\"fieldkey\""
															+ ":\"height\",\"fieldvalue\":[175.0,174.0],\"thisweek\":175.0,\"lastweek\":174.0}],\"keyin"
															+ "dex\":[{\"fieldname\":\"身高\",\"fieldkey\":\"height\",\"fieldvalue\":[175.0,174.0],\"this"
															+ "week\":175.0,\"lastweek\":174.0}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "user_id 无效/无配置/无记录",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"keyindex\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.physical.userlist】\","
															+ "\"status_code\":500,\"code\":400500}}")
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
	@Activated(routeAlias = "selfhelp.physical.userlist")
	@GetMapping(value = "/selfhelp/physical/userdata", name = "获取指定会员最近5次的体测记录")
	public ResponseEntity<ApiResult<Map<String, Object>>> getUserPersonalRecord(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(value = "day", required = false, defaultValue = "5") String dayRaw,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "timeChoosed", required = false) String timeChoosedRaw,
			@Parameter(hidden = true) @RequestParam(value = "form_type", required = false, defaultValue = "physical") String formType,
			@Parameter(hidden = true) @RequestParam(value = "shop_id", required = false) String shopIdRaw) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		int pageSize = parsePersonalRecordLimit(dayRaw);
		long userId = parseUserIdForPersonalRecord(userIdRaw);
		Long shopIdOrNull = parseShopIdLenient(shopIdRaw);
		int recordDateLte = computeRecordDateUpperBound(timeChoosedRaw);
		Map<String, Object> data = userDailyRecordPersonalRecordService.getUserPersonalRecord(
				companyId, userId, pageSize, recordDateLte, shopIdOrNull, formType);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取所有记录的日期列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → 固定英文句"
							+ "→ unauthorized=true 真实 401 包装 code=401001；company_id 缺失/非数字 → 422「company_id 无效」）。"
							+ "入参 4 query：form_type（须 physical，缺省 physical；否则按 tempId=0 查询通常空）、user_id（可选；非数字 → 422「user_id 格式不正确」）、"
							+ "page（缺省 1；非整数 → 422「page 格式不正确」；≤0 归一 1）、pageSize（缺省 100；非整数 → 422；**≤0 → 全量**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list,total_count}}**，行恒 2 键"
							+ "（record_date **yyyyMMdd 整数** + record_date_str yyyy-MM-dd；库内非法日期 → 422「record_date 数据异常」）。只读（含 Redis）。"
							+ "@Activated(selfhelp.physical.datelist) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.physical.datelist")
	@Parameter(name = "form_type", in = ParameterIn.QUERY, required = false,
			description = "表单类型（须 physical；缺省 physical）",
			schema = @Schema(type = "string", defaultValue = "physical"), example = "physical")
	@Parameter(name = "user_id", in = ParameterIn.QUERY, required = false,
			description = "会员用户 ID（可选；非数字 → 422「user_id 格式不正确」）",
			schema = @Schema(type = "string"), example = "1001")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（缺省 1；非整数 → 422「page 格式不正确」；≤0 归一 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
			description = "每页条数（缺省 100；非整数 → 422；**≤0 → 全量返回**）",
			schema = @Schema(type = "string", defaultValue = "100"), example = "100")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list/total_count（行 2 键）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SelfservicePhysicalDateListBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfservicePhysicalDateListSuccessEnvelopeDoc.class,
													SelfservicePhysicalDateListBizFailEnvelopeDoc.class,
													SelfservicePhysicalDateListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 个日期（yyyyMMdd 整数 + 文本）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"record_date\":20261204,\"record"
															+ "_date_str\":\"2026-12-04\"}],\"total_count\":1}}"),
									@ExampleObject(
											name = "empty",
											summary = "无记录",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-user",
											summary = "user_id 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"user_id 格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.physical.datelist】\","
															+ "\"status_code\":500,\"code\":400500}}")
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
	@Activated(routeAlias = "selfhelp.physical.datelist")
	@GetMapping(value = "/selfhelp/physical/datelist", name = "获取所有记录的日期列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRecordDateList(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(value = "form_type", required = false, defaultValue = "physical") String formType,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "100") String pageSizeRaw) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		Long userId = parseOptionalUserId(userIdRaw);
		int page = parsePage(pageRaw);
		int pageSize = parsePageSize(pageSizeRaw);
		Map<String, Object> data =
				userDailyRecordDateListService.getRecordDateList(companyId, formType, userId, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Long parseOptionalUserId(String userIdRaw) {
		if (!StringUtils.hasText(userIdRaw)) {
			return null;
		}
		try {
			return Long.parseLong(userIdRaw.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("user_id 格式不正确");
		}
	}

	private static int parsePage(String pageRaw) {
		int page;
		try {
			page = Integer.parseInt(pageRaw.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("page 格式不正确");
		}
		if (page <= 0) {
			return 1;
		}
		return page;
	}

	private static int parsePageSize(String pageSizeRaw) {
		try {
			return Integer.parseInt(pageSizeRaw.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("pageSize 格式不正确");
		}
	}

	/** Query {@code day} is the max number of rows to return (not calendar days). */
	private static int parsePersonalRecordLimit(String dayRaw) {
		if (dayRaw == null) {
			return 5;
		}
		String t = dayRaw.trim();
		if (t.isEmpty()) {
			return 5;
		}
		try {
			return Integer.parseInt(t);
		} catch (NumberFormatException ex) {
			return 5;
		}
	}

	private static long parseUserIdForPersonalRecord(String userIdRaw) {
		if (!StringUtils.hasText(userIdRaw)) {
			return 0L;
		}
		String t = userIdRaw.trim();
		if ("0".equals(t)) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException ex) {
			return 0L;
		}
	}

	private static Long parseShopIdLenient(String shopIdRaw) {
		if (!StringUtils.hasText(shopIdRaw)) {
			return null;
		}
		try {
			return Long.parseLong(shopIdRaw.trim());
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	/**
	 * Upper bound for {@code record_date} (yyyyMMdd). Uses {@link ZoneId#systemDefault()} so the
	 * calendar day matches JVM / deployment timezone operations.
	 */
	private static int computeRecordDateUpperBound(String timeChoosedRaw) {
		ZoneId zone = ZoneId.systemDefault();
		int todayYmd = todayAsYyyyMmDd(zone);
		if ("undefined".equals(timeChoosedRaw)) {
			return todayYmd;
		}
		String effective = timeChoosedRaw == null ? "" : timeChoosedRaw.trim();
		if (effective.isEmpty() || "0".equals(effective)) {
			return todayYmd;
		}
		if (effective.length() == 8 && effective.chars().allMatch(Character::isDigit)) {
			try {
				return Integer.parseInt(effective);
			} catch (NumberFormatException ex) {
				return todayYmd;
			}
		}
		return todayYmd;
	}

	private static int todayAsYyyyMmDd(ZoneId zone) {
		return Integer.parseInt(LocalDate.now(zone).format(DateTimeFormatter.ofPattern("yyyyMMdd")));
	}
}
