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
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageCatChildrenActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageCatChildrenSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageCatDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageCatDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageCatEditActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageCatEditBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageCatEditSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageCatInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageCatInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageDeleteBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageMoveCatActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageMoveCatBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageMoveCatSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageSaveBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageUploadTokenActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageUploadTokenBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageUploadTokenSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierLocalImageUploadActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierLocalImageUploadBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierLocalImageUploadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOssUploadActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOssUploadBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOssUploadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOssUploadTokenActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOssUploadTokenBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOssUploadTokenSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierUploadeImageBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierVideoUploadTokenBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierVideoUploadTokenSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.espier.service.UploadImagesService;
import cn.shopex.ecshopx.espier.storage.FileStorageService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-图片管理", description = "图片上传凭证、图片记录保存/列表/分类管理（espier upload images）")
@RestController("espierAdminV1UploadImages")
@RequestMapping("/api/v1/espier")
public class UploadImagesController {

	private final FileStorageService fileStorageService;
	private final UploadImagesService uploadImagesService;
	private final LangueProperties langueProperties;

	public UploadImagesController(
			FileStorageService fileStorageService,
			UploadImagesService uploadImagesService,
			LangueProperties langueProperties) {
		this.fileStorageService = fileStorageService;
		this.uploadImagesService = uploadImagesService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "获取上传图片token",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）：仅 filename 可选"
							+ "（trim 后空白 → 服务端用 32 位 UUID；cosv5 驱动下非空白文件名必须含有效扩展名，否则 422「文件名必须包含有效的扩展名」）。"
							+ "固定 image 盘生成直传凭证。**成功为标准 ApiResult {code:200,msg:success,data}**，"
							+ "**data 为 token 本体（不含 driver 键）**，键集随部署存储驱动五形态之一："
							+ "local {domain,key}；oss {accessid,host,policy,signature,expire,callback-var,dir}（无 domain/key）；"
							+ "aws {domain,key,url}；qiniu {domain,key,host,token,region}；cosv5 {domain,key,url}。"
							+ "token 缺失/非对象 → 422「上传凭证生成失败」；未知驱动 → 422「请选择正确的存储系统！」；qiniu region 空白 → 422「image配置文件错误」。"
							+ "副作用：只读生成凭证（oss/aws/cosv5 凭证 1 小时有效）；无写库。"
							+ "@Activated(espier.image.uploadToken.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.image.uploadToken.get",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "获取上传图片 token 入参（@FlexibleBody；仅 filename 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierImageUploadTokenBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"filename\":\"test.png\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 token 本体（键集随存储驱动：local/oss/aws/qiniu/cosv5）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 文件名必须包含有效的扩展名 /"
								+ " 上传凭证生成失败 / 请选择正确的存储系统！ / image配置文件错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierImageUploadTokenSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierImageUploadTokenActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-local",
											summary = "local 驱动（domain + key）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"domain\":\"http://localhost:18080/storage/\","
															+ "\"key\":\"image/1/2026/12/01/abc123test.png\"}}"),
									@ExampleObject(
											name = "success-oss",
											summary = "oss 驱动（Web 直传表单签名，无 domain/key）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"accessid\":\"LTAI5tExample\","
															+ "\"host\":\"https://bucket.oss-cn-hangzhou.aliyuncs.com/\",\"policy\":\"eyJleHBpcmF0aW9uIjoi...\","
															+ "\"signature\":\"abc123signature=\",\"expire\":1700003600,\"callback-var\":[],"
															+ "\"dir\":\"image/1/2026/12/01/abc123test.png\"}}"),
									@ExampleObject(
											name = "success-cos",
											summary = "cosv5 驱动（domain + key + 预签名 url）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"domain\":\"https://bucket.cos.ap-guangzhou.myqcloud.com/\","
															+ "\"key\":\"image/1/2026/12/01/abc123test.png\","
															+ "\"url\":\"https://bucket.cos.ap-guangzhou.myqcloud.com/image/1/...?sign=...\"}}"),
									@ExampleObject(
											name = "fail-filename",
											summary = "cosv5 文件名扩展名无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"文件名必须包含有效的扩展名\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.image.uploadToken.get】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；存储 SDK 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.image.uploadToken.get")
	@PostMapping(value = "/image_upload_token", name = "获取上传图片token")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPicUploadToken(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object raw = merged.get("filename");
		String filename = null;
		if (raw != null) {
			String s = String.valueOf(raw).trim();
			filename = s.isEmpty() ? null : s;
		}
		Map<String, Object> result = fileStorageService.getPicUploadToken(companyId, filename);
		Object tokenObj = result.get("token");
		if (tokenObj == null || !(tokenObj instanceof Map)) {
			throw new ResourceException("上传凭证生成失败");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> token = (Map<String, Object>) tokenObj;
		return ResponseEntity.ok(ApiResult.ok(token));
	}

	@Operation(
			summary = "获取上传视频token",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query/form 双通道（同名键 body 覆盖）：仅 filename 可选"
							+ "（trim 后空白 → 服务端用 32 位无连字符 UUID；**无 COS 扩展名校验**，与 /upload_token 不同）。"
							+ "固定 videos 盘、group 恒空生成直传凭证。**成功为标准 ApiResult {code:200,msg:success,data}**，"
							+ "**data 为 token 本体（不含 driver 键）**，键集随部署存储驱动五形态之一："
							+ "local {domain,key}；oss {accessid,host,policy,signature,expire,callback-var,dir}（无 domain/key）；"
							+ "aws {domain,key,url}；qiniu {domain,key,host,token,region}；cosv5 {domain,key,url}。"
							+ "对象键 [projectName/]videos/{companyId}/{yyyy/MM/dd}/{md5(时间)}{UUID}（不追加扩展名；filename 不入键）。"
							+ "token 缺失/非对象 → 422「上传凭证生成失败」；未知驱动 → 422「请选择正确的存储系统！」；qiniu region 空白 → 422「videos配置文件错误」。"
							+ "副作用：只读生成凭证（oss/aws/cosv5 凭证 1 小时有效）；无写库。"
							+ "@Activated(espier.image.uploadToken.get，与 /upload_token 共用) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.video_upload_token",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "获取上传视频token入参（@FlexibleBody；仅 filename 可选；同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierVideoUploadTokenBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"filename\":\"demo.mp4\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 token 本体（键集随存储驱动：local/oss/aws/qiniu/cosv5；对象键前缀 videos/）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 上传凭证生成失败 /"
								+ " 请选择正确的存储系统！ / videos配置文件错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierVideoUploadTokenSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierImageUploadTokenActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-oss",
											summary = "oss 驱动凭证（token 7 键，dir 为 videos/ 对象键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"accessid\":\"LTAI5tExample\",\"host\":\"https://bucket.oss-cn-hangzhou.aliyuncs.com/\","
															+ "\"policy\":\"eyJleHBpcmF0aW9uIjoi...\",\"signature\":\"abc123signature=\","
															+ "\"expire\":1700003600,\"callback-var\":[],"
															+ "\"dir\":\"videos/1/2026/12/01/abc123demo.mp4\"}}"),
									@ExampleObject(
											name = "success-local",
											summary = "local 驱动凭证（domain + key）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"domain\":\"http://localhost:18080/storage/\","
															+ "\"key\":\"videos/1/2026/12/01/abc123demo.mp4\"}}"),
									@ExampleObject(
											name = "fail-token",
											summary = "凭证生成失败（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"上传凭证生成失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-qiniu-region",
											summary = "qiniu 驱动 videos 盘 region 未配置（嵌入 422）",
											value = "{\"data\":{\"message\":\"videos配置文件错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.image.uploadToken.get】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/SDK 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.image.uploadToken.get")
	@PostMapping(value = "/video_upload_token", name = "获取上传视频token")
	public ResponseEntity<ApiResult<Map<String, Object>>> getVideoUploadToken(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object raw = merged.get("filename");
		String filename = null;
		if (raw != null) {
			String s = String.valueOf(raw).trim();
			filename = s.isEmpty() ? null : s;
		}
		Map<String, Object> result = fileStorageService.getUploadToken("videos", companyId, "", filename);
		Object tokenObj = result.get("token");
		if (tokenObj == null || !(tokenObj instanceof Map)) {
			throw new ResourceException("上传凭证生成失败");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> token = (Map<String, Object>) tokenObj;
		return ResponseEntity.ok(ApiResult.ok(token));
	}

	@Operation(
			summary = "获取云存储上传token",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），非请求字段。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query/form 双通道（同名键 body 覆盖）："
							+ "filetype 必填（file/image/videos 之一，缺失/空白 → 422「不支持的文件存储类型」，其它值 → 「不支持的文件存储类型{t}」）；"
							+ "group 可选（null → \"\"）；filename 可选（兼容入参，不写入对象键）。均 trim 后空白视为 null。"
							+ "按部署存储驱动生成直传凭证，**五驱动均可成功**（本端点不写字节，与 /oss_upload 不同）；无 COS 文件名扩展名校验。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 driver/token；token 键集随驱动五形态之一："
							+ "local {domain,key}；oss {accessid,host,policy,signature,expire,callback-var,dir}（无 domain/key）；"
							+ "aws {domain,key,url}；qiniu {domain,key,host,token,region}；cosv5 {domain,key,url}。"
							+ "对象键 [projectName/]{fileType}/{companyId}/{yyyy/MM/dd}/[group/]{md5(时间)}{UUID}（不追加扩展名；filename 不入键）。"
							+ "未知存储驱动 → 422「请选择正确的存储系统！」；qiniu region 空白 → 422「{fileType}配置文件错误」。"
							+ "副作用：无（只读生成凭证，oss/aws/cosv5 凭证 1 小时有效；无写库、无存储写入）。"
							+ "@Activated(espier.oss.uploadToken.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.oss.uploadToken.get",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "获取云存储上传token入参（@FlexibleBody；filetype 必填，group/filename 可选；同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierOssUploadTokenBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"filetype\":\"image\",\"group\":\"goods\",\"filename\":\"test.png\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 driver/token（键集随存储驱动：local/oss/aws/qiniu/cosv5）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 不支持的文件存储类型 /"
								+ " 不支持的文件存储类型{t} / 请选择正确的存储系统！ / {fileType}配置文件错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierOssUploadTokenSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierOssUploadTokenActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-oss",
											summary = "oss 驱动凭证（token 7 键，无 domain/key）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"driver\":\"oss\",\"token\":{"
															+ "\"accessid\":\"LTAI5tExample\",\"host\":\"https://bucket.oss-cn-hangzhou.aliyuncs.com/\","
															+ "\"policy\":\"eyJleHBpcmF0aW9uIjoi...\",\"signature\":\"abc123signature=\","
															+ "\"expire\":1700003600,\"callback-var\":[],"
															+ "\"dir\":\"image/1/2026/12/01/goods/abc123test.png\"}}}"),
									@ExampleObject(
											name = "success-qiniu",
											summary = "qiniu 驱动凭证（token 5 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"driver\":\"qiniu\",\"token\":{"
															+ "\"domain\":\"https://cdn.example.com/\",\"key\":\"image/1/2026/12/01/abc123test.png\","
															+ "\"host\":\"https://upload.qiniup.com\",\"token\":\"ak:encodedSign:encodedPolicy\","
															+ "\"region\":\"z0\"}}}"),
									@ExampleObject(
											name = "fail-filetype",
											summary = "filetype 缺失（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"不支持的文件存储类型\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-filetype-unknown",
											summary = "filetype 非法值（嵌入 422）",
											value = "{\"data\":{\"message\":\"不支持的文件存储类型audio\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-qiniu-region",
											summary = "qiniu 驱动 region 未配置（嵌入 422）",
											value = "{\"data\":{\"message\":\"image配置文件错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.oss.uploadToken.get】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/SDK 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.oss.uploadToken.get")
	@PostMapping(value = "/oss_upload_token", name = "获取云存储上传token")
	public ResponseEntity<ApiResult<Map<String, Object>>> getUploadToken(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		// 与 Laravel/Dingo $request->input() 一致：query/form/json body 均可；原先仅用 @RequestParam 无法读取 JSON body。
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String normalizedFileType = EspierAdminJwtControllerSupport.optionalTrimmedString(merged.get("filetype"));
		String normalizedGroup = EspierAdminJwtControllerSupport.optionalTrimmedString(merged.get("group"));
		String normalizedFilename = EspierAdminJwtControllerSupport.optionalTrimmedString(merged.get("filename"));
		Map<String, Object> result = fileStorageService.getUploadToken(
				normalizedFileType,
				companyId,
				normalizedGroup != null ? normalizedGroup : "",
				normalizedFilename);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "OSS直传文件",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），非请求字段。"
							+ "multipart/form-data：file 文件 part + form/query 字段 filetype（必填）/group/filename（可选，toObjectMap 读取，无 JSON body 通道）。"
							+ "校验链（类级 badRequest=DINGO_422：BadRequest 无嵌入码 → 422，嵌入 400 → 400，HTTP 均 200）："
							+ "filetype 空白 → 422「文件类型必填」；file 缺失 → 422「上传文件内容必填」；file 0 字节 → 400「上传文件内容为空」；"
							+ "filetype 不在 {file,image,videos} → 422「不支持的文件存储类型{t}」；**filetype=file 恒拒绝** → 422「请上传正确格式或标准大小文件」；"
							+ "Content-Type 缺失/非法 → 400「mineType错误」；image 盘须 image/*、videos 盘须 video/*（否则 400「上传文件只支持image/video格式」，不限子类型）；"
							+ "大小 >50MB → 400「上传文件大小超出限制」（i18n espier-messages）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 driver/token；**成功仅 local/oss/aws 驱动**"
							+ "（qiniu/cosv5 驱动 put 未实现 → 422「上传失败」）；token 形态：local {domain,key}；oss {accessid,host,policy,signature,expire,callback-var,dir}；aws {domain,key,url}。"
							+ "对象键 [projectName/]{fileType}/{companyId}/{yyyy/MM/dd}/[group/]{md5(时间)}{UUID}（filename 不入键）：local 恒追加 .png，其它驱动追加上传文件扩展名（小写，可能为空）。"
							+ "副作用：文件字节写入存储（local 磁盘 / OSS putObject / AWS S3 putObject）；无写库；未知存储驱动 → 422「请选择正确的存储系统！」。"
							+ "@Activated(espier.oss.upload) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.oss.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "OSS直传文件 multipart 入参（file 文件 part 与 filetype 必填；group/filename 可选；实际可上传盘为 image/videos）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = EspierOssUploadBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 driver/token（local/oss/aws 三形态）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 文件类型必填 / 上传文件内容必填 /"
								+ " 不支持的文件存储类型{t} / 请上传正确格式或标准大小文件 / 上传失败 / 请选择正确的存储系统！）、"
								+ "400（上传文件内容为空 / mineType错误 / 上传文件只支持image格式 / 上传文件只支持video格式 / 上传文件大小超出限制，嵌入码）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierOssUploadSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierOssUploadActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-oss",
											summary = "oss 驱动上传成功（token 7 键，无 domain/key）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"driver\":\"oss\",\"token\":{"
															+ "\"accessid\":\"LTAI5tExample\",\"host\":\"https://bucket.oss-cn-hangzhou.aliyuncs.com/\","
															+ "\"policy\":\"eyJleHBpcmF0aW9uIjoi...\",\"signature\":\"abc123signature=\","
															+ "\"expire\":1700003600,\"callback-var\":[],"
															+ "\"dir\":\"image/1/2026/12/01/abc123test.png\"}}}"),
									@ExampleObject(
											name = "success-local",
											summary = "local 驱动上传成功（对象键恒 .png 后缀）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"driver\":\"local\",\"token\":{"
															+ "\"domain\":\"http://localhost:18080/storage/\","
															+ "\"key\":\"image/1/2026/12/01/abc123test.png\"}}}"),
									@ExampleObject(
											name = "fail-filetype",
											summary = "filetype 缺失（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"文件类型必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-file-disk",
											summary = "filetype=file 恒拒绝（嵌入 422）",
											value = "{\"data\":{\"message\":\"请上传正确格式或标准大小文件\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty-file",
											summary = "文件 0 字节（嵌入 400）",
											value = "{\"data\":{\"message\":\"上传文件内容为空\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-mime",
											summary = "Content-Type 非 image/*（嵌入 400）",
											value = "{\"data\":{\"message\":\"上传文件只支持image格式\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-storage",
											summary = "存储写入失败（含 qiniu/cosv5 驱动 put 未实现；嵌入 422）",
											value = "{\"data\":{\"message\":\"上传失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.oss.upload】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；multipart 解析异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.oss.upload")
	@PostMapping(value = "/oss_upload", name = "OSS直传文件")
	public ResponseEntity<ApiResult<Map<String, Object>>> ossUpload(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "file", required = false) MultipartFile file) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		Map<String, Object> map = FlexibleHttpServletParameterMap.toObjectMap(request);
		String fileType = EspierAdminJwtControllerSupport.optionalTrimmedString(map.get("filetype"));
		String group = EspierAdminJwtControllerSupport.optionalTrimmedString(map.get("group"));
		String filename = EspierAdminJwtControllerSupport.optionalTrimmedString(map.get("filename"));
		if (fileType == null || fileType.isEmpty()) {
			throw new BadRequestException("文件类型必填");
		}
		if (file == null) {
			throw new BadRequestException("上传文件内容必填");
		}
		if (file.getSize() == 0 || file.isEmpty()) {
			throw new BadRequestException("上传文件内容为空", 400);
		}
		Map<String, Object> result = fileStorageService.upload(fileType, companyId, group, filename, file);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "上传图片",
			description =
					"遗留拼写路由（/uploade_image），与 /upload_localimage **共用 @Activated(espier.localimage.upload) 与全部处理逻辑**（respondEspierImageUrl）。"
							+ "鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），非请求字段。"
							+ "multipart/form-data：images 文件 part + query/form 字段 filetype/group（toObjectMap 读取，无 JSON body 通道）；"
							+ "**绑定参数 newfilename 从未被读取（遗留参数，忽略）**。filetype trim 后 null/\"0\" → image。"
							+ "校验全部 ResourceException → HTTP 仍 200 + data.status_code=422：images 缺失 →「请上传图片」；"
							+ "filetype 不在 {file,image,videos} →「不支持的文件存储类型{t}」；file 盘恒拒 →「不支持的文件存储类型file」；"
							+ "Content-Type 缺失/非法 →「不支持的图片存储类型」；image 盘仅 image/jpeg|jpg|png|gif、videos 盘仅 video/mp4；"
							+ ">50MB → i18n「图片上传最大为50M」；存储写入失败（含 qiniu/cosv5 put 未实现）/token.key 缺失 →「上传失败」；未知驱动 →「请选择正确的存储系统！」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 image_url = 对象键 token.key（非完整 URL）。"
							+ "副作用：文件字节写入存储（local/oss/aws）；无写库。"
							+ "@Activated(espier.localimage.upload) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.uploade_image",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "上传图片 multipart 入参（遗留路由；images 文件 part 必填；filetype/group 可选；newfilename 被忽略）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = EspierUploadeImageBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 image_url（对象键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请上传图片 / 未登录 / 无法获取公司ID /"
								+ " 不支持的文件存储类型{t} / 不支持的文件存储类型file / 不支持的图片存储类型{mime} / 图片上传最大为50M / 上传失败 / 请选择正确的存储系统！）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierLocalImageUploadSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierLocalImageUploadActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "上传成功（data.image_url 为对象键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"image_url\":\"image/1/2026/12/01/abc123test.png\"}}"),
									@ExampleObject(
											name = "fail-no-file",
											summary = "images 缺失（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"请上传图片\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-storage",
											summary = "存储写入失败（含 qiniu/cosv5 驱动；嵌入 422）",
											value = "{\"data\":{\"message\":\"上传失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.localimage.upload】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；multipart 解析异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.localimage.upload")
	@PostMapping(value = "/uploade_image", name = "上传图片")
	@SuppressWarnings("unused")
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadeImage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "images", required = false) MultipartFile images,
			@Parameter(hidden = true) @RequestParam(value = "filetype", required = false) String fileType,
			@Parameter(hidden = true) @RequestParam(value = "group", required = false) String group,
			@Parameter(hidden = true) @RequestParam(value = "newfilename", required = false) String newFilename) {
		Map<String, Object> map = FlexibleHttpServletParameterMap.toObjectMap(request);
		String effectiveFileType = resolveEspierFileTypeForUploade(map);
		String effectiveGroup = resolveEspierGroup(map);
		return respondEspierImageUrl(request, images, effectiveFileType, effectiveGroup);
	}

	@Operation(
			summary = "添加图片分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id/operator_type/operator_id/merchant_id 由 JWT 注入"
							+ "（company_id 缺失 → 422「未登录」/「无法获取公司ID」；supplier → supplier_id=operator_id，merchant → merchant_id=JWT merchant_id）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖；company_id 键被忽略）。"
							+ "**创建或更新双语义**：image_cat_id 非 0 → 更新模式（行按 id+company_id+parent_id 过滤，键缺失按 IS NULL；不存在 → 422「分类Id为{id}不存在」）；"
							+ "0/缺失 → 新建（非 0 parent_id 的父分类必须存在，否则 422「父分类id为{id}不存在」；path=父path+父id+\",\"，顶级 \",\"）。"
							+ "image_cat_name 必填 ≤20 字符；parent_id 可选有限整数（禁小数）；sort 可选严格整数（仅非 0 生效，新建缺省 0）；image_type 仅新建读取。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为分类记录（12 键）。"
							+ "副作用：INSERT 或 UPDATE espier_uploadimages_cat。"
							+ "@Activated(espier.image.cat.edit) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.image.cat.edit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "添加/更新图片分类入参（@FlexibleBody；image_cat_name 必填；image_cat_id 非 0 走更新）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierImageCatEditBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "create",
														summary = "新建顶级分类",
														value = "{\"image_cat_name\":\"商品图\",\"parent_id\":0,\"image_type\":\"item\",\"sort\":1}"),
												@ExampleObject(
														name = "update",
														summary = "更新分类（image_cat_id 非 0）",
														value = "{\"image_cat_id\":1,\"image_cat_name\":\"商品主图\",\"parent_id\":0}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为分类记录（12 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 文件夹名称必填 /"
								+ " 文件夹名称不能超过20个字符 / 父级分类格式不正确 / 排序必须是整数 / 分类ID格式不正确 / 分类Id为{id}不存在 / 父分类id为{id}不存在）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierImageCatEditSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierImageCatEditActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 为分类记录 12 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"image_cat_id\":1,\"company_id\":1,"
															+ "\"image_cat_name\":\"商品图\",\"parent_id\":0,\"image_type\":\"item\",\"path\":\",\","
															+ "\"sort\":1,\"created\":1700000000,\"updated\":1700000000,"
															+ "\"supplier_id\":0,\"distributor_id\":0,\"merchant_id\":0}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "更新目标分类不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"分类Id为1不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "分类名称校验失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"文件夹名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.image.cat.edit】\","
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
	@Activated(routeAlias = "espier.image.cat.edit")
	@PostMapping(value = "/image/cat", name = "添加图片分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> editImageCat(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		merged.remove("company_id");

		@SuppressWarnings("unchecked")
		Map<String, Object> user = (Map<String, Object>) request.getAttribute(
				OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(user.get("operator_type"));
		Long operatorId = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("operator_id"));
		Long merchantIdFromJwt = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("merchant_id"));
		long merchantIdArg = merchantIdFromJwt == null ? 0L : merchantIdFromJwt;

		Map<String, Object> resultMap = uploadImagesService.editImageCat(
				companyId, operatorType, operatorId, merchantIdArg, merged);
		return ResponseEntity.ok(ApiResult.ok(resultMap));
	}

	@Operation(
			summary = "获取分类的子类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id/operator_type/operator_id/merchant_id 由 JWT 注入"
							+ "（company_id 缺失 → 422「未登录」/「无法获取公司ID」；supplier → supplier_id=operator_id，merchant → merchant_id=JWT merchant_id）。"
							+ "query 参数：image_cat_id 父分类过滤（缺失/空/\"0\" → 顶级 parent_id=0；数字按 BigDecimal 截断小数；非数字原样 SQL 匹配，不报错）；"
							+ "distributor_id 店铺过滤（**缺失/空白 → 回退 JWT distributor_id**；宽松 long 解析，非法 → 0）。"
							+ "Accept-Language 决定 image_cat_name 多语言切片。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count + list（分类行 12 键；"
							+ "**list 固定取 created DESC 第 1 页 100 条**，total_count 可大于 list 长度）。"
							+ "副作用：只读查询 + 多语言读合并。"
							+ "@Activated(espier.image.cat.children) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.image.cat.children")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count + list（分类行 12 键，前 100 条）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierImageCatChildrenSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierImageCatChildrenActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "子类列表成功（data.total_count + list）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"image_cat_id\":2,\"company_id\":1,\"image_cat_name\":\"子分类\",\"parent_id\":1,"
															+ "\"image_type\":\"item\",\"path\":\",1,\",\"sort\":0,\"created\":1700000000,"
															+ "\"updated\":1700000000,\"supplier_id\":0,\"distributor_id\":0,\"merchant_id\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无子分类（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.image.cat.children】\","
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
	@Activated(routeAlias = "espier.image.cat.children")
	@GetMapping(value = "/image/cat/children", name = "获取分类的子类")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCatChildren(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "父分类 ID 过滤（缺失/空/\"0\" → 顶级 parent_id=0；数字截断小数；非数字原样 SQL 匹配）",
					example = "1", schema = @Schema(type = "string"))
					@RequestParam(value = "image_cat_id", required = false) String imageCatId,
			@Parameter(description = "店铺 ID 过滤（缺失/空白 → 回退 JWT distributor_id；宽松 long 解析，非法 → 0）",
					example = "0", schema = @Schema(type = "string"))
					@RequestParam(value = "distributor_id", required = false) String distributorId) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);

		@SuppressWarnings("unchecked")
		Map<String, Object> user = (Map<String, Object>) request.getAttribute(
				OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(user.get("operator_type"));
		Long operatorId = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("operator_id"));
		Long merchantIdFromJwt = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("merchant_id"));

		String effectiveDistributorId = distributorId;
		if (effectiveDistributorId == null || effectiveDistributorId.isBlank()) {
			Object jwtDistributorId = user.get("distributor_id");
			if (jwtDistributorId != null) {
				effectiveDistributorId = String.valueOf(jwtDistributorId);
			}
		}

		String acceptLang = RequestLangTag.current(langueProperties);
		Map<String, Object> data = uploadImagesService.getCatChildren(
				companyId,
				operatorType,
				operatorId,
				merchantIdFromJwt == null ? 0L : merchantIdFromJwt,
				imageCatId,
				effectiveDistributorId,
				acceptLang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取分类详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "path 参数 image_cat_id 定位分类；Accept-Language 决定 image_cat_name 多语言切片。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：命中为分类记录对象（12 键，parent_id null 归 0）；"
							+ "id 空白/含小数/非数字/溢出/分类不存在 → **[]（空数组，非错误）**。"
							+ "副作用：只读查询 + 多语言读合并。"
							+ "@Activated(espier.image.cat.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.image.cat.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为分类记录对象（12 键）或 []（id 无效/不存在）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierImageCatInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierImageCatInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中分类（data 为记录对象 12 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"image_cat_id\":1,\"company_id\":1,"
															+ "\"image_cat_name\":\"商品图\",\"parent_id\":0,\"image_type\":\"item\",\"path\":\",\","
															+ "\"sort\":1,\"created\":1700000000,\"updated\":1700000000,"
															+ "\"supplier_id\":0,\"distributor_id\":0,\"merchant_id\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "id 无效或分类不存在（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.image.cat.info】\","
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
	@Activated(routeAlias = "espier.image.cat.info")
	@GetMapping(value = "/image/cat/{image_cat_id}", name = "获取分类详情")
	public ResponseEntity<ApiResult<Object>> getCatInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "分类主键 ID（整数字面量；空白/含小数/非数字/溢出/不存在 → data=[]）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("image_cat_id") String imageCatId) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		String acceptLang = RequestLangTag.current(langueProperties);
		Object data = uploadImagesService.getCatInfo(companyId, imageCatId, acceptLang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除图片分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "path 参数 image_cat_id 定位分类（字符串原样参与 SQL 匹配）。"
							+ "**@FlexibleBody body 签名存在但本方法不读取任何 body 键**（参数 hidden，无 requestBody）。"
							+ "有子分类 → 422「请先删除子文件夹」；分类下存在未失效图片 → 422「该文件夹下存在图片，不能删除」；"
							+ "行不存在/删除 0 行 → 422「删除的数据不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：删除多语言切片（按配置语言列表）+ DELETE espier_uploadimages_cat 行（事务）。"
							+ "@Activated(espier.image.cat.del) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.image.cat.del")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 请先删除子文件夹 /"
								+ " 该文件夹下存在图片，不能删除 / 删除的数据不存在）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierImageCatDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierImageCatDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-children",
											summary = "存在子分类（嵌入 422）",
											value = "{\"data\":{\"message\":\"请先删除子文件夹\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-images",
											summary = "分类下存在图片（嵌入 422）",
											value = "{\"data\":{\"message\":\"该文件夹下存在图片，不能删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.image.cat.del】\","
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
	@Activated(routeAlias = "espier.image.cat.del")
	@DeleteMapping(
			value = "/image/cat/{image_cat_id}",
			name = "删除图片分类",
			produces = MediaType.APPLICATION_JSON_VALUE)
	@SuppressWarnings("unused")
	public ResponseEntity<ApiResult<Map<String, Object>>> delImgCat(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "分类主键 ID（字符串原样参与 SQL 匹配；行不存在 → 422「删除的数据不存在」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("image_cat_id") String imageCatId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		String path = imageCatId == null ? "" : imageCatId;
		Map<String, Object> resultMap = uploadImagesService.delImgCat(companyId, path);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(resultMap));
	}

	@Operation(
			summary = "保存图片",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id/operator_type/operator_id/merchant_id 由 JWT 注入"
							+ "（company_id 缺失 → 422「未登录」/「无法获取公司ID」；supplier → supplier_id=operator_id，merchant → merchant_id=JWT merchant_id）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖；company_id 键被忽略）："
							+ "image_name 必填 ≤100 字符；storage 必填（image/videos）；image_url 必填（不含域名的存储 key，由上传接口预先返回）；"
							+ "image_type 可选 ≤20 字符（item/aftersales，缺省输出 item）；image_cat_id 可选 long（非法 → 422「图片分类ID格式不正确」）；"
							+ "image_full_url 可选原样入库；distributor_id 宽松解析（非法 → 0）。多条校验错误以「，」拼接 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为新建图片记录（16 键；brief 固定空串、disabled 固定 0；"
							+ "image_full_url 与 url 均为服务端按 image_url 解析的公网 URL，非入参原值）。"
							+ "副作用：INSERT espier_uploadimages（仅保存记录，不上传文件）。"
							+ "@Activated(espier.image.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.image.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "保存图片入参（@FlexibleBody；image_name/storage/image_url 必填，其余可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierImageSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"image_name\":\"商品主图\",\"storage\":\"image\","
																			+ "\"image_url\":\"1/2026/12/01/abc123.jpg\",\"image_type\":\"item\","
																			+ "\"image_cat_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为新建图片记录（16 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 图片名称不能为空 /"
								+ " 图片名称不能超过100个字符 / 存储引擎不能为空 / 图片地址不能为空 / 图片类型不能超过20个字符 / 图片分类ID格式不正确；多条以「，」拼接）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierImageSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierImageSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 为新建图片记录 16 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"image_id\":1,\"company_id\":1,"
															+ "\"storage\":\"image\",\"image_name\":\"商品主图\",\"brief\":\"\","
															+ "\"image_cat_id\":1,\"image_type\":\"item\",\"image_url\":\"1/2026/12/01/abc123.jpg\","
															+ "\"disabled\":0,\"distributor_id\":0,\"created\":1700000000,\"updated\":1700000000,"
															+ "\"supplier_id\":0,\"merchant_id\":0,"
															+ "\"image_full_url\":\"https://cdn.example.com/1/2026/12/01/abc123.jpg\","
															+ "\"url\":\"https://cdn.example.com/1/2026/12/01/abc123.jpg\"}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "校验失败（嵌入 422，多条以「，」拼接）",
											value = "{\"data\":{\"message\":\"图片名称不能为空，图片地址不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.image.save】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/存储异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.image.save")
	@PostMapping(value = "/image", name = "保存图片")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveImage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		merged.remove("company_id");

		@SuppressWarnings("unchecked")
		Map<String, Object> user = (Map<String, Object>) request.getAttribute(
				OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(user.get("operator_type"));
		Long operatorId = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("operator_id"));
		Long merchantIdFromJwt = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("merchant_id"));
		long merchantIdArg = merchantIdFromJwt == null ? 0L : merchantIdFromJwt;

		Map<String, Object> resultMap =
				uploadImagesService.saveImage(request, companyId, operatorType, operatorId, merchantIdArg, merged);
		return ResponseEntity.ok(ApiResult.ok(resultMap));
	}

	@Operation(
			summary = "获取图片列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id/operator_type/operator_id/merchant_id 由 JWT 注入"
							+ "（company_id 缺失 → 422「未登录」/「无法获取公司ID」；supplier → supplier_id=operator_id，merchant → merchant_id=JWT merchant_id）。"
							+ "query 参数（经 request 读取，均可选）：storage 存储引擎过滤（缺省 image；videos 走视频盘 URL）；"
							+ "distributor_id 店铺过滤（宽松解析非法 → 0）；disabled truthy（非 0/非空/true）→ 仅失效行，否则仅未失效行；"
							+ "image_name truthy 时精确匹配；image_cat_id 分类过滤（\"0\" → 未分类；数字精确匹配；小数/非法 → 忽略条件；Boolean/0/空白 → 不过滤）；"
							+ "page 缺省 1、pageSize 缺省 20（整数字面量，非法/小数回退缺省；**pageSize=0 → list=[] 但 total_count 仍计数**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count + list（图片行 16 键；created DESC, image_id DESC；"
							+ "image_full_url/url 为按 storage 盘解析的公网 URL）。"
							+ "副作用：只读分页查询。"
							+ "@Activated(espier.image.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.image.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count + list（图片行 16 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierImageListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierImageListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data.total_count + list）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"image_id\":1,\"company_id\":1,\"storage\":\"image\",\"image_name\":\"商品主图\",\"brief\":\"\","
															+ "\"image_cat_id\":1,\"image_type\":\"item\",\"image_url\":\"1/2026/12/01/abc123.jpg\","
															+ "\"disabled\":0,\"distributor_id\":0,\"created\":1700000000,\"updated\":1700000000,"
															+ "\"supplier_id\":0,\"merchant_id\":0,"
															+ "\"image_full_url\":\"https://cdn.example.com/1/2026/12/01/abc123.jpg\","
															+ "\"url\":\"https://cdn.example.com/1/2026/12/01/abc123.jpg\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.image.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "storage", required = false,
			description = "存储引擎过滤（缺省 image；videos 走视频盘 URL）",
			schema = @Schema(type = "string", defaultValue = "image"), example = "image")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID 过滤（宽松 long 解析：null/空白/非法 → 0）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "disabled", required = false,
			description = "失效过滤（truthy：非 0 数字/非空非\"0\"字符串/true → 仅失效行；否则仅未失效行）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "image_name", required = false,
			description = "图片名称过滤（truthy 时按原值精确匹配）",
			schema = @Schema(type = "string"), example = "商品主图")
	@Parameter(in = ParameterIn.QUERY, name = "image_cat_id", required = false,
			description = "分类 ID 过滤（\"0\" → 未分类；数字精确匹配；小数/非法 → 忽略条件；Boolean/数字 0/空白 → 不过滤）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（整数字面量；缺失/非法/小数 → 缺省 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（整数字面量；缺失/非法/小数 → 缺省 20；0 → list=[] 但 total_count 仍计数）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Activated(routeAlias = "espier.image.list")
	@GetMapping(value = "/images", name = "获取图片列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getImageList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		Map<String, Object> queryMap = FlexibleHttpServletParameterMap.toObjectMap(request);

		@SuppressWarnings("unchecked")
		Map<String, Object> user = (Map<String, Object>) request.getAttribute(
				OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(user.get("operator_type"));
		Long operatorId = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("operator_id"));
		Long merchantIdFromJwt = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("merchant_id"));
		long merchantIdArg = merchantIdFromJwt == null ? 0L : merchantIdFromJwt;

		Map<String, Object> data = uploadImagesService.getImageList(
				request, companyId, operatorType, operatorId, merchantIdArg, queryMap);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除图片",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "image_id 必填（逗号分隔多 id；trim 后空/\"0\" → 422「请选择要删除的图片」；段数 >100 → 422「单次最多删除100个图片」；"
							+ "段值原样参与 SQL IN 匹配，无逐段数字校验）。"
							+ "**软删除**：UPDATE disabled=true（不物理删除、不删存储文件）；0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：UPDATE espier_uploadimages（事务）。"
							+ "@Activated(espier.image.del) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.image.del",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "删除图片入参（@FlexibleBody；image_id 必填，逗号分隔 ≤100 段）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierImageDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"image_id\":\"1,2,3\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 请选择要删除的图片 /"
								+ " 单次最多删除100个图片 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierImageDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierImageDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "超出单次上限（嵌入 422）",
											value = "{\"data\":{\"message\":\"单次最多删除100个图片\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "无匹配行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.image.del】\","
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
	@Activated(routeAlias = "espier.image.del")
	@DeleteMapping(value = "/images", name = "删除图片")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteImage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String imageId = EspierAdminJwtControllerSupport.optionalTrimmedString(merged.get("image_id"));
		uploadImagesService.deleteImage(companyId, imageId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "移动图片到指定分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖；company_id 键被忽略）："
							+ "image_cat_id 必填（有限整数禁小数；0=移动到未分类；非 0 分类必须存在，否则 422「被移动到的图片类型分类不存在」）；"
							+ "image_id 必填（逗号分隔多 id，逐段有限整数禁小数，空段跳过；多条校验错误以「，」拼接 422）。"
							+ "仅移动未失效图片，**固定取前 100 条**；无匹配 → 422「被移动图片不存在」；已在目标分类的图片幂等跳过。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：逐行 UPDATE espier_uploadimages 的 image_cat_id + updated。"
							+ "@Activated(espier.image.move.cat) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.image.move.cat",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "移动图片到指定分类入参（@FlexibleBody；image_cat_id/image_id 均必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierImageMoveCatBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"image_cat_id\":1,\"image_id\":\"1,2,3\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（全部已在目标分类也幂等 true）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 图片分类必填 /"
								+ " 图片分类ID格式不正确 / 图片id必填 / 图片ID格式不正确 / 被移动到的图片类型分类不存在 / 被移动图片不存在 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierImageMoveCatSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierImageMoveCatActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "移动成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-cat",
											summary = "目标分类不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"被移动到的图片类型分类不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-images",
											summary = "被移动图片不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"被移动图片不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.image.move.cat】\","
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
	@Activated(routeAlias = "espier.image.move.cat")
	@PostMapping(value = "/image/movecat", name = "移动图片到指定分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> moveImageCat(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		merged.remove("company_id");

		uploadImagesService.moveImageCat(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "上传本地图片",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），非请求字段。"
							+ "multipart/form-data：images 文件 part + query/form 字段 filetype/group（toObjectMap 读取，无 JSON body 通道；方法绑定的 filetype/group 参数实际未用）。"
							+ "filetype trim 后 null/\"0\" → image；**校验全部 ResourceException → HTTP 仍 200 + data.status_code=422**（与 /oss_upload 的 400 嵌入不同）："
							+ "images 缺失 →「请上传图片」；filetype 不在 {file,image,videos} →「不支持的文件存储类型{t}」；**file 盘恒拒** →「不支持的文件存储类型file」；"
							+ "Content-Type 缺失/非法 →「不支持的图片存储类型」；image 盘仅 image/jpeg|jpg|png|gif、videos 盘仅 video/mp4（否则「不支持的图片存储类型{mime}」）；"
							+ ">50MB → i18n「图片上传最大为50M」；存储写入失败（含 qiniu/cosv5 put 未实现）/token.key 缺失 →「上传失败」；未知驱动 →「请选择正确的存储系统！」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 image_url = 对象键 token.key（非完整 URL）："
							+ "[projectName/]{fileType}/{companyId}/{yyyy/MM/dd}/[group/]{md5(时间)}{basename}；basename 为原始文件名（未以 .MIME子类型 结尾时补一次），不再追加扩展名。"
							+ "副作用：文件字节写入存储（local/oss/aws）；无写库。"
							+ "@Activated(espier.localimage.upload) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.localimage.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "上传本地图片 multipart 入参（images 文件 part 必填；filetype/group 可选；实际可上传盘为 image/videos）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = EspierLocalImageUploadBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 image_url（对象键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请上传图片 / 未登录 / 无法获取公司ID /"
								+ " 不支持的文件存储类型{t} / 不支持的文件存储类型file / 不支持的图片存储类型{mime} / 图片上传最大为50M / 上传失败 / 请选择正确的存储系统！）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierLocalImageUploadSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierLocalImageUploadActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "上传成功（data.image_url 为对象键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"image_url\":\"image/1/2026/12/01/abc123test.png\"}}"),
									@ExampleObject(
											name = "fail-no-file",
											summary = "images 缺失（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"请上传图片\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-mime",
											summary = "Content-Type 非允许子类型（嵌入 422）",
											value = "{\"data\":{\"message\":\"不支持的图片存储类型image/webp\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-storage",
											summary = "存储写入失败（含 qiniu/cosv5 驱动；嵌入 422）",
											value = "{\"data\":{\"message\":\"上传失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.localimage.upload】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；multipart 解析异常等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.localimage.upload")
	@PostMapping(value = "/upload_localimage", name = "上传本地图片")
	@SuppressWarnings("unused")
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadLocalImage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "images", required = false) MultipartFile images,
			@Parameter(hidden = true) @RequestParam(value = "filetype", required = false) String fileType,
			@Parameter(hidden = true) @RequestParam(value = "group", required = false) String group) {
		Map<String, Object> map = FlexibleHttpServletParameterMap.toObjectMap(request);
		String effectiveFileType = resolveEspierFileTypeForUploade(map);
		String effectiveGroup = resolveEspierGroup(map);
		return respondEspierImageUrl(request, images, effectiveFileType, effectiveGroup);
	}

	private static String resolveEspierFileTypeForUploade(Map<String, Object> parameterMap) {
		String raw = EspierAdminJwtControllerSupport.optionalTrimmedString(parameterMap.get("filetype"));
		if (raw == null || "0".equals(raw)) {
			return "image";
		}
		return raw;
	}

	private static String resolveEspierGroup(Map<String, Object> parameterMap) {
		return EspierAdminJwtControllerSupport.optionalTrimmedString(parameterMap.get("group"));
	}

	private ResponseEntity<ApiResult<Map<String, Object>>> respondEspierImageUrl(
			HttpServletRequest request,
			MultipartFile images,
			String effectiveFileType,
			String group) {
		if (images == null) {
			throw new ResourceException("请上传图片");
		}
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		Map<String, Object> result = fileStorageService.uploadeImage(effectiveFileType, companyId, group, images);
		Object tokenObj = result.get("token");
		if (tokenObj == null || !(tokenObj instanceof Map)) {
			throw new ResourceException("上传失败");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> token = (Map<String, Object>) tokenObj;
		Object keyObj = token.get("key");
		if (!(keyObj instanceof String)) {
			throw new ResourceException("上传失败");
		}
		String imageUrl = (String) keyObj;
		if (imageUrl.isBlank()) {
			throw new ResourceException("上传失败");
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("image_url", imageUrl)));
	}

}
