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

package cn.shopex.ecshopx.companys.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.companys.wxapp.H5WxappWorkWechatLoginPort;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysWorkWechatLoginBodyDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysWorkWechatLoginSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysWorkWechatLoginParam400EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@Tag(name = "H5-企业微信登录", description = "企业微信小程序导购登录（companys wxapp front）")
@RestController("companysFrontV1Wxapp")
@RequestMapping("/api/v1/h5app")
public class WxappController {

	private static final String MSG_H5_COMPANY_UNAUTHORIZED = "无权访问该API,非法访问！";

	private final H5WxappWorkWechatLoginPort h5WxappWorkWechatLoginPort;

	public WxappController(H5WxappWorkWechatLoginPort h5WxappWorkWechatLoginPort) {
		this.h5WxappWorkWechatLoginPort = h5WxappWorkWechatLoginPort;
	}

	@Operation(
			summary = "企业微信小程序登录",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。**@Flexibl"
					+ "eBody required=true**：非 JSON CT 参数全空 → 嵌入 400 请求体不能为空；JSON CT 非法 JSON → 真实 500（handleExc"
					+ "eption 兜底）。appname/code 必填（400 缺少name参数，登录失败! / 导购登陆失败！）。登录链（400 九种文案）：work_wechat show "
					+ "非 truthy → 当前状态不允许普通登录!；jscode2session 出站 → userid/session_key 解析失败 → 导购登陆解析失败！；导购行匹配/营销"
					+ "中心工号转换（转换导购工号错误!/没有您的导购信息!）；详情无权限/无店铺 → 对应文案。副作用：work_clear_userid 回填 + addContactWay 出站"
					+ "回填 configid + **Redis frontSession3rd:{session_key} 会话写入（TTL 7 天）**。成功 data 恒 13 键全字符串（s"
					+ "ession3rd=会话 key）。",
			operationId = "h5app.wxapp.workwechatlogin",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "appname/code 必填",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysWorkWechatLoginBodyDoc.class),
											examples =
													@ExampleObject(
															name = "login-body",
															summary = "导购登录",
															value = "{\"appname\":\"guide_mini\",\"code\":\"wx_jscode_xxx\"}"))))
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=登录结果恒 13 键。失败：data.status_code=400（九种文案，DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWorkWechatLoginSuccessEnvelopeDoc.class,
													CompanysWorkWechatLoginParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "登录成功（13 键；session3rd 为会话 key）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"session3rd\":\"sk_xxx\",\"company_id\":\"1"
					+ "\",\"phoneNumber\":\"13800138000\",\"distributor_id\":\"10\",\"avatar\":\"\",\"salespers"
					+ "on_name\":\"张三\",\"salesperson_type\":\"1\",\"salesperson_id\":\"1001\",\"store_name\":"
					+ "\"示例门店\",\"work_userid\":\"zhangsan\",\"salesperson_job\":\"\",\"employee_status\":\"1\""
					+ ",\"shop_code\":\"\"}}"),
									@ExampleObject(
											name = "fail-appname",
											summary = "appname 空白（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少name参数，登录失败!\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-show",
											summary = "普通登录未开启（嵌入 400）",
											value = "{\"data\":{\"message\":\"当前状态不允许普通登录!\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-no-store",
											summary = "导购无店铺（嵌入 400）",
											value = "{\"data\":{\"message\":\"请在后台为当前导购添加店铺\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"真实 HTTP 500：JSON CT 非法 JSON（required=true → handleException 兜底，非 400）；其他未处理异常。固定 {code:500,msg:服务器内部错误}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "fail-parse",
												summary = "非法 JSON（真实 500）",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}"),
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")
								}))
	})
	@PostMapping(value = "/wxapp/workwechatlogin", name = "企业微信小程序登录")
	public ResponseEntity<ApiResult<Map<String, Object>>> workwechatlogin(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId = requirePositiveH5CompanyId(request);
		Object appnameObj = body == null ? null : body.get("appname");
		String appname = appnameObj == null ? "" : String.valueOf(appnameObj).trim();
		if (!StringUtils.hasText(appname)) {
			throw new BadRequestException("缺少name参数，登录失败!");
		}
		Object codeObj = body == null ? null : body.get("code");
		String code = codeObj == null ? "" : String.valueOf(codeObj).trim();
		if (!StringUtils.hasText(code)) {
			throw new BadRequestException("导购登陆失败！");
		}
		Map<String, Object> data = h5WxappWorkWechatLoginPort.workwechatlogin(companyId, appname, code);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long requirePositiveH5CompanyId(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
			}
		} else {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		return companyId;
	}
}
