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

package cn.shopex.ecshopx.supplier.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.supplier.dto.admin.v1.SupplierRegisterRequest;
import cn.shopex.ecshopx.supplier.service.SupplierCheckService;
import cn.shopex.ecshopx.supplier.service.SupplierInfoService;
import cn.shopex.ecshopx.supplier.service.SupplierListService;
import cn.shopex.ecshopx.supplier.service.SupplierRegisterService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierCheckBodyDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierCheckSuccessEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierCheckBizFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierCheckActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierRegisterBodyDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierRegisterSuccessEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierRegisterBizFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierRegisterActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-供应商", description = "供应商入驻/信息/列表/审核（supplier）")
@RestController("supplierAdminV1Supplier")
@RequestMapping("/api/v1/supplier")
public class SupplierController {

	private final SupplierRegisterService supplierRegisterService;
	private final SupplierCheckService supplierCheckService;
	private final SupplierInfoService supplierInfoService;
	private final SupplierListService supplierListService;
	private final LangueProperties langueProperties;

	public SupplierController(
			SupplierRegisterService supplierRegisterService,
			SupplierCheckService supplierCheckService,
			SupplierInfoService supplierInfoService,
			SupplierListService supplierListService,
			LangueProperties langueProperties) {
		this.supplierRegisterService = supplierRegisterService;
		this.supplierCheckService = supplierCheckService;
		this.supplierInfoService = supplierInfoService;
		this.supplierListService = supplierListService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "供应商入驻",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id/operator_id 缺失/空白/非数字/≤0 → 各自 422）。"
					+ "**类型化 @FlexibleBody DTO（8 键全必填，未知键忽略；body null → 422「请求体不能为空」）**；**校验为服务内手动 Validator → "
					+ "违规 HTTP 200 嵌入 422**（多违规按固定字段顺序取第一条文案：供应商名称必填/联系人必填/请输入手机号（11 位纯数字）/营业执照有误(图片地址过长)（≤512）"
					+ "/请上传企微二维码（≤512）/请输入客服电话（≤50）/请输入银行名称（≤100）/请输入银行账号（≤100））。**upsert**：同公司同名记录属本人 operator"
					+ " → 覆盖更新；否则同名属他人 → 422「供应商名称不能重复」；本 operator 已有记录（不同名）→ 覆盖更新；均无 → 新建。**新建与覆盖均重置 is_check="
					+ "0（待审核）**。成功为标准 ApiResult {code:200,msg:success,data}（行恒 15 键，Carbon 时间对象）。副作用：INSERT sup"
					+ "plier + 多语言写表（supplier_name/contact/business_license/bank_name，请求语言分表）或 UPDATE（modify_ti"
					+ "me=now）；**方法无 @Transactional**。POST 触发 @ShopLog。@Activated(supplier.register) 失败 → HTTP "
					+ "200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "supplier.register",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SupplierRegisterBodyDoc.class),
											examples =
													@ExampleObject(
															name = "register-body",
															summary = "首次入驻（8 键全必填）",
													value =
													"{\"supplier_name\":\"示例供应商\",\"contact\":\"李四\",\"mobile\":\"13700137000\",\"business_li"
													+ "cense\":\"https://cdn.example.com/lic/5.jpg\",\"wechat_qrcode\":\"https://cdn.example.co"
													+ "m/qr/5.png\",\"service_tel\":\"400-000-0000\",\"bank_name\":\"示例银行\",\"bank_account\":\""
													+ "6222000000000000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 15 键（is_check=0）。"
								+ "业务/校验失败：data.status_code=422（文案清单见 SupplierRegisterBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierRegisterSuccessEnvelopeDoc.class,
													SupplierRegisterBizFailEnvelopeDoc.class,
													SupplierRegisterActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "入驻成功（15 键，待审核）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":5,\"company_id\":1,\"supplier_name\":"
													+ "\"示例供应商\",\"contact\":\"李四\",\"mobile\":\"13700137000\",\"business_license\":\"https://c"
													+ "dn.example.com/lic/5.jpg\",\"wechat_qrcode\":\"https://cdn.example.com/qr/5.png\",\"serv"
													+ "ice_tel\":\"400-000-0000\",\"bank_name\":\"示例银行\",\"bank_account\":\"6222000000000000\","
													+ "\"is_check\":0,\"audit_remark\":null,\"operator_id\":5,\"add_time\":{\"date\":\"2026-12-"
													+ "04 10:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"},\"modify_time\":{\"date\""
													+ ":\"2026-12-04 10:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"}}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "supplier_name 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"供应商名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "同名属他人（嵌入 422）",
											value = "{\"data\":{\"message\":\"供应商名称不能重复\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【supplier.register】\",\"status_code\":500,\"code\":40050"
													+ "0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierAuthFailDingoEnvelopeDoc.class,
													SupplierAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（方法无 @Transactional）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "supplier.register")
	@PostMapping(value = "/register", name = "供应商入驻")
	public ResponseEntity<ApiResult<Map<String, Object>>> register(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody SupplierRegisterRequest body) {
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		Object raw = httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		long operatorId = parsePositiveLongClaim(jwt, "operator_id", "operator_id 无效");
		String langTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data = supplierRegisterService.register(body, companyId, operatorId, langTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> m) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
	}

	private static long parsePositiveLongClaim(Map<String, Object> jwt, String key, String invalidMsg) {
		Object cid = jwt.get(key);
		if (cid == null) {
			throw new BadRequestException(invalidMsg);
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException(invalidMsg);
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		}
		if (result <= 0L) {
			throw new BadRequestException(invalidMsg);
		}
		return result;
	}

	@Operation(
			summary = "查询供应商信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id/operator_id 缺失/空白/非数字/≤0 → 各自 422）。"
					+ "无业务入参；只读，无写副作用。查询 supplier WHERE company_id+operator_id（JWT）LIMIT 1。成功为标准 ApiResult {cod"
					+ "e:200,msg:success,data:{supplier_info,filter}}：命中 → supplier_info 恒 15 键（add_time/modify"
					+ "_time Carbon 对象 {date 微秒串,timezone_type:3,timezone:PRC}，Asia/Shanghai）；**未命中 → supplier_"
					+ "info 恒 9 键全部空串（id 为空串非数值），仍成功**；filter 恒 2 键回显 JWT。@Activated(supplier.get_supplier_info"
					+ ") 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "supplier.get_supplier_info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={supplier_info,filter}"
								+ "（命中 15 键 / 未命中 9 键全空串）。"
								+ "业务失败：data.status_code=422（company_id 无效 / operator_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierInfoSuccessEnvelopeDoc.class,
													SupplierInfoBizFailEnvelopeDoc.class,
													SupplierInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（15 键，Carbon 时间对象）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"supplier_info\":{\"id\":5,\"company_id\":1"
													+ ",\"supplier_name\":\"示例供应商\",\"contact\":\"李四\",\"mobile\":\"13700137000\",\"business_li"
													+ "cense\":\"https://cdn.example.com/lic/5.jpg\",\"wechat_qrcode\":\"\",\"service_tel\":\"4"
													+ "00-000-0000\",\"bank_name\":\"示例银行\",\"bank_account\":\"6222000000000000\",\"is_check\":"
													+ "1,\"audit_remark\":\"资质齐全\",\"operator_id\":5,\"add_time\":{\"date\":\"2026-12-01 09:00:"
													+ "00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"},\"modify_time\":{\"date\":\"2026-1"
													+ "2-04 10:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"}},\"filter\":{\"company_"
													+ "id\":1,\"operator_id\":5}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未入驻（9 键全空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"supplier_info\":{\"id\":\"\",\"supplier_na"
											+ "me\":\"\",\"contact\":\"\",\"mobile\":\"\",\"business_license\":\"\",\"wechat_qrcode\":"
											+ "\"\",\"service_tel\":\"\",\"bank_name\":\"\",\"bank_account\":\"\"},\"filter\":{\"compan"
											+ "y_id\":1,\"operator_id\":5}}}"),
									@ExampleObject(
											name = "fail-operator",
											summary = "JWT operator_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"operator_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【supplier.get_supplier_info】\",\"status_code\":500,\"cod"
													+ "e\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierAuthFailDingoEnvelopeDoc.class,
													SupplierAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "supplier.get_supplier_info")
	@GetMapping(value = "/get_supplier_info", name = "查询供应商信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSupplierInfo(
			@Parameter(hidden = true) HttpServletRequest httpRequest) {
		Object raw = httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		long operatorId = parsePositiveLongClaim(jwt, "operator_id", "operator_id 无效");
		Map<String, Object> data = supplierInfoService.getSupplierInfo(companyId, operatorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "查询供应商列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "只读，无写副作用。查询限当前公司，id 倒序分页；query 全容错：page/pageSize 缺省 1/20（非法 → 0 再钳位 1）；supplier_name/mob"
					+ "ile trim 后 **LIKE 模糊**（按库内原值）；is_check BigDecimal 解析后**向下截断取整**过滤（非法忽略）。成功为标准 ApiResult "
					+ "{code:200,msg:success,data:{total_count,list,filter}}；行恒 18 键 + **条件键 check_state**（is_c"
					+ "heck 0/1/2 时按请求语言 i18n：待审核/审核通过/审核拒绝，根 bundle 英文）；**时间键为纯字符串 yyyy-MM-dd HH:mm:ss（Asia/Sh"
					+ "anghai）——与详情/审核的 Carbon 对象不同**；login_name 取当前公司 operators.login_name（缺失恒 \"?\"）；filter 回"
					+ "显 company_id+命中键（supplier_name|like/mobile|like/is_check）。@Activated(supplier.get_suppli"
					+ "er_list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopL"
					+ "og。",
			operationId = "supplier.get_supplier_list",
			parameters = {
				@Parameter(name = "is_check", in = ParameterIn.QUERY,
						description = "审核状态过滤（数字解析后向下截断取整（如 1.9→1）；非法/空白忽略；0=待审核 1=通过 2=拒绝）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "supplier_name", in = ParameterIn.QUERY,
						description = "供应商名称（trim 后 LIKE 模糊）", example = "示例",
						schema = @Schema(type = "string")),
				@Parameter(name = "mobile", in = ParameterIn.QUERY,
						description = "联系电话（trim 后 LIKE 模糊，按库内原值）", example = "137",
						schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（整数；缺省 → 1；非法/≤0 → 1）", example = "1",
						schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（整数；缺省 → 20；非法/≤0 → 1）", example = "20",
						schema = @Schema(type = "string", defaultValue = "20"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list,filter}"
								+ "（行恒 18 键+条件键 check_state）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierListSuccessEnvelopeDoc.class,
													SupplierListBizFailEnvelopeDoc.class,
													SupplierListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行（19 键含 check_state；filter 命中回显）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":5,\"comp"
													+ "any_id\":1,\"supplier_name\":\"示例供应商\",\"contact\":\"李四\",\"mobile\":\"13700137000\",\"b"
													+ "usiness_license\":\"https://cdn.example.com/lic/5.jpg\",\"wechat_qrcode\":\"\",\"service"
													+ "_tel\":\"400-000-0000\",\"bank_name\":\"示例银行\",\"bank_account\":\"6222000000000000\",\"i"
													+ "s_check\":1,\"audit_remark\":\"资质齐全\",\"adapay_mch_id\":null,\"wx_openid\":null,\"operat"
													+ "or_id\":5,\"add_time\":\"2026-12-01 09:00:00\",\"modify_time\":\"2026-12-04 10:00:00\","
													+ "\"check_state\":\"审核通过\",\"login_name\":\"supplier001\"}],\"filter\":{\"company_id\":1,"
													+ "\"supplier_name|like\":\"示例\",\"is_check\":1}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无供应商",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],\"filter\":{\""
											+ "company_id\":1}}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【supplier.get_supplier_list】\",\"status_code\":500,\"cod"
													+ "e\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierAuthFailDingoEnvelopeDoc.class,
													SupplierAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "supplier.get_supplier_list")
	@GetMapping(value = "/get_supplier_list", name = "查询供应商列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSupplierList(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(name = "is_check", required = false) String isCheck,
			@Parameter(hidden = true) @RequestParam(name = "supplier_name", required = false) String supplierName,
			@Parameter(hidden = true) @RequestParam(name = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSizeRaw) {
		Object raw = httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");

		String supplierForService = null;
		if (supplierName != null) {
			String t = supplierName.trim();
			supplierForService = t.isEmpty() ? null : t;
		}
		String mobileForService = null;
		if (mobile != null) {
			String t = mobile.trim();
			mobileForService = t.isEmpty() ? null : t;
		}

		String langTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data = supplierListService.getSupplierList(
				companyId, isCheck, supplierForService, mobileForService, pageRaw, pageSizeRaw, langTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "审核供应商",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**@FlexibleBody(required=false) Map**：id/is_check/audit_remark 各键 body 优先、同名 query/form "
					+ "兜底；wx_openid 被读取但**丢弃不生效**。id/is_check 宽松解析（非法 → 0）。is_check=0 → 422「请选择审核结果」；=2 且备注空白 →"
					+ " 422「请输入审核备注」；**其他非零值原样落库（不限 1/2）**。副作用：UPDATE supplier SET is_check/audit_remark/modify"
					+ "_time WHERE company_id+id；**影响 0 行（ID 不存在/跨公司）→ 200 成功 data=true（布尔）**；命中 → data=更新后行恒 1"
					+ "5 键（add_time/modify_time 为 **PHP Carbon 风格对象** {date:yyyy-MM-dd HH:mm:ss.微秒,timezone_typ"
					+ "e:3,timezone:PRC}，Asia/Shanghai；modify_time 用本次写入时刻；mobile/bank_account 明文）。POST 触发 @Sho"
					+ "pLog。@Activated(supplier.check_supplier) 失败 → HTTP 200 + data.status_code=500 + data.cod"
					+ "e（400500/400002/42014）。",
			operationId = "supplier.check_supplier",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SupplierCheckBodyDoc.class),
											examples =
													@ExampleObject(
															name = "check-body",
															summary = "审核通过（键亦可走 query）",
													value =
													"{\"id\":5,\"is_check\":1,\"audit_remark\":\"资质齐全\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data=更新后行（15 键）或 true（无匹配行）。"
								+ "业务/参数失败：data.status_code=422（请选择审核结果 / 请输入审核备注 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierCheckSuccessEnvelopeDoc.class,
													SupplierCheckBizFailEnvelopeDoc.class,
													SupplierCheckActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "审核成功（15 键，Carbon 时间对象）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":5,\"company_id\":1,\"supplier_name\":"
													+ "\"示例供应商\",\"contact\":\"李四\",\"mobile\":\"13700137000\",\"business_license\":\"https://c"
													+ "dn.example.com/lic/5.jpg\",\"wechat_qrcode\":\"\",\"service_tel\":\"400-000-0000\",\"ban"
													+ "k_name\":\"示例银行\",\"bank_account\":\"6222000000000000\",\"is_check\":1,\"audit_remark\":"
													+ "\"资质齐全\",\"operator_id\":1,\"add_time\":{\"date\":\"2026-12-01 09:00:00.000000\",\"timez"
													+ "one_type\":3,\"timezone\":\"PRC\"},\"modify_time\":{\"date\":\"2026-12-04 10:00:00.00000"
													+ "0\",\"timezone_type\":3,\"timezone\":\"PRC\"}}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "无匹配行（data=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":true}"),
									@ExampleObject(
											name = "fail-check",
											summary = "is_check 缺失/0（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择审核结果\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-remark",
											summary = "拒绝但备注空（嵌入 422）",
											value = "{\"data\":{\"message\":\"请输入审核备注\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【supplier.check_supplier】\",\"status_code\":500,\"code\""
													+ ":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierAuthFailDingoEnvelopeDoc.class,
													SupplierAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "supplier.check_supplier")
	@PostMapping(value = "/check_supplier", name = "审核供应商")
	public ResponseEntity<ApiResult<Object>> checkSupplier(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawId = mergeInput(httpRequest, body, "id");
		Object rawIsCheck = mergeInput(httpRequest, body, "is_check");
		Object rawAuditRemark = mergeInput(httpRequest, body, "audit_remark");
		mergeInput(httpRequest, body, "wx_openid");

		long supplierId = parseLongDefaultZero(rawId);
		long isCheck = parseLongDefaultZero(rawIsCheck);
		String auditRemark = normalizeAuditRemark(rawAuditRemark);

		Object rawJwt = httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");

		Object data = supplierCheckService.checkSupplier(companyId, supplierId, isCheck, auditRemark);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Object mergeInput(HttpServletRequest httpRequest, Map<String, Object> body, String key) {
		if (body != null && body.containsKey(key)) {
			return body.get(key);
		}
		return httpRequest.getParameter(key);
	}

	private static long parseLongDefaultZero(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return 0L;
			}
			try {
				return Long.parseLong(t);
			} catch (NumberFormatException ex) {
				return 0L;
			}
		}
		String t = String.valueOf(raw).trim();
		if (!StringUtils.hasText(t)) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException ex) {
			return 0L;
		}
	}

	private static String normalizeAuditRemark(Object raw) {
		if (raw == null) {
			return "";
		}
		if (raw instanceof String s) {
			return s.trim();
		}
		return String.valueOf(raw).trim();
	}
}
