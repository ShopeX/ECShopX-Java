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

package cn.shopex.ecshopx.community.api.front.v1.chief;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.community.api.admin.v1.CommunityAdminRequestMerge;
import cn.shopex.ecshopx.community.service.CommunityChiefService;
import cn.shopex.ecshopx.community.service.CommunityChiefZitiService;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefZitiListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefZitiCreateBodyDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefZitiCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefZitiCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefZitiUpdateBodyDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefZitiUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefZitiUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefZitiOwner403EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefDenied403EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontServerErrorEnvelopeDoc;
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
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-社区团购自提点", description = "团长自提点管理（community chief ziti）")
@RestController("communityFrontChiefV1ChiefZiti")
@RequestMapping("/api/v1/h5app")
public class CommunityChiefZitiController {

	private final CommunityChiefService communityChiefService;
	private final CommunityChiefZitiService communityChiefZitiService;

	public CommunityChiefZitiController(
			CommunityChiefService communityChiefService,
			CommunityChiefZitiService communityChiefZitiService) {
		this.communityChiefService = communityChiefService;
		this.communityChiefZitiService = communityChiefZitiService;
	}

	@Operation(
			summary = "自提点列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims 缺陷"
					+ " → 401；非团长 → 嵌入 403 只有团长才能操作。无入参。**data 直接为行数组**（本团长全部自提点，无排序无分页；无 → []）。行恒 18 键：**ziti_"
					+ "id/chief_id 字符串化**；regions 双键 JSON 解析（列表形态空白/非法 → null）；is_default 0/1。只读无业务失败分支。",
			operationId = "h5app.wxapp.community.chief.ziti.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=行数组（恒 18 键；无 → []）。失败：data.status_code=403（只有团长才能操作）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefZitiListSuccessEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（18 键行；id 字符串化）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"ziti_id\":\"1\",\"chief_id\":\"10\",\"zit"
					+ "i_name\":\"小区东门自提点\",\"province\":null,\"city\":null,\"area\":null,\"regions_id\":null,"
					+ "\"regions\":null,\"address\":\"某路 1 号\",\"lat\":null,\"lng\":null,\"ziti_contact_user\":"
					+ "null,\"ziti_contact_mobile\":null,\"ziti_pics\":null,\"is_default\":0,\"ziti_status\":nu"
					+ "ll,\"created_at\":1767225600,\"updated_at\":null}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无自提点（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/community/chief/ziti", name = "自提点列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> actionList(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		long chiefId = resolveChiefId(request, companyId);
		List<Map<String, Object>> list = communityChiefZitiService.listChiefZitiForH5(chiefId);
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "添加自提点",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims 缺陷"
					+ " → 401；非团长 → 嵌入 403 只有团长才能操作。**方法级 DINGO_422 覆盖类级 DINGO_400**。@FlexibleBody(required=fal"
					+ "se)：JSON CT query 非空白先入 + body putAll；非法 JSON 不报错。ziti_name/address 必填（422 自提点名称不能为空/地址不"
					+ "能为空）；province/city/area/联系人/手机/图片可选空白 → null；lat/lng toString trim；regions_id/regions 字符"
					+ "串原样或集合 JSON 序列化（失败 → 422 参数类型错误）；is_default 宽松布尔；ziti_status 缺省 success。副作用（事务）：INSERT +"
					+ " 重查回显恒 18 键行（id 字符串化）。",
			operationId = "h5app.wxapp.community.chief.ziti.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "ziti_name/address 必填；其余可选",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityChiefZitiCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "ziti-create-body",
															summary = "最简自提点",
															value = "{\"ziti_name\":\"小区东门自提点\",\"address\":\"某路 1 号\",\"is_default\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=新自提点行恒 18 键。失败：data.status_code=422（自提点名称不能为空 / 地址不能为空 / 参数类型错误）或 403（只有团长才能操作）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefZitiCreateSuccessEnvelopeDoc.class,
													CommunityChiefZitiCreateBizFailEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（18 键行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"ziti_id\":\"1\",\"chief_id\":\"10\",\"ziti"
					+ "_name\":\"小区东门自提点\",\"province\":null,\"city\":null,\"area\":null,\"regions_id\":null,\""
					+ "regions\":null,\"address\":\"某路 1 号\",\"lat\":null,\"lng\":null,\"ziti_contact_user\":nu"
					+ "ll,\"ziti_contact_mobile\":null,\"ziti_pics\":null,\"is_default\":0,\"ziti_status\":\"su"
					+ "ccess\",\"created_at\":1767225600,\"updated_at\":1767225600}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "名称空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"自提点名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-address",
											summary = "地址空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"地址不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常事务回滚后走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/community/chief/ziti", name = "添加自提点")
	public ResponseEntity<ApiResult<Map<String, Object>>> actionCreate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		long chiefId = resolveChiefId(request, companyId);
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);

