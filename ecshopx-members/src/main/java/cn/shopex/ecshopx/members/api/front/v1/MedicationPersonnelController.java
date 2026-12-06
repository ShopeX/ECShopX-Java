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

package cn.shopex.ecshopx.members.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.members.service.MedicationPersonnelCreateService;
import cn.shopex.ecshopx.members.service.MedicationPersonnelDeleteService;
import cn.shopex.ecshopx.members.service.MedicationPersonnelDetailService;
import cn.shopex.ecshopx.members.service.MedicationPersonnelListService;
import cn.shopex.ecshopx.members.service.MedicationPersonnelUpdateService;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMedicationDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMedicationParam400EnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMedicationCreateBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMedicationCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMedicationCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMedicationUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMedicationUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMedicationDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMedicationDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMedicationListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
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
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-用药人", description = "用药人档案增删改查（members medication personnel front）")
@RestController("membersFrontV1MedicationPersonnel")
@RequestMapping("/api/v1/h5app")
@RequiredArgsConstructor
public class MedicationPersonnelController {

	private static final Pattern MOBILE_CN = Pattern.compile("^1[3456789][0-9]{9}$");

	private final MedicationPersonnelCreateService medicationPersonnelCreateService;
	private final MedicationPersonnelUpdateService medicationPersonnelUpdateService;
	private final MedicationPersonnelDetailService medicationPersonnelDetailService;
	private final MedicationPersonnelListService medicationPersonnelListService;
	private final MedicationPersonnelDeleteService medicationPersonnelDeleteService;

