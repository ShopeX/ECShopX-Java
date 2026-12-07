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

package cn.shopex.ecshopx.orders.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRightsListParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRightsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRightsDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRightsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRightsCodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRightsCodeSuccessDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRightsLogListParam422EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRightsLogListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsCodeService;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsDetailService;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsLogListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-权益", description = "H5/wxapp 会员权益（次卡）列表、详情、核销码与核销记录")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = true)
@FrontAuth
@RestController("ordersFrontV1Rights")
@RequestMapping("/api/v1/h5app/wxapp")
public class RightsController {

	private final RightsFrontWxappGetRightsListService rightsFrontWxappGetRightsListService;
	private final RightsFrontWxappGetRightsDetailService rightsFrontWxappGetRightsDetailService;
	private final RightsFrontWxappGetRightsLogListService rightsFrontWxappGetRightsLogListService;
	private final RightsFrontWxappGetRightsCodeService rightsFrontWxappGetRightsCodeService;

	public RightsController(
			RightsFrontWxappGetRightsListService rightsFrontWxappGetRightsListService,
			RightsFrontWxappGetRightsDetailService rightsFrontWxappGetRightsDetailService,
			RightsFrontWxappGetRightsLogListService rightsFrontWxappGetRightsLogListService,
			RightsFrontWxappGetRightsCodeService rightsFrontWxappGetRightsCodeService) {
		this.rightsFrontWxappGetRightsListService = rightsFrontWxappGetRightsListService;
		this.rightsFrontWxappGetRightsDetailService = rightsFrontWxappGetRightsDetailService;
		this.rightsFrontWxappGetRightsLogListService = rightsFrontWxappGetRightsLogListService;
		this.rightsFrontWxappGetRightsCodeService = rightsFrontWxappGetRightsCodeService;
	}

