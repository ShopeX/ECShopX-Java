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

package cn.shopex.ecshopx.members.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersWhitelistDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersWhitelistInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersWhitelistInfoEmptyEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersWhitelistInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersWhitelistListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersWhitelistListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersWhitelistUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersWhitelistUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersWhitelistUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.service.admin.MembersWhitelistCreateDataService;
import cn.shopex.ecshopx.members.service.admin.MembersWhitelistDeleteDataService;
import cn.shopex.ecshopx.members.service.admin.MembersWhitelistGetInfoService;
import cn.shopex.ecshopx.members.service.admin.MembersWhitelistGetListsService;
import cn.shopex.ecshopx.members.service.admin.MembersWhitelistUpdateDataService;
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
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.util.StringUtils;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-会员白名单", description = "会员白名单增删改查（members whitelist）")
@RestController("membersAdminV1Whitelist")
@RequestMapping("/api/v1/members/whitelist")
public class MembersWhitelistController {

	private final MembersWhitelistCreateDataService membersWhitelistCreateDataService;
	private final MembersWhitelistUpdateDataService membersWhitelistUpdateDataService;
	private final MembersWhitelistGetListsService membersWhitelistGetListsService;
	private final MembersWhitelistGetInfoService membersWhitelistGetInfoService;
	private final MembersWhitelistDeleteDataService membersWhitelistDeleteDataService;

	public MembersWhitelistController(
			MembersWhitelistCreateDataService membersWhitelistCreateDataService,
			MembersWhitelistUpdateDataService membersWhitelistUpdateDataService,
			MembersWhitelistGetListsService membersWhitelistGetListsService,
			MembersWhitelistGetInfoService membersWhitelistGetInfoService,
			MembersWhitelistDeleteDataService membersWhitelistDeleteDataService) {
		this.membersWhitelistCreateDataService = membersWhitelistCreateDataService;
		this.membersWhitelistUpdateDataService = membersWhitelistUpdateDataService;
		this.membersWhitelistGetListsService = membersWhitelistGetListsService;
		this.membersWhitelistGetInfoService = membersWhitelistGetInfoService;
		this.membersWhitelistDeleteDataService = membersWhitelistDeleteDataService;
	}

	@Operation(
			summary = "白名单列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **仅 Operator JWT**（OPERATOR_JWT_USER_DATA 属性缺失/非 Map，或 company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "query 3 键（均可选）：page（缺省 1，最小 1，否则 422「分页参数错误」）、pageSize（缺省 20，最小 1 上限 100，"
							+ "否则 422「每页显示数量最大100」）、mobile（**键存在但空白/非 CN 手机号 → 422「请填写正确的手机号」**；有效 → 加密精确匹配）。"
							+ "排序 created DESC, whitelist_id DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 total_count（long）/list（行 6 键，mobile/name 解密）/"
							+ "datapass_block（**固定 0**）。"
							+ "DB 异常未捕获 → 真实 500。副作用：无（只读；@DataPass 拦截器敏感数据放行审计）。"
							+ "@Activated(member.whitelist.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.whitelist.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 total_count/list/datapass_block(0)。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（分页参数错误 / 每页显示数量最大100 / 请填写正确的手机号）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersWhitelistListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersWhitelistListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（行 6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"whitelist_id\":1,"
															+ "\"company_id\":1,\"mobile\":\"13800138000\",\"name\":\"张三\",\"created\":1700000000,"
															+ "\"updated\":1700000000}],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "mobile 键存在但空白/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写正确的手机号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.whitelist.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id null/非数字抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1，最小 1；非数字/＜1 → 422「分页参数错误」）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20，最小 1，上限 100；超限 → 422「每页显示数量最大100」）",
			schema = @Schema(type = "integer", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "手机号（CN 手机号精确；**键存在但空白/非法 → 422「请填写正确的手机号」**）",
			schema = @Schema(type = "string"), example = "13800138000")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@DataPass
	@Activated(routeAlias = "member.whitelist.list")
	@GetMapping(value = "/list", name = "白名单列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getLists(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (merged.get("page") == null || !StringUtils.hasText(String.valueOf(merged.get("page")).trim())) {
			merged.put("page", "1");
		}
		if (merged.get("pageSize") == null || !StringUtils.hasText(String.valueOf(merged.get("pageSize")).trim())) {
			merged.put("pageSize", "20");
		}

		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> map = (Map<?, ?>) attr;
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}

