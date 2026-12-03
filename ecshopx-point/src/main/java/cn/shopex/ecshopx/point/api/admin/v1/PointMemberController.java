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

package cn.shopex.ecshopx.point.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointAdjustmentActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointAdjustmentBizFailEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointAdjustmentBodyDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointAdjustmentForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointAdjustmentSuccessEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointMemberExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointMemberExportSuccessDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointMemberListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointMemberListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointMemberPointCountIndexActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.point.api.admin.v1.doc.PointMemberPointCountIndexSuccessDoc;
import cn.shopex.ecshopx.point.service.PointMemberListService;
import cn.shopex.ecshopx.point.service.PointMemberManualAdjustmentService;
import cn.shopex.ecshopx.point.service.PointMemberPointCountReadService;
import cn.shopex.ecshopx.point.service.export.PointMemberLogExportOrchestratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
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
@Tag(name = "管理端-用户积分", description = "用户积分列表/调整/总览/流水导出（point member）")
@RestController("pointMemberAdminV1")
@RequestMapping("/api/v1")
public class PointMemberController {

	private final PointMemberManualAdjustmentService pointMemberManualAdjustmentService;
	private final PointMemberPointCountReadService pointMemberPointCountReadService;
	private final PointMemberListService pointMemberListService;
	private final PointMemberLogExportOrchestratorService pointMemberLogExportOrchestratorService;

	public PointMemberController(
			PointMemberManualAdjustmentService pointMemberManualAdjustmentService,
			PointMemberPointCountReadService pointMemberPointCountReadService,
			PointMemberListService pointMemberListService,
			PointMemberLogExportOrchestratorService pointMemberLogExportOrchestratorService) {
		this.pointMemberManualAdjustmentService = pointMemberManualAdjustmentService;
		this.pointMemberPointCountReadService = pointMemberPointCountReadService;
		this.pointMemberListService = pointMemberListService;
		this.pointMemberLogExportOrchestratorService = pointMemberLogExportOrchestratorService;
	}

