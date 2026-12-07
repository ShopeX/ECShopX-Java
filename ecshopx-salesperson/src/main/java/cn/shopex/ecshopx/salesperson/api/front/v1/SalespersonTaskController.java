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

package cn.shopex.ecshopx.salesperson.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontRelationshipContinuityBodyDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontRelationshipContinuityParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontRelationshipContinuitySuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontSubtaskPostBodyDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontSubtaskPostSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontTaskShareBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontTaskShareParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontTaskShareSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.service.SalespersonRelationshipContinuityService;
import cn.shopex.ecshopx.salesperson.service.SalespersonSubtaskPostService;
import cn.shopex.ecshopx.salesperson.service.SalespersonTaskShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-导购任务", description = "H5/wxapp 导购分享任务、子任务提交与关系延续埋点")
@RestController("salespersonFrontV1SalespersonTask")
@RequestMapping("/api/v1/h5app")
public class SalespersonTaskController {

	private final SalespersonSubtaskPostService salespersonSubtaskPostService;
	private final SalespersonRelationshipContinuityService salespersonRelationshipContinuityService;
	private final SalespersonTaskShareService salespersonTaskShareService;

	public SalespersonTaskController(
			SalespersonSubtaskPostService salespersonSubtaskPostService,
			SalespersonRelationshipContinuityService salespersonRelationshipContinuityService,
			SalespersonTaskShareService salespersonTaskShareService) {
		this.salespersonSubtaskPostService = salespersonSubtaskPostService;
		this.salespersonRelationshipContinuityService = salespersonRelationshipContinuityService;
		this.salespersonTaskShareService = salespersonTaskShareService;
	}

