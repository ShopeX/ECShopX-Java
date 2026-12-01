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

package cn.shopex.ecshopx.distribution.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.distribution.service.DistributorDefaultSetRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorDefaultSetService;
import cn.shopex.ecshopx.distribution.service.DistributorCreateOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorCreateParamNormalizer;
import cn.shopex.ecshopx.distribution.service.DistributorCreateParamValidator;
import cn.shopex.ecshopx.distribution.service.DistributorCreateRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorItemsCreateRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorItemsDeleteRequestValidator;
import cn.shopex.ecshopx.distribution.service.DistributorItemsDeleteService;
import cn.shopex.ecshopx.distribution.service.DistributorItemsExportOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorItemsExportRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorItemsListOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorItemsListRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorItemsSaveOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorItemsSaveRequestValidator;
import cn.shopex.ecshopx.distribution.service.DistributorItemsUpdateOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorItemsUpdateRequestGate;
import cn.shopex.ecshopx.distribution.service.dto.SaveDistributorItemsResult;
import cn.shopex.ecshopx.distribution.service.DistributorPaymentSubjectRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorPaymentSubjectService;
import cn.shopex.ecshopx.distribution.service.DistributorBatchStatusService;
import cn.shopex.ecshopx.distribution.service.DistributorUpdateOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorUpdateParamNormalizer;
import cn.shopex.ecshopx.distribution.service.DistributorUpdateParamValidator;
import cn.shopex.ecshopx.distribution.service.DistributorUpdateRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributeCountReadService;
import cn.shopex.ecshopx.distribution.service.DistributorEasyListQueryService;
import cn.shopex.ecshopx.distribution.service.DistributorWxaCodeOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorInfoAccessGate;
import cn.shopex.ecshopx.distribution.service.DistributorInfoQueryHandler;
import cn.shopex.ecshopx.distribution.service.DistributorInfoResolveService;
import cn.shopex.ecshopx.distribution.service.DistributorAdminListContext;
import cn.shopex.ecshopx.distribution.service.DistributorAdminListCoreService;
import cn.shopex.ecshopx.distribution.service.DistributorAdminListResult;
import cn.shopex.ecshopx.distribution.service.DistributorListQueryHandler;
import cn.shopex.ecshopx.distribution.service.DistributorMenuPermissionService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.distribution.service.DistributorDeliveryDistanceQueryService;
import cn.shopex.ecshopx.distribution.service.DistributorDeliveryDistanceUpdateService;
import cn.shopex.ecshopx.common.distribution.CompanyMapGeocodePort;
import cn.shopex.ecshopx.distribution.service.DistributorListBackgroundRedisService;
import cn.shopex.ecshopx.distribution.service.OfflineAftersalesDistributorListService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAdminListRowDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAreaByAddressSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDefaultSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDefaultSetBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDefaultSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistanceGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistanceGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistanceSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistanceSetBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistanceSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistributorCountActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistributorCountFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistributorCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistributorListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistributorListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistributorInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistributorInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsUpdateBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAftersalesListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAftersalesListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionWxaCodeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionWxaCodeFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionWxaCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistributorCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistributorCreateBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistributorCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDistributorUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionEasyListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionEasyListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionGetShopActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionGetShopSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsDeleteBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsListRowDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsSaveBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsSaveFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionItemsSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionListBackgroundGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionListBackgroundSaveBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionListBackgroundSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPaymentSubjectSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPaymentSubjectSetBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPaymentSubjectSetFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionPaymentSubjectSetSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Shop-batch distributor creation delegates to the same {@link DistributorCreateOrchestrator} and
 * {@link cn.shopex.ecshopx.common.dispatch.DistributionAddEventDispatchPublisher} after-commit path as
 * admin distributor create ({@code POST /api/v1/distributor}) on this controller.
 *
 * <p>Shop-batch distributor updates likewise converge on {@link DistributorUpdateOrchestrator} and the
 * same after-commit sequence as {@code PUT /api/v1/distributor/{distributor_id}} on this controller:
 * {@link cn.shopex.ecshopx.common.dispatch.DistributionEditEventDispatchPublisher} (including its
 * configured dual publish) followed by {@link cn.shopex.ecshopx.common.dispatch.DistributorUpdateEventDispatchPublisher},
 * matching the former standalone {@code PUT /shops/{distributor_id}} route that invoked the same
 * update stack before routes were unified here.
 */
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-分销店铺", description = "店铺（分销员）增删改查、商品、配送距离等（distribution distributor）")
@RestController("distributionAdminV1DistributorCrud")
@RequestMapping("/api/v1")
public class DistributorController {

	private final DistributorCreateRequestGate distributorCreateRequestGate;
	private final DistributorCreateParamNormalizer distributorCreateParamNormalizer;
	private final DistributorCreateOrchestrator distributorCreateOrchestrator;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;
	private final CompanysActivationService companysActivationService;
	private final DistributorMenuPermissionService distributorMenuPermissionService;
	private final DistributorListQueryHandler distributorListQueryHandler;
	private final DistributorInfoAccessGate distributorInfoAccessGate;
	private final DistributorInfoQueryHandler distributorInfoQueryHandler;
	private final DistributorUpdateRequestGate distributorUpdateRequestGate;
	private final DistributorUpdateParamNormalizer distributorUpdateParamNormalizer;
	private final DistributorUpdateOrchestrator distributorUpdateOrchestrator;
	private final DistributorBatchStatusService distributorBatchStatusService;
	private final DistributorPaymentSubjectRequestGate distributorPaymentSubjectRequestGate;
	private final DistributorPaymentSubjectService distributorPaymentSubjectService;
	private final DistributorInfoResolveService distributorInfoResolveService;
	private final DistributeCountReadService distributeCountReadService;
	private final DistributorWxaCodeOrchestrator distributorWxaCodeOrchestrator;
	private final DistributorEasyListQueryService distributorEasyListQueryService;
	private final DistributorItemsCreateRequestGate distributorItemsCreateRequestGate;
	private final DistributorItemsListRequestGate distributorItemsListRequestGate;
	private final DistributorItemsListOrchestrator distributorItemsListOrchestrator;
	private final DistributorItemsSaveOrchestrator distributorItemsSaveOrchestrator;
	private final DistributorItemsExportRequestGate distributorItemsExportRequestGate;
	private final DistributorItemsExportOrchestrator distributorItemsExportOrchestrator;
	private final DistributorItemsDeleteService distributorItemsDeleteService;
	private final DistributorItemsUpdateRequestGate distributorItemsUpdateRequestGate;
	private final DistributorItemsUpdateOrchestrator distributorItemsUpdateOrchestrator;
	private final DistributorDefaultSetRequestGate distributorDefaultSetRequestGate;
	private final DistributorDefaultSetService distributorDefaultSetService;
	private final DistributorAdminListCoreService distributorAdminListCoreService;
	private final DistributorDeliveryDistanceUpdateService distributorDeliveryDistanceUpdateService;
	private final DistributorDeliveryDistanceQueryService distributorDeliveryDistanceQueryService;
	private final OfflineAftersalesDistributorListService offlineAftersalesDistributorListService;
	private final LangueProperties langueProperties;
	private final CompanyMapGeocodePort companyMapGeocodePort;
	private final DistributorListBackgroundRedisService distributorListBackgroundRedisService;

	public DistributorController(
			DistributorCreateRequestGate distributorCreateRequestGate,
			DistributorCreateParamNormalizer distributorCreateParamNormalizer,
			DistributorCreateOrchestrator distributorCreateOrchestrator,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper,
			CompanysActivationService companysActivationService,
			DistributorMenuPermissionService distributorMenuPermissionService,
			DistributorListQueryHandler distributorListQueryHandler,
			DistributorInfoAccessGate distributorInfoAccessGate,
			DistributorInfoQueryHandler distributorInfoQueryHandler,
			DistributorUpdateRequestGate distributorUpdateRequestGate,
			DistributorUpdateParamNormalizer distributorUpdateParamNormalizer,
			DistributorUpdateOrchestrator distributorUpdateOrchestrator,
			DistributorBatchStatusService distributorBatchStatusService,
			DistributorPaymentSubjectRequestGate distributorPaymentSubjectRequestGate,
			DistributorPaymentSubjectService distributorPaymentSubjectService,
			DistributorInfoResolveService distributorInfoResolveService,
			DistributeCountReadService distributeCountReadService,
			DistributorWxaCodeOrchestrator distributorWxaCodeOrchestrator,
			DistributorEasyListQueryService distributorEasyListQueryService,
			DistributorItemsCreateRequestGate distributorItemsCreateRequestGate,
			DistributorItemsListRequestGate distributorItemsListRequestGate,
			DistributorItemsListOrchestrator distributorItemsListOrchestrator,
			DistributorItemsSaveOrchestrator distributorItemsSaveOrchestrator,
			DistributorItemsExportRequestGate distributorItemsExportRequestGate,
			DistributorItemsExportOrchestrator distributorItemsExportOrchestrator,
			DistributorItemsDeleteService distributorItemsDeleteService,
			DistributorItemsUpdateRequestGate distributorItemsUpdateRequestGate,
			DistributorItemsUpdateOrchestrator distributorItemsUpdateOrchestrator,
			DistributorDefaultSetRequestGate distributorDefaultSetRequestGate,
			DistributorDefaultSetService distributorDefaultSetService,
			DistributorAdminListCoreService distributorAdminListCoreService,
			DistributorDeliveryDistanceUpdateService distributorDeliveryDistanceUpdateService,
			DistributorDeliveryDistanceQueryService distributorDeliveryDistanceQueryService,
			OfflineAftersalesDistributorListService offlineAftersalesDistributorListService,
			LangueProperties langueProperties,
			CompanyMapGeocodePort companyMapGeocodePort,
			DistributorListBackgroundRedisService distributorListBackgroundRedisService) {
		this.distributorCreateRequestGate = distributorCreateRequestGate;
		this.distributorCreateParamNormalizer = distributorCreateParamNormalizer;
		this.distributorCreateOrchestrator = distributorCreateOrchestrator;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
		this.companysActivationService = companysActivationService;
		this.distributorMenuPermissionService = distributorMenuPermissionService;
		this.distributorListQueryHandler = distributorListQueryHandler;
		this.distributorInfoAccessGate = distributorInfoAccessGate;
		this.distributorInfoQueryHandler = distributorInfoQueryHandler;
		this.distributorUpdateRequestGate = distributorUpdateRequestGate;
		this.distributorUpdateParamNormalizer = distributorUpdateParamNormalizer;
		this.distributorUpdateOrchestrator = distributorUpdateOrchestrator;
		this.distributorBatchStatusService = distributorBatchStatusService;
		this.distributorPaymentSubjectRequestGate = distributorPaymentSubjectRequestGate;
		this.distributorPaymentSubjectService = distributorPaymentSubjectService;
		this.distributorInfoResolveService = distributorInfoResolveService;
		this.distributeCountReadService = distributeCountReadService;
		this.distributorWxaCodeOrchestrator = distributorWxaCodeOrchestrator;
		this.distributorEasyListQueryService = distributorEasyListQueryService;
		this.distributorItemsCreateRequestGate = distributorItemsCreateRequestGate;
		this.distributorItemsListRequestGate = distributorItemsListRequestGate;
		this.distributorItemsListOrchestrator = distributorItemsListOrchestrator;
		this.distributorItemsSaveOrchestrator = distributorItemsSaveOrchestrator;
		this.distributorItemsExportRequestGate = distributorItemsExportRequestGate;
		this.distributorItemsExportOrchestrator = distributorItemsExportOrchestrator;
		this.distributorItemsDeleteService = distributorItemsDeleteService;
		this.distributorItemsUpdateRequestGate = distributorItemsUpdateRequestGate;
		this.distributorItemsUpdateOrchestrator = distributorItemsUpdateOrchestrator;
		this.distributorDefaultSetRequestGate = distributorDefaultSetRequestGate;
		this.distributorDefaultSetService = distributorDefaultSetService;
		this.distributorAdminListCoreService = distributorAdminListCoreService;
		this.distributorDeliveryDistanceUpdateService = distributorDeliveryDistanceUpdateService;
		this.distributorDeliveryDistanceQueryService = distributorDeliveryDistanceQueryService;
		this.offlineAftersalesDistributorListService = offlineAftersalesDistributorListService;
		this.langueProperties = langueProperties;
		this.companyMapGeocodePort = companyMapGeocodePort;
		this.distributorListBackgroundRedisService = distributorListBackgroundRedisService;
	}

