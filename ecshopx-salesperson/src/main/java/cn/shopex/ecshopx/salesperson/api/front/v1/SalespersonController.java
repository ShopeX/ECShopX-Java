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

package cn.shopex.ecshopx.salesperson.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.annotation.QywxSalespersonAuth;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.util.ValuePresence;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.QywxSalespersonAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontBaInfoUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontBaInfoUpdateBodyDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontBaInfoUpdateParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontBaInfoUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontComplaintsCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontComplaintsCreateBodyDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontComplaintsCreateParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontComplaintsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontComplaintsDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontComplaintsDetailParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontComplaintsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontComplaintsListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontComplaintsListParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontComplaintsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontMemberInfoParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontMemberInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontNologinInfoParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontNologinInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontQywxAuth401EnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontSigninQrcodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontSigninQrcodeFieldFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontSigninQrcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontSigninValidBodyDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontSigninValidParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontSigninValidSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontUserRelBindBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontUserRelBindBodyDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontUserRelBindParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontUserRelBindSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontUserRelParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontUserRelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.service.BindUserSalespersonRelationshipService;
import cn.shopex.ecshopx.salesperson.service.MemberH5SalespersonInfoService;
import cn.shopex.ecshopx.salesperson.service.SalespersonBaInfoUpdateService;
import cn.shopex.ecshopx.salesperson.service.SalespersonSigninQrcodeService;
import cn.shopex.ecshopx.salesperson.service.SalespersonSigninValidService;
import cn.shopex.ecshopx.salesperson.service.SalespersonComplaintsDetailService;
import cn.shopex.ecshopx.salesperson.service.SalespersonComplaintsListService;
import cn.shopex.ecshopx.salesperson.service.SendSalespersonComplaintsService;
import cn.shopex.ecshopx.salesperson.service.UserSalespersonRelationshipReadService;
import cn.shopex.ecshopx.salesperson.service.dto.BindUserSalespersonRelationshipOutcome;
import cn.shopex.ecshopx.salesperson.web.ShopSalespersonFrontRequestMerge;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-导购员", description = "H5/wxapp 导购员绑定、信息、投诉与签到")
@RestController("salespersonBaFrontV1")
@RequestMapping("/api/v1/h5app")
public class SalespersonController {

	private final BindUserSalespersonRelationshipService bindUserSalespersonRelationshipService;

	private final SalespersonBaInfoUpdateService salespersonBaInfoUpdateService;

	private final SendSalespersonComplaintsService sendSalespersonComplaintsService;

	private final SalespersonSigninValidService salespersonSigninValidService;

	private final SalespersonSigninQrcodeService salespersonSigninQrcodeService;

	private final MemberH5SalespersonInfoService memberH5SalespersonInfoService;

	private final SalespersonComplaintsDetailService salespersonComplaintsDetailService;

	private final SalespersonComplaintsListService salespersonComplaintsListService;

	private final UserSalespersonRelationshipReadService userSalespersonRelationshipReadService;

	public SalespersonController(
			BindUserSalespersonRelationshipService bindUserSalespersonRelationshipService,
			SalespersonBaInfoUpdateService salespersonBaInfoUpdateService,
			SendSalespersonComplaintsService sendSalespersonComplaintsService,
			SalespersonSigninValidService salespersonSigninValidService,
			SalespersonSigninQrcodeService salespersonSigninQrcodeService,
			MemberH5SalespersonInfoService memberH5SalespersonInfoService,
			SalespersonComplaintsDetailService salespersonComplaintsDetailService,
			SalespersonComplaintsListService salespersonComplaintsListService,
			UserSalespersonRelationshipReadService userSalespersonRelationshipReadService) {
		this.bindUserSalespersonRelationshipService = bindUserSalespersonRelationshipService;
		this.salespersonBaInfoUpdateService = salespersonBaInfoUpdateService;
		this.sendSalespersonComplaintsService = sendSalespersonComplaintsService;
		this.salespersonSigninValidService = salespersonSigninValidService;
		this.salespersonSigninQrcodeService = salespersonSigninQrcodeService;
		this.memberH5SalespersonInfoService = memberH5SalespersonInfoService;
		this.salespersonComplaintsDetailService = salespersonComplaintsDetailService;
		this.salespersonComplaintsListService = salespersonComplaintsListService;
		this.userSalespersonRelationshipReadService = userSalespersonRelationshipReadService;
	}

