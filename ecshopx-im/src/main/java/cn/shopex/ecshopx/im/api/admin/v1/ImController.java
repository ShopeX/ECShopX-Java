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

package cn.shopex.ecshopx.im.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaDistributorGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaDistributorGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaDistributorSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaDistributorSetBodyDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaDistributorSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaGetForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaGetPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.im.api.admin.v1.doc.ImMeiqiaSaveBodyDoc;
import cn.shopex.ecshopx.im.service.MeiqiaConfigService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO_FIXED,
		badRequest = DingoResponse.BadRequestStyle.DINGO_FIXED,
		notFound = true)
@Tag(name = "管理端-美洽客服", description = "美洽客服配置读写与店铺独立客服（im meiqia）")
@RestController("imMeiqiaAdminV1")
@RequestMapping("/api/v1")
public class ImController {

	private final MeiqiaConfigService meiqiaConfigService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public ImController(
			MeiqiaConfigService meiqiaConfigService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.meiqiaConfigService = meiqiaConfigService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "获取im配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse **unauthorized 缺省 false** → 真实 401 plain {code:401,msg:\"未登录\"}。"
							+ "**无显式入参**（不读取 body/query）；**无 @Activated**（无激活/菜单权限失败形态）。"
							+ "company_id 取 JWT：null/≤0 → ForbiddenException「未激活」，GlobalExceptionHandler 检测到类级 Dingo 注解存在 → "
							+ "**HTTP 200 包装 {data:{message:\"未激活\",status_code:403}}**；非数字 → NumberFormatException → 真实 500。"
							+ "读取：Redis im:meiqia:{companyId}；空/解析失败/null → 默认 {channel:\"single\",meiqia_url:6 键空串,is_open:false,is_distributor_open:false}；"
							+ "命中 → normalizeInfo：meiqia_url 非 map → 默认 6 键（common/wxapp/h5/app/aliapp/pc），map → 固定 6 键（null → \"\"，trim）；"
							+ "is_open/is_distributor_open 缺失/null → false，否则布尔归一（Boolean TRUE 或字符串严格 \"true\" → true）；channel 存储值透传。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{channel,meiqia_url,is_open,is_distributor_open}}**。只读 Redis，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "im.meiqia.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={channel,meiqia_url,is_open,is_distributor_open}（无配置返回默认值）；"
								+ "公司未激活（ForbiddenException + 类级 Dingo 存在）→ {data:{message:\"未激活\",status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ImMeiqiaGetSuccessEnvelopeDoc.class,
													ImMeiqiaGetForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已保存配置",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"channel\":\"single\","
															+ "\"meiqia_url\":{\"common\":\"https://meiqia.example.com/chat\",\"wxapp\":\"\","
															+ "\"h5\":\"\",\"app\":\"\",\"aliapp\":\"\",\"pc\":\"\"},"
															+ "\"is_open\":true,\"is_distributor_open\":false}}"),
									@ExampleObject(
											name = "success-default",
											summary = "无配置（默认值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"channel\":\"single\","
															+ "\"meiqia_url\":{\"common\":\"\",\"wxapp\":\"\",\"h5\":\"\","
															+ "\"app\":\"\",\"aliapp\":\"\",\"pc\":\"\"},"
															+ "\"is_open\":false,\"is_distributor_open\":false}}"),
									@ExampleObject(
											name = "forbidden-not-active",
											summary = "company_id 缺失/≤0（包装 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，unauthorized 缺省 false → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													ImMeiqiaGetPlainFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/im/meiqia", name = "获取im配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> meiqiaInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> ud = requireOperatorJwtMap(request);
		long companyId = requireCompanyId(ud);
		Map<String, Object> result = meiqiaConfigService.getInfo(companyId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "保存im配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse **unauthorized 缺省 false** → 真实 401 plain {code:401,msg:\"未登录\"}。"
							+ "**无 @Activated**（无激活/菜单权限失败形态）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "company_id 取 JWT：null/≤0 → ForbiddenException「未激活」→ **HTTP 200 包装 {data:{message:\"未激活\",status_code:403}}**；非数字 → 真实 500。"
							+ "channel 必填（trim，仅 single/multi；缺失/空白/其他 → 包装 422「客服渠道必填」）；channel=single 时 common 必填（缺失/空白 → 包装 422「客服链接必填」）；"
							+ "wxapp/h5/app/aliapp/pc 可选（存储 trim，null → \"\"）；"
							+ "is_distributor_open **键必须存在且非空白**（否则 → 包装 422「是否开启店铺独立客服必填」）；"
							+ "is_open/is_distributor_open 布尔归一（仅 Boolean true 或字符串严格 \"true\" → true；**数字 1 不为 true**）。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（badRequest=DINGO_FIXED）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422**（im 无包级 Advice）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{channel,meiqia_url,is_open,is_distributor_open}}**（写 Redis 后返回 getInfo 结果，契约同读取端点）。"
							+ "副作用：Redis im:meiqia:{companyId} 写入（channel + meiqia_url 6 键 + 双布尔开关）；显式操作员日志（operator_name=保存im配置，"
							+ "params=合并入参 JSON，ip=X-Forwarded-For 首值/remoteAddr；日志异常忽略不影响响应）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "im.meiqia.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存 im 配置入参（@FlexibleBody；channel/is_distributor_open 必填；single 时 common 必填；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ImMeiqiaSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "single",
														summary = "统一链接渠道",
														value =
																"{\"channel\":\"single\",\"common\":\"https://meiqia.example.com/chat\","
																		+ "\"is_open\":true,\"is_distributor_open\":false}"),
												@ExampleObject(
														name = "multi",
														summary = "分端链接渠道",
														value =
																"{\"channel\":\"multi\",\"wxapp\":\"https://meiqia.example.com/wxapp\","
																		+ "\"h5\":\"https://meiqia.example.com/h5\",\"pc\":\"https://meiqia.example.com/pc\","
																		+ "\"is_open\":\"true\",\"is_distributor_open\":\"false\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={channel,meiqia_url,is_open,is_distributor_open}（契约同读取端点）；"
								+ "参数失败（类级 DINGO_FIXED 包装）→ {data:{message,status_code:422}}；"
								+ "公司未激活（Forbidden + 类级 Dingo 存在）→ {data:{message:\"未激活\",status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ImMeiqiaGetSuccessEnvelopeDoc.class,
													ImMeiqiaSaveBizFailEnvelopeDoc.class,
													ImMeiqiaGetForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（返回写入后配置）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"channel\":\"single\","
															+ "\"meiqia_url\":{\"common\":\"https://meiqia.example.com/chat\",\"wxapp\":\"\","
															+ "\"h5\":\"\",\"app\":\"\",\"aliapp\":\"\",\"pc\":\"\"},"
															+ "\"is_open\":true,\"is_distributor_open\":false}}"),
									@ExampleObject(
											name = "biz-channel",
											summary = "channel 缺失/非法（包装 422）",
											value = "{\"data\":{\"message\":\"客服渠道必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-common",
											summary = "single 渠道 common 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"客服链接必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-dist-open",
											summary = "is_distributor_open 键缺失（包装 422）",
											value = "{\"data\":{\"message\":\"是否开启店铺独立客服必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "forbidden-not-active",
											summary = "company_id 缺失/≤0（包装 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，unauthorized 缺省 false → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													ImMeiqiaGetPlainFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/im/meiqia", name = "保存im配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> meiqiaUpdate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> ud = requireOperatorJwtMap(request);
		long companyId = requireCompanyId(ud);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		Object channelObj = merged.get("channel");
		if (channelObj == null || !StringUtils.hasText(String.valueOf(channelObj).trim())) {
			throw new BadRequestException("客服渠道必填");
		}
		String channel = String.valueOf(channelObj).trim();
		if (!"single".equals(channel) && !"multi".equals(channel)) {
			throw new BadRequestException("客服渠道必填");
		}

		if ("single".equals(channel)) {
			Object commonObj = merged.get("common");
			if (commonObj == null || !StringUtils.hasText(String.valueOf(commonObj).trim())) {
				throw new BadRequestException("客服链接必填");
			}
		}

		if (!merged.containsKey("is_distributor_open")) {
			throw new BadRequestException("是否开启店铺独立客服必填");
		}
		Object distRaw = merged.get("is_distributor_open");
		if (distRaw == null || !StringUtils.hasText(String.valueOf(distRaw).trim())) {
			throw new BadRequestException("是否开启店铺独立客服必填");
		}

		// Meiqia JSON uses boolean flags; im/echat stores is_open as Redis string literals instead.
		boolean isOpenNorm = normalizeMeiqiaBoolean(merged.get("is_open"));
		boolean isDistNorm = normalizeMeiqiaBoolean(merged.get("is_distributor_open"));

		LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
		payload.put("channel", channel);
		payload.put("common", merged.get("common"));
		payload.put("wxapp", merged.get("wxapp"));
		payload.put("h5", merged.get("h5"));
		payload.put("app", merged.get("app"));
		payload.put("aliapp", merged.get("aliapp"));
		payload.put("pc", merged.get("pc"));
		payload.put("is_open", isOpenNorm);
		payload.put("is_distributor_open", isDistNorm);

		Map<String, Object> result = meiqiaConfigService.saveImInfo(companyId, payload);

		int operatorIdInt = readOperatorIdForLog(ud);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", operatorIdInt);
		logCtx.put("request_uri", "/api/v1/im/meiqia");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "保存im配置");
		logCtx.put("log_type", "operator");
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
			// align with middleware: logging must not affect the response
		}

		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "获取店铺美洽客服配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse **unauthorized 缺省 false** → 真实 401 plain {code:401,msg:\"未登录\"}。"
							+ "**无 @Activated**（无激活/菜单权限失败形态）。仅 path 入参（无 body/query 读取）。"
							+ "distributor_id：null/空串/\"0\" → BadRequest「店铺id必填」（类级 DINGO_FIXED → 包装 422）；"
							+ "其余取前导数字作 Redis 键段（无前导数字 → \"0\"）。"
							+ "company_id 取 JWT：null/≤0 → ForbiddenException「未激活」→ **HTTP 200 包装 {data:{message:\"未激活\",status_code:403}}**；非数字 → 真实 500。"
							+ "前置：公司配置 is_distributor_open 归一须为 true（否则 Resource「未开启店铺独立客服」→ 包装 422）。"
							+ "**data 双形态**：店铺配置存在（Redis im:meiqia:distributor:{companyId}:{前导数字}）→ 存储 JSON 透传 + meiqia_url 修补"
							+ "（固定 6 键补齐、值 trim/null → \"\"；保存端点仅写 channel/meiqia_url 两键）；"
							+ "店铺配置缺失/解析失败 → **公司配置兜底**（channel/meiqia_url/is_open/is_distributor_open 4 键）。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（DINGO_FIXED）包装为 HTTP 200，无真实 400/422**（im 无包级 Advice）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:店铺 2 键|公司 4 键}**。只读 Redis，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "im.meiqia.distributor.get",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.PATH, description = "店铺 ID（path 必填；null/空串/\"0\" → 包装 422「店铺id必填」；取前导数字作键段，无前导数字 → \"0\"）", required = true, example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=店铺配置（channel/meiqia_url）或公司配置兜底（4 键）；"
								+ "业务/参数失败（类级 DINGO_FIXED 包装）→ {data:{message,status_code:422}}；"
								+ "公司未激活（Forbidden + 类级 Dingo 存在）→ {data:{message:\"未激活\",status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ImMeiqiaDistributorGetSuccessEnvelopeDoc.class,
													ImMeiqiaDistributorGetBizFailEnvelopeDoc.class,
													ImMeiqiaGetForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-distributor",
											summary = "店铺配置存在（2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"channel\":\"single\","
															+ "\"meiqia_url\":{\"common\":\"https://meiqia.example.com/shop1\",\"wxapp\":\"\","
															+ "\"h5\":\"\",\"app\":\"\",\"aliapp\":\"\",\"pc\":\"\"}}}"),
									@ExampleObject(
											name = "success-company-fallback",
											summary = "店铺配置缺失（公司配置兜底 4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"channel\":\"single\","
															+ "\"meiqia_url\":{\"common\":\"https://meiqia.example.com/chat\",\"wxapp\":\"\","
															+ "\"h5\":\"\",\"app\":\"\",\"aliapp\":\"\",\"pc\":\"\"},"
															+ "\"is_open\":true,\"is_distributor_open\":true}}"),
									@ExampleObject(
											name = "biz-shop-id",
											summary = "distributor_id 为 0/空（包装 422）",
											value = "{\"data\":{\"message\":\"店铺id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-dist-closed",
											summary = "公司未开启店铺独立客服（包装 422）",
											value = "{\"data\":{\"message\":\"未开启店铺独立客服\",\"status_code\":422}}"),
									@ExampleObject(
											name = "forbidden-not-active",
											summary = "company_id 缺失/≤0（包装 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，unauthorized 缺省 false → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													ImMeiqiaGetPlainFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/im/meiqia/distributor/{distributor_id}", name = "获取店铺美洽客服配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorMeiQiaSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@PathVariable("distributor_id") String distributorId) {
		if (isFalsyDistributorPathParam(distributorId)) {
			throw new BadRequestException("店铺id必填");
		}
		Map<String, Object> ud = requireOperatorJwtMap(request);
		long companyId = requireCompanyId(ud);
		Map<String, Object> imInfo = meiqiaConfigService.getInfo(companyId);
		if (!normalizeMeiqiaBoolean(imInfo.get("is_distributor_open"))) {
			throw new ResourceException("未开启店铺独立客服");
		}
		String keySegment = LeadingNumberParser.parseAsString(distributorId);
		Map<String, Object> result = meiqiaConfigService.getDistributorMeiQia(companyId, keySegment);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "设置店铺美洽客服配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse **unauthorized 缺省 false** → 真实 401 plain {code:401,msg:\"未登录\"}。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "company_id 取 JWT：null/≤0 → ForbiddenException「未激活」→ **HTTP 200 包装 {data:{message:\"未激活\",status_code:403}}**；非数字 → 真实 500。"
							+ "**path distributor_id 原样作 Redis 键段**（本方法不做 0/空拒绝，与读取端点的前导数字解析不同）。"
							+ "前置：公司配置 is_distributor_open 归一须为 true（否则 Resource「未开启店铺独立客服」→ 包装 422）。"
							+ "channel 必填（trim，仅 single/multi；缺失/空白/其他 → 包装 422「店铺客服渠道必填」）；channel=single 时 common 必填（缺失/空白 → 包装 422「店铺客服链接必填」）；"
							+ "wxapp/h5/app/aliapp/pc 可选（存储 trim，null → \"\"）。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（DINGO_FIXED）包装为 HTTP 200 {data:{message,status_code:422}}，固定 422 且无 code 键**（im 无包级 Advice）；"
							+ "**@Activated(im.meiqia.distributor.set) 失败亦走此形态**（中间件嵌入的 500/400002・42014・400500 被 DINGO_FIXED 覆盖为 422，无 code 键；"
							+ "文案如「您没有操作权限【im.meiqia.distributor.set】」/「未激活」等）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{channel,meiqia_url}}**（写 Redis 后返回 getDistributorMeiQia，刚写入必然命中 → 店铺 2 键形态）。"
							+ "副作用：Redis im:meiqia:distributor:{companyId}:{distributor_id} 写入（channel + meiqia_url 6 键）；显式操作员日志（operator_name=设置店铺美洽客服配置，"
							+ "params=合并入参 JSON；日志异常忽略不影响响应）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "im.meiqia.distributor.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "设置店铺美洽客服配置入参（@FlexibleBody；channel 必填；single 时 common 必填；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ImMeiqiaDistributorSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "single",
														summary = "统一链接渠道",
														value = "{\"channel\":\"single\",\"common\":\"https://meiqia.example.com/shop1\"}"),
												@ExampleObject(
														name = "multi",
														summary = "分端链接渠道",
														value =
																"{\"channel\":\"multi\",\"wxapp\":\"https://meiqia.example.com/shop1/wxapp\","
																		+ "\"h5\":\"https://meiqia.example.com/shop1/h5\"}")
											})),
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.PATH, description = "店铺 ID（path 必填；**原样作 Redis 键段**，本方法不做 0/空拒绝）", required = true, example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={channel,meiqia_url}（店铺 2 键）；"
								+ "业务/参数/激活失败（类级 DINGO_FIXED 包装，固定 422 无 code 键）→ {data:{message,status_code:422}}；"
								+ "公司未激活（Forbidden + 类级 Dingo 存在）→ {data:{message:\"未激活\",status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ImMeiqiaDistributorSetSuccessEnvelopeDoc.class,
													ImMeiqiaDistributorSetBizFailEnvelopeDoc.class,
													ImMeiqiaGetForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（返回写入后店铺配置）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"channel\":\"single\","
															+ "\"meiqia_url\":{\"common\":\"https://meiqia.example.com/shop1\",\"wxapp\":\"\","
															+ "\"h5\":\"\",\"app\":\"\",\"aliapp\":\"\",\"pc\":\"\"}}}"),
									@ExampleObject(
											name = "biz-channel",
											summary = "channel 缺失/非法（包装 422）",
											value = "{\"data\":{\"message\":\"店铺客服渠道必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-common",
											summary = "single 渠道 common 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"店铺客服链接必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-dist-closed",
											summary = "公司未开启店铺独立客服（包装 422）",
											value = "{\"data\":{\"message\":\"未开启店铺独立客服\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限失败（DINGO_FIXED 覆盖为 422，无 code 键）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【im.meiqia.distributor.set】\",\"status_code\":422}}"),
									@ExampleObject(
											name = "forbidden-not-active",
											summary = "company_id 缺失/≤0（包装 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，unauthorized 缺省 false → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													ImMeiqiaGetPlainFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "im.meiqia.distributor.set")
	@PutMapping(value = "/im/meiqia/distributor/{distributor_id}", name = "设置店铺美洽客服配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> setDistributorMeiQia(
			@Parameter(hidden = true) HttpServletRequest request,
			@PathVariable("distributor_id") String distributorId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> ud = requireOperatorJwtMap(request);
		long companyId = requireCompanyId(ud);

		Map<String, Object> imInfo = meiqiaConfigService.getInfo(companyId);
		if (!normalizeMeiqiaBoolean(imInfo.get("is_distributor_open"))) {
			throw new ResourceException("未开启店铺独立客服");
		}

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		Object channelObj = merged.get("channel");
		if (channelObj == null || !StringUtils.hasText(String.valueOf(channelObj).trim())) {
			throw new BadRequestException("店铺客服渠道必填");
		}
		String channel = String.valueOf(channelObj).trim();
		if (!"single".equals(channel) && !"multi".equals(channel)) {
			throw new BadRequestException("店铺客服渠道必填");
		}
		if ("single".equals(channel)) {
			Object commonObj = merged.get("common");
			if (commonObj == null || !StringUtils.hasText(String.valueOf(commonObj).trim())) {
				throw new BadRequestException("店铺客服链接必填");
			}
		}

		LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
		payload.put("channel", channel);
		payload.put("common", merged.get("common"));
		payload.put("wxapp", merged.get("wxapp"));
		payload.put("h5", merged.get("h5"));
		payload.put("app", merged.get("app"));
		payload.put("aliapp", merged.get("aliapp"));
		payload.put("pc", merged.get("pc"));

		Map<String, Object> result = meiqiaConfigService.saveDistributorMeiQia(companyId, distributorId, payload);

		int operatorIdInt = readOperatorIdForLog(ud);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", operatorIdInt);
		logCtx.put("request_uri", "/api/v1/im/meiqia/distributor/" + distributorId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "设置店铺美洽客服配置");
		logCtx.put("log_type", "operator");
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
			// align with middleware: logging must not affect the response
		}

		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static boolean isFalsyDistributorPathParam(String distributorId) {
		return distributorId == null || distributorId.isEmpty() || "0".equals(distributorId);
	}

	/**
	 * Boxed {@link Boolean}: true only for {@link Boolean#TRUE}. Otherwise true only when
	 * {@code String.valueOf(v).trim().equals("true")} (case-sensitive); numeric {@code 1} is not true.
	 */
	private static boolean normalizeMeiqiaBoolean(Object v) {
		if (v instanceof Boolean b) {
			return Boolean.TRUE.equals(b);
		}
		return "true".equals(String.valueOf(v).trim());
	}

	private static Map<String, Object> requireOperatorJwtMap(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		LinkedHashMap<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		return user;
	}

	private static long requireCompanyId(Map<String, Object> user) {
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		return companyId;
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static int readOperatorIdForLog(Map<String, Object> ud) {
		Object opIdObj = ud.get("operator_id");
		if (opIdObj instanceof Number n) {
			return (int) n.longValue();
		}
		if (opIdObj != null) {
			try {
				return (int) Long.parseLong(opIdObj.toString());
			} catch (NumberFormatException e) {
				return 0;
			}
		}
		return 0;
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}
}