	@Operation(
			summary = "创建店铺",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "公司未激活/禁用 → 200 嵌入 403；路由权限（distributor.create）失败 → 403/422 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "必填 name/contact/mobile/hour/is_ziti/distribution_type；条件必填 lng/lat/regions_id/regions（非 distributor_self）、"
							+ "shop_code（非 is_dada）、merchant_id（distribution_type=1）、offline_aftersales_address（offline_aftersales_self/other）；"
							+ "校验失败 → 嵌入 422（店铺名称必填/手机号格式不正确/至少选择一种配送方式 等）；body 空 → 嵌入 422 缺少必填字段: offline_aftersales_other；"
							+ "distributorIds 非空 → 嵌入 403 无权限通过该方式创建店铺；名称/编号/手机号重复 → 嵌入 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为新建店铺行（恒 73 键）。"
							+ "副作用：插入 Distributor + 多语言 + 自提点关联 + 退货地址 + afterCommit 发布创建 Job/DistributionAdd 事件；操作日志写库（失败 → 500）。"
							+ "badRequest=DINGO_422（失败均嵌入，无真实 400）。"
							+ "@Activated(distributor.create) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distributor.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DistributionDistributorCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create",
															summary = "创建店铺（核心字段必填）",
															value =
																	"{\"name\":\"旗舰店\",\"contact\":\"张三\",\"mobile\":\"13800000000\","
																			+ "\"hour\":\"09:00-21:00\",\"is_ziti\":true,\"distribution_type\":0,"
																			+ "\"lng\":\"121.47\",\"lat\":\"31.23\",\"regions_id\":[310100],"
																			+ "\"regions\":[\"上海市\"],\"is_delivery\":true,\"shop_code\":\"SH001\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为新建店铺行（73 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（各类必填/格式/重复校验文案 / 缺少必填字段: offline_aftersales_other）/"
								+ " 403（未激活・路由无权限・无权限通过该方式创建店铺）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionDistributorCreateSuccessEnvelopeDoc.class,
													DistributionDistributorCreateActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 店铺行，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":1,\"shop_id\":0,"
															+ "\"company_id\":1,\"name\":\"旗舰店\",\"mobile\":\"13800000000\","
															+ "\"is_ziti\":true,\"is_delivery\":true,\"shop_code\":\"SH001\"}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "店铺名称必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "店铺名称已存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺名称已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "distributorIds 非空（嵌入 403）",
											value = "{\"data\":{\"message\":\"无权限通过该方式创建店铺\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/merchant_id 非数值（NumberFormatException）/操作日志写库失败/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.create")
	@PostMapping(value = "/distributor", name = "创建店铺")
	public ResponseEntity<ApiResult<Map<String, Object>>> createDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		if (body != null && body.isEmpty()) {
			throw new BadRequestException("缺少必填字段: offline_aftersales_other");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		Object mid = ud.get("merchant_id");
		if (mid != null) {
			merged.put("merchant_id", mid instanceof Number n ? n.longValue() : Long.parseLong(mid.toString()));
		}
		distributorCreateRequestGate.validateBeforeCreate(request, merged);
		distributorCreateParamNormalizer.normalize(merged, user);
		DistributorCreateParamValidator.validate(merged);
		String requestLang = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> row = distributorCreateOrchestrator.create(merged, user, requestLang);

		long companyId = toLong(ud.get("company_id"));
		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distributor");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "创建店铺");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(row));
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static List<Long> parseDistributorIdList(Object raw) {
		if (raw == null) {
			return List.of();
		}
		List<Long> out = new ArrayList<>();
		if (raw instanceof Collection<?> col) {
			for (Object o : col) {
				if (o == null) {
					continue;
				}
				try {
					long id = o instanceof Number n ? n.longValue() : Long.parseLong(String.valueOf(o).trim());
					if (id > 0L) {
						out.add(id);
					}
				} catch (NumberFormatException ignored) {
					// skip invalid element
				}
			}
			return out;
		}
		if (raw instanceof Object[] arr) {
			return parseDistributorIdList(List.of(arr));
		}
		String s = String.valueOf(raw).trim();
		if (!StringUtils.hasText(s)) {
			return List.of();
		}
		if (s.startsWith("[") && s.endsWith("]")) {
			s = s.substring(1, s.length() - 1);
		}
		for (String part : s.split(",")) {
			String t = part.trim();
			if (!StringUtils.hasText(t)) {
				continue;
			}
			try {
				long id = Long.parseLong(t);
				if (id > 0L) {
					out.add(id);
				}
			} catch (NumberFormatException ignored) {
				// skip
			}
		}
		return out;
	}

	private record DeliveryDistanceWriteParsed(int forDb, Object echoInData) {}

	private static DeliveryDistanceWriteParsed parseDeliveryDistanceForWrite(Object distRaw) {
		if (distRaw == null) {
			return new DeliveryDistanceWriteParsed(0, 0);
		}
		BigDecimal bd;
		try {
			if (distRaw instanceof Number n) {
				if (n instanceof Double d) {
					if (!Double.isFinite(d)) {
						throw new BadRequestException("distance 参数无效");
					}
					bd = BigDecimal.valueOf(d);
				} else if (n instanceof Float f) {
					if (!Float.isFinite(f)) {
						throw new BadRequestException("distance 参数无效");
					}
					bd = new BigDecimal(n.toString());
				} else {
					bd = new BigDecimal(n.toString());
				}
			} else {
				String s = distRaw.toString().trim();
				if (s.isEmpty()) {
					throw new BadRequestException("distance 参数无效");
				}
				bd = new BigDecimal(s);
			}
		} catch (NumberFormatException | ArithmeticException e) {
			throw new BadRequestException("distance 参数无效");
		}
		BigDecimal maxBd = BigDecimal.valueOf(Integer.MAX_VALUE);
		BigDecimal minBd = BigDecimal.valueOf(Integer.MIN_VALUE);
		if (bd.compareTo(maxBd) > 0 || bd.compareTo(minBd) < 0) {
			throw new BadRequestException("distance 参数无效");
		}
		int forDb = bd.intValue();
		BigDecimal norm = bd.stripTrailingZeros();
		Object echo = norm.scale() > 0 ? norm.toPlainString() : norm.intValueExact();
		return new DeliveryDistanceWriteParsed(forDb, echo);
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	@Operation(
			summary = "获取店铺列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → DualJwtSupport.claims 空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "**GET 双通道**：@FlexibleBody Map 与 query 等价合并（OAS3 不输出 GET requestBody，过滤键以等价 query 参数表达）。"
							+ "公司不存在/禁用 → ForbiddenException → 200 嵌入 403（Dingo）；路由权限（distributor.list）失败 → 200 嵌入 403/422（Dingo）。"
							+ "过滤：page（默认 1）/pageSize（默认 1000）、name/shop_code/province/city/area/merchant_name 模糊、mobile 精确、"
							+ "distribution_type/payment_subject/open_divided/distributor_category_id/is_app 数值、is_valid（cloud_all 特殊）、"
							+ "distributor_id/distributorIds/tag_id/item_tag_id ID 列表、show_distributor_self/unbound/is_all 真值、show_items（≠0 追加 itemList）、x-datapass-block（真值脱敏 mobile/contact）。"
							+ "merchant/distributor 操作员按 JWT 限定范围；distributor 无关联店铺 → 空列表。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 5 键 list（门店行=基础 89 键 + 附加 is_openAccount/link/discountCardList[/itemList]）/total_count/tagList（13 键）/distributor_self（Long 标量）/datapass_block（1/0）。"
							+ "只读查询。@Activated(distributor.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.distributor.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
						description = "页码（默认 1）", schema = @Schema(type = "integer", format = "int32", defaultValue = "1"), example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
						description = "每页条数（默认 1000）", schema = @Schema(type = "integer", format = "int32", defaultValue = "1000"), example = "20"),
				@Parameter(name = "name", in = ParameterIn.QUERY, required = false,
						description = "店铺名模糊过滤", schema = @Schema(type = "string"), example = "示例"),
				@Parameter(name = "shop_code", in = ParameterIn.QUERY, required = false,
						description = "店铺编码模糊过滤", schema = @Schema(type = "string"), example = "SHOP"),
				@Parameter(name = "province", in = ParameterIn.QUERY, required = false,
						description = "省模糊过滤", schema = @Schema(type = "string"), example = "广东"),
				@Parameter(name = "city", in = ParameterIn.QUERY, required = false,
						description = "市模糊过滤", schema = @Schema(type = "string"), example = "深圳"),
				@Parameter(name = "area", in = ParameterIn.QUERY, required = false,
						description = "区模糊过滤（去除「区」字）", schema = @Schema(type = "string"), example = "南山"),
				@Parameter(name = "mobile", in = ParameterIn.QUERY, required = false,
						description = "手机号精确过滤", schema = @Schema(type = "string"), example = "13800000000"),
				@Parameter(name = "merchant_name", in = ParameterIn.QUERY, required = false,
						description = "商户名模糊过滤", schema = @Schema(type = "string"), example = "商户"),
				@Parameter(name = "distribution_type", in = ParameterIn.QUERY, required = false,
						description = "分销类型过滤（merchant/distributor 操作员忽略）", schema = @Schema(type = "integer", format = "int32"), example = "1"),
				@Parameter(name = "payment_subject", in = ParameterIn.QUERY, required = false,
						description = "支付主体过滤", schema = @Schema(type = "integer", format = "int32"), example = "1"),
				@Parameter(name = "open_divided", in = ParameterIn.QUERY, required = false,
						description = "是否开启分账过滤", schema = @Schema(type = "integer", format = "int32"), example = "1"),
				@Parameter(name = "distributor_category_id", in = ParameterIn.QUERY, required = false,
						description = "店铺分类 ID 过滤", schema = @Schema(type = "integer", format = "int64"), example = "1"),
				@Parameter(name = "is_valid", in = ParameterIn.QUERY, required = false,
						description = "有效状态过滤（cloud_all 特殊集合）", schema = @Schema(type = "string"), example = "true"),
				@Parameter(name = "is_app", in = ParameterIn.QUERY, required = false,
						description = "是否小程序场景（默认 0）", schema = @Schema(type = "integer", format = "int32", defaultValue = "0"), example = "0"),
				@Parameter(name = "show_distributor_self", in = ParameterIn.QUERY, required = false,
						description = "真值（1/true）时不过滤虚拟总店", schema = @Schema(type = "string"), example = "1"),
				@Parameter(name = "unbound", in = ParameterIn.QUERY, required = false,
						description = "真值时仅未绑定店铺", schema = @Schema(type = "string"), example = "1"),
				@Parameter(name = "is_all", in = ParameterIn.QUERY, required = false,
						description = "真值时忽略 distributor_id 范围", schema = @Schema(type = "string"), example = "1"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID 列表过滤（数组/单值/JSON 数组字符串）", array = @ArraySchema(schema = @Schema(type = "integer", format = "int64"))),
				@Parameter(name = "distributorIds", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID 列表过滤（distributor_id 缺省时生效）", array = @ArraySchema(schema = @Schema(type = "integer", format = "int64"))),
				@Parameter(name = "tag_id", in = ParameterIn.QUERY, required = false,
						description = "店铺标签 ID 列表过滤（命中空 → 空列表）", array = @ArraySchema(schema = @Schema(type = "integer", format = "int64"))),
				@Parameter(name = "show_items", in = ParameterIn.QUERY, required = false,
						description = "非 0 时每店追加 itemList（最多 10 条）", schema = @Schema(type = "integer", format = "int32", defaultValue = "0"), example = "1"),
				@Parameter(name = "item_tag_id", in = ParameterIn.QUERY, required = false,
						description = "商品标签 ID 列表（show_items≠0 时过滤展示商品）", array = @ArraySchema(schema = @Schema(type = "integer", format = "int64"))),
				@Parameter(name = "x-datapass-block", in = ParameterIn.QUERY, required = false,
						description = "数据通行证拦截标记（真值 → datapass_block=1 并脱敏 mobile/contact）", schema = @Schema(type = "string"), example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 5 键 list/total_count/tagList/distributor_self/datapass_block。"
								+ "公司未激活/路由/越权失败：Dingo data.status_code=403/422。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionDistributorListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionDistributorListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data 5 键；行=基础门店行+附加键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"distributor_id\":1,\"name\":\"示例店铺\","
															+ "\"is_openAccount\":true,\"link\":\"pages/index?dtid=1\",\"discountCardList\":[]}],"
															+ "\"total_count\":1,\"tagList\":[],\"distributor_self\":0,\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/禁用（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT claims 空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT claims 空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "distributor.list")
	@GetMapping(value = "/distributors", name = "获取店铺列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = DualJwtSupport.claims(request);
		if (claims == null || claims.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>(claims);
		long companyId = DualJwtSupport.requireCompanyId(request);
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		// POS 无 operator_type：assertRouteAllowed 在非超管校验模式下对空类型直接放行
		distributorMenuPermissionService.assertRouteAllowed(user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_LIST);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = distributorListQueryHandler.handle(request, user, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static final String SELECT_STORE_MSG = "请选择店铺";

	/** {@link #delDistributorItems} 校验失败时的错误消息。 */
	private static final String DEL_ITEMS_SELECT_STORE_MSG = "请选择需要删除的店铺";

	private static final String DEL_ITEMS_SELECT_GOODS_MSG = "请选择需要删除的商品";

	/** {@link #updateDistributorItem} 场景 8 校验失败时的错误消息。 */
	private static final String UPDATE_DIST_ITEM_SELECT_GOODS_MSG = "请先选择商品";

	/** {@link #updateDistributorItem} 场景 9：商品缺少 goods_id 时与 orchestrator 抛出的 {@link ResourceException} 消息一致。 */
	private static final String UPDATE_DIST_ITEM_UNDEFINED_GOODS_ID_MSG = "缺少必填字段: goods_id";

	private static final String SPECIFY_DISTRIBUTOR_COUNT_MSG = "请指定需要获取的经销商";

	/** 小程序码参数错误提示。 */
	private static final String MINIPROGRAM_CODE_PARAMS_MSG = "获取小程序码参数出错，请检查.";

	/** 兼容风格 wxacode 错误：HTTP 200 + {@code data.message} / {@code data.status_code} / 可选 {@code data.errors}。 */
	private static ResponseEntity<ApiResult<Map<String, Object>>> wxaCodeDingoStyle(String message, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static ResponseEntity<ApiResult<Map<String, Object>>> wxaCodeDingoStyle(
			String message, int statusCode, Map<String, Object> errors) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		data.put("errors", errors);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/** 兼容风格：HTTP 200 + {@code data.message} + {@code data.status_code}（如 count 路径 id=0）。 */
	private static ResponseEntity<ApiResult<Object>> distributorCountDingoStyle(String message, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取指定店铺信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "**GET 双通道**：@FlexibleBody Map 与 query 等价合并（OAS3 不输出 GET requestBody，distributor_id 以等价 query 表达）。"
							+ "distributor_id（缺省/空白/非数字 → 归一 0；>0 取指定店铺，否则取默认/总店）；X-Datapass-Block 头真值 → datapass_block=1 脱敏 mobile/contact 及会员敏感字段。"
							+ "公司不存在/禁用 → ForbiddenException → 200 嵌入 403；路由权限（distributor.info）/访问越权失败 → 200 嵌入 403/422（Dingo）。"
							+ "店铺无法解析 → ResourceException「请选择店铺」→ 控制器捕获写出 plain Dingo {data:{message:请选择店铺,status_code:422}}。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即店铺详情行（基础门店行 89 键 + 附加键 allOf：business_list/is_local_delivery/is_openAccount/adapayMemberInfo/qqmapimg/dealer/is_rel_dealer/datapass_block/merchant_name/offline_aftersales_address/platform_setting/is_refund_freight）。"
							+ "只读查询。@Activated(distributor.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.distributor.info",
			parameters = {
				@Parameter(
						name = "distributor_id",
						in = ParameterIn.QUERY,
						required = false,
						description = "店铺 ID（与 body 等价；缺省/空白/非数字归一 0 → 取默认/总店；>0 取指定店铺）",
						schema = @Schema(type = "integer", format = "int64"),
						example = "1"),
				@Parameter(
						name = "X-Datapass-Block",
						in = ParameterIn.HEADER,
						required = false,
						description = "数据通行证拦截标记（真值 → datapass_block=1 并脱敏；亦接受 @DataPass query x-datapass-block）",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即店铺详情行（基础门店行 89 键 + 附加键 allOf）。"
								+ "店铺无法解析：plain Dingo data.status_code=422（请选择店铺）。公司未激活/路由/越权：data.status_code=403/422。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionDistributorInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionDistributorInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（data 即店铺行 + 附加键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":1,\"name\":\"示例店铺\","
															+ "\"is_local_delivery\":false,\"is_openAccount\":true,\"datapass_block\":0,\"merchant_name\":\"\","
															+ "\"offline_aftersales_address\":[],\"platform_setting\":{\"order_finish_time\":7,\"order_cancel_time\":15},"
															+ "\"adapayMemberInfo\":{\"basicInfo\":{}}}}"),
									@ExampleObject(
											name = "fail-select-store",
											summary = "店铺无法解析（plain Dingo 嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "distributor.info")
	@GetMapping(value = "/distributors/info", name = "获取指定店铺信息")
	public ResponseEntity<?> getDistributorInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_INFO);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		normalizeDistributorIdDefault(merged);
		distributorInfoAccessGate.apply(request, user, merged);
		try {
			Map<String, Object> data = distributorInfoQueryHandler.handle(request, user, merged);
			return ResponseEntity.ok(ApiResult.ok(data));
		} catch (ResourceException ex) {
			if (!SELECT_STORE_MSG.equals(ex.getMessage())) {
				throw ex;
			}
			Map<String, Object> inner = new LinkedHashMap<>();
			inner.put("message", SELECT_STORE_MSG);
			inner.put("status_code", 422);
			Map<String, Object> bodyOnlyData = new LinkedHashMap<>();
			bodyOnlyData.put("data", inner);
			return ResponseEntity.ok(bodyOnlyData);
		}
	}

	private static void normalizeDistributorIdDefault(Map<String, Object> merged) {
		Object v = merged.get("distributor_id");
		if (v == null || (v instanceof String s && !StringUtils.hasText(s))) {
			merged.put("distributor_id", 0L);
			return;
		}
		if (v instanceof Number n) {
			merged.put("distributor_id", n.longValue());
			return;
		}
		String s = v.toString().trim();
		if (s.isEmpty()) {
			merged.put("distributor_id", 0L);
			return;
		}
		try {
			merged.put("distributor_id", Long.parseLong(s));
		} catch (NumberFormatException e) {
			merged.put("distributor_id", 0L);
		}
	}

	@Operation(
			summary = "根据地址获取地区信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → 200 嵌入 403；company_id 非数值 → 500。"
							+ "address query（@RequestParam required=false 但**业务必填**）：null/空串/「0」→ BadRequestException「详细地址必填」→ badRequest=DINGO_422 → 200 嵌入 422。"
							+ "企业地图配置缺失/类型无效 → ResourceException「地图配置无效，无法完成地理编码」→ 200 嵌入 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为**第三方原始透传**（按企业默认地图配置）："
							+ "腾讯整段 JSON 对象 {status,message,result{location{lat,lng}}}（空 body/非零 status → {status:0,message:\"\",result:[]}）；"
							+ "高德 geocodes 数组（元素 location=\"lng,lat\" 等）；地址 trim 空白/解析失败/异常 → []（空数组）。"
							+ "副作用：调用第三方地图地理编码 HTTP（高德/腾讯）；本地只读无写库（ShopLogInterceptor 跳过 GET）。本方法无 @Activated。",
			operationId = "distribution.area.by_address")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为第三方地理编码原始结果（腾讯对象 / 高德 geocodes 数组 / []）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（详细地址必填 / 地图配置无效，无法完成地理编码）/ 403（未激活或者被禁止登入）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionAreaByAddressSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-tencent",
											summary = "腾讯地图（data 为整段对象）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":0,\"message\":\"query ok\","
															+ "\"result\":{\"location\":{\"lat\":31.23,\"lng\":121.47}}}}"),
									@ExampleObject(
											name = "success-amap",
											summary = "高德地图（data 为 geocodes 数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"formatted_address\":\"上海市浦东新区\","
															+ "\"country\":\"中国\",\"province\":\"上海市\",\"city\":\"上海市\","
															+ "\"district\":\"浦东新区\",\"adcode\":\"310115\",\"location\":\"121.47,31.23\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "地址空白/解析失败（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-address",
											summary = "address 缺失/空/0（嵌入 422）",
											value = "{\"data\":{\"message\":\"详细地址必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-mapconfig",
											summary = "地图配置无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"地图配置无效，无法完成地理编码\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/禁用（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/禁用走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/腾讯地理编码 HTTP 异常再抛也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/distributor/getAreaByAddress", name = "根据地址获取地区信息")
	public ResponseEntity<ApiResult<Object>> getAreaByAddress(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "address",
							required = true,
							description = "详细地址（业务必填；null/空串/「0」→ 200 嵌入 422「详细地址必填」；trim 后空白 → data=[]）",
							example = "上海市浦东新区世纪大道100号",
							schema = @Schema(type = "string"))
					@RequestParam(value = "address", required = false) String address) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		if (address == null || address.isEmpty() || "0".equals(address)) {
			throw new BadRequestException("详细地址必填");
		}
		Object data = companyMapGeocodePort.getLatAndLngByPositionRaw(companyId, address);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新店铺",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "公司未激活/禁用 → 200 嵌入 403；路由权限（distributor.edit）失败 → 403/422 嵌入。"
							+ "路径 distributor_id（正则 \\d+；Long.parseLong 失败 → 嵌入 422 店铺ID无效）。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body；review_result query 回退。"
							+ "请求字段同创建（必填 name/contact/mobile/hour/is_ziti/distribution_type；条件必填 lng/lat/regions_id/regions/shop_code/merchant_id/offline_aftersales_address）；"
							+ "校验失败 → 嵌入 422；datapass 拦截列回填。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为更新后店铺行（恒 73 键，同创建）。"
							+ "副作用：更新 Distributor + 多语言 + 退货地址 + afterCommit 事件；操作日志写库（失败 → 500）。badRequest=DINGO_422（无真实 400）。"
							+ "@Activated(distributor.edit) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distributor.edit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DistributionDistributorCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update",
															summary = "更新店铺（字段同创建，核心字段必填）",
															value =
																	"{\"name\":\"旗舰店\",\"contact\":\"张三\",\"mobile\":\"13800000000\","
																			+ "\"hour\":\"09:00-21:00\",\"is_ziti\":true,\"distribution_type\":0,"
																			+ "\"lng\":\"121.47\",\"lat\":\"31.23\",\"regions_id\":[310100],"
																			+ "\"regions\":[\"上海市\"],\"is_delivery\":true,\"shop_code\":\"SH001\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后店铺行（73 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（店铺ID无效 / 各类必填/格式校验文案）/"
								+ " 403（未激活・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionDistributorCreateSuccessEnvelopeDoc.class,
													DistributionDistributorUpdateActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 店铺行，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":1,\"shop_id\":0,"
															+ "\"company_id\":1,\"name\":\"旗舰店\",\"mobile\":\"13800000000\","
															+ "\"is_ziti\":true,\"is_delivery\":true,\"shop_code\":\"SH001\"}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "店铺ID无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺ID无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "店铺名称必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.edit】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/merchant_id 非数值（NumberFormatException）/操作日志写库失败/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.edit")
	@PutMapping(value = "/distributor/{distributor_id:\\d+}", name = "更新店铺")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "店铺 id（路径正则 \\d+；Long.parseLong 失败 → 嵌入 422 店铺ID无效）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("distributor_id") String distributorIdRaw,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		final long pathDistributorId;
		try {
			pathDistributorId = Long.parseLong(distributorIdRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("店铺ID无效");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		String reviewResult = request.getParameter("review_result");
		if (StringUtils.hasText(reviewResult) && !merged.containsKey("review_result")) {
			merged.put("review_result", reviewResult);
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorUpdateRequestGate.validateBeforeUpdate(request, merged, pathDistributorId);
		distributorUpdateParamNormalizer.normalize(merged, user, pathDistributorId);
		Set<String> datapassBlockCols = DistributorUpdateParamValidator.datapassBlockColsForShopCodeBranch(merged);
		DistributorUpdateParamValidator.validate(merged, pathDistributorId, datapassBlockCols);
		String requestLang = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> row = distributorUpdateOrchestrator.update(merged, user, pathDistributorId, requestLang, datapassBlockCols);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distributor/" + pathDistributorId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "更新店铺");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Activated(routeAlias = "distributor.edit")
	@PutMapping(value = "/distributors/batch-status", name = "批量更改店铺状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> batchUpdateDistributorStatus(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		List<Long> ids = parseDistributorIdList(merged.get("distributor_ids"));
		Object isValidObj = merged.get("is_valid");
		String isValid = isValidObj == null ? "" : String.valueOf(isValidObj).trim();
		String requestLang = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> result =
				distributorBatchStatusService.batch(companyId, user, ids, isValid, requestLang);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distributors/batch-status");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "批量更改店铺状态");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "设置店铺收款主体",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "公司未激活/禁用 → 200 嵌入 403；路由权限（distributor.payment.subject.set）失败 → 403/422 嵌入。"
							+ "路径 distributor_id（正则 \\d+；非法 → 嵌入 422 店铺ID无效）。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "payment_subject：0（平台）/1（店铺）；缺失/null/空串 → **ApiResult 包装** data.status_code=500（SQLSTATE 整型列错误文案）；"
							+ "非法 → ApiResult 包装 data.status_code=422（payment_subject参数错误，只能为0（平台）或1（店铺））；服务 ResourceException → 包装 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：更新店铺 payment_subject；操作日志写库（失败 → 500）。无真实 400。"
							+ "@Activated(distributor.payment.subject.set) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distributor.payment.subject.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DistributionPaymentSubjectSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set",
															summary = "设置收款主体（payment_subject 0/1）",
															value = "{\"payment_subject\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也为 ApiResult 包装：data.status_code=422（payment_subject参数错误 / 服务文案）/"
								+ " 500（SQLSTATE 整型列错误）；嵌入 403（未激活・路由无权限）；500 + code（@Activated 失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionPaymentSubjectSetSuccessEnvelopeDoc.class,
													DistributionPaymentSubjectSetFailEnvelopeDoc.class,
													DistributionPaymentSubjectSetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-invalid",
											summary = "payment_subject 非法（ApiResult 包装 422）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"payment_subject参数错误，只能为0（平台）或1（店铺）\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-sqlbug",
											summary = "payment_subject 缺失（ApiResult 包装 500）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"SQLSTATE[HY000]: General error: 1366 Incorrect integer value: '' for column 'payment_subject' at row 1\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.payment.subject.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/merchant_id 非数值（NumberFormatException）/操作日志写库失败/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.payment.subject.set")
	@PutMapping(value = "/distributor/{distributor_id:\\d+}/payment-subject", name = "设置店铺收款主体")
	public ResponseEntity<ApiResult<Map<String, Object>>> setPaymentSubject(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "店铺 id（路径正则 \\d+；Long.parseLong 失败 → 嵌入 422 店铺ID无效）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("distributor_id") String distributorIdRaw,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		final long pathDistributorId;
		try {
			pathDistributorId = Long.parseLong(distributorIdRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("店铺ID无效");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		Object mid = ud.get("merchant_id");
		if (mid != null) {
			merged.put("merchant_id", mid instanceof Number n ? n.longValue() : Long.parseLong(mid.toString()));
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorPaymentSubjectRequestGate.validate(request, merged, pathDistributorId);
		PaymentSubjectParse paymentParse = parsePaymentSubject(merged);
		if (paymentParse instanceof PaymentSubjectParse.SqlBug) {
			return paymentSubjectDingoStyle(
					"SQLSTATE[HY000]: General error: 1366 Incorrect integer value: '' for column 'payment_subject' at row 1",
					500);
		}
		if (paymentParse instanceof PaymentSubjectParse.Invalid) {
			return paymentSubjectDingoStyle("payment_subject参数错误，只能为0（平台）或1（店铺）", 422);
		}
		int paymentSubject = ((PaymentSubjectParse.Valid) paymentParse).value();
		try {
			distributorPaymentSubjectService.setPaymentSubject(companyId, pathDistributorId, paymentSubject);
		} catch (ResourceException ex) {
			return paymentSubjectDingoStyle(ex.getMessage(), 422);
		}

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distributor/" + pathDistributorId + "/payment-subject");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "设置店铺收款主体");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static ResponseEntity<ApiResult<Map<String, Object>>> paymentSubjectDingoStyle(String message, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/** 解析 {@code payment_subject} 的三种结果：合法取值、参数错误、将触发整型列写入异常的情形。 */
	private sealed interface PaymentSubjectParse permits PaymentSubjectParse.Valid, PaymentSubjectParse.Invalid, PaymentSubjectParse.SqlBug {
		record Valid(int value) implements PaymentSubjectParse {}
		record Invalid() implements PaymentSubjectParse {}
		record SqlBug() implements PaymentSubjectParse {}
	}

	/**
	 * 从 {@code merged} 读取 {@code payment_subject}，解析为收款主体：0 表示平台，1 表示店铺。
	 * <ul>
	 * <li>缺少键、值为 {@code null}、或字符串在 trim 前 {@link String#isEmpty()}：返回 {@link PaymentSubjectParse.SqlBug}（由调用方按数据库整型列错误响应）。</li>
	 * <li>{@link String}：trim 后若为空串则 {@link PaymentSubjectParse.Invalid}；字面 {@code "0"}/{@code "1"}，或经 {@link Double#parseDouble(String)} 解析后与 {@code 0.0}/{@code 1.0} 相等则为 {@link PaymentSubjectParse.Valid}；否则 {@link PaymentSubjectParse.Invalid}。</li>
	 * <li>{@link Boolean}：{@code false}→0，{@code true}→1。</li>
	 * <li>{@link Number}：{@link Number#doubleValue()} 为 {@code 0.0} 或 {@code 1.0} 则为合法，否则 {@link PaymentSubjectParse.Invalid}。</li>
	 * <li>其余类型：{@link PaymentSubjectParse.Invalid}。</li>
	 * </ul>
	 */
	private static PaymentSubjectParse parsePaymentSubject(Map<String, Object> merged) {
		if (!merged.containsKey("payment_subject")) {
			return new PaymentSubjectParse.SqlBug();
		}
		Object raw = merged.get("payment_subject");
		if (raw == null) {
			return new PaymentSubjectParse.SqlBug();
		}
		if (raw instanceof String s) {
			if (s.isEmpty()) {
				return new PaymentSubjectParse.SqlBug();
			}
			String t = s.trim();
			if (t.isEmpty()) {
				return new PaymentSubjectParse.Invalid();
			}
			if ("0".equals(t)) {
				return new PaymentSubjectParse.Valid(0);
			}
			if ("1".equals(t)) {
				return new PaymentSubjectParse.Valid(1);
			}
			try {
				double d = Double.parseDouble(t);
				if (d == 0.0) {
					return new PaymentSubjectParse.Valid(0);
				}
				if (d == 1.0) {
					return new PaymentSubjectParse.Valid(1);
				}
			} catch (NumberFormatException ignored) {
				// fall through
			}
			return new PaymentSubjectParse.Invalid();
		}
		if (raw instanceof Boolean b) {
			return new PaymentSubjectParse.Valid(b ? 1 : 0);
		}
		if (raw instanceof Number n) {
			double d = n.doubleValue();
			if (d == 0.0) {
				return new PaymentSubjectParse.Valid(0);
			}
			if (d == 1.0) {
				return new PaymentSubjectParse.Valid(1);
			}
			return new PaymentSubjectParse.Invalid();
		}
		return new PaymentSubjectParse.Invalid();
	}

	@Operation(
			summary = "获取店铺统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "路径 distributorId（String，路由正则 \\d+）：null/空白/「0」/解析后 ≤0 → **ApiResult 包装** HTTP 200"
							+ " {code:200,msg:success,data:{message:请指定需要获取的经销商,status_code:422}}；溢出 Long（NumberFormatException）→ data=[]。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → ForbiddenException → 200 嵌入 403（Dingo）；company_id 非数值 → 500。"
							+ "路由权限（distributor.count）/访问越权（distributorInfoAccessGate）失败 → 200 嵌入 403/422（Dingo）；resolveStoreDetail 命中空 → data=[]。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 两形态：5 键指标"
							+ "（itemTotalPrice/rebateTotal/noCloseRebate/cashWithdrawalRebate/freezeCashWithdrawalRebate，均 Long 缺省 0）或 []（空数组）。"
							+ "只读：读 Redis hash promoterPopularizeCount:{id/20} 字段 {metric}-{id}（ShopLogInterceptor 跳过 GET）。"
							+ "@Activated(front.wxapp.distributor.count) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.distributor.count")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 5 键指标（命中）或 []（id 溢出 Long/店铺不存在）。"
								+ "id 校验失败：ApiResult 包装 data.status_code=422（请指定需要获取的经销商）。"
								+ "激活/路由/越权失败：Dingo data.status_code=403/422。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionDistributorCountSuccessEnvelopeDoc.class,
													DistributionDistributorCountFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionDistributorCountActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中店铺（data 5 键指标）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"itemTotalPrice\":0,\"rebateTotal\":0,"
															+ "\"noCloseRebate\":0,\"cashWithdrawalRebate\":0,\"freezeCashWithdrawalRebate\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "id 溢出 Long/店铺不存在（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 为 0/空白（ApiResult 包装嵌入 422）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"请指定需要获取的经销商\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/禁用（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【front.wxapp.distributor.count】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "front.wxapp.distributor.count")
	@GetMapping(value = "/distributor/count/{distributorId:\\d+}", name = "获取店铺统计")
	public ResponseEntity<ApiResult<Object>> getDistributorCount(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "distributorId",
							required = true,
							description = "店铺（分销员）ID（路由正则 \\d+ 数字字符串；0/空白 → 包装 422「请指定需要获取的经销商」；溢出 Long → data=[]）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("distributorId") String distributorId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		if (distributorId == null) {
			return distributorCountDingoStyle(SPECIFY_DISTRIBUTOR_COUNT_MSG, 422);
		}
		String trimmed = distributorId.trim();
		if (!StringUtils.hasText(trimmed) || "0".equals(trimmed)) {
			return distributorCountDingoStyle(SPECIFY_DISTRIBUTOR_COUNT_MSG, 422);
		}
		final long pathParsedLong;
		try {
			pathParsedLong = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			// 非数字路径不会匹配到店铺 → 返回空列表
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		if (pathParsedLong <= 0) {
			return distributorCountDingoStyle(SPECIFY_DISTRIBUTOR_COUNT_MSG, 422);
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_COUNT);
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("distributor_id", pathParsedLong);
		distributorInfoAccessGate.apply(request, user, merged);
		String requestLang = RequestLangTag.current(langueProperties);
		Optional<Map<String, Object>> store =
				distributorInfoResolveService.resolveStoreDetail(companyId, pathParsedLong, requestLang);
		if (store.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(
				ApiResult.ok(distributeCountReadService.getDistributorCount(pathParsedLong)));
	}

	@Operation(
			summary = "获取店铺小程序码",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "GET query：distributor_id（业务必填，缺失/空白/非数字 → **ApiResult 包装** 200 {code:200,msg:success,data:{message:获取小程序码参数出错，请检查.,status_code:422,errors:{distributor_id:[validation.required]}}}；「0」通过校验）；"
							+ "codetype（默认 index，取值 index/store/scancode，非法 → 422「codetype 无效」）；template_name（缺省 \"\"，未开通对应小程序 → 422「没有开通此小程序，不能下载」）。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → ForbiddenException → 200 嵌入 403（Dingo）；路由权限（distributor.wxacode）/访问越权（distributorInfoAccessGate）失败 → 200 嵌入 403/422（Dingo）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 base64Image（data:image/jpg;base64, 前缀）/tempname/url（上传失败兜底 \"\"）。"
							+ "副作用：调用微信 getwxacodeunlimit 两次 + Espier 图片上传（第三方）。@Activated(distributor.wxacode) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.wxacode")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 base64Image/tempname/url。"
								+ "distributor_id 校验/取码失败：ApiResult 包装 data.status_code=422（可选 errors.distributor_id）。"
								+ "激活/路由/越权失败：Dingo data.status_code=403/422。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionWxaCodeSuccessEnvelopeDoc.class,
													DistributionWxaCodeFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionWxaCodeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "取码成功（data 3 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"base64Image\":\"data:image/jpg;base64,/9j/4AAQ\","
															+ "\"tempname\":\"yykweishop\",\"url\":\"https://cdn.example.com/wxacode.jpg\"}}"),
									@ExampleObject(
											name = "fail-params",
											summary = "distributor_id 缺失/非数字（ApiResult 包装嵌入 422 + errors）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"获取小程序码参数出错，请检查.\","
															+ "\"status_code\":422,\"errors\":{\"distributor_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/禁用（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.wxacode】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数值（NumberFormatException）/第三方异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.wxacode")
	@GetMapping(value = "/distributor/wxacode", name = "获取店铺小程序码")
	public ResponseEntity<ApiResult<Map<String, Object>>> getWxaDistributorCodeStream(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "distributor_id",
							required = false,
							description = "店铺（分销员）ID（业务必填：缺失/空白/非数字 → 422；「0」通过校验进入取码）",
							example = "1",
							schema = @Schema(type = "string"))
					@RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "codetype",
							required = false,
							description = "小程序码类型（默认 index；非法值 → 422「codetype 无效」）",
							example = "index",
							schema =
									@Schema(
											type = "string",
											allowableValues = {"index", "store", "scancode"},
											defaultValue = "index"))
					@RequestParam(value = "codetype", required = false) String codeTypeRaw,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "template_name",
							required = false,
							description = "小程序模板名（缺省 \"\"；未开通对应小程序 → 422「没有开通此小程序，不能下载」）",
							example = "yykweishop",
							schema = @Schema(type = "string"))
					@RequestParam(value = "template_name", required = false) String templateName) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_WXACODE);
		// distributor_id 必填且长度 >= 1；"0" 通过校验（按字符串长度判断）并进入 weapp 分支。
		if (!StringUtils.hasText(distributorIdRaw)) {
			Map<String, Object> errors = new LinkedHashMap<>();
			errors.put("distributor_id", List.of("validation.required"));
			return wxaCodeDingoStyle(MINIPROGRAM_CODE_PARAMS_MSG, 422, errors);
		}
		final long distributorId;
		try {
			distributorId = Long.parseLong(distributorIdRaw.trim());
		} catch (NumberFormatException e) {
			Map<String, Object> errors = new LinkedHashMap<>();
			errors.put("distributor_id", List.of("validation.required"));
			return wxaCodeDingoStyle(MINIPROGRAM_CODE_PARAMS_MSG, 422, errors);
		}
		String codeType = StringUtils.hasText(codeTypeRaw) ? codeTypeRaw.trim() : "index";
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("distributor_id", distributorId);
		merged.put("codetype", codeType);
		distributorInfoAccessGate.apply(request, user, merged);
		try {
			Map<String, Object> data =
					distributorWxaCodeOrchestrator.buildWxaCodePayload(companyId, distributorId, codeType, templateName);
			return ResponseEntity.ok(ApiResult.ok(data));
		} catch (ResourceException ex) {
			return wxaCodeDingoStyle(ex.getMessage(), 422);
		}
	}

	@Operation(
			summary = "获取店铺简易列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → 200 嵌入 403；company_id 非数值 → 500；路由（distributor.easy.list）/访问越权 → 200 嵌入 403/422。"
							+ "**GET 双通道**：@FlexibleBody Map 与同名 query 等价（OAS3 不输出 GET requestBody，body 键以等价 query 表达）；"
							+ "读取 page/pageSize/is_all/distributor_id/distributorIds/tag_id/is_valid/name/province/city/area/mobile（均可选）；"
							+ "operator_type/company_id/merchant_id/distributor_ids 由 JWT/激活注入（非用户字段）。"
							+ "page 缺省 1（<1/溢出→1）；pageSize 缺省 1000，**≤0 → 全量不限制**，正整数→该值；is_all truthy 时忽略 distributor_id 单值。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list（行恒 13 键）+ total_count（Integer）；scope 空/无匹配 → {list:[],total_count:0}。"
							+ "只读无副作用（ShopLogInterceptor 跳过 GET）。@Activated(distributor.easy.list) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.easylist",
			parameters = {
				@Parameter(in = ParameterIn.QUERY, name = "page", description = "页码（缺省 1；<1/溢出→1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(in = ParameterIn.QUERY, name = "pageSize", description = "每页长度（缺省 1000；≤0 → 全量不限制；正整数→该值）", example = "1000", schema = @Schema(type = "integer", defaultValue = "1000")),
				@Parameter(in = ParameterIn.QUERY, name = "is_all", description = "是否全部（truthy：1/true/非零；为真时忽略 distributor_id 单值）", example = "0", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "distributor_id", description = "单个店铺 ID（scope 收窄；is_all 为真时忽略）", example = "1", schema = @Schema(type = "integer")),
				@Parameter(in = ParameterIn.QUERY, name = "distributorIds", description = "店铺 ID 集合（JSON 数组字符串或重复参数；元素 Long 或 {distributor_id} 对象）", example = "[1,2]", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "tag_id", description = "标签 ID（单值或 JSON 数组；0/false/空忽略；按标签关联收窄 scope）", example = "3", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "is_valid", description = "有效状态过滤（truthy 时 eq 匹配）", example = "1", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "name", description = "店铺名称（模糊 contains）", example = "张三", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "province", description = "省（eq 匹配）", example = "上海市", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "city", description = "市（eq 匹配）", example = "上海市", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "area", description = "区（eq 匹配）", example = "浦东新区", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "mobile", description = "手机号（精确匹配）", example = "13800000000", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list（行 13 键见 DistributionEasyListRow）+ total_count（Integer）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活・您没有权限管理此店铺・权限信息有误）/ 422（路由/访问 ResourceException）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionEasyListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionEasyListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "简易列表（行 13 键 + total_count）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"address\":\"上海市\",\"name\":\"张三店铺\",\"shop_code\":\"SC001\","
															+ "\"mobile\":\"13800000000\",\"contact\":\"张三\",\"distributor_id\":1,"
															+ "\"logo\":null,\"hour\":\"09:00-21:00\",\"parent_distributor_id\":0,"
															+ "\"lng\":\"121.47\",\"lat\":\"31.23\",\"is_distributor\":true,"
															+ "\"is_default\":false}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "scope 空/无匹配（list=[]，total_count=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/越权（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有权限管理此店铺\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.easy.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.easy.list")
	@GetMapping(value = "/distributor/easylist", name = "获取店铺简易列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getEasyList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_EASY_LIST);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		Object mid = ud.get("merchant_id");
		if (mid != null) {
			merged.put("merchant_id", mid instanceof Number n ? n.longValue() : Long.parseLong(mid.toString()));
		}
		distributorInfoAccessGate.apply(request, user, merged);
		applyJwtDistributorIdsToMerged(ud, merged);
		Map<String, Object> data = distributorEasyListQueryService.buildEasyList(request, user, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private void applyJwtDistributorIdsToMerged(Map<?, ?> ud, Map<String, Object> merged) {
		List<Long> fromJwt = parseLongIdsFromJwt(ud.get("distributor_ids"));
		if (!fromJwt.isEmpty()) {
			merged.put("distributorIds", fromJwt);
		}
	}

	private List<Long> parseLongIdsFromJwt(Object raw) {
		if (raw == null) {
			return List.of();
		}
		if (raw instanceof Collection<?> c) {
			List<Long> out = new ArrayList<>();
			for (Object o : c) {
				if (o instanceof Map<?, ?> mm) {
					Long v = longOrNullEasyList(mm.get("distributor_id"));
					if (v != null) {
						out.add(v);
					}
				} else {
					Long v = longOrNullEasyList(o);
					if (v != null) {
						out.add(v);
					}
				}
			}
			return out;
		}
		if (raw instanceof String s && s.trim().startsWith("[")) {
			try {
				JsonNode node = objectMapper.readTree(s);
				if (node.isArray()) {
					List<Long> out = new ArrayList<>();
					for (JsonNode n : node) {
						if (n.isObject()) {
							JsonNode idNode = n.get("distributor_id");
							if (idNode != null && idNode.isNumber()) {
								out.add(idNode.longValue());
							} else if (idNode != null && idNode.isTextual()) {
								Long v = longOrNullEasyList(idNode.asText());
								if (v != null) {
									out.add(v);
								}
							}
						} else if (n.isNumber()) {
							out.add(n.longValue());
						} else if (n.isTextual()) {
							Long v = longOrNullEasyList(n.asText());
							if (v != null) {
								out.add(v);
							}
						}
					}
					return out;
				}
			} catch (Exception ignored) {
				return List.of();
			}
		}
		Long single = longOrNullEasyList(raw);
		if (single != null) {
			return List.of(single);
		}
		return List.of();
	}

	private static Long longOrNullEasyList(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		String s = o.toString().trim();
		if (s.isEmpty()) {
			return null;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	@Operation(
			summary = "获取店铺关联商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → 200 嵌入 403；company_id 非数值 → 500；assertRouteAllowed(distributor.item.list)+assertCanList 越权 → 403/422。"
							+ "**GET 双通道**：@FlexibleBody Map 与同名 query 等价（OAS3 不输出 GET requestBody，body 键以等价 query 表达）。"
							+ "distributor_id 必填（≤0 → 空列表 {list:[],total_count:0}）；其余为过滤/分页键。page 缺省 1、pageSize 缺省 -1（不限）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 4 键 list（行见 DistributionItemsListRow，基础 103 键 + 条件 SKU/药品键）"
							+ "+ total_count（Long）+ warning_store（Integer 预警库存）+ filter（过滤快照回显，动态键）。"
							+ "只读（ShopLogInterceptor 跳过 GET）；读 Redis 预警库存 + 多语言表。@Activated(distributor.item.list) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.items.list",
			parameters = {
				@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = true, description = "店铺（分销员）ID（必填；≤0 → 空列表）", example = "1", schema = @Schema(type = "integer")),
				@Parameter(in = ParameterIn.QUERY, name = "page", description = "页码（缺省 1；<1→1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(in = ParameterIn.QUERY, name = "pageSize", description = "每页长度（缺省 -1 不限；非数值→-1）", example = "20", schema = @Schema(type = "integer")),
				@Parameter(in = ParameterIn.QUERY, name = "tag_id", description = "标签 ID（单值或数组；按商品标签收窄）", example = "3", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "is_sku", description = "是否 SKU 列表（true/1 → SKU；缺省/false → 默认 SPU）", example = "false", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "keywords", description = "商品名称关键词（模糊）", example = "商品", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "item_source", description = "商品来源（supplier/distributor/self/platform）", example = "self", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "item_holder", description = "持有方（优先映射为 item_source）", example = "self", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "supplier_name", description = "供应商名称（模糊；非平台来源时按名查 supplier_id）", example = "供应商A", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "goods_bn", description = "货品编码（精确）", example = "G001", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "item_bn", description = "商品编码（精确 → 默认 SKU id）", example = "I001", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "barcode", description = "条形码（精确）", example = "6900000000000", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "is_warning", description = "是否仅预警库存（true → store≤warning_store）", example = "false", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "item_id", description = "商品 ID（单值或数组）", example = "1", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "is_can_sale", description = "是否可售（true/false）", example = "true", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "store_gt", description = "库存大于（>0 生效）", example = "0", schema = @Schema(type = "integer")),
				@Parameter(in = ParameterIn.QUERY, name = "store_lt", description = "库存小于（>0 生效）", example = "100", schema = @Schema(type = "integer")),
				@Parameter(in = ParameterIn.QUERY, name = "brand_id", description = "品牌 ID（>0 生效）", example = "0", schema = @Schema(type = "integer")),
				@Parameter(in = ParameterIn.QUERY, name = "approve_status", description = "上架/审核状态（rejected/processing → audit_status，其余 approve_status）", example = "onsale", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "is_gift", description = "是否赠品（truthy → 1/0）", example = "0", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "templates_id", description = "运费模板 ID", example = "1", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "category", description = "类目路径（数组取末级或单值；按类目树收窄商品）", example = "1", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "cat_id", description = "类目 ID（数组取末级或单值；按类目树收窄）", example = "1", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "main_cat_id", description = "主类目 ID（展开子类目 → item_category 收窄）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 4 键 list（行 103 基础键 + 条件 SKU/药品键）+ total_count（Long）+ warning_store（Integer）+ filter（动态回显）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活・您没有权限管理此店铺・权限信息有误）/ 422（路由 ResourceException）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionItemsListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionItemsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "商品列表（行代表性键 + total_count + warning_store + filter）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"item_id\":1,\"goods_id\":1,\"item_name\":\"商品A\",\"price\":100,\"store\":10,"
															+ "\"nospec\":true,\"item_type\":\"normal\",\"is_default\":1,\"item_holder\":\"self\","
															+ "\"supplier_name\":\"\",\"gross_profit_rate\":\"-\",\"distributor_name\":\"张三店铺\","
															+ "\"v_store\":1,\"tagList\":[],\"itemCatName\":[],\"origincountry_name\":\"\","
															+ "\"origincountry_img_url\":\"\"}],\"total_count\":1,\"warning_store\":0,"
															+ "\"filter\":{\"company_id\":1,\"distributor_id\":1,\"item_type\":\"normal\",\"is_default\":true}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "distributor_id≤0/无匹配（list=[]，total_count=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "越权/未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有权限管理此店铺\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.item.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.item.list")
	@GetMapping(value = "/distributor/items", name = "获取店铺关联商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> operatorJwt = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			operatorJwt.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		Object mid = ud.get("merchant_id");
		if (mid != null) {
			merged.put("merchant_id", mid instanceof Number n ? n.longValue() : Long.parseLong(mid.toString()));
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(
				operatorJwt, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_ITEM_LIST);
		distributorItemsListRequestGate.assertCanList(request, merged);
		Map<String, Object> data =
				distributorItemsListOrchestrator.list(request, operatorJwt, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "添加店铺关联店铺商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：distributor_ids、item_ids 必填（**非空数组或字符串「_all」**），is_can_sale 可选（Boolean/「true」）。"
							+ "validateBeforeSave：operator_type 空 → BadRequest → 200 嵌入 422；company_id 缺失/≤0/公司不存在/禁用 → Forbidden → 200 嵌入 403；路由/越权 → 403/422。"
							+ "validate 与路由 ResourceException（参数 distributor_ids/item_ids 不能为空 / 格式无效，需为数组或 _all / 帐号没有绑定角色）由控制器捕获 → wxaCodeDingoStyle →"
							+ " HTTP 200 **ApiResult 包装** {code:200,msg:success,data:{message,status_code:422}}。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 status（Boolean 恒 true）+ res（Object，null→true；队列异步恒 true）。"
							+ "副作用：按店铺逐一分页添加关联商品（≥5 店铺或 ≥5 商品 → 队列异步首页，否则同步全页），跳过不存在/已删除店铺；写操作日志（log_type=operator）。"
							+ "@Activated(distributor.item.create) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.items.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "添加关联商品入参（@FlexibleBody；distributor_ids、item_ids 必填，数组或 _all）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionItemsSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"distributor_ids\":[1],\"item_ids\":[10,20],\"is_can_sale\":false}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 status=true + res。"
								+ "参数校验失败：ApiResult 包装 data.status_code=422（参数 distributor_ids/item_ids 不能为空 / 格式无效，需为数组或 _all）。"
								+ "激活/越权失败：Dingo data.status_code=403/422。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionItemsSaveSuccessEnvelopeDoc.class,
													DistributionItemsSaveFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionItemsSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（data.status=true，res=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"res\":true}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "distributor_ids 缺失（ApiResult 包装嵌入 422）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"参数 distributor_ids 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "越权（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有权限管理此店铺\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.item.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB/队列异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.item.create")
	@PostMapping(value = "/distributor/items", name = "添加店铺关联店铺商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveDistributorItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> operatorJwt = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			operatorJwt.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		Object mid = ud.get("merchant_id");
		if (mid != null) {
			merged.put("merchant_id", mid instanceof Number n ? n.longValue() : Long.parseLong(mid.toString()));
		}
		try {
			distributorItemsCreateRequestGate.validateBeforeSave(request, merged);
			DistributorItemsSaveRequestValidator.validate(merged);
		} catch (ResourceException ex) {
			return wxaCodeDingoStyle(ex.getMessage(), 422);
		}
		SaveDistributorItemsResult out = distributorItemsSaveOrchestrator.save(request, operatorJwt, merged);
		long companyId = toLong(ud.get("company_id"));
		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distributor/items");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "添加店铺关联店铺商品");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);
		return ResponseEntity.ok(
				ApiResult.ok(Map.of("status", out.status(), "res", out.res() != null ? out.res() : true)));
	}

	@Operation(
			summary = "导出店铺关联商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → 200 嵌入 403；company_id 非数值 → 500；assertRouteAllowed(distributor.item.exportlist)+assertCanExport 越权 → 403/422。"
							+ "**GET 双通道**：@FlexibleBody Map 与同名 query 等价（OAS3 不输出 GET requestBody，body 键以等价 query 表达）。"
							+ "distributor_id 必填（coalesce null/空白/「0」→ 0 → ResourceException「请选择店铺」→ HTTP 200 {data:{message:请选择店铺,status_code:422}}）；"
							+ "goods_ids（商品 ID 集合）、keywords（名称模糊）、is_can_sale（true/false）可选过滤。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：发布异步导出文件任务（分页 500），本端点仅提交任务、文件异步生成。"
							+ "@Activated(distributor.item.exportlist) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.items.export",
			parameters = {
				@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = true, description = "店铺（分销员）ID（必填；null/空白/「0」→ 200 嵌入 422「请选择店铺」）", example = "1", schema = @Schema(type = "integer")),
				@Parameter(in = ParameterIn.QUERY, name = "goods_ids", description = "商品 ID 集合（JSON 数组字符串或重复参数；可选过滤）", example = "[10,20]", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "keywords", description = "商品名称关键词（模糊，可选）", example = "商品", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "is_can_sale", description = "是否可售（true/false，可选）", example = "true", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请选择店铺 / operator_type 不能为空 / 路由 ResourceException）/"
								+ " 403（未激活・您没有权限管理此店铺・权限信息有误）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionItemsExportSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionItemsExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "提交导出成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-store",
											summary = "distributor_id 缺失/0（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "越权（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有权限管理此店铺\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.item.exportlist】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB/队列异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.item.exportlist")
	@GetMapping(value = "/distributor/items/export", name = "导出店铺关联商品列表")
	public ResponseEntity<?> exportDistributorItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> operatorJwt = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			operatorJwt.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		Object mid = ud.get("merchant_id");
		if (mid != null) {
			merged.put("merchant_id", mid instanceof Number n ? n.longValue() : Long.parseLong(mid.toString()));
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(operatorJwt,
				DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_ITEM_EXPORTLIST);
		try {
			distributorItemsExportRequestGate.assertCanExport(request, merged);
			distributorItemsExportOrchestrator.submitExport(request, operatorJwt, merged);
		} catch (ResourceException ex) {
			if (!SELECT_STORE_MSG.equals(ex.getMessage())) {
				throw ex;
			}
			Map<String, Object> inner = new LinkedHashMap<>();
			inner.put("message", SELECT_STORE_MSG);
			inner.put("status_code", 422);
			Map<String, Object> bodyOnlyData = new LinkedHashMap<>();
			bodyOnlyData.put("data", inner);
			return ResponseEntity.ok(bodyOnlyData);
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "删除经销商商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → 200 嵌入 403；company_id 非数值 → 500。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：distributor_id 必填（数字/数字字符串）、item_ids 必填（单标量或列表/数组）。"
							+ "assertCanDelete（distributor.item.delete）：operator_type 空 → 422「operator_type 不能为空」；路由/越权 → 403/422。"
							+ "validateAndParse：distributor_id 缺失/空白 → 200 {data:{message:请选择需要删除的店铺,status_code:422}}；item_ids 缺失/空 →「请选择需要删除的商品」；"
							+ "distributor_id 非数值 →「参数 distributor_id 格式无效」；item_ids 非标量/列表 →「参数 item_ids 格式无效」（均 200 嵌入 422）；item_ids 非数字 token 宽松忽略（删除 0 行仍成功）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：按 company_id + distributor_id + goodsIds 删除 distributor_items 关联；写操作日志（log_type=operator）。"
							+ "@Activated(distributor.item.delete) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.items.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除入参（@FlexibleBody；distributor_id、item_ids 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionItemsDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"distributor_id\":1,\"item_ids\":[10,20]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请选择需要删除的店铺 / 请选择需要删除的商品 / 参数 distributor_id 格式无效 /"
								+ " 参数 item_ids 格式无效 / operator_type 不能为空）/ 403（未激活・您没有权限管理此店铺・权限信息有误）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionItemsDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionItemsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-store",
											summary = "distributor_id 缺失/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择需要删除的店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-goods",
											summary = "item_ids 缺失/空（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择需要删除的商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "越权（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有权限管理此店铺\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.item.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.item.delete")
	@DeleteMapping(value = "/distributor/items", name = "删除经销商商品")
	public ResponseEntity<?> delDistributorItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> operatorJwt = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			operatorJwt.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		Object mid = ud.get("merchant_id");
		if (mid != null) {
			merged.put("merchant_id", mid instanceof Number n ? n.longValue() : Long.parseLong(mid.toString()));
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorItemsListRequestGate.assertCanDelete(request, merged);
		DistributorItemsDeleteRequestValidator.ParseResult parsed;
		try {
			parsed = DistributorItemsDeleteRequestValidator.validateAndParse(merged);
		} catch (ResourceException ex) {
			String msg = ex.getMessage();
			if (DEL_ITEMS_SELECT_STORE_MSG.equals(msg) || DEL_ITEMS_SELECT_GOODS_MSG.equals(msg)) {
				Map<String, Object> inner = new LinkedHashMap<>();
				inner.put("message", msg);
				inner.put("status_code", 422);
				Map<String, Object> bodyOnlyData = new LinkedHashMap<>();
				bodyOnlyData.put("data", inner);
				return ResponseEntity.ok(bodyOnlyData);
			}
			throw ex;
		}
		distributorItemsDeleteService.deleteByFilter(companyId, parsed.distributorId(), parsed.goodsIds());

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distributor/items");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "删除经销商商品");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "配置店铺价格或库存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：distributor_id 必填（数组/单值，空 → 200 嵌入 422「请选择店铺」）；"
							+ "goods_id（单个/数组/JSON 数组字符串，优先于 item_id）/item_id 至少其一（均缺 → plain Dingo 422「请先选择商品」）；is_default 存在时按 item_id 解析 goods_id（缺失 → 422「缺少必填字段: goods_id」）；"
							+ "is_can_sale/is_total_store/store/price 可选列补丁（store/price 非法 → 422「参数错误」）。operator_type/company_id/merchant_id 由 JWT 注入。"
							+ "operator_type 空 → 422「operator_type 不能为空」；公司不存在/禁用/路由/越权 → 200 嵌入 403；供应商商品不可售/确认商品总部销售状态/更新失败 → 200 嵌入 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用（@Transactional）：更新 distributor_items 列 + 商品可售同步；改价触发搜索索引；非仅库存派发数云同步；写操作日志。@Activated(distributor.item.update) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.item.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "配置店铺价格或库存入参（@FlexibleBody；distributor_id 必填，goods_id/item_id 至少其一）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionItemsUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"distributor_id\":[1],\"goods_id\":[1],\"price\":1000,\"store\":10}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请选择店铺 / 请先选择商品 / 缺少必填字段: goods_id / 参数错误 / operator_type 不能为空 / 供应商商品不可售 / 确认商品总部销售状态 / 更新店铺商品失败）/ 403（未激活・权限信息有误・您没有权限管理此店铺）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionItemsUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionItemsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "配置成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-select-goods",
											summary = "未选商品（plain Dingo 嵌入 422）",
											value = "{\"data\":{\"message\":\"请先选择商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-select-store",
											summary = "未选店铺（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.item.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "distributor.item.update")
	@PutMapping(value = "/distributors/item", name = "配置店铺价格或库存")
	public ResponseEntity<?> updateDistributorItem(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> operatorJwt = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			operatorJwt.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		Object mid = ud.get("merchant_id");
		if (mid != null) {
			merged.put("merchant_id", mid instanceof Number n ? n.longValue() : Long.parseLong(mid.toString()));
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorItemsUpdateRequestGate.assertCanUpdate(request, merged);
		try {
			distributorItemsUpdateOrchestrator.update(request, operatorJwt, merged);

			long operatorId = toLong(ud.get("operator_id"));
			Map<String, Object> logCtx = new LinkedHashMap<>();
			logCtx.put("company_id", companyId);
			logCtx.put("operator_id", (int) operatorId);
			logCtx.put("request_uri", "/api/v1/distributors/item");
			logCtx.put("ip", clientIp(request));
			try {
				logCtx.put("params", objectMapper.writeValueAsString(merged));
			} catch (Exception e) {
				logCtx.put("params", merged.toString());
			}
			logCtx.put("operator_name", "配置店铺价格或库存");
			logCtx.put("log_type", "operator");
			Object merchantId = ud.get("merchant_id");
			if (merchantId != null) {
				logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
			}
			operatorLogsWriteService.addLogs(logCtx);

			return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
		} catch (BadRequestException e) {
			if (UPDATE_DIST_ITEM_SELECT_GOODS_MSG.equals(e.getMessage())) {
				Map<String, Object> inner = new LinkedHashMap<>();
				inner.put("message", UPDATE_DIST_ITEM_SELECT_GOODS_MSG);
				inner.put("status_code", 422);
				Map<String, Object> bodyOnlyData = new LinkedHashMap<>();
				bodyOnlyData.put("data", inner);
				return ResponseEntity.ok(bodyOnlyData);
			}
			throw e;
		} catch (ResourceException e) {
			if (UPDATE_DIST_ITEM_UNDEFINED_GOODS_ID_MSG.equals(e.getMessage())) {
				throw new BadRequestException(UPDATE_DIST_ITEM_UNDEFINED_GOODS_ID_MSG);
			}
			throw e;
		}
	}

	@Operation(
			summary = "获取有效的门店列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → 200 嵌入 403；company_id 非数值 → 500。"
							+ "**GET 双通道**：@FlexibleBody Map 与同名 query 等价（OAS3 不输出 GET requestBody，body 键以等价 query 表达）。"
							+ "**storesOnlyMode=true**：仅非分销员门店（is_distributor=false），province/city/area **精确匹配**，无虚拟门店/商户/员工 scope。"
							+ "读取 page/pageSize/name/province/city/area/mobile/is_valid/is_all/distributor_id/distributorIds/tag_id（均可选）；page 缺省 1、pageSize 缺省 1000；"
							+ "is_valid=cloud_all → 启用/禁用/闭店+历史 1/0（不含 delete）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 list（行 81 固定键 + 条件 *_lang，见 DistributionAdminListRow）"
							+ "+ total_count（Integer）+ tagList（顶层去重标签，13 键）；scope 空/标签无匹配 → {list:[],total_count:0,tagList:[]}。"
							+ "只读（ShopLogInterceptor 跳过 GET）；读 Redis 自配送配置 + 多语言表。@Activated(distributor.get.shop) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.get.shop",
			parameters = {
				@Parameter(in = ParameterIn.QUERY, name = "page", description = "页码（缺省 1；<1/溢出→1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(in = ParameterIn.QUERY, name = "pageSize", description = "每页长度（缺省 1000；<1/溢出→1000）", example = "1000", schema = @Schema(type = "integer", defaultValue = "1000")),
				@Parameter(in = ParameterIn.QUERY, name = "name", description = "店铺名称（模糊 contains）", example = "张三", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "province", description = "省（精确 eq）", example = "上海市", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "city", description = "市（精确 eq）", example = "上海市", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "area", description = "区（精确 eq）", example = "浦东新区", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "mobile", description = "手机号（精确匹配）", example = "13800000000", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "is_valid", description = "有效状态（true/false/closed/1/0/delete；cloud_all → 启用/禁用/闭店+历史 1/0）", example = "true", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "is_all", description = "是否全部（truthy 时忽略 distributor_id 单值）", example = "0", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "distributor_id", description = "店铺 ID（单值或 JSON 数组；scope 收窄）", example = "1", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "distributorIds", description = "店铺 ID 集合（JSON 数组字符串或重复参数）", example = "[1,2]", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "tag_id", description = "标签 ID（单值或 JSON 数组；按标签关联收窄 scope）", example = "3", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 list（行 81 键 + 条件 *_lang）+ total_count（Integer）+ tagList（13 键标签）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活或者被禁止登入）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionGetShopSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionGetShopActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "门店列表（行代表性键 + total_count + tagList）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"distributor_id\":1,\"shop_id\":0,\"is_distributor\":false,\"company_id\":1,"
															+ "\"name\":\"张三店铺\",\"mobile\":\"13800000000\",\"is_valid\":\"true\","
															+ "\"province\":\"上海市\",\"city\":\"上海市\",\"area\":\"浦东新区\","
															+ "\"store_address\":\"上海市浦东新区世纪大道100号\",\"store_name\":\"张三店铺\","
															+ "\"phone\":\"13800000000\",\"rate\":\"\",\"is_default\":false,\"open_divided\":false,"
															+ "\"distributor_category_id\":0,\"distributor_category_name\":\"\","
															+ "\"selfDeliveryRule\":{\"is_open\":false,\"min_amount\":0,\"freight_fee\":0,"
															+ "\"rule\":[{\"selected\":false,\"full\":0,\"freight_fee\":0},"
															+ "{\"selected\":false,\"full\":0,\"freight_fee\":0}]},\"tagList\":[]}],"
															+ "\"total_count\":1,\"tagList\":[]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "scope 空/标签无匹配（list=[]，total_count=0，tagList=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0,\"tagList\":[]}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/禁用（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.get.shop】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/禁用走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "distributor.get.shop")
	@GetMapping(value = "/distributor/getShop", name = "获取有效的门店列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getValidShopList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		DistributorAdminListContext ctx = new DistributorAdminListContext();
		ctx.setMergedInput(merged);
		ctx.setJwt(user);
		ctx.setRequestLang(RequestLangTag.current(langueProperties));
		ctx.setStoresOnlyMode(true);
		ctx.setProductModel("");
		DistributorAdminListResult core = distributorAdminListCoreService.buildCore(ctx);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("list", core.getList());
		data.put("total_count", core.getTotalCount());
		data.put("tagList", core.getTopTagList());
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "设置默认门店",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：distributor_id 必填（接受数字/数字字符串）；"
							+ "缺失/null/空白/≤0 → HTTP 200 {data:{message:店铺必选！,status_code:411}}；非数值 → 200 {data:{message:distributor_id=X的店铺不存在,status_code:422}}。"
							+ "operator_type/company_id/merchant_id/distributorIds 由 JWT/激活中间件注入 merged（非用户请求体字段）。"
							+ "公司不存在/禁用、路由/越权（您没有权限管理此店铺/无操作权限/权限信息有误/未激活）→ 200 嵌入 403；operator_type 空 → 200 嵌入 422「operator_type 不能为空」。"
							+ "service 店铺不存在/无权限 → ResourceException 捕获 → 200 {data:{message:distributor_id=X的店铺不存在,status_code:422}}。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：@Transactional 先清空公司主店铺 is_default 再置目标店铺=1；成功后写操作日志（log_type=operator）。"
							+ "@Activated(distributor.default.set) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.default.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "设置默认门店入参（@FlexibleBody；distributor_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionDefaultSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"distributor_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：411（店铺必选！）/ 422（distributor_id=X的店铺不存在 /"
								+ " operator_type 不能为空）/ 403（未激活・您没有权限管理此店铺・无操作权限・权限信息有误）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionDefaultSetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionDefaultSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-store-required",
											summary = "distributor_id 缺失/空白/≤0（嵌入 411）",
											value = "{\"data\":{\"message\":\"店铺必选！\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-store-notfound",
											summary = "distributor_id 非数值/店铺不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"distributor_id=1的店铺不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "越权/未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有权限管理此店铺\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.default.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.default.set")
	@PostMapping(value = "/distributor/default", name = "设置默认门店")
	public ResponseEntity<?> defaultSetDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawJwt = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		Object cid = ud.get("company_id");
		if (cid != null) {
			merged.put("company_id", cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString()));
		}
		Object mid = ud.get("merchant_id");
		if (mid != null) {
			merged.put("merchant_id", mid instanceof Number n ? n.longValue() : Long.parseLong(mid.toString()));
		}

		Object rawDid = merged.get("distributor_id");
		if (rawDid == null) {
			return defaultSetDistributorDingoStyle(411, "店铺必选！");
		}
		final long targetDistributorId;
		if (rawDid instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				return defaultSetDistributorDingoStyle(411, "店铺必选！");
			}
			long parsed;
			try {
				parsed = Long.parseLong(t);
			} catch (NumberFormatException e) {
				return defaultSetDistributorDingoStyle(422, "distributor_id=" + t + "的店铺不存在");
			}
			if (parsed <= 0) {
				return defaultSetDistributorDingoStyle(411, "店铺必选！");
			}
			targetDistributorId = parsed;
		} else if (rawDid instanceof Number n) {
			long v = n.longValue();
			if (v <= 0) {
				return defaultSetDistributorDingoStyle(411, "店铺必选！");
			}
			targetDistributorId = v;
		} else {
			return defaultSetDistributorDingoStyle(422,
					"distributor_id=" + String.valueOf(rawDid) + "的店铺不存在");
		}

		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorDefaultSetRequestGate.validate(request, merged, targetDistributorId);
		try {
			distributorDefaultSetService.setDefaultDistributor(companyId, targetDistributorId);
		} catch (ResourceException ex) {
			return defaultSetDistributorDingoStyle(422,
					"distributor_id=" + targetDistributorId + "的店铺不存在");
		}

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distributor/default");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "设置默认门店");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number mn ? mn.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取可退货店铺列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "GET query（全可选，String）：distributor_id（默认 0；>0 时校验店铺存在，不存在 → 200 嵌入 422「店铺不存在或无效」，并排除自身、page=1 置顶当前店铺）、"
							+ "merchant_id（默认 0；>0 按商户过滤且行移除 merchant_name）、is_selected（1/true 已选模式，仅关联店铺；置顶需 offline_aftersales_self≠0）、"
							+ "distributor_name（名称模糊）、page（默认 1）/pageSize（默认 10，非法回落默认）。"
							+ "公司不存在/禁用 → ForbiddenException → 200 嵌入 403（Dingo）。过滤 is_valid=true、offline_aftersales_other=1。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list（复用管理端门店行 89 键）/total_count（int，含置顶行）。"
							+ "只读查询。@Activated(distributor.aftersales.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.aftersales.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list（门店行 89 键）/total_count。"
								+ "店铺不存在/无效：Dingo data.status_code=422。公司未激活：data.status_code=403。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionAftersalesListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionAftersalesListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data 2 键；行复用门店行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"distributor_id\":1,\"name\":\"示例店铺\","
															+ "\"store_name\":\"示例店铺\",\"selfDeliveryRule\":{}}],\"total_count\":1}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "distributor_id 店铺不存在（Dingo 嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺不存在或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/禁用（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.aftersales.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "distributor.aftersales.list")
	@GetMapping(value = "/distributors/aftersales", name = "获取可退货店铺列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getOtherOfflineAftersalesDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "distributor_id",
							required = false,
							description = "当前店铺 ID（默认 0；>0 校验存在，不存在 → 422；排除自身并在 page=1 置顶）",
							schema = @Schema(type = "string", defaultValue = "0"),
							example = "1")
					@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdParam,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "merchant_id",
							required = false,
							description = "商户 ID 过滤（默认 0；>0 按商户过滤且行移除 merchant_name）",
							schema = @Schema(type = "string", defaultValue = "0"),
							example = "0")
					@RequestParam(value = "merchant_id", required = false, defaultValue = "0") String merchantIdParam,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "is_selected",
							required = false,
							description = "已选模式（1/true 仅关联店铺；置顶需 offline_aftersales_self≠0）",
							schema = @Schema(type = "string", defaultValue = "0"),
							example = "0")
					@RequestParam(value = "is_selected", required = false, defaultValue = "0") String isSelected,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "distributor_name",
							required = false,
							description = "店铺名称模糊过滤",
							schema = @Schema(type = "string"),
							example = "示例")
					@RequestParam(value = "distributor_name", required = false) String distributorName,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "page",
							required = false,
							description = "页码（默认 1；非法回落 1）",
							schema = @Schema(type = "string", defaultValue = "1"),
							example = "1")
					@RequestParam(value = "page", required = false, defaultValue = "1") String pageParam,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "pageSize",
							required = false,
							description = "每页条数（默认 10；非法回落 10）",
							schema = @Schema(type = "string", defaultValue = "10"),
							example = "10")
					@RequestParam(value = "pageSize", required = false, defaultValue = "10") String pageSizeParam) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(user.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		long requestDistributorId = Optional.ofNullable(longOrNullEasyList(distributorIdParam)).orElse(0L);
		long requestMerchantId = Optional.ofNullable(longOrNullEasyList(merchantIdParam)).orElse(0L);
		int page = 1;
		Long nPage = longOrNullEasyList(pageParam);
		if (nPage != null && nPage >= 1L && nPage <= (long) Integer.MAX_VALUE) {
			page = nPage.intValue();
		}
		int pageSize = 10;
		Long nPs = longOrNullEasyList(pageSizeParam);
		if (nPs != null && nPs >= 1L && nPs <= (long) Integer.MAX_VALUE) {
			pageSize = nPs.intValue();
		}
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> result =
				offlineAftersalesDistributorListService.getOtherOfflineAftersalesDistributor(
						companyId,
						requestDistributorId,
						requestMerchantId,
						isSelected,
						distributorName,
						page,
						pageSize,
						requestLang);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "获取距离配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 非数值 → 500。公司未激活/禁用 → 200 嵌入 403；路由权限（distribution.distance.get）失败 → 403/422 嵌入。"
							+ "**GET 双通道**：distributor_id 取 query（distributor_id/distributor_id[]）+ json body 合并；**必填单个**"
							+ "（多个 → 422 只能查看单个店铺的配送距离；空/非数值/≤0 → 422 店铺ID必填）。OAS 3.0 不输出 GET requestBody，按等价 query 表达。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 distance（Integer）。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。无真实 400 分支。"
							+ "@Activated(distribution.distance.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.distance.get",
			parameters = {
				@Parameter(
						in = ParameterIn.QUERY,
						name = "distributor_id",
						required = true,
						description = "店铺 id（**必填单个**；query distributor_id/distributor_id[] + json body 合并；多个 → 422 只能查看单个店铺的配送距离；空/非数值/≤0 → 422 店铺ID必填）",
						schema = @Schema(type = "string", example = "1"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 distance（Integer）。"
								+ "失败也走 HTTP 200：data.status_code=422（只能查看单个店铺的配送距离 / 店铺ID必填 /"
								+ " 帐号没有绑定角色，请联系管理员添加）/ 403（未激活・未激活或者被禁止登入・您没有此操作的权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionDistanceGetSuccessEnvelopeDoc.class,
													DistributionDistanceGetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "距离配置（data 恒 distance）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distance\":5}}"),
									@ExampleObject(
											name = "fail-multi",
											summary = "多个店铺 id（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能查看单个店铺的配送距离\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "店铺 id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.distance.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.distance.get")
	@GetMapping(value = "/distribution/getdistance", name = "获取距离配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistance(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTION_DISTANCE_GET);
		long distributorId = parseSingleDistributorIdForGetDistance(request, body);
		int distance = distributorDeliveryDistanceQueryService.getDistance(companyId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("distance", distance)));
	}

	private long parseSingleDistributorIdForGetDistance(HttpServletRequest request, Map<String, Object> body) {
		List<String> fromQuery = new ArrayList<>();
		appendTrimmedNonEmptyParameterValues(request.getParameterValues("distributor_id"), fromQuery);
		appendTrimmedNonEmptyParameterValues(request.getParameterValues("distributor_id[]"), fromQuery);

		List<String> fromBody = new ArrayList<>();
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike && body != null && body.containsKey("distributor_id")) {
			Object rawDid = body.get("distributor_id");
			if (rawDid != null) {
				appendDistributorIdSegmentsFromBodyValue(rawDid, fromBody);
			}
		}

		List<String> segments = new ArrayList<>(fromQuery);
		segments.addAll(fromBody);

		if (segments.size() > 1) {
			throw new ResourceException("只能查看单个店铺的配送距离");
		}
		if (segments.isEmpty()) {
			throw new ResourceException("店铺ID必填");
		}
		Long parsed = longOrNullEasyList(segments.get(0));
		if (parsed == null || parsed <= 0L) {
			throw new ResourceException("店铺ID必填");
		}
		return parsed;
	}

	private static void appendTrimmedNonEmptyParameterValues(String[] values, List<String> out) {
		if (values == null) {
			return;
		}
		for (String v : values) {
			if (v == null) {
				continue;
			}
			String t = v.trim();
			if (!t.isEmpty()) {
				out.add(t);
			}
		}
	}

	private static void appendDistributorIdSegmentsFromBodyValue(Object v, List<String> out) {
		if (v == null) {
			return;
		}
		if (v instanceof Collection<?> c) {
			for (Object o : c) {
				appendOneDistributorIdSegmentFromScalar(o, out);
			}
			return;
		}
		if (v instanceof Object[] arr) {
			for (Object o : arr) {
				appendOneDistributorIdSegmentFromScalar(o, out);
			}
			return;
		}
		if (v instanceof String[] arr) {
			for (String o : arr) {
				appendOneDistributorIdSegmentFromScalar(o, out);
			}
			return;
		}
		if (v instanceof long[] arr) {
			for (long n : arr) {
				out.add(Long.toString(n));
			}
			return;
		}
		if (v instanceof int[] arr) {
			for (int n : arr) {
				out.add(Integer.toString(n));
			}
			return;
		}
		if (v instanceof short[] arr) {
			for (short n : arr) {
				out.add(Short.toString(n));
			}
			return;
		}
		if (v instanceof byte[] arr) {
			for (byte n : arr) {
				out.add(Byte.toString(n));
			}
			return;
		}
		if (v instanceof double[] arr) {
			for (double n : arr) {
				out.add(Double.toString(n));
			}
			return;
		}
		if (v instanceof float[] arr) {
			for (float n : arr) {
				out.add(Float.toString(n));
			}
			return;
		}
		if (v instanceof boolean[] arr) {
			for (boolean n : arr) {
				out.add(Boolean.toString(n));
			}
			return;
		}
		appendOneDistributorIdSegmentFromScalar(v, out);
	}

	private static void appendOneDistributorIdSegmentFromScalar(Object o, List<String> out) {
		if (o == null) {
			return;
		}
		if (o instanceof String s) {
			String t = s.trim();
			if (!t.isEmpty()) {
				out.add(t);
			}
			return;
		}
		if (o instanceof Number n) {
			out.add(n.toString());
			return;
		}
		if (o instanceof Boolean b) {
			out.add(Boolean.toString(b));
			return;
		}
		String t = o.toString().trim();
		if (!t.isEmpty()) {
			out.add(t);
		}
	}

	@Operation(
			summary = "获取门店列表背景图",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → 200 嵌入 403；company_id 非数值 → 500。"
							+ "无入参（仅 JWT）。**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 background_url（String）。"
							+ "来源 Redis distributor_list_background:{companyId}（空/字面 null → 空串，否则 trim）。"
							+ "只读无副作用（ShopLogInterceptor 跳过 GET）；本方法无 @Activated。",
			operationId = "distribution.list.background.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 background_url（未设置 → 空串）。"
								+ "公司不存在/禁用也走 HTTP 200：Dingo data.status_code=403（未激活或者被禁止登入）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionListBackgroundGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "未设置背景图（background_url 空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"background_url\":\"\"}}"),
									@ExampleObject(
											name = "success-url",
											summary = "已设置背景图",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"background_url\":\"https://cdn.example.com/bg.png\"}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/禁用（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/禁用走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/distributor/list/background", name = "获取门店列表背景图")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorListBackground(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		String backgroundUrl = distributorListBackgroundRedisService.getBackgroundUrl(companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("background_url", backgroundUrl)));
	}

	@Operation(
			summary = "保存门店列表背景图",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → 200 嵌入 403；company_id 非数值 → 500。"
							+ "background_url **双通道**：query @RequestParam 优先（非空白），否则 body background_url（操作级 requestBody 声明，@FlexibleBody 参数 hidden）；"
							+ "空白 → BadRequestException「背景图URL不能为空」→ badRequest=DINGO_422 → 200 嵌入 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 status（Boolean 恒 true）+ background_url（trim 后回显）。"
							+ "副作用：写 Redis distributor_list_background:{companyId}；setBackgroundUrl 返回 false → ResourceException「背景图保存失败」→ 200 嵌入 422（防御分支）。"
							+ "本方法无 @Activated。",
			operationId = "distribution.list.background.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存背景图入参（@FlexibleBody；background_url 必填，亦可经同名 query 传入，query 优先）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionListBackgroundSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"background_url\":\"https://cdn.example.com/bg.png\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 status=true + background_url（trim 回显）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（背景图URL不能为空 / 背景图保存失败）/ 403（未激活或者被禁止登入）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionListBackgroundSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true + background_url 回显）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"background_url\":\"https://cdn.example.com/bg.png\"}}"),
									@ExampleObject(
											name = "fail-url",
											summary = "background_url 空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"背景图URL不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/禁用（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/禁用走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/distributor/list/background", name = "保存门店列表背景图")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveDistributorListBackground(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "background_url",
							required = true,
							description = "背景图 URL（query 优先于 body；空白 → 200 嵌入 422「背景图URL不能为空」）",
							example = "https://cdn.example.com/bg.png",
							schema = @Schema(type = "string"))
					@RequestParam(value = "background_url", required = false) String backgroundUrlParam) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String backgroundUrl = resolveBackgroundUrl(merged, backgroundUrlParam);
		if (!StringUtils.hasText(backgroundUrl)) {
			throw new BadRequestException("背景图URL不能为空");
		}
		backgroundUrl = backgroundUrl.trim();
		if (!distributorListBackgroundRedisService.setBackgroundUrl(companyId, backgroundUrl)) {
			throw new ResourceException("背景图保存失败");
		}
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		data.put("background_url", backgroundUrl);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String resolveBackgroundUrl(Map<String, Object> merged, String backgroundUrlParam) {
		if (StringUtils.hasText(backgroundUrlParam)) {
			return backgroundUrlParam;
		}
		Object v = merged.get("background_url");
		return v == null ? null : String.valueOf(v);
	}

	@Operation(
			summary = "保存距离配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 非数值 → 500。公司未激活/禁用 → 200 嵌入 403；路由权限（distribution.distance.save）失败 → 403/422 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "distance 可选（null → 0；非数值/空/超 int 范围 → 嵌入 422 distance 参数无效）；"
							+ "distributor_id/distributorIds 可选作用域（staff 受 JWT distributor_ids 限制，无可操作店铺 → 嵌入 422）；"
							+ "company_id≤0 → 嵌入 422 company_id 无效；merchant 的 merchant_id 无效 → 嵌入 422 merchant_id 无效。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 distance（回显整数或小数 String）。"
							+ "副作用：按 company_id/merchant/店铺作用域批量更新配送距离。badRequest=DINGO_422（失败均嵌入，无真实 400）。"
							+ "@Activated(distribution.distance.save) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.distance.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DistributionDistanceSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set",
															summary = "保存距离配置（distance/作用域可选）",
															value = "{\"distance\":5,\"distributor_id\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 distance。"
								+ "失败也走 HTTP 200：data.status_code=422（distance 参数无效 / company_id 无效 /"
								+ " merchant_id 无效 / 无可操作的店铺 / 帐号没有绑定角色，请联系管理员添加）/"
								+ " 403（未激活・未激活或者被禁止登入・您没有此操作的权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionDistanceSetSuccessEnvelopeDoc.class,
													DistributionDistanceSetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 恒 distance）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distance\":5}}"),
									@ExampleObject(
											name = "fail-distance",
											summary = "distance 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"distance 参数无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.distance.save】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.distance.save")
	@PostMapping(value = "/distribution/setdistance", name = "保存距离配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> setDistance(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTION_DISTANCE_SAVE);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		DeliveryDistanceWriteParsed parsed = parseDeliveryDistanceForWrite(merged.get("distance"));
		distributorDeliveryDistanceUpdateService.setDistance(user, merged, parsed.forDb());
		return ResponseEntity.ok(ApiResult.ok(Map.of("distance", parsed.echoInData())));
	}

	/** 兼容风格响应体：HTTP 200 + {@code {"data":{"message","status_code"}}}（不使用 ApiResult 包装）。 */
	private static ResponseEntity<?> defaultSetDistributorDingoStyle(int statusCode, String message) {
		Map<String, Object> inner = new LinkedHashMap<>();
		inner.put("message", message);
		inner.put("status_code", statusCode);
		Map<String, Object> bodyOnlyData = new LinkedHashMap<>();
		bodyOnlyData.put("data", inner);
		return ResponseEntity.ok(bodyOnlyData);
	}
}
