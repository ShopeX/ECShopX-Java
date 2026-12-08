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

package cn.shopex.ecshopx.wechat.api.open;

import cn.shopex.ecshopx.wechat.api.open.doc.WechatOpenCallbackServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.open.doc.WechatOpenWxappQrcodeFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.service.WxappLegacyQrcodePngService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 对齐 PHP {@code GET /wechatAuth/wxapp/qrcode.png}（web.php）。 */
@Tag(name = "微信-小程序码", description = "小程序码 PNG（canonical 公开路由）")
@RestController
@RequestMapping("/wechatAuth/wxapp")
public class WxappLegacyQrcodeController {

	private final WxappLegacyQrcodePngService wxappLegacyQrcodePngService;

	public WxappLegacyQrcodeController(WxappLegacyQrcodePngService wxappLegacyQrcodePngService) {
		this.wxappLegacyQrcodePngService = wxappLegacyQrcodePngService;
	}

	@Operation(
			summary = "获取小程序码PNG",
			description =
					"鉴权面：**公开端点**（`/wechatAuth/**` 被 OperatorJwtAuthenticationFilter 放行）；"
							+ "`api.open` 包不属任何分组，仅出现在默认规格 `/v3/api-docs`。**这是 canonical 路由**"
							+ "（另有 H5 兼容路径 /api/v1/h5app/wxapp/wechatAuth/wxapp/qrcode.png，同一服务）。"
							+ "**响应是 image/png 二进制**，不是 JSON 信封。"
							+ "**本控制器无 @DingoResponse**：业务失败是**真实 HTTP 422 的标准 ApiResult {code,msg}**"
							+ "（与 H5 兼容路径的「HTTP 200 + Dingo 信封」不同）。"
							+ "**company_id 必填**（query，非数字/≤0 → 422「参数错误」）。"
							+ "**appid 直传优先**；未传则用 temp_name（缺省 yykweishop）+ company_id 查授权 appid"
							+ "（查无 → 422「没有绑定小程序」）。"
							+ "**page 选择**：id 非空白且**未传 page 参数** → pages/goodsdetail；"
							+ "否则 page 非空白取其 trim 值（**去前导 /**），缺省 pages/index。"
							+ "**scene 恒为 share_id={生成的 shareId}**：query 参数（**排除 appname/appsecret/appid/"
							+ "company_id/temp_name/page**，丢弃空串/undefined/0 值，**distributor_id 改名 dtid**，已有 dtid 不覆盖）"
							+ "写入 Redis 后调微信 getwxacodeunlimit。"
							+ "微信 errcode=41030 → 422「小程序页面尚未发布或未通过审核」；其它错误码透传 errmsg。"
							+ "**副作用**：**写 Redis share_id 映射** + 调用微信接口。",
			operationId = "wechatAuth.wxapp.qrcode.png",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = true,
						description = "公司 ID（**必填**；非数字/≤0 → 真实 422「参数错误」；也用于拼 Redis 键）",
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
						description = "商品 ID（非空白且未传 page 时切商品详情页；作为 scene 参数写入 Redis）",
						example = "3001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（**写入 scene 时改名 dtid**；已有 dtid 时不覆盖）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "dtid", required = false,
						description = "门店导购关联 ID（直接作为 scene 参数）",
						example = "34", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "uid", required = false,
						description = "会员 ID（**任意其它 query 键同样被收集**；空串/undefined/0 值会被丢弃）",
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
						"**真实 HTTP 422**（标准 ApiResult {code,msg}，本控制器无 @DingoResponse）："
								+ "参数错误 / 没有绑定小程序 / 微信调用类错误。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatOpenWxappQrcodeFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-param",
											value = "{\"code\":422,\"msg\":\"参数错误\"}"),
									@ExampleObject(
											name = "fail-unbound",
											value = "{\"code\":422,\"msg\":\"没有绑定小程序\"}"),
									@ExampleObject(
											name = "fail-page-unpublished",
											value = "{\"code\":422,\"msg\":\"小程序页面尚未发布或未通过审核\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatOpenCallbackServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/qrcode.png", name = "获取小程序码PNG", produces = MediaType.IMAGE_PNG_VALUE)
	public ResponseEntity<byte[]> getQrcodePng(@Parameter(hidden = true) HttpServletRequest request) {
		byte[] png = wxappLegacyQrcodePngService.generateQrcodePng(request);
		return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(png);
	}
}
