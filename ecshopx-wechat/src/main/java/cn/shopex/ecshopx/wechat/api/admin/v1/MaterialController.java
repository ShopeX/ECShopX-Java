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
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialUploadBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialUploadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialUploadBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialUploadActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatParamMissingFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialStatsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialStatsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMaterialStatsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsCreateBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsImageBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsImageSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsImageBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatNewsImageActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.wechat.service.WechatAuthQueryService;
import cn.shopex.ecshopx.wechat.service.WechatOfficialAccountMaterialListService;
import cn.shopex.ecshopx.wechat.service.WechatOfficialAccountMaterialNewsService;
import cn.shopex.ecshopx.wechat.service.WechatOfficialAccountMaterialStatsService;
import cn.shopex.ecshopx.wechat.service.WechatOfficialAccountMaterialUploadService;
import cn.shopex.ecshopx.wechat.wxa.WechatOpenPlatformAuthorizerTokenService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
@Tag(name = "管理端-微信素材", description = "微信公众号素材上传/列表/删除/图文（wechat material）")
@RestController("wechatAdminV1Material")
@RequestMapping("/api/v1/wechat")
public class MaterialController {

	private static final Set<String> ALLOWED_TYPES = Set.of("image", "thumb", "video", "voice");

	private final WechatOfficialAccountMaterialUploadService wechatOfficialAccountMaterialUploadService;
	private final WechatOfficialAccountMaterialNewsService wechatOfficialAccountMaterialNewsService;
	private final WechatAuthQueryService wechatAuthQueryService;
	private final WechatOpenPlatformAuthorizerTokenService wechatOpenPlatformAuthorizerTokenService;
	private final WechatOfficialAccountMaterialListService wechatOfficialAccountMaterialListService;
	private final WechatOfficialAccountMaterialStatsService wechatOfficialAccountMaterialStatsService;

	public MaterialController(
			cn.shopex.ecshopx.wechat.service.WechatOfficialAccountMaterialUploadService wechatOfficialAccountMaterialUploadService,
			cn.shopex.ecshopx.wechat.service.WechatOfficialAccountMaterialNewsService wechatOfficialAccountMaterialNewsService,
			cn.shopex.ecshopx.wechat.service.WechatAuthQueryService wechatAuthQueryService,
			cn.shopex.ecshopx.wechat.wxa.WechatOpenPlatformAuthorizerTokenService wechatOpenPlatformAuthorizerTokenService,
			cn.shopex.ecshopx.wechat.service.WechatOfficialAccountMaterialListService wechatOfficialAccountMaterialListService,
			cn.shopex.ecshopx.wechat.service.WechatOfficialAccountMaterialStatsService wechatOfficialAccountMaterialStatsService) {
		this.wechatOfficialAccountMaterialUploadService = wechatOfficialAccountMaterialUploadService;
		this.wechatOfficialAccountMaterialNewsService = wechatOfficialAccountMaterialNewsService;
		this.wechatAuthQueryService = wechatAuthQueryService;
		this.wechatOpenPlatformAuthorizerTokenService = wechatOpenPlatformAuthorizerTokenService;
		this.wechatOfficialAccountMaterialListService = wechatOfficialAccountMaterialListService;
		this.wechatOfficialAccountMaterialStatsService = wechatOfficialAccountMaterialStatsService;
	}

