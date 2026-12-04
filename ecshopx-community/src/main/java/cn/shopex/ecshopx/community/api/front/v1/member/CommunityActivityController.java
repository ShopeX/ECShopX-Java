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

package cn.shopex.ecshopx.community.api.front.v1.member;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.core.domain.PageResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.community.domain.CommunityChiefDistributor;
import cn.shopex.ecshopx.community.dto.CommunityItemsListQuery;
import cn.shopex.ecshopx.community.dto.MemberH5ActivityListParams;
import cn.shopex.ecshopx.community.mapper.CommunityChiefDistributorMapper;
import cn.shopex.ecshopx.community.service.CommunityActivityService;
import cn.shopex.ecshopx.community.service.CommunityItemsListService;
import cn.shopex.ecshopx.community.api.front.v1.member.doc.CommunityMemberActivityListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.member.doc.CommunityMemberActivityDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.member.doc.CommunityMemberActivityDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.member.doc.CommunityMemberActivityId400EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.member.doc.CommunityMemberItemsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.member.doc.CommunityMemberItemsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.member.doc.CommunityMemberItemsParam400EnvelopeDoc;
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
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-社区团购会员", description = "会员端团购活动与商品（community member）")
@RestController("communityFrontMemberV1Activity")
@RequestMapping("/api/v1/h5app")
public class CommunityActivityController {

	private final CommunityActivityService communityActivityService;
	private final CommunityChiefDistributorMapper communityChiefDistributorMapper;
	private final CommunityItemsListService communityItemsListService;

	public CommunityActivityController(
			CommunityActivityService communityActivityService,
			CommunityChiefDistributorMapper communityChiefDistributorMapper,
			CommunityItemsListService communityItemsListService) {
		this.communityActivityService = communityActivityService;
		this.communityChiefDistributorMapper = communityChiefDistributorMapper;
		this.communityItemsListService = communityItemsListService;
	}

