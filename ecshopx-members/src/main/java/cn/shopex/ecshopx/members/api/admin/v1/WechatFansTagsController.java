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
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.dispatch.SyncWechatTagsDispatchPublisher;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsBatchSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsBatchSetBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsBatchSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsCreateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsSyncActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsSyncSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.service.WechatFansTagsBatchSetService;
import cn.shopex.ecshopx.members.service.WechatFansTagsCreateService;
import cn.shopex.ecshopx.members.service.WechatFansTagsDeleteService;
import cn.shopex.ecshopx.members.service.WechatFansTagsListService;
import cn.shopex.ecshopx.members.service.WechatFansTagsUpdateService;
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
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-微信标签", description = "微信粉丝标签创建/更新/删除/列表/同步/批量打标签（members wechat tags）")
@RestController("membersAdminV1WechatFansTags")
@RequestMapping("/api/v1/wechat")
public class WechatFansTagsController {

	private final WechatFansTagsCreateService wechatFansTagsCreateService;
	private final WechatFansTagsBatchSetService wechatFansTagsBatchSetService;
	private final WechatFansTagsUpdateService wechatFansTagsUpdateService;
	private final WechatFansTagsDeleteService wechatFansTagsDeleteService;
	private final SyncWechatTagsDispatchPublisher syncWechatTagsDispatchPublisher;
	private final WechatFansTagsListService wechatFansTagsListService;

	public WechatFansTagsController(
			WechatFansTagsCreateService wechatFansTagsCreateService,
			WechatFansTagsBatchSetService wechatFansTagsBatchSetService,
			WechatFansTagsUpdateService wechatFansTagsUpdateService,
			WechatFansTagsDeleteService wechatFansTagsDeleteService,
			SyncWechatTagsDispatchPublisher syncWechatTagsDispatchPublisher,
			WechatFansTagsListService wechatFansTagsListService) {
		this.wechatFansTagsCreateService = wechatFansTagsCreateService;
		this.wechatFansTagsBatchSetService = wechatFansTagsBatchSetService;
		this.wechatFansTagsUpdateService = wechatFansTagsUpdateService;
		this.wechatFansTagsDeleteService = wechatFansTagsDeleteService;
		this.syncWechatTagsDispatchPublisher = syncWechatTagsDispatchPublisher;
		this.wechatFansTagsListService = wechatFansTagsListService;
	}

	@Operation(
			summary = "微信标签创建",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "company_id null/非数字/≤0 → 嵌入 411「company_id不能为空！」；authorizer_appid 空 → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体仅 1 键 tag_name（**必填**；null/false/0/空串/\"0\" → 嵌入 411「用户标签必填」；"
							+ "**UTF-8 字节 >30 → 嵌入 411「标签名长度必须小于30个字符!」**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 tag_id（微信返回）/tag_name。"
							+ "同公司同 appid 标签名重复 → 422「标签名不能重复！」；微信 id 非 Number → 422「微信创建标签失败」；"
							+ "INSERT ≤0/异常 → 422「保存标签失败」；微信解析失败 → 422「微信接口返回无法解析」；errcode≠0 → 422 errmsg。"
							+ "副作用：**微信 API 创建标签（第三方写）** + INSERT wechat_tags；无 @Transactional。"
							+ "@Activated(wxTags.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wxTags.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "微信标签创建请求体（仅 tag_name 键，必填 ≤30 UTF-8 字节）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatFansTagsCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"tag_name\":\"高价值\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 tag_id/tag_name。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：411（用户标签必填 / 标签名长度必须小于30个字符! / company_id不能为空！）、"
								+ "400（当前账号未绑定公众号或小程序，请先授权绑定）、422（标签名不能重复！/ 微信创建标签失败 / 保存标签失败 / 微信接口返回无法解析 / 微信 errmsg）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatFansTagsCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													WechatFansTagsCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data tag_id/tag_name）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":100,\"tag_name\":\"高价值\"}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "标签名无效（嵌入 411）",
											value = "{\"data\":{\"message\":\"用户标签必填\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "标签名重复（嵌入 422）",
											value = "{\"data\":{\"message\":\"标签名不能重复！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxTags.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wxTags.create")
	@PostMapping(value = "/tag", name = "微信标签创建", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> wxtagCreate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		Object raw = merged.get("tag_name");
		boolean invalid =
				(raw == null)
						|| (raw instanceof Boolean b && !b)
						|| (raw instanceof Number n && n.doubleValue() == 0.0);
		if (!invalid) {
			String s = String.valueOf(raw);
			if (s.isEmpty() || "0".equals(s)) {
				invalid = true;
			}
		}
		if (invalid) {
			throw new BadRequestException("用户标签必填", 411);
		}
		String tagName = String.valueOf(raw);
		if (tagName.getBytes(StandardCharsets.UTF_8).length > 30) {
			throw new BadRequestException("标签名长度必须小于30个字符!", 411);
		}

		long companyId = readCompanyIdForWechatTag(request);
		String authorizerAppid = requireAuthorizerAppidForWechat(request);

		Map<String, Object> data =
				wechatFansTagsCreateService.wxtagCreate(authorizerAppid, companyId, tagName);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String readAuthorizerAppidFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object appidObj = jwt.get("authorizer_appid");
		if (appidObj == null) {
			return null;
		}
		return String.valueOf(appidObj);
	}

