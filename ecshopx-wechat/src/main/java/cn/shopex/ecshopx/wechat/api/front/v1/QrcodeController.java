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

package cn.shopex.ecshopx.wechat.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontPcLoginQrcodeBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontPcLoginQrcodeFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontPcQrcodeBodyDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontPcQrcodeFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.front.v1.doc.WechatFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.wechat.service.PcLoginQrcodeService;
import cn.shopex.ecshopx.wechat.service.PcQrcodeService;
import cn.shopex.ecshopx.wechat.service.WxappLegacyQrcodePngService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-小程序码", description = "PC 登录二维码、PC 小程序码与 H5 兼容路径的小程序码 PNG")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RestController("wechatFrontV1Qrcode")
@RequestMapping("/api/v1/h5app/wxapp")
public class QrcodeController {

	private final PcLoginQrcodeService pcLoginQrcodeService;
	private final PcQrcodeService pcQrcodeService;
	private final WxappLegacyQrcodePngService wxappLegacyQrcodePngService;

	public QrcodeController(
			PcLoginQrcodeService pcLoginQrcodeService,
			PcQrcodeService pcQrcodeService,
			WxappLegacyQrcodePngService wxappLegacyQrcodePngService) {
		this.pcLoginQrcodeService = pcLoginQrcodeService;
		this.pcQrcodeService = pcQrcodeService;
		this.wxappLegacyQrcodePngService = wxappLegacyQrcodePngService;
	}