	@Operation(
			summary = "上传素材",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**）。appid 链：JWT authorizer_appid → 回退本公司 bind+服务号；均空 → 422「当前账号未绑定公众号，"
					+ "请先绑定公众号」。**multipart/form-data**：Content-Type 非 multipart → 422「缺少上传文件」。type @RequestPar"
					+ "am 必填（缺失 → **真实 400「缺少参数: type」**；trim lowercase 仅 image/thumb/video/voice，否则 422「素材类型不正"
					+ "确」）。is_temp 仅「true」→ 临时素材（media/upload），否则永久（add_material）；**临时+video → 422 长文案**（临时接口无标"
					+ "题简介字段）。file part 缺失/空 → 422「缺少上传文件」；size≤0 → 422「上传素材失败」。title/description 仅**永久 video**"
					+ " 组成 description JSON {title,introduction}（null → 空串），其他类型忽略。副作用：临时目录落盘（用后即删）→ 微信上传写调用；to"
					+ "ken 空/IO/响应空/非法 JSON → 422「微信接口调用失败」；errcode!=0 → 422 {微信errmsg}；RestClient 异常 → 422 {异常"
					+ "message}。成功为标准 ApiResult {code:200,msg:success,data}（**微信响应剔除 errcode/errmsg 原样透传**，已证键 "
					+ "media_id）。POST 触发类级 @ShopLog；produces=application/json。@Activated(wechat.material.upload"
					+ ") 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.material.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "multipart/form-data：type/is_temp/title/description 字段 part + file 文件 part",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = WechatMaterialUploadBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=微信响应透传（剔除 errcode/errmsg）。参数/业务失败：dat"
						+ "a.status_code=422（文案清单见 WechatMaterialUploadBizFailData）。@Activated 失败：data.status_code="
						+ "500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatMaterialUploadSuccessEnvelopeDoc.class,
													WechatMaterialUploadBizFailEnvelopeDoc.class,
													WechatMaterialUploadActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "上传成功（已证键样例）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"media_id\":\"MEDIA_ID_DEMO\"}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "类型非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"素材类型不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.material.upload】\",\"status_code\":500,\"code\":"
													+ "400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：必填 @RequestParam type 缺失 → {code:400,msg:\"缺少参数: type\"}（GlobalExceptionHandler.handleMissingParam）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatParamMissingFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-missing-type",
												value = "{\"code\":400,\"msg\":\"缺少参数: type\"}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.material.upload")
	@PostMapping(
			value = "/material",
			name = "上传素材",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> uploadMaterial(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "is_temp", required = false) String isTempRaw,
			@Parameter(hidden = true) @RequestParam("type") String type,
			@Parameter(hidden = true) @RequestParam(value = "file", required = false) MultipartFile file,
			@Parameter(hidden = true) @RequestParam(value = "title", required = false) String title,
			@Parameter(hidden = true) @RequestParam(value = "description", required = false) String description) {
		String authorizerAppid = resolveAuthorizerAppid(request);
		if (!StringUtils.hasText(authorizerAppid)) {
			throw new ResourceException("当前账号未绑定公众号，请先绑定公众号");
		}
		boolean isTemporary = "true".equals(isTempRaw == null ? null : isTempRaw.trim());
		wechatOpenPlatformAuthorizerTokenService.getAuthorizerAccessToken(authorizerAppid);
		if (!isMultipartFormDataContentType(request)) {
			throw new BadRequestException("缺少上传文件");
		}
		String normalizedType = type == null ? "" : type.trim().toLowerCase();
		if (!ALLOWED_TYPES.contains(normalizedType)) {
			throw new BadRequestException("素材类型不正确");
		}
		if (isTemporary && "video".equals(normalizedType)) {
			throw new BadRequestException(
					"微信公众平台「上传临时素材」接口仅接受 media 文件与 type 参数，不提供标题与简介字段；临时视频无法与永久素材 add_material 的 description JSON 对齐");
		}
		if (file == null || file.isEmpty()) {
			throw new BadRequestException("缺少上传文件");
		}
		if (file.getSize() <= 0) {
			throw new ResourceException("上传素材失败");
		}
		Map<String, Object> payload = wechatOfficialAccountMaterialUploadService.uploadMaterial(
				authorizerAppid, isTemporary, normalizedType, file, title, description);
		return ApiResult.ok(payload);
	}

