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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthAddBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthDelActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthDelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthEnableActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthEnableBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthEnableSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthListParamTypeFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRegionauthUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthCreateService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthDelService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthDetailService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthEnableService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthListService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthUpdateService;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
@Tag(name = "管理端-地区权限", description = "地区权限的列表/详情/添加/修改/删除/状态操作")
@RestController("companysAdminV1Regionauth")
@RequestMapping("/api/v1")
public class RegionauthController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final RegionauthCreateService regionauthCreateService;
	private final RegionauthEnableService regionauthEnableService;
	private final RegionauthUpdateService regionauthUpdateService;
	private final RegionauthDelService regionauthDelService;
	private final RegionauthListService regionauthListService;
	private final RegionauthDetailService regionauthDetailService;

	public RegionauthController(
			RegionauthCreateService regionauthCreateService,
			RegionauthEnableService regionauthEnableService,
			RegionauthUpdateService regionauthUpdateService,
			RegionauthDelService regionauthDelService,
			RegionauthListService regionauthListService,
			RegionauthDetailService regionauthDetailService) {
		this.regionauthCreateService = regionauthCreateService;
		this.regionauthEnableService = regionauthEnableService;
		this.regionauthUpdateService = regionauthUpdateService;
		this.regionauthDelService = regionauthDelService;
		this.regionauthListService = regionauthListService;
		this.regionauthDetailService = regionauthDetailService;
	}

	@Operation(
			summary = "地区权限列表",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 跳过 GET。"
							+ " @Activated(routeAlias=company.regionauth.list)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " 4 个可选 query：page（Integer，>0 生效否则 1，仅 pageSize>0 时参与分页）、"
							+ "pageSize（Integer，>0 分页[Page searchCount=false]否则全量）、"
							+ "regionauth_id（非空白时 trim 解析 long 等值过滤，非数字「参数错误」422）、"
							+ "state（**键出现即等值过滤**：trim 后空串或非整数「参数错误」422；缺省 in(0,1) 不含 -1 删除）。"
							+ " page/pageSize 非数值 → Spring 类型不匹配 → **真实 HTTP 400** 标准信封"
							+ "「参数类型错误: page/pageSize」（data 省略）。"
							+ " 成功 data 恒 2 键：total_count（Long，过滤条件下计数）+ list（行恒 6 键："
							+ "regionauth_id/regionauth_name[可 null]/state[0 禁用/1 正常/-1 删除]/company_id/created/updated[可 null]，"
							+ "created 倒序；空结果 []）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422（参数错误）；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：DB 只读 companys_regionauth（count + list/page）；无写库、无 Redis、无第三方网络。",
			operationId = "companys.regionauth.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行恒 6 键）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422（参数错误：regionauth_id 非数字 /"
								+ " state 空串或非整数）；@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRegionauthListSuccessEnvelopeDoc.class,
													CompanysRegionauthListActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行恒 6 键，created 倒序）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":["
															+ "{\"regionauth_id\":2,\"regionauth_name\":\"华南区\",\"state\":1,\"company_id\":100,"
															+ "\"created\":1700000100,\"updated\":1700000100},"
															+ "{\"regionauth_id\":1,\"regionauth_name\":\"华东区\",\"state\":0,\"company_id\":100,"
															+ "\"created\":1700000000,\"updated\":null}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空结果",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "state 空串 / regionauth_id 非数字（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（Spring MethodArgumentTypeMismatchException → GlobalExceptionHandler.handleTypeMismatch）："
								+ "page/pageSize 非数值 → ApiResult.fail(400, \"参数类型错误: \" + 参数名)（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysRegionauthListParamTypeFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "param-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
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
	@Activated(routeAlias = "company.regionauth.list")
	@GetMapping(value = "/regionauth", produces = MediaType.APPLICATION_JSON_VALUE, name = "地区权限列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getlist(
			HttpServletRequest request,
			@Parameter(
							name = "page",
							in = ParameterIn.QUERY,
							required = false,
							description = "页码（可选；Integer，>0 生效否则按 1；仅 pageSize>0 时参与分页；非数值 → HTTP 400 参数类型错误）",
							example = "1",
							schema = @Schema(type = "integer"))
					@RequestParam(name = "page", required = false) Integer page,
			@Parameter(
							name = "pageSize",
							in = ParameterIn.QUERY,
							required = false,
							description = "每页条数（可选；Integer，>0 分页[不再二次计数]否则全量返回；非数值 → HTTP 400 参数类型错误）",
							example = "20",
							schema = @Schema(type = "integer"))
					@RequestParam(name = "pageSize", required = false) Integer pageSize,
			@Parameter(
							name = "regionauth_id",
							in = ParameterIn.QUERY,
							required = false,
							description = "地区权限 ID 过滤（可选；非空白时 trim 解析 long 等值过滤；非数字「参数错误」422；空白等同未传）",
							example = "1",
							schema = @Schema(type = "string"))
					@RequestParam(name = "regionauth_id", required = false) String regionauthIdRaw,
			@Parameter(
							name = "state",
							in = ParameterIn.QUERY,
							required = false,
							description = "状态过滤（可选；**键出现即等值过滤**：trim 后空串或非整数「参数错误」422；"
									+ "0 禁用 / 1 正常 / -1 删除；缺省 in(0,1) 不含删除）",
							example = "1",
							schema = @Schema(type = "string"))
					@RequestParam(name = "state", required = false) String stateRaw) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Long regionauthIdOrNull = null;
		if (regionauthIdRaw != null && !regionauthIdRaw.isBlank()) {
			try {
				regionauthIdOrNull = Long.parseLong(regionauthIdRaw.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("参数错误");
			}
		}
		boolean stateParamPresent = stateRaw != null;
		Integer stateOrNull = null;
		if (stateParamPresent) {
			String trimmed = stateRaw.trim();
			if (trimmed.isEmpty()) {
				throw new BadRequestException("参数错误");
			}
			try {
				stateOrNull = Integer.parseInt(trimmed);
			} catch (NumberFormatException e) {
				throw new BadRequestException("参数错误");
			}
		}
		Map<String, Object> data =
				regionauthListService.getlist(
						companyId, page, pageSize, regionauthIdOrNull, stateOrNull, stateParamPresent);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "地区权限详情",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true, notFound=false)；@ShopLog 跳过 GET。"
							+ " @Activated(routeAlias=company.regionauth.info)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " path id（路由正则 [0-9]+；非数字路径不匹配本路由 → 404 标准信封「资源不存在」）："
							+ "trim 解析 long，超出 Long 范围「参数错误」422。"
							+ " 查询 company_id + regionauth_id + state in(0,1)（不含 -1 删除）；无匹配「数据不存在」422。"
							+ " 成功 data 为单行对象恒 6 键：regionauth_id/regionauth_name[可 null]/state[0 禁用/1 正常]/"
							+ "company_id/created/updated[可 null]（与列表行同构）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：DB 只读 companys_regionauth selectOne；无写库、无 Redis、无第三方网络。",
			operationId = "companys.regionauth.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 为单行对象恒 6 键。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422（参数错误[id 超 Long 范围] / 数据不存在）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRegionauthInfoSuccessEnvelopeDoc.class,
													CompanysRegionauthInfoActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（data 单行恒 6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"regionauth_id\":1,"
															+ "\"regionauth_name\":\"华东区\",\"state\":1,\"company_id\":100,"
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "无匹配（含已删除 state=-1；HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"数据不存在\",\"status_code\":422}}"),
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
	@Activated(routeAlias = "company.regionauth.info")
	@GetMapping(
			value = "/regionauth/{id:[0-9]+}",
			produces = MediaType.APPLICATION_JSON_VALUE,
			name = "地区权限详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getinfo(
			HttpServletRequest request,
			@Parameter(
							name = "id",
							in = ParameterIn.PATH,
							required = true,
							description = "地区权限 ID（路由正则 [0-9]+；trim 解析 long，超 Long 范围「参数错误」422；"
									+ "非数字路径不匹配本路由 → 404）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("id") String id) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		long rid;
		try {
			rid = Long.parseLong(id.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数错误");
		}
		Map<String, Object> data = regionauthDetailService.getinfo(companyId, rid);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "地区权限添加",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog POST 写店铺日志。"
							+ " @Activated(routeAlias=company.regionauth.add)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " 请求体 @FlexibleBody Map（缺省 required=true，空体「请求体不能为空」422；不合并 query）："
							+ "仅读 regionauth_name 一键（null/非字符串 String.valueOf 归一后 trim；空「地区名称不能为空」422；"
							+ ">50「地区名称长度不能超过50」422），其余键忽略。"
							+ " 成功 data 恒 1 键 status=true（不回显新行）；新行 state=1、created=updated=当前 Unix 秒。"
							+ " 插入违反约束（DataIntegrityViolationException）或自增 ID null/≤0 →「操作失败」422。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：**DB 写 companys_regionauth insert**；无 Redis、无第三方网络。",
			operationId = "companys.regionauth.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "地区权限添加请求体（仅 regionauth_name 一键；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysRegionauthAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add",
															summary = "新增地区权限",
															value = "{\"regionauth_name\":\"华东区\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请求体不能为空 / 地区名称不能为空 / 地区名称长度不能超过50 / 操作失败）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRegionauthAddSuccessEnvelopeDoc.class,
													CompanysRegionauthAddActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（data 恒 1 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-name-empty",
											summary = "地区名称为空（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"地区名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name-too-long",
											summary = "地区名称超过 50",
											value = "{\"data\":{\"message\":\"地区名称长度不能超过50\",\"status_code\":422}}"),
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
	@Activated(routeAlias = "company.regionauth.add")
	@PostMapping(value = "/regionauth", name = "地区权限添加")
	public ResponseEntity<ApiResult<Map<String, Object>>> add(
			HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		regionauthCreateService.create(body == null ? Map.of() : body, companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "地区权限修改",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 写店铺日志（非 GET）。"
							+ " @Activated(routeAlias=company.regionauth.update)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " path id（String，无路由正则；原样作 SQL 参数 regionauth_id={id}）。"
							+ " 双通道：query 经 FlexibleHttpServletParameterMap.toObjectMap（值 trim、括号键折叠）并入，"
							+ "JSON body（@FlexibleBody required=false）同名键覆盖；仅读 regionauth_name 一键"
							+ "（stringValue 归一 trim；空「地区名称不能为空」422；>50「地区名称长度不能超过50」422；其余键忽略）。"
							+ " UPDATE companys_regionauth SET regionauth_name=trim 值, updated=当前 Unix 秒 "
							+ "WHERE regionauth_id={id} AND company_id=JWT AND state=1；影响行≤0 →「操作失败」422。"
							+ " 成功 data 恒 1 键 status=true（不回显修改值）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：**DB 写 companys_regionauth UPDATE（仅 state=1 行）**；无 Redis、无第三方网络。",
			operationId = "companys.regionauth.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "地区权限修改请求体（仅 regionauth_name 一键；可改用等价 query 传参；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysRegionauthUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update",
															summary = "修改地区名称",
															value = "{\"regionauth_name\":\"华东区\"}"))),
			parameters = {
				@Parameter(
						name = "regionauth_name",
						in = ParameterIn.QUERY,
						required = false,
						description = "地区名称（query 等价通道，body 同名键优先；整体必填：缺失/trim 空「地区名称不能为空」422；"
								+ ">50「地区名称长度不能超过50」422）",
						example = "华东区",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（地区名称不能为空 / 地区名称长度不能超过50 / 操作失败[无 state=1 匹配行]）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRegionauthUpdateSuccessEnvelopeDoc.class,
													CompanysRegionauthUpdateActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（data 恒 1 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-name-empty",
											summary = "地区名称缺失/空（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"地区名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-row",
											summary = "无 state=1 匹配行",
											value = "{\"data\":{\"message\":\"操作失败\",\"status_code\":422}}"),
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
	@Activated(routeAlias = "company.regionauth.update")
	@PutMapping(value = "/regionauth/{id}", name = "地区权限修改")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			HttpServletRequest request,
			@Parameter(
							name = "id",
							in = ParameterIn.PATH,
							required = true,
							description = "地区权限 ID（String，无路由正则；原样作 SQL 参数；仅 state=1 行可改，"
									+ "无匹配/非数字 →「操作失败」422）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String regionauthIdPath = id == null ? "" : id;
		Map<String, Object> params = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			for (Map.Entry<String, Object> e : body.entrySet()) {
				params.put(e.getKey(), e.getValue());
			}
		}
		Object regionauthNameRaw = params.get("regionauth_name");
		regionauthUpdateService.update(companyId, regionauthIdPath, regionauthNameRaw);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "地区权限删除",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 写店铺日志（非 GET）。"
							+ " @Activated(routeAlias=company.regionauth.dell，源码即双 l)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " path id（String，无路由正则；原样作为 SQL 参数 regionauth_id={id}，不做数值解析）。"
							+ " **软删除**：UPDATE companys_regionauth SET state=-1, updated=当前 Unix 秒 "
							+ "WHERE regionauth_id={id} AND company_id=JWT AND state=1；"
							+ "影响行≤0（不存在/已删除 state=-1/禁用 state=0/非数字 id）→「操作失败」422。"
							+ " 成功 data 恒 1 键 status=true。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：**DB 写 companys_regionauth 软删除 UPDATE**；无 Redis、无第三方网络。",
			operationId = "companys.regionauth.del")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422（操作失败：无 state=1 匹配行）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRegionauthDelSuccessEnvelopeDoc.class,
													CompanysRegionauthDelActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "软删除成功（data 恒 1 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-no-row",
											summary = "无 state=1 匹配行（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"操作失败\",\"status_code\":422}}"),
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
	@Activated(routeAlias = "company.regionauth.dell")
	@DeleteMapping(value = "/regionauth/{id}", name = "地区权限删除")
	public ResponseEntity<ApiResult<Map<String, Object>>> del(
			HttpServletRequest request,
			@Parameter(
							name = "id",
							in = ParameterIn.PATH,
							required = true,
							description = "地区权限 ID（String，无路由正则；原样作 SQL 参数；仅 state=1 行可删，"
									+ "无匹配/非数字 →「操作失败」422）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("id") String id) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String regionauthIdPath = id == null ? "" : id;
		regionauthDelService.del(companyId, regionauthIdPath);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "地区权限状态操作",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 写店铺日志（非 GET）。"
							+ " @Activated(routeAlias=company.regionauth.enable)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " path id（String，无路由正则；原样作 SQL 参数 regionauth_id={id}）。"
							+ " 双通道：query 经 FlexibleHttpServletParameterMap.toObjectMap（值 trim、括号键折叠）并入，"
							+ "JSON body（@FlexibleBody required=false）同名键覆盖；仅读 enable 一键："
							+ "Boolean true / 数值 1 / 字符串 trim 解析为 1（\"1\"/\"1.0\"）→ state=1 启用；"
							+ "其余（含缺失/null/false/0/\"0\"/空串/非数字串/其他数值）→ state=0 禁用。"
							+ " UPDATE companys_regionauth SET state=归一值, updated=当前 Unix 秒 "
							+ "WHERE regionauth_id={id} AND company_id=JWT（**无 state 过滤**，0/1/-1 行均可更新）；"
							+ "影响行≤0（不存在/非数字 id）→「操作失败」422。"
							+ " 成功 data 恒 1 键 status=true（不回显新状态）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：**DB 写 companys_regionauth UPDATE state**；无 Redis、无第三方网络。",
			operationId = "companys.regionauth.enable",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "地区权限状态操作请求体（仅 enable 一键；可改用等价 query 传参；缺失即禁用；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysRegionauthEnableBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "enable-on",
														summary = "启用（state=1）",
														value = "{\"enable\":1}"),
												@ExampleObject(
														name = "enable-off",
														summary = "禁用（state=0；缺失同效）",
														value = "{\"enable\":0}")
											})),
			parameters = {
				@Parameter(
						name = "enable",
						in = ParameterIn.QUERY,
						required = false,
						description = "启用开关（query 等价通道，body 同名键优先；\"1\" 启用，其余含缺失禁用）",
						example = "1",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422（操作失败：无匹配行）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRegionauthEnableSuccessEnvelopeDoc.class,
													CompanysRegionauthEnableActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "状态操作成功（data 恒 1 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-no-row",
											summary = "无匹配行（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"操作失败\",\"status_code\":422}}"),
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
	@Activated(routeAlias = "company.regionauth.enable")
	@PutMapping(value = "/regionauth/enable/{id}", name = "地区权限状态操作")
	public ResponseEntity<ApiResult<Map<String, Object>>> enable(
			HttpServletRequest request,
			@Parameter(
							name = "id",
							in = ParameterIn.PATH,
							required = true,
							description = "地区权限 ID（String，无路由正则；原样作 SQL 参数；无 state 过滤，"
									+ "不存在/非数字 →「操作失败」422）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String regionauthIdPath = id == null ? "" : id;
		Map<String, Object> params = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			for (Map.Entry<String, Object> e : body.entrySet()) {
				params.put(e.getKey(), e.getValue());
			}
		}
		Object enableRaw = params.get("enable");
		regionauthEnableService.enable(companyId, regionauthIdPath, enableRaw);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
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