	private static String readAuthorizerAppidFromJwtAllowBlank(HttpServletRequest request) {
		return readAuthorizerAppidFromJwt(request);
	}

	private static String requireAuthorizerAppidForWechat(HttpServletRequest request) {
		String appid = readAuthorizerAppidFromJwt(request);
		if (appid == null || appid.isBlank()) {
			throw new BadRequestException("当前账号未绑定公众号或小程序，请先授权绑定", 400);
		}
		return appid;
	}

	private static List<Long> parseTagIdsFromMergedOrEmpty(Map<String, Object> merged) {
		Object raw = merged.get("tagIds");
		if (raw == null
				|| (raw instanceof Boolean b && !b)
				|| (raw instanceof Number n && n.doubleValue() == 0.0)) {
			return List.of();
		}
		String s = String.valueOf(raw).trim();
		if (s.isEmpty() || "0".equals(s)) {
			return List.of();
		}
		List<Long> out = new ArrayList<>();
		for (String part : s.split(",")) {
			String t = part.trim();
			if (t.isEmpty()) {
				continue;
			}
			try {
				out.add(Long.parseLong(t));
			} catch (NumberFormatException e) {
				throw new BadRequestException("标签参数格式错误", 411);
			}
		}
		return out;
	}

	private static long readCompanyIdForWechatTag(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("company_id不能为空！", 411);
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("company_id不能为空！", 411);
		}
		if (companyId <= 0L) {
			throw new BadRequestException("company_id不能为空！", 411);
		}
		return companyId;
	}

	@Operation(
			summary = "微信标签更新",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "company_id 取 JWT **可 null**；authorizer_appid 空 → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 2 键（均必填）：tag_id（null/false/0/空串/\"0\" → 嵌入 411「标签Id必填」；**严格 parseLong 无 trim** 非数字 → 嵌入 400「标签Id格式不正确」）、"
							+ "tag_name（null/false/0/空串/\"0\" → 嵌入 411「用户标签名必填」；UTF-8 字节 >30 → 嵌入 411「标签名长度必须小于30个字符!」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 company_id/tag_id/tag_name。"
							+ "同公司同 appid 重名 → **嵌入 500「标签名称已存在，请重新输入」**；本地行查无 → 422「tag_id={id}的微信标签不存在」；"
							+ "updateById ≤0/异常 → 422「保存标签失败」；微信解析失败 → 422「微信接口返回无法解析」；errcode≠0 → 422 errmsg。"
							+ "副作用：**微信 API 更新标签（第三方写）** + UPDATE wechat_tags；无 @Transactional。"
							+ "@Activated(wxTags.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wxTags.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "微信标签更新请求体（tag_id/tag_name 均必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatFansTagsUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"tag_id\":100,\"tag_name\":\"高价值\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 company_id/tag_id/tag_name。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：411（标签Id必填 / 用户标签名必填 / 标签名长度必须小于30个字符!）、"
								+ "400（标签Id格式不正确 / 当前账号未绑定公众号或小程序，请先授权绑定）、500（标签名称已存在，请重新输入）、"
								+ "422（tag_id={id}的微信标签不存在 / 保存标签失败 / 微信接口返回无法解析 / 微信 errmsg）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatFansTagsUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													WechatFansTagsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 3 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"tag_id\":100,\"tag_name\":\"高价值\"}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "标签名重名（嵌入 500）",
											value = "{\"data\":{\"message\":\"标签名称已存在，请重新输入\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-tagid",
											summary = "tag_id 非数字（嵌入 400）",
											value = "{\"data\":{\"message\":\"标签Id格式不正确\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxTags.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wxTags.update")
	@PutMapping(value = "/tag", name = "微信标签更新", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> wxtagUpdate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		Object rawTagId = merged.get("tag_id");
		if (mergedParamLooksUnchecked(rawTagId)) {
			throw new BadRequestException("标签Id必填", 411);
		}
		long tagId;
		try {
			tagId = Long.parseLong(String.valueOf(rawTagId));
		} catch (NumberFormatException e) {
			throw new BadRequestException("标签Id格式不正确", 400);
		}

		Object rawTagName = merged.get("tag_name");
		if (mergedParamLooksUnchecked(rawTagName)) {
			throw new BadRequestException("用户标签名必填", 411);
		}
		String tagName = String.valueOf(rawTagName);
		if (tagName.getBytes(StandardCharsets.UTF_8).length > 30) {
			throw new BadRequestException("标签名长度必须小于30个字符!", 411);
		}

		String authorizerAppid = requireAuthorizerAppidForWechat(request);
		Long companyId = readCompanyIdNullableFromJwt(request);

		Map<String, Object> data =
				wechatFansTagsUpdateService.wxtagUpdate(authorizerAppid, companyId, tagId, tagName);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static boolean mergedParamLooksUnchecked(Object raw) {
		boolean invalid =
				(raw == null)
						|| (raw instanceof Boolean b && !b)
						|| (raw instanceof Number n && n.doubleValue() == 0.0);
		if (!invalid) {
			String s = String.valueOf(raw);
			if (s.isEmpty() || "0".equals(s)) {
				invalid = true;
			}
		}
		return invalid;
	}

	private static Long readCompanyIdNullableFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			return null;
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	@Operation(
			summary = "删除微信标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "company_id null/非数字/≤0 → 嵌入 411「company_id不能为空！」；authorizer_appid 空 → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」。"
							+ "query 参数 tag_id（LeadingNumberParser 前导数字；**0/1/2 → 嵌入 411「不能修改0/1/2这三个系统默认保留的标签」**；非数字 → 0 同 411）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 tag_id（long 回显）。"
							+ "本地标签查无 → 422「tag_id={id}的微信标签不存在」；delete ≤0/异常 → 422「删除标签失败」；"
							+ "微信接口解析失败 → 422「微信接口返回无法解析」；errcode≠0 → 422 errmsg 或「微信删除标签失败」。"
							+ "副作用：**微信 API 删标签（第三方写，先行）** + TransactionTemplate DELETE wechat_tags + wechatfans_bind_wechattag。"
							+ "@Activated(wxTags.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wxTags.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 tag_id。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：411（不能修改0/1/2这三个系统默认保留的标签 / company_id不能为空！）、"
								+ "400（当前账号未绑定公众号或小程序，请先授权绑定）、422（tag_id={id}的微信标签不存在 / 删除标签失败 / 微信接口返回无法解析 / 微信 errmsg）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatFansTagsDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													WechatFansTagsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data tag_id 回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":100}}"),
									@ExampleObject(
											name = "fail-reserved",
											summary = "系统保留标签 0/1/2（嵌入 411）",
											value = "{\"data\":{\"message\":\"不能修改0/1/2这三个系统默认保留的标签\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "本地标签查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"tag_id=100的微信标签不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxTags.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "tag_id", required = true,
			description = "微信标签 ID（LeadingNumberParser 前导数字；0/1/2 → 嵌入 411 系统保留标签；非数字 → 0 同 411）",
			schema = @Schema(type = "string"), example = "100")
	@Activated(routeAlias = "wxTags.delete")
	@DeleteMapping(value = "/tag", name = "删除微信标签", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> wxtagDelete(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		Object rawTagId = merged.get("tag_id");
		String tagIdText = rawTagId == null ? "" : String.valueOf(rawTagId).trim();
		long tagId = LeadingNumberParser.parseAsLong(tagIdText);
		if (tagId == 0L || tagId == 1L || tagId == 2L) {
			throw new BadRequestException("不能修改0/1/2这三个系统默认保留的标签", 411);
		}

		String authorizerAppid = requireAuthorizerAppidForWechat(request);
		long companyId = readCompanyIdForWechatTag(request);

		Map<String, Object> data =
				wechatFansTagsDeleteService.wxtagDelete(authorizerAppid, companyId, tagId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "微信标签列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "company_id 取 JWT，null/非数字/≤0 → 嵌入 411「company_id不能为空！」。"
							+ "**无任何请求参数**（query/body 均不读取；company_id 与 authorizer_appid 全部来自 Operator JWT）。"
							+ "authorizer_appid 取 JWT **可缺失/空白**：service 归一为 null → SQL authorizer_appid=NULL 永不匹配 → data 恒 []（不报错）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为行数组，每行恒 3 键 tag_id/tag_name/total"
							+ "（total=LEFT JOIN wechatfans_bind_wechattag 的 COUNT(open_id)，无绑定为 0；GROUP BY tag_id，无显式排序）。"
							+ "副作用：**无**（纯本地 SELECT wechat_tags，不调微信、不写库）。"
							+ "@Activated(wxTags.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wxTags.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为行数组（每行 3 键 tag_id/tag_name/total；无数据或 JWT 无 appid → []）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：411（company_id不能为空！）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatFansTagsListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													WechatFansTagsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data 行数组，每行 3 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"tag_id\":100,\"tag_name\":\"高价值\",\"total\":3},"
															+ "{\"tag_id\":101,\"tag_name\":\"新客\",\"total\":0}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无标签或未绑定公众号（data []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 无效（嵌入 411）",
											value = "{\"data\":{\"message\":\"company_id不能为空！\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxTags.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wxTags.list")
	@GetMapping(value = "/tags", name = "微信标签列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getWxtagList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdForWechatTag(request);
		String authorizerAppid = readAuthorizerAppidFromJwt(request);
		List<Map<String, Object>> list = wechatFansTagsListService.getWxtagList(authorizerAppid, companyId);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(list));
	}

	@Operation(
			summary = "同步标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "company_id 取 JWT，null/非数字/≤0 → 嵌入 411「company_id不能为空！」；authorizer_appid 取 JWT，空 → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」。"
							+ "**无任何请求参数**（query/body 均不读取；company_id 与 authorizer_appid 全部来自 Operator JWT）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：**请求内同步执行**——publishEvent(EVENT_SYNC_WECHAT_TAGS, {company_id,authorizer_appid}, eventDefaults=SYNC) "
							+ "→ SyncWechatTagsDispatchListener → WechatFansTagsSyncService.syncWechatTags：**微信 tags/get 拉取标签（第三方读）** + "
							+ "TransactionTemplate 内 wechat_tags 按（tag_id,authorizer_appid,company_id）upsert，远端已删的本地标签 DELETE；监听器异常原样上抛。"
							+ "微信调用 WxErrorException/未绑定 → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」；解析失败 → 422「微信接口返回无法解析」；"
							+ "errcode≠0 → 422 errmsg 或「微信获取标签失败」；tags 非数组 → 422「微信获取标签失败」；"
							+ "待删本地行查无 → 422「待删除的微信标签不存在」；事务内持久化异常 → 422「保存标签失败」。"
							+ "@Activated(wxTags.sync) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wxTags.sync")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：411（company_id不能为空！）、"
								+ "400（当前账号未绑定公众号或小程序，请先授权绑定）、"
								+ "422（微信接口返回无法解析 / 微信获取标签失败 / 待删除的微信标签不存在 / 保存标签失败 / 微信 errmsg）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatFansTagsSyncSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													WechatFansTagsSyncActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "同步成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 无效（嵌入 411）",
											value = "{\"data\":{\"message\":\"company_id不能为空！\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-appid",
											summary = "未绑定公众号（嵌入 400）",
											value = "{\"data\":{\"message\":\"当前账号未绑定公众号或小程序，请先授权绑定\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-wechat",
											summary = "微信接口失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"微信获取标签失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxTags.sync】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；微信 SDK 未包装异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wxTags.sync")
	@GetMapping(value = "/tag/sync", name = "同步标签")
	public ResponseEntity<ApiResult<Map<String, Object>>> syncWechatTags(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdForWechatTag(request);
		String authorizerAppid = requireAuthorizerAppidForWechat(request);
		Map<String, Object> payload = new HashMap<>();
		payload.put("company_id", companyId);
		payload.put("authorizer_appid", authorizerAppid);
		syncWechatTagsDispatchPublisher.publish(payload);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "批量打标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "company_id null/非数字/≤0 → 嵌入 411「company_id不能为空！」；authorizer_appid 空 → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 2 键：openIds（**必填**，逗号分隔 open_id；null/false/0/空串/\"0\"/拆分后空 → 嵌入 411「用户标识必填」）、"
							+ "tagIds（可选，逗号分隔标签 ID；空 → 单用户清空标签；非数字元素 → 嵌入 411「标签参数格式错误」）。"
							+ "**短路：单 openId 且三元组（openId+company+appid 可空探测）无粉丝行 → 直接返回 {status:true}**（不校验 appid、不调微信）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "UPDATE 0 行 → 422「满足条件的用户不存在」。"
							+ "副作用（@Transactional）：单用户微信 diff untag/tag + 重建 wechatfans_bind_wechattag + UPDATE wechat_fans.tagids；"
							+ "多用户逐 tag 微信 tagUsers + subscribed=true 粉丝合并 old+new 标签重建 binds + UPDATE tagids。"
							+ "@Activated(wxTags.batchSet) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wxTags.batchSet",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "批量打标签请求体（openIds 必填；tagIds 可选逗号串）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatFansTagsBatchSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"openIds\":\"oABC,oDEF\",\"tagIds\":\"100,101\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（含单用户粉丝不存在短路）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：411（用户标识必填 / 标签参数格式错误 / company_id不能为空！）、"
								+ "400（当前账号未绑定公众号或小程序，请先授权绑定）、422（满足条件的用户不存在）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatFansTagsBatchSetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													WechatFansTagsBatchSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "打标签成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-openids",
											summary = "openIds 无效（嵌入 411）",
											value = "{\"data\":{\"message\":\"用户标识必填\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxTags.batchSet】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；微信 API 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wxTags.batchSet")
	@PatchMapping(value = "/tag/batchSet", name = "批量打标签", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> batchSetUserTags(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		Object rawOpenIds = merged.get("openIds");
		boolean openIdsInvalid =
				(rawOpenIds == null)
						|| (rawOpenIds instanceof Boolean b && !b)
						|| (rawOpenIds instanceof Number n && n.doubleValue() == 0.0);
		if (!openIdsInvalid) {
			String s = String.valueOf(rawOpenIds).trim();
			if (s.isEmpty() || "0".equals(s)) {
				openIdsInvalid = true;
			}
		}
		if (openIdsInvalid) {
			throw new BadRequestException("用户标识必填", 411);
		}
		String openIdsStr = String.valueOf(rawOpenIds).trim();
		List<String> openIdList = new ArrayList<>();
		for (String part : openIdsStr.split(",")) {
			String t = part.trim();
			if (!t.isEmpty()) {
				openIdList.add(t);
			}
		}
		if (openIdList.isEmpty()) {
			throw new BadRequestException("用户标识必填", 411);
		}

		long companyId = readCompanyIdForWechatTag(request);

		if (openIdList.size() == 1) {
			String openId = openIdList.get(0);
			String authorizerProbe = readAuthorizerAppidFromJwtAllowBlank(request);
			if (wechatFansTagsBatchSetService.isFanAbsentForBatchSetTriple(openId, authorizerProbe, companyId)) {
				return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
			}
		}

		String authorizerAppid = requireAuthorizerAppidForWechat(request);
		List<Long> tagIds = parseTagIdsFromMergedOrEmpty(merged);
		wechatFansTagsBatchSetService.batchSetUserTags(authorizerAppid, companyId, openIdList, tagIds);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
