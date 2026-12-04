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

package cn.shopex.ecshopx.workwechat.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateSaveBodyDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateCloseSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateCloseBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateCloseActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateOpenSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatMsgTemplateOpenActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.workwechat.service.WorkWechatMessageTemplateService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-企业微信通知模板", description = "企业微信通知模板管理（workwechat messagetemplate）")
@RestController("workWechatAdminV1MessageTemplate")
@RequestMapping("/api/v1/workwechat/messagetemplate")
public class WorkWechatMessageTemplateController {

	private final WorkWechatMessageTemplateService workWechatMessageTemplateService;

	public WorkWechatMessageTemplateController(WorkWechatMessageTemplateService workWechatMessageTemplateService) {
		this.workWechatMessageTemplateService = workWechatMessageTemplateService;
	}

	@Activated(routeAlias = "workwechat.message.template.list")
	@GetMapping(name = "通知模板列表")
	public ApiResult<Map<String, Object>> getTemplateList(HttpServletRequest request) {
		long companyId = readCompanyId(request);
		Map<String, Object> data = workWechatMessageTemplateService.listTemplatesGroupedByTemplateId(companyId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "通知模板获取",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map/company_id 缺"
					+ "失/非数字 → **UnauthorizedException「未登录」→ 真实 401**；类级 DINGO/DINGO_422/unauthorized=true）。"
					+ "路径 templateId：company_id+template_id 查行（**无行 → data=[] 不报错**；类型枚举 waitingDeliveryNotice/sa"
					+ "lespersonTaskNotice/completeTaskNotice 由保存端约束，本端任意值均查询）。"
					+ "命中 → data 恒 9 键：id/company_id/**template_id 与 templateId 同值重复键（Doctrine 风格兼容，代码原样）**/disa"
					+ "bled/emphasis_first_item/title/description/content（DB json_array 列空白・null → null；字符串 JSON 解码为对象/数组，"
					+ "非法 → 422「通知模板内容数据异常」）。只读，无写副作用；GET 不触发类级 @ShopLog。"
					+ "@Activated(workwechat.message.template.get) 失败 → HTTP 200 + data.status_code=500 + data"
					+ ".code（400500/400002/42014）。",
			operationId = "workwechat.message.template.get",
			parameters = {
				@Parameter(name = "templateId", in = ParameterIn.PATH, required = true,
						description = "模板类型 key（无行 → data=[]；保存端枚举 waitingDeliveryNotice/salespersonTaskNotice/completeTaskNotice）",
						example = "waitingDeliveryNotice", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=9 键行或 []（无行）。失败：data.status_code=422（通知模板内容数据异常）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatMsgTemplateGetSuccessEnvelopeDoc.class,
													WorkWechatMsgTemplateGetBizFailEnvelopeDoc.class,
													WorkWechatMsgTemplateGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（9 键；template_id/templateId 重复键；content 解码数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"template_id\":\""
													+ "waitingDeliveryNotice\",\"templateId\":\"waitingDeliveryNotice\",\"disabled\":false,\"em"
													+ "phasis_first_item\":false,\"title\":\"待发货通知\",\"description\":\"您有新的待发货订单\",\"content\":"
													+ "[{\"keyname\":\"订单编号\",\"value\":\"202612040001\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无行（data=[] 不报错）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-content",
											summary = "content 非法 JSON（嵌入 422）",
											value = "{\"data\":{\"message\":\"通知模板内容数据异常\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【workwechat.message.template.get】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 缺失/company_id 缺失・非数字（UnauthorizedException「未登录」，文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.message.template.get")
	@GetMapping(value = "/{templateId}", name = "通知模板获取")
	public ApiResult<Object> getTemplate(@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("templateId") String templateId) {
		long companyId = readCompanyId(request);
		Object data = workWechatMessageTemplateService.getTemplateForApi(companyId, templateId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "通知模板保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map/company_id 缺"
					+ "失/非数字 → 真实 401「未登录」包装；类级 DINGO/DINGO_422/unauthorized=true）。路径 templateId 枚举：waitingDeliv"
					+ "eryNotice/salespersonTaskNotice/completeTaskNotice（外 → 422「没有该通知模版类型」）。"
					+ "**@FlexibleBody(required=false) Map，5 键白名单（containsKey 保留否则 null）**。**双分支**：title 非 null → 全"
					+ "量保存（title/description 须 String trim 4-12 字符，各有专属 422 文案；disabled/emphasis_first_item 必填非 null，**字符"
					+ "串 true 才 true**；content 非 null 须合法 JSON 串/Map/List 否则 422「通知模板内容格式错误」，null 不写 content 列）→ upsert 行；"
					+ "title null/缺席 → **部分更新仅 disabled 生效**（无行/0 行 → 422「未查询到更新数据」）。"
					+ "成功 data 多态：全量 → 9 键行（template_id/templateId 重复键，content 解码）；部分 → **请求 5 键原值回显（可含 null，非 DB 行）**。"
					+ "副作用：INSERT/UPDATE work_wechat_message_template（事务）。PUT 触发类级 @ShopLog。"
					+ "@Activated(workwechat.message.template.save) 失败 → HTTP 200 + data.status_code=500 + da"
					+ "ta.code（400500/400002/42014）。",
			operationId = "workwechat.message.template.save",
			parameters = {
				@Parameter(name = "templateId", in = ParameterIn.PATH, required = true,
						description = "模板类型 key（枚举 waitingDeliveryNotice/salespersonTaskNotice/completeTaskNotice）",
						example = "waitingDeliveryNotice", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "5 键白名单；title 非 null 走全量保存，否则部分更新仅 disabled 生效",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WorkWechatMsgTemplateSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "template-save-body",
															summary = "全量保存待发货通知模板",
															value =
													"{\"title\":\"待发货通知\",\"description\":\"您有新的待发货订单\",\"disabled\":\"false\",\"emphasis_fir"
													+ "st_item\":\"false\",\"content\":[{\"keyname\":\"订单编号\",\"value\":\"202612040001\"}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=全量 9 键行 或 部分更新 5 键回显（可含 null）。失败：data.status_code=422（类型/长度/必填/格式/无行系文案）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatMsgTemplateSaveSuccessEnvelopeDoc.class,
													WorkWechatMsgTemplateSaveBizFailEnvelopeDoc.class,
													WorkWechatMsgTemplateSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-full",
											summary = "全量保存（upsert 后 9 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"template_id\":\""
													+ "waitingDeliveryNotice\",\"templateId\":\"waitingDeliveryNotice\",\"disabled\":false,\"em"
													+ "phasis_first_item\":false,\"title\":\"待发货通知\",\"description\":\"您有新的待发货订单\",\"content\":"
													+ "[{\"keyname\":\"订单编号\",\"value\":\"202612040001\"}]}}"),
									@ExampleObject(
											name = "success-partial",
											summary = "部分更新（请求 5 键回显，null 原样）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"title\":null,\"description\":null,\"conten"
													+ "t\":null,\"emphasis_first_item\":null,\"disabled\":\"true\"}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "类型枚举外（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有该通知模版类型\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-title-len",
											summary = "标题长度外（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业微信通知模板标题长度在4-12个字符\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【workwechat.message.template.save】\",\"status_code\":500"
													+ ",\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 缺失/company_id 缺失・非数字（UnauthorizedException「未登录」，文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.message.template.save")
	@PutMapping(value = "/{templateId}", name = "通知模板保存")
	public ApiResult<Map<String, Object>> saveTemplate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("templateId") String templateId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		Map<String, Object> source = body == null ? Collections.emptyMap() : body;
		LinkedHashMap<String, Object> params = new LinkedHashMap<>();
		params.put("title", source.containsKey("title") ? source.get("title") : null);
		params.put("description", source.containsKey("description") ? source.get("description") : null);
		params.put("content", source.containsKey("content") ? source.get("content") : null);
		params.put("emphasis_first_item", source.containsKey("emphasis_first_item") ? source.get("emphasis_first_item") : null);
		params.put("disabled", source.containsKey("disabled") ? source.get("disabled") : null);
		Map<String, Object> result = workWechatMessageTemplateService.saveTemplate(companyId, templateId, params);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "通知模板开启",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map/company_id 缺"
					+ "失/非数字 → 真实 401「未登录」包装；类级 DINGO/DINGO_422/unauthorized=true）。无 body/query 入参。"
					+ "路径 templateId 枚举：waitingDeliveryNotice/salespersonTaskNotice/completeTaskNotice（外 → 42"
					+ "2「没有该通知模版类型」）。内部走保存端点部分更新分支（params 仅 disabled=false 字符串）：**须已有行**（无行/更新 0 行 → 422「未查询到更新数据」，须先全量保存"
					+ "过该模板）。副作用：UPDATE work_wechat_message_template.disabled=false（事务）。"
					+ "成功 data={disabled:\"false\"}（**参数回显非 DB 行**，恒 1 键）。PUT 触发类级 @ShopLog。"
					+ "@Activated(workwechat.message.template.open) 失败 → HTTP 200 + data.status_code=500 + "
					+ "data.code（400500/400002/42014）。",
			operationId = "workwechat.message.template.open",
			parameters = {
				@Parameter(name = "templateId", in = ParameterIn.PATH, required = true,
						description = "模板类型 key（枚举 waitingDeliveryNotice/salespersonTaskNotice/completeTaskNotice；须已有行）",
						example = "waitingDeliveryNotice", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={disabled:false 字符串}（参数回显）。失败：data.status_code=422（没有该通知模版类型 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatMsgTemplateOpenSuccessEnvelopeDoc.class,
													WorkWechatMsgTemplateCloseBizFailEnvelopeDoc.class,
													WorkWechatMsgTemplateOpenActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "开启成功（disabled 字符串 false 回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"disabled\":\"false\"}}"),
									@ExampleObject(
											name = "fail-no-row",
											summary = "未查询到更新数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "类型枚举外（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有该通知模版类型\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【workwechat.message.template.open】\",\"status_code\":500"
													+ ",\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 缺失/company_id 缺失・非数字（UnauthorizedException「未登录」，文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.message.template.open")
	@PutMapping(value = "/open/{templateId}", name = "通知模板开启")
	public ApiResult<Map<String, Object>> openTemplate(@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("templateId") String templateId) {
		long companyId = readCompanyId(request);
		Map<String, Object> params = new HashMap<>();
		params.put("disabled", "false");
		Map<String, Object> result = workWechatMessageTemplateService.saveTemplate(companyId, templateId, params);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "通知模板关闭",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map/company_id 缺"
					+ "失/非数字 → 真实 401「未登录」包装；类级 DINGO/DINGO_422/unauthorized=true）。无 body/query 入参。"
					+ "路径 templateId 枚举：waitingDeliveryNotice/salespersonTaskNotice/completeTaskNotice（外 → 42"
					+ "2「没有该通知模版类型」）。内部走保存端点部分更新分支（params 仅 disabled=true 字符串）：**须已有行**（无行/更新 0 行 → 422「未查询到更新数据」，须先全量保存"
					+ "过该模板）。副作用：UPDATE work_wechat_message_template.disabled=true（事务）。"
					+ "成功 data={disabled:\"true\"}（**参数回显非 DB 行**，恒 1 键）。PUT 触发类级 @ShopLog。"
					+ "@Activated(workwechat.message.template.close) 失败 → HTTP 200 + data.status_code=500 +"
					+ " data.code（400500/400002/42014）。",
			operationId = "workwechat.message.template.close",
			parameters = {
				@Parameter(name = "templateId", in = ParameterIn.PATH, required = true,
						description = "模板类型 key（枚举 waitingDeliveryNotice/salespersonTaskNotice/completeTaskNotice；须已有行）",
						example = "waitingDeliveryNotice", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={disabled:true 字符串}（参数回显）。失败：data.status_code=422（没有该通知模版类型 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatMsgTemplateCloseSuccessEnvelopeDoc.class,
													WorkWechatMsgTemplateCloseBizFailEnvelopeDoc.class,
													WorkWechatMsgTemplateCloseActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "关闭成功（disabled 字符串回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"disabled\":\"true\"}}"),
									@ExampleObject(
											name = "fail-no-row",
											summary = "未查询到更新数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "类型枚举外（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有该通知模版类型\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【workwechat.message.template.close】\",\"status_code\":50"
													+ "0,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 缺失/company_id 缺失・非数字（UnauthorizedException「未登录」，文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.message.template.close")
	@PutMapping(value = "/close/{templateId}", name = "通知模板关闭")
	public ApiResult<Map<String, Object>> closeTemplate(@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("templateId") String templateId) {
		long companyId = readCompanyId(request);
		Map<String, Object> params = new HashMap<>();
		params.put("disabled", "true");
		Map<String, Object> result = workWechatMessageTemplateService.saveTemplate(companyId, templateId, params);
		return ApiResult.ok(result);
	}

	private static long readCompanyId(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("未登录");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
