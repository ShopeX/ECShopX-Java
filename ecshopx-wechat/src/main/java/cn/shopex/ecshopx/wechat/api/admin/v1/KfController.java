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
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfDeleteBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfDeleteUnboundFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfUpdateBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfCreateBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKfCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.wechat.service.WechatAuthQueryService;
import cn.shopex.ecshopx.wechat.service.WechatOfficialAccountKfCreateService;
import cn.shopex.ecshopx.wechat.service.WechatOfficialAccountKfDeleteService;
import cn.shopex.ecshopx.wechat.service.WechatOfficialAccountKfListService;
import cn.shopex.ecshopx.wechat.service.WechatOfficialAccountKfUpdateService;
import jakarta.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-微信客服", description = "微信公众号客服帐号管理（wechat kfs）")
@RestController("wechatAdminV1Kf")
@RequestMapping("/api/v1/wechat")
public class KfController {

	private final WechatOfficialAccountKfCreateService wechatOfficialAccountKfCreateService;
	private final WechatAuthQueryService wechatAuthQueryService;
	private final WechatOfficialAccountKfUpdateService wechatOfficialAccountKfUpdateService;
	private final WechatOfficialAccountKfListService wechatOfficialAccountKfListService;
	private final WechatOfficialAccountKfDeleteService wechatOfficialAccountKfDeleteService;

	public KfController(
			WechatOfficialAccountKfCreateService wechatOfficialAccountKfCreateService,
			WechatAuthQueryService wechatAuthQueryService,
			WechatOfficialAccountKfUpdateService wechatOfficialAccountKfUpdateService,
			WechatOfficialAccountKfListService wechatOfficialAccountKfListService,
			WechatOfficialAccountKfDeleteService wechatOfficialAccountKfDeleteService) {
		this.wechatOfficialAccountKfCreateService = wechatOfficialAccountKfCreateService;
		this.wechatAuthQueryService = wechatAuthQueryService;
		this.wechatOfficialAccountKfUpdateService = wechatOfficialAccountKfUpdateService;
		this.wechatOfficialAccountKfListService = wechatOfficialAccountKfListService;
		this.wechatOfficialAccountKfDeleteService = wechatOfficialAccountKfDeleteService;
	}