	@Operation(
			summary = "核销记录",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "H5 claims 属性全缺或 company_id≤0 → 真实 401 固定文案。无 body。"
							+ "page/pageSize **必填正整数**（缺失/空白/非整数/page<1/pageSize<1 或 >50 → BadRequestException "
							+ "**嵌入 422 覆写** 获取权益列表出错，fieldErrors 携带 validation.* 码但 DINGO 信封不展开）。"
							+ "**user_id 宽松 falsy → data={list:[],total_count:[]}**（total_count 空数组形态）。"
							+ "rights_log 按 company+user 过滤 created DESC；行 12 键（consum_time=end_time 字符串域原样；"
							+ "salesperson_mobile 旧加密解密失败回退原值；store_name 查 wx_shops 查无 → 空串）。只读无副作用。",
			operationId = "h5app.wxapp.rightsLogs",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = true,
						description = "页码（**必填**正整数；缺失/空白/非整数/<1 → 嵌入 422 获取权益列表出错）",
						schema = @Schema(type = "integer"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = true,
						description = "每页条数（**必填**；1-50，越界/非整数 → 422 同文案）",
						schema = @Schema(type = "integer", minimum = "1", maximum = "50"), example = "20")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={total_count,list}（行 12 键）；user_id falsy → {list:[],total_count:[]}。"
								+ "失败同 200：**嵌入 422** 获取权益列表出错（BadRequest 覆写）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontRightsLogListSuccessEnvelopeDoc.class,
									OrdersFrontRightsLogListSuccessEnvelopeDoc.OrdersFrontRightsLogListEarlyEmptyEnvelopeDoc.class,
									OrdersFrontRightsLogListParam422EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销记录分页（行 12 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":[{\"rights_id\":1,\"user_id\":101,"
															+ "\"company_id\":38,\"shop_id\":\"1\",\"rights_name\":\"洗车次卡\",\"consum_num\":1,"
															+ "\"rights_subname\":\"10 次\",\"attendant\":\"张三\",\"consum_time\":\"2026-12-07 10:00:00\","
															+ "\"created\":1765123200,\"salesperson_mobile\":\"13800000000\",\"store_name\":\"示例门店\"}]}}"),
									@ExampleObject(
											name = "success-early-empty",
											summary = "user_id falsy 早退（total_count 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":[]}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "分页参数非法（BadRequest 嵌入 422 覆写）",
											value = "{\"data\":{\"message\":\"获取权益列表出错\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 H5 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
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
	@GetMapping(
			value = "/rightsLogs",
			name = "核销记录",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getRightsLogList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> body = rightsFrontWxappGetRightsLogListService.getRightsLogList(request, auth);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "权益列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "H5 claims 属性全缺或 company_id≤0 → 真实 401 固定文案。无 body。"
							+ "page/pageSize **必填正整数**（缺失/空白/非整数/page<1/pageSize<1 或 >50 → **嵌入 400** 获取权益列表出错）；"
							+ "valid 可选（键存在时仅 \"0\"/\"1\"，其余 → 400 同文案；1 有效/0 失效过滤）。"
							+ "**user_id 宽松 falsy → data={list:[],total_count:[]}**（total_count 空数组形态）。"
							+ "行 22 键（后台 OrdersRightsListRow 同源；**order_id 本入口 String，null → 空串**；mobile 解密明文；"
							+ "is_valid/total_surplus_num 按不限次/剩余次数计算）。只读无副作用。",
			operationId = "h5app.wxapp.rights",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = true,
						description = "页码（**必填**正整数；缺失/空白/非整数/<1 → 嵌入 400 获取权益列表出错）",
						schema = @Schema(type = "integer"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = true,
						description = "每页条数（**必填**；1-50，越界/非整数 → 400 同文案）",
						schema = @Schema(type = "integer", minimum = "1", maximum = "50"), example = "20"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "valid", required = false,
						description = "有效性过滤（可选；**键存在时仅 \"0\"/\"1\"**；1 有效〔未到期或不限次/剩余>0〕/0 失效；其余 → 400）",
						schema = @Schema(type = "string", allowableValues = {"0", "1"}), example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={total_count,list}（行 22 键）；user_id falsy → {list:[],total_count:[]}。"
								+ "失败同 200：**嵌入 400** 获取权益列表出错。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontRightsListSuccessEnvelopeDoc.class,
									OrdersFrontRightsListSuccessEnvelopeDoc.OrdersFrontRightsListEarlyEmptyEnvelopeDoc.class,
									OrdersFrontRightsListParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "权益分页（行 22 键，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":3,\"list\":[{\"rights_id\":1,\"user_id\":101,"
															+ "\"company_id\":38,\"can_reservation\":1,\"rights_name\":\"洗车次卡\",\"rights_subname\":\"10 次\","
															+ "\"rights_from\":\"order\",\"mobile\":\"13800000000\",\"total_num\":10,\"total_consum_num\":2,"
															+ "\"start_time\":1765000000,\"end_time\":1795000000,\"order_id\":\"202612070001\","
															+ "\"label_infos\":[],\"status\":\"normal\",\"is_not_limit_num\":2,\"is_valid\":true,"
															+ "\"total_surplus_num\":8,\"operator_desc\":\"\",\"created\":1765000000,\"updated\":1765000000}]}}"),
									@ExampleObject(
											name = "success-early-empty",
											summary = "user_id falsy 早退（total_count 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":[]}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "分页参数非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"获取权益列表出错\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 H5 claims 全缺/company_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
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
	@GetMapping(value = "/rights", name = "权益列表")
	public ApiResult<Map<String, Object>> getRightsList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		return ApiResult.ok(rightsFrontWxappGetRightsListService.getRightsList(request, auth));
	}

