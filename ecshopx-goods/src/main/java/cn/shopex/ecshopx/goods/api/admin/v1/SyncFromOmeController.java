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

package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSyncBrandActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSyncBrandSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSyncItemCategoryActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSyncItemCategorySuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSyncItemSpecActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSyncItemSpecSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSyncItemsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSyncItemsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.service.ome.OmeBrandSyncFacade;
import cn.shopex.ecshopx.goods.service.ome.OmeItemCategorySyncFacade;
import cn.shopex.ecshopx.goods.service.ome.OmeItemSpecSyncFacade;
import cn.shopex.ecshopx.goods.service.ome.OmeItemsSyncFacade;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-OME同步", description = "从 OME（ERP）异步同步品牌/分类/规格/商品（goods sync from ome）")
@RestController("goodsAdminV1SyncFromOme")
@RequestMapping("/api/v1/goods/sync")
public class SyncFromOmeController {

	private final OmeBrandSyncFacade omeBrandSyncFacade;
	private final OmeItemCategorySyncFacade omeItemCategorySyncFacade;
	private final OmeItemSpecSyncFacade omeItemSpecSyncFacade;
	private final OmeItemsSyncFacade omeItemsSyncFacade;

	public SyncFromOmeController(
			OmeBrandSyncFacade omeBrandSyncFacade,
			OmeItemCategorySyncFacade omeItemCategorySyncFacade,
			OmeItemSpecSyncFacade omeItemSpecSyncFacade,
			OmeItemsSyncFacade omeItemsSyncFacade) {
		this.omeBrandSyncFacade = omeBrandSyncFacade;
		this.omeItemCategorySyncFacade = omeItemCategorySyncFacade;
		this.omeItemSpecSyncFacade = omeItemSpecSyncFacade;
		this.omeItemsSyncFacade = omeItemsSyncFacade;
	}