	@Operation(
			summary = "完成导购分享任务",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）；company 请求属性缺失/非正 → 真实 401（固定英文文案）。"
							+ "**入参只走 query**（无 @FlexibleBody，不解析 body）。"
							+ "**salesperson_id 必填**：缺失/空白 → 嵌入 400「导购id必填」；"
							+ "取前导数字后 ≤0 → **status=false**（不报错）。"
							+ "claims 无有效 user_id → 嵌入 400「导购更新用户信息错误」。"
							+ "**type 缺省 index、id 缺省 \"0\"**，二者仅写入分享日志 remark，不参与任务匹配。"
							+ "username 取 claims.nickname / username 首个非空白，都无 → 「微信用户」。"
							+ "**status=false 的三种情形（均不报错）**：导购 ID ≤0、导购无 store_type=distributor 关联行、"
							+ "该店铺当前无进行中的分享任务（task type=1）。"
							+ "**data 恒 1 键 status（布尔）**。"
							+ "**副作用（@Transactional rollbackFor=Exception）**：upsert salesperson_task_record + "
							+ "INSERT salesperson_task_record_logs（remark={user_id,type,id} JSON）；"
							+ "**afterCommit 异步派发任务进度通知 Job**；写库异常 → 嵌入 422「任务记录保存失败」并回滚。",
			operationId = "h5app.wxapp.salesperson.task.share",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "salesperson_id", required = true,
						description = "导购员 ID（**必填**；缺失/空白 → 嵌入 400「导购id必填」；取前导数字后 ≤0 → status=false）",
						example = "301", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "type", required = false,
						description = "分享场景类型（**缺省 index**；仅写入日志 remark，不参与任务匹配）",
						example = "index", schema = @Schema(type = "string", defaultValue = "index")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "id", required = false,
						description = "分享对象 ID（**缺省 \"0\"**；仅写入日志 remark）",
						example = "0", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status}（无进行中任务等情形为 false）。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "400（导购id必填 / 导购更新用户信息错误）、422（任务记录保存失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontTaskShareSuccessEnvelopeDoc.class,
									SalespersonFrontTaskShareParamFailEnvelopeDoc.class,
									SalespersonFrontTaskShareBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-no-task",
											summary = "无进行中分享任务 / 无店铺关联 / 导购 ID ≤0",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-salesperson-id",
											summary = "salesperson_id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"导购id必填\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "任务记录写库失败（嵌入 422，事务回滚）",
											value = "{\"data\":{\"message\":\"任务记录保存失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontAuth
	@PostMapping(value = "/wxapp/salesperson/task/share", name = "完成导购分享任务")
	public ResponseEntity<ApiResult<Map<String, Object>>> share(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "salesperson_id", required = false) String salespersonIdRaw,
			@RequestParam(value = "type", required = false) String type,
			@RequestParam(value = "id", required = false) String id) {
		if (salespersonIdRaw == null || !StringUtils.hasText(salespersonIdRaw.trim())) {
			throw new BadRequestException("导购id必填");
		}
		long spId = LeadingNumberParser.parseAsLong(salespersonIdRaw.trim());
		long userId = SalespersonController.parseMemberUserIdFromRequest(request);
		String typeEff = StringUtils.hasText(type) ? type.trim() : "index";
		String idEff = StringUtils.hasText(id) ? id.trim() : "0";
		Object claimsRaw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = (Map<String, Object>) claimsRaw;
		String username = firstNonBlankText(claims.get("nickname"), claims.get("username"));
		if (!StringUtils.hasText(username)) {
			username = "微信用户";
		}
		long companyId = parseCompanyIdFromRequest(request);
		boolean ok = salespersonTaskShareService.share(companyId, userId, username, spId, typeEff, idEff);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", ok)));
	}

	@Operation(
			summary = "提交子任务参数",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。"
							+ "**双通道无条件合并**：先 toObjectMap(request) 再 putAll(body)，**body 覆盖同名 query**。"
							+ "**读取 subtask_id / distributor_id / shop_code / employee_number / item_id 五键**；"
							+ "数值键宽松解析（null/空白/\"undefined\"/\"null\"/非数字 → 0）。"
							+ "**校验失败不报错**：subtask_id≤0、employee_number 空白、或 distributor_id 与 shop_code 都无效 → "
							+ "返回 **status=true + input 回显 + error「参数不正确」**；"
							+ "按 distributor_id 反查 shop_code 后仍为空 → **error「门店信息获取失败」**。"
							+ "**data.status 恒 true**，失败信息只在 data.error。"
							+ "**unionid 取 claims 优先、入参 unionid/union_id 兜底**，随 Job 派发。"
							+ "**副作用**：校验通过才派发导购任务 Job；失败分支只记日志，不派发、不写库。",
			operationId = "h5app.wxapp.salesperson.subtask.post",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "子任务入参（5 个可读键；JSON / form / multipart 均可，**body 覆盖同名 query**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonFrontSubtaskPostBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-with-shop-code",
														value = "{\"subtask_id\":701,\"shop_code\":\"SH001\","
																+ "\"employee_number\":\"S001\",\"item_id\":1001}"),
												@ExampleObject(
														name = "body-with-distributor",
														summary = "用 distributor_id 反查 shop_code",
														value = "{\"subtask_id\":701,\"distributor_id\":12,"
																+ "\"employee_number\":\"S001\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "subtask_id", required = false,
						description = "子任务 ID 的等价 query 通道（**body 同名键优先**）",
						example = "701", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "店铺 ID 的等价 query 通道（body 优先）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "shop_code", required = false,
						description = "门店编码的等价 query 通道（body 优先）",
						example = "SH001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "employee_number", required = false,
						description = "员工工号的等价 query 通道（body 优先）",
						example = "S001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "item_id", required = false,
						description = "商品 SKU ID 的等价 query 通道（body 优先）",
						example = "1001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "unionid", required = false,
						description = "微信 unionid 兜底来源（**claims.unionid/union_id 优先**；也接受 union_id 别名）",
						example = "uABC1234567890", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。标准 ApiResult：**data.status 恒 true**；"
								+ "校验失败时另加 input（入参回显）与 error（参数不正确 / 门店信息获取失败）。"
								+ "**本端点无参数失败信封**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SalespersonFrontSubtaskPostSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-param-error",
											summary = "参数不正确：status 仍为 true，错误在 data.error",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,"
													+ "\"input\":{\"subtask_id\":\"0\",\"employee_number\":\"S001\"},"
													+ "\"error\":\"参数不正确\"}}"),
									@ExampleObject(
											name = "success-shop-missing",
											summary = "门店信息获取失败",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,"
													+ "\"input\":{\"subtask_id\":\"701\",\"distributor_id\":\"12\","
													+ "\"employee_number\":\"S001\"},\"error\":\"门店信息获取失败\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析全失败直写，或 company 请求属性缺失/非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；派发失败等未捕获异常走此形态。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@PostMapping(value = "/wxapp/salesperson/subtask/post", name = "提交子任务参数")
	public ResponseEntity<ApiResult<Map<String, Object>>> postSubtask(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		LinkedHashMap<String, Object> input = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			input.putAll(body);
		}
		Map<String, Object> data =
				salespersonSubtaskPostService.postSubtask(companyId, input, resolveUnionIdForJob(request, input));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "关系延续埋点",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。"
							+ "**双通道无条件合并**：先 toObjectMap(request)（query/form）再 putAll(body)，"
							+ "**body 覆盖同名 query**（不按 Content-Type 分叉）。"
							+ "**event_type / event_id / user_type / user_id 四键必填**："
							+ "任一为 null、空串或字面 \"0\" → 嵌入 **400**「参数不正确」；"
							+ "**判定不 trim，纯空白串视为有效**。"
							+ "**其余入参键原样透传进 Job payload**（服务端只追加 company_id）。"
							+ "**data 恒 1 键 status=true**，**仅表示 Job 已派发，不代表业务处理结果**。"
							+ "**副作用**：派发关系延续 Job —— **local profile 同步执行，其余走 Redis 异步 slow 队列**；"
							+ "本请求内不写业务库。",
			operationId = "h5app.wxapp.salesperson.relationshipcontinuity",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "埋点入参（4 个必填键 + 任意透传键；JSON / form / multipart 均可，**body 覆盖同名 query**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(
													implementation = SalespersonFrontRelationshipContinuityBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-minimal",
														value = "{\"event_type\":\"view\",\"event_id\":\"12\","
																+ "\"user_type\":\"member\",\"user_id\":\"102\"}"),
												@ExampleObject(
														name = "body-with-extra",
														summary = "附带透传键（原样进入 Job payload）",
														value = "{\"event_type\":\"share\",\"event_id\":\"12\","
																+ "\"user_type\":\"member\",\"user_id\":\"102\","
																+ "\"salesperson_id\":\"301\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "event_type", required = false,
						description = "事件类型的等价 query 通道（**body 同名键优先**）",
						example = "view", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "event_id", required = false,
						description = "事件 ID 的等价 query 通道（body 优先）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_type", required = false,
						description = "用户类型的等价 query 通道（body 优先）",
						example = "member", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "用户 ID 的等价 query 通道（body 优先）",
						example = "102", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析；本方法不读取其业务值）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数）；**注意服务端会用解析结果覆盖 payload 的 company_id**",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status:true}（仅表示已派发）。"
								+ "失败同 200：{data:{message,status_code:400}}（参数不正确）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontRelationshipContinuitySuccessEnvelopeDoc.class,
									SalespersonFrontRelationshipContinuityParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-params",
											summary = "四个必填键任一缺失/为 \"0\"（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数不正确\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析全失败直写，或 company 请求属性缺失/非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；派发失败等未捕获异常走此形态。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@PostMapping(value = "/wxapp/salesperson/relationshipcontinuity", name = "关系延续埋点")
	public ResponseEntity<ApiResult<Map<String, Object>>> relationshipContinuity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		LinkedHashMap<String, Object> input = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			input.putAll(body);
		}
		Map<String, Object> data = salespersonRelationshipContinuityService.relationshipContinuity(companyId, input);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}

	@SuppressWarnings("unchecked")
	private static String resolveUnionIdForJob(HttpServletRequest request, Map<String, Object> input) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> rawMap) {
			Map<String, Object> claims = (Map<String, Object>) rawMap;
			String u = firstNonBlankText(claims.get("unionid"), claims.get("union_id"));
			if (StringUtils.hasText(u)) {
				return u.trim();
			}
		}
		String u2 = firstNonBlankText(input.get("unionid"), input.get("union_id"));
		return StringUtils.hasText(u2) ? u2.trim() : null;
	}

	private static String firstNonBlankText(Object a, Object b) {
		if (a != null) {
			String s = a.toString().trim();
			if (StringUtils.hasText(s)) {
				return s;
			}
		}
		if (b != null) {
			String s = b.toString().trim();
			if (StringUtils.hasText(s)) {
				return s;
			}
		}
		return null;
	}
}