	@Operation(
			summary = "用药人创建",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 全缺/claims.user_id 缺陷 → 真实 401 Dingo 401001（固定文案）。"
							+ "@FlexibleBody Map **仅 body**（不合并 query）。6 键必填（缺失/非法 → 嵌入 422，文案见 Body schema）："
							+ "姓名/身份证号 trim 非空；年龄非负 Int；性别 Number/数字串；手机号 ^1[3456789][0-9]{9}$；relationship Int。"
							+ "服务端校验（@Transactional，嵌入 422）：同 user 身份证重复 → 不能重复添加同一个用药人；"
							+ "relationship ∉ 1..5 → 与本人关系类型错误；relationship=1 已存在本人 → 提示修改；年龄 <6 → 不支持添加6岁以下用药人。"
							+ "副作用：INSERT medication_personnel（relationship=1 → is_default=1，否则 0）。成功恒 data={success:true}。",
			operationId = "h5app.wxapp.members.medicationpersonnel.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "用药人创建入参（@FlexibleBody 仅 body；6 必填键）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontMedicationCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_family_name\":\"张三\",\"user_family_id_card\":\"310101199001011234\",\"user_family_age\":30,\"user_family_gender\":1,\"user_family_phone\":\"13800000000\",\"relationship\":2}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={success:true}；校验失败 → {data:{message,status_code:422}}（10 文案见 MembersFrontMedicationCreateBizFailEnvelope）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontMedicationCreateSuccessEnvelopeDoc.class,
													MembersFrontMedicationCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "身份证重复（嵌入 422）",
											value = "{\"data\":{\"message\":\"不能重复添加同一个用药人\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-age",
											summary = "年龄小于 6（嵌入 422）",
											value = "{\"data\":{\"message\":\"不支持添加6岁以下用药人\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-phone",
											summary = "手机号格式（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写正确的手机号\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 全缺/claims.user_id 缺陷（固定文案化）"
								+ "→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = MembersFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(
			value = "/wxapp/medicationPersonnel",
			name = "用药人创建",
			produces = org.springframework.http.MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		Map<String, Object> b = body == null ? Collections.emptyMap() : body;

		String userFamilyName = trimToNull(b.get("user_family_name"));
		if (!StringUtils.hasText(userFamilyName)) {
			throw new ResourceException("请填写正确的用药人姓名");
		}
		String userFamilyIdCard = trimToNull(b.get("user_family_id_card"));
		if (!StringUtils.hasText(userFamilyIdCard)) {
			throw new ResourceException("请填写正确的用药人身份证号");
		}
		int userFamilyAge = parseNonNegativeIntRequired(b.get("user_family_age"), "请填写正确的用药人年龄");
		int userFamilyGender = parseGender(b.get("user_family_gender"));
		String userFamilyPhone = trimToNull(b.get("user_family_phone"));
		if (!StringUtils.hasText(userFamilyPhone) || !MOBILE_CN.matcher(userFamilyPhone).matches()) {
			throw new ResourceException("请填写正确的手机号");
		}
		int relationship = parseIntRequired(b.get("relationship"), "请选择正确的与本人关系");

		Map<String, Object> result = medicationPersonnelCreateService.create(
				companyId,
				userId,
				userFamilyName,
				userFamilyIdCard,
				userFamilyAge,
				userFamilyGender,
				userFamilyPhone,
				relationship);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "用药人更新",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 全缺/claims.user_id 缺陷 → 真实 401 Dingo 401001（固定文案）。"
							+ "@FlexibleBody Map **仅 body**。id 必填 Long（缺失/非法 → **嵌入 422 缺少参数**，Resource 通道）；"
							+ "**6 字段格式校验走 BadRequest → 嵌入 400**（区别 create 端点全 422）：姓名/身份证号 trim 非空、年龄非负 Int、"
							+ "性别 Number/数字串、手机号 ^1[3456789][0-9]{9}$、relationship Int。"
							+ "服务端校验（@Transactional，嵌入 422）：记录查无/非本人 → 不存在该用药人；他人身份证重复 → 不能重复添加同一个用药人；"
							+ "relationship ∉ 1..5 → 与本人关系类型错误；本人被他人占用 → 提示修改；年龄 <6 → 不支持添加6岁以下用药人；UPDATE 行数≠1 → 未查询到更新数据。"
							+ "副作用：UPDATE 6 字段+updated（relationship=1 → is_default=1，**非 1 不回写 is_default**）。成功恒 data={success:true}。",
			operationId = "h5app.wxapp.members.medicationpersonnel.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "用药人更新入参（@FlexibleBody 仅 body；id + 6 必填键；id 422 / 字段 400 双通道）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontMedicationUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"id\":1,\"user_family_name\":\"张三\",\"user_family_id_card\":\"310101199001011234\",\"user_family_age\":31,\"user_family_gender\":1,\"user_family_phone\":\"13800000000\",\"relationship\":2}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → data={success:true}；字段格式失败 → {data:{message,status_code:400}}；"
								+ "id/服务端校验失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontMedicationCreateSuccessEnvelopeDoc.class,
													MembersFrontMedicationParam400EnvelopeDoc.class,
													MembersFrontMedicationUpdateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "fail-field-400",
											summary = "手机号格式（嵌入 400，字段通道）",
											value = "{\"data\":{\"message\":\"请填写正确的手机号\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-id-422",
											summary = "id 缺失（嵌入 422，Resource 通道）",
											value = "{\"data\":{\"message\":\"缺少参数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "记录查无/非本人（嵌入 422）",
											value = "{\"data\":{\"message\":\"不存在该用药人\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-update-miss",
											summary = "UPDATE 未命中（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 全缺/claims.user_id 缺陷（固定文案化）"
								+ "→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = MembersFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(
			value = "/wxapp/medicationPersonnel",
			name = "用药人更新",
			produces = org.springframework.http.MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		Map<String, Object> b = body == null ? Collections.emptyMap() : body;

		long id = parseLongOrResourceException(b.get("id"), "缺少参数");

		String userFamilyName = trimToNull(b.get("user_family_name"));
		if (!StringUtils.hasText(userFamilyName)) {
			throw new BadRequestException("请填写正确的用药人姓名");
		}
		String userFamilyIdCard = trimToNull(b.get("user_family_id_card"));
		if (!StringUtils.hasText(userFamilyIdCard)) {
			throw new BadRequestException("请填写正确的用药人身份证号");
		}
		int userFamilyAge = parseNonNegativeIntBadRequest(b.get("user_family_age"), "请填写正确的用药人年龄");
		int userFamilyGender = parseGenderBadRequest(b.get("user_family_gender"));
		String userFamilyPhone = trimToNull(b.get("user_family_phone"));
		if (!StringUtils.hasText(userFamilyPhone) || !MOBILE_CN.matcher(userFamilyPhone).matches()) {
			throw new BadRequestException("请填写正确的手机号");
		}
		int relationship = parseIntRequiredBadRequest(b.get("relationship"), "请选择正确的与本人关系");

		Map<String, Object> result = medicationPersonnelUpdateService.update(
				companyId,
				userId,
				id,
				userFamilyName,
				userFamilyIdCard,
				userFamilyAge,
				userFamilyGender,
				userFamilyPhone,
				relationship);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "用药人列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 全缺/claims.user_id 缺陷 → 真实 401 Dingo 401001（固定文案）。"
							+ "分页宽松解析：page 缺失/非 Int → 1（**负值不校验**）；**pageSize 缺失/非 Int/≤0 → null → 不分页返回全部**。"
							+ "查询（readOnly）：company+user_id；is_default DESC, created DESC；total_count=Long 计数。"
							+ "data 恒 2 键 total_count + list（12 键行，同详情端；无记录 → 0/[]）。只读，无副作用；无业务 400/422 分支。",
			operationId = "h5app.wxapp.members.medicationpersonnel.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；非 Int 回落 1；负值不校验，仅 pageSize>0 时参与 offset）", example = "1",
						schema = @Schema(type = "string")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（**缺失/非 Int/≤0 → 不分页返回全部**；无上限截断）", example = "20",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（12 键行，example 节选；无记录 → 0/[]）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontMedicationListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（本人默认在前）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":["
															+ "{\"id\":1,\"company_id\":38,\"user_id\":101,\"user_family_name\":\"张三\","
															+ "\"user_family_id_card\":\"310101199001011234\",\"user_family_age\":30,\"user_family_gender\":1,"
															+ "\"user_family_phone\":\"13800000000\",\"relationship\":1,\"is_default\":1,"
															+ "\"created\":1780848000,\"updated\":1780848000},"
															+ "{\"id\":2,\"company_id\":38,\"user_id\":101,\"user_family_name\":\"张小四\","
															+ "\"user_family_id_card\":\"310101201501011234\",\"user_family_age\":11,\"user_family_gender\":2,"
															+ "\"user_family_phone\":\"13800000000\",\"relationship\":3,\"is_default\":0,"
															+ "\"created\":1780848001,\"updated\":1780848001}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 全缺/claims.user_id 缺陷（固定文案化）"
								+ "→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = MembersFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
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
			value = "/wxapp/medicationPersonnel/list",
			name = "用药人列表",
			produces = org.springframework.http.MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageParam,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeParam) {
		int page = parseMedicationPersonnelListPage(pageParam);
		Integer pageSize = parseMedicationPersonnelListPageSize(pageSizeParam);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		Map<String, Object> data = medicationPersonnelListService.getList(companyId, userId, page, pageSize);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "用药人详情",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 全缺/claims.user_id 缺陷 → 真实 401 Dingo 401001（固定文案）。"
							+ "query id 必填（缺失/空白/≤0 → BadRequest → **嵌入 400 缺少参数**；**非 Long 字面量 → Resource → 嵌入 422 用药人信息不存在**，双通道）。"
							+ "查询（readOnly）：medication_personnel WHERE id+company_id+user_id；查无/非本人 → 嵌入 422 用药人信息不存在。"
							+ "成功 data=12 键行（域字段直映射；is_default：relationship=1 时 1）。只读，无副作用。",
			operationId = "h5app.wxapp.members.medicationpersonnel.detail",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.QUERY, required = true,
						description = "用药人记录 ID（必填正 Long；缺失/空白/≤0 → 嵌入 400；非 Long/查无 → 嵌入 422 用药人信息不存在）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=12 键行；id 缺失/≤0 → {data:{message:缺少参数,status_code:400}}；"
								+ "id 非法/查无 → {data:{message:用药人信息不存在,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontMedicationDetailSuccessEnvelopeDoc.class,
													MembersFrontMedicationParam400EnvelopeDoc.class,
													MembersFrontMedicationDetailBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":38,\"user_id\":101,"
															+ "\"user_family_name\":\"张三\",\"user_family_id_card\":\"310101199001011234\","
															+ "\"user_family_age\":30,\"user_family_gender\":1,\"user_family_phone\":\"13800000000\","
															+ "\"relationship\":2,\"is_default\":0,\"created\":1780848000,\"updated\":1780848000}}"),
									@ExampleObject(
											name = "fail-param-400",
											summary = "id 缺失/≤0（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少参数\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非法/查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"用药人信息不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 全缺/claims.user_id 缺陷（固定文案化）"
								+ "→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = MembersFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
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
			value = "/wxapp/medicationPersonnel/detail",
			name = "用药人详情",
			produces = org.springframework.http.MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String idParam) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		long id = parseDetailIdOrBadRequest(idParam);
		Map<String, Object> data = medicationPersonnelDetailService.getDetail(companyId, userId, id);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "用药人删除",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 属性/claims 均缺 → 真实 401 Dingo 401001；claims.user_id 空白/非 Long/≤0 →「还未授权，请授权手机号」→ 真实 401 固定文案。"
							+ "query id 必填（缺失/空白/≤0 → BadRequest → 类级 DINGO_400 → **嵌入 400 缺少参数**；"
							+ "**非 Long 字面量 → 直接 success:true 软跳过不删除**，源码行为）。"
							+ "删除（@Transactional）：medication_personnel WHERE id+company_id+user_id 物理 DELETE（**删 0 行仍 success:true**）。"
							+ "成功恒 data={success:true}。",
			operationId = "h5app.wxapp.members.medicationpersonnel.delete",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.QUERY, required = true,
						description = "用药人记录 ID（必填正 Long；缺失/空白/≤0 → 嵌入 400 缺少参数；非 Long → success:true 软跳过）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功/软跳过 → 标准 ApiResult data={success:true}；参数缺失/≤0 → {data:{message:缺少参数,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontMedicationDeleteSuccessEnvelopeDoc.class,
													MembersFrontMedicationParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（含软跳过/删 0 行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "id 缺失/≤0（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少参数\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 全缺/claims.user_id 缺陷（固定文案化）"
								+ "→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = MembersFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(
			value = "/wxapp/medicationPersonnel",
			name = "用药人删除",
			produces = org.springframework.http.MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> deleteMedicationPersonnel(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String idParam) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);