	@Operation(
			summary = "权益详情",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "H5 claims 属性全缺 → 真实 401 固定文案。无 query/body 业务入参。"
							+ "path rights_id 必填（空白/非 Long/<1 → BadRequestException **嵌入 422 覆写** 获取权益详情出错）。"
							+ "查无 → 422 rights_id={N}的权益不存在；**归属校验在解密组装前**：company 不符/claims.user_id≤0/非本人 → "
							+ "422 获取权益信息有误，请确认权益 ID。"
							+ "data 21 键 + 条件 total_surplus_num（限次=2 剩余/不限次=1 → -1/其余不输出）；"
							+ "can_reservation **布尔**（区别列表 0/1）；order_id 域 Long 原样可 null；server_time 服务端秒。只读无副作用。",
			operationId = "h5app.wxapp.rights.detail",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH,
						name = "rights_id",
						required = true,
						description = "权益自增 ID（**必填**；空白/非 Long/<1 → 嵌入 422 获取权益详情出错；查无 → 422 权益不存在）",
						schema = @Schema(type = "string"),
						example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data 21 键 + 条件 total_surplus_num。失败同 200：嵌入 422（path 校验覆写/权益不存在/归属校验）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontRightsDetailSuccessEnvelopeDoc.class,
									OrdersFrontRightsDetailBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "权益详情（21 键 + 条件剩余次数）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"rights_id\":1,\"user_id\":101,\"company_id\":38,"
															+ "\"can_reservation\":true,\"rights_name\":\"洗车次卡\",\"rights_subname\":\"10 次\",\"total_num\":10,"
															+ "\"total_consum_num\":2,\"is_not_limit_num\":2,\"status\":\"normal\",\"start_time\":1765000000,"
															+ "\"end_time\":1795000000,\"created\":1765000000,\"updated\":1765000000,\"order_id\":202612070001,"
															+ "\"rights_from\":\"order\",\"operator_desc\":\"\",\"label_infos\":[],\"total_surplus_num\":8,"
															+ "\"is_valid\":true,\"server_time\":1765123200}}"),
									@ExampleObject(
											name = "fail-owner",
											summary = "非本人/租户不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取权益信息有误，请确认权益 ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "path 非法（BadRequest 嵌入 422 覆写）",
											value = "{\"data\":{\"message\":\"获取权益详情出错\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 H5 claims 全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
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
	@GetMapping(value = "/rights/{rights_id}", name = "权益详情")
	public ApiResult<Map<String, Object>> getRightsDetail(
			@Parameter(hidden = true) @PathVariable("rights_id") String rightsId,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		return ApiResult.ok(rightsFrontWxappGetRightsDetailService.getRightsDetail(rightsId, auth));
	}

	@Operation(
			summary = "核销码",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "H5 claims 属性全缺 → 真实 401 固定文案。无 query/body 业务入参。"
							+ "path rights_id 必填（空白/非 Long/<1 → BadRequestException **嵌入 422 覆写** 获取核销码出错）。"
							+ "**归属门禁**（ECX-10924）：查无/company 不符/claims.user_id≤0/非本人 → 422 无权访问该权益。"
							+ "**成功为裸 4 键 Map（无 ApiResult code/msg 包装）**：code 16 位随机数字、barcode_url/qrcode_url "
							+ "data:image/jpg;base64 数据 URL、_ignore_data 恒 true。"
							+ "**副作用（GET 有写）**：Redis timescardcode:{code} → rights_id TTL 60s；条码/二维码生成。",
			operationId = "h5app.wxapp.rightscode",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH,
						name = "rights_id",
						required = true,
						description = "权益自增 ID（**必填**；空白/非 Long/<1 → 嵌入 422 获取核销码出错；查无/非本人 → 422 无权访问该权益）",
						schema = @Schema(type = "string"),
						example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功为**裸 4 键 Map**（barcode_url/qrcode_url/code/_ignore_data，无 code/msg 信封）。"
								+ "失败同 200：嵌入 422（无权访问该权益 / path 校验覆写 获取核销码出错）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontRightsCodeSuccessDoc.class,
									OrdersFrontRightsCodeBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "裸 4 键（图片 URL 节选）",
											value =
													"{\"barcode_url\":\"data:image/jpg;base64,/9j/4AAQSkZJRg==\","
															+ "\"qrcode_url\":\"data:image/jpg;base64,/9j/4AAQSkZJRg==\","
															+ "\"code\":\"1234567890123456\",\"_ignore_data\":true}"),
									@ExampleObject(
											name = "fail-owner",
											summary = "归属门禁（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该权益\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "path 非法（BadRequest 嵌入 422 覆写）",
											value = "{\"data\":{\"message\":\"获取核销码出错\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 H5 claims 全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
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
	@GetMapping(
			value = "/rightscode/{rights_id}",
			name = "核销码",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> getRightsCode(
			@Parameter(hidden = true) @PathVariable("rights_id") String rightsId,
			@Parameter(hidden = true) HttpServletRequest request) {
		// ECX-10924：核销码生成须校验权益归属本人本租户
		Object rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> body = rightsFrontWxappGetRightsCodeService.getRightsCode(rightsId, auth);
		return ResponseEntity.ok(body);
	}
}
