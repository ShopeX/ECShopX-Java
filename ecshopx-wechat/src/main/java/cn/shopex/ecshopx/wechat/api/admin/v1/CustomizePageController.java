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

package cn.shopex.ecshopx.wechat.api.admin.v1;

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
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageCreateBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageSalespersonSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageSalespersonBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageUpdateBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageBindCategoryBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageBindCategorySuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageBindCategoryBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageCopySuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageCopyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageCreateRowDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatCustomizePageCreateDupDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.wechat.WechatCustomizePageCategoryBindFacade;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.wechat.service.CustomizePageService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
@Tag(name = "管理端-小程序自定义页面", description = "微信小程序自定义页面管理（wxa customizepage）")
@RestController("wechatAdminV1CustomizePage")
@RequestMapping("/api/v1/wxa")
public class CustomizePageController {

	private static final List<String> MERGE_KEYS = List.of(
			"template_name",
			"page_name",
			"page_description",
			"page_share_title",
			"page_share_desc",
			"page_share_imageUrl",
			"is_open",
			"page_type",
			"regionauth_id");

	private static final List<String> UPDATE_MERGE_KEYS = List.of(
			"template_name",
			"page_name",
			"page_description",
			"page_share_title",
			"page_share_desc",
			"page_share_imageUrl",
			"is_open",
			"regionauth_id");

	private final CustomizePageService customizePageService;
	private final WechatCustomizePageCategoryBindFacade customizePageCategoryBindFacade;
	private final LangueProperties langueProperties;

	public CustomizePageController(CustomizePageService customizePageService,
			WechatCustomizePageCategoryBindFacade customizePageCategoryBindFacade, LangueProperties langueProperties) {
		this.customizePageService = customizePageService;
		this.customizePageCategoryBindFacade = customizePageCategoryBindFacade;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "增加自定义页面",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**）。**无 @Activated**。**@FlexibleBody(required=fa"
					+ "lse) Map，白名单 9 键**（body containsKey 优先含 null，否则 query/表单参数；未知键忽略）：template_name/page_nam"
					+ "e/page_description trim 必填；page_type null/0/空/「0」→ normal，仅 normal/salesperson/category/"
					+ "my/task_share/enterprise_store_home；is_open 缺省 true（false/0/「false」「0」→ false）；page_shar"
					+ "e_* 非 null 才存；regionauth_id 非 null 须整数。**my+开启且同模板已有启用 → HTTP 200 成功信封内 data={status:fal"
					+ "se,message:已经有启用的模版,status_code:422}**（非异常路径）。副作用：INSERT weapp_customize_page。成功为标准 ApiR"
					+ "esult {code:200,msg:success,data}（11 键行）。类级 @ShopLog；produces=application/json。",
			operationId = "wxa.customizepage.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "白名单 9 键；body containsKey 优先，否则 query/表单参数",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatCustomizePageCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "新建 normal 活动页",
															value =
															"{\"template_name\":\"yykweishop\",\"page_name\":\"活动页\",\"page_description\":\"双十一活动页\","
															+ "\"page_type\":\"normal\",\"is_open\":1,\"page_share_title\":\"分享标题\",\"page_share_desc\""
															+ ":\"分享描述\",\"page_share_imageUrl\":\"https://example.com/share.png\",\"regionauth_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=11 键行；**my 重复启用 → data={status:false,"
						+ "message,status_code:422}（外层仍 200）**。参数失败：data.status_code=422（文案清单见 WechatCustomizePageC"
						+ "reateBizFailData）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatCustomizePageCreateSuccessEnvelopeDoc.class,
													WechatCustomizePageCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新建成功（11 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":31,\"template_name\":\"yykweishop\","
													+ "\"company_id\":1,\"regionauth_id\":0,\"page_name\":\"活动页\",\"page_description\":\"双十一活动页"
													+ "\",\"page_share_title\":\"分享标题\",\"page_share_desc\":\"分享描述\",\"page_share_imageUrl\":\""
													+ "https://example.com/share.png\",\"is_open\":1,\"page_type\":\"normal\"}}"),
									@ExampleObject(
											name = "success-duplicate-my",
											summary = "my 重复启用（外层 200，data 内嵌 422）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"message\":\"已经有启用的模版\",\""
													+ "status_code\":422}}"),
									@ExampleObject(
											name = "fail-page-name",
											summary = "页面名称缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"自定义页面名称不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/customizepage", name = "增加自定义页面", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createCustomizePage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		for (String k : MERGE_KEYS) {
			if (body != null && body.containsKey(k)) {
				merged.put(k, body.get(k));
			} else if (request.getParameterMap().containsKey(k)) {
				merged.put(k, request.getParameter(k));
			}
		}

		long companyId = readCompanyIdFromOperatorJwt(request);

		CustomizePageService.CustomizePageCreateOutcome outcome =
				customizePageService.createCustomizePage(companyId, merged);

		if (outcome.duplicateMy()) {
			LinkedHashMap<String, Object> dup = new LinkedHashMap<>();
			dup.put("status", Boolean.FALSE);
			dup.put("message", "已经有启用的模版");
			dup.put("status_code", 422);
			return ResponseEntity.ok(ApiResult.ok(dup));
		}
		return ResponseEntity.ok(ApiResult.ok(outcome.successData()));
	}

