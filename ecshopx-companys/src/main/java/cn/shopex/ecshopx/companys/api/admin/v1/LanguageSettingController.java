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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysLanguageSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysLanguageSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysLanguageSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysLanguageSettingSetBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysLanguageSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.setting.LanguageSettingRedisService;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-语言设置", description = "公司多语言启用与默认语言设置的读取与保存")
@RestController("companysAdminV1LanguageSetting")
@RequestMapping("/api/v1")
public class LanguageSettingController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final LanguageSettingRedisService languageSettingRedisService;

	public LanguageSettingController(LanguageSettingRedisService languageSettingRedisService) {
		this.languageSettingRedisService = languageSettingRedisService;
	}

	@Operation(
			summary = "获取语言设置",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 跳过 GET。"
							+ " @Activated(routeAlias=setting.language.get)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " 无请求参数。读 Redis languageSetting:{companyId}：缺失/空白/读取或解析失败 → 默认设置"
							+ "（version=0、defaultLanguage=zh-CN、仅 zh-CN 启用、无 updatedAt），静默不报错。"
							+ " 成功 data 6 固定键：version（乐观锁版本）/defaultLanguage（canonical，非法存储归一 zh-CN）/"
							+ "enabledCount/languages（恒 6 行 FIXED_ORDER：zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU，"
							+ "行恒 4 键 code/displayName/enabled/sort）/configValid（默认语言已启用）/"
							+ "configWarning（恒有键，valid 时 null，否则 i18n 文案缺省「默认语言未启用，请保存修正配置」）"
							+ "条件 updatedAt（Unix 毫秒，仅已保存且可解析）。"
							+ " 无业务 422 形态（读取不抛业务异常）；401 Dingo（过滤器/拦截器）或包装 401001（控制器）；"
							+ "403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：Redis 只读；无写库、无第三方网络。",
			operationId = "companys.language.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 6 固定键 + 条件 updatedAt"
								+ "（languages 恒 6 行，行恒 4 键）。@Activated 失败也走 HTTP 200："
								+ "data.message + data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysLanguageSettingGetSuccessEnvelopeDoc.class,
													CompanysLanguageSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未保存过（version=0，仅 zh-CN 启用，无 updatedAt）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"version\":0,\"defaultLanguage\":\"zh-CN\","
															+ "\"enabledCount\":1,\"languages\":["
															+ "{\"code\":\"zh-CN\",\"displayName\":\"中文\",\"enabled\":true,\"sort\":1},"
															+ "{\"code\":\"en-CN\",\"displayName\":\"English\",\"enabled\":false,\"sort\":2},"
															+ "{\"code\":\"ar-SA\",\"displayName\":\"العربية\",\"enabled\":false,\"sort\":3},"
															+ "{\"code\":\"zh-TW\",\"displayName\":\"中文繁体\",\"enabled\":false,\"sort\":4},"
															+ "{\"code\":\"ja-JP\",\"displayName\":\"日本語\",\"enabled\":false,\"sort\":5},"
															+ "{\"code\":\"ru-RU\",\"displayName\":\"Русский\",\"enabled\":false,\"sort\":6}],"
															+ "\"configValid\":true,\"configWarning\":null}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "setting.language.get")
	@GetMapping(value = "/setting/language", name = "获取语言设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getLanguageSetting(HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data = languageSettingRedisService.getAdminSetting(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存语言设置",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog POST 写店铺日志。"
							+ " @Activated(routeAlias=setting.language.set)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " POST 双通道：query（首值非空白）与 JSON body 经 CompanysAdminRequestMerge 合并，同名键 body 优先；"
							+ "@FlexibleBody(required=false)，但空 merged 报「语言标识无效」422。"
							+ " 校验链：version 乐观锁（已保存过必传且匹配当前，否则「配置已被他人修改，请刷新后重试」422）；"
							+ "defaultLanguage 必填（空白「请选择默认语言后再保存」；canonical/别名归一后非 6 种「语言标识无效」）；"
							+ "languages 必填数组且恰好覆盖 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU 各一次"
							+ "（非数组/元素非对象/code 空白/非法/重复/缺种均「语言标识无效」422；enabled：Boolean true 或 trim 小写 \"true\"/\"1\"）；"
							+ "全禁用「至少开启一种语言后才能保存」；默认未开启「默认语言必须是已开启语言」；"
							+ "开启但部署 langue.list 不支持「当前部署不支持该语言」（均 422）。"
							+ " 整键覆盖写 Redis languageSetting:{companyId}（version+1、updatedAt 毫秒；"
							+ "序列化失败「companys 语言设置 JSON 序列化失败」/写入失败「companys 语言设置 Redis 写入失败」422）。"
							+ " 成功 data 恒 6 键：result=true/version[新]/defaultLanguage/enabledCount/languages[恒 6 行 4 键]/message[i18n 缺省「语言设置已保存」]。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：Redis 整键覆盖写；无数据库写、无第三方网络。",
			operationId = "companys.language.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存语言设置请求体（defaultLanguage/languages 必填；version 已保存过必传；空体报「语言标识无效」）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysLanguageSettingSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save",
															summary = "首次保存（开启中英文，默认中文）",
															value =
																	"{\"defaultLanguage\":\"zh-CN\",\"languages\":["
																			+ "{\"code\":\"zh-CN\",\"enabled\":true},{\"code\":\"en-CN\",\"enabled\":true},"
																			+ "{\"code\":\"ar-SA\",\"enabled\":false},{\"code\":\"zh-TW\",\"enabled\":false},"
																			+ "{\"code\":\"ja-JP\",\"enabled\":false},{\"code\":\"ru-RU\",\"enabled\":false}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 6 键（result/version/defaultLanguage/"
								+ "enabledCount/languages/message）。业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（语言标识无效 / 配置已被他人修改，请刷新后重试 / 请选择默认语言后再保存 / 至少开启一种语言后才能保存 /"
								+ " 默认语言必须是已开启语言 / 当前部署不支持该语言 / companys 语言设置 JSON 序列化失败 /"
								+ " companys 语言设置 Redis 写入失败）；@Activated 失败 data.status_code=500 + data.code。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysLanguageSettingSetSuccessEnvelopeDoc.class,
													CompanysLanguageSettingSetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 恒 6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":true,\"version\":1,"
															+ "\"defaultLanguage\":\"zh-CN\",\"enabledCount\":2,\"languages\":["
															+ "{\"code\":\"zh-CN\",\"displayName\":\"中文\",\"enabled\":true,\"sort\":1},"
															+ "{\"code\":\"en-CN\",\"displayName\":\"English\",\"enabled\":true,\"sort\":2},"
															+ "{\"code\":\"ar-SA\",\"displayName\":\"العربية\",\"enabled\":false,\"sort\":3},"
															+ "{\"code\":\"zh-TW\",\"displayName\":\"中文繁体\",\"enabled\":false,\"sort\":4},"
															+ "{\"code\":\"ja-JP\",\"displayName\":\"日本語\",\"enabled\":false,\"sort\":5},"
															+ "{\"code\":\"ru-RU\",\"displayName\":\"Русский\",\"enabled\":false,\"sort\":6}],"
															+ "\"message\":\"语言设置已保存\"}}"),
									@ExampleObject(
											name = "fail-version-conflict",
											summary = "乐观锁冲突（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"配置已被他人修改，请刷新后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-invalid-code",
											summary = "languages 未覆盖 6 种 / code 非法",
											value = "{\"data\":{\"message\":\"语言标识无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "setting.language.set")
	@PostMapping(value = "/setting/language", name = "保存语言设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> setLanguageSetting(
			HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = languageSettingRedisService.saveSetting(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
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
}