	@Operation(
			summary = "更新导购敏感信息",
			description =
					"鉴权面**非分组默认**：**@QywxSalespersonAuth + 请求头 x-wxapp-session**"
							+ "（QywxSalespersonAuthInterceptor → WxappSalespersonSessionAuthService，Redis frontSession3rd:），"
							+ "**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "可选请求头 **salesperson-type** 限定允许的导购类型（缺省允许 admin / verification_clerk）。"
							+ "鉴权失败由拦截器直写 **真实 HTTP 401** Dingo {data:{message,code:401001,status_code:401}}"
							+ "（缺头 / 会话无效 / 当前手机号无权限 / 会话与库不一致）。"
							+ "拦截器放行但属性非 Map 或 salesperson_id 无效 → 嵌入 **400**「导购身份无效」。"
							+ "**双通道按 Content-Type 分叉**：含 application/json → query/form 后 putAll(body)（body 覆盖 query）；"
							+ "其他 CT → **只用 body**。"
							+ "**只读 avatar / qrcode / mobile 三键**：三者 trim 后全空白 → 嵌入 **422**「没有要更新的信息」；"
							+ "按 salesperson_id 查无或更新后回读为空 → 422「未查询到更新数据」。"
							+ "**qrcode 不是可写列**：仅传 qrcode 时**不写库**，直接回读当前行返回；"
							+ "avatar / mobile **键存在即写入**（null → 空串，mobile 加密落库）。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**无 code/msg**；data 恒 23 键回读行。"
							+ "**created_time 在本端点是 Unix 秒数值**（GET 详情端点是日期文本）；shop_id null → 空串。"
							+ "**副作用**：UPDATE shop_salesperson 的 avatar/mobile 与 updated；导购身份取自鉴权结果，入参无法指定他人。",
			operationId = "h5app.wxapp.salesperson.bainfo.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新入参（avatar/qrcode/mobile；JSON CT 下 body 覆盖同名 query，非 JSON CT 只认 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonFrontBaInfoUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-avatar-mobile",
														summary = "更新头像与手机号",
														value = "{\"avatar\":\"https://cdn.example.com/a.jpg\",\"mobile\":\"13800000000\"}"),
												@ExampleObject(
														name = "body-qrcode-only",
														summary = "仅 qrcode：通过校验但不写库",
														value = "{\"qrcode\":\"https://cdn.example.com/qr.jpg\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "企微导购会话 key（**真实鉴权凭据**；缺失或无效 → 真实 HTTP 401 Dingo 401001）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "salesperson-type", required = false,
						description = "限定允许的导购类型（有值时只允许该类型；缺省允许 admin / verification_clerk）",
						example = "admin", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "avatar", required = false,
						description = "头像的等价 query 通道（**仅 JSON Content-Type 生效，body 同名键优先**）",
						example = "https://cdn.example.com/a.jpg", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "qrcode", required = false,
						description = "二维码的等价 query 通道（仅 JSON CT 生效；**不落库**）",
						example = "https://cdn.example.com/qr.jpg", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "mobile", required = false,
						description = "手机号的等价 query 通道（仅 JSON CT 生效）",
						example = "13800000000", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:…}（无 code/msg）**，data 恒 23 键回读行。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "422（没有要更新的信息 / 未查询到更新数据）、400（导购身份无效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontBaInfoUpdateSuccessEnvelopeDoc.class,
									SalespersonFrontBaInfoUpdateBizFailEnvelopeDoc.class,
									SalespersonFrontBaInfoUpdateParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"salesperson_id\":\"301\",\"name\":\"张导购\","
															+ "\"mobile\":\"13800000000\",\"created_time\":1764806400,"
															+ "\"salesperson_type\":\"admin\",\"company_id\":\"38\","
															+ "\"user_id\":\"102\",\"child_count\":0,\"is_valid\":\"true\","
															+ "\"shop_id\":\"12\",\"shop_name\":\"示例门店\",\"number\":\"S001\","
															+ "\"friend_count\":12,\"avatar\":\"https://cdn.example.com/a.jpg\","
															+ "\"work_userid\":\"zhangsan\",\"work_configid\":\"cfg1\","
															+ "\"work_qrcode_configid\":\"qr1\",\"role\":\"1\","
															+ "\"salesperson_job\":\"高级导购\",\"employee_status\":1,"
															+ "\"created\":1764806400,\"updated\":1765123200,"
															+ "\"work_clear_userid\":\"zhangsan\"}}"),
									@ExampleObject(
											name = "fail-nothing-to-update",
											summary = "三键全空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有要更新的信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "导购行查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-identity",
											summary = "鉴权属性内 salesperson_id 无效（嵌入 400）",
											value = "{\"data\":{\"message\":\"导购身份无效\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（QywxSalespersonAuthInterceptor 直写 Dingo）：缺 x-wxapp-session、"
								+ "会话缺失/非法、company_id 非正、work_userid/salesperson_type 空白、"
								+ "按允许类型查无导购行（当前手机号无权限）、会话与库不一致。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SalespersonFrontQywxAuth401EnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-session",
											value = "{\"data\":{\"message\":\"Failed to authenticate because of bad credentials "
													+ "or an invalid authorization header.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "no-permission",
											value = "{\"data\":{\"message\":\"当前手机号无权限\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@QywxSalespersonAuth
	@PostMapping(value = "/wxapp/salesperson/bainfo", name = "更新导购敏感信息")
	public ResponseEntity<?> updateBaInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = ShopSalespersonFrontRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long salespersonId = parseQywxSalespersonIdFromRequest(request);
		Map<String, Object> data = salespersonBaInfoUpdateService.updateBaInfo(salespersonId, merged);
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "获取导购员信息",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。**无入参**（不读 query/body）。"
							+ "**claims 里取不到有效 user_id → 嵌入 400「导购更新用户信息错误」**（不是 401）："
							+ "属性非 Map、user_id 缺失、≤0、空白、字面 \"0\" 或非数字。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**没有 code/msg**。"
							+ "**data 键数随分支变化**：未绑定导购（work_wechat_rel 无 is_bind=true 行）→ **只有 is_show=0**；"
							+ "已绑定但导购查无（salesperson_type=shopping_guide 且 is_valid=true）→ is_show/distributor([])/is_friend 三键；"
							+ "正常 → 再加导购详情 25 键与条件 store_type/store_name/shop_code。"
							+ "**is_show = distributor 非空 ? 1 : 0**；is_friend 取绑定关系。"
							+ "**distributor_id 无关联店铺时为布尔 false**（不是 null/0），有时为字符串；"
							+ "distributor 为店铺行对象（toApiRow 73 基础键）或空数组 []。"
							+ "name/mobile **解密后输出**；salesperson_id/company_id/user_id **均为字符串**。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.salesperson.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:…}（无 code/msg）**，未绑定时 data 只有 is_show=0。"
								+ "失败同 200：{data:{message,status_code:400}}（导购更新用户信息错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontMemberInfoSuccessEnvelopeDoc.class,
									SalespersonFrontMemberInfoParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"is_show\":1,\"salesperson_id\":\"301\",\"name\":\"张导购\","
															+ "\"mobile\":\"13800000000\",\"created_time\":\"2026-12-01 10:00:00\","
															+ "\"salesperson_type\":\"shopping_guide\",\"company_id\":\"38\","
															+ "\"user_id\":\"102\",\"child_count\":0,\"is_valid\":\"true\","
															+ "\"shop_id\":\"12\",\"shop_name\":\"示例门店\",\"number\":\"S001\","
															+ "\"friend_count\":12,\"avatar\":\"https://cdn.example.com/a.jpg\","
															+ "\"work_userid\":\"zhangsan\",\"work_configid\":\"cfg1\","
															+ "\"work_qrcode_configid\":\"qr1\",\"role\":\"guide\","
															+ "\"salesperson_job\":\"高级导购\",\"employee_status\":1,"
															+ "\"created\":1764806400,\"updated\":1764806400,"
															+ "\"work_clear_userid\":\"zhangsan\",\"store_type\":\"distributor\","
															+ "\"shop_ids\":[],\"distributor_ids\":[12],\"distributor_id\":\"12\","
															+ "\"store_name\":\"示例店铺\",\"shop_code\":\"SH001\","
															+ "\"distributor\":{\"distributor_id\":12,\"name\":\"示例店铺\"},"
															+ "\"is_friend\":1}}"),
									@ExampleObject(
											name = "success-unbound",
											summary = "未绑定导购：data 只有 is_show=0",
											value = "{\"data\":{\"is_show\":0}}"),
									@ExampleObject(
											name = "success-no-store",
											summary = "已绑定但无关联店铺：distributor_id 为布尔 false，distributor 为 []",
											value =
													"{\"data\":{\"is_show\":0,\"salesperson_id\":\"301\",\"name\":\"张导购\","
															+ "\"company_id\":\"38\",\"shop_ids\":[],\"distributor_ids\":[],"
															+ "\"distributor_id\":false,\"distributor\":[],\"is_friend\":0}}"),
									@ExampleObject(
											name = "fail-user-id",
											summary = "claims 无有效 user_id（嵌入 400）",
											value = "{\"data\":{\"message\":\"导购更新用户信息错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法）→ "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；**方法体自身不抛 401**。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontAuth
	@GetMapping(value = "/wxapp/salesperson", name = "获取导购员信息")
	public ResponseEntity<Map<String, Object>> getSalespersonInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		long userId = parseMemberUserIdFromRequest(request);
		Map<String, Object> data = memberH5SalespersonInfoService.getSalespersonInfo(userId);
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "提交投诉导购员",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）；company 请求属性缺失/非正 → 真实 401（固定英文文案）。"
							+ "**方法级 badRequest=DINGO_422**：本端点的 BadRequest 也落 **嵌入 422**（不是 400）。"
							+ "**双通道按 Content-Type 分叉**：含 application/json → query/form 后 putAll(body)（body 覆盖 query）；"
							+ "其他 CT → 只用 body。**只读 complaints_content / complaints_images 两键**。"
							+ "投诉人身份取 claims（user_id 必需；user_name 取 username/user_name/name 首个非空白，"
							+ "user_mobile 取 mobile/phone/cellphone 首个非空白，都无 → 空串）；"
							+ "**被投诉导购由企微绑定关系解析，入参无法指定**。"
							+ "校验：**内容码点数 >255 → 嵌入 422「投诉内容不能超过255个字符」（先判长度）**；"
							+ "trim 后空白 → 嵌入 422「投诉内容不能为空」（控制器直接构造响应，不抛异常）；"
							+ "claims 无有效 user_id → 嵌入 422「导购更新用户信息错误」。"
							+ "业务失败：嵌入 422「获取导购员信息失败」（无绑定）/「获取导购员信息失败！」（**带感叹号**，导购行查无）/"
							+ "「投诉失败,请稍后重试」（写入或回读失败）。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**无 code/msg**；data 恒 21 键投诉记录。"
							+ "**副作用（@Transactional rollbackFor=Exception）**：INSERT saleman_customer_complaint；"
							+ "导购姓名/手机号**解密后落库**；失败回滚。",
			operationId = "h5app.wxapp.salesperson.complaints.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "投诉入参（complaints_content / complaints_images；JSON CT 下 body 覆盖同名 query）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonFrontComplaintsCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-with-images",
														value = "{\"complaints_content\":\"服务态度不佳\","
																+ "\"complaints_images\":\"https://cdn.example.com/c1.jpg\"}"),
												@ExampleObject(
														name = "body-text-only",
														value = "{\"complaints_content\":\"迟迟未回复\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "complaints_content", required = false,
						description = "投诉内容的等价 query 通道（**仅 JSON Content-Type 生效，body 同名键优先**）",
						example = "服务态度不佳", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "complaints_images", required = false,
						description = "投诉图片的等价 query 通道（仅 JSON CT 生效）",
						example = "https://cdn.example.com/c1.jpg", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:…}（无 code/msg）**，data 恒 21 键投诉记录。"
								+ "失败同 200：{data:{message,status_code:422}} —— "
								+ "投诉内容不能为空 / 投诉内容不能超过255个字符 / 导购更新用户信息错误 / "
								+ "获取导购员信息失败 / 获取导购员信息失败！ / 投诉失败,请稍后重试。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontComplaintsCreateSuccessEnvelopeDoc.class,
									SalespersonFrontComplaintsCreateBizFailEnvelopeDoc.class,
									SalespersonFrontComplaintsCreateParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"id\":6001,\"user_id\":102,\"company_id\":38,"
															+ "\"user_name\":\"张三\",\"user_mobile\":\"13800000000\","
															+ "\"saleman_id\":301,\"saleman_name\":\"张导购\","
															+ "\"saleman_avatar\":\"https://cdn.example.com/a.jpg\","
															+ "\"saleman_mobile\":\"13900000000\",\"distributor_id\":12,"
															+ "\"saleman_distribution_name\":\"示例店铺\","
															+ "\"complaints_content\":\"服务态度不佳\",\"complaints_images\":\"\","
															+ "\"reply_status\":0,\"reply_content\":null,\"reply_time\":0,"
															+ "\"reply_operator_id\":0,\"reply_operator_name\":\"\","
															+ "\"reply_operator_mobile\":\"\",\"created\":1765123200,"
															+ "\"updated\":1765123200}}"),
									@ExampleObject(
											name = "fail-content-empty",
											summary = "内容为空（嵌入 422，控制器直接构造）",
											value = "{\"data\":{\"message\":\"投诉内容不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-content-too-long",
											summary = "内容超 255 码点（嵌入 422）",
											value = "{\"data\":{\"message\":\"投诉内容不能超过255个字符\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-binding",
											summary = "无企微绑定关系（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取导购员信息失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-user-id",
											summary = "claims 无有效 user_id（嵌入 422）",
											value = "{\"data\":{\"message\":\"导购更新用户信息错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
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
			notFound = false)
	@FrontAuth
	@PostMapping(value = "/wxapp/salesperson/complaints", name = "提交投诉导购员")
	public ResponseEntity<Map<String, Object>> sendSalespersonComplaints(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = ShopSalespersonFrontRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object rawContent = merged.get("complaints_content");
		String content = rawContent == null ? "" : String.valueOf(rawContent).trim();
		Object rawImages = merged.get("complaints_images");
		String images = rawImages == null ? "" : String.valueOf(rawImages).trim();

		long userId = parseMemberUserIdFromRequest(request);
		long companyId = parseCompanyIdFromRequest(request);

		Object claimsRaw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(claimsRaw instanceof Map<?, ?> rawMap)) {
			throw new BadRequestException("导购更新用户信息错误");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		String username = firstNonBlankText(claims.get("username"), claims.get("user_name"), claims.get("name"));
		String mobile = firstNonBlankText(claims.get("mobile"), claims.get("phone"), claims.get("cellphone"));
		if (username == null) {
			username = "";
		}
		if (mobile == null) {
			mobile = "";
		}

		if (content.codePointCount(0, content.length()) > 255) {
			throw new BadRequestException("投诉内容不能超过255个字符");
		}
		if (!StringUtils.hasText(content)) {
			return dingoValidation422("投诉内容不能为空");
		}

		Map<String, Object> row = sendSalespersonComplaintsService.sendSalespersonComplaints(
				userId, companyId, username, mobile, content, images);
		return ResponseEntity.ok(Map.of("data", row));
	}

	@Operation(
			summary = "已投诉导购员列表",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。无 body。"
							+ "claims 无有效 user_id 或超 int 范围 → 嵌入 400「导购更新用户信息错误」；"
							+ "company 属性缺失/非正 → 真实 401（固定英文文案），超 int 范围亦然。"
							+ "**page 缺省 1、pageSize 缺省 20**：非整数或 <1 **静默回落默认值**，**无上限校验、无参数失败分支**。"
							+ "查询限定 **user_id + company_id**（只看自己的投诉），**created DESC**；"
							+ "total_count=0 时提前返回 {total_count:0,list:[]}。"
							+ "查询抛异常 → 嵌入 422，**原样透传异常 message**，为空时用「查询失败」。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**无 code/msg**；"
							+ "data 恒 2 键 {total_count(Integer), list}，行 **21 键**（与提交投诉/投诉详情同一转换器）。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.salesperson.complaints.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（缺省 1；非整数或 <1 静默按 1）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（缺省 20；非整数或 <1 静默按 20；无上限校验）",
						example = "20", schema = @Schema(type = "string", defaultValue = "20"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:{total_count,list}}（无 code/msg）**，行 21 键。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "400（导购更新用户信息错误）、422（查询异常 message 或「查询失败」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontComplaintsListSuccessEnvelopeDoc.class,
									SalespersonFrontComplaintsListParamFailEnvelopeDoc.class,
									SalespersonFrontComplaintsListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":6001,\"user_id\":102,"
															+ "\"company_id\":38,\"user_name\":\"张三\","
															+ "\"user_mobile\":\"13800000000\",\"saleman_id\":301,"
															+ "\"saleman_name\":\"张导购\",\"saleman_avatar\":\"\","
															+ "\"saleman_mobile\":\"13900000000\",\"distributor_id\":12,"
															+ "\"saleman_distribution_name\":\"示例店铺\","
															+ "\"complaints_content\":\"服务态度不佳\",\"complaints_images\":\"\","
															+ "\"reply_status\":0,\"reply_content\":null,\"reply_time\":0,"
															+ "\"reply_operator_id\":0,\"reply_operator_name\":\"\","
															+ "\"reply_operator_mobile\":\"\",\"created\":1765123200,"
															+ "\"updated\":1765123200}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "本人无投诉记录",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-user-id",
											summary = "claims 无有效 user_id（嵌入 400）",
											value = "{\"data\":{\"message\":\"导购更新用户信息错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-query",
											summary = "查询异常且 message 为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"查询失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正/超 int 范围 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontAuth
	@GetMapping(value = "/wxapp/salesperson/complaintsList", name = "已投诉导购员列表")
	public ResponseEntity<Map<String, Object>> getSalespersonComplaintsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", required = false, defaultValue = "1") String page,
			@RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSize) {
		long userId = parseMemberUserIdFromRequest(request);
		long companyId = parseCompanyIdFromRequest(request);
		if (userId <= 0L || userId > (long) Integer.MAX_VALUE) {
			throw new BadRequestException("导购更新用户信息错误");
		}
		if (companyId <= 0L || companyId > (long) Integer.MAX_VALUE) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		int pageVal = parseComplaintsListPageParam(page);
		int pageSizeVal = parseComplaintsListPageSizeParam(pageSize);
		Map<String, Object> data =
				salespersonComplaintsListService.getSalespersonComplaintsList(userId, companyId, pageVal, pageSizeVal);
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "投诉详情",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。无 body、无 query。"
							+ "**path id 取前导数字**（LeadingNumberParser）：空白或字面 \"0\" → **直接返回 data=[]**（不报错）；"
							+ "取前导数字后仍无法解析为 int（如超长数字串）→ 嵌入 400「参数错误」。"
							+ "claims 无有效 user_id 或超 int 范围 → 嵌入 400「导购更新用户信息错误」；"
							+ "company 属性缺失/非正 → 真实 401（固定英文文案），超 int 范围亦然。"
							+ "查询限定 **user_id + company_id + id**（只能看自己的投诉）；"
							+ "**查无 → data=[]**（不是 404、不是 {}）。"
							+ "查询抛异常 → 嵌入 422，**原样透传异常 message**，为空时用「查询失败」。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**无 code/msg**；"
							+ "命中时 data 为 **21 键投诉记录**（与提交投诉同一转换器），未命中为 **[]**。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.salesperson.complaints.detail",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, name = "id", required = true,
						description = "投诉记录 ID（**取前导数字解析**；空白/\"0\" → data=[]；无法解析为 int → 嵌入 400「参数错误」）",
						example = "6001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:…}（无 code/msg）** —— 命中为 21 键投诉记录，"
								+ "**path id 无效或查无为 []**。失败同 200：{data:{message,status_code}} —— "
								+ "400（导购更新用户信息错误 / 参数错误）、422（查询异常 message 或「查询失败」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontComplaintsDetailSuccessEnvelopeDoc.class,
									SalespersonFrontComplaintsDetailParamFailEnvelopeDoc.class,
									SalespersonFrontComplaintsDetailBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"id\":6001,\"user_id\":102,\"company_id\":38,"
															+ "\"user_name\":\"张三\",\"user_mobile\":\"13800000000\","
															+ "\"saleman_id\":301,\"saleman_name\":\"张导购\","
															+ "\"saleman_avatar\":\"\",\"saleman_mobile\":\"13900000000\","
															+ "\"distributor_id\":12,\"saleman_distribution_name\":\"示例店铺\","
															+ "\"complaints_content\":\"服务态度不佳\",\"complaints_images\":\"\","
															+ "\"reply_status\":0,\"reply_content\":null,\"reply_time\":0,"
															+ "\"reply_operator_id\":0,\"reply_operator_name\":\"\","
															+ "\"reply_operator_mobile\":\"\",\"created\":1765123200,"
															+ "\"updated\":1765123200}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "path id 为 \"0\"/空白，或查无本人投诉：data 为空数组",
											value = "{\"data\":[]}"),
									@ExampleObject(
											name = "fail-id-parse",
											summary = "id 前导数字超 int（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-query",
											summary = "查询异常且 message 为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"查询失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正/超 int 范围 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontAuth
	@GetMapping(value = "/wxapp/salesperson/complaintsDetail/{id}", name = "投诉详情")
	public ResponseEntity<?> getSalespersonComplaintsDetail(
			@Parameter(hidden = true) HttpServletRequest request, @PathVariable("id") String id) {
		long userId = parseMemberUserIdFromRequest(request);
		long companyId = parseCompanyIdFromRequest(request);
		if (userId <= 0L || userId > (long) Integer.MAX_VALUE) {
			throw new BadRequestException("导购更新用户信息错误");
		}
		if (companyId <= 0L || companyId > (long) Integer.MAX_VALUE) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (isComplaintDetailPathIdAbsent(id)) {
			return ResponseEntity.ok(Map.of("data", List.of()));
		}
		String t = id.trim();
		String digits = LeadingNumberParser.parseAsString(t);
		int complaintId;
		try {
			complaintId = Integer.parseInt(digits);
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数错误");
		}
		Map<String, Object> row =
				salespersonComplaintsDetailService.getSalespersonComplaintsDetail(userId, companyId, complaintId);
		if (row == null) {
			return ResponseEntity.ok(Map.of("data", List.of()));
		}
		return ResponseEntity.ok(Map.of("data", row));
	}

	@Operation(
			summary = "用户与导购员关系",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）；company 请求属性缺失/非正 → 真实 401（固定英文文案）。无 body。"
							+ "claims 无有效 user_id → 嵌入 400「导购更新用户信息错误」。"
							+ "**salesperson_id 不校验**：缺省 \"0\"，取前导数字（非数字 → 0）；"
							+ "**本端点查导购不过滤 salesperson_type / is_valid**（与免登/详情端点不同）。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**无 code/msg**。"
							+ "**data 键数随分支变化**：恒有 is_friend / is_bind（**数值 0/1**）与 bound（布尔）；"
							+ "导购行存在再追加详情 23 键 + shop_ids/distributor_ids/distributor_id + 条件 store_type/store_name/shop_code；"
							+ "**bound=true 且绑定行 salesperson_id 非 null 时追加 bound_salesperson**。"
							+ "上限 33 键；**导购查无（默认 id=0）时只有 3 键**。"
							+ "副作用：无（只读 SELECT；name/mobile 解密后输出）。",
			operationId = "h5app.wxapp.usersalespersonrel.get",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "salesperson_id", required = false,
						description = "导购员 ID（**缺省 \"0\"**；取前导数字，非数字 → 0；查无导购时 data 仅 is_friend/is_bind/bound 三键）",
						example = "301", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:…}（无 code/msg）**，上限 33 键；导购查无时 3 键。"
								+ "失败同 200：{data:{message,status_code:400}}（导购更新用户信息错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontUserRelSuccessEnvelopeDoc.class,
									SalespersonFrontUserRelParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"is_friend\":1,\"is_bind\":1,\"salesperson_id\":\"301\","
															+ "\"name\":\"张导购\",\"mobile\":\"13800000000\","
															+ "\"created_time\":\"2026-12-01 10:00:00\","
															+ "\"salesperson_type\":\"shopping_guide\",\"company_id\":\"38\","
															+ "\"user_id\":\"102\",\"child_count\":0,\"is_valid\":\"true\","
															+ "\"shop_id\":\"12\",\"shop_name\":\"示例门店\",\"number\":\"S001\","
															+ "\"friend_count\":12,\"avatar\":\"\","
															+ "\"work_userid\":\"zhangsan\",\"work_configid\":\"cfg1\","
															+ "\"work_qrcode_configid\":\"qr1\",\"role\":\"guide\","
															+ "\"salesperson_job\":\"高级导购\",\"employee_status\":1,"
															+ "\"created\":1764806400,\"updated\":1764806400,"
															+ "\"work_clear_userid\":\"zhangsan\",\"store_type\":\"distributor\","
															+ "\"shop_ids\":[],\"distributor_ids\":[12],\"distributor_id\":\"12\","
															+ "\"store_name\":\"示例店铺\",\"shop_code\":\"SH001\","
															+ "\"bound\":true,\"bound_salesperson\":301}}"),
									@ExampleObject(
											name = "success-no-salesperson",
											summary = "salesperson_id 缺省 0 / 查无导购：只有 3 键",
											value = "{\"data\":{\"is_friend\":0,\"is_bind\":0,\"bound\":false}}"),
									@ExampleObject(
											name = "fail-user-id",
											summary = "claims 无有效 user_id（嵌入 400）",
											value = "{\"data\":{\"message\":\"导购更新用户信息错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontAuth
	@GetMapping(value = "/wxapp/usersalespersonrel", name = "用户与导购员关系")
	public ResponseEntity<Map<String, Object>> userSalespersonRelationship(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "salesperson_id", required = false, defaultValue = "0") String salespersonIdRaw) {
		long userId = parseMemberUserIdFromRequest(request);
		long companyId = parseCompanyIdFromRequest(request);
		long salespersonId = parseSalespersonIdLoose(salespersonIdRaw);
		Map<String, Object> data =
				userSalespersonRelationshipReadService.userSalespersonRelationship(userId, companyId, salespersonId);
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "绑定用户导购关系",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）；company 请求属性缺失/非正 → 真实 401（固定英文文案）。"
							+ "claims 无有效 user_id → 嵌入 400「导购更新用户信息错误」。"
							+ "**双通道无条件合并**：先 toObjectMap(request) 再 putAll(body)，**body 覆盖同名 query**。"
							+ "**只读 salesperson_id**（取前导数字，非数字/缺省 → 0，**不校验**）；"
							+ "**unionid 只取 claims.unionid / union_id，入参 unionid 无效**。"
							+ "**已有任意 is_bind=true 关系（含同一导购）→ data.success=false 且短路不写库**（不报错）。"
							+ "否则先把该会员全部关系置 is_bind=false，再对目标导购 UPDATE 或 INSERT 绑定行；"
							+ "UPDATE 影响行数为 0 → 嵌入 422「未查询到更新数据」并回滚。"
							+ "**外层不是标准 ApiResult**：返回 {data:{success}}，**无 code/msg**。"
							+ "**副作用（@Transactional rollbackFor=Exception）**：批量解绑 + 绑定目标行"
							+ "（新建时 is_friend=false、bound_time=当前秒、unionid 取 claims）。",
			operationId = "h5app.wxapp.usersalespersonrel.post",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "绑定入参（salesperson_id 单键；JSON / form / multipart 均可，**body 覆盖同名 query**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonFrontUserRelBindBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-salesperson",
														value = "{\"salesperson_id\":301}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "salesperson_id", required = false,
						description = "导购员 ID 的等价 query 通道（**body 同名键优先**；取前导数字，非数字 → 0）",
						example = "301", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:{success}}（无 code/msg）**；已有绑定关系时 success=false。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "400（导购更新用户信息错误）、422（未查询到更新数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontUserRelBindSuccessEnvelopeDoc.class,
									SalespersonFrontUserRelBindParamFailEnvelopeDoc.class,
									SalespersonFrontUserRelBindBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "success-already-bound",
											summary = "已有绑定关系：success=false 且不写库",
											value = "{\"data\":{\"success\":false}}"),
									@ExampleObject(
											name = "fail-user-id",
											summary = "claims 无有效 user_id（嵌入 400）",
											value = "{\"data\":{\"message\":\"导购更新用户信息错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-update",
											summary = "绑定行 UPDATE 影响 0 行（嵌入 422，回滚）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/usersalespersonrel", name = "绑定用户导购关系")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontAuth
	public ResponseEntity<?> bindUserSalespersonRelationship(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long userId = parseMemberUserIdFromRequest(request);
		long companyId = parseCompanyIdFromRequest(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long salespersonId = parseSalespersonIdLoose(merged.get("salesperson_id"));
		String unionid = resolveUnionIdFromClaimsOnly(request);
		BindUserSalespersonRelationshipOutcome out =
				bindUserSalespersonRelationshipService.bindUserSalespersonRelationship(
						userId, companyId, salespersonId, unionid);
		if (out.shortCircuit()) {
			return ResponseEntity.ok(Map.of("data", Map.of("success", false)));
		}
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("success", out.successInData());
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "导购员信息免登",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[]；匿名可访问）。无 body。"
							+ "**salesperson_id 必填**：无有效值（缺失/空白/字面 \"0\"）或取前导数字后 ≤0 → "
							+ "嵌入 **422**「请输入导购员id」（控制器直接构造响应，不抛异常）。"
							+ "**导购查无（type=shopping_guide 且 is_valid=true）不报错**，返回 **data 只有 distributor=[]**。"
							+ "**与登录版 GET /wxapp/salesperson 的差异**：本端点**不输出 is_show 与 is_friend**；"
							+ "正常形态为导购详情 23 键 + shop_ids/distributor_ids/distributor_id + 条件 store_type/store_name/shop_code + distributor（上限 30 键）。"
							+ "**distributor_id 无关联店铺时为布尔 false**，有时为字符串；"
							+ "distributor 为店铺行对象（toApiRow 73 基础键）或空数组 []。"
							+ "name/mobile **解密后输出**；salesperson_id/company_id/user_id **均为字符串**。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.salesperson.nologin",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "salesperson_id", required = true,
						description = "导购员 ID（**必填**；缺失/空白/\"0\"/前导数字 ≤0 → 嵌入 422「请输入导购员id」）",
						example = "301", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析；本方法不读取其业务值）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数；排在固定系统公司配置之后、Origin 域名之前）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:…}（无 code/msg）** —— 正常为导购详情（上限 30 键），"
								+ "**查无时只有 distributor=[]**。失败同 200：{data:{message,status_code:422}}（请输入导购员id）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontNologinInfoSuccessEnvelopeDoc.class,
									SalespersonFrontNologinInfoParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"salesperson_id\":\"301\",\"name\":\"张导购\","
															+ "\"mobile\":\"13800000000\",\"created_time\":\"2026-12-01 10:00:00\","
															+ "\"salesperson_type\":\"shopping_guide\",\"company_id\":\"38\","
															+ "\"user_id\":\"102\",\"child_count\":0,\"is_valid\":\"true\","
															+ "\"shop_id\":\"12\",\"shop_name\":\"示例门店\",\"number\":\"S001\","
															+ "\"friend_count\":12,\"avatar\":\"https://cdn.example.com/a.jpg\","
															+ "\"work_userid\":\"zhangsan\",\"work_configid\":\"cfg1\","
															+ "\"work_qrcode_configid\":\"qr1\",\"role\":\"guide\","
															+ "\"salesperson_job\":\"高级导购\",\"employee_status\":1,"
															+ "\"created\":1764806400,\"updated\":1764806400,"
															+ "\"work_clear_userid\":\"zhangsan\",\"store_type\":\"distributor\","
															+ "\"shop_ids\":[],\"distributor_ids\":[12],\"distributor_id\":\"12\","
															+ "\"store_name\":\"示例店铺\",\"shop_code\":\"SH001\","
															+ "\"distributor\":{\"distributor_id\":12,\"name\":\"示例店铺\"}}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "导购查无：data 只有 distributor=[]",
											value = "{\"data\":{\"distributor\":[]}}"),
									@ExampleObject(
											name = "fail-salesperson-id",
											summary = "salesperson_id 缺失或 ≤0（嵌入 422）",
											value = "{\"data\":{\"message\":\"请输入导购员id\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析链全失败直写 → 类级 unauthorized=true → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；**方法体自身不抛 401**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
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
			notFound = false)
	@FrontNoAuth
	@GetMapping(value = "/wxapp/salesperson/nologin", name = "导购员信息免登")
	public ResponseEntity<Map<String, Object>> getSalespersonInfoNologin(
			@RequestParam(value = "salesperson_id", required = false) String salespersonIdRaw) {
		if (!ValuePresence.hasEffectiveValue(salespersonIdRaw)) {
			return dingoValidation422("请输入导购员id");
		}
		long sid = LeadingNumberParser.parseAsLong(String.valueOf(salespersonIdRaw).trim());
		if (sid <= 0L) {
			return dingoValidation422("请输入导购员id");
		}
		Map<String, Object> data = memberH5SalespersonInfoService.getSalespersonInfoNologin(sid);
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "门店签到码",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。无 body。"
							+ "**type 与 distributor_id 均必填**：任一空白 → 嵌入 **422**「参数错误.」"
							+ "**带 errors**（validation.required，两者都缺则两键都有）；"
							+ "**type 只接受 signin / signout**，其他值 → 422「参数错误.」errors.type=validation.in。"
							+ "**type=signout 时 salesperson_id 也必填**（空白或 \"0\" → 嵌入 422「导购员id必填」，无 errors）；"
							+ "signin 时 salesperson_id 可缺省（载荷内记 0）。"
							+ "**注意 embedded 422 覆盖方法级 DINGO_400 的默认 400**，故本端点失败均为 422。"
							+ "**data 恒 2 键 base64Image / access_token**；二维码内容 "
							+ "**pages/index?type=…&cid={company_id}&t={token}**（120×120，margin 0），"
							+ "**data URL 前缀写死 image/jpg，实际字节为 PNG**。"
							+ "**副作用（GET 但有写 Redis）**：自增 salesperson:signin:times:{nowSec}（TTL 60s）→ "
							+ "Hashids(nowSec,12) 生成 token；写 salesperson:signin:{token} 载荷"
							+ "（exp/time/status/distributor_id/salesperson_id），**默认 TTL 3720s、exp=now+120s**，"
							+ "配置 ecshopx.salesperson.pc-wxcode-login-seconds 为正整数时两者同取该值。"
							+ "二维码生成失败 → 嵌入 422「二维码生成失败」。",
			operationId = "h5app.wxapp.salesperson.signinqrcode",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "type", required = true,
						description = "签到类型（**必填，仅 signin / signout**；缺失 → errors.type=validation.required；"
								+ "其他值 → errors.type=validation.in，均为嵌入 422「参数错误.」）",
						example = "signin", schema = @Schema(type = "string", allowableValues = {"signin", "signout"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = true,
						description = "店铺 ID（**必填**；空白 → 嵌入 422「参数错误.」errors.distributor_id=validation.required）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "salesperson_id", required = false,
						description = "导购员 ID（**type=signout 时必填**，空白或 \"0\" → 嵌入 422「导购员id必填」；signin 可缺省，载荷记 0）",
						example = "301", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数）；**同时作为二维码 cid 参数**",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:{base64Image,access_token}}（无 code/msg）**。"
								+ "失败同 200：{data:{message[,errors],status_code:422}} —— "
								+ "参数错误.（带 errors）、导购员id必填、二维码生成失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontSigninQrcodeSuccessEnvelopeDoc.class,
									SalespersonFrontSigninQrcodeFieldFailEnvelopeDoc.class,
									SalespersonFrontSigninQrcodeBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"data\":{\"base64Image\":\"data:image/jpg;base64,iVBORw0KGgo=\","
													+ "\"access_token\":\"Ab3xY9kZq1w2\"}}"),
									@ExampleObject(
											name = "fail-type-in",
											summary = "type 非 signin/signout（嵌入 422，带 errors）",
											value = "{\"data\":{\"message\":\"参数错误.\","
													+ "\"errors\":{\"type\":[\"validation.in\"]},\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-required-both",
											summary = "type 与 distributor_id 都缺（嵌入 422，两键 errors）",
											value = "{\"data\":{\"message\":\"参数错误.\","
													+ "\"errors\":{\"type\":[\"validation.required\"],"
													+ "\"distributor_id\":[\"validation.required\"]},\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-signout-salesperson",
											summary = "signout 未带导购员 ID（嵌入 422，无 errors）",
											value = "{\"data\":{\"message\":\"导购员id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析全失败直写，或 company 请求属性缺失/非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常等未捕获走此形态。",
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
			notFound = false)
	@FrontNoAuth
	@GetMapping(value = "/wxapp/salesperson/signinQrcode", name = "门店签到码")
	public ResponseEntity<Map<String, Object>> getSigninQrcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "type", required = false) String type,
			@RequestParam(value = "distributor_id", required = false) String distributorId,
			@RequestParam(value = "salesperson_id", required = false) String salespersonId) {
		long companyId = parseCompanyIdFromRequest(request);
		Map<String, Object> data =
				salespersonSigninQrcodeService.getSigninQrcode(companyId, type, distributorId, salespersonId);
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "签到校验",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。"
							+ "**双通道按 Content-Type 分叉**：含 application/json → query/form 后 putAll(body)；其他 CT → 只用 body。"
							+ "**只读 token 一个键**（门店签到码返回的 access_token）：缺失/空白 → "
							+ "**控制器直接构造** 嵌入 422「参数错误.」带 errors.token=validation.required。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**无外层 code/msg**；"
							+ "**data 自带 status/msg**：0 等待扫码 / 1 扫描成功 / 2 签到成功 / 3 取消确认 / "
							+ "4 验证过期（now>exp 且载荷仍为 0）/ 5 二维码信息出错（Redis 无值/JSON 非法/status 或 exp 非整数/未知值）/ "
							+ "6 签退成功 / 7 验证错误。"
							+ "**status=2 时另加 salesperson（导购对象或 []）与 distributor（店铺行或 []）**。"
							+ "副作用：无（只读 Redis salesperson:signin:{token} + 只读 SELECT）。",
			operationId = "h5app.wxapp.salesperson.signinvalid",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "签到校验入参（token 单键；JSON CT 下 body 覆盖同名 query，非 JSON CT 只认 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonFrontSigninValidBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-token",
														value = "{\"token\":\"Ab3xY9kZq1w2\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "token", required = false,
						description = "签到令牌的等价 query 通道（**仅 JSON Content-Type 生效，body 同名键优先**）",
						example = "Ab3xY9kZq1w2", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:{status,msg[,salesperson,distributor]}}（无外层 code/msg）**。"
								+ "参数失败同 200：{data:{message,errors,status_code:422}}（参数错误.）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontSigninValidSuccessEnvelopeDoc.class,
									SalespersonFrontSigninValidParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-waiting",
											summary = "等待扫码",
											value = "{\"data\":{\"status\":0,\"msg\":\"等待扫码\"}}"),
									@ExampleObject(
											name = "success-signed-in",
											summary = "签到成功：另加 salesperson 与 distributor",
											value = "{\"data\":{\"status\":2,\"msg\":\"签到成功\","
													+ "\"salesperson\":{\"salesperson_id\":\"301\",\"name\":\"张导购\","
													+ "\"created_time\":1764806400,\"company_id\":\"38\","
													+ "\"shop_ids\":[],\"distributor_ids\":[12],\"distributor_id\":\"12\"},"
													+ "\"distributor\":{\"distributor_id\":12,\"name\":\"示例店铺\"}}}"),
									@ExampleObject(
											name = "success-expired",
											summary = "令牌过期",
											value = "{\"data\":{\"status\":4,\"msg\":\"验证过期\"}}"),
									@ExampleObject(
											name = "success-nothing",
											summary = "Redis 无值或载荷非法",
											value = "{\"data\":{\"status\":5,\"msg\":\"二维码信息出错\"}}"),
									@ExampleObject(
											name = "fail-token",
											summary = "token 缺失（嵌入 422，带 errors）",
											value = "{\"data\":{\"message\":\"参数错误.\","
													+ "\"errors\":{\"token\":[\"validation.required\"]},\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析全失败直写，或 company 请求属性缺失/非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/DB 异常未捕获走此形态。",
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
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@FrontNoAuth
	@PostMapping(value = "/wxapp/salesperson/signinValid", name = "签到校验")
	public ResponseEntity<Map<String, Object>> validSignin(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = ShopSalespersonFrontRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object tokenRaw = merged.get("token");
		if (tokenRaw == null || !StringUtils.hasText(String.valueOf(tokenRaw).trim())) {
			Map<String, Object> errData = new LinkedHashMap<>();
			errData.put("message", "参数错误.");
			errData.put("errors", Map.of("token", List.of("validation.required")));
			errData.put("status_code", 422);
			return ResponseEntity.ok(Map.of("data", errData));
		}
		long companyId = parseCompanyIdFromRequest(request);
		String token = String.valueOf(tokenRaw).trim();
		Map<String, Object> data = salespersonSigninValidService.validSignin(companyId, token);
		return ResponseEntity.ok(Map.of("data", data));
	}

	@SuppressWarnings("unchecked")
	private static long parseQywxSalespersonIdFromRequest(HttpServletRequest request) {
		Object raw = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new BadRequestException("导购身份无效");
		}
		Map<String, Object> auth = (Map<String, Object>) rawMap;
		Object sid = auth.get("salesperson_id");
		if (sid == null) {
			throw new BadRequestException("导购身份无效");
		}
		if (sid instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L) {
				throw new BadRequestException("导购身份无效");
			}
			return v;
		}
		String s = sid.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			throw new BadRequestException("导购身份无效");
		}
		try {
			long v = Long.parseLong(s);
			if (v <= 0L) {
				throw new BadRequestException("导购身份无效");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("导购身份无效");
		}
	}

	@SuppressWarnings("unchecked")
	static long parseMemberUserIdFromRequest(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new BadRequestException("导购更新用户信息错误");
		}
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object uid = claims.get("user_id");
		if (uid == null) {
			throw new BadRequestException("导购更新用户信息错误");
		}
		if (uid instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L) {
				throw new BadRequestException("导购更新用户信息错误");
			}
			return v;
		}
		String s = uid.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			throw new BadRequestException("导购更新用户信息错误");
		}
		try {
			long v = Long.parseLong(s);
			if (v <= 0L) {
				throw new BadRequestException("导购更新用户信息错误");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("导购更新用户信息错误");
		}
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}

	private static int parseComplaintsListPageParam(String raw) {
		try {
			String t = raw == null ? "" : raw.trim();
			int v = Integer.parseInt(t);
			return v >= 1 ? v : 1;
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static int parseComplaintsListPageSizeParam(String raw) {
		try {
			String t = raw == null ? "" : raw.trim();
			int v = Integer.parseInt(t);
			return v >= 1 ? v : 20;
		} catch (NumberFormatException e) {
			return 20;
		}
	}

	private static boolean isComplaintDetailPathIdAbsent(String raw) {
		return !ValuePresence.hasEffectiveValue(raw);
	}

	private static long parseSalespersonIdLoose(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		return LeadingNumberParser.parseAsLong(raw.toString());
	}

	@SuppressWarnings("unchecked")
	private static String resolveUnionIdFromClaimsOnly(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> rawMap)) {
			return null;
		}
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		String u = firstNonBlankText(claims.get("unionid"), claims.get("union_id"));
		return StringUtils.hasText(u) ? u.trim() : null;
	}

	private static String firstNonBlankText(Object... candidates) {
		if (candidates == null) {
			return null;
		}
		for (Object v : candidates) {
			if (v != null) {
				String s = v.toString().trim();
				if (StringUtils.hasText(s)) {
					return s;
				}
			}
		}
		return null;
	}

	/** Compatible validation envelope: HTTP 200 with {@code data.message} + integer {@code data.status_code=422}. */
	private static ResponseEntity<Map<String, Object>> dingoValidation422(String message) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", 422);
		return ResponseEntity.ok(Map.of("data", data));
	}
}
