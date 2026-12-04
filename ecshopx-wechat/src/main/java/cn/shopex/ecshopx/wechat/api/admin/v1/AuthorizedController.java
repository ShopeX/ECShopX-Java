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
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthorizerInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthorizerInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthorizerInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.wechat.service.WechatAuthBindService;
import cn.shopex.ecshopx.wechat.service.WechatAuthQueryService;
import cn.shopex.ecshopx.wechat.service.WechatPreAuthUrlService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-微信授权", description = "微信公众号/小程序授权绑定与查询（wechat authorized）")
@RestController("wechatAdminV1Authorized")
@RequestMapping("/api/v1/wechat")
public class AuthorizedController {

	private final WechatAuthBindService wechatAuthBindService;
	private final WechatAuthQueryService wechatAuthQueryService;
	private final WechatPreAuthUrlService wechatPreAuthUrlService;

	public AuthorizedController(
			WechatAuthBindService wechatAuthBindService,
			WechatAuthQueryService wechatAuthQueryService,
			WechatPreAuthUrlService wechatPreAuthUrlService) {
		this.wechatAuthBindService = wechatAuthBindService;
		this.wechatAuthQueryService = wechatAuthQueryService;
		this.wechatPreAuthUrlService = wechatPreAuthUrlService;
	}

	@Activated(routeAlias = "wechat.pre_auth_url")
	@GetMapping(value = "/pre_auth_url", name = "预授权URL", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, String>>> getPreAuthUrl(
			@RequestParam(value = "callback_url", required = false) String callbackUrl) {
		String url = wechatPreAuthUrlService.getPreAuthUrl(callbackUrl);
		return ResponseEntity.ok(ApiResult.ok(Map.of("url", url)));
	}

	@Activated(routeAlias = "wechat.bind")
	@PostMapping(value = "/bind", name = "回调绑定授权", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> authorizedBind(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String authCode = merged.get("auth_code") == null ? null : String.valueOf(merged.get("auth_code")).trim();
		String authType = merged.get("auth_type") == null ? null : String.valueOf(merged.get("auth_type")).trim();
		long companyId;
		long operatorId;
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		Object operatorIdObj = map.get("operator_id");
		if (companyIdObj == null || operatorIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
			operatorId = Long.parseLong(String.valueOf(operatorIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Map<String, Object> data = wechatAuthBindService.authorizedBind(companyId, operatorId, authCode, authType);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "wechat.bind.direct")
	@PostMapping(value = "/directbind", name = "直连小程序", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> directBind(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String bindType = merged.get("bind_type") == null ? null : String.valueOf(merged.get("bind_type")).trim();
		long companyId;
		long operatorId;
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		Object operatorIdObj = map.get("operator_id");
		if (companyIdObj == null || operatorIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
			operatorId = Long.parseLong(String.valueOf(operatorIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Map<String, Object> data = wechatAuthBindService.directBind(companyId, operatorId, merged, bindType);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "公众帐号基础信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**，非 401）。无 query/path/body 入参。appid 来源：JWT auth"
					+ "orizer_appid（trim 空白→null）→ 回退本公司 bind+service_type_info=2 公众号（查询异常按未绑定处理）。命中 wechat_aut"
					+ "h（appid+deleted_at IS NULL LIMIT 1，**不过滤 company_id**）→ data 15 键 + menu_type；未命中 → **仅 "
					+ "{menu_type}**。business_info/miniprograminfo DB JSON 解码（空白/非法→null）。menu_type 恒有：companys"
					+ ".menu_type 映射 1=all/2=b2c/3=platform/4=standard/5=in_purchase，缺失回退产品模型 key（ShopMenuServi"
					+ "ce）。只读，无写副作用。成功为标准 ApiResult {code:200,msg:success,data}。produces=application/json；类级 @S"
					+ "hopLog。@Activated(wechat.authorizerInfo) 失败 → HTTP 200 + data.status_code=500 + data.cod"
					+ "e（400500/400002/42014）。",
			operationId = "wechat.authorizerInfo")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=15 键+menu_type（命中）或仅 {menu_type}（未命中）"
						+ "。参数失败：data.status_code=422（登录上下文无效）。@Activated 失败：data.status_code=500 + code（400500/400"
						+ "002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatAuthorizerInfoSuccessEnvelopeDoc.class,
													WechatAuthorizerInfoBizFailEnvelopeDoc.class,
													WechatAuthorizerInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中服务号（16 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"authorizer_appid\":\"wx1234567890abcdef\","
													+ "\"authorizer_appsecret\":null,\"nick_name\":\"示例公众号\",\"head_img\":\"https://wx.qlogo.cn"
													+ "/mmopen/demo/0\",\"service_type_info\":2,\"verify_type_info\":0,\"user_name\":\"gh_demo1"
													+ "2345678\",\"signature\":null,\"principal_name\":\"示例科技有限公司\",\"alias\":\"demo-wechat-id"
													+ "\",\"qrcode_url\":\"https://mp.weixin.qq.com/cgi-bin/showqrcode?ticket=demo\",\"func_inf"
													+ "o\":\"1,2,7\",\"is_direct\":0,\"business_info\":{\"open_store\":0,\"open_scan\":0,\"open"
													+ "_pay\":1,\"open_card\":0,\"open_shake\":0},\"miniprograminfo\":null,\"menu_type\":\"b2c"
													+ "\"}}"),
									@ExampleObject(
											name = "success-unbound",
											summary = "未命中（仅 menu_type）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"menu_type\":\"b2c\"}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.authorizerInfo】\",\"status_code\":500,\"code\":4"
													+ "00500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（wechat_auth 查询 DataAccessException 已捕获按未绑定处理）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.authorizerInfo")
	@GetMapping(value = "/authorizerinfo", name = "公众帐号基础信息", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getAuthorizerInfo(@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Object raw = map.get("authorizer_appid");
		String authorizerAppid = raw == null ? null : String.valueOf(raw).trim();
		if (authorizerAppid != null && authorizerAppid.isEmpty()) {
			authorizerAppid = null;
		}
		Map<String, Object> data = wechatAuthQueryService.getAuthorizerInfo(companyId, authorizerAppid);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