	private static boolean isMultipartFormDataContentType(HttpServletRequest request) {
		String raw = request.getContentType();
		if (raw == null) {
			return false;
		}
		String ct = raw.trim();
		int semi = ct.indexOf(';');
		if (semi >= 0) {
			ct = ct.substring(0, semi).trim();
		}
		return MediaType.MULTIPART_FORM_DATA_VALUE.equalsIgnoreCase(ct);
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
			summary = "上传图文内图片",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**）。appid 链：JWT authorizer_appid → 回退本公司 bind+服务号；均空 → 422「当前账号未绑定公众号，"
					+ "请先绑定公众号」。**multipart/form-data，仅 file 文件 part**：非 multipart/file 缺失/空 → 422「缺少上传文件」；size"
					+ "≤0 → 422「上传图片失败」。副作用：临时目录落盘（用后即删）→ 微信 media/uploadimg（图文正文图片，不占素材库额度）写调用。响应剔除 errcode/er"
					+ "rmsg 透传；**url 必须非空白 String**（缺失 → 422「微信接口调用失败」）；token 空/IO/响应空/非法 JSON 同文案；errcode!=0 →"
					+ " 422 {微信errmsg}。成功为标准 ApiResult {code:200,msg:success,data:{url}}。POST 触发类级 @ShopLog；pro"
					+ "duces=application/json。@Activated(wechat.news.image.upload) 失败 → HTTP 200 + data.status_"
					+ "code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.news.image.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "multipart/form-data：file 文件 part",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = WechatNewsImageBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={url}（微信透传，url 恒有）。参数/业务失败：data.statu"
						+ "s_code=422（文案清单见 WechatNewsImageBizFailData）。@Activated 失败：data.status_code=500 + code（4"
						+ "00500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatNewsImageSuccessEnvelopeDoc.class,
													WechatNewsImageBizFailEnvelopeDoc.class,
													WechatNewsImageActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "上传成功（url）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":\"https://mmbiz.qpic.cn/mmbiz_jpg/de"
													+ "mo/0?wx_fmt=jpeg\"}}"),
									@ExampleObject(
											name = "fail-file",
											summary = "文件缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少上传文件\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.news.image.upload】\",\"status_code\":500,\"code"
													+ "\":400500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.news.image.upload")
	@PostMapping(
			value = "/news/image",
			name = "上传图文内图片",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> uploadArticleImage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "file", required = false) MultipartFile file) {
		String authorizerAppid = resolveAuthorizerAppid(request);
		if (!StringUtils.hasText(authorizerAppid)) {
			throw new ResourceException("当前账号未绑定公众号，请先绑定公众号");
		}
		wechatOpenPlatformAuthorizerTokenService.getAuthorizerAccessToken(authorizerAppid);
		if (!isMultipartFormDataContentType(request)) {
			throw new BadRequestException("缺少上传文件");
		}
		if (file == null || file.isEmpty()) {
			throw new BadRequestException("缺少上传文件");
		}
		if (file.getSize() <= 0) {
			throw new ResourceException("上传图片失败");
		}
		Map<String, Object> payload = wechatOfficialAccountMaterialUploadService.uploadArticleImage(authorizerAppid, file);
		Object u = payload.get("url");
		boolean validUrl = u instanceof String s && StringUtils.hasText(s);
		if (!validUrl) {
			throw new ResourceException("微信接口调用失败");
		}
		return ApiResult.ok(payload);
	}

	@Operation(
			summary = "删除素材",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**）。appid 链：JWT authorizer_appid trim → 回退本公司 bind+服务号；均空 → 422「当前账号未绑"
					+ "定公众号，请先绑定公众号」。query media_id：缺失/空白 → 422「请传入素材media_id」；**按逗号拆分（split(\",\",-1) 保留空段）逐段调"
					+ "微信 del_material**。失败：token 空/响应空/非法 JSON → 422「微信接口调用失败」；errcode!=0 → 422 {微信errmsg}（空时「"
					+ "微信接口错误」）；RestClient/运行时异常 → 422 {异常message}（空时「微信接口调用失败」）。副作用：微信第三方写调用（无本地 DB/Redis 写入）。"
					+ "成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。DELETE 触发类级 @ShopLog；pr"
					+ "oduces=application/json。@Activated(wechat.material.delete) 失败 → HTTP 200 + data.status_c"
					+ "ode=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.material.delete",
			parameters = {
				@Parameter(name = "media_id", in = ParameterIn.QUERY, required = true,
						description = "素材 media_id（缺失/空白 → 422「请传入素材media_id」；逗号分隔多个，保留空段逐段删除）",
						example = "MEDIA_ID_DEMO", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/业务失败：data.status_cod"
						+ "e=422（文案清单见 WechatMaterialDeleteBizFailData）。@Activated 失败：data.status_code=500 + code（4"
						+ "00500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatMaterialDeleteSuccessEnvelopeDoc.class,
													WechatMaterialDeleteBizFailEnvelopeDoc.class,
													WechatMaterialDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-media-id",
											summary = "media_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请传入素材media_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.material.delete】\",\"status_code\":500,\"code\":"
													+ "400500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.material.delete")
	@DeleteMapping(
			value = "/material",
			name = "删除素材",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> deleteMaterial(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "media_id", required = false) String mediaId) {
		String authorizerAppid = resolveAuthorizerAppid(request);
		if (!StringUtils.hasText(authorizerAppid)) {
			throw new ResourceException("当前账号未绑定公众号，请先绑定公众号");
		}
		if (mediaId == null || !StringUtils.hasText(mediaId.trim())) {
			throw new BadRequestException("请传入素材media_id");
		}
		wechatOpenPlatformAuthorizerTokenService.getAuthorizerAccessToken(authorizerAppid.trim());
		wechatOfficialAccountMaterialUploadService.deleteMaterial(authorizerAppid.trim(), mediaId);
		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "永久素材列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**）。appid 链：JWT authorizer_appid → 回退本公司 bind+服务号；均空 → 422「当前账号未绑定公众号，"
					+ "请先绑定公众号」。page/pageSize **必填**（缺失/非整数/<1、pageSize>50 → 422「获取微信图片列表出错.」原文含句号；fieldErrors "
					+ "携带 validation.* 但 DINGO 不渲染）。type 原样传微信（null → 空串，无枚举校验）；offset=(page-1)*pageSize。**page"
					+ "Size>20（21..50）→ 200 data=[]**；微信 batchget_material 返回空/errcode!=0/任何异常 → data=[]（静默）。正常"
					+ " → data={item,item_count}（total_count 微信返回才输出，条件键）；item 元素微信透传（已证键 media_id）；**type=vide"
					+ "o 每元素追加 url/desc**（逐素材 get_material 取 down_url/description，缺失空串）。成功为标准 ApiResult {code:2"
					+ "00,msg:success,data}。副作用：微信只读调用。类级 @ShopLog。@Activated(wechat.material.list) 失败 → HTTP 2"
					+ "00 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.material.list",
			parameters = {
				@Parameter(name = "type", in = ParameterIn.QUERY, required = false,
						description = "素材类型（原样传微信：image/video/voice/news；null → 空串，无枚举校验；video 触发详情回填）",
						example = "image", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY, required = true,
						description = "页码（必填；缺失 → validation.required；非整数 → validation.integer；<1 → validation.min.numeric；均 422「获取微信图片列表出错.」）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = true,
						description = "每页条数（必填 1..50；**>20 时返回 data=[]**；>50 → validation.max.numeric 422）",
						example = "20", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={item,item_count,+条件 total_count}（vid"
						+ "eo 元素另含 url/desc）或 []（pageSize>20/微信失败静默）。参数失败：data.status_code=422（获取微信图片列表出错. / 未绑定公众号"
						+ "）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatMaterialListSuccessEnvelopeDoc.class,
													WechatMaterialListBizFailEnvelopeDoc.class,
													WechatMaterialListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "图片素材列表（已证键样例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"item\":[{\"media_id\":\"MEDIA_ID_DEMO\"}],"
													+ "\"total_count\":1,\"item_count\":1}}"),
									@ExampleObject(
											name = "success-video",
											summary = "视频列表（元素追加 url/desc）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"item\":[{\"media_id\":\"MEDIA_ID_DEMO\",\""
													+ "url\":\"https://api.weixin.qq.com/cgi-bin/material/get?demo\",\"desc\":\"示例视频\"}],\"tota"
													+ "l_count\":1,\"item_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "pageSize>20 或微信失败（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页校验失败（嵌入 422，fieldErrors 不渲染）",
											value = "{\"data\":{\"message\":\"获取微信图片列表出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.material.list】\",\"status_code\":500,\"code\":40"
													+ "0500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（列表服务内异常已捕获转 data=[]）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.material.list")
	@GetMapping(value = "/material", name = "永久素材列表")
	public ApiResult<Object> getMaterialLists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "type", required = false) String type,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeRaw) {
		boolean pageMissing = pageRaw == null || pageRaw.trim().isEmpty();
		boolean pageSizeMissing = pageSizeRaw == null || pageSizeRaw.trim().isEmpty();
		if (pageMissing || pageSizeMissing) {
			Map<String, List<String>> fieldErrors = new LinkedHashMap<>();
			if (pageMissing) {
				fieldErrors.put("page", List.of("validation.required"));
			}
			if (pageSizeMissing) {
				fieldErrors.put("pageSize", List.of("validation.required"));
			}
			throw new ResourceException("获取微信图片列表出错.", fieldErrors);
		}
		int page;
		try {
			page = Integer.parseInt(pageRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("获取微信图片列表出错.", Map.of("page", List.of("validation.integer")));
		}
		if (page < 1) {
			throw new BadRequestException("获取微信图片列表出错.", Map.of("page", List.of("validation.min.numeric")));
		}
		int pageSize;
		try {
			pageSize = Integer.parseInt(pageSizeRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("获取微信图片列表出错.", Map.of("pageSize", List.of("validation.integer")));
		}
		if (pageSize < 1) {
			throw new BadRequestException(
					"获取微信图片列表出错.", Map.of("pageSize", List.of("validation.min.numeric")));
		}
		if (pageSize > 50) {
			throw new BadRequestException(
					"获取微信图片列表出错.", Map.of("pageSize", List.of("validation.max.numeric")));
		}
		String authorizerAppid = resolveAuthorizerAppid(request);
		if (!StringUtils.hasText(authorizerAppid)) {
			throw new ResourceException("当前账号未绑定公众号，请先绑定公众号");
		}
		wechatOpenPlatformAuthorizerTokenService.getAuthorizerAccessToken(authorizerAppid.trim());
		Object body = wechatOfficialAccountMaterialListService.getMaterialLists(authorizerAppid.trim(), type, page, pageSize);
		return ApiResult.ok(body);
	}

	@Operation(
			summary = "素材状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**）。appid 链：JWT authorizer_appid → 回退本公司 bind+服务号；均空 → 422「当前账号未绑定公众号，"
					+ "请先绑定公众号」。无 query/path/body 入参。微信 get_materialcount：响应剔除 errcode/errmsg 透传（已证键 image_coun"
					+ "t/news_count/video_count）+ **恒追加 image_limit/news_limit/video_limit**（5000-image_count /"
					+ " 5000-news_count / 1000-video_count；count 缺失 → 满额；count 非数字/超 int → 422「微信接口调用失败」）。失败：Wx"
					+ "ErrorException → 422 {异常message}；响应空/非法 JSON → 422「微信接口调用失败」；errcode!=0 → 422 {微信errmsg}"
					+ "（空时「微信接口错误」）。成功为标准 ApiResult {code:200,msg:success,data}。副作用：微信第三方只读调用。类级 @ShopLog。@Acti"
					+ "vated(wechat.material.stats) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400"
					+ "002/42014）。",
			operationId = "wechat.material.stats")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=微信统计透传 + 恒 3 limit 键。参数/业务失败：data.sta"
						+ "tus_code=422（文案清单见 WechatMaterialStatsBizFailData）。@Activated 失败：data.status_code=500 + "
						+ "code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatMaterialStatsSuccessEnvelopeDoc.class,
													WechatMaterialStatsBizFailEnvelopeDoc.class,
													WechatMaterialStatsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "统计 + 剩余额度（已证键样例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"image_count\":12,\"news_count\":3,\"video_"
													+ "count\":1,\"image_limit\":4988,\"news_limit\":4997,\"video_limit\":999}}"),
									@ExampleObject(
											name = "fail-wx",
											summary = "微信调用失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"微信接口调用失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.material.stats】\",\"status_code\":500,\"code\":4"
													+ "00500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.material.stats")
	@GetMapping(value = "/material/stats", name = "素材状态")
	public ApiResult<Map<String, Object>> getMaterialStats(@Parameter(hidden = true) HttpServletRequest request) {
		String authorizerAppid = resolveAuthorizerAppid(request);
		if (!StringUtils.hasText(authorizerAppid)) {
			throw new ResourceException("当前账号未绑定公众号，请先绑定公众号");
		}
		wechatOpenPlatformAuthorizerTokenService.getAuthorizerAccessToken(authorizerAppid.trim());
		Map<String, Object> data = wechatOfficialAccountMaterialStatsService.getMaterialStats(authorizerAppid.trim());
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "创建图文",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**）。appid 链：JWT authorizer_appid → 回退本公司 bind+服务号；均空 → 422「当前账号未绑定公众号，"
					+ "请先绑定公众号」。**@FlexibleBody(required=false) JsonNode，根对象含 body 键**：根 null → 422「请填写图文参数」；**"
					+ "根非对象 → 422「当前账号未绑定公众号，请先绑定公众号」（复用文案，代码原样）**。body 须非空数组（缺失/null/空串/「0」/0/false/空数组/非数组 → "
					+ "422「请填写图文参数」）；元素须对象；**最多 8 篇**（≥9 → 422「最多添加8个图文」）。文章 7 键：title/author/content/thumb_med"
					+ "ia_id 必填非空白（否则 422「请填写完整的图文消息」）；digest/content_source_url 空白 → 空串；show_cover_pic 归一化 0/1"
					+ "。副作用：微信 add_news 写调用；响应空/非法 JSON/media_id 缺失空白 → 422「微信接口调用失败」；errcode!=0 → 422 {微信errms"
					+ "g}。成功为标准 ApiResult {code:200,msg:success,data:{media_id}}（恒 1 键，trim）。POST 触发类级 @ShopLog"
					+ "；produces=application/json。@Activated(wechat.material.news.add) 失败 → HTTP 200 + data.sta"
					+ "tus_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.material.news.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "根对象 {body:[文章]}；1..8 篇",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatNewsCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "news-body",
															summary = "单篇图文",
															value =
															"{\"body\":[{\"title\":\"示例图文标题\",\"author\":\"示例作者\",\"content\":\"<p>示例正文</p>\",\"thumb"
															+ "_media_id\":\"THUMB_MEDIA_ID_DEMO\",\"digest\":\"示例摘要\",\"content_source_url\":\"https:/"
															+ "/example.com/article\",\"show_cover_pic\":1}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={media_id}。参数/业务失败：data.status_code=4"
						+ "22（文案清单见 WechatNewsCreateBizFailData）。@Activated 失败：data.status_code=500 + code（400500/4"
						+ "00002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatNewsCreateSuccessEnvelopeDoc.class,
													WechatNewsCreateBizFailEnvelopeDoc.class,
													WechatNewsCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（media_id）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"media_id\":\"NEWS_MEDIA_ID_DEMO\"}}"),
									@ExampleObject(
											name = "fail-incomplete",
											summary = "必填缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写完整的图文消息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.material.news.add】\",\"status_code\":500,\"code"
													+ "\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readTree 失败）→ {code:400,msg:\"请求体格式错误\"}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.material.news.add")
	@PostMapping(
			value = "/news",
			name = "创建图文",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> createNews(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) JsonNode root) {
		String authorizerAppid = resolveAuthorizerAppid(request);
		if (!StringUtils.hasText(authorizerAppid)) {
			throw new ResourceException("当前账号未绑定公众号，请先绑定公众号");
		}
		wechatOpenPlatformAuthorizerTokenService.getAuthorizerAccessToken(authorizerAppid);
		if (root == null) {
			throw new BadRequestException("请填写图文参数");
		}
		if (!root.isObject()) {
			throw new ResourceException("当前账号未绑定公众号，请先绑定公众号");
		}
		JsonNode body = root.path("body");
		if (body.isMissingNode() || body.isNull()) {
			throw new BadRequestException("请填写图文参数");
		}
		if (isInvalidNewsBodyNode(body)) {
			throw new BadRequestException("请填写图文参数");
		}
		List<Map<String, Object>> articles = new ArrayList<>();
		for (JsonNode item : body) {
			if (!item.isObject()) {
				throw new BadRequestException("请填写图文参数");
			}
			LinkedHashMap<String, Object> row = new LinkedHashMap<>();
			item.fields().forEachRemaining(e -> row.put(e.getKey(), jsonNodeToPlain(e.getValue())));
			articles.add(row);
		}
		Map<String, Object> data = wechatOfficialAccountMaterialNewsService.createNews(authorizerAppid, articles);
		return ApiResult.ok(data);
	}

	private static boolean isInvalidNewsBodyNode(JsonNode raw) {
		if (raw.isTextual()) {
			String t = raw.asText();
			if (!StringUtils.hasText(t)) {
				return true;
			}
			if ("0".contentEquals(t.trim())) {
				return true;
			}
		}
		if (raw.isNumber() && raw.intValue() == 0) {
			return true;
		}
		if (raw.isBoolean() && !raw.booleanValue()) {
			return true;
		}
		if (raw.isArray() && raw.isEmpty()) {
			return true;
		}
		return !raw.isArray();
	}

	private static Object jsonNodeToPlain(JsonNode n) {
		if (n == null || n.isNull() || n.isMissingNode()) {
			return null;
		}
		if (n.isBoolean()) {
			return n.booleanValue();
		}
		if (n.isNumber()) {
			if (n.isIntegralNumber()) {
				return n.longValue();
			}
			return n.doubleValue();
		}
		if (n.isTextual()) {
			return n.asText();
		}
		if (n.isArray()) {
			List<Object> list = new ArrayList<>();
			for (JsonNode c : n) {
				list.add(jsonNodeToPlain(c));
			}
			return list;
		}
		if (n.isObject()) {
			LinkedHashMap<String, Object> m = new LinkedHashMap<>();
			n.fields().forEachRemaining(e -> m.put(e.getKey(), jsonNodeToPlain(e.getValue())));
			return m;
		}
		return null;
	}

	@Operation(
			summary = "图文详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**）。appid 链：JWT authorizer_appid → 回退本公司 bind+服务号；均空 → 422「当前账号未绑定公众号，"
					+ "请先绑定公众号」。**通配路径 /news/****：materialId 取 URI 中 /news/ 后剩余段（URL 解码 + trim；缺失/空白 → 422「缺少图文"
					+ "素材ID」）。**materialId 为 http(s)/ftp/www 开头 URL → 直接返回 {down_url:该URL}，不调微信**。否则调微信 get_mat"
					+ "erial：响应**原样透传（含 errcode/errmsg）**；响应空/非对象/errcode!=0/任何异常 → **data=[]（静默仍 200）**。已证消费键 "
					+ "down_url/description（视频列表回填），其余键微信定义。成功为标准 ApiResult {code:200,msg:success,data}。副作用：微信第"
					+ "三方只读调用。类级 @ShopLog。@Activated(wechat.material.news.get) 失败 → HTTP 200 + data.status_code"
					+ "=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.material.news.get",
			parameters = {
				@Parameter(name = "materialId", in = ParameterIn.PATH, required = true,
						description = "图文素材 media_id（URI /news/ 后剩余段，URL 解码 trim；http(s)/ftp/www 开头 → 直接回显 {down_url}）",
						example = "NEWS_MEDIA_ID_DEMO", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=微信响应透传对象 / {down_url}（URL 形态 id）/ []（"
						+ "失败静默）。参数失败：data.status_code=422（缺少图文素材ID / 未绑定公众号）。@Activated 失败：data.status_code=500 + "
						+ "code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatNewsDetailSuccessEnvelopeDoc.class,
													WechatNewsDetailBizFailEnvelopeDoc.class,
													WechatNewsDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "微信响应透传（已证键样例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"down_url\":\"https://api.weixin.qq.com/cgi"
													+ "-bin/material/get?demo\",\"description\":\"示例视频\",\"errcode\":0,\"errmsg\":\"ok\"}}"),
									@ExampleObject(
											name = "success-url-id",
											summary = "URL 形态 id（直接回显 down_url）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"down_url\":\"https://example.com/video.mp4\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "微信失败静默（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-id",
											summary = "素材ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少图文素材ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.material.news.get】\",\"status_code\":500,\"code"
													+ "\":400500}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（素材获取异常已捕获转 data=[]）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.material.news.get")
	@GetMapping(value = "/news/**", name = "图文详情")
	public ApiResult<Object> getNewsMaterial(@Parameter(hidden = true) HttpServletRequest request) {
		String materialId = extractNewsMaterialIdFromRequestUri(request);
		String authorizerAppid = resolveAuthorizerAppid(request);
		if (!StringUtils.hasText(authorizerAppid)) {
			throw new ResourceException("当前账号未绑定公众号，请先绑定公众号");
		}
		wechatOpenPlatformAuthorizerTokenService.getAuthorizerAccessToken(authorizerAppid.trim());
		Object body = wechatOfficialAccountMaterialListService.getNewsMaterial(authorizerAppid.trim(), materialId);
		return ApiResult.ok(body);
	}

	private static String extractNewsMaterialIdFromRequestUri(HttpServletRequest request) {
		String uri = request.getRequestURI();
		if (!StringUtils.hasText(uri)) {
			throw new BadRequestException("缺少图文素材ID");
		}
		final String marker = "/news/";
		int idx = uri.indexOf(marker);
		String encodedTail;
		if (idx >= 0) {
			encodedTail = uri.substring(idx + marker.length());
		} else if (uri.endsWith("/news")) {
			encodedTail = "";
		} else {
			throw new BadRequestException("缺少图文素材ID");
		}
		if (!StringUtils.hasText(encodedTail)) {
			throw new BadRequestException("缺少图文素材ID");
		}
		String decoded = URLDecoder.decode(encodedTail, StandardCharsets.UTF_8);
		String materialId = decoded.trim();
		if (!StringUtils.hasText(materialId)) {
			throw new BadRequestException("缺少图文素材ID");
		}
		return materialId;
	}

	@Operation(
			summary = "修改图文素材",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**）。appid 链：JWT authorizer_appid → 回退本公司 bind+服务号；均空 → 422「当前账号未绑定公众号，"
					+ "请先绑定公众号」。query media_id：缺失/空白 → 422「请传入图文素材ID」。**@FlexibleBody(required=false) JsonNode，"
					+ "根对象 {body:[文章]}**（键表同创建图文 WechatNewsCreateArticleDoc，7 键四必填）：根 null/body PHP 假值/元素非对象 → "
					+ "422「请填写图文参数」；根非对象 → 422 复用未绑定文案（代码原样）；≥9 篇 → 422「最多添加8个图文」。副作用：**逐篇**调微信 update_news（{me"
					+ "dia_id,index,articles:单篇}，index=数组下标；1..8 次写调用；中途失败前面已生效）。成功为标准 ApiResult {code:200,msg:"
					+ "success,data:{status:true}}（恒 1 键）。PUT 触发类级 @ShopLog；produces=application/json。@Activate"
					+ "d(wechat.material.news.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/4"
					+ "00002/42014）。",
			operationId = "wechat.material.news.update",
			parameters = {
				@Parameter(name = "media_id", in = ParameterIn.QUERY, required = true,
						description = "图文素材 media_id（trim；缺失/空白 → 422「请传入图文素材ID」）",
						example = "NEWS_MEDIA_ID_DEMO", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "根对象 {body:[文章]}；1..8 篇逐篇按下标更新",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatNewsCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "更新第 0 篇",
															value =
															"{\"body\":[{\"title\":\"示例图文标题（改）\",\"author\":\"示例作者\",\"content\":\"<p>更新正文</p>\",\"th"
															+ "umb_media_id\":\"THUMB_MEDIA_ID_DEMO\",\"digest\":\"更新摘要\",\"content_source_url\":\"http"
															+ "s://example.com/article\",\"show_cover_pic\":1}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/业务失败：data.status_cod"
						+ "e=422（文案清单见 WechatNewsUpdateBizFailData）。@Activated 失败：data.status_code=500 + code（40050"
						+ "0/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatNewsUpdateSuccessEnvelopeDoc.class,
													WechatNewsUpdateBizFailEnvelopeDoc.class,
													WechatNewsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-media-id",
											summary = "media_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请传入图文素材ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.material.news.update】\",\"status_code\":500,\"co"
													+ "de\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readTree 失败）→ {code:400,msg:\"请求体格式错误\"}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.material.news.update")
	@PutMapping(
			value = "/news",
			name = "修改图文素材",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateArticle(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "media_id", required = false) String mediaId,
			@Parameter(hidden = true) @FlexibleBody(required = false) JsonNode root) {
		String authorizerAppid = resolveAuthorizerAppid(request);
		if (!StringUtils.hasText(authorizerAppid)) {
			throw new ResourceException("当前账号未绑定公众号，请先绑定公众号");
		}
		wechatOpenPlatformAuthorizerTokenService.getAuthorizerAccessToken(authorizerAppid);
		String mediaIdTrimmed = mediaId == null ? null : mediaId.trim();
		if (!StringUtils.hasText(mediaIdTrimmed)) {
			throw new BadRequestException("请传入图文素材ID");
		}
		if (root == null) {
			throw new BadRequestException("请填写图文参数");
		}
		if (!root.isObject()) {
			throw new ResourceException("当前账号未绑定公众号，请先绑定公众号");
		}
		JsonNode body = root.path("body");
		if (body.isMissingNode() || body.isNull()) {
			throw new BadRequestException("请填写图文参数");
		}
		if (isInvalidNewsBodyNode(body)) {
			throw new BadRequestException("请填写图文参数");
		}
		List<Map<String, Object>> articles = new ArrayList<>();
		for (JsonNode item : body) {
			if (!item.isObject()) {
				throw new BadRequestException("请填写图文参数");
			}
			LinkedHashMap<String, Object> row = new LinkedHashMap<>();
			item.fields().forEachRemaining(e -> row.put(e.getKey(), jsonNodeToPlain(e.getValue())));
			articles.add(row);
		}
		wechatOfficialAccountMaterialNewsService.updateArticle(authorizerAppid.trim(), mediaIdTrimmed, articles);
		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}
}
