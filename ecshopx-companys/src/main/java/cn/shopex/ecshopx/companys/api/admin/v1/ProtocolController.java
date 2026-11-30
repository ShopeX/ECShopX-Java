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

package cn.shopex.ecshopx.companys.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.protocol.ShopProtocolSetService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShopProtocolGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShopProtocolGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShopProtocolSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShopProtocolSetBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShopProtocolSetSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
@Tag(name = "管理端-店铺协议", description = "店铺协议（注册/隐私/注销/注销提示配置）读写")
@RestController("companysAdminV1Protocol")
@RequestMapping("/api/v1/shops")
public class ProtocolController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final ShopProtocolSetService shopProtocolSetService;

	public ProtocolController(ShopProtocolSetService shopProtocolSetService) {
		this.shopProtocolSetService = shopProtocolSetService;
	}

	@Operation(
			summary = "更新协议信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。双通道：query/form 参数首值并入、"
							+ "body 覆盖。仅读 country_code/data 两键，其余键忽略。data 必填非空数组，元素为对象或"
							+ " JSON 对象字符串；每行 type 必填非空白（不校验枚举）。member_logout 行含日期键时校验："
							+ "null/\"\"/\"0\" 归当天，更新/生效日期不得早于当天、生效不得早于更新。"
							+ "save_type trim == \"draft\" → 草稿保存（type_draft 字段，无 digest/日志）；"
							+ "否则正式保存（重置 type_draft 为 \"[]\"，写 content 的 MD5 digest，digest 变化时插"
							+ " protocol_update_log）。member_logout_config 仅写 type/title/new_rights。"
							+ "副作用：Redis hash 写入 + 条件 DB 日志；Redis 写异常/序列化失败未捕获 → 500。"
							+ "@Activated(shops.protocol.put) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "shops.protocol.put",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysShopProtocolSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "formal",
														summary = "正式保存注册协议（重置草稿、写 digest、条件日志）",
														value =
																"{\"country_code\":\"zh-CN\",\"data\":[{"
																		+ "\"type\":\"member_register\",\"title\":\"注册协议\","
																		+ "\"content\":\"<p>注册协议内容</p>\","
																		+ "\"update_date\":\"2026-01-01\","
																		+ "\"take_effect_date\":\"2026-01-01\"}]}"),
												@ExampleObject(
														name = "draft",
														summary = "草稿保存注销协议（save_type=draft，不写 digest/日志）",
														value =
																"{\"data\":[{\"type\":\"member_logout\",\"title\":\"注销协议\","
																		+ "\"content\":\"<p>草稿内容</p>\",\"update_date\":\"2026-03-01\","
																		+ "\"take_effect_date\":\"2026-03-01\",\"save_type\":\"draft\"}]}"),
												@ExampleObject(
														name = "logout-config",
														summary = "注销提示配置（仅 type/title/new_rights 生效）",
														value =
																"{\"data\":[{\"type\":\"member_logout_config\","
																		+ "\"title\":\"订单完成之前，无法注销会员。如有疑问，请联系客服\","
																		+ "\"new_rights\":\"1\"}]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（协议格式有误！ / 协议类型必填！ / 更新日期不能大于生效日期 /"
								+ " 更新日期不能小于当前日期 / 生效日期不能小于当前日期）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysShopProtocolSetSuccessEnvelopeDoc.class,
													CompanysShopProtocolSetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-format",
											summary = "data 缺失/非数组/空数组/元素非法（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"协议格式有误！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type-required",
											summary = "行内 type 缺失/空白",
											value = "{\"data\":{\"message\":\"协议类型必填！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-date-order",
											summary = "member_logout 生效日期早于更新日期",
											value = "{\"data\":{\"message\":\"更新日期不能大于生效日期\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shops.protocol.put】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "Redis 写异常（DataAccessException）与序列化失败（IllegalStateException）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shops.protocol.put")
	@PutMapping(value = "/protocol", name = "更新协议信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> set(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		Enumeration<String> names = request.getParameterNames();
		while (names.hasMoreElements()) {
			String name = names.nextElement();
			merged.put(name, request.getParameter(name));
		}
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromOperatorJwt(request);
		shopProtocolSetService.set(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static long readCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	@Operation(
			summary = "获取协议信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ "（unauthorizedPassMessage 缺省 false）包装为 401001）。只读为主；Redis 缺失时可能从"
							+ " protocol_update_log 回填并写回 Redis（_draft 与 member_logout_config 不回填）。"
							+ "type trim 非空 → 单类型模式（data 仅请求类型键，未设置时值仅 title 默认 + draft:[]）；"
							+ "null/空白 → 全量模式（存储 hash 全部字段，可含 *_draft 与遗留键）。"
							+ "country_code：null/\"\"/\"0\" 回落 zh-CN，其他值原样保留（含纯空白）→ 小写去连字符作语言键"
							+ "（zhcn → hash:companyProtocol:sha1(companyId)，其他 → hash:companyProtocol_{lang}:sha1）。"
							+ "每键值 = 存储 JSON 对象透传（空白/损坏/非对象 → 空对象）+ title 按类型补默认 + draft 恒有"
							+ "（草稿对象/数组透传，缺失/损坏 → []）。读路径无 422；Redis/DB 异常未捕获 → 500。"
							+ "@Activated(shops.protocol.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "shops.protocol.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 键为协议类型（运行时决定，"
								+ "写侧证实 8 个可能键见 schema）；每值 title 默认补齐、draft 恒有。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysShopProtocolGetSuccessEnvelopeDoc.class,
													CompanysShopProtocolGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-single",
											summary = "type=member_register（单类型模式，无草稿 draft:[]）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"member_register\":{"
															+ "\"type\":\"member_register\",\"title\":\"注册协议\","
															+ "\"content\":\"<p>注册协议内容</p>\",\"update_date\":\"2026-01-01\","
															+ "\"take_effect_date\":\"2026-01-01\",\"update_time\":1700000000,"
															+ "\"digest\":\"d41d8cd98f00b204e9800998ecf8427e\",\"draft\":[]}}}"),
									@ExampleObject(
											name = "success-all",
											summary = "全量模式（4 类型；member_logout 含草稿对象；member_logout_config 仅 3 键 + draft）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"member_register\":{\"type\":\"member_register\",\"title\":\"注册协议\","
															+ "\"content\":\"<p>注册协议内容</p>\",\"update_date\":\"2026-01-01\","
															+ "\"take_effect_date\":\"2026-01-01\",\"update_time\":1700000000,"
															+ "\"digest\":\"d41d8cd98f00b204e9800998ecf8427e\",\"draft\":[]},"
															+ "\"privacy\":{\"type\":\"privacy\",\"title\":\"隐私政策\","
															+ "\"content\":\"<p>隐私政策内容</p>\",\"update_date\":\"\","
															+ "\"take_effect_date\":\"\",\"update_time\":1700000000,"
															+ "\"digest\":\"d41d8cd98f00b204e9800998ecf8427e\",\"draft\":[]},"
															+ "\"member_logout\":{\"type\":\"member_logout\",\"title\":\"注销协议\","
															+ "\"content\":\"<p>注销协议内容</p>\",\"update_date\":\"2026-02-01\","
															+ "\"take_effect_date\":\"2026-02-01\",\"update_time\":1700000000,"
															+ "\"digest\":\"d41d8cd98f00b204e9800998ecf8427e\","
															+ "\"draft\":{\"type\":\"member_logout\",\"title\":\"注销协议\","
															+ "\"content\":\"<p>草稿内容</p>\",\"update_date\":\"2026-03-01\","
															+ "\"take_effect_date\":\"2026-03-01\",\"update_time\":1700003600}},"
															+ "\"member_logout_config\":{\"type\":\"member_logout_config\","
															+ "\"title\":\"订单完成之前，无法注销会员。如有疑问，请联系客服\","
															+ "\"new_rights\":\"0\",\"draft\":[]}}}"),
									@ExampleObject(
											name = "success-unset",
											summary = "type=member_register 未设置且无日志（仅 title 默认 + draft:[]）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"member_register\":{"
															+ "\"title\":\"注册协议\",\"draft\":[]}}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shops.protocol.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "Redis/DB 读取异常与回填序列化失败（IllegalStateException）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shops.protocol.get")
	@GetMapping(value = "/protocol", name = "获取协议信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> get(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"协议类型（可选；trim 非空 → 单类型模式，仅返回该类型键，不校验枚举，"
									+ "已知 member_register/privacy/member_logout/member_logout_config，亦可查 *_draft；"
									+ "null/空白 → 全量模式，返回存储全部类型键）",
					example = "member_register",
					schema = @Schema(type = "string"))
			@RequestParam(value = "type", required = false) String type,
			@Parameter(
					description =
							"语言标签（可选；null/\"\"/\"0\" 回落 zh-CN，其他值原样保留（含纯空白），"
									+ "小写去连字符后作 Redis 语言键：zhcn → companyProtocol，其他 → companyProtocol_{lang}）",
					example = "zh-CN",
					schema = @Schema(type = "string"))
			@RequestParam(value = "country_code", required = false) String countryCode) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data = shopProtocolSetService.get(companyId, type, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