		String zitiName = stringVal(merged.get("ziti_name"));
		if (!StringUtils.hasText(zitiName)) {
			throw new BadRequestException("自提点名称不能为空");
		}
		String addr = stringVal(merged.get("address"));
		if (!StringUtils.hasText(addr)) {
			throw new BadRequestException("地址不能为空");
		}

		Map<String, Object> data = communityChiefZitiService.createChiefZiti(chiefId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "修改自提点",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims 缺陷"
					+ " → 401；非团长 → 嵌入 403 只有团长才能操作。**方法级 DINGO_422**。path ziti_id 严格正整数（否则 422 无效的自提点）；无行 → 同文"
					+ "案；chief_id 不匹配 → **嵌入 403 只能修改自己的自提点**。**14 键全部可选 isset 语义**（键存在且非 null 才更新）；无业务键不 UPDAT"
					+ "E 仅回显；UPDATE 0 行/重查 null → 422 未查询到更新数据；regions 序列化失败 → 422 参数类型错误。成功 data=重查行恒 18 键（**r"
					+ "egions 空白/非法 → []，与列表 null 形态不同**）。副作用（事务）：isset 键 UPDATE + updated_at。",
			operationId = "h5app.wxapp.community.chief.ziti.update",
			parameters = {
				@Parameter(name = "ziti_id", in = ParameterIn.PATH, required = true,
						description = "自提点 id（严格正整数；否则 422 无效的自提点）", example = "1", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "14 键全部可选（isset 才更新）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityChiefZitiUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "ziti-update-body",
															summary = "改地址",
															value = "{\"address\":\"某路 2 号\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=重查行恒 18 键（regions 空白 → []）。失败：data.status_code=422（无效的自提点 / 未查询到更新数据 / 参数类型错误）或 403（只有团长才能操作 / 只能修改自己的自提点）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefZitiUpdateSuccessEnvelopeDoc.class,
													CommunityChiefZitiUpdateBizFailEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class,
													CommunityChiefZitiOwner403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（18 键；regions=[] 形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"ziti_id\":\"1\",\"chief_id\":\"10\",\"ziti"
					+ "_name\":\"小区东门自提点\",\"province\":null,\"city\":null,\"area\":null,\"regions_id\":[],\"re"
					+ "gions\":[],\"address\":\"某路 2 号\",\"lat\":null,\"lng\":null,\"ziti_contact_user\":null,"
					+ "\"ziti_contact_mobile\":null,\"ziti_pics\":null,\"is_default\":0,\"ziti_status\":\"succe"
					+ "ss\",\"created_at\":1767225600,\"updated_at\":1767229200}}"),
									@ExampleObject(
											name = "fail-invalid",
											summary = "id 非法/无行（嵌入 422）",
											value = "{\"data\":{\"message\":\"无效的自提点\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-owner",
											summary = "非本人自提点（嵌入 403）",
											value = "{\"data\":{\"message\":\"只能修改自己的自提点\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/community/chief/ziti/{ziti_id}", name = "修改自提点")
	public ResponseEntity<ApiResult<Map<String, Object>>> actionUpdate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("ziti_id") String zitiIdStr,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long zitiId = parseZitiIdPath(zitiIdStr);
		long companyId = parseCompanyIdFromRequest(request);
		long chiefId = resolveChiefId(request, companyId);
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = communityChiefZitiService.updateChiefZiti(zitiId, chiefId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private long parseZitiIdPath(String raw) {
		if (raw == null) {
			throw new ResourceException("无效的自提点");
		}
		String t = raw.trim();
		try {
			long id = Long.parseLong(t);
			if (id <= 0L) {
				throw new ResourceException("无效的自提点");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new ResourceException("无效的自提点");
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

	@SuppressWarnings("unchecked")
	private long resolveChiefId(HttpServletRequest request, long companyId) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> m)) {
			throw new ForbiddenException("只有团长才能操作");
		}
		return communityChiefService.resolveChiefIdForH5(companyId, (Map<String, Object>) m);
	}

	private static String stringVal(Object o) {
		return o == null ? "" : o.toString().trim();
	}
}