		if (idParam == null) {
			throw new BadRequestException("缺少参数");
		}
		String trim = idParam.trim();
		if (!StringUtils.hasText(trim)) {
			throw new BadRequestException("缺少参数");
		}
		long id;
		try {
			id = Long.parseLong(trim);
		} catch (NumberFormatException e) {
			return ApiResult.ok(Map.of("success", true));
		}
		if (id <= 0L) {
			throw new BadRequestException("缺少参数");
		}
		medicationPersonnelDeleteService.deleteMedicationPersonnel(companyId, userId, id);
		return ApiResult.ok(Map.of("success", true));
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long resolveCompanyId(HttpServletRequest request, Map<String, Object> claims) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long fromAttr = parsePositiveLongOrZero(companyAttr);
		if (fromAttr > 0L) {
			return fromAttr;
		}
		long fromClaims = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (fromClaims > 0L) {
			return fromClaims;
		}
		throw new UnauthorizedException("Unable to authenticate user.");
	}

	private static long resolveUserId(Map<String, Object> claims) {
		String userIdStr = Objects.toString(claims.get("user_id"), "").trim();
		if (!StringUtils.hasText(userIdStr)) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		try {
			long userId = Long.parseLong(userIdStr);
			if (userId <= 0L) {
				throw new UnauthorizedException("还未授权，请授权手机号");
			}
			return userId;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
	}

	private static int parseMedicationPersonnelListPage(String pageParam) {
		if (pageParam == null || !StringUtils.hasText(pageParam.trim())) {
			return 1;
		}
		String t = pageParam.trim();
		try {
			return Integer.parseInt(t);
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static Integer parseMedicationPersonnelListPageSize(String pageSizeParam) {
		if (pageSizeParam == null || !StringUtils.hasText(pageSizeParam.trim())) {
			return null;
		}
		String t = pageSizeParam.trim();
		try {
			int p = Integer.parseInt(t);
			if (p <= 0) {
				return null;
			}
			return p;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static long parseDetailIdOrBadRequest(String idParam) {
		if (idParam == null) {
			throw new BadRequestException("缺少参数");
		}
		String trim = idParam.trim();
		if (!StringUtils.hasText(trim)) {
			throw new BadRequestException("缺少参数");
		}
		try {
			long id = Long.parseLong(trim);
			if (id <= 0L) {
				throw new BadRequestException("缺少参数");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new ResourceException("用药人信息不存在");
		}
	}

	private static long parsePositiveLongOrZero(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s && StringUtils.hasText(s)) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		try {
			return Long.parseLong(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static String trimToNull(Object raw) {
		if (raw == null) {
			return null;
		}
		String s = String.valueOf(raw).trim();
		return s.isEmpty() ? null : s;
	}

	private static int parseNonNegativeIntRequired(Object raw, String badRequestMessage) {
		if (raw == null) {
			throw new ResourceException(badRequestMessage);
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			if (v < 0L || v > Integer.MAX_VALUE) {
				throw new ResourceException(badRequestMessage);
			}
			return (int) v;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				throw new ResourceException(badRequestMessage);
			}
			try {
				int v = Integer.parseInt(t);
				if (v < 0) {
					throw new ResourceException(badRequestMessage);
				}
				return v;
			} catch (NumberFormatException e) {
				throw new ResourceException(badRequestMessage);
			}
		}
		throw new ResourceException(badRequestMessage);
	}

	private static int parseGender(Object raw) {
		if (raw == null) {
			throw new ResourceException("请填写正确的用药人性别");
		}
		if (raw instanceof String s) {
			if (!StringUtils.hasText(s.trim())) {
				throw new ResourceException("请填写正确的用药人性别");
			}
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		if (raw instanceof String s) {
			String t = s.trim();
			try {
				return Integer.parseInt(t);
			} catch (NumberFormatException e) {
				throw new ResourceException("请填写正确的用药人性别");
			}
		}
		throw new ResourceException("请填写正确的用药人性别");
	}

	private static int parseIntRequired(Object raw, String badRequestMessage) {
		if (raw == null) {
			throw new ResourceException(badRequestMessage);
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				throw new ResourceException(badRequestMessage);
			}
			try {
				return Integer.parseInt(t);
			} catch (NumberFormatException e) {
				throw new ResourceException(badRequestMessage);
			}
		}
		throw new ResourceException(badRequestMessage);
	}

	private static long parseLongOrResourceException(Object raw, String message) {
		if (raw == null) {
			throw new ResourceException(message);
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				throw new ResourceException(message);
			}
			try {
				return Long.parseLong(t);
			} catch (NumberFormatException e) {
				throw new ResourceException(message);
			}
		}
		try {
			return Long.parseLong(String.valueOf(raw).trim());
		} catch (NumberFormatException e) {
			throw new ResourceException(message);
		}
	}

	private static int parseNonNegativeIntBadRequest(Object raw, String message) {
		if (raw == null) {
			throw new BadRequestException(message);
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			if (v < 0L || v > Integer.MAX_VALUE) {
				throw new BadRequestException(message);
			}
			return (int) v;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				throw new BadRequestException(message);
			}
			try {
				int v = Integer.parseInt(t);
				if (v < 0) {
					throw new BadRequestException(message);
				}
				return v;
			} catch (NumberFormatException e) {
				throw new BadRequestException(message);
			}
		}
		throw new BadRequestException(message);
	}

	private static int parseGenderBadRequest(Object raw) {
		if (raw == null) {
			throw new BadRequestException("请填写正确的用药人性别");
		}
		if (raw instanceof String s) {
			if (!StringUtils.hasText(s.trim())) {
				throw new BadRequestException("请填写正确的用药人性别");
			}
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		if (raw instanceof String s) {
			String t = s.trim();
			try {
				return Integer.parseInt(t);
			} catch (NumberFormatException e) {
				throw new BadRequestException("请填写正确的用药人性别");
			}
		}
		throw new BadRequestException("请填写正确的用药人性别");
	}

	private static int parseIntRequiredBadRequest(Object raw, String message) {
		if (raw == null) {
			throw new BadRequestException(message);
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				throw new BadRequestException(message);
			}
			try {
				return Integer.parseInt(t);
			} catch (NumberFormatException e) {
				throw new BadRequestException(message);
			}
		}
		throw new BadRequestException(message);
	}
}