	@Operation(
			summary = "更新自定义页面",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**）。**无 @Activated**。路径 id：空白/「0」/非整数 → 422「页面ID"
					+ "必传」。**@FlexibleBody(required=false) Map，白名单 8 键 + page_type 单独读取**（body containsKey 优先含 "
					+ "null，否则 query/表单参数）：非 null 才更新 template_name/page_name/page_description/page_share_*（Str"
					+ "ing.valueOf 原样）；regionauth_id 须整数；is_open 缺省 true（false/0/「false」「0」→ false，恒写）；page_typ"
					+ "e 仅用于 my 冲突判定**不写库**（空白回退当前行值）。行查找 findByIdAndCompanyId：开启分支无行 → 422「自定义页面不存在」；关闭分支无行 → "
					+ "422「未查询到更新数据」。**my+开启（当前未启用）同模板他行已启用 → HTTP 200 成功信封内 data={status:false,message:已经有启用的模"
					+ "版,status_code:422}**。副作用：UPDATE weapp_customize_page（影响非 1 → 422「未查询到更新数据」）。成功为标准 ApiRes"
					+ "ult {code:200,msg:success,data}（11 键行）。PUT 触发类级 @ShopLog；produces=application/json。",
			operationId = "wxa.customizepage.update",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "页面ID（空白/「0」/非整数 → 422「页面ID必传」）",
						example = "31", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "白名单 8 键 + page_type；body containsKey 优先；可缺省（仅刷 is_open=true）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatCustomizePageUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改名并保持启用",
															value = "{\"page_name\":\"活动页（改）\",\"page_description\":\"改版活动页\",\"is_open\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=11 键行；my 重复启用 → data 内嵌 422（外层仍 200）。"
						+ "参数/业务失败：data.status_code=422（文案清单见 WechatCustomizePageUpdateBizFailData）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatCustomizePageUpdateSuccessEnvelopeDoc.class,
													WechatCustomizePageUpdateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（11 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":31,\"template_name\":\"yykweishop\","
													+ "\"company_id\":1,\"regionauth_id\":0,\"page_name\":\"活动页（改）\",\"page_description\":\"改版活"
													+ "动页\",\"page_share_title\":\"分享标题\",\"page_share_desc\":\"分享描述\",\"page_share_imageUrl\":"
													+ "\"https://example.com/share.png\",\"is_open\":1,\"page_type\":\"normal\"}}"),
									@ExampleObject(
											name = "success-duplicate-my",
											summary = "my 重复启用（外层 200，data 内嵌 422）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"message\":\"已经有启用的模版\",\""
													+ "status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "页面ID必传（嵌入 422）",
											value = "{\"data\":{\"message\":\"页面ID必传\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(value = "/customizepage/{id}", name = "更新自定义页面", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateCustomizePage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long pageId = parseUpdateCustomizePageIdFromPath(id);

		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		for (String k : UPDATE_MERGE_KEYS) {
			if (body != null && body.containsKey(k)) {
				merged.put(k, body.get(k));
			} else if (request.getParameterMap().containsKey(k)) {
				merged.put(k, request.getParameter(k));
			}
		}

		Object pageTypeRaw = null;
		if (body != null && body.containsKey("page_type")) {
			pageTypeRaw = body.get("page_type");
		} else if (request.getParameterMap().containsKey("page_type")) {
			pageTypeRaw = request.getParameter("page_type");
		}

		long companyId = readCompanyIdFromOperatorJwt(request);
		CustomizePageService.CustomizePageUpdateOutcome outcome =
				customizePageService.updateCustomizePage(companyId, pageId, pageTypeRaw, merged);

		if (outcome.duplicateMy()) {
			LinkedHashMap<String, Object> dup = new LinkedHashMap<>();
			dup.put("status", Boolean.FALSE);
			dup.put("message", "已经有启用的模版");
			dup.put("status_code", 422);
			return ResponseEntity.ok(ApiResult.ok(dup));
		}
		return ResponseEntity.ok(ApiResult.ok(outcome.successData()));
	}

