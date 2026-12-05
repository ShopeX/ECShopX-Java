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

package cn.shopex.ecshopx.espier.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.espier.service.front.FrontWxappEspierUploadImageService;
import cn.shopex.ecshopx.espier.storage.FileStorageService;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOssUploadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontOssUploadBodyDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUploadTokenSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUploadImageBodyDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUploadImageSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontLocalUploadBodyDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontLocalUploadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontParam400EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontBizFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-文件上传", description = "图片上传凭证/OSS 直传/本地上传（espier upload front）")
@RestController("espierFrontV1UploadFile")
@RequestMapping("/api/v1/h5app")
public class UploadFileController {

	private final FileStorageService fileStorageService;
	private final FrontWxappEspierUploadImageService uploadImageService;

	public UploadFileController(
			FileStorageService fileStorageService,
			FrontWxappEspierUploadImageService uploadImageService) {
		this.fileStorageService = fileStorageService;
		this.uploadImageService = uploadImageService;
	}

	@Operation(
			summary = "图片上传凭证",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；方法内 company 属性与 claims.company_id 均缺失/≤0 → 真实 401（unauthorized=true → Dingo 401001）。user_id 缺失回落 0（日配额按 userId=0 计）。"
					+ "filetype 必填白名单 file/image/videos（trim；缺失/非法 → 嵌入 422 不支持的文件存储类型{原值}）；filename/group trim 空白归一 null；COS 驱动下 filename 非空白须含有效扩展名（否则嵌入 400 文件名必须包含有效的扩展名）。"
					+ "**副作用（先于校验）**：Redis uploadImageNum:{companyId}:{userId} 日计数 +1（TTL 86400s；上限 USER_UPLOAD_IMAGE_NUM 缺省 10 → 超限嵌入 422 今日图片上传超过限制）。"
					+ "成功 data 恒 2 键 driver/token（token 五形态 local/oss/aws/qiniu/cosv5，复用 admin 凭证嵌套 schema；仅生成凭证不写入，qiniu/cosv5 也可成功）；未知驱动 → 嵌入 400 请选择正确的存储系统！。",
			operationId = "h5app.wxapp.espier.image.upload.token",
			parameters = {
				@Parameter(name = "filename", in = ParameterIn.QUERY,
						description = "文件名（可选；空白归一 null → key 用 UUID；COS 驱动非空白须含扩展名）", example = "photo.png", schema = @Schema(type = "string")),
				@Parameter(name = "group", in = ParameterIn.QUERY,
						description = "分组（可选；非空进对象键路径段）", example = "avatar", schema = @Schema(type = "string")),
				@Parameter(name = "filetype", in = ParameterIn.QUERY, required = true,
						description = "存储类型（必填白名单 file/image/videos；非法 → 嵌入 422）", example = "image", schema = @Schema(type = "string", allowableValues = {"file", "image", "videos"}))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={driver,token}（五驱动形态）。业务失败同 200：嵌入 422（日配额/filetype）或嵌入 400（COS 扩展名/未知驱动），无 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierFrontUploadTokenSuccessEnvelopeDoc.class,
													EspierFrontBizFailEnvelopeDoc.class,
													EspierFrontParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-local",
											summary = "local 驱动（domain/key）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"driver\":\"local\",\"token\":{\"domain\":\"https://cdn.example.com/\",\"key\":\"image/11/2026/12/05/avatar/5f2b9c3a1e7d4f6a8b0c2d4e6f8a0b1cphoto.png\"}}}"),
									@ExampleObject(
											name = "fail-quota",
											summary = "日配额超限（嵌入 422）",
											value = "{\"data\":{\"message\":\"今日图片上传超过限制\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-filetype",
											summary = "filetype 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"不支持的文件存储类型audio\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内公司解析失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/espier/image_upload_token", name = "图片上传凭证")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPicUploadToken(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "filename", required = false) String filename,
			@Parameter(hidden = true) @RequestParam(value = "group", required = false) String group,
			@Parameter(hidden = true) @RequestParam(value = "filetype", required = false) String filetype) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = parsePositiveLongOrZero(claims.get("user_id"));
		String normalizedFilename = normalizeScalarFormField(filename);
		String normalizedGroup = normalizeScalarFormField(group);
		String normalizedFiletype = normalizeScalarFormField(filetype);
		Map<String, Object> data = uploadImageService.getPicUploadToken(
				companyId, userId, normalizedFilename, normalizedGroup, normalizedFiletype);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "上传OSS图片",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；方法内 company 属性与 claims.company_id 均缺失/≤0 → 真实 401（unauthorized=true → Dingo 401001）。"
					+ "multipart/form-data：file part 必填（缺 → 嵌入 400 请上传文件数据；空 → 上传文件内容为空）+ form 字段 filename/group（trim 空白归一 null）。fileType 恒 image。"
					+ "校验（嵌入 400）：Content-Type 缺失/非 image/* → mineType错误 / 上传文件只支持image格式；>50MB → 上传文件大小超出限制。"
					+ "写入失败（qiniu/cosv5 驱动 put 未实现或存储异常）→ 嵌入 422 上传失败。"
					+ "成功 data 恒 2 键 driver/token（复用 admin EspierOssUploadSuccessEnvelope：local {domain,key} / oss 7 键 web post 凭证 / aws {domain,key,url}）。"
					+ "对象键 [project/]image/{companyId}/{yyyy/MM/dd}/[group/]{md5(时间)}{filename|UUID}（local 恒 .png 后缀，其余取上传扩展名）。副作用：文件字节写入存储，无写库。",
			operationId = "h5app.wxapp.espier.image.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "multipart 请求（file part 必填 + filename/group form 字段）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = EspierFrontOssUploadBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={driver,token}（local/oss/aws 三形态）。业务失败同 200：嵌入 400（file/MIME/大小文案）或嵌入 422（上传失败），无 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierOssUploadSuccessEnvelopeDoc.class,
													EspierFrontParam400EnvelopeDoc.class,
													EspierFrontBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-local",
											summary = "local 驱动（domain/key）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"driver\":\"local\",\"token\":{\"domain\":\"https://cdn.example.com/\",\"key\":\"image/11/2026/12/05/5f2b9c3a1e7d4f6a8b0c2d4e6f8a0b1cphoto.png\"}}}"),
									@ExampleObject(
											name = "fail-no-file",
											summary = "缺 file part（嵌入 400）",
											value = "{\"data\":{\"message\":\"请上传文件数据\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-upload",
											summary = "存储写入失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"上传失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内公司解析失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@PostMapping(
			value = "/wxapp/espier/image_upload",
			name = "上传OSS图片",
			consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadOssImage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "file", required = false) MultipartFile file) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		Map<String, Object> merged = FlexibleHttpServletParameterMap.toObjectMap(request);
		String filename = normalizeScalarFormField(merged.get("filename"));
		String group = normalizeScalarFormField(merged.get("group"));
		if (file == null) {
			throw new BadRequestException("请上传文件数据");
		}
		if (file.isEmpty()) {
			throw new BadRequestException("上传文件内容为空", 400);
		}
		Map<String, Object> result = fileStorageService.upload("image", companyId, group, filename, file);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "上传图片",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；方法内 company 属性与 claims.company_id 均缺失/≤0 → 真实 401（unauthorized=true → Dingo 401001）。user_id 缺失回落 0。"
					+ "multipart：仅 file part（MultipartHttpServletRequest.getFile，方法签名无 @RequestParam）；无其他入参。"
					+ "**副作用（先于文件校验）**：Redis uploadImageNum:{companyId}:{userId} 日计数 +1（TTL 86400s；上限 USER_UPLOAD_IMAGE_NUM 缺省 10 → 超限嵌入 422 今日图片上传超过限制）。"
					+ "校验（全嵌入 422）：file 缺 → Upload File Error；>50MB → 图片上传最大为50M；扩展名仅 jpg/jpeg/png → 仅支持jpg，jpeg，png图片的上传；写入失败 → 上传失败。"
					+ "成功 data 恒 1 键 url（image 盘公开 URL；objectKey=[companyId/]yyyy/MM/dd/md5(时间)md5(内容).ext，claims.company_id 真值才带前缀）。文件字节写入 image 盘，无写库。",
			operationId = "h5app.wxapp.espier.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "multipart 请求（仅 file part；jpg/jpeg/png ≤50MB）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = EspierFrontUploadImageBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={url}。业务失败同 200：嵌入 422（日配额/Upload File Error/大小/扩展名/上传失败），无 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierFrontUploadImageSuccessEnvelopeDoc.class,
													EspierFrontBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":\"https://cdn.example.com/11/2026/12/05/9e107d9d372bb6826bd81d3542a419d6e4b0f1a2c3d4e5f6a7b8c9d0e1f2a3b4.png\"}}"),
									@ExampleObject(
											name = "fail-no-file",
											summary = "缺 file part（嵌入 422）",
											value = "{\"data\":{\"message\":\"Upload File Error\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-ext",
											summary = "扩展名非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"仅支持jpg，jpeg，png图片的上传\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内公司解析失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/espier/upload", name = "上传图片")
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadImage(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = parsePositiveLongOrZero(claims.get("user_id"));
		MultipartFile resolvedFile = null;
		if (request instanceof MultipartHttpServletRequest mpr) {
			resolvedFile = mpr.getFile("file");
		}
		Map<String, Object> data = uploadImageService.uploadImage(companyId, userId, claims, resolvedFile);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "本地上传",
			description =
					"鉴权面公开：方法级 @FrontNoAuth 覆盖类级 @FrontAuth（security=[]）。company_id 三级解析：拦截器属性 → claims → **query/form company_id**（正 Long；全缺 → 真实 401 Dingo 401001）。"
					+ "multipart：images part 必填（缺 → 嵌入 400 请上传图片）+ form 字段 filetype（缺省 image；白名单 image/videos）/group。"
					+ "**仅支持 local 存储驱动**（否则嵌入 400 本地上传仅支持本地存储配置）。校验（全嵌入 400）：filetype=file → 不支持的文件存储类型file；Content-Type 缺失/主类型不符/子类型白名单（image: jpeg/jpg/png/gif；videos: mp4）→ 不支持的图片存储类型{ct}；>50MB → 图片上传最大为50M。写入失败 → 嵌入 422 上传失败。"
					+ "成功 data 恒 1 键 image_url（**相对对象键非完整 URL**；local 键尾恒 .png）。副作用：文件字节写入本地磁盘；**无 Redis 日计数**（区别 upload/upload_token）、无写库。",
			operationId = "h5app.wxapp.espier.uploadlocal",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "multipart 请求（images part 必填 + filetype/group/company_id form 字段）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = EspierFrontLocalUploadBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={image_url:相对键}。业务失败同 200：嵌入 400（images/驱动/filetype/MIME/大小）或嵌入 422（上传失败），无 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierFrontLocalUploadSuccessEnvelopeDoc.class,
													EspierFrontParam400EnvelopeDoc.class,
													EspierFrontBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"image_url\":\"image/11/2026/12/05/5f2b9c3a1e7d4f6a8b0c2d4e6f8a0b1cphoto.png.png\"}}"),
									@ExampleObject(
											name = "fail-no-images",
											summary = "缺 images part（嵌入 400）",
											value = "{\"data\":{\"message\":\"请上传图片\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-driver",
											summary = "非 local 驱动（嵌入 400）",
											value = "{\"data\":{\"message\":\"本地上传仅支持本地存储配置\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内三级公司解析全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；携带禁用 JWT → 401002。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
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
	@PostMapping(
			value = "/wxapp/espier/uploadlocal",
			name = "本地上传",
			consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@FrontNoAuth
	@SecurityRequirements
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadeLocalImage(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyIdForFrontNoAuth(request, claims);
		Map<String, Object> merged = FlexibleHttpServletParameterMap.toObjectMap(request);
		String rawFt = normalizeScalarFormField(merged.get("filetype"));
		String fileType = StringUtils.hasText(rawFt) ? rawFt.trim() : "image";
		String group = normalizeScalarFormField(merged.get("group"));
		MultipartFile images = request instanceof MultipartHttpServletRequest mpr ? mpr.getFile("images") : null;
		if (images == null) {
			throw new BadRequestException("请上传图片");
		}
		Map<String, Object> body = uploadImageService.uploadeLocalImage(companyId, fileType, group, images);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	private static String normalizeScalarFormField(Object raw) {
		if (raw == null) {
			return null;
		}
		String s = String.valueOf(raw).trim();
		return s.isEmpty() ? null : s;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long resolveCompanyId(HttpServletRequest request, Map<String, Object> claims) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long fromAttr = parsePositiveLongOrZero(companyAttr);
		if (fromAttr > 0L) {
			return fromAttr;
		}
		long fromClaims = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (fromClaims > 0L) {
			return fromClaims;
		}
		throw new UnauthorizedException("Unable to authenticate user.");
	}

	private static long resolveCompanyIdForFrontNoAuth(HttpServletRequest request, Map<String, Object> claims) {
		long fromAttr = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		if (fromAttr > 0L) {
			return fromAttr;
		}
		long fromClaims = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (fromClaims > 0L) {
			return fromClaims;
		}
		long fromQuery = parsePositiveLongOrZero(FlexibleHttpServletParameterMap.toObjectMap(request).get("company_id"));
		if (fromQuery > 0L) {
			return fromQuery;
		}
		throw new UnauthorizedException("无权访问该API,非法访问！");
	}

	private static long parsePositiveLongOrZero(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s && StringUtils.hasText(s)) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		try {
			return Long.parseLong(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
