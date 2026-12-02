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

package cn.shopex.ecshopx.members.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersBatchOperatingActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersBatchOperatingBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersBatchOperatingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.service.admin.AdminMemberBatchOperatingService;
import cn.shopex.ecshopx.members.service.export.AdminMemberExportDispatchService;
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
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-会员导出与批量", description = "会员导出与批量操作（members export & batch operating）")
@RestController("membersAdminV1ExportData")
@RequestMapping("/api/v1/member")
public class ExportDataController {

	private final AdminMemberBatchOperatingService adminMemberBatchOperatingService;
	private final AdminMemberExportDispatchService adminMemberExportDispatchService;

	public ExportDataController(
			AdminMemberBatchOperatingService adminMemberBatchOperatingService,
			AdminMemberExportDispatchService adminMemberExportDispatchService) {
		this.adminMemberBatchOperatingService = adminMemberBatchOperatingService;
		this.adminMemberExportDispatchService = adminMemberExportDispatchService;
	}

	@Operation(
			summary = "导出会员",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（属性非 Map / company_id 缺失 → UnauthorizedException「未登录」；"
							+ "company_id 非数字 → UnauthorizedException「操作员账号有误」；方法级 unauthorized=true → 真实 401 包装信封 "
							+ "{data:{message,code:401001,status_code:401}}；过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "**入参仅 query/form**（FlexibleHttpServletParameterMap，不读 JSON body）：distributor_id 缺省 0（柔性 long）；"
							+ "过滤键复用批量操作 buildFilter（mobile/username 加密等值、remarks 模糊、name 等值、inviter_id/user_card_code、"
							+ "创建/生日范围、have_consume、point 系多别名、grade_id/vip_grade（notvip 排除）、shop_id/distributor_id/tag_id/user_id 柔性列表）；"
							+ "x-datapass-block 阻断标记（attr 或 query；0/false → 不阻断）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（异步导出已入队）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）。副作用：异步导出任务入队（slow 队列）；@DataPass 阻断标记传入任务上下文。"
							+ "@Activated(member.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult code=200、msg=success，data 恒 1 键 status=true；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersExportSuccessEnvelopeDoc.class,
													MembersExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务已受理（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map/company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/队列异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "会员 ID 列表过滤（柔性：标量/逗号串/数组）", schema = @Schema(type = "string"), example = "1,2")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "手机号过滤（加密等值匹配）", schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "remarks", required = false,
			description = "备注过滤（模糊匹配）", schema = @Schema(type = "string"), example = "VIP")
	@Parameter(in = ParameterIn.QUERY, name = "inviter_id", required = false,
			description = "邀请人 ID 过滤（long）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "user_card_code", required = false,
			description = "用户卡号过滤（等值）", schema = @Schema(type = "string"))
	@Parameter(in = ParameterIn.QUERY, name = "username", required = false,
			description = "用户名过滤（加密等值匹配）", schema = @Schema(type = "string"), example = "张三")
	@Parameter(in = ParameterIn.QUERY, name = "name", required = false,
			description = "昵称过滤（等值）", schema = @Schema(type = "string"), example = "张三")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "创建时间起（日期表达式；与 time_start_end 成对）", schema = @Schema(type = "string"), example = "2026-01-01")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "创建时间止（日期表达式）", schema = @Schema(type = "string"), example = "2026-12-31")
	@Parameter(in = ParameterIn.QUERY, name = "birthday_start", required = false,
			description = "生日起（日期表达式 → ISO 日期）", schema = @Schema(type = "string"), example = "1990-01-01")
	@Parameter(in = ParameterIn.QUERY, name = "birthday_end", required = false,
			description = "生日止（日期表达式 → ISO 日期）", schema = @Schema(type = "string"), example = "1990-12-31")
	@Parameter(in = ParameterIn.QUERY, name = "have_consume", required = false,
			description = "是否有消费过滤（true/false）", schema = @Schema(type = "string"), example = "true")
	@Parameter(in = ParameterIn.QUERY, name = "point", required = false,
			description = "积分等值过滤（别名 point_eq/pointEq）", schema = @Schema(type = "string"), example = "100")
	@Parameter(in = ParameterIn.QUERY, name = "point_gte", required = false,
			description = "积分下限过滤（别名 point|gte/pointGte/point_start）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "point_lte", required = false,
			description = "积分上限过滤（别名 point|lte/pointLte/point_end）", schema = @Schema(type = "string"), example = "1000")
	@Parameter(in = ParameterIn.QUERY, name = "grade_id", required = false,
			description = "会员卡等级过滤（纯数字 → 等级等值且排除付费 VIP；非数字 → 付费等级表达式）", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "vip_grade", required = false,
			description = "付费会员等级表达式（覆盖 grade_id；notvip → 排除付费 VIP）", schema = @Schema(type = "string"), example = "notvip")
	@Parameter(in = ParameterIn.QUERY, name = "shop_id", required = false,
			description = "门店 ID 列表（柔性解析，0/非法忽略）", schema = @Schema(type = "string"), example = "1,2")
	@Parameter(in = ParameterIn.QUERY, name = "tag_id", required = false,
			description = "标签 ID 过滤（柔性 ID 列表）", schema = @Schema(type = "string"), example = "1,2")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "datapass 阻断标记（0/false → 不阻断；其余 truthy → 阻断，导出脱敏）", schema = @Schema(type = "string"), example = "0")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@DataPass
	@Activated(routeAlias = "member.export")
	@GetMapping(value = "/export", name = "导出会员", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> exportMemberData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "分销商/门店 ID（缺省 0；柔性 long 解析，非法 → 0）", example = "0",
					schema = @Schema(type = "string", defaultValue = "0"))
					@RequestParam(name = "distributor_id", defaultValue = "0") String distributorIdRaw) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		long distributorId = 0L;
		if (distributorIdRaw != null) {
			String t = distributorIdRaw.trim();
			if (!t.isEmpty()) {
				try {
					distributorId = Long.parseLong(t);
				} catch (NumberFormatException ignored) {
					distributorId = 0L;
				}
			}
		}
		merged.put("distributor_id", distributorId);

		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwtMap = (Map<?, ?>) attr;
		Object companyIdObj = jwtMap.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("操作员账号有误");
		}

		Map<String, Object> body = adminMemberExportDispatchService.exportMemberData(request, merged, jwtMap);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(ApiResult.ok(body));
	}

	/**
	 * Admin batch member operations ({@code POST /batchOperating}).
	 * <p>
	 * Delegates to {@link AdminMemberBatchOperatingService#batchProcessMemberData}. When the matching member count is
	 * at most 100, work runs inline on the current request (synchronous {@code executeChunk} with {@code page=1} and
	 * {@code pageSize=100} inside the service); the {@code BatchActionMembers} chunk job is not enqueued on that path.
	 * When the count exceeds 100, the service enqueues sharded chunks on the {@code slow} dispatch queue instead.
	 * Action-specific behavior (for example SMS group-send when {@code action_type} is {@code send_sms}) is implemented
	 * inside the service layer.
	 */
	@Operation(
			summary = "批量操作会员",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（属性非 Map / company_id 缺失 → UnauthorizedException「未登录」；"
							+ "company_id 非数字 → UnauthorizedException「操作员账号有误」；方法级 unauthorized=true → 真实 401 包装信封 "
							+ "{data:{message,code:401001,status_code:401}}；过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）。"
							+ "**选择**：user_id 缺失/空白/空 → 数据过滤模式（mobile/username 加密等值、remarks 模糊、name 等值、inviter_id/user_card_code、"
							+ "创建/生日范围、have_consume、point 系多别名、grade_id/vip_grade（notvip 排除）、shop_id/distributor_id/tag_id 柔性列表）；"
							+ "提供 user_id（标量/数组）→ ID 列表（非整数 → 422「会员ID必须为整数」）。过滤无内容 → 422「没有内容可被操作」。"
							+ "**action_type**：rel_tag（tag_ids）/ give_coupon（couponsids + 可选 tag_ids 交集，库存校验）/ send_sms（sms_content）/ "
							+ "vip_delay（vip_grade_form{vip_grade_id,add_day>0}；filter=expired 走过期延期）/ set_grade（grade_form{grade_id,remarks}）。"
							+ "**≤100 同步执行，>100 分片入队**。**成功为标准 ApiResult {code:200,msg:success,data:{status:true,msg}}**，"
							+ "msg 三态：已经处理成功 / 由于数据较多，已经加入队列处理 / 根据标签未找到符合条件的会员。"
							+ "副作用：同步逐会员动作或异步分片队列；@ShopLog 写日志。"
							+ "@Activated(member.batch.operating) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.batch.operating",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "批量操作会员入参（@FlexibleBody；user_id 选择或数据过滤；action_type 决定动作参数）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersBatchOperatingBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "by-ids",
														summary = "按 ID 列表关联标签",
														value = "{\"user_id\":[1,2,3],\"action_type\":\"rel_tag\",\"tag_ids\":[1,2]}"),
												@ExampleObject(
														name = "by-filter",
														summary = "数据过滤模式设置等级",
														value = "{\"action_type\":\"set_grade\",\"grade_form\":\"{\\\"grade_id\\\":2,\\\"remarks\\\":\\\"升级\\\"}\","
																+ "\"grade_id\":\"1\",\"have_consume\":\"true\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 status=true + msg（三态文案）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（会员ID必填 / 会员ID必须为整数 / 没有内容可被操作 /"
								+ " vip_grade_form 格式错误 / 请填写正确的延期天数 / 无效的付费会员等级 / grade_form 格式错误 / 动作执行异常文案）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersBatchOperatingSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersBatchOperatingActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-sync",
											summary = "同步处理成功（≤100）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"msg\":\"已经处理成功\"}}"),
									@ExampleObject(
											name = "success-async",
											summary = "数据较多入队（>100）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"msg\":\"由于数据较多，已经加入队列处理\"}}"),
									@ExampleObject(
											name = "success-no-tag-member",
											summary = "give_coupon 标签交集空",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"msg\":\"根据标签未找到符合条件的会员\"}}"),
									@ExampleObject(
											name = "fail-selection",
											summary = "会员 ID 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员ID必须为整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.batch.operating】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map/company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/队列异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.batch.operating")
	@PostMapping(value = "/batchOperating", name = "批量操作会员", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> batchProcessMemberData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwtMap = (Map<?, ?>) attr;
		Object companyIdObj = jwtMap.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("操作员账号有误");
		}
		return ResponseEntity.ok(
				ApiResult.ok(adminMemberBatchOperatingService.batchProcessMemberData(companyId, jwtMap, merged)));
	}
}