	@Operation(
			summary = "会员端活动列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id 缺失/非数字/≤0"
					+ " → 401。**不要求团长身份**（JWT chief_id>0 时附加过滤，否则全租户）。page/page_size int（缺省 1/20；<1 钳到 1）。tab_s"
					+ "tatus 归一（all/waiting/end/running；空白/未知 → all）：waiting → public 且 start>now；running → pub"
					+ "lic 且 start≤now≤end；end → status IN(public,success,fail) 且 end<now；all/未知 → status IN(pu"
					+ "blic,success,fail)。activity_name trim 非空 → contains LIKE %name%；order_by=order_num → 订单数"
					+ " SQL 排序分页，否则 created_at DESC。行结构与团长列表同源（34 键上限 + items 96 键 + ziti 22 键，schema 复用 Commun"
					+ "ityActivityListRow）。只读无业务失败分支。",
			operationId = "h5app.wxapp.community.member.activity.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 钳到 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "page_size", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；<1 钳到 1）", example = "20", schema = @Schema(type = "integer", defaultValue = "20")),
				@Parameter(name = "tab_status", in = ParameterIn.QUERY,
						description = "标签（all/waiting/end/running；空白/未知归 all）", example = "all", schema = @Schema(type = "string", defaultValue = "all")),
				@Parameter(name = "activity_name", in = ParameterIn.QUERY,
						description = "活动名 contains 过滤（trim 非空才生效）", example = "水果", schema = @Schema(type = "string")),
				@Parameter(name = "order_by", in = ParameterIn.QUERY,
						description = "排序（order_num → 订单数排序；其他 → created_at DESC）", example = "order_num", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 34 键上限，schema 复用团长列表）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityMemberActivityListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（list=[]；命中行 34 键见 CommunityActivityListRow）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping(value = "/wxapp/community/member/activity", name = "会员端活动列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(name = "page_size", required = false, defaultValue = "20") int pageSize,
			@Parameter(hidden = true) @RequestParam(name = "tab_status", required = false, defaultValue = "all") String tabStatus,
			@Parameter(hidden = true) @RequestParam(name = "activity_name", required = false) String activityName,
			@Parameter(hidden = true) @RequestParam(name = "order_by", required = false) String orderBy) {
		page = Math.max(1, page);
		pageSize = Math.max(1, pageSize);
		long companyId = parseCompanyIdFromRequest(request);
		Long optionalChiefId = parseOptionalChiefIdFromClaims(request);
		String tabNorm = normalizeMemberTabStatus(tabStatus);
		String nameContains = null;
		if (StringUtils.hasText(activityName)) {
			String trimmed = activityName.trim();
			nameContains = trimmed.isEmpty() ? null : trimmed;
		}
		boolean orderByOrderNum =
				StringUtils.hasText(orderBy) && "order_num".equals(orderBy.trim());
		MemberH5ActivityListParams params =
				new MemberH5ActivityListParams(tabNorm, nameContains, orderByOrderNum);
		Map<String, Object> data =
				communityActivityService.getMemberH5ActivityList(
						companyId, optionalChiefId, params, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "会员端活动详情",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id 缺陷 → 401。"
					+ "**不要求团长身份**。path activity_id 严格正整数（否则 **嵌入 400 活动ID无效**，member 类级 DINGO_400，chief 端同文案 4"
					+ "22）；活动不存在/他租户 → 422 无效的活动。data 与团长详情同源（39 键上限：主表 17 + setting 5 + chief_info/items/ziti/"
					+ "聚合/orders/buttons 等；schema 复用 CommunityActivityDetailData）。差异：controller 仅覆盖 distributor"
					+ "_id（活动 chief 首个绑定店铺，无 → 0）；**is_activity_author 恒 false（不比较 viewer）**。只读无副作用。",
			operationId = "h5app.wxapp.community.member.activity.detail",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.PATH, required = true,
						description = "活动 id（严格正整数；否则 400 活动ID无效）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=详情 39 键上限（schema 复用团长详情；is_activity_author 恒 false）。失败：data.status_code=422（无效的活动）或 400（活动ID无效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityMemberActivityDetailSuccessEnvelopeDoc.class,
													CommunityMemberActivityDetailBizFailEnvelopeDoc.class,
													CommunityMemberActivityId400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（关键字段截选；完整 39 键见 CommunityActivityDetailData；is_activity_author=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"activity_status\":\"public\",\"condition_type\":\"num\",\"chief_info\":null,\"items\":[],\"ziti\":[],\"total_fee\":0,\"order_num\":0,\"user_num\":0,\"payed_order_num\":0,\"can_writeoff\":0,\"last_second\":0,\"save_time\":\"1小时前\",\"orders\":[],\"is_activity_author\":false,\"buttons\":[\"update\",\"success\",\"fail\"],\"activity_status_msg\":\"跟团中\",\"activity_delivery_status_msg\":\"未发货\",\"show_buy\":true,\"distributor_id\":10}}"),
									@ExampleObject(
											name = "fail-invalid",
											summary = "活动不存在/他租户（嵌入 422）",
											value = "{\"data\":{\"message\":\"无效的活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "path 非正整数（**嵌入 400**）",
											value = "{\"data\":{\"message\":\"活动ID无效\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping(value = "/wxapp/community/member/activity/{activity_id}", name = "会员端活动详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("activity_id") String activityId) {
		long companyId = parseCompanyIdFromRequest(request);
		long activityIdLong = parseActivityPathId(activityId);
		Map<String, Object> data =
				communityActivityService.getH5ActivityDetailMap(companyId, activityIdLong);
		long activityChiefId = longFromMapValue(data.get("chief_id"));
		CommunityChiefDistributor dist =
				communityChiefDistributorMapper.selectOne(
						new LambdaQueryWrapper<CommunityChiefDistributor>()
								.eq(CommunityChiefDistributor::getChiefId, activityChiefId)
								.last("LIMIT 1"));
		data.put(
				"distributor_id",
				dist != null && dist.getDistributorId() != null ? Math.toIntExact(dist.getDistributorId()) : 0);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "会员端团长商品列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id 缺陷 → 401。"
					+ "**不要求团长身份**。chief_id query 必填正整数（缺失/空白/非数字/≤0 → 422 必须选择活动的团长信息）。店铺集合=该团长**全部绑定店铺 IN**（去"
					+ "重；空 → 422 当前团长没有配置店铺；id 超 int → 嵌入 400 参数错误）；distributor_id>0 覆盖为单店。page/page_size int（缺"
					+ "省 1/20；page<1 → 1；pageSize≤0 → 10；>2000 裁剪）。固定 approve_status=onsale + audit_status=appr"
					+ "oved。与 admin/团长端共用 getItemsList：data={total_count,list}，行 90 键（schema 复用 CommunityItemsL"
					+ "istRow），item_id DESC。只读。",
			operationId = "h5app.wxapp.community.member.items",
			parameters = {
				@Parameter(name = "chief_id", in = ParameterIn.QUERY, required = true,
						description = "团长 id（必填正整数；否则 422 必须选择活动的团长信息）", example = "10", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 → 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "page_size", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；≤0 → 10；>2000 裁剪 2000）", example = "20", schema = @Schema(type = "integer", defaultValue = "20")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（>0 时覆盖为单店过滤）", example = "10", schema = @Schema(type = "integer"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 90 键，schema 复用）。失败：data.status_code=422（必须选择活动的团长信息 / 当前团长没有配置店铺）或 400（参数错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityMemberItemsSuccessEnvelopeDoc.class,
													CommunityMemberItemsBizFailEnvelopeDoc.class,
													CommunityMemberItemsParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "无在售商品（list=[]；行 90 键见 CommunityItemsListRow）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-chief",
											summary = "chief_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"必须选择活动的团长信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-shop",
											summary = "无绑定店铺（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前团长没有配置店铺\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping(value = "/wxapp/community/member/items", name = "会员端团长商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDisitrbutorItemList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "chief_id", required = false) String chiefIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(name = "page_size", required = false, defaultValue = "20") int pageSize,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) Integer distributorIdParam) {
		long companyId = parseCompanyIdFromRequest(request);
		if (chiefIdRaw == null || !StringUtils.hasText(chiefIdRaw.trim())) {
			throw new ResourceException("必须选择活动的团长信息");
		}
		long chiefId;
		try {
			chiefId = Long.parseLong(chiefIdRaw.trim());
			if (chiefId <= 0L) {
				throw new ResourceException("必须选择活动的团长信息");
			}
		} catch (NumberFormatException e) {
			throw new ResourceException("必须选择活动的团长信息");
		}
		List<CommunityChiefDistributor> chiefRows =
				communityChiefDistributorMapper.selectList(
						new LambdaQueryWrapper<CommunityChiefDistributor>()
								.eq(CommunityChiefDistributor::getChiefId, chiefId));
		List<Integer> distributorIds =
				chiefRows.stream()
						.map(CommunityChiefDistributor::getDistributorId)
						.filter(Objects::nonNull)
						.map(
								did -> {
									try {
										return Math.toIntExact(did);
									} catch (ArithmeticException e) {
										throw new BadRequestException("参数错误");
									}
								})
						.distinct()
						.toList();
		if (distributorIds.isEmpty()) {
			throw new ResourceException("当前团长没有配置店铺");
		}
		if (distributorIdParam != null && distributorIdParam > 0) {
			distributorIds = List.of(distributorIdParam);
		}
		CommunityItemsListQuery query =
				CommunityItemsListQuery.builder()
						.companyId(companyId)
						.operatorType("")
						.distributorId(0)
						.distributorIds(distributorIds)
						.keywords(null)
						.itemName(null)
						.itemBn(null)
						.barcode(null)
						.approveStatus("onsale")
						.auditStatus("approved")
						.brandIdRaw(null)
						.categoryRaw(null)
						.inActivityParameterPresent(false)
						.inActivity(false)
						.normalizedActivityId(null)
						.page(page)
						.pageSize(pageSize)
						.build();
		PageResult<Map<String, Object>> pr = communityItemsListService.getItemsList(query);
		return ResponseEntity.ok(
				ApiResult.ok(Map.of("total_count", pr.getTotal(), "list", pr.getList())));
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
	private static Long parseOptionalChiefIdFromClaims(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?>)) {
			return null;
		}
		Map<String, Object> claims = (Map<String, Object>) raw;
		Object cid = claims.get("chief_id");
		if (cid instanceof Number n) {
			long v = n.longValue();
			return v > 0L ? v : null;
		}
		if (cid != null && StringUtils.hasText(cid.toString())) {
			try {
				long v = Long.parseLong(cid.toString().trim());
				return v > 0L ? v : null;
			} catch (NumberFormatException e) {
				return null;
			}
		}
		return null;
	}

	private static String normalizeMemberTabStatus(String tabStatus) {
		if (!StringUtils.hasText(tabStatus)) {
			return "all";
		}
		String t = tabStatus.trim();
		return switch (t) {
			case "all", "waiting", "end", "running" -> t;
			default -> "all";
		};
	}

	private static long parseActivityPathId(String activityId) {
		if (!StringUtils.hasText(activityId)) {
			throw new BadRequestException("活动ID无效");
		}
		try {
			long id = Long.parseLong(activityId.trim());
			if (id <= 0L) {
				throw new BadRequestException("活动ID无效");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new BadRequestException("活动ID无效");
		}
	}

	private static long longFromMapValue(Object v) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v != null && StringUtils.hasText(v.toString())) {
			try {
				return Long.parseLong(v.toString().trim());
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		return 0L;
	}
}