	@Operation(
			summary = "用户积分列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query。"
							+ "过滤：company_id + 会员维度（mobile 精确/username 精确/name 模糊 → **user_id 集合交集**，交集空 → 空结果；"
							+ "无维度过滤且 user_id>0 → 单会员）+ date_begin≠0 → created ≥ 值"
							+ "（**date_end 缺失 → 1=0 恒空列表**；有值 → created ≤）。排序 created DESC。"
							+ "page/pageSize 框架 int 绑定（缺省 1/20；**非数字 → 框架真实 400**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）/list；"
							+ "**行双分支异构（各恒 20 键）**：达摩 CRM 积分集成开启 → DM 行（第三方逐会员分页合并，"
							+ "total_count=Σ第三方 totalCount；journal_type 为文案字符串，多 effect_time/order_remark/remark）；"
							+ "否则本地流水行（含 id/outin_type/journal_type_desc/s_point + 会员摘要 username/name/mobile）。"
							+ "副作用：DM 分支第三方 CRM 调用；本地只读；GET 不触发 @ShopLog。"
							+ "@Activated(point.member.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "point.member.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 20 键，本地/DM 异构）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointMemberListSuccessEnvelopeDoc.class,
													PointMemberListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-local",
											summary = "本地流水行（20 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"user_id\":1,"
															+ "\"company_id\":1,\"journal_type\":1,\"point_desc\":\"下单获得积分，当前剩余积分：100\","
															+ "\"income\":100,\"outcome\":0,\"order_id\":\"202311010001\",\"outin_type\":\"in\","
															+ "\"point\":100,\"created\":1700000000,\"updated\":1700000000,\"operater\":\"\","
															+ "\"operater_remark\":\"\",\"external_id\":\"\",\"journal_type_desc\":\"下单获得积分\","
															+ "\"s_point\":100,\"username\":\"user1\",\"name\":\"张三\",\"mobile\":\"13800138000\"}]}}"),
									@ExampleObject(
											name = "success-dm",
											summary = "达摩 CRM 行（20 键，journal_type 文案字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"user_id\":1,"
															+ "\"company_id\":1,\"journal_type\":\"消费积分\",\"point_desc\":\"积分变更\","
															+ "\"income\":0,\"outcome\":50,\"order_id\":\"202311010001\",\"created\":1700000000,"
															+ "\"updated\":0,\"external_id\":\"\",\"operater\":\"\",\"operater_remark\":\"\","
															+ "\"s_point\":950,\"point\":50,\"effect_time\":null,"
															+ "\"order_remark\":\"202311010001--R1\",\"remark\":\"\","
															+ "\"username\":\"user1\",\"name\":\"张三\",\"mobile\":\"13800138000\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据/维度交集空/date_end 缺失（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【point.member.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：page/pageSize/user_id/date_begin/date_end "
								+ "非数字 → 标准 ApiResult {code:400,msg:\"参数类型错误: {参数名}\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方异常未捕获也走此形态。",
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
			description = "页码（框架 int 绑定，缺省 1；非数字 → 绑定错误）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（框架 int 绑定，缺省 20；DM 分支按会员数均分）",
			schema = @Schema(type = "integer", defaultValue = "20"), example = "20")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
			description = "会员用户 ID（缺省 0；>0 且无 mobile/username/name 维度时单会员过滤）",
			schema = @Schema(type = "integer", defaultValue = "0"), example = "0")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "mobile", required = false,
			description = "会员手机号（精确 → user_id 集合，与其他维度交集；交集空 → 空结果）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "username", required = false,
			description = "会员用户名（精确 → user_id 集合交集）", schema = @Schema(type = "string"), example = "user1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "name", required = false,
			description = "会员姓名（模糊 contains → user_id 集合交集）", schema = @Schema(type = "string"), example = "张")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "date_begin", required = false,
			description = "创建时间起（Unix 秒；≠0 才生效 → created ≥ 值；**此时 date_end 缺失 → 恒空列表**）",
			schema = @Schema(type = "integer"), example = "1698768000")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "date_end", required = false,
			description = "创建时间止（Unix 秒；仅 date_begin 生效时读取 → created ≤ 值）",
			schema = @Schema(type = "integer"), example = "1701360000")
	@Activated(routeAlias = "point.member.list")
	@GetMapping(value = "/point/member", name = "用户积分列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> lists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", defaultValue = "20") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false, defaultValue = "0") long userIdParam,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "username", required = false) String username,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String name,
			@Parameter(hidden = true) @RequestParam(value = "date_begin", required = false) Long dateBegin,
			@Parameter(hidden = true) @RequestParam(value = "date_end", required = false) Long dateEnd) {
		long companyId = parseCompanyIdFromJwt(request);
		Map<String, Object> inner = pointMemberListService.lists(
				companyId, page, pageSize, userIdParam, mobile, username, name, dateBegin, dateEnd);
		return ResponseEntity.ok(ApiResult.ok(inner));
	}

	@Operation(
			summary = "导出用户积分列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_id/operator_type 宽松读。"
							+ "过滤与列表一致但走**导出专用 wrapper**：company_id + 会员维度交集（mobile/username/name；交集空 → 空）"
							+ "/user_id>0 单会员 + date_begin≠0 → created ≥、date_end≠0 → created ≤（**两端独立生效，无 1=0 陷阱**）。"
							+ "page/pageSize 声明但**导出编排不消费**（全量分批）。"
							+ "should_queue：**缺省 true → ASYNC Redis slow 队列** EXPORT_FILE_JOB_MEMBER_POINT_LOGS；"
							+ "显式空白/false/0/其他非真值 → **当前线程同步 CSV 导出**（true/1/yes 忽略大小写为真）。"
							+ "前置：**本地流水 count≤0 → Resource「导出有误,暂无数据导出」→ HTTP 200 嵌入 422**（DM 集成公司也按本地计数）。"
							+ "**成功为裸 JSON {\"data\":{\"status\":true}}（非 ApiResult 信封）**。"
							+ "副作用：count 查询 + 入队/同步 CSV 导出（datapass_block：admin/staff → 导出脱敏；supplier 会话查表识别）；"
							+ "GET 不触发 @ShopLog。"
							+ "@Activated(point.member.list.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "point.member.list.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 JSON {\"data\":{\"status\":true}}**（入队或同步导出受理）。"
								+ "业务失败：data.status_code=422「导出有误,暂无数据导出」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointMemberExportSuccessDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													PointMemberExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出受理（裸 JSON）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【point.member.list.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：page/pageSize/user_id/date_begin/date_end "
								+ "非数字 → 标准 ApiResult {code:400,msg:\"参数类型错误: {参数名}\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；同步导出/入队异常未捕获也走此形态。",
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
			description = "页码（声明但导出编排不消费；框架 int 绑定缺省 1）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（声明但导出编排不消费，全量分批；缺省 20）",
			schema = @Schema(type = "integer", defaultValue = "20"), example = "20")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
			description = "会员用户 ID（缺省 0；>0 且无维度过滤时单会员）",
			schema = @Schema(type = "integer", defaultValue = "0"), example = "0")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "mobile", required = false,
			description = "会员手机号（精确 → user_id 集合交集）", schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "username", required = false,
			description = "会员用户名（精确 → 集合交集）", schema = @Schema(type = "string"), example = "user1")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "name", required = false,
			description = "会员姓名（模糊 contains → 集合交集）", schema = @Schema(type = "string"), example = "张")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "date_begin", required = false,
			description = "创建时间起（Unix 秒；≠0 → created ≥ 值；**与 date_end 独立生效**）",
			schema = @Schema(type = "integer"), example = "1698768000")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "date_end", required = false,
			description = "创建时间止（Unix 秒；≠0 → created ≤ 值；可独立于 date_begin 生效）",
			schema = @Schema(type = "integer"), example = "1701360000")
	@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "should_queue", required = false,
			description = "是否入队（**缺省 true → ASYNC Redis slow**；显式空白/false/0/其他 → 当前线程同步 CSV；true/1/yes 忽略大小写为真）",
			schema = @Schema(type = "string", defaultValue = "true"), example = "true")
	@Activated(routeAlias = "point.member.list.export")
	@GetMapping(value = "/point/member/export", name = "导出用户积分列表")
	public ResponseEntity<Map<String, Object>> exportData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", defaultValue = "20") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false, defaultValue = "0") long userIdParam,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "username", required = false) String username,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String name,
			@Parameter(hidden = true) @RequestParam(value = "date_begin", required = false) Long dateBegin,
			@Parameter(hidden = true) @RequestParam(value = "date_end", required = false) Long dateEnd) {
		long companyId = parseCompanyIdFromJwt(request);
		boolean shouldQueue = resolveShouldQueue(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> ud =
				(Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long operatorId = 0L;
		if (ud != null) {
			Object oid = ud.get("operator_id");
			if (oid != null) {
				try {
					operatorId = parseLongLoose(oid);
				} catch (NumberFormatException ignored) {
					operatorId = 0L;
				}
			}
		}
		String operatorType = "";
		if (ud != null && ud.get("operator_type") != null) {
			operatorType = String.valueOf(ud.get("operator_type"));
		}
		pointMemberLogExportOrchestratorService.export(
				companyId,
				operatorId,
				operatorType,
				page,
				pageSize,
				userIdParam,
				mobile,
				username,
				name,
				dateBegin,
				dateEnd,
				shouldQueue);
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	private static boolean resolveShouldQueue(HttpServletRequest request) {
		String[] values = request.getParameterMap().get("should_queue");
		if (values == null || values.length == 0) {
			return true;
		}
		String raw = values[0] != null ? values[0].trim() : "";
		if (raw.isEmpty()) {
			return false;
		}
		String lower = raw.toLowerCase(Locale.ROOT);
		return "true".equals(lower) || "1".equals(lower) || "yes".equals(lower);
	}

	@Operation(
			summary = "积分调整",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；**operator_type 须 admin**"
							+ "（否则 Forbidden「请使用超级管理员调整积分」→ **HTTP 200 嵌入 403**）。"
							+ "入参双通道：**JSON CT → merged=query+body（body 覆盖）**；否则仅 body。仅读 3 键（均必填）："
							+ "user_id（null/空白/非数字/≤0 → 422「会员ID必填」）、adjustment_type（trim 须 plus/reduce → 否则 422「调整类型必填」）、"
							+ "point（非整数/负数 → 422「积分必填」；>9999999 → 422「可调整积分最大为9999999」；会员校验后 ≤0 → 422「积分必填」）。"
							+ "会员 user_id/mobile 查无 → 422「未查询到相关会员信息」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（@Transactional，journal_type=手动调整）：本地分支 point_member 加/减积分"
							+ "（reduce 余额不足 → 422「积分不足」）+ INSERT point_member_log（描述含管理员名与剩余积分）+ 数云推送（开启时）；"
							+ "**达摩 CRM 集成分支**（dm 开启且开放平台未启用）第三方 changePoint（失败 → 422 透传/「达摩CRM积分变更失败」），不动本地余额；"
							+ "开放平台积分优先分支跳过本地余额闸门；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(point.adjustment) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "point.adjustment",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "积分调整请求体（user_id/adjustment_type/point 必填；JSON 时同名 query 等价被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointAdjustmentBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_id\":1,\"adjustment_type\":\"plus\",\"point\":100}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（会员ID必填 / 调整类型必填 / 积分必填 /"
								+ " 可调整积分最大为9999999 / 未查询到相关会员信息 / 积分不足 / 达摩CRM积分变更失败）；"
								+ "**403（请使用超级管理员调整积分）**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointAdjustmentSuccessEnvelopeDoc.class,
													PointAdjustmentBizFailEnvelopeDoc.class,
													PointAdjustmentForbiddenEnvelopeDoc.class,
													PointAdjustmentActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "调整成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-enough",
											summary = "扣减余额不足（嵌入 422）",
											value = "{\"data\":{\"message\":\"积分不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-admin",
											summary = "非 admin 会话（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"请使用超级管理员调整积分\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【point.adjustment】\","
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
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "**非 admin 会话「请使用超级管理员调整积分」不走本形态（HTTP 200 嵌入 403）**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "point.adjustment")
	@PostMapping(value = "/point/adjustment", name = "积分调整")
	public ResponseEntity<ApiResult<Map<String, Object>>> adjustment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = pointMemberManualAdjustmentService.adjust(request, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取积分总览页数据",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。**无 query/body 入参**。"
							+ "**成功为裸 JSON {data:{can_use,total,used}}（非 ApiResult 信封）**：全公司 point_member_log 聚合——"
							+ "total=Σincome、used=Σoutcome、can_use=total−used（恒 Long，COALESCE 0，无记录全 0，can_use 可为负）。"
							+ "副作用：**无**（只读聚合）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(member.pointcount.index) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.pointcount.index")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 JSON {data:{can_use,total,used}}**（非 ApiResult）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointMemberPointCountIndexSuccessDoc.class,
													PointMemberPointCountIndexActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "积分总览（裸 JSON）",
											value = "{\"data\":{\"can_use\":900,\"total\":1000,\"used\":100}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无积分流水（全 0）",
											value = "{\"data\":{\"can_use\":0,\"total\":0,\"used\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.pointcount.index】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 聚合异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.pointcount.index")
	@GetMapping(value = "/member/pointcount/index", name = "获取积分总览页数据")
	public ResponseEntity<Map<String, Object>> getPointCountIndex(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromJwt(request);
		Map<String, Object> inner = pointMemberPointCountReadService.getMemberPointTotal(companyId);
		Map<String, Object> envelope = new LinkedHashMap<>();
		envelope.put("data", inner);
		return ResponseEntity.ok(envelope);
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

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMapLikeResolver(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMapLikeResolver(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static long parseCompanyIdFromJwt(HttpServletRequest request) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return parseLongLoose(cid);
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

	private static long parseLongLoose(Object v) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(String.valueOf(v).trim());
	}
}