		return ResponseEntity.ok(ApiResult.ok(membersWhitelistGetListsService.getLists(companyId, merged)));
	}

	@Operation(
			summary = "白名单详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **仅 Operator JWT**（OPERATOR_JWT_USER_DATA 属性缺失/非 Map，或 company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "**有效入参为 query id**（trim 空白/\"0\" → 422「id必填」；严格 Long.parseLong 非数字 → data=[]）；"
							+ "**path {id} 仅路由占位，pathId 未参与逻辑**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：命中 → data 为白名单行（恒 6 键，mobile/name 解密）；"
							+ "查无（含非数字/他公司）→ data 恒 []（空数组，不报错）。"
							+ "DB 异常未捕获 → 真实 500。副作用：无（只读）。"
							+ "@Activated(member.whitelist.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.whitelist.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为白名单行（恒 6 键）或空数组 []（非数字/查无/他公司）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（id必填）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersWhitelistInfoSuccessEnvelopeDoc.class,
													MembersWhitelistInfoEmptyEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersWhitelistInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（data 行 6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"whitelist_id\":1,\"company_id\":1,"
															+ "\"mobile\":\"13800138000\",\"name\":\"张三\",\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "非数字/查无（data 恒 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-id",
											summary = "query id 缺失/空白/0（嵌入 422）",
											value = "{\"data\":{\"message\":\"id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.whitelist.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id null/非数字抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.whitelist.info")
	@GetMapping(value = "/{id}", name = "白名单详情")
	@SuppressWarnings("unused")
	public ResponseEntity<ApiResult<Object>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "路由占位 ID（**未参与逻辑**）。**有效入参为同名 query id**（必填）："
					+ "trim 空白/\"0\" → 422「id必填」；严格 Long.parseLong 非数字 → data=[]；命中 → data 行 6 键",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("id") String pathId) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwtMap = (Map<?, ?>) attr;
		Object companyIdObj = jwtMap.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}

		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		Object raw = merged.get("id");
		String effectiveId = null;
		if (raw != null) {
			String q = String.valueOf(raw).trim();
			if (StringUtils.hasText(q)) {
				effectiveId = q;
			}
		}
		if (effectiveId == null || "0".equals(effectiveId)) {
			throw new ResourceException("id必填");
		}

		return ResponseEntity.ok(ApiResult.ok(membersWhitelistGetInfoService.getInfo(companyId, effectiveId)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@PostMapping(name = "创建白名单", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createData(
			HttpServletRequest request,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String mobileStr = resolveMergedScalarString("mobile", merged);
		String nameStr = resolveMergedScalarString("name", merged);

		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> map = (Map<?, ?>) attr;
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}

		return ResponseEntity.ok(
				ApiResult.ok(membersWhitelistCreateDataService.createData(companyId, mobileStr, nameStr)));
	}

	private static String resolveMergedScalarString(String key, Map<String, Object> merged) {
		Object v = merged.get(key);
		if (v == null) {
			return null;
		}
		if (v instanceof String) {
			return (String) v;
		}
		if (v instanceof Number) {
			return new BigDecimal(v.toString()).stripTrailingZeros().toPlainString();
		}
		throw new BadRequestException("参数格式错误");
	}

	@Operation(
			summary = "更新白名单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **仅 Operator JWT**（OPERATOR_JWT_USER_DATA 属性缺失/非 Map，或 company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "path 参数 id（空 → 422「缺少id」；严格 Long.parseLong 非数字/查无 → 422「未查询到更新数据」）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体仅 1 键 name（**必填**，trim 空白 → 422「缺少姓名」；字符串原样/数字转 plain string；其它类型 → 422「参数格式错误」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为更新后行（恒 6 键；**mobile 再加密密文**、name 明文）。"
							+ "DB 异常未捕获 → 真实 500。副作用（@Transactional）：UPDATE members_whitelist（name 加密 + updated）。"
							+ "@Activated(member.whitelist.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.whitelist.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新白名单请求体（仅 name 键，必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersWhitelistUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"name\":\"张三\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后行（恒 6 键，mobile 再加密密文）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（缺少id / 缺少姓名 / 参数格式错误 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersWhitelistUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersWhitelistUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 行 6 键，mobile 密文）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"whitelist_id\":1,\"company_id\":1,"
															+ "\"mobile\":\"\",\"name\":\"张三\",\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "姓名空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少姓名\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "id 非数字/查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.whitelist.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id null/非数字抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.whitelist.update")
	@PostMapping(value = "/{id}", name = "更新白名单", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "白名单主键 ID（空 → 422「缺少id」；非数字/查无 → 422「未查询到更新数据」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String nameStr = resolveMergedScalarString("name", merged);

		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> map = (Map<?, ?>) attr;
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}

		return ResponseEntity.ok(
				ApiResult.ok(membersWhitelistUpdateDataService.updateData(companyId, id, nameStr)));
	}

	@Operation(
			summary = "删除白名单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **仅 Operator JWT**（OPERATOR_JWT_USER_DATA 属性缺失/非 Map，或 company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "path 参数 id（trim 空白 → 422「缺少id」；LeadingNumberParser 前导数字解析，无数字 → 0）。无 body/query。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true；记录不存在亦幂等成功）。"
							+ "DB 异常未捕获 → 真实 500。副作用（@Transactional）：DELETE members_whitelist（company_id+whitelist_id）。"
							+ "**本方法无 @Activated**。",
			operationId = "member.whitelist.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（幂等）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（缺少id）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersWhitelistDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（幂等）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少id\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id null/非数字抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@DeleteMapping(value = "/{id}", name = "删除白名单")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "白名单主键 ID（trim 空白 → 422「缺少id」；LeadingNumberParser 前导数字解析）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("id") String id) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> map = (Map<?, ?>) attr;
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}

		return ResponseEntity.ok(
				ApiResult.ok(membersWhitelistDeleteDataService.deleteData(companyId, id)));
	}
}