	@Operation(
			summary = "同步商品",
			description =
					"鉴权面 admin：类级 @AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）。**无显式入参**（不读取 body/query）。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → UnauthorizedException「未登录」，类级 @DingoResponse(unauthorized=true)"
							+ " → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}，原文案不透出）。"
							+ "@Activated(goods.sync.items) 失败 → GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:500,code}}"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）；"
							+ "本方法不抛 BadRequest/Resource，无包装 422 业务失败形态。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**，仅表示首页同步任务已入队，不代表同步完成。"
							+ "副作用（异步）：OmeItemsSyncFacade.enqueueInitialSync → DispatchFacade.dispatchJob(GET_ITEMS_FROM_OME,"
							+ " {company_id,page=1,end_lastmodify_unix=当前 Unix 秒,goods_bn=\"\"}, ASYNC/REDIS/slow 队列/平台默认重试)；"
							+ "消费端 OmeItemsFromOmePagedSyncRunner：公司未开启 is_openapi_open 时跳过；否则按每页 10 条拉取 OME 商品并"
							+ " persistOmeGoodsPage 持久化，非末页续投下一页。"
							+ "本端点不同步写库；入队失败（Redis 不可用等未处理异常）→ 真实 500；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.sync.items")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={status:true}（首页任务已入队）；"
								+ "@Activated 失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsSyncItemsSuccessEnvelopeDoc.class,
													GoodsSyncItemsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "入队成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.sync.items】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "JWT company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；任务入队失败（Redis 不可用等）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.sync.items")
	@PostMapping(value = "/items", name = "同步商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> syncItems(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = (Map<String, Object>) raw;
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		omeItemsSyncFacade.enqueueInitialSync(companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "同步分类",
			description =
					"鉴权面 admin：类级 @AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）。**无显式入参**（不读取 body/query）。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → UnauthorizedException「未登录」，类级 @DingoResponse(unauthorized=true)"
							+ " → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}，原文案不透出）。"
							+ "@Activated(goods.sync.itemCategory) 失败 → GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:500,code}}"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）；"
							+ "本方法不抛 BadRequest/Resource，无包装 422 业务失败形态。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**，仅表示同步任务已入队，不代表同步完成。"
							+ "副作用（异步）：OmeItemCategorySyncFacade.enqueueSync → DispatchFacade.dispatchJob(GET_ITEMS_CATEGORY_FROM_OME,"
							+ " {company_id,distributor_id=0}, ASYNC/REDIS/slow 队列/平台默认重试)；"
							+ "消费端 OmeItemCategoryFromOmeSyncRunner：公司未开启 is_openapi_open 时跳过；否则调 OME category.getList，"
							+ "rsp=succ 且 count>0 时构建分类树并 saveItemsCategory(companyId,0,roots) 持久化。"
							+ "本端点不同步写库；入队失败（Redis 不可用等未处理异常）→ 真实 500；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.sync.itemCategory")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={status:true}（任务已入队）；"
								+ "@Activated 失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsSyncItemCategorySuccessEnvelopeDoc.class,
													GoodsSyncItemCategoryActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "入队成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.sync.itemCategory】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "JWT company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；任务入队失败（Redis 不可用等）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.sync.itemCategory")
	@PostMapping(value = "/itemCategory", name = "同步分类")
	public ResponseEntity<ApiResult<Map<String, Object>>> syncItemCategory(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = (Map<String, Object>) raw;
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		omeItemCategorySyncFacade.enqueueSync(companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "同步规格",
			description =
					"鉴权面 admin：类级 @AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）。**无显式入参**（不读取 body/query）。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → UnauthorizedException「未登录」，类级 @DingoResponse(unauthorized=true)"
							+ " → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}，原文案不透出）。"
							+ "@Activated(goods.sync.itemSpec) 失败 → GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:500,code}}"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）；"
							+ "本方法不抛 BadRequest/Resource，无包装 422 业务失败形态。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**，仅表示首页同步任务已入队，不代表同步完成。"
							+ "副作用（异步）：OmeItemSpecSyncFacade.enqueueInitialSync → DispatchFacade.dispatchJob(GET_ITEMS_SPEC_FROM_OME,"
							+ " {company_id,page=1,end_lastmodify_unix=当前 Unix 秒}, ASYNC/REDIS/slow 队列/平台默认重试)；"
							+ "消费端 OmeItemSpecFromOmePagedSyncRunner：公司未开启 is_openapi_open 时跳过；否则按每页 10 条调 OME goodsspec.getList"
							+ "（固定 end_lastmodify_unix 窗口），rsp=succ 时持久化非空 lists，末页写规格游标、非末页续投下一页。"
							+ "本端点不同步写库；入队失败（Redis 不可用等未处理异常）→ 真实 500；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.sync.itemSpec")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={status:true}（首页任务已入队）；"
								+ "@Activated 失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsSyncItemSpecSuccessEnvelopeDoc.class,
													GoodsSyncItemSpecActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "入队成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.sync.itemSpec】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "JWT company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；任务入队失败（Redis 不可用等）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.sync.itemSpec")
	@PostMapping(value = "/itemSpec", name = "同步规格")
	public ResponseEntity<ApiResult<Map<String, Object>>> syncItemSpec(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = (Map<String, Object>) raw;
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		omeItemSpecSyncFacade.enqueueInitialSync(companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "同步品牌",
			description =
					"鉴权面 admin：类级 @AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）。**无显式入参**（不读取 body/query）。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → UnauthorizedException「未登录」，类级 @DingoResponse(unauthorized=true)"
							+ " → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}，原文案不透出）。"
							+ "@Activated(goods.sync.brand) 失败 → GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:500,code}}"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）；"
							+ "本方法不抛 BadRequest/Resource，无包装 422 业务失败形态。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**，仅表示首页同步任务已入队，不代表同步完成。"
							+ "副作用（异步）：OmeBrandSyncFacade.enqueueInitialSync → DispatchFacade.dispatchJob(GET_BRAND_FROM_OME,"
							+ " {company_id,page=1,end_lastmodify_unix=当前 Unix 秒}, ASYNC/REDIS/slow 队列/平台默认重试)；"
							+ "消费端 OmeBrandFromOmePagedSyncRunner 分页拉取 OME 品牌并持久化，非末页续投下一页。"
							+ "本端点不同步写库；入队失败（Redis 不可用等未处理异常）→ 真实 500；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.sync.brand")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={status:true}（首页任务已入队）；"
								+ "@Activated 失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsSyncBrandSuccessEnvelopeDoc.class,
													GoodsSyncBrandActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "入队成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.sync.brand】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "JWT company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；任务入队失败（Redis 不可用等）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.sync.brand")
	@PostMapping(value = "/brand", name = "同步品牌")
	public ResponseEntity<ApiResult<Map<String, Object>>> syncBrand(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = (Map<String, Object>) raw;
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		omeBrandSyncFacade.enqueueInitialSync(companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