	@Operation(
			summary = "删除自定义页面",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**）。**无 @Activated**。路径 id：空白/非整数 → 422「自定义页面不存在"
					+ "」；findById 无行同文案（**findById 不过滤 company**，跨公司行存在即通过，代码原样）。副作用：物理删除 weapp_setting（company"
					+ "+template_name+page_name=custom_{id}）+ weapp_customize_page（id+company_id，**不校验影响行数**，跨公"
					+ "司 0 行仍 true）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。DELETE 触发类"
					+ "级 @ShopLog；produces=application/json。",
			operationId = "wxa.customizepage.delete",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "页面ID（trim Long；空白/非整数/无行 → 422「自定义页面不存在」）",
						example = "31", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（跨公司 0 行删除仍 true）。参数/业务失"
						+ "败：data.status_code=422（登录上下文无效 / 自定义页面不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatCustomizePageDeleteSuccessEnvelopeDoc.class,
													WechatCustomizePageDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-missing",
											summary = "页面不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"自定义页面不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/customizepage/{id}", name = "删除自定义页面", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteCustomizePage(@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		long pageId = parseDeleteCustomizePageIdFromPath(id);
		Map<String, Object> data = customizePageService.deleteCustomizePage(companyId, pageId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "wechat.wxa.customizepage.list")
	@Operation(
			summary = "自定义页面列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；distributor_id 取 JWT parseLongOrZero）。**无 @Ac"
					+ "tivated**。page/pageSize：null/空串/「0」→ 缺省 1/20；否则**前导数字解析**（PHP intval 式，非法 → 0）。page_type"
					+ "：null/空/「0」→ normal（恒参与 WHERE）。**template_name 键缺席 → WHERE template_name IS NULL**（提供键才 "
					+ "eq trim 值，空串也 eq）；regionauth_id 键提供才过滤（parseLongOrZero）。ORDER BY id DESC；total=0 → list="
					+ "[]。行 11 恒有键 + regionauth_name（非空列表恒追加，无匹配空串）+ 4 条件语言键（page_name/page_description/page_sh"
					+ "are_title/page_share_desc 译文覆盖）；**page_type=category 时命中绑定行追加 category_id/category_name*"
					+ "*（一级分类，主类目属性随产品模型，JWT distributor_id 参与）。只读，无写副作用。成功为标准 ApiResult {code:200,msg:success,"
					+ "data:{total_count,list}}。类级 @ShopLog；produces=application/json。",
			operationId = "wxa.customizepage.list",
			parameters = {
				@Parameter(name = "template_name", in = ParameterIn.QUERY,
						description = "模板名过滤（**键缺席 → template_name IS NULL**；提供键 eq trim 值）",
						example = "yykweishop", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（null/空/「0」→ 1；前导数字解析）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（null/空/「0」→ 20；前导数字解析）",
						example = "20", schema = @Schema(type = "string")),
				@Parameter(name = "page_type", in = ParameterIn.QUERY,
						description = "页面类型（null/空/「0」→ normal；恒参与 WHERE；category 触发分类绑定回填）",
						example = "normal", schema = @Schema(type = "string")),
				@Parameter(name = "regionauth_id", in = ParameterIn.QUERY,
						description = "区域ID过滤（键提供才过滤；parseLongOrZero）",
						example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行 11 恒有+regionauth"
						+ "_name+条件键；total=0 时 []）。参数失败：data.status_code=422（登录上下文无效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatCustomizePageListSuccessEnvelopeDoc.class,
													WechatCustomizePageListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行（12 键含 regionauth_name）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":31,\"tem"
													+ "plate_name\":\"yykweishop\",\"company_id\":1,\"regionauth_id\":0,\"page_name\":\"活动页\","
													+ "\"page_description\":\"双十一活动页\",\"page_share_title\":null,\"page_share_desc\":null,\"pag"
													+ "e_share_imageUrl\":null,\"is_open\":1,\"page_type\":\"normal\",\"regionauth_name\":\"\"}"
													+ "]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/语言分表异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/customizepage/list", name = "自定义页面列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getCustomizepageList(@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "template_name", required = false) String templateName,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(name = "page_type", required = false) String pageTypeRaw,
			@Parameter(hidden = true) @RequestParam(name = "regionauth_id", required = false) String regionauthIdRaw) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) attr;
		long jwtDistributorId = parseLongOrZero(jwt.get("distributor_id"));
		boolean templateNameParamPresent = request.getParameterMap().containsKey("template_name");
		boolean regionauthKeyPresent = request.getParameterMap().containsKey("regionauth_id");
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data = customizePageService.getCustomizepageList(companyId, jwtDistributorId, templateNameParamPresent,
				templateName, pageRaw, pageSizeRaw, pageTypeRaw, regionauthKeyPresent, regionauthIdRaw, requestLang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "wechat.wxa.customizepage.info")
	@Operation(
			summary = "自定义页面详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**无 @Activated、方法不读取 JWT**。路径 i"
					+ "d：空白/非整数 → 422「自定义页面不存在」；findById 无行同文案（**不过滤 company**，跨公司可查，代码原样）。行=toCustomizePageLis"
					+ "tRow 恒 11 键（id/regionauth_id null→0）+ 语言覆盖（请求语种；公司取行 company_id）：page_name/page_descript"
					+ "ion/page_share_title/page_share_desc 译文非空才覆盖主字段并追加**条件键 {字段}_lang={语言:译文}**。只读，无写副作用。成功为"
					+ "标准 ApiResult {code:200,msg:success,data}。类级 @ShopLog；produces=application/json。",
			operationId = "wxa.customizepage.info",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "页面ID（trim Long；空白/非整数/无行 → 422「自定义页面不存在」）",
						example = "31", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=11 恒有键（译文命中另 4 条件语言键）。参数失败：data.statu"
						+ "s_code=422（自定义页面不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatCustomizePageInfoSuccessEnvelopeDoc.class,
													WechatCustomizePageInfoBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（11 键，无译文命中）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":31,\"template_name\":\"yykweishop\","
													+ "\"company_id\":1,\"regionauth_id\":0,\"page_name\":\"活动页\",\"page_description\":\"双十一活动页"
													+ "\",\"page_share_title\":\"分享标题\",\"page_share_desc\":\"分享描述\",\"page_share_imageUrl\":\""
													+ "https://example.com/share.png\",\"is_open\":1,\"page_type\":\"normal\"}}"),
									@ExampleObject(
											name = "fail-missing",
											summary = "页面不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"自定义页面不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内无 JWT 校验。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/语言分表异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/customizepage/{id}", name = "自定义页面详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getCustomizePageInfo(@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		long pageId = parseGetCustomizePageInfoIdFromPath(id);
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data = customizePageService.getCustomizePageInfo(pageId, requestLang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "导购货架首页",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；类级 DINGO/DINGO_422，**无方法级 @DingoResponse、无 @A"
					+ "ctivated**）。query template_name：业务必填（trim 后缺失/空白 → **BadRequest(msg,422)「模版名称不能为空」**）。查询"
					+ " company_id+page_type=salesperson+template_name LIMIT 1：命中 → data={id}。**未命中 → GET 自动创建默"
					+ "认页**（page_name/page_description=导购货架首页、page_share_title/desc=导购货架、is_open=1、regionauth_i"
					+ "d=0）→ data={新 id}；请求语言（CountryCodeLocaleFilter/LocaleContextHolder，缺省 default-lang）非 zh-"
					+ "CN 时写 4 键初始语言行（page_name/page_description/page_share_title/page_share_desc）；此时 company_i"
					+ "d <1 或 >int max → 422「商户标识超出有效范围」；新 id 超 int max → 422「数据标识超出有效范围」。成功为标准 ApiResult {code"
					+ ":200,msg:success,data:{id}}（恒 1 键）。GET 不触发类级 @ShopLog；produces=application/json。",
			operationId = "wechat.wxa.salesperson.customizepage",
			parameters = {
				@Parameter(name = "template_name", in = ParameterIn.QUERY, required = true,
						description = "小程序模板 key（Spring 可缺省但业务必填：trim 后空白 → 422「模版名称不能为空」）",
						example = "yykweishop", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={id}（既有行或自动创建的新页 id）。参数/业务失败：data.sta"
						+ "tus_code=422（登录上下文无效 / 模版名称不能为空 / 商户标识・数据标识超出有效范围）。无 @Activated 失败形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatCustomizePageSalespersonSuccessEnvelopeDoc.class,
													WechatCustomizePageSalespersonBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中或自动创建（返回页面 id）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":301}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "模版名称不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"模版名称不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/语言写异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/salesperson/customizepage", name = "导购货架首页", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSalespersonCustomizePage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "template_name", required = false) String templateName) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String requestLang = RequestLangTag.current(langueProperties);
		return ResponseEntity.ok(ApiResult.ok(
				customizePageService.getSalespersonCustomizePage(companyId, templateName, requestLang)));
	}

	@Operation(
			summary = "绑定分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；distributor_id 取 JWT parseLongOrZero）。**无 @Ac"
					+ "tivated**。路径 id：空白/非整数 → 422「页面不存在」；页面按 id+company+regionauth 查（无行同文案）。**@FlexibleBody(r"
					+ "equired=false) Map**：category_id 必填非空白（「分类ID不能为空」）Long（「category_id 格式不正确」）；regionauth_i"
					+ "d 可选空白→0（「regionauth_id 格式不正确」）；body containsKey 优先。校验链：page_type≠category → 422「只能绑定分类页"
					+ "」；分类（company+region+id）无行 →「分类不存在」；**须一级分类且主类目属性匹配产品模型**（platform → 一级管理分类「只能绑定一级管理分类」；其"
					+ "余 → 一级销售分类「只能绑定一级销售分类」）。副作用：占用同页面分类先清 customize_page_id（含 JWT distributor_id 条件）再 UPDATE"
					+ " items_category 绑定目标分类。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。"
					+ "PUT 触发类级 @ShopLog；produces=application/json。",
			operationId = "wxa.customizepage.bindcategory",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "自定义页面ID（空白/非整数/无行 → 422「页面不存在」；须 category 类型页）",
						example = "31", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "body containsKey 优先，否则 query/表单参数",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatCustomizePageBindCategoryBodyDoc.class),
											examples =
													@ExampleObject(
															name = "bind-body",
															summary = "绑定分类 5",
															value = "{\"category_id\":5,\"regionauth_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/业务失败：data.status_cod"
						+ "e=422（文案清单见 WechatCustomizePageBindCategoryBizFailData）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatCustomizePageBindCategorySuccessEnvelopeDoc.class,
													WechatCustomizePageBindCategoryBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "绑定成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-page-type",
											summary = "非分类页（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能绑定分类页\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(value = "/customizepage/{id}/bindcategory", name = "绑定分类", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> bindCategoryId(@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long customizePageId = parseCustomizePageIdFromPath(id);

		Object regionRaw = null;
		if (body != null && body.containsKey("regionauth_id")) {
			regionRaw = body.get("regionauth_id");
		} else if (request.getParameterMap().containsKey("regionauth_id")) {
			regionRaw = request.getParameter("regionauth_id");
		}
		long regionauthId;
		if (regionRaw == null || String.valueOf(regionRaw).trim().isEmpty()) {
			regionauthId = 0L;
		} else {
			try {
				regionauthId = Long.parseLong(String.valueOf(regionRaw).trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("regionauth_id 格式不正确", 422);
			}
		}

		Object categoryRaw = null;
		if (body != null && body.containsKey("category_id")) {
			categoryRaw = body.get("category_id");
		} else {
			categoryRaw = request.getParameter("category_id");
		}
		if (categoryRaw == null || String.valueOf(categoryRaw).trim().isEmpty()) {
			throw new BadRequestException("分类ID不能为空", 422);
		}
		long categoryId;
		try {
			categoryId = Long.parseLong(String.valueOf(categoryRaw).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("category_id 格式不正确", 422);
		}

		long companyId = readCompanyIdFromOperatorJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) attr;
		long jwtDistributorId = parseLongOrZero(jwt.get("distributor_id"));

		Map<String, Object> data = customizePageCategoryBindFacade.bindCategoryId(companyId, jwtDistributorId, customizePageId,
				regionauthId, categoryId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "wechat.wxa.customizepage.category.copy")
	@Operation(
			summary = "复制页面",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**）。**无 @Activated**。路径 id：空白/非整数 → 422「页面不存在」；源"
					+ "页面 findByIdAndCompanyId 无行 → 422「模版不存在」。副作用：INSERT weapp_customize_page 副本（**is_open 恒 0"
					+ "**，page_type null→normal，regionauth_id null→0，其余字段原样复制）；逐条复制 weapp_setting（company+templ"
					+ "ate+page_name=custom_{源id} → custom_{新id}；params 旧序列化格式解码为 Map/List（非 → 422「params deser"
					+ "ialize failed[: 类型]」）重编码并改写内部 id）。运行时异常统一转 ResourceException（422 {message}）。成功为标准 ApiRes"
					+ "ult {code:200,msg:success,data}（新页面 11 键行）。POST 触发类级 @ShopLog；produces=application/json。",
			operationId = "wxa.customizepage.copy",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "源页面ID（空白/非整数 → 422「页面不存在」；id+company 无行 →「模版不存在」）",
						example = "31", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=新页面 11 键行（is_open 恒 0）。参数/业务失败：data.s"
						+ "tatus_code=422（文案清单见 WechatCustomizePageCopyBizFailData）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatCustomizePageCopySuccessEnvelopeDoc.class,
													WechatCustomizePageCopyBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "复制成功（新 id，is_open=0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":32,\"template_name\":\"yykweishop\","
													+ "\"company_id\":1,\"regionauth_id\":0,\"page_name\":\"活动页\",\"page_description\":\"双十一活动页"
													+ "\",\"page_share_title\":\"分享标题\",\"page_share_desc\":\"分享描述\",\"page_share_imageUrl\":\""
													+ "https://example.com/share.png\",\"is_open\":0,\"page_type\":\"normal\"}}"),
									@ExampleObject(
											name = "fail-missing",
											summary = "源页面不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"模版不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（服务内运行时异常已转 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/customizepage/copy/{id}", name = "复制页面", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> copy(@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		long sourcePageId = parseCustomizePageIdFromPath(id);
		long companyId = readCompanyIdFromOperatorJwt(request);
		return ResponseEntity.ok(ApiResult.ok(customizePageService.copy(companyId, sourcePageId)));
	}

	private static long readCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
	}

	private static long parseCustomizePageIdFromPath(String id) {
		if (id == null || id.trim().isEmpty()) {
			throw new ResourceException("页面不存在");
		}
		try {
			return Long.parseLong(id.trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("页面不存在");
		}
	}

	private static long parseGetCustomizePageInfoIdFromPath(String id) {
		if (id == null || id.trim().isEmpty()) {
			throw new ResourceException("自定义页面不存在");
		}
		try {
			return Long.parseLong(id.trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("自定义页面不存在");
		}
	}

	private static long parseDeleteCustomizePageIdFromPath(String id) {
		if (id == null || id.trim().isEmpty()) {
			throw new ResourceException("自定义页面不存在");
		}
		try {
			return Long.parseLong(id.trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("自定义页面不存在");
		}
	}

	private static long parseUpdateCustomizePageIdFromPath(String id) {
		if (id == null || id.trim().isEmpty()) {
			throw new BadRequestException("页面ID必传");
		}
		String trimmed = id.trim();
		if ("0".equals(trimmed)) {
			throw new BadRequestException("页面ID必传");
		}
		try {
			return Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new BadRequestException("页面ID必传");
		}
	}

	private static long parseLongOrZero(Object o) {
		if (o == null) {
			return 0L;
		}
		String s = String.valueOf(o).trim();
		if (s.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
