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

package cn.shopex.ecshopx.im.api.front.v1;

import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.im.service.MeiqiaConfigService;
import cn.shopex.ecshopx.im.api.front.v1.doc.ImFrontMeiqiaGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.im.api.front.v1.doc.ImFrontMeiqiaDistributorGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.im.api.front.v1.doc.ImFrontEchatUnauthorizedPlainEnvelopeDoc;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@FrontNoAuth
@Tag(name = "H5-美洽客服", description = "美洽客服配置读取（im meiqia front）")
@RestController("imMeiqiaFrontV1")
@RequestMapping("/api/v1/h5app")
public class ImController {

	private final MeiqiaConfigService meiqiaConfigService;

	public ImController(MeiqiaConfigService meiqiaConfigService) {
		this.meiqiaConfigService = meiqiaConfigService;
	}

	@Operation(
			summary = "获取im配置",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]，匿名可访问但**须能解析 company_id**）。公司解析优先级（FrontNoAuthInterceptor）："
					+ "①Authorization Bearer H5 JWT（HS256+iss+时间/必需 claims 校验；任一不满足静默降级匿名，**不检查 disabled**）→ claims.company_id；"
					+ "②匿名：query appid → header authorizer-appid（wx 前缀查微信授权方，否则支付宝小程序 port；查不到 → 401）"
					+ "→ 固定系统公司（非 SaaS common.system-companys-id / SaaS main-companys-id）→ query company_id（正整数）→ Origin 域名映射；全失败 → 真实 401。"
					+ "**本控制器无 @DingoResponse → 401 恒 plain {code:401,msg:无权访问该API,非法访问！}**。方法内 company 属性非 Number/≤0 → 同文案真实 401。"
					+ "业务入参仅上述公司解析通道；open_id/union_id 仅入匿名 claims，本方法不读取。"
					+ "读取：Redis im:meiqia:{companyId}；空/解析失败/null → 默认 {channel:single,meiqia_url:6 端空串,is_open:false,is_distributor_open:false}；"
					+ "命中 → normalizeInfo：meiqia_url 非 map → 默认 6 键，map → 固定 common/wxapp/h5/app/aliapp/pc 6 键（null → 空串，trim）；"
					+ "is_open/is_distributor_open 缺失/null → false，否则布尔归一（Boolean TRUE 或字符串严格 true → true）；channel 存储值透传（保存端点写 single/multi）。"
					+ "只读 Redis，无副作用；无业务 400/422 分支。",
			operationId = "h5app.wxapp.im.meiqia.get",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "匿名公司解析①：小程序授权方 appid（wx 前缀微信，否则支付宝；缺省读 header authorizer-appid；有值但查不到公司 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "匿名公司解析③：公司 id 兜底（正整数；appid 与固定系统公司均未命中时读取，再失败走 Origin 域名）",
						example = "11", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=美洽配置 4 键（无配置返回默认值；meiqia_url 恒 6 端字符串键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ImFrontMeiqiaGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-saved",
											summary = "已保存配置（多渠道+店铺开关）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"channel\":\"multi\",\"meiqia_url\":{\"common\":\"https://meiqia.example.com/chat\",\"wxapp\":\"https://meiqia.example.com/wx\",\"h5\":\"https://meiqia.example.com/h5\",\"app\":\"\",\"aliapp\":\"\",\"pc\":\"https://meiqia.example.com/pc\"},\"is_open\":true,\"is_distributor_open\":true}}"),
									@ExampleObject(
											name = "success-default",
											summary = "无配置（默认值）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"channel\":\"single\",\"meiqia_url\":{\"common\":\"\",\"wxapp\":\"\",\"h5\":\"\",\"app\":\"\",\"aliapp\":\"\",\"pc\":\"\"},\"is_open\":false,\"is_distributor_open\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 **plain**（无 data 键）：拦截器匿名公司解析全失败直写，或方法内 company 属性缺陷 → {code:401,msg:无权访问该API,非法访问！}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ImFrontEchatUnauthorizedPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/im/meiqia", name = "获取im配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> meiqiaInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (!(attr instanceof Number n)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long companyId = n.longValue();
		if (companyId <= 0) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		Map<String, Object> result = meiqiaConfigService.getInfo(companyId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "获取店铺美洽客服配置",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）；公司解析链同 /wxapp/im/meiqia（Bearer JWT 不检查 disabled → appid/authorizer-appid → 固定系统公司 → query company_id → Origin；全失败 → 真实 401）。"
					+ "**本控制器无 @DingoResponse → 401 恒 plain {code:401,msg:无权访问该API,非法访问！}**。"
					+ "path distributor_id 经 LeadingNumberParser.parseAsString：取前导数字段（^[+-]?\\d+，可带符号；非数字开头/空 → 字面量 0），**不校验存在性、不抛参数错**。"
					+ "读取：先取公司配置（getInfo 4 键归一）；is_distributor_open≠true → **直接返回公司配置（无错误，区别 admin 端点前置 422 未开启店铺独立客服）**；"
					+ "true → Redis im:meiqia:distributor:{companyId}:{前导数字段}；缺失/解析失败/null → 公司配置兜底；"
					+ "命中 → 存储 JSON 透传（保存端点仅写 channel/meiqia_url 两键）+ meiqia_url 修补（非 map → 默认 6 键；map → 各值 String.valueOf trim、null → 空串，common/wxapp/h5/app/aliapp/pc 6 键 putIfAbsent 补齐，**其余存储键保留**）。"
					+ "只读 Redis，无副作用；无业务 400/422 分支。",
			operationId = "h5app.wxapp.im.meiqia.distributor.get",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.PATH, required = true,
						description = "店铺 id（取前导数字段作 Redis key 段；9abc → 9；abc/空 → 0；不校验存在性）",
						example = "9", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "匿名公司解析①：小程序授权方 appid（wx 前缀微信，否则支付宝；缺省读 header authorizer-appid；有值但查不到公司 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "匿名公司解析③：公司 id 兜底（正整数；appid 与固定系统公司均未命中时读取，再失败走 Origin 域名）",
						example = "11", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功双形态：店铺配置 2 键（channel+meiqia_url）或公司配置兜底 4 键（开关关/无店铺配置/解析失败，均非错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ImFrontMeiqiaDistributorGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-distributor",
											summary = "店铺配置命中（2 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"channel\":\"single\",\"meiqia_url\":{\"common\":\"https://meiqia.example.com/shop9\",\"wxapp\":\"\",\"h5\":\"\",\"app\":\"\",\"aliapp\":\"\",\"pc\":\"\"}}}"),
									@ExampleObject(
											name = "success-company-fallback",
											summary = "公司配置兜底（4 键；开关关或无店铺配置）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"channel\":\"single\",\"meiqia_url\":{\"common\":\"\",\"wxapp\":\"\",\"h5\":\"\",\"app\":\"\",\"aliapp\":\"\",\"pc\":\"\"},\"is_open\":false,\"is_distributor_open\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 **plain**（无 data 键）：拦截器匿名公司解析全失败直写，或方法内 company 属性缺陷 → {code:401,msg:无权访问该API,非法访问！}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ImFrontEchatUnauthorizedPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/im/meiqia/distributor/{distributor_id}", name = "获取店铺美洽客服配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorMeiQiaSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("distributor_id") String distributorId) {
		Object attr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (!(attr instanceof Number n)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long companyId = n.longValue();
		if (companyId <= 0) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		String keySegment = LeadingNumberParser.parseAsString(distributorId);
		Map<String, Object> result = meiqiaConfigService.getDistributorMeiQia(companyId, keySegment);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

}
