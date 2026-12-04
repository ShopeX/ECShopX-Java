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
import cn.shopex.ecshopx.common.core.domain.PageResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.DateExpressionParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.community.api.admin.v1.CommunityAdminRequestMerge;
import cn.shopex.ecshopx.community.domain.CommunityChiefDistributor;
import cn.shopex.ecshopx.community.dto.CommunityItemsListQuery;
import cn.shopex.ecshopx.community.dto.chief.ChiefActivityZitiInput;
import cn.shopex.ecshopx.community.dto.chief.CreateChiefActivityInput;
import cn.shopex.ecshopx.community.dto.chief.UpdateChiefActivityInput;
import cn.shopex.ecshopx.community.mapper.CommunityChiefDistributorMapper;
import cn.shopex.ecshopx.community.service.CommunityActivityService;
import cn.shopex.ecshopx.community.service.CommunityChiefService;
import cn.shopex.ecshopx.community.service.CommunityItemsListService;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityActivityListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefDenied403EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityCreateActivityBodyDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityCreateActivitySuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityCreateActivityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityActivityStatusBodyDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityActivityStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityActivityStatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityActivityOwner403EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityActivityDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityActivityDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityUpdateActivityBodyDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityUpdateActivitySuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityUpdateActivityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityConfirmDeliverySuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityConfirmDeliveryBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefItemsBizFailEnvelopeDoc;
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
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashSet;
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

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-社区团购活动", description = "团长团购活动管理（community chief activity）")
@RestController("communityFrontChiefV1Activity")
@RequestMapping("/api/v1/h5app")
public class CommunityActivityController {

	private final CommunityActivityService communityActivityService;
	private final CommunityChiefDistributorMapper communityChiefDistributorMapper;
	private final CommunityChiefService communityChiefService;
	private final CommunityItemsListService communityItemsListService;

	public CommunityActivityController(
			CommunityActivityService communityActivityService,
			CommunityChiefDistributorMapper communityChiefDistributorMapper,
			CommunityChiefService communityChiefService,
			CommunityItemsListService communityItemsListService) {
		this.communityActivityService = communityActivityService;
		this.communityChiefDistributorMapper = communityChiefDistributorMapper;
		this.communityChiefService = communityChiefService;
		this.communityItemsListService = communityItemsListService;
	}

