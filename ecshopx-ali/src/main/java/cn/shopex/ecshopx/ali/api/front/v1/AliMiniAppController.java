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

import cn.shopex.ecshopx.ali.api.front.v1.dto.AliTemplateMessageResponse;
import cn.shopex.ecshopx.ali.service.alitemplate.AliTemplateMsgService;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.ali.api.front.v1.doc.AliTemplateMessageSuccessEnvelopeDoc;
import cn.shopex.ecshopx.ali.api.front.v1.doc.AliTemplateMessageUnauthorizedEnvelopeDoc;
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
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@FrontNoAuth
@Tag(name = "H5-支付宝模板消息", description = "支付宝小程序模板消息 id 查询（ali template）")
@RestController("aliFrontV1AliMiniApp")
@RequestMapping("/api/v1/h5app/wxapp")
public class AliMiniAppController {

	private final AliTemplateMsgService aliTemplateMsgService;

	public AliMiniAppController(AliTemplateMsgService aliTemplateMsgService) {
		this.aliTemplateMsgService = aliTemplateMsgService;
	}

	@Operation(
			summary = "支付宝模板消息",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：FrontNoAuth 拦截器匿名 company_id 解析链（appid → 固定公司配"
					+ "置 → query company_id → Origin 域名），全失败 → 真实 401 标准 ApiResult 原文「无权访问该API,非法访问！」；方法内 H5_CO"
					+ "MPANY_ID 属性非 Integer → 同文案 401（**类级无 @DingoResponse，均标准形态原文透传**）。source_type 可选：空白 → dat"
					+ "a.template_id=[]；7 枚举（logistics_order → paymentSucc/payOrdersRemind/orderDeliverySucc；zi"
					+ "ti_order → paymentSucc/payOrdersRemind；after_refund → aftersalesRefuse/aftersalesSuccess"
					+ "；activity → registrationResultNotice；member → memberCreateSucc；coupon → userGetCardSucc；"
					+ "goods → goodsArrivalNotice）；未知值 → []。各场景 Redis 模板命中 → template_id（缺失 → 空串元素）。只读无副作用。",
			operationId = "h5app.wxapp.alitemplatemessage",
			parameters = {
				@Parameter(name = "source_type", in = ParameterIn.QUERY,
						description = "来源类型（7 枚举：logistics_order/ziti_order/after_refund/activity/member/coupon/goods；空白/未知 → []）", example = "logistics_order", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id（匿名解析第三优先）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid（匿名解析第一优先；也可 authorizer-appid header）", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={template_id}（字符串数组；空白/未知 source_type → []）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliTemplateMessageSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "logistics_order 场景组命中",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"template_id\":[\"tpl_payment_001\",\"tpl_delivery_001\"]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "source_type 空白/未知（template_id=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"template_id\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontNoAuth 拦截器匿名解析失败；方法内 H5_COMPANY_ID 非 Integer。均为**标准 ApiResult {code:401,msg:无权访问该API,非法访问！}**（类级无 Dingo，原文透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliTemplateMessageUnauthorizedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"无权访问该API,非法访问！\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AliFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/alitemplatemessage", name = "支付宝模板消息")
	public ResponseEntity<ApiResult<AliTemplateMessageResponse>> getTemplateMessage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "source_type", required = false) String sourceType) {
		Object attr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (!(attr instanceof Integer companyId)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (!StringUtils.hasText(sourceType)) {
			return ResponseEntity.ok(ApiResult.ok(new AliTemplateMessageResponse(List.of())));
		}
		List<String> ids = aliTemplateMsgService.getValidTemplateIds(companyId, sourceType);
		return ResponseEntity.ok(ApiResult.ok(new AliTemplateMessageResponse(ids)));
	}
}