	/**
	 * 小程序端部分版本将 API 根 {@code /api/v1/h5app/wxapp} 与 PHP 相对路径 {@code wechatAuth/wxapp/qrcode.png}
	 * 拼接；canonical 路由为 {@code GET /wechatAuth/wxapp/qrcode.png}（{@link
	 * cn.shopex.ecshopx.wechat.api.open.WxappLegacyQrcodeController}）。
	 */
	@Operation(
			summary = "获取小程序码PNG(H5路径兼容)",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**本端点不走 requireCompanyId**：company_id 直接从 query 取（非数字/≤0 → 嵌入 422「参数错误」）。"
							+ "**响应是 image/png 二进制**（produces=image/png），不是 JSON 信封；失败才回落 Dingo JSON。"
							+ "**appid 直传优先**；未传则用 temp_name（缺省 yykweishop）+ company_id 查授权 appid"
							+ "（查无 → 422「没有绑定小程序」）。"
							+ "**page 选择**：id 非空白且**未传 page 参数** → pages/goodsdetail；"
							+ "否则 page 非空白取其 trim 值（**去掉前导 /**），缺省 pages/index。"
							+ "**scene 恒为 share_id={生成的 shareId}**：把 query 参数（**排除 appname/appsecret/appid/"
							+ "company_id/temp_name/page**，丢弃空串/\"undefined\"/\"0\" 值，**distributor_id 改名为 dtid**）"
							+ "写入 Redis 键 {company_id}_{shareId}（**TTL 30 天**），再调微信 getwxacodeunlimit。"
							+ "微信 errcode=41030 → 422「小程序页面尚未发布或未通过审核」；其它错误码透传 errmsg。"
							+ "**副作用**：**写 Redis share_id 映射** + 调用微信接口。"
							+ "canonical 路由为 GET /wechatAuth/wxapp/qrcode.png，本路径是小程序端拼接兼容。",
			operationId = "h5app.wxapp.wechatauth.qrcode.png",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = true,
						description = "公司 ID（**必填**；非数字/≤0 → 嵌入 422「参数错误」；也用于拼 Redis 键）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序 appid（**直传优先**，不进 scene；未传则按 temp_name 查授权 appid）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "temp_name", required = false,
						description = "模板标识（未传 appid 时用于查授权 appid；缺省 yykweishop；不进 scene）",
						example = "yykweishop", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "小程序页面路径（**传了即优先**，去前导 /；未传且 id 非空白 → pages/goodsdetail；否则 pages/index）",
						example = "pages/index", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "id", required = false,
						description = "商品 ID（非空白且未传 page 时切到商品详情页；作为 scene 参数写入 Redis）",
						example = "3001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（**写入 scene 时改名为 dtid**；已有 dtid 时不覆盖）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "dtid", required = false,
						description = "门店导购关联 ID（直接作为 scene 参数）",
						example = "34", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "uid", required = false,
						description = "会员 ID（**任意其它 query 键同样被收集**；空串/\"undefined\"/\"0\" 值会被丢弃）",
						example = "102", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。**image/png 二进制小程序码**（无 JSON 信封）。",
				content =
						@Content(
								mediaType = "image/png",
								schema = @Schema(type = "string", format = "binary"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"**注意：本端点业务失败实际仍是 HTTP 200 的 Dingo JSON**（类级 resource=DINGO）；本条目仅用于展示失败形状（responseCode 只能填标准 HTTP 码，故借 422 呈现）："
								+ "{data:{message,status_code:422}} —— 参数错误 / 没有绑定小程序 / 微信调用类错误。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontPcLoginQrcodeFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-param",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											value = "{\"data\":{\"message\":\"没有绑定小程序\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(
			value = "/wechatAuth/wxapp/qrcode.png",
			name = "获取小程序码PNG(H5路径兼容)",
			produces = MediaType.IMAGE_PNG_VALUE)
	public ResponseEntity<byte[]> getLegacyWxappQrcodePng(
			@Parameter(hidden = true) HttpServletRequest request) {
		byte[] png = wxappLegacyQrcodePngService.generateQrcodePng(request);
		return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(png);
	}

	@Operation(
			summary = "PC二维码",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 依次取属性 → claims → 请求参数 company_id**，都无 → **真实 401**。无 body。"
							+ "取公司 yykweishop 授权 appid（缺失 → 嵌入 422「没有开通小程序」）；"
							+ "**appid 未绑定到该公司 → 嵌入 400 + 业务码 400001「小程序未绑定，请重新绑定」**。"
							+ "**page 选择**：id 真值（非 null/空串/\"0\"）且 pages 为 null/空串/\"0\" → pages/item/espier-detail；"
							+ "否则 pages 非 null 时**原样使用**（空串会命中微信客户端「小程序码 page 无效」422）；"
							+ "pages 为 null 且 id 非真值 → pages/index。"
							+ "**scene** = cid={company_id} 并按 id/uid/dtid 顺序追加各自真值参数（trim + URL 编码）。"
							+ "**响应为裸 {\"data\":{\"base64Image\":...}}，无 code/msg**（data:image/jpg;base64, 前缀）。"
							+ "微信 errcode=41030 → 422「小程序页面尚未发布或未通过审核」；其它错误码透传 errmsg。"
							+ "**副作用**：调用微信 getwxacodeunlimit；其余只读 DB。",
			operationId = "h5app.wxapp.pcqrcode",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "id", required = false,
						description = "商品/目标 ID（**真值判定：非 null/空串/\"0\"**；真值且 pages 缺省时走商品详情页）",
						example = "3001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "uid", required = false,
						description = "会员 ID（真值时追加到 scene；非真值忽略）",
						example = "102", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "dtid", required = false,
						description = "门店导购关联 ID（真值时追加到 scene；非真值忽略）",
						example = "34", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pages", required = false,
						description = "小程序页面路径（**非 null 即原样使用**，空串会导致「小程序码 page 无效」；"
								+ "缺省且 id 非真值 → pages/index）",
						example = "pages/index", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data:{base64Image}}**。"
								+ "失败同 200：{data:{message,status_code:422}} 或 {data:{message,code:400001,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontPcQrcodeBodyDoc.class,
									WechatFrontPcQrcodeFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"base64Image\":"
															+ "\"data:image/jpg;base64,iVBORw0KGgoAAAANSUhEUgAA\"}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "小程序未绑定（嵌入 400 + 400001）",
											value =
													"{\"data\":{\"message\":\"小程序未绑定，请重新绑定\","
															+ "\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "pages 传空串（嵌入 422）",
											value = "{\"data\":{\"message\":\"小程序码 page 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-wxapp",
											summary = "未开通小程序（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有开通小程序\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/pcqrcode", name = "PC二维码")
	public ResponseEntity<Map<String, Object>> getPcQrcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@org.springframework.web.bind.annotation.RequestParam(name = "id", required = false) String id,
			@org.springframework.web.bind.annotation.RequestParam(name = "uid", required = false) String uid,
			@org.springframework.web.bind.annotation.RequestParam(name = "dtid", required = false) String dtid,
			@org.springframework.web.bind.annotation.RequestParam(name = "pages", required = false) String pages) {
		long companyId = requireCompanyId(request);
		LinkedHashMap<String, Object> data = pcQrcodeService.getPcQrcode(companyId, id, uid, dtid, pages);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	@Operation(
			summary = "PC登录二维码",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 依次取属性 → claims → 请求参数 company_id**，都无 → **真实 401**。"
							+ "**无其它 query、无 body**。"
							+ "取公司 yykweishop 模板的授权 appid（缺失 → 嵌入 422「没有开通小程序」），"
							+ "调微信 **getwxacodeunlimit**（scene=cid={company_id}&t={token}，page=others/pages/auth/index）。"
							+ "**响应为裸 {\"data\":{base64Image,access_token}}，无 code/msg**："
							+ "base64Image 带 **data:image/jpg;base64,** 前缀；access_token 为 Hashids(当前秒,12) 编码的自增序号。"
							+ "微信 errcode=41030 → 422「小程序页面尚未发布或未通过审核」；其它错误码透传微信 errmsg。"
							+ "**副作用**：Redis 自增 member:oauth:login:times:{秒}（TTL 60s）；"
							+ "写 member:oauth:login:{token}={exp,time,status:0}（**TTL 缺省 3720s**，"
							+ "配置 pc-wxcode-login-seconds>0 时 exp/TTL 取该值，否则 exp=now+120）；调用微信接口。",
			operationId = "h5app.wxapp.pcloginqrcode",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（属性与 claims 都缺失时的兜底来源；仍无 → 真实 401）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data:{base64Image,access_token}}**。"
								+ "失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									WechatFrontPcLoginQrcodeBodyDoc.class,
									WechatFrontPcLoginQrcodeFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"base64Image\":\"data:image/jpg;base64,iVBORw0KGgoAAAANSUhEUgAA\","
															+ "\"access_token\":\"aB3dEfGhIjKl\"}}"),
									@ExampleObject(
											name = "fail-no-wxapp",
											summary = "未开通小程序（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有开通小程序\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-page-unpublished",
											summary = "微信 errcode=41030（嵌入 422）",
											value = "{\"data\":{\"message\":\"小程序页面尚未发布或未通过审核\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：属性/claims/参数三处都取不到正整数 company_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；令牌序列化失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/pcloginqrcode", name = "PC登录二维码")
	public ResponseEntity<Map<String, Object>> getPcLoginQrcode(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requireCompanyId(request);
		Map<String, Object> data = pcLoginQrcodeService.getPcLoginQrcode(companyId);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long requireCompanyId(HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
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