	@Operation(
			summary = "添加客服",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**）。appid 链：JWT authorizer_appid → 回退本公司 bind+服务号。**multipart/form-dat"
					+ "a**：avatar 文件 part（@RequestParam MultipartFile）+ @FlexibleBody Map（query/表单与 body 恒合并）。w"
					+ "x_name/nick trim（**均无必填校验**，null → 空串）；kf_account=wx_name@公众号alias。avatar 非空但 size≤0/临时文"
					+ "件读写失败 → 422「上传头像失败」（临时文件用后即删）。绑定校验：appid 空白 → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」；wechat_auth "
					+ "无行 → 嵌入 400+code 400001「当前公众号或小程序未绑定或已解绑，请重新授权」；alias 空白 → 422「当前公众号未设置微信号，请先设置微信号」。副作用链"
					+ "：微信 kfaccount/add（**errcode!=0 → 跳过邀请与头像仍返回成功**；WxErrorException → 真实 500）→ inviteworker"
					+ "（errcode!=0 仅日志；WxErrorException → 真实 500）→ 头像上传（失败 → 422「微信客服上传头像接口返回无法解析」）。无本地存储写入。成功为"
					+ "标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。POST 触发类级 @ShopLog；produce"
					+ "s=application/json。@Activated(wechat.create.kfs) 失败 → HTTP 200 + data.status_code=500 + "
					+ "data.code（400500/400002/42014）。",
			operationId = "wechat.create.kfs",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "multipart/form-data：wx_name/nick 字段 part + avatar 文件 part（query/表单与 body 恒合并）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = WechatKfCreateBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（add errcode!=0 跳过后续仍成功）"
						+ "。业务失败：data.status_code=422（未设置微信号 / 上传头像失败 / 头像接口无法解析）；绑定校验：data.status_code=400（解绑分支含 c"
						+ "ode=400001）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatKfCreateSuccessEnvelopeDoc.class,
													WechatKfCreateBizFailEnvelopeDoc.class,
													WechatKfDeleteUnboundFailEnvelopeDoc.class,
													WechatKfCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-alias",
											summary = "公众号未设置微信号（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前公众号未设置微信号，请先设置微信号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "已解绑（嵌入 400 + code 400001）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.create.kfs】\",\"status_code\":500,\"code\":40050"
													+ "0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "resolveAuthorizerAppid JWT 属性非 Map → unauthorized=true 包装（固定文案 code=401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatAuthFailDingoEnvelopeDoc.class,
													WechatAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；**add/invite WxErrorException → IllegalStateException 走此形态**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.create.kfs")
	@PostMapping(value = "/kfs", name = "添加客服", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> createWechatKf(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(hidden = true) @RequestParam(value = "avatar", required = false) MultipartFile avatar) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String wxName = merged.get("wx_name") == null ? null : String.valueOf(merged.get("wx_name")).trim();
		String nick = merged.get("nick") == null ? null : String.valueOf(merged.get("nick")).trim();
		String authorizerAppid = resolveAuthorizerAppid(request);

		Path avatarLocalPathOrNull = null;
		if (avatar != null && !avatar.isEmpty()) {
			if (avatar.getSize() <= 0) {
				throw new ResourceException("上传头像失败");
			}
			String original = avatar.getOriginalFilename();
			String suffix = null;
			if (original != null) {
				int dot = original.lastIndexOf('.');
				if (dot >= 0 && dot < original.length() - 1) {
					suffix = original.substring(dot);
				}
			}
			try {
				avatarLocalPathOrNull = Files.createTempFile("wechat-kf-avatar-", suffix);
				try (InputStream in = avatar.getInputStream()) {
					Files.copy(in, avatarLocalPathOrNull, StandardCopyOption.REPLACE_EXISTING);
				}
			} catch (Exception e) {
				if (avatarLocalPathOrNull != null) {
					try {
						Files.deleteIfExists(avatarLocalPathOrNull);
					} catch (Exception ignored) {
						// ignore cleanup failure
					}
				}
				throw new ResourceException("上传头像失败");
			}
		}

		try {
			wechatOfficialAccountKfCreateService.createWechatKf(authorizerAppid, wxName, nick, avatarLocalPathOrNull);
			return ApiResult.ok(Map.of("status", Boolean.TRUE));
		} finally {
			if (avatarLocalPathOrNull != null) {
				try {
					Files.deleteIfExists(avatarLocalPathOrNull);
				} catch (Exception ignored) {
					// ignore cleanup failure
				}
			}
		}
	}

	private String resolveAuthorizerAppid(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> jwt)) {
			throw new UnauthorizedException("未登录");
		}
		Object appidObj = jwt.get("authorizer_appid");
		if (appidObj != null) {
			String fromJwt = String.valueOf(appidObj).trim();
			if (StringUtils.hasText(fromJwt)) {
				return fromJwt;
			}
		}
		Long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		if (companyId == null) {
			return "";
		}
		String fromDb = wechatAuthQueryService.getAuthorizerAppid(companyId);
		return fromDb != null && StringUtils.hasText(fromDb) ? fromDb.trim() : "";
	}

	private static Long readCompanyIdFromOperatorJwtMap(Map<?, ?> jwt) {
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
			summary = "客服列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**）。appid 链：JWT authorizer_appid → 回退本公司 bind+服务号（均无 → 空串）。无 query/pat"
					+ "h/body 入参。绑定校验：appid 空白 → **嵌入 400**「当前账号未绑定公众号或小程序，请先授权绑定」；wechat_auth 无行 → **嵌入 400 + "
					+ "code 400001**「当前公众号或小程序未绑定或已解绑，请重新授权」。微信 getkflist：返回空 → 422「微信接口返回为空」；errcode!=0 → 422 "
					+ "{微信errmsg}（空时「微信获取客服列表失败」）；kf_list 元素**原样透传**（已证键 kf_id，其余键微信定义）。getonlinekflist 成功且非空 →"
					+ " 按 kf_id 比对**追加条件键 is_online**（失败/空 → 不追加，仍成功）；WxErrorException/处理异常 → **真实 500**（Illega"
					+ "lStateException）。成功为标准 ApiResult {code:200,msg:success,data:{list}}。副作用：两次微信第三方只读调用，无本地写"
					+ "入。类级 @ShopLog。@Activated(wechat.lists.kfs) 失败 → HTTP 200 + data.status_code=500 + data.c"
					+ "ode（400500/400002/42014）。",
			operationId = "wechat.lists.kfs")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={list}（行微信透传 + 条件 is_online；无客服 []）。业"
						+ "务失败：data.status_code=422（微信返回空/errmsg）；绑定校验：data.status_code=400（解绑分支含 code=400001）。@Act"
						+ "ivated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatKfListSuccessEnvelopeDoc.class,
													WechatKfListBizFailEnvelopeDoc.class,
													WechatKfDeleteUnboundFailEnvelopeDoc.class,
													WechatKfListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一客服在线（已证键样例）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"kf_id\":1001,\"is_online\":true}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无客服（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[]}}"),
									@ExampleObject(
											name = "fail-wx-empty",
											summary = "微信返回空（嵌入 422）",
											value = "{\"data\":{\"message\":\"微信接口返回为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "已解绑（嵌入 400 + code 400001）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.lists.kfs】\",\"status_code\":500,\"code\":400500"
													+ "}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "resolveAuthorizerAppid JWT 属性非 Map → unauthorized=true 包装（固定文案 code=401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatAuthFailDingoEnvelopeDoc.class,
													WechatAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；**微信列表 WxErrorException/处理异常 → IllegalStateException 走此形态**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.lists.kfs")
	@GetMapping(value = "/kfs", name = "客服列表")
	public ApiResult<Map<String, Object>> lists(@Parameter(hidden = true) HttpServletRequest request) {
		String authorizerAppid = resolveAuthorizerAppid(request);
		List<Map<String, Object>> list = wechatOfficialAccountKfListService.lists(authorizerAppid);
		return ApiResult.ok(Map.of("list", list));
	}

	@Operation(
			summary = "删除客服",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **Unaut"
					+ "horizedException「未登录」→ unauthorized=true 包装 → 真实 401 固定文案 code=401001**）。appid 链：JWT aut"
					+ "horizer_appid trim 非空白 → 用之；否则 company_id → DB 本公司 bind+服务号 appid（均无 → 空串）。绑定校验（requireW"
					+ "echatAuthWithAliasForKf）：appid 空白 → **嵌入 400**「当前账号未绑定公众号或小程序，请先授权绑定」；wechat_auth 无行 → *"
					+ "*嵌入 400 + code 400001**「当前公众号或小程序未绑定或已解绑，请重新授权」。**@FlexibleBody(required=false) Map**：qu"
					+ "ery/表单与 body 恒合并（body 覆盖）；仅读取 account（PHP 真值必填：null/false/0/空串/「0」/空集合 → 422「更改的账号必填」原文如"
					+ "此；trim 后作 kf_account）。副作用：取 authorizer access token 后调微信 kfaccount/del（**errcode!=0 仅记日志"
					+ "仍成功**；WxErrorException → 422「调用微信客服接口失败: {微信errmsg}」；其他异常 → 422「微信删除客服账号失败」；无本地 DB/Redis"
					+ " 写入）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。DELETE 触发类级 @ShopL"
					+ "og；produces=application/json。@Activated(wechat.delete.kfs) 失败 → HTTP 200 + data.status_c"
					+ "ode=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.delete.kfs",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "query/表单参数与 body 恒合并（body 覆盖）；仅读取 account",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatKfDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "delete-body",
															summary = "按完整客服账号删除",
															value = "{\"account\":\"test1@gh_demo12345678\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（微信 errcode!=0 也成功）。参数/业"
						+ "务失败：data.status_code=422（更改的账号必填 / 微信调用失败文案）；绑定校验失败：data.status_code=400（未绑定文案，解绑分支另含 co"
						+ "de=400001）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatKfDeleteSuccessEnvelopeDoc.class,
													WechatKfDeleteBizFailEnvelopeDoc.class,
													WechatKfDeleteUnboundFailEnvelopeDoc.class,
													WechatKfDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-account",
											summary = "account 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"更改的账号必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "已解绑（嵌入 400 + code 400001）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.delete.kfs】\",\"status_code\":500,\"code\":40050"
													+ "0}}")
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
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "resolveAuthorizerAppid JWT 属性非 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（「未登录」原文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatAuthFailDingoEnvelopeDoc.class,
													WechatAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；token 获取异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.delete.kfs")
	@DeleteMapping(
			value = "/kfs",
			name = "删除客服",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> deleteWechatKf(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String authorizerAppid = resolveAuthorizerAppid(request);
		wechatAuthQueryService.requireWechatAuthWithAliasForKf(authorizerAppid);

		Object accountObj = merged.get("account");
		if (isMissingRequiredKfAccount(accountObj)) {
			throw new BadRequestException("更改的账号必填");
		}
		String account = accountObj instanceof String s ? s.trim() : String.valueOf(accountObj).trim();
		wechatOfficialAccountKfDeleteService.deleteWechatKf(authorizerAppid, account);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	private static boolean isMissingRequiredKfAccount(Object accountObj) {
		if (accountObj == null) {
			return true;
		}
		if (accountObj instanceof Boolean b) {
			return !b;
		}
		if (accountObj instanceof Number n) {
			return n.doubleValue() == 0.0d;
		}
		if (accountObj instanceof CharSequence cs) {
			String t = cs.toString().trim();
			return !StringUtils.hasText(t) || "0".equals(t);
		}
		if (accountObj instanceof Collection<?> c) {
			return c.isEmpty();
		}
		if (accountObj instanceof Map<?, ?> m) {
			return m.isEmpty();
		}
		String s = String.valueOf(accountObj).trim();
		return !StringUtils.hasText(s) || "0".equals(s);
	}

	@Operation(
			summary = "修改客服",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**）。appid 链：JWT authorizer_appid → 回退本公司 bind+服务号。绑定校验：appid 空白 → 嵌入 4"
					+ "00「当前账号未绑定公众号或小程序，请先授权绑定」；wechat_auth 无行 → 嵌入 400+code 400001「当前公众号或小程序未绑定或已解绑，请重新授权」。**"
					+ "multipart/form-data**：account/nick 字段 part + avatar 文件 part（query/表单与 body 恒合并）。account "
					+ "trim 必填（「更改的账号必填」原文如此）；nick trim 可选；avatar size≤0/临时文件读写失败 → 422「更新头像失败」（用后即删）；**nick 与 "
					+ "avatar 至少一项**（均无 → 422「请填写需要修改的昵称或头像」）。副作用：nick 非空 → 微信 kfaccount/update（**errcode!=0 仅日"
					+ "志仍成功**；WxErrorException → 422「调用微信客服接口失败: {errmsg}」；其他异常 →「微信修改客服账号失败」）；avatar → 微信头像上传（"
					+ "失败 → 422「微信客服上传头像接口返回无法解析」）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 "
					+ "1 键）。POST 触发类级 @ShopLog；produces=application/json。@Activated(wechat.update.kfs) 失败 → HTT"
					+ "P 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.update.kfs",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "multipart/form-data：account/nick 字段 part + avatar 文件 part（nick/avatar 至少一项）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = WechatKfUpdateBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（昵称 errcode!=0 仍成功）。参数/业"
						+ "务失败：data.status_code=422（账号/昵称头像/微信调用文案）；绑定校验：data.status_code=400（解绑分支含 code=400001）。@A"
						+ "ctivated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatKfUpdateSuccessEnvelopeDoc.class,
													WechatKfUpdateBizFailEnvelopeDoc.class,
													WechatKfDeleteUnboundFailEnvelopeDoc.class,
													WechatKfUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty-change",
											summary = "昵称头像均缺（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写需要修改的昵称或头像\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "已解绑（嵌入 400 + code 400001）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.update.kfs】\",\"status_code\":500,\"code\":40050"
													+ "0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "resolveAuthorizerAppid JWT 属性非 Map → unauthorized=true 包装（固定文案 code=401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatAuthFailDingoEnvelopeDoc.class,
													WechatAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；token 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.update.kfs")
	@PostMapping(value = "/update/kfs", name = "修改客服", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateWechatKf(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(hidden = true) @RequestParam(value = "avatar", required = false) MultipartFile avatar) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String authorizerAppid = resolveAuthorizerAppid(request);
		wechatAuthQueryService.requireWechatAuthWithAliasForKf(authorizerAppid);

		Object accountObj = merged.get("account");
		String account = accountObj == null ? null : String.valueOf(accountObj);
		if (!StringUtils.hasText(account == null ? null : account.trim())) {
			throw new BadRequestException("更改的账号必填");
		}
		Object nickObj = merged.get("nick");
		String nick = nickObj == null ? null : String.valueOf(nickObj);
		if (nick != null) {
			nick = nick.trim();
		}

		Path avatarLocalPathOrNull = null;
		if (avatar != null && !avatar.isEmpty()) {
			if (avatar.getSize() <= 0) {
				throw new ResourceException("更新头像失败");
			}
			String original = avatar.getOriginalFilename();
			String suffix = null;
			if (original != null) {
				int dot = original.lastIndexOf('.');
				if (dot >= 0 && dot < original.length() - 1) {
					suffix = original.substring(dot);
				}
			}
			try {
				avatarLocalPathOrNull = Files.createTempFile("wechat-kf-avatar-", suffix);
				try (InputStream in = avatar.getInputStream()) {
					Files.copy(in, avatarLocalPathOrNull, StandardCopyOption.REPLACE_EXISTING);
				}
			} catch (Exception e) {
				if (avatarLocalPathOrNull != null) {
					try {
						Files.deleteIfExists(avatarLocalPathOrNull);
					} catch (Exception ignored) {
						// ignore cleanup failure
					}
				}
				throw new ResourceException("更新头像失败");
			}
		}

		if (!StringUtils.hasText(nick) && avatarLocalPathOrNull == null) {
			throw new BadRequestException("请填写需要修改的昵称或头像");
		}

		try {
			wechatOfficialAccountKfUpdateService.updateWechatKf(
					authorizerAppid,
					account.trim(),
					StringUtils.hasText(nick) ? nick.trim() : null,
					avatarLocalPathOrNull);
			return ApiResult.ok(Map.of("status", Boolean.TRUE));
		} finally {
			if (avatarLocalPathOrNull != null) {
				try {
					Files.deleteIfExists(avatarLocalPathOrNull);
				} catch (Exception ignored) {
					// ignore cleanup failure
				}
			}
		}
	}
}
