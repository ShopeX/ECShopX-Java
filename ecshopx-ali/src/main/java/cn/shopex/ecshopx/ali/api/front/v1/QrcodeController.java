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

package cn.shopex.ecshopx.ali.api.front.v1;

import cn.shopex.ecshopx.ali.service.h5.H5AlipayMiniQrcodeFacade;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.ali.api.front.v1.doc.AliQrcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.ali.api.front.v1.doc.AliQrcodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.ali.api.front.v1.doc.AliFrontNoAuthUnauthorizedEnvelopeDoc;
import cn.shopex.ecshopx.ali.api.front.v1.doc.AliFrontServerErrorEnvelopeDoc;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@FrontNoAuth
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO_FIXED,
		badRequest = DingoResponse.BadRequestStyle.DINGO_FIXED)
@Tag(name = "H5-支付宝小程序码", description = "支付宝小程序推广码生成（ali qrcode）")
@RestController("aliFrontV1Qrcode")
@RequestMapping("/api/v1/h5app")
public class QrcodeController {

	private final H5AlipayMiniQrcodeFacade h5AlipayMiniQrcodeFacade;

	public QrcodeController(H5AlipayMiniQrcodeFacade h5AlipayMiniQrcodeFacade) {
		this.h5AlipayMiniQrcodeFacade = h5AlipayMiniQrcodeFacade;
	}

	@Operation(
			summary = "支付宝小程序码",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[] 覆盖分组默认 FrontToken）：有效 H5 Bearer JWT 放行（无效 JWT 静"
					+ "默降级匿名）；否则匿名 company_id 解析链（appid query/header → 固定公司配置 → query company_id → Origin 域名），全"
					+ "失败 → 真实 401 **标准 ApiResult {code:401,msg:无权访问该API,非法访问！}**（类级 Dingo 未开 unauthorized，原文透传"
					+ "）。company_id 双用途：拦截器匿名解析 + 业务配置定位（**宽松解析：非数字/≤0 → 0 查配置**）。page 缺省 pages/index（空白同）。cxdi"
					+ "d/dtid/smid/uid/distributor_id 可选推广参数：null/空白/undefined/0 丢弃；**distributor_id 有值且无 dtid "
					+ "→ 归一为 dtid**；写 Redis {company_id原始串}_{uuid32}（TTL 30 天），scene=share_id={uuid}。配置守卫（**类级 "
					+ "DINGO_FIXED：Resource/BadRequest 均嵌入固定 422**）：appid+私钥均空 → 当前账号未配置支付宝小程序；api_sign_method "
					+ "非 key/cert → ApiSignMethod 类型错误。调支付宝 alipay.open.app.qrcode.create：SDK 异常 → 422 异常 msg 或"
					+ "缺省「支付宝小程序码创建失败」；resp null → 支付宝返回为空；code≠10000 → resp.msg 透传；qrCodeUrl 空 → 支付宝未返回小程序码地址。"
					+ "成功 data 恒 1 键 {qr_code_url}。副作用：Redis 分享参数写入 + 支付宝出站调用。",
			operationId = "h5app.alipaymini.qrcode",
			parameters = {
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "公司 id（拦截器匿名解析 + 配置定位；业务侧非数字/≤0 → 0）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "小程序页面路径（缺省 pages/index；空白同）", example = "pages/index", schema = @Schema(type = "string", defaultValue = "pages/index")),
				@Parameter(name = "cxdid", in = ParameterIn.QUERY,
						description = "促销员 id（可选推广参数；空白/undefined/0 丢弃）", schema = @Schema(type = "string")),
				@Parameter(name = "dtid", in = ParameterIn.QUERY,
						description = "门店 id（可选推广参数）", schema = @Schema(type = "string")),
				@Parameter(name = "smid", in = ParameterIn.QUERY,
						description = "导购 id（可选推广参数）", schema = @Schema(type = "string")),
				@Parameter(name = "uid", in = ParameterIn.QUERY,
						description = "分享用户 id（可选推广参数）", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "门店 id（可选；**有值且无 dtid 时归一为 dtid**）", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid（匿名 company_id 解析第一优先；也可 authorizer-appid header）", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={qr_code_url}。失败：data.status_code=422（DINGO_FIXED 固定；配置守卫/支付宝出站文案，动态 msg 可能透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AliQrcodeSuccessEnvelopeDoc.class,
													AliQrcodeBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "小程序码 URL",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"qr_code_url\":\"https://qr.alipay.com/example\"}}"),
									@ExampleObject(
											name = "fail-no-config",
											summary = "未配置支付宝小程序（嵌入固定 422）",
											value = "{\"data\":{\"message\":\"当前账号未配置支付宝小程序\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-alipay",
											summary = "支付宝出站失败（嵌入固定 422；缺省文案或动态 msg）",
											value = "{\"data\":{\"message\":\"支付宝小程序码创建失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontNoAuth 拦截器）：匿名 company_id 解析全失败 → **标准 ApiResult {code:401,msg:无权访问该API,非法访问！}**（类级未开 unauthorized，原文透传；与 adapay Dingo 形态不同）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliFrontNoAuthUnauthorizedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"无权访问该API,非法访问！\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/alipaymini/qrcode.png", name = "支付宝小程序码")
	public ResponseEntity<ApiResult<Map<String, String>>> getQrcode(
			@Parameter(hidden = true) @RequestParam(value = "company_id", required = false) String companyId,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "pages/index") String page,
			@Parameter(hidden = true) @RequestParam(required = false) String cxdid,
			@Parameter(hidden = true) @RequestParam(required = false) String dtid,
			@Parameter(hidden = true) @RequestParam(required = false) String smid,
			@Parameter(hidden = true) @RequestParam(required = false) String uid,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId) {
		Map<String, String> data =
				h5AlipayMiniQrcodeFacade.createQrcodeUrl(companyId, page, cxdid, dtid, smid, uid, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