	@Operation(
			summary = "团购活动列表",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / 403 disabled 403001）；方法内 co"
					+ "mpany_id 缺失/非数字/≤0 → 401 Dingo 401001；团长解析：claims 非 Map 或 JWT chief_id 缺失且会员（user_id 兜底 "
					+ "sub）回表 community_chief 无行 → ForbiddenException → **HTTP 200 嵌入 403「只有团长才能操作」**。双路径同一方法：/"
					+ "wxapp/community/activity/lists 与 GET /wxapp/community/chief/activity（同一 @GetMapping 双 value；springdoc 为两路径输出同一 operationId h5app.wxapp.community.activity.lists 的重复操作，本清单两条目共享此注解）。page/page_size int（缺省 1"
					+ "/20；<1 钳到 1；非数字 → Spring 类型转换失败真实 400）；activity_status trim 非空 → 精确过滤（private/public/pro"
					+ "tected/success/fail DB 值）；order_by=order_num → 订单数 SQL 排序分页；否则 created_at DESC。**查询仅过滤 c"
					+ "hief_id（无 company_id 条件）**。行 34 键上限：主表 17（start/end_time 非 0 转 yyyy-MM-dd HH:mm:ss 文本）+ "
					+ "items（95 键 merge 行 + spec_items 条件自引用 ref）+ min/max_price/price_range + ziti（22 键）+ 状态/发"
					+ "货文案映射 + total_fee/order_num/user_num 聚合 + last_second/created_at_time/save_time/activity"
					+ "_process（条件键 public）/activity_process_msg/payed_order_num/can_writeoff。只读无副作用。",
			operationId = "h5app.wxapp.community.activity.lists",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 钳到 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "page_size", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；<1 钳到 1）", example = "20", schema = @Schema(type = "integer", defaultValue = "20")),
				@Parameter(name = "activity_status", in = ParameterIn.QUERY,
						description = "活动状态精确过滤（private/public/protected/success/fail；空白忽略）", example = "public", schema = @Schema(type = "string")),
				@Parameter(name = "order_by", in = ParameterIn.QUERY,
						description = "排序（order_num → 订单数排序；其他/缺省 → created_at DESC）", example = "order_num", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 34 键上限，items/ziti 逐层见 schema）。失败：data.status_code=403（只有团长才能操作，ForbiddenException Dingo 嵌入）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityActivityListSuccessEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（33 键：activity_process 条件键本例无；items/ziti 空数组示意，满形态见 schema）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"activity_id\""
					+ ":1,\"company_id\":1,\"distributor_id\":0,\"chief_id\":10,\"activity_name\":\"周末水果团\",\"a"
					+ "ctivity_pics\":null,\"activity_desc\":null,\"activity_intro\":null,\"start_time\":\"2026"
					+ "-01-01 00:00:00\",\"end_time\":\"2026-01-07 00:00:00\",\"activity_status\":\"public\",\""
					+ "delivery_status\":\"PENDING\",\"delivery_time\":null,\"aftersales_setting\":\"ban\",\"cr"
					+ "eated_at\":1767225600,\"updated_at\":null,\"share_image_url\":null,\"items\":[],\"min_pr"
					+ "ice\":0,\"max_price\":0,\"price_range\":\"¥ 0.00\",\"ziti\":[],\"activity_status_msg\":"
					+ "\"跟团中\",\"activity_delivery_status_msg\":\"未发货\",\"total_fee\":0,\"order_num\":0,\"user_"
					+ "num\":0,\"last_second\":0,\"created_at_time\":\"2026-01-01 00:00:00\",\"save_time\":\"1小"
					+ "时前\",\"activity_process_msg\":\"跟团中\",\"payed_order_num\":0,\"can_writeoff\":false}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无活动（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器（JWT 缺失/无效）或方法内 company_id 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping(value = { "/wxapp/community/activity/lists", "/wxapp/community/chief/activity" }, name = "团购活动列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(name = "page_size", required = false, defaultValue = "20") int pageSize,
			@Parameter(hidden = true) @RequestParam(name = "activity_status", required = false) String activityStatus,
			@Parameter(hidden = true) @RequestParam(name = "order_by", required = false) String orderBy) {
		page = Math.max(1, page);
		pageSize = Math.max(1, pageSize);
		long companyId = parseCompanyIdFromRequest(request);
		long chiefId = resolveChiefId(request, companyId);
		Map<String, Object> data =
				communityActivityService.getChiefH5ActivityList(
						companyId, chiefId, activityStatus, orderBy, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "团长活动详情",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id 缺陷 → 401；"
					+ "非团长 → 嵌入 403 只有团长才能操作。path activity_id 严格正整数（否则 422 活动ID无效）；活动不存在/他租户 → 422 无效的活动；**不校验活"
					+ "动归属（他人活动可看，is_activity_author 区分）**。data 39 键上限：主表 17（epoch 原样）+ setting 5 键 putAll（cond"
					+ "ition_type/condition_money/aggrement〔拼写原样〕/explanation/rebate_ratio，Redis 可含动态键）+ chief_"
					+ "info（22 键 DB 原样，regions 字符串；无 → null）+ items（95 键 merge + buy_num + num 模式 min_delivery_"
					+ "num / money 模式 total_fee 条件键）+ ziti 22 键 + 聚合（**can_writeoff 数值形态、order_num/user_num int"
					+ "，与列表不同**）+ last_second/save_time/extra_data（恒楼号/房号 2 项）/orders（最新 20 条 8 键）/buttons（upda"
					+ "te/success/fail 按状态）/状态双文案/show_buy。controller 覆盖：distributor_id=活动 chief 首个绑定店铺（无 → 0）、"
					+ "is_activity_author=chief_id==viewer。只读无副作用。",
			operationId = "h5app.wxapp.community.chief.activity.detail",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.PATH, required = true,
						description = "活动 id（严格正整数；否则 422 活动ID无效）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=详情 39 键上限（逐层见 schema）。失败：data.status_code=422（活动ID无效 / 无效的活动）或 403（只有团长才能操作）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityActivityDetailSuccessEnvelopeDoc.class,
													CommunityActivityDetailBizFailEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（关键字段截选示意；完整 39 键与 items/ziti/orders 键集见 schema）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"activity_status\":\"public\",\"condition_type\":\"num\",\"chief_info\":null,\"items\":[],\"ziti\":[],\"total_fee\":0,\"order_num\":0,\"user_num\":0,\"payed_order_num\":0,\"can_writeoff\":0,\"last_second\":0,\"save_time\":\"1小时前\",\"orders\":[],\"is_activity_author\":true,\"buttons\":[\"update\",\"success\",\"fail\"],\"activity_status_msg\":\"跟团中\",\"activity_delivery_status_msg\":\"未发货\",\"show_buy\":true,\"distributor_id\":10}}"),
									@ExampleObject(
											name = "fail-invalid",
											summary = "活动不存在/他租户（嵌入 422）",
											value = "{\"data\":{\"message\":\"无效的活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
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
	@GetMapping(value = "/wxapp/community/chief/activity/{activity_id}", name = "团长活动详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("activity_id") String activityId) {
		long companyId = parseCompanyIdFromRequest(request);
		long viewerChiefId = resolveChiefId(request, companyId);
		long activityIdLong = parseActivityPathId(activityId);
		Map<String, Object> data = communityActivityService.getH5ActivityDetailMap(companyId, activityIdLong);
		long activityChiefId = longFromMapValue(data.get("chief_id"));
		CommunityChiefDistributor dist =
				communityChiefDistributorMapper.selectOne(
						new LambdaQueryWrapper<CommunityChiefDistributor>()
								.eq(CommunityChiefDistributor::getChiefId, activityChiefId)
								.last("LIMIT 1"));
		data.put(
				"distributor_id",
				dist != null && dist.getDistributorId() != null ? Math.toIntExact(dist.getDistributorId()) : 0);
		data.put("is_activity_author", Boolean.valueOf(activityChiefId == viewerChiefId));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "团长商品列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id 缺陷 → 401；"
					+ "非团长 → 嵌入 403 只有团长才能操作。page/page_size int（缺省 1/20；page<1 → 1；page_size≤0 → 10；>2000 裁剪 20"
					+ "00）。distributor_id 可选：**>0 时覆盖团长首个绑定店铺 id**（无绑定行 → 422 当前团长没有配置店铺）。固定过滤：approve_status=o"
					+ "nsale + audit_status=approved（**controller 硬编码，无其他筛选参数**）。与 admin 社区商品列表共用 CommunityItem"
					+ "sListService.getItemsList：data={total_count,list}，行 90 键（items 84 列 + min_delivery_num +"
					+ " sort 社区排序覆盖 + nospec 布尔 + pics 数组 + store SKU 合计 + item_main_cat_id/item_cat_id/tagList"
					+ "/itemMainCatName/itemCatName），item_id DESC。**行 schema 复用 admin 端 CommunityItemsListSucce"
					+ "ssEnvelope/CommunityItemsListRow（同源已验证）**。只读。",
			operationId = "h5app.wxapp.community.chief.items",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 → 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "page_size", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；≤0 → 10；>2000 裁剪 2000）", example = "20", schema = @Schema(type = "integer", defaultValue = "20")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（>0 时覆盖团长首个绑定店铺）", example = "10", schema = @Schema(type = "integer"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 90 键，同 admin 社区商品列表，schema 复用）。失败：data.status_code=422（当前团长没有配置店铺）或 403（只有团长才能操作）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityItemsListSuccessEnvelopeDoc.class,
													CommunityChiefItemsBizFailEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "无在售商品（list=[]；命中行 90 键见 CommunityItemsListRow）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-no-shop",
											summary = "无绑定店铺（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前团长没有配置店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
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
	@GetMapping(value = "/wxapp/community/chief/items", name = "团长商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDisitrbutorItemList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(name = "page_size", required = false, defaultValue = "20") int pageSize,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) Integer distributorIdParam) {
		long companyId = parseCompanyIdFromRequest(request);
		long chiefId = resolveChiefId(request, companyId);
		CommunityChiefDistributor dist =
				communityChiefDistributorMapper.selectOne(
						new LambdaQueryWrapper<CommunityChiefDistributor>()
								.eq(CommunityChiefDistributor::getChiefId, chiefId)
								.last("LIMIT 1"));
		if (dist == null) {
			throw new ResourceException("当前团长没有配置店铺");
		}
		int distributorId =
				dist.getDistributorId() != null ? Math.toIntExact(dist.getDistributorId()) : 0;
		if (distributorIdParam != null && distributorIdParam > 0) {
			distributorId = distributorIdParam;
		}
		CommunityItemsListQuery query =
				CommunityItemsListQuery.builder()
						.companyId(companyId)
						.operatorType("")
						.distributorId(distributorId)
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
		return ResponseEntity.ok(ApiResult.ok(Map.of("total_count", pr.getTotal(), "list", pr.getList())));
	}

	@Operation(
			summary = "团长创建活动",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / 403 disabled 403001）；compan"
					+ "y_id 缺陷 → 401 Dingo 401001；非团长 → HTTP 200 嵌入 403「只有团长才能操作」。@FlexibleBody(required=false)"
					+ "：JSON CT query 非空白先入 + body putAll；非法 JSON 不报错。**本类 DINGO_422：BadRequest 与 Resource 均嵌入 "
					+ "422**。activity_name 必填 ≤200；start_time/end_time 必填（DateExpressionParser：epoch/@epoch/关键词"
					+ "/日期格式）；items 必填（id 数组/对象数组{item_id}/逗号串，去重 ≤2000，按 **default_item_id** 匹配本租户 items 数量须相等"
					+ "）；ziti 必填（标量 id 或 [{ziti_id,condition_num,remark}]）；activity_pics/desc/intro 可选（空白落库 []/"
					+ "空串）；activity_status 缺省 public。守卫：团长无绑定店铺 → 当前团长没有配置店铺；商品 distributor_id ≠ 团长店铺 → 只能选择一个店"
					+ "铺的商品开团。副作用（事务）：INSERT 活动 + 逐商品快照行（价格/库存/规格描述）+ 逐自提点关联行；失败回滚 → 活动创建失败。成功 data=新活动主表行恒 17 "
					+ "键（start/end_time epoch 原值，无列表文本转换）。",
			operationId = "h5app.wxapp.community.chief.activity.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "activity_name/start_time/end_time/items/ziti 必填",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityCreateActivityBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-activity-body",
															summary = "创建公开活动",
															value = "{\"activity_name\":\"周末水果团\",\"start_time\":1767225600,\"end_time\":1767830400,\"items\""
					+ ":[1,2],\"ziti\":[{\"ziti_id\":1,\"condition_num\":0,\"remark\":\"\"}],\"activity_status"
					+ "\":\"public\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=新活动主表行恒 17 键。失败：data.status_code=422（十种文案，DINGO_422）或 403（只有团长才能操作）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityCreateActivitySuccessEnvelopeDoc.class,
													CommunityCreateActivityBizFailEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（17 键主表行；epoch 原值）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"company_id\":1,\"distrib"
					+ "utor_id\":10,\"chief_id\":10,\"activity_name\":\"周末水果团\",\"activity_pics\":\"[]\",\"acti"
					+ "vity_desc\":\"\",\"activity_intro\":null,\"start_time\":1767225600,\"end_time\":17678304"
					+ "00,\"activity_status\":\"public\",\"delivery_status\":\"PENDING\",\"delivery_time\":null"
					+ ",\"aftersales_setting\":\"ban\",\"created_at\":1767225600,\"updated_at\":1767225600,\"sh"
					+ "are_image_url\":null}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "活动名缺失/超长（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动名称不能为空且长度不能超过200\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-items",
											summary = "商品匹配数不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shop",
											summary = "跨店铺商品（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能选择一个店铺的商品开团\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；事务外异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/community/chief/activity", name = "团长创建活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> createActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		long chiefId = resolveChiefId(request, companyId);
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);

		String activityName = stringVal(merged.get("activity_name"));
		if (!StringUtils.hasText(activityName) || activityName.length() > 200) {
			throw new BadRequestException("活动名称不能为空且长度不能超过200");
		}

		int startTime = parseEpochSecondsRequired(merged.get("start_time"), "开始时间格式错误");
		int endTime = parseEpochSecondsRequired(merged.get("end_time"), "结束时间格式错误");

		List<Long> itemIds = parseItemIds(merged.get("items"));
		if (itemIds.isEmpty()) {
			throw new BadRequestException("请选择商品");
		}

		List<ChiefActivityZitiInput> zitiRows = parseZitiRows(merged.get("ziti"));
		if (zitiRows.isEmpty()) {
			throw new BadRequestException("请选择自提点");
		}

		String activityPics = merged.get("activity_pics") != null ? merged.get("activity_pics").toString() : null;
		String activityDesc = merged.get("activity_desc") != null ? merged.get("activity_desc").toString() : null;
		String activityIntro = merged.get("activity_intro") != null ? merged.get("activity_intro").toString() : null;
		String activityStatusRaw = stringVal(merged.get("activity_status"));
		String activityStatus = StringUtils.hasText(activityStatusRaw) ? activityStatusRaw : "public";

		CommunityChiefDistributor distRow =
				communityChiefDistributorMapper.selectOne(
						new LambdaQueryWrapper<CommunityChiefDistributor>()
								.eq(CommunityChiefDistributor::getChiefId, chiefId)
								.last("LIMIT 1"));
		if (distRow == null || distRow.getDistributorId() == null || distRow.getDistributorId() <= 0L) {
			throw new ResourceException("当前团长没有配置店铺");
		}
		int distributorId = Math.toIntExact(distRow.getDistributorId());

		CreateChiefActivityInput input =
				new CreateChiefActivityInput(
						companyId,
						chiefId,
						distributorId,
						activityName.trim(),
						startTime,
						endTime,
						activityPics,
						activityDesc,
						activityIntro,
						activityStatus,
						itemIds,
						zitiRows);

		Map<String, Object> data = communityActivityService.createChiefActivity(input);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "团长修改活动",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id 缺陷 → 401；"
					+ "非团长 → 嵌入 403 只有团长才能操作；path activity_id 严格正整数 → 否则 422 活动ID无效；活动不存在/他租户 → 422 无效的活动；chief"
					+ "_id 不匹配 → 嵌入 403 只能修改自己的拼团活动（**先于参数校验**）。必填同创建（activity_name ≤200/start_time/end_time/it"
					+ "ems/ziti）；**全量替换**：商品/自提点差集增删（未列出旧行删除；自提点已有行 condition_num/remark 不更新）。activity_intro 键存"
					+ "在才更新（可 null）；activity_status 非空白才更新（**无枚举校验**）；distributor_id 提供须等于现值（否则 422 不能修改活动绑定的店铺"
					+ "；格式错 → 422 店铺ID格式错误）。副作用（事务）：UPDATE 主表（0 行 → 422 未查询到更新数据）+ 商品快照差集刷新 + 自提点差集；失败回滚 → 422 "
					+ "活动更新失败。成功 data=更新后重查主表行恒 17 键。",
			operationId = "h5app.wxapp.community.chief.activity.update",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.PATH, required = true,
						description = "活动 id（严格正整数）", example = "1", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "必填同创建；全量替换语义",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityUpdateActivityBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-activity-body",
															summary = "修改活动（带店铺一致性校验）",
															value = "{\"activity_name\":\"周末水果团\",\"start_time\":1767225600,\"end_time\":1767830400,\"items\""
					+ ":[1,2],\"ziti\":[{\"ziti_id\":1}],\"distributor_id\":10}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=更新后主表行恒 17 键。失败：data.status_code=422（十四种文案）或 403（只有团长才能操作 / 只能修改自己的拼团活动）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityUpdateActivitySuccessEnvelopeDoc.class,
													CommunityUpdateActivityBizFailEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class,
													CommunityActivityOwner403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（17 键重查行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"company_id\":1,\"distrib"
					+ "utor_id\":10,\"chief_id\":10,\"activity_name\":\"周末水果团\",\"activity_pics\":\"[]\",\"acti"
					+ "vity_desc\":\"\",\"activity_intro\":null,\"start_time\":1767225600,\"end_time\":17678304"
					+ "00,\"activity_status\":\"public\",\"delivery_status\":\"PENDING\",\"delivery_time\":null"
					+ ",\"aftersales_setting\":\"ban\",\"created_at\":1767225600,\"updated_at\":1767229200,\"sh"
					+ "are_image_url\":null}}"),
									@ExampleObject(
											name = "fail-dist",
											summary = "店铺不一致（嵌入 422）",
											value = "{\"data\":{\"message\":\"不能修改活动绑定的店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-items",
											summary = "商品匹配数不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-owner",
											summary = "非本人活动（嵌入 403）",
											value = "{\"data\":{\"message\":\"只能修改自己的拼团活动\",\"status_code\":403}}")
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
	@PostMapping(value = "/wxapp/community/chief/activity/{activity_id}", name = "团长修改活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("activity_id") String activityId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		long chiefId = resolveChiefId(request, companyId);
		long actId = parseActivityPathId(activityId);
		communityActivityService.loadActivityForChiefUpdate(companyId, chiefId, actId);

		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);

		String activityName = stringVal(merged.get("activity_name"));
		if (!StringUtils.hasText(activityName) || activityName.length() > 200) {
			throw new BadRequestException("活动名称不能为空且长度不能超过200");
		}

		int startTime = parseEpochSecondsRequired(merged.get("start_time"), "开始时间格式错误");
		int endTime = parseEpochSecondsRequired(merged.get("end_time"), "结束时间格式错误");

		List<Long> itemIds = parseItemIds(merged.get("items"));
		if (itemIds.isEmpty()) {
			throw new BadRequestException("请选择商品");
		}

		List<ChiefActivityZitiInput> zitiRows = parseZitiRows(merged.get("ziti"));
		if (zitiRows.isEmpty()) {
			throw new BadRequestException("请选择自提点");
		}

		String activityPics = merged.get("activity_pics") != null ? merged.get("activity_pics").toString() : null;
		String activityDesc = merged.get("activity_desc") != null ? merged.get("activity_desc").toString() : null;
		boolean activityIntroKeyPresent = merged.containsKey("activity_intro");
		String activityIntro =
				merged.get("activity_intro") != null ? merged.get("activity_intro").toString() : null;
		String activityStatusRaw = stringVal(merged.get("activity_status"));
		String activityStatusOrNull = StringUtils.hasText(activityStatusRaw) ? activityStatusRaw : null;

		Integer distributorIdFromBody = parseOptionalDistributorIdFromMerged(merged);

		UpdateChiefActivityInput input =
				new UpdateChiefActivityInput(
						actId,
						companyId,
						chiefId,
						activityName.trim(),
						startTime,
						endTime,
						activityPics,
						activityDesc,
						activityIntroKeyPresent,
						activityIntro,
						activityStatusOrNull,
						distributorIdFromBody,
						itemIds,
						zitiRows);

		Map<String, Object> data = communityActivityService.updateChiefActivity(input);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "团长修改活动状态",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id 缺陷 → 401；"
					+ "非团长 → 嵌入 403 只有团长才能操作。path activity_id 严格正整数（否则嵌入 422 活动ID无效）。activity_status 必填 5 枚举（pr"
					+ "ivate/public/protected/success/fail；空白或非枚举 → 422 活动状态错误）。守卫：活动不存在/他租户 → 422 无效的活动；chief_"
					+ "id 不匹配 → **嵌入 403 只能修改自己的拼团活动**。success 成团条件：无购买 → 422 没有商品被购买，不能成团；condition_type=money"
					+ " → 总额低于 condition_money → 422 未达最低成团金额，不能成团；缺省 num → 任一商品 buy<min_delivery → 422 未达起送量，不"
					+ "能成团。副作用（事务）：UPDATE activity_status+updated_at；fail/success 组装取消订单批次 → 提交后 dispatch slow "
					+ "队列异步取消。成功 data 恒 2 键 {activity_id,activity_status} 回显。",
			operationId = "h5app.wxapp.community.chief.activity_status",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.PATH, required = true,
						description = "活动 id（严格正整数；否则 422 活动ID无效）", example = "1", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "activity_status 必填 5 枚举",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityActivityStatusBodyDoc.class),
											examples =
													@ExampleObject(
															name = "status-body",
															summary = "确认成团",
															value = "{\"activity_status\":\"success\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={activity_id,activity_status}。失败：data.status_code=422（六种文案）或 403（只有团长才能操作 / 只能修改自己的拼团活动）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityActivityStatusSuccessEnvelopeDoc.class,
													CommunityActivityStatusBizFailEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class,
													CommunityActivityOwner403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "状态更新成功（2 键回显）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"activity_status\":\"success\"}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "状态空白/非枚举（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动状态错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-min-num",
											summary = "未达起送量（嵌入 422）",
											value = "{\"data\":{\"message\":\"未达起送量，不能成团\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-owner",
											summary = "非本人活动（嵌入 403）",
											value = "{\"data\":{\"message\":\"只能修改自己的拼团活动\",\"status_code\":403}}")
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
	@PostMapping(value = "/wxapp/community/chief/activity_status/{activity_id}", name = "团长修改活动状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateActivityStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("activity_id") String activityId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		long chiefId = resolveChiefId(request, companyId);
		long actId = parseActivityPathId(activityId);
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		String activityStatusRaw = stringVal(merged.get("activity_status"));
		if (!StringUtils.hasText(activityStatusRaw)) {
			throw new BadRequestException("活动状态错误");
		}
		Map<String, Object> data =
				communityActivityService.updateChiefActivityStatus(companyId, chiefId, actId, activityStatusRaw, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "团长确认收货",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id 缺陷 → 401；"
					+ "非团长 → 嵌入 403 只有团长才能操作。path activity_id 严格正整数（否则 422 活动ID无效）。无 body。守卫（422）：活动不存在/他租户 → 无"
					+ "效的活动；chief_id 不匹配 → **没有当前活动的操作权限（Resource 422，与修改活动的 Forbidden 403 不同）**；activity_statu"
					+ "s≠success → 未成团的活动不能确认收货；delivery_status≠DONE → 未发货的活动不能确认收货；UPDATE 0 行/重查 null → 未查询到更新"
					+ "数据。副作用：UPDATE delivery_status=SUCCESS + updated_at。成功 data=更新后重查主表行恒 17 键。",
			operationId = "h5app.wxapp.community.chief.confirm_delivery",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.PATH, required = true,
						description = "活动 id（严格正整数）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=更新后主表行恒 17 键（delivery_status=SUCCESS）。失败：data.status_code=422（六种文案）或 403（只有团长才能操作）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityConfirmDeliverySuccessEnvelopeDoc.class,
													CommunityConfirmDeliveryBizFailEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "确认收货成功（17 键；delivery_status=SUCCESS）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"company_id\":1,\"distrib"
					+ "utor_id\":10,\"chief_id\":10,\"activity_name\":\"周末水果团\",\"activity_pics\":\"[]\",\"acti"
					+ "vity_desc\":\"\",\"activity_intro\":null,\"start_time\":1767225600,\"end_time\":17678304"
					+ "00,\"activity_status\":\"success\",\"delivery_status\":\"SUCCESS\",\"delivery_time\":176"
					+ "7830400,\"aftersales_setting\":\"ban\",\"created_at\":1767225600,\"updated_at\":17679168"
					+ "00,\"share_image_url\":null}}"),
									@ExampleObject(
											name = "fail-not-success",
											summary = "未成团（嵌入 422）",
											value = "{\"data\":{\"message\":\"未成团的活动不能确认收货\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-delivered",
											summary = "未发货（嵌入 422）",
											value = "{\"data\":{\"message\":\"未发货的活动不能确认收货\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-owner",
											summary = "非本人活动（**嵌入 422**）",
											value = "{\"data\":{\"message\":\"没有当前活动的操作权限\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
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
	@PostMapping(value = "/wxapp/community/chief/confirm_delivery/{activity_id}", name = "团长确认收货")
	public ResponseEntity<ApiResult<Map<String, Object>>> confirmDeliveryStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("activity_id") String activityId) {
		long companyId = parseCompanyIdFromRequest(request);
		long chiefId = resolveChiefId(request, companyId);
		long actId = parseActivityPathId(activityId);
		Map<String, Object> data = communityActivityService.chiefConfirmDelivery(companyId, chiefId, actId);
		return ResponseEntity.ok(ApiResult.ok(data));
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

	private static int parseEpochSecondsRequired(Object raw, String badMessage) {
		Long sec = DateExpressionParser.parseToEpochSecond(raw, ZoneId.systemDefault());
		if (sec == null) {
			throw new BadRequestException(badMessage);
		}
		if (sec < Integer.MIN_VALUE || sec > Integer.MAX_VALUE) {
			throw new BadRequestException(badMessage);
		}
		return sec.intValue();
	}

	private static List<Long> parseItemIds(Object raw) {
		if (raw == null) {
			return List.of();
		}
		LinkedHashSet<Long> out = new LinkedHashSet<>();
		if (raw instanceof List<?> list) {
			for (Object el : list) {
				if (el instanceof Map<?, ?> m) {
					long id = toLongFlexible(m.get("item_id"));
					if (id > 0) {
						out.add(id);
					}
				} else {
					long id = toLongFlexible(el);
					if (id > 0) {
						out.add(id);
					}
				}
			}
			return new ArrayList<>(out);
		}
		if (raw instanceof String s && StringUtils.hasText(s)) {
			for (String part : s.split(",")) {
				String t = part.trim();
				if (!StringUtils.hasText(t)) {
					continue;
				}
				try {
					long id = Long.parseLong(t);
					if (id > 0) {
						out.add(id);
					}
				} catch (NumberFormatException ignored) {
					/* skip invalid token */
				}
			}
			return new ArrayList<>(out);
		}
		return List.of();
	}

	private static List<ChiefActivityZitiInput> parseZitiRows(Object raw) {
		if (raw == null) {
			return List.of();
		}
		if (raw instanceof Number n) {
			long zid = n.longValue();
			return zid > 0 ? List.of(new ChiefActivityZitiInput(zid, 0, "")) : List.of();
		}
		if (raw instanceof String s && StringUtils.hasText(s.trim())) {
			try {
				long zid = Long.parseLong(s.trim());
				return zid > 0 ? List.of(new ChiefActivityZitiInput(zid, 0, "")) : List.of();
			} catch (NumberFormatException e) {
				return List.of();
			}
		}
		if (raw instanceof List<?> list) {
			List<ChiefActivityZitiInput> out = new ArrayList<>();
			for (Object el : list) {
				if (el instanceof Map<?, ?> m) {
					long zid = toLongFlexible(m.get("ziti_id"));
					if (zid <= 0) {
						continue;
					}
					Integer cond = null;
					Object c = m.get("condition_num");
					if (c instanceof Number num) {
						cond = num.intValue();
					} else if (c != null && StringUtils.hasText(c.toString())) {
						try {
							cond = Integer.parseInt(c.toString().trim());
						} catch (NumberFormatException ignored) {
							cond = 0;
						}
					}
					String remark = m.get("remark") != null ? m.get("remark").toString() : "";
					out.add(new ChiefActivityZitiInput(zid, cond, remark));
				}
			}
			return out;
		}
		return List.of();
	}

	private static long toLongFlexible(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		String s = o.toString().trim();
		if (!StringUtils.hasText(s)) {
			return 0L;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static Integer parseOptionalDistributorIdFromMerged(Map<String, Object> merged) {
		if (!merged.containsKey("distributor_id") || merged.get("distributor_id") == null) {
			return null;
		}
		Object v = merged.get("distributor_id");
		if (v instanceof Number n) {
			return n.intValue();
		}
		String s = v.toString().trim();
		if (!StringUtils.hasText(s)) {
			throw new BadRequestException("店铺ID格式错误");
		}
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException e) {
			throw new BadRequestException("店铺ID格式错误");
		}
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
