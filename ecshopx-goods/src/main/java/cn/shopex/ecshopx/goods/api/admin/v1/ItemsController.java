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
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsBatchApproveStatusService;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsByCouponService;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsCreateParamValidator;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsCreateRequestGate;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsDetailFacadeService;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsListFacadeService;
import cn.shopex.ecshopx.goods.service.items.ItemsAuditUpdateService;
import cn.shopex.ecshopx.goods.service.items.ItemsCreateOrchestrator;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsUpdateTiming;
import cn.shopex.ecshopx.goods.service.items.ItemsUpdateOrchestrator;
import cn.shopex.ecshopx.goods.service.ItemsAttributesCreateService;
import cn.shopex.ecshopx.goods.service.ItemsCommissionSaveService;
import cn.shopex.ecshopx.goods.service.items.ItemsDeleteOrchestrator;
import cn.shopex.ecshopx.goods.service.items.PlatformItemsDeleteService;
import cn.shopex.ecshopx.goods.service.items.ItemsIsGiftBatchUpdateService;
import cn.shopex.ecshopx.goods.service.items.ItemsMedicineService;
import cn.shopex.ecshopx.goods.service.items.ItemsRebateConfUpdateService;
import cn.shopex.ecshopx.goods.service.items.ItemsRelCatsWriteService;
import cn.shopex.ecshopx.goods.service.items.ItemsSortUpdateService;
import cn.shopex.ecshopx.goods.service.items.ItemWarningStoreWriteService;
import cn.shopex.ecshopx.goods.service.items.ItemsBatchStoreRequestParser;
import cn.shopex.ecshopx.goods.service.items.ItemsPriceStoreStatusWriteService;
import cn.shopex.ecshopx.goods.service.items.DistributionGoodsWxaCodeStreamService;
import cn.shopex.ecshopx.goods.service.items.ItemsBatchUpdateStoreOrchestrator;
import cn.shopex.ecshopx.goods.service.items.ItemStoreBatchRow;
import cn.shopex.ecshopx.goods.service.items.ItemsTemplateWriteService;
import cn.shopex.ecshopx.goods.service.keywords.GoodsKeywordsQueryService;
import cn.shopex.ecshopx.goods.service.keywords.GoodsKeywordsWriteService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsByCouponPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsByCouponSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCommissionRatioSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCommissionRatioSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCommissionRatioSetBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCommissionRatioSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsDistributionWxaCodeStreamActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsAuditBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsAuditPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsAuditSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsCategorySetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsCategorySetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsCategorySetBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsCategorySetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsCreateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsCreatePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDeletePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDeleteResponseActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDeleteResponseBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDeleteResponsePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDeleteResponseSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDeleteResponseValidationFailDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDeleteValidationFailDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDetailPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsIsgiftUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsIsgiftUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsIsgiftUpdateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsIsgiftUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsListPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsOnsaleListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsOnsaleListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsOnsaleListPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsOnsaleListRowDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsOnsaleListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsParamsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsParamsCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsParamsCreateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsParamsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsPriceStoreUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsPriceStoreUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsPriceStoreUpdateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsPriceStoreUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsSortSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsSortSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsSortSetBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsSortSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsStatusUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsStatusUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsStatusUpdateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsStatusUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsStoreUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsStoreUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsStoreUpdateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsStoreUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsTemplateSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsTemplateSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsTemplateSetBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsTemplateSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsUpdateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsWarningStoreSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsWarningStoreSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsWarningStoreSetBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsWarningStoreSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsDetailEmptyEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsListPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsSetBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsKeywordsSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMedicineSyncActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMedicineSyncBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMedicineSyncBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMedicineSyncSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRebateConfSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRebateConfSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRebateConfSaveBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsRebateConfSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSkuListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSkuListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSkuListPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsSkuListSuccessEnvelopeDoc;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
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

@AdminAuth
@ShopLog
@Tag(name = "管理端-商品管理", description = "商品创建/更新/审核/删除/列表/详情与批量操作（goods items）")
@RestController("goodsAdminV1Items")
@RequestMapping("/api/v1/goods")
public class ItemsController {

	private final ItemsCreateOrchestrator itemsCreateOrchestrator;
	private final ItemsUpdateOrchestrator itemsUpdateOrchestrator;
	private final GoodsItemsCreateRequestGate goodsItemsCreateRequestGate;
	private final cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigSaveService goodsPresaleConfigSaveService;
	private final cn.shopex.ecshopx.goods.repository.ItemsRepository itemsRepositoryForPresale;
	private final cn.shopex.ecshopx.goods.service.presale.GoodsPresaleEmbedGoodsIdResolver goodsPresaleEmbedGoodsIdResolver;
	private final cn.shopex.ecshopx.goods.service.presale.GoodsPresaleDisplayService goodsPresaleDisplayService;
	private final cn.shopex.ecshopx.goods.service.presale.GoodsPresaleStockService goodsPresaleStockService;
	private final cn.shopex.ecshopx.goods.service.presale.GoodsPresaleAdminDetailEnricher goodsPresaleAdminDetailEnricher;

	private final ItemsAuditUpdateService itemsAuditUpdateService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;
	private final GoodsItemsListFacadeService goodsItemsListFacadeService;
	private final GoodsItemsDetailFacadeService goodsItemsDetailFacadeService;
	private final CompanysActivationService companysActivationService;
	private final ItemsDeleteOrchestrator itemsDeleteOrchestrator;
	private final PlatformItemsDeleteService platformItemsDeleteService;
	private final ItemsAttributesCreateService itemsAttributesCreateService;
	private final GoodsKeywordsWriteService goodsKeywordsWriteService;
	private final GoodsKeywordsQueryService goodsKeywordsQueryService;
	private final ItemsMedicineService itemsMedicineService;
	private final ItemsRebateConfUpdateService itemsRebateConfUpdateService;
	private final ItemsRelCatsWriteService itemsRelCatsWriteService;
	private final ItemsSortUpdateService itemsSortUpdateService;
	private final ItemsTemplateWriteService itemsTemplateWriteService;
	private final ItemsCommissionSaveService itemsCommissionSaveService;
	private final ItemWarningStoreWriteService itemWarningStoreWriteService;
	private final ItemsIsGiftBatchUpdateService itemsIsGiftBatchUpdateService;
	private final GoodsItemsBatchApproveStatusService goodsItemsBatchApproveStatusService;
	private final ItemsBatchStoreRequestParser itemsBatchStoreRequestParser;
	private final ItemsBatchUpdateStoreOrchestrator itemsBatchUpdateStoreOrchestrator;
	private final ItemsPriceStoreStatusWriteService itemsPriceStoreStatusWriteService;
	private final DistributionGoodsWxaCodeStreamService distributionGoodsWxaCodeStreamService;
	private final GoodsItemsByCouponService goodsItemsByCouponService;
	private final LangueProperties langueProperties;

	private static final String KEYWORDS_VALIDATION_MSG = "参数必填.";

	public ItemsController(
			ItemsCreateOrchestrator itemsCreateOrchestrator,
			ItemsUpdateOrchestrator itemsUpdateOrchestrator,
			GoodsItemsCreateRequestGate goodsItemsCreateRequestGate,
			cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigSaveService goodsPresaleConfigSaveService,
			cn.shopex.ecshopx.goods.service.presale.GoodsPresaleDisplayService goodsPresaleDisplayService,
			cn.shopex.ecshopx.goods.service.presale.GoodsPresaleStockService goodsPresaleStockService,
			cn.shopex.ecshopx.goods.service.presale.GoodsPresaleAdminDetailEnricher goodsPresaleAdminDetailEnricher,
			cn.shopex.ecshopx.goods.repository.ItemsRepository itemsRepositoryForPresale,
			cn.shopex.ecshopx.goods.service.presale.GoodsPresaleEmbedGoodsIdResolver goodsPresaleEmbedGoodsIdResolver,
			ItemsAuditUpdateService itemsAuditUpdateService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper,
			GoodsItemsListFacadeService goodsItemsListFacadeService,
			GoodsItemsDetailFacadeService goodsItemsDetailFacadeService,
			CompanysActivationService companysActivationService,
			ItemsDeleteOrchestrator itemsDeleteOrchestrator,
			PlatformItemsDeleteService platformItemsDeleteService,
			ItemsAttributesCreateService itemsAttributesCreateService,
			GoodsKeywordsWriteService goodsKeywordsWriteService,
			GoodsKeywordsQueryService goodsKeywordsQueryService,
			ItemsMedicineService itemsMedicineService,
			ItemsRebateConfUpdateService itemsRebateConfUpdateService,
			ItemsRelCatsWriteService itemsRelCatsWriteService,
			ItemsSortUpdateService itemsSortUpdateService,
			ItemsTemplateWriteService itemsTemplateWriteService,
			ItemsCommissionSaveService itemsCommissionSaveService,
			ItemWarningStoreWriteService itemWarningStoreWriteService,
			ItemsIsGiftBatchUpdateService itemsIsGiftBatchUpdateService,
			GoodsItemsBatchApproveStatusService goodsItemsBatchApproveStatusService,
			ItemsBatchStoreRequestParser itemsBatchStoreRequestParser,
			ItemsBatchUpdateStoreOrchestrator itemsBatchUpdateStoreOrchestrator,
			ItemsPriceStoreStatusWriteService itemsPriceStoreStatusWriteService,
			DistributionGoodsWxaCodeStreamService distributionGoodsWxaCodeStreamService,
			GoodsItemsByCouponService goodsItemsByCouponService,
			LangueProperties langueProperties) {
		this.itemsCreateOrchestrator = itemsCreateOrchestrator;
		this.itemsUpdateOrchestrator = itemsUpdateOrchestrator;
		this.goodsItemsCreateRequestGate = goodsItemsCreateRequestGate;
		this.goodsPresaleConfigSaveService = goodsPresaleConfigSaveService;
		this.itemsRepositoryForPresale = itemsRepositoryForPresale;
		this.goodsPresaleEmbedGoodsIdResolver = goodsPresaleEmbedGoodsIdResolver;
		this.goodsPresaleDisplayService = goodsPresaleDisplayService;
		this.goodsPresaleStockService = goodsPresaleStockService;
		this.goodsPresaleAdminDetailEnricher = goodsPresaleAdminDetailEnricher;
		this.itemsAuditUpdateService = itemsAuditUpdateService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
		this.goodsItemsListFacadeService = goodsItemsListFacadeService;
		this.goodsItemsDetailFacadeService = goodsItemsDetailFacadeService;
		this.companysActivationService = companysActivationService;
		this.itemsDeleteOrchestrator = itemsDeleteOrchestrator;
		this.platformItemsDeleteService = platformItemsDeleteService;
		this.itemsAttributesCreateService = itemsAttributesCreateService;
		this.goodsKeywordsWriteService = goodsKeywordsWriteService;
		this.goodsKeywordsQueryService = goodsKeywordsQueryService;
		this.itemsMedicineService = itemsMedicineService;
		this.itemsRebateConfUpdateService = itemsRebateConfUpdateService;
		this.itemsRelCatsWriteService = itemsRelCatsWriteService;
		this.itemsSortUpdateService = itemsSortUpdateService;
		this.itemsTemplateWriteService = itemsTemplateWriteService;
		this.itemsCommissionSaveService = itemsCommissionSaveService;
		this.itemWarningStoreWriteService = itemWarningStoreWriteService;
		this.itemsIsGiftBatchUpdateService = itemsIsGiftBatchUpdateService;
		this.goodsItemsBatchApproveStatusService = goodsItemsBatchApproveStatusService;
		this.itemsBatchStoreRequestParser = itemsBatchStoreRequestParser;
		this.itemsBatchUpdateStoreOrchestrator = itemsBatchUpdateStoreOrchestrator;
		this.itemsPriceStoreStatusWriteService = itemsPriceStoreStatusWriteService;
		this.distributionGoodsWxaCodeStreamService = distributionGoodsWxaCodeStreamService;
		this.goodsItemsByCouponService = goodsItemsByCouponService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "佣金费率",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "goods_id：null/空白 → 0；数字/数字串（非数字 → 包装 422「goods_id 无效」；**无 >0 校验、无商品存在性校验**）。"
							+ "commission_ratio：百分比，null/空白 → 0；允许 0–100（边界含；<0 或 >100 → 包装 422「佣金比例必须大于0小于100」）；"
							+ "非数字 → 包装 422「commission_ratio 格式错误」；保留两位小数 HALF_UP ×100 后以 commission_type=\"1\"（比例）存储。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "upsert 更新行数 0 → 包装 422「未查询到更新数据」；@Activated(goods.items.set_commission_ratio) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：items_commission 按 company_id+rel_id(goods_id)+type=goods upsert（commission_conf={\"commission\":scaled}）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.items.set_commission_ratio",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "佣金费率入参（@FlexibleBody；goods_id/commission_ratio；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsCommissionRatioSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "percent",
														summary = "设置 10% 佣金",
														value = "{\"goods_id\":11,\"commission_ratio\":\"10.00\"}"),
												@ExampleObject(
														name = "zero",
														summary = "清零佣金（缺省亦 0）",
														value = "{\"goods_id\":11,\"commission_ratio\":0}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsCommissionRatioSetSuccessEnvelopeDoc.class,
													GoodsCommissionRatioSetBizFailEnvelopeDoc.class,
													GoodsCommissionRatioSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-goods-id",
											summary = "goods_id 非数字（包装 422）",
											value = "{\"data\":{\"message\":\"goods_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-ratio-format",
											summary = "commission_ratio 非数字（包装 422）",
											value = "{\"data\":{\"message\":\"commission_ratio 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-ratio-range",
											summary = "佣金比例越界（包装 422）",
											value = "{\"data\":{\"message\":\"佣金比例必须大于0小于100\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.items.set_commission_ratio】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.items.set_commission_ratio")
	@PostMapping(value = "/set_commission_ratio", name = "佣金费率")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> setCommissionRatio(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		long companyId = readRequiredLong(ud, "company_id");
		long goodsId = parseGoodsIdForSetCommissionRatio(merged.get("goods_id"));
		BigDecimal commissionRatio = parseCommissionRatioForSetCommissionRatio(merged.get("commission_ratio"));
		if (commissionRatio.compareTo(BigDecimal.ZERO) < 0
				|| commissionRatio.compareTo(new BigDecimal("100")) > 0) {
			throw new BadRequestException("佣金比例必须大于0小于100");
		}
		BigDecimal scaled = commissionRatio.setScale(2, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
		itemsCommissionSaveService.saveSpuCommissionRatioFromPercentScaled(companyId, goodsId, scaled);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "商品审核",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "前置 gate（validateBeforeAudit）：operator_type 空白 → 真实 400「operator_type 不能为空」；"
							+ "审核路由权限 → 真实 403「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」；"
							+ "company_id 缺失/≤0 → 403「未激活」；公司禁用 → 403「未激活或者被禁止登入」（salesperson 来源跳过激活检查，"
							+ "salesperson_workwechat 来源跳过路由权限）；distributor 无店铺列表 → 403「权限信息有误」；选店不在允许列表 → 403「您没有权限管理此店铺」。"
							+ "company_id/operator_id 经 readRequiredLong（缺失/非数字 → 真实 400「company_id 缺失或无效」/「operator_id 缺失或无效」）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：JSON 时 query/form + body 合并（body 覆盖），非 JSON 取 form 映射；"
							+ "operator_type 由 JWT 注入覆盖。audit_status/audit_reason 原样写入（可 null；库值枚举 submitting/approved/processing/rejected，代码不校验）。"
							+ "**goods_id 四分支**：数字/数字串 → 单商品；非空数组 → IN 批量；null/空白 → 仅更新 goods_id IS NULL 的行；"
							+ "**空数组 → 本公司全部商品（无 goods_id 条件，慎用）**；非数字串 → NumberFormatException → 真实 500。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（无行数检查）。"
							+ "副作用：UPDATE items 审核字段 + updated；搜索索引异步 upsert 扇出；写操作员日志（operator_name=商品审核）。"
							+ "@Activated(goods.items.audit) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.items.audit】」/「未激活」）。",
			operationId = "goods.items.audit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "商品审核入参（@FlexibleBody；audit_status/audit_reason/goods_id 均可选；goods_id 缺省/空数组语义见字段说明；JSON 时同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsAuditBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "single",
														summary = "单商品审核通过",
														value = "{\"goods_id\":1001,\"audit_status\":\"approved\",\"audit_reason\":\"资料齐全\"}"),
												@ExampleObject(
														name = "batch",
														summary = "批量审核拒绝",
														value = "{\"goods_id\":[1001,1002],\"audit_status\":\"rejected\",\"audit_reason\":\"图片不合规\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（无匹配行也 true）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsAuditSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "审核成功（data.status=true）",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——company_id 缺失或无效 / operator_id 缺失或无效 / operator_type 不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsAuditPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-company",
												value = "{\"code\":400,\"msg\":\"company_id 缺失或无效\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsAuditPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（gate 校验，无 Dingo 包装）：标准 ApiResult（无 data）——未激活 / 未激活或者被禁止登入 /"
								+ " 权限信息有误 / 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsAuditPlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-permission",
											value = "{\"code\":403,\"msg\":\"您没有此操作的权限\"}"),
									@ExampleObject(
											name = "fail-inactive",
											value = "{\"code\":403,\"msg\":\"未激活或者被禁止登入\"}")
								})),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：@Activated(goods.items.audit) 失败的 ResourceException 走默认分支 →"
								+ " 标准 ApiResult（无 data），msg 如「您没有操作权限【goods.items.audit】」/「未激活」（嵌入 500+业务码不体现）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsAuditPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.items.audit】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；goods_id 非数字串（NumberFormatException）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.items.audit")
	@PutMapping(value = "/audit/items", name = "商品审核")
	public ResponseEntity<ApiResult<Map<String, Object>>> auditItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		goodsItemsCreateRequestGate.validateBeforeAudit(request, merged);
		long companyId = readRequiredLong(ud, "company_id");
		itemsAuditUpdateService.auditItems(companyId, merged);

		long operatorId = readRequiredLong(ud, "operator_id");
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/goods/audit/items");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "商品审核");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "添加商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」。"
							+ "**本方法无 @DingoResponse（类级亦无）：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form + body 合并（body 覆盖；Activated 选店 distributor_id 注入）。"
							+ "控制器强制：company_id/operator_id/merchant_id/operator_type 取自 JWT；supplier_id=0（supplier 操作员=operator_id）；item_id 移除（恒新建）；"
							+ "origincountry_id/taxstrategy_id/taxation_num 缺省 0；audit_status supplier→submitting（除非 processing）/其余→approved（店铺/门店商品审核→processing）。"
							+ "前置门（GoodsItemsCreateRequestGate）：operator_type 空 → 400；company_id 缺失/≤0 → 403「未激活」；公司禁用 → 403「未激活或者被禁止登入」；"
							+ "distributor 无 distributor_ids → 403「权限信息有误」；越权选店 → 403「您没有权限管理此店铺」；"
							+ "菜单权限（check-superadmin-permission 开启时）→ 403「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」。"
							+ "参数校验（400）：item_name/pics/sort 必填；consume_type every/all/notconsume；normal 需 templates_id/brand_id/分类（supplier 需 audit_status）；"
							+ "other_product_materials ≤20 项且 url 必填。"
							+ "业务校验（422）：approve_status 四值；非赠品 price>0；金额元转分格式；normal store 0..999999999；rebate≥0；delivery_time 非负整数天；"
							+ "分类/主类目/品牌/规格/参数/运费模板存在性；item_bn 重复；多规格 spec_items 非空；services type_labels 必填；"
							+ "赠品活动守卫「无法被设置为赠品」；拼团活动价/会员价高于售价守卫。"
							+ "nospec=false/0 → 多规格（spec_items）；否则单规格。金额键元转分；item_bn/goods_bn 空自动生成 KC/PC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：INSERT items + 条码/库存/规格关系 + 分类/品牌/参数关联 + 多语言 + 药品 + 默认标记；提交后派发事件/店铺同步/搜索索引；写操作员日志。"
							+ "@Activated(goods.items.create) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.items.create】」/「未激活」）。",
			operationId = "goods.items.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "添加商品入参（@FlexibleBody；item_name/pics/sort 必填；normal 另需 templates_id/brand_id/分类；多规格用 spec_items）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-single-normal",
														summary = "单规格普通商品",
														value =
																"{\"item_name\":\"口罩\",\"item_type\":\"normal\",\"pics\":[\"https://img/1.jpg\"],"
																		+ "\"sort\":1,\"templates_id\":1,\"brand_id\":1,\"item_main_cat_id\":1,"
																		+ "\"item_category\":[10],\"approve_status\":\"onsale\",\"price\":100,\"store\":100}"),
												@ExampleObject(
														name = "body-multi-spec",
														summary = "多规格（nospec=false + spec_items）",
														value =
																"{\"item_name\":\"服装\",\"item_type\":\"normal\",\"pics\":[\"https://img/1.jpg\"],"
																		+ "\"sort\":1,\"templates_id\":1,\"brand_id\":1,\"nospec\":false,"
																		+ "\"spec_items\":[{\"approve_status\":\"onsale\",\"price\":100,\"store\":10,"
																		+ "\"item_spec\":[{\"spec_id\":1,\"spec_value_id\":2}]}]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsCreateSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "创建成功",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——商品名称必填 / 核销类型参数不正确 / 请上传商品图片 / 排序值必须为整数 /"
								+ " 运费模板必填 / 请选择品牌 / 请选择销售分类 / 审核状态不能为空 / operator_type 不能为空 / 其他产品资料格式不正确 /"
								+ " 其他产品资料最多上传20个文件 / 其他产品资料文件地址不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsCreatePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-name",
											value = "{\"code\":400,\"msg\":\"商品名称必填\"}"),
									@ExampleObject(
											name = "fail-pics",
											value = "{\"code\":400,\"msg\":\"请上传商品图片\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsCreatePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（无 Dingo 包装）：标准 ApiResult（无 data）——未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 /"
								+ " 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsCreatePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-inactive",
											value = "{\"code\":403,\"msg\":\"未激活\"}"),
									@ExampleObject(
											name = "fail-shop",
											value = "{\"code\":403,\"msg\":\"您没有权限管理此店铺\"}")
								})),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——请填写正确的规格数据 / 请选择正确的商品状态 / 非赠品商品销售价必须大于0 /"
								+ " 价格格式错误：{值} / 数值格式错误：{值} / 库存为0-999999999的整数 / 请输入正确的分销佣金 / 发货时间格式错误，请填写非负整数天数（如 2） /"
								+ " 选中的分类不存在 或 错误 / 您选中的主类目不存在 / 您选中的品牌不存在 / 您选中的规格不存在 / 您选中的规格值不存在 /"
								+ " 您选中的参数不存在 / 您选中的参数值不存在 / 您选中的运费模板不存在 / SKU编码重复: {bn} / SKU编码不能重复: {bn} / 该货号商品已存在: {bn} /"
								+ " 无法被设置为赠品 / 请选择商品内容 / 缺少参数数值属性ID / 拼团名称【{名}】的活动价格大于商品价格，请检查后再提交！ / 商品会员价大于销售价，请检查后再提交！；"
								+ "@Activated(goods.items.create) 失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsCreatePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-spec",
											value = "{\"code\":422,\"msg\":\"请填写正确的规格数据\"}"),
									@ExampleObject(
											name = "fail-price",
											value = "{\"code\":422,\"msg\":\"非赠品商品销售价必须大于0\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.items.create】\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；未捕获数值解析异常等也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.items.create")
	@PostMapping(value = "/items", name = "添加商品")
	@org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
	public ResponseEntity<ApiResult<Map<String, Object>>> createItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		if (!merged.containsKey("origincountry_id")) {
			merged.put("origincountry_id", 0);
		}
		if (!merged.containsKey("taxstrategy_id")) {
			merged.put("taxstrategy_id", 0);
		}
		if (!merged.containsKey("taxation_num")) {
			merged.put("taxation_num", 0);
		}
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		goodsItemsCreateRequestGate.validateBeforeCreate(request, merged);
		GoodsItemsCreateParamValidator.validate(merged);

		long companyId = readRequiredLong(ud, "company_id");
		long operatorId = readRequiredLong(ud, "operator_id");
		merged.put("company_id", companyId);
		merged.put("merchant_id", ud.get("merchant_id"));
		merged.put("supplier_id", 0L);
		merged.remove("item_id");
		String op = merged.get("operator_type") != null ? merged.get("operator_type").toString() : "";
		if ("supplier".equals(op)) {
			merged.put("supplier_id", operatorId);
			Object audit = merged.get("audit_status");
			if (audit == null || !"processing".equals(audit.toString())) {
				merged.put("audit_status", "submitting");
			}
		} else {
			merged.put("audit_status", "approved");
		}

		long createdGoodsId = itemsCreateOrchestrator.createItems(merged);
		// F-201/F-211（ECX-10653）：预售配置随商品保存嵌入（契约 S1），同编排事务语义
		savePresaleIfNeeded(ud, merged, createdGoodsId);

		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/goods/items");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "添加商品");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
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

	private static long readRequiredLong(Map<?, ?> ud, String key) {
		Object v = ud.get(key);
		if (v == null) {
			throw new BadRequestException(key + " 缺失或无效");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException(key + " 缺失或无效");
		}
	}

	private static long parseGoodsIdForSetCommissionRatio(Object g) {
		if (g == null) {
			return 0L;
		}
		if (g instanceof Number n) {
			return n.longValue();
		}
		String gs = g.toString().trim();
		if (!StringUtils.hasText(gs)) {
			return 0L;
		}
		try {
			return Long.parseLong(gs);
		} catch (NumberFormatException e) {
			throw new BadRequestException("goods_id 无效");
		}
	}

	private static BigDecimal parseCommissionRatioForSetCommissionRatio(Object cr) {
		if (cr == null) {
			return BigDecimal.ZERO;
		}
		if (cr instanceof Number n) {
			return BigDecimal.valueOf(n.doubleValue());
		}
		String s = cr.toString().trim();
		if (!StringUtils.hasText(s)) {
			return BigDecimal.ZERO;
		}
		try {
			return new BigDecimal(s);
		} catch (NumberFormatException e) {
			throw new BadRequestException("commission_ratio 格式错误");
		}
	}

	private static long parseDistributorIdForWarningStore(Map<String, Object> merged) {
		if (!merged.containsKey("distributor_id")) {
			return 0L;
		}
		Object v = merged.get("distributor_id");
		if (v == null) {
			return 0L;
		}
		if (v instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return 0L;
			}
			try {
				return Long.parseLong(t);
			} catch (NumberFormatException e) {
				throw new BadRequestException("distributor_id 格式无效");
			}
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		throw new BadRequestException("distributor_id 格式无效");
	}

	private static int parseRequiredStoreForSetItemWarningStore(Object storeRaw) {
		String msg = "预警库存最少为1";
		if (storeRaw == null) {
			throw new BadRequestException(msg);
		}
		if (storeRaw instanceof BigDecimal bd) {
			long sv;
			try {
				sv = bd.longValueExact();
			} catch (ArithmeticException e) {
				throw new BadRequestException(msg);
			}
			if (sv < 1L || sv > Integer.MAX_VALUE) {
				throw new BadRequestException(msg);
			}
			return (int) sv;
		}
		if (storeRaw instanceof Number n) {
			long sv = n.longValue();
			if (sv < 1L || sv > (long) Integer.MAX_VALUE) {
				throw new BadRequestException(msg);
			}
			if (n instanceof Double d && d != sv) {
				throw new BadRequestException(msg);
			}
			if (n instanceof Float f && f != sv) {
				throw new BadRequestException(msg);
			}
			return (int) sv;
		}
		if (storeRaw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				throw new BadRequestException(msg);
			}
			long v;
			try {
				v = Long.parseLong(t);
			} catch (NumberFormatException e) {
				throw new BadRequestException(msg);
			}
			if (v < 1L || v > Integer.MAX_VALUE) {
				throw new BadRequestException(msg);
			}
			return (int) v;
		}
		throw new BadRequestException(msg);
	}

	private static int parseRequiredSort(Object sortRaw) {
		if (sortRaw == null) {
			throw new BadRequestException("请填写排序编号");
		}
		if (sortRaw instanceof Number n) {
			long sv = n.longValue();
			if (sv != (long) (int) sv || sv < 0) {
				throw new BadRequestException("请填写排序编号");
			}
			if (n instanceof Double d && d != sv) {
				throw new BadRequestException("请填写排序编号");
			}
			if (n instanceof Float f && f != sv) {
				throw new BadRequestException("请填写排序编号");
			}
			return (int) sv;
		}
		if (sortRaw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				throw new BadRequestException("请填写排序编号");
			}
			long v;
			try {
				v = Long.parseLong(t);
			} catch (NumberFormatException e) {
				throw new BadRequestException("请填写排序编号");
			}
			if (v < 0 || v > (long) Integer.MAX_VALUE) {
				throw new BadRequestException("请填写排序编号");
			}
			return (int) v;
		}
		throw new BadRequestException("请填写排序编号");
	}

	/**
	 * 前端批量赠品提交形如 {@code Object.assign({}, ids)} → {@code {"0":8472}}；
	 * 亦兼容标量 / JSON 数组，与 PHP {@code $input_data['item_id']} 一致（按 goods_id 使用）。
	 */
	static List<Long> parseRequiredGoodsIdsForIsGiftUpdate(Object raw) {
		if (raw == null) {
			throw new BadRequestException("未指定商品");
		}
		List<Object> elements = new ArrayList<>();
		if (raw instanceof Number || raw instanceof String) {
			elements.add(raw);
		} else if (raw instanceof Collection<?> col) {
			elements.addAll(col);
		} else if (raw instanceof Map<?, ?> map) {
			elements.addAll(map.values());
		} else if (raw instanceof Object[] arr) {
			Collections.addAll(elements, arr);
		} else {
			throw new BadRequestException("商品id无效");
		}
		if (elements.isEmpty()) {
			throw new BadRequestException("未指定商品");
		}
		List<Long> out = new ArrayList<>(elements.size());
		for (Object el : elements) {
			if (el == null) {
				throw new BadRequestException("商品id无效");
			}
			if (el instanceof Number n) {
				out.add(n.longValue());
				continue;
			}
			String s = el.toString().trim();
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException("商品id无效");
			}
			try {
				out.add(Long.parseLong(s));
			} catch (NumberFormatException e) {
				throw new BadRequestException("商品id无效");
			}
		}
		return out;
	}

	private static List<Long> parseRequiredGoodsIdList(Object raw) {
		if (raw == null) {
			throw new BadRequestException("请选择要同步的商品");
		}
		if (raw instanceof String s) {
			if (!StringUtils.hasText(s.trim())) {
				throw new BadRequestException("请选择要同步的商品");
			}
			String[] parts = s.split(",");
			List<Long> out = new ArrayList<>();
			for (String part : parts) {
				String t = part.trim();
				if (t.isEmpty()) {
					continue;
				}
				try {
					out.add(Long.parseLong(t));
				} catch (NumberFormatException e) {
					throw new BadRequestException("goods_id 格式错误");
				}
			}
			if (out.isEmpty()) {
				throw new BadRequestException("请选择要同步的商品");
			}
			return out;
		}
		if (raw instanceof Number n) {
			return List.of(n.longValue());
		}
		if (raw instanceof Collection<?> col) {
			if (col.isEmpty()) {
				throw new BadRequestException("请选择要同步的商品");
			}
			List<Long> out = new ArrayList<>();
			for (Object el : col) {
				try {
					if (el instanceof Number num) {
						out.add(num.longValue());
					} else if (el != null && StringUtils.hasText(el.toString().trim())) {
						out.add(Long.parseLong(el.toString().trim()));
					} else {
						throw new BadRequestException("goods_id 格式错误");
					}
				} catch (NumberFormatException e) {
					throw new BadRequestException("goods_id 格式错误");
				}
			}
			if (out.isEmpty()) {
				throw new BadRequestException("请选择要同步的商品");
			}
			return out;
		}
		if (raw instanceof Object[] arr) {
			if (arr.length == 0) {
				throw new BadRequestException("请选择要同步的商品");
			}
			List<Long> out = new ArrayList<>();
			for (Object el : arr) {
				try {
					if (el instanceof Number num) {
						out.add(num.longValue());
					} else if (el != null && StringUtils.hasText(el.toString().trim())) {
						out.add(Long.parseLong(el.toString().trim()));
					} else {
						throw new BadRequestException("goods_id 格式错误");
					}
				} catch (NumberFormatException e) {
					throw new BadRequestException("goods_id 格式错误");
				}
			}
			if (out.isEmpty()) {
				throw new BadRequestException("请选择要同步的商品");
			}
			return out;
		}
		throw new BadRequestException("goods_id 格式错误");
	}

	private static List<Long> parseRequiredItemOrCategoryIdsForSetItemsCategory(Object raw) {
		if (raw == null) {
			throw new BadRequestException("请选择商品和分类的数据");
		}
		if (raw instanceof Number n) {
			return List.of(n.longValue());
		}
		if (raw instanceof String s) {
			if (!StringUtils.hasText(s.trim())) {
				throw new BadRequestException("请选择商品和分类的数据");
			}
			try {
				return List.of(Long.parseLong(s.trim()));
			} catch (NumberFormatException e) {
				throw new BadRequestException("请选择商品和分类的数据");
			}
		}
		if (raw instanceof Collection<?> col) {
			if (col.isEmpty()) {
				throw new BadRequestException("请选择商品和分类的数据");
			}
			List<Long> out = new ArrayList<>();
			for (Object el : col) {
				if (el instanceof Number num) {
					out.add(num.longValue());
				} else if (el instanceof String es) {
					if (!StringUtils.hasText(es.trim())) {
						throw new BadRequestException("请选择商品和分类的数据");
					}
					try {
						out.add(Long.parseLong(es.trim()));
					} catch (NumberFormatException e) {
						throw new BadRequestException("请选择商品和分类的数据");
					}
				} else {
					throw new BadRequestException("请选择商品和分类的数据");
				}
			}
			if (out.isEmpty()) {
				throw new BadRequestException("请选择商品和分类的数据");
			}
			return out;
		}
		throw new BadRequestException("请选择商品和分类的数据");
	}

	private static int parseRequiredTemplatesIdForSetItemsTemplate(Object raw) {
		if (raw == null) {
			throw new BadRequestException("请选择运费模板");
		}
		if (raw instanceof Number n) {
			long l = n.longValue();
			if (l < 1L || l > (long) Integer.MAX_VALUE) {
				throw new BadRequestException("请选择运费模板");
			}
			return (int) l;
		}
		if (raw instanceof String s) {
			if (!StringUtils.hasText(s.trim())) {
				throw new BadRequestException("请选择运费模板");
			}
			long l;
			try {
				l = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("请选择运费模板");
			}
			if (l < 1L || l > (long) Integer.MAX_VALUE) {
				throw new BadRequestException("请选择运费模板");
			}
			return (int) l;
		}
		throw new BadRequestException("请选择运费模板");
	}

	private static List<Long> parseRequiredItemIdsForSetItemsTemplate(Object raw) {
		if (raw == null) {
			throw new BadRequestException("请选择商品");
		}
		if (raw instanceof Number n) {
			return List.of(n.longValue());
		}
		if (raw instanceof String s) {
			if (!StringUtils.hasText(s.trim())) {
				throw new BadRequestException("请选择商品");
			}
			try {
				return List.of(Long.parseLong(s.trim()));
			} catch (NumberFormatException e) {
				throw new BadRequestException("请选择商品");
			}
		}
		if (raw instanceof Collection<?> col) {
			if (col.isEmpty()) {
				throw new BadRequestException("请选择商品");
			}
			List<Long> out = new ArrayList<>();
			for (Object el : col) {
				if (el instanceof Number num) {
					out.add(num.longValue());
				} else if (el instanceof String es) {
					if (!StringUtils.hasText(es.trim())) {
						throw new BadRequestException("请选择商品");
					}
					try {
						out.add(Long.parseLong(es.trim()));
					} catch (NumberFormatException e) {
						throw new BadRequestException("请选择商品");
					}
				} else {
					throw new BadRequestException("请选择商品");
				}
			}
			if (out.isEmpty()) {
				throw new BadRequestException("请选择商品");
			}
			return out;
		}
		throw new BadRequestException("请选择商品");
	}

	private static BadRequestException keywordsValidationFailed(String field, String validationRuleCode) {
		LinkedHashMap<String, List<String>> errors = new LinkedHashMap<>();
		errors.put(field, List.of(validationRuleCode));
		return new BadRequestException(KEYWORDS_VALIDATION_MSG, errors);
	}

	private static void validateKeywordsMerged(Map<String, Object> merged) {
		Object contentObj = merged.get("content");
		if (contentObj == null) {
			throw keywordsValidationFailed("content", "validation.required");
		}
		if (!(contentObj instanceof String)) {
			throw keywordsValidationFailed("content", "validation.string");
		}
		if (!StringUtils.hasText(((String) contentObj).trim())) {
			throw keywordsValidationFailed("content", "validation.required");
		}
		parseOptionalDistributorId(merged);
		parseOptionalKeywordId(merged);
	}

	private static long parseOptionalDistributorId(Map<String, Object> merged) {
		if (!merged.containsKey("distributor_id")) {
			return 0L;
		}
		Object v = merged.get("distributor_id");
		if (v == null) {
			return 0L;
		}
		if (v instanceof String s && !StringUtils.hasText(s.trim())) {
			return 0L;
		}
		try {
			if (v instanceof Number n) {
				return n.longValue();
			}
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			throw keywordsValidationFailed("distributor_id", "validation.integer");
		}
	}

	private static Long parseOptionalKeywordId(Map<String, Object> merged) {
		if (!merged.containsKey("id")) {
			return null;
		}
		Object v = merged.get("id");
		if (v == null) {
			return null;
		}
		if (v instanceof String s && !StringUtils.hasText(s.trim())) {
			return null;
		}
		long parsed;
		try {
			if (v instanceof Number n) {
				parsed = n.longValue();
			} else {
				parsed = Long.parseLong(v.toString().trim());
			}
		} catch (NumberFormatException e) {
			throw keywordsValidationFailed("id", "validation.integer");
		}
		if (parsed < 1L) {
			throw keywordsValidationFailed("id", "validation.min.numeric");
		}
		return parsed;
	}

	private static long parseKeywordsDetailQueryId(String rawId) {
		if (rawId == null || !StringUtils.hasText(rawId.trim())) {
			throw keywordsValidationFailed("id", "validation.required");
		}
		String t = rawId.trim();
		long parsed;
		try {
			parsed = Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw keywordsValidationFailed("id", "validation.integer");
		}
		if (parsed < 1L) {
			throw keywordsValidationFailed("id", "validation.min.numeric");
		}
		return parsed;
	}

	/**
	 * 路径 id 按前导数字解析；无数字或空视为 0，删除 0 行仍成功（幂等）。
	 */
	private static long parseKeywordDeletePathId(String rawId) {
		return LeadingNumberParser.parseAsLong(rawId == null ? "" : rawId.trim());
	}

	@Operation(
			summary = "运费模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）；supplierOperator 取 JWT operator_type==\"supplier\"。"
							+ "templates_id 必填（1–2147483647 整数；null/空白/非数字/越界 → 包装 422「请选择运费模板」）；"
							+ "item_id 必填（数字/数字串/数组；null/空白/空数组/非法元素 → 包装 422「请选择商品」）。"
							+ "平台：逐 ID 校验本公司行（不存在/他公司 → 包装 422「请确认您的商品信息后再提交」），按 default_item_id 更新同 SPU 全部 SKU 的 templates_id；"
							+ "supplier：按 default_item_id 查 supplier_items（空 → 请确认您的商品信息后再提交；他公司 → 包装 422「没有权限修改该商品」），"
							+ "更新 templates_id + audit_status=submitting + is_sync_platform=0，关联平台商品存在时同步 templates_id 并软回写关联池/店审核态；持久化异常 → 包装 422「运费模板更新失败，请稍后重试」。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.items.templates_change) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：items/supplier_items.templates_id 更新（supplier 另置 audit_status=submitting、打脏并软回写关联池/店审核态）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.items.templates_change",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "运费模板入参（@FlexibleBody；templates_id/item_id 必填；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsTemplateSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "batch",
														summary = "批量商品设置运费模板",
														value = "{\"templates_id\":1,\"item_id\":[101,102]}"),
												@ExampleObject(
														name = "single",
														summary = "单商品（标量形态）",
														value = "{\"templates_id\":1,\"item_id\":101}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsTemplateSetSuccessEnvelopeDoc.class,
													GoodsItemsTemplateSetBizFailEnvelopeDoc.class,
													GoodsItemsTemplateSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-template",
											summary = "templates_id 缺省/非法（包装 422）",
											value = "{\"data\":{\"message\":\"请选择运费模板\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-items",
											summary = "item_id 缺省/非法（包装 422）",
											value = "{\"data\":{\"message\":\"请选择商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-item-not-found",
											summary = "行不存在/他公司（包装 422）",
											value = "{\"data\":{\"message\":\"请确认您的商品信息后再提交\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-supplier-forbidden",
											summary = "supplier 他公司（包装 422）",
											value = "{\"data\":{\"message\":\"没有权限修改该商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.items.templates_change】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.items.templates_change")
	@PostMapping(value = "/setItemsTemplate", name = "运费模板")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> setItemsTemplate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		long companyId = readRequiredLong(ud, "company_id");
		int templatesId = parseRequiredTemplatesIdForSetItemsTemplate(merged.get("templates_id"));
		List<Long> itemIds = parseRequiredItemIdsForSetItemsTemplate(merged.get("item_id"));
		Object op = ud.get("operator_type");
		boolean supplierOperator = "supplier".equals(op != null ? op.toString() : "");
		itemsTemplateWriteService.setItemsTemplate(companyId, supplierOperator, templatesId, itemIds);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "商品分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "item_id/category_id 均必填（多形态：数字 → 单值；数字串 → 单值；数组 → Number/数字串元素；"
							+ "null/空白/空数组/非法元素/非数字 → 包装 422「请选择商品和分类的数据」）。"
							+ "事务：先删 itemIds 既有分类关联，再插 item×category 笛卡尔积（category_id ≤0/null 跳过；插入失败/持久化异常 → 包装 422「商品关联分类出错，请检查后重试」）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.items.category_change) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：goods_items_rel_cats 先删后插（笛卡尔积）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.items.category_change",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "商品分类入参（@FlexibleBody；item_id/category_id 必填；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsCategorySetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "batch",
														summary = "批量商品设置分类",
														value = "{\"item_id\":[101,102],\"category_id\":[10,11]}"),
												@ExampleObject(
														name = "single",
														summary = "单商品单分类（标量形态）",
														value = "{\"item_id\":101,\"category_id\":10}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsCategorySetSuccessEnvelopeDoc.class,
													GoodsItemsCategorySetBizFailEnvelopeDoc.class,
													GoodsItemsCategorySetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-ids-required",
											summary = "item_id/category_id 缺省/非法（包装 422）",
											value = "{\"data\":{\"message\":\"请选择商品和分类的数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-rel-error",
											summary = "关联插入失败（包装 422）",
											value = "{\"data\":{\"message\":\"商品关联分类出错，请检查后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.items.category_change】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.items.category_change")
	@PostMapping(value = "/setItemsCategory", name = "商品分类")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> setItemsCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		long companyId = readRequiredLong(ud, "company_id");
		List<Long> itemIds = parseRequiredItemOrCategoryIdsForSetItemsCategory(merged.get("item_id"));
		List<Long> categoryIds = parseRequiredItemOrCategoryIdsForSetItemsCategory(merged.get("category_id"));
		itemsRelCatsWriteService.setItemsCategoryBatch(companyId, itemIds, categoryIds);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	/** 废弃路径 {@code GET /items/{goodsId}/presale} 与详情回显共用的最小 detail 桩。 */
	private Map<String, Object> buildPresaleEchoDetailStub(long companyId, long goodsId) {
		Map<String, Object> stub = new LinkedHashMap<>();
		stub.put("goods_id", goodsId);
		java.util.List<cn.shopex.ecshopx.goods.domain.Items> skus =
				itemsRepositoryForPresale.listByCompanyIdAndGoodsId(companyId, goodsId, false);
		if (skus.isEmpty()) {
			stub.put("nospec", true);
			stub.put("spec_items", List.of());
			return stub;
		}
		cn.shopex.ecshopx.goods.domain.Items anchor = skus.stream()
				.filter(s -> Boolean.TRUE.equals(s.getIsDefault()))
				.findFirst()
				.orElse(skus.get(0));
		String nospecRaw = anchor.getNospec();
		boolean single = !StringUtils.hasText(nospecRaw) || "true".equalsIgnoreCase(nospecRaw.trim());
		stub.put("nospec", single);
		if (!single) {
			java.util.List<Map<String, Object>> specItems = new java.util.ArrayList<>();
			for (cn.shopex.ecshopx.goods.domain.Items sku : skus) {
				specItems.add(new LinkedHashMap<>(Map.of("item_id", sku.getItemId())));
			}
			stub.put("spec_items", specItems);
		} else {
			stub.put("spec_items", List.of());
		}
		return stub;
	}

	/** F-201/F-211：presale 子对象随商品保存落库（POST 创建 / PUT 编辑共用，契约 S1）。 */
	@SuppressWarnings("unchecked")
	private void savePresaleIfNeeded(Map<?, ?> ud, Map<?, ?> merged, long goodsId) {
		Object presaleRaw = merged.get("presale");
		if (goodsId <= 0 || presaleRaw == null) {
			return;
		}
		Map<String, Object> presale;
		if (presaleRaw instanceof Map<?, ?> presaleMap) {
			presale = new LinkedHashMap<>();
			presaleMap.forEach((k, v) -> presale.put(String.valueOf(k), v));
		} else if (presaleRaw instanceof String s && StringUtils.hasText(s)) {
			// form-data/urlencoded 场景字段为字符串：兼容 JSON 字符串形态
			try {
				presale = objectMapper.readValue(s,
						new com.fasterxml.jackson.core.type.TypeReference<LinkedHashMap<String, Object>>() {});
			} catch (com.fasterxml.jackson.core.JsonProcessingException e) {
				throw new BadRequestException("presale 配置格式错误");
			}
		} else {
			return;
		}
		Object opRaw = ud.get("operator_id");
		long operatorId = opRaw instanceof Number n2 ? n2.longValue() : 0L;
		Object companyObj = ud.get("company_id");
		long companyId = companyObj instanceof Number cn ? cn.longValue()
				: Long.parseLong(String.valueOf(companyObj));
		GoodsItemsUpdateTiming.mark("presale_config");
		goodsPresaleConfigSaveService.save(companyId, goodsId, presale, operatorId);
		// F-205（ECX-10822）：预售库存随商品保存落库（spec_items[]/顶层两形态，S4 enabled=false 忽略）
		GoodsItemsUpdateTiming.mark("presale_stock");
		goodsPresaleStockService.saveStocksFromGoodsSave(companyId, goodsId, presale, merged);
	}

	@GetMapping(value = "/items/{goods_id}/presale", name = "预售配置回显")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPresaleConfig(
			@PathVariable("goods_id") long goodsId, HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object companyRaw = ud.get("company_id");
		long companyId = companyRaw instanceof Number n ? n.longValue()
				: Long.parseLong(String.valueOf(companyRaw));
		Map<String, Object> stub = buildPresaleEchoDetailStub(companyId, goodsId);
		goodsPresaleAdminDetailEnricher.applyToAdminDetail(companyId, stub);
		Map<String, Object> view = new LinkedHashMap<>();
		view.put("presale", stub.get("presale"));
		view.put("member_level_options", stub.get("member_level_options"));
		Object specItems = stub.get("spec_items");
		if (specItems instanceof List<?> list && !list.isEmpty()) {
			view.put("spec_items", specItems);
		}
		return ResponseEntity.ok(ApiResult.ok(view));
	}

	@Operation(
			summary = "商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "DualJwtSupport.claims（POS JWT 优先，其次 Operator JWT）均缺失 → UnauthorizedException「未登录」。"
							+ "**本方法无 @DingoResponse（类级亦无）：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "page/pageSize 必填（缺失/非数字/page<1 → 真实 400「获取商品列表出错.」，fieldErrors 全局不展开）；pageSize≤0 回落 10；"
							+ "JWT company_id 缺失 → 真实 422「公司信息缺失」；供应商 SKU 路径空结果 → 真实 422「查询条件不完整」；"
							+ "数值键非数字（supplier_id/tag_id/main_cat_id/category/item_id/distributor_id/store_gt/store_lt/price_gt/price_lt/rebate）→ 真实 500。"
							+ "路径分支：operate_source 缺省 platform（items 表）；supplier → supplier_items 表（行附 main_item_id，filter 精简回显）；"
							+ "merchant 操作员限有效店铺（空 → 空形态）；admin/staff 无店铺 → distributor_id=0；distributor_id=all_distributor → 全公司店铺；"
							+ "pathSource 真值 → 仅店铺商品（distributor_id>0）；from_page=goodsAudit 且无解析店铺 → 移除店铺过滤。"
							+ "is_sku 真值 → SKU 模式（不过滤 is_default、不汇总库存）；否则仅默认商品且 store 按 goods_id 汇总。"
							+ "过滤无命中（supplier_name/keywords/category/tag_id/item_bn/barcode、merchant 空店铺、rebate=0 且全量推广模式）→ 空形态 {list:[],total_count:0,warning_store,filter}。"
							+ "price_gt/lt 元转分；rebate 仅 0..3 生效（其余忽略）；brand_id 0/非法忽略；main_cat_id/category 取最后一个非零值。"
							+ "行 = toRow 标准行 + 富化（tagList/distributor_name/operator_name/supplier_name/commission_ratio/itemMainCatName/item_cat_id/itemCatName/"
							+ "promotion_activity/activity_price/type_labels/多语言 item_name・brief・intro）+ 药品条件键（17 键）；见 GoodsItemsAdminListRow。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list,total_count,warning_store,filter}}**（filter 为解析后查询条件回显）。只读，无写库。"
							+ "@Activated(goods.items.lists) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.items.lists】」/「未激活」）。",
			operationId = "goods.items.lists",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, description = "页码（必填；≥1 整数；缺失/非数字/<1 → 真实 400「获取商品列表出错.」）", required = true, example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, description = "每页条数（必填；整数；≤0 回落 10；缺失/非数字 → 真实 400）", required = true, example = "10"),
				@Parameter(name = "item_type", in = ParameterIn.QUERY, description = "商品类型（可选，缺省 services；normal 普通商品）", example = "normal"),
				@Parameter(name = "type", in = ParameterIn.QUERY, description = "商品类型（可选；0 普通/1 跨境）", example = "0"),
				@Parameter(name = "operate_source", in = ParameterIn.QUERY, description = "操作来源（可选，缺省 platform；supplier → 供应商商品路径）", example = "platform"),
				@Parameter(name = "item_holder", in = ParameterIn.QUERY, description = "商品持有方（可选；仅 platform 路径；supplier → item_source=supplier；self/platform → platform）", example = "self"),
				@Parameter(name = "item_source", in = ParameterIn.QUERY, description = "商品来源（可选；supplier → 供应商模式 supplier_id≥1+audit_status=approved；其余 → 非供应商 supplier_id=0）", example = "platform"),
				@Parameter(name = "item_name", in = ParameterIn.QUERY, description = "商品名称（可选；trim 过滤）"),
				@Parameter(name = "created_time_start", in = ParameterIn.QUERY, description = "创建时间起（可选；回显 created|gte）"),
				@Parameter(name = "created_time_end", in = ParameterIn.QUERY, description = "创建时间止（可选；回显 created|lte）"),
				@Parameter(name = "consume_type", in = ParameterIn.QUERY, description = "核销类型（可选；every/all）"),
				@Parameter(name = "templates_id", in = ParameterIn.QUERY, description = "运费模板 ID（可选）"),
				@Parameter(name = "is_market", in = ParameterIn.QUERY, description = "供应商可售控制（可选；0/1）"),
				@Parameter(name = "goods_bn", in = ParameterIn.QUERY, description = "产品编号（可选）"),
				@Parameter(name = "keywords", in = ParameterIn.QUERY, description = "关键词（可选；item_name/brief 模糊命中默认商品 ID；无命中 → 空形态）"),
				@Parameter(name = "approve_status", in = ParameterIn.QUERY, description = "上架状态（可选；onsale/offline_sale/instock/only_show）"),
				@Parameter(name = "audit_status", in = ParameterIn.QUERY, description = "审核状态（可选；PHP truthy 才生效，值 rebate 被忽略）"),
				@Parameter(name = "from_page", in = ParameterIn.QUERY, description = "来源页（可选；goodsAudit 且无解析店铺 → 移除店铺过滤）"),
				@Parameter(name = "distributor_approve_status", in = ParameterIn.QUERY, description = "店铺商品上架状态（可选；trim 过滤）"),
				@Parameter(name = "rebate_type", in = ParameterIn.QUERY, description = "分佣计算方式（可选）"),
				@Parameter(name = "supplier_name", in = ParameterIn.QUERY, description = "供应商名称（可选；模糊查供应商 ID；无命中 → 空形态）"),
				@Parameter(name = "special_type", in = ParameterIn.QUERY, description = "特殊类型（可选）"),
				@Parameter(name = "is_warning", in = ParameterIn.QUERY, description = "仅预警库存（可选；真值 true/1/yes → store≤warning_store）"),
				@Parameter(name = "is_sku", in = ParameterIn.QUERY, description = "SKU 模式（可选；真值 → 不过滤 is_default、不汇总库存）"),
				@Parameter(name = "pathSource", in = ParameterIn.QUERY, description = "仅店铺商品（可选；真值 → distributor_id>0）"),
				@Parameter(name = "item_bn", in = ParameterIn.QUERY, description = "货号（可选；货号/条码模糊命中；无命中 → 空形态）"),
				@Parameter(name = "barcode", in = ParameterIn.QUERY, description = "条码（可选；精确命中；无命中 → 空形态）"),
				@Parameter(name = "is_gift", in = ParameterIn.QUERY, description = "是否赠品（可选）"),
				@Parameter(name = "regions_id", in = ParameterIn.QUERY, description = "产地地区 ID（可选；regions_id[]/多值 → 逗号拼接）"),
				@Parameter(name = "nospec", in = ParameterIn.QUERY, description = "是否单规格（可选；原样透传）"),
				@Parameter(name = "is_taobao", in = ParameterIn.QUERY, description = "是否淘宝商品（可选）"),
				@Parameter(name = "supplier_id", in = ParameterIn.QUERY, description = "供应商 ID（可选；非数字 → 真实 500；supplier 操作员强制自身 ID）"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选；all_distributor → 全公司店铺；逗号列表；非数字 → 真实 500；缺省回落 Activated/JWT 选店）"),
				@Parameter(name = "rebate", in = ParameterIn.QUERY, description = "推广商品（可选；仅 0..3 生效；全量推广模式下 0 → 空形态、其余忽略该过滤；非数字 → 真实 500）"),
				@Parameter(name = "item_id", in = ParameterIn.QUERY, description = "商品 ID（可选；item_id[]/多值/逗号分隔；显式指定优先并无解析店铺时移除店铺过滤；非数字 → 真实 500）"),
				@Parameter(name = "store_status", in = ParameterIn.QUERY, description = "库存状态（可选；真值 → positive；0 → zero）"),
				@Parameter(name = "store_gt", in = ParameterIn.QUERY, description = "库存大于（可选；整数；非数字 → 真实 500）"),
				@Parameter(name = "store_lt", in = ParameterIn.QUERY, description = "库存小于（可选；整数；非数字 → 真实 500）"),
				@Parameter(name = "price_gt", in = ParameterIn.QUERY, description = "价格大于（可选；元转分；非数字 → 真实 500）"),
				@Parameter(name = "price_lt", in = ParameterIn.QUERY, description = "价格小于（可选；元转分；非数字 → 真实 500）"),
				@Parameter(name = "brand_id", in = ParameterIn.QUERY, description = "品牌 ID（可选；整数；0/非法忽略）"),
				@Parameter(name = "is_medicine", in = ParameterIn.QUERY, description = "是否药品（可选；0/1）"),
				@Parameter(name = "is_prescription", in = ParameterIn.QUERY, description = "是否处方药（可选；0/1）"),
				@Parameter(name = "tag_id", in = ParameterIn.QUERY, description = "标签 ID（可选；tag_id[]/多值；0 忽略；无命中商品 → 空形态；非数字 → 真实 500）"),
				@Parameter(name = "main_cat_id", in = ParameterIn.QUERY, description = "主类目 ID（可选；main_cat_id[]/多值取最后非零；展开为分类键；非数字 → 真实 500）"),
				@Parameter(name = "category", in = ParameterIn.QUERY, description = "分类 ID（可选；category[]/多值取最后非零；分类树商品 ID 并集；无命中 → 空形态；非数字 → 真实 500）"),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, description = "语言标签（可选；多语言覆盖 item_name/brief/intro；缺省回落 Accept-Language/zh-CN）", example = "zh-CN"),
				@Parameter(name = "Accept-Language", in = ParameterIn.HEADER, description = "语言回落（可选；query country_code 缺失时生效）", example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={list,total_count,warning_store,filter}；"
								+ "list 为富化商品行（见 GoodsItemsAdminListRow）；过滤无命中 → 空形态（list=[]、total_count=0，warning_store/filter 仍回显）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中（行仅示意部分键，全量见 GoodsItemsAdminListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"item_id\":101,\"goods_id\":11,"
															+ "\"item_name\":\"口罩\",\"price\":10000,\"store\":100,\"nospec\":true,"
															+ "\"item_type\":\"normal\",\"approve_status\":\"onsale\",\"tagList\":[],"
															+ "\"distributor_name\":[],\"commission_ratio\":0,\"type_labels\":[],"
															+ "\"promotion_activity\":[],\"activity_price\":null,\"itemId\":101,\"companyId\":1}],"
															+ "\"total_count\":1,\"warning_store\":10,"
															+ "\"filter\":{\"company_id\":1,\"item_type\":\"normal\",\"is_default\":true}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "过滤无命中（空形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0,"
															+ "\"warning_store\":10,\"filter\":{\"company_id\":1,\"item_type\":\"services\",\"is_default\":true}}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——获取商品列表出错.（page/pageSize 缺失/非数字/page<1）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsListPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-paging",
												value = "{\"code\":400,\"msg\":\"获取商品列表出错.\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "POS/Operator JWT 均缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsListPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——公司信息缺失 / 查询条件不完整（供应商 SKU 路径空结果）；"
								+ "@Activated(goods.items.lists) 失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsListPlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-company",
											value = "{\"code\":422,\"msg\":\"公司信息缺失\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.items.lists】\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；数值键非数字（NumberFormatException）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.items.lists")
	@GetMapping(value = "/items", name = "商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> ud = DualJwtSupport.claims(request);
		if (ud == null || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> data = goodsItemsListFacadeService.list(request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "可售商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "DualJwtSupport.claims（POS JWT 优先，其次 Operator JWT）均缺失 → UnauthorizedException「未登录」→ 真实 401 plain。"
							+ "source≠salesperson 时 assertShopOperatorCompanyActive：公司不存在/禁用 → ForbiddenException → 真实 403 plain「未激活或者被禁止登入」。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,errors][,code]}}，无真实 400/422**："
							+ "page/pageSize 缺失 → 422「获取商品列表出错.」+ errors{page/pageSize:[validation.required]}；非数字/page<1 → 422 同文案无 errors；"
							+ "distributor_id 非数字（非 all_distributor）→ 422「distributor_id 格式无效」；JWT company_id 缺失 → 422「公司信息缺失」；"
							+ "@Activated(goods.items.onsale.lists) 失败 → 500 + 业务码（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "固定过滤（query 覆盖无效）：type=0、is_gift=0、approve_status=[onsale,offline_sale]、audit_status=approved、item_type=normal、is_sku=true；operate_source 移除。"
							+ "page/pageSize 必填；pageSize 上限 2000（≤0 回落 10）。"
							+ "店铺分支：distributor_id=all_distributor → 全公司店铺（merchant 取有效店铺交集）；逗号列表/单值；缺省回落 Activated/JWT 选店；admin/staff 无店铺 → distributor_id=0；"
							+ "产品模型 platform 或总部（eq 0 且无 in）→ items 表；否则店铺 onsale SKU 分支（distribution_distributor_items 关联，行附店铺替换键）。"
							+ "merchant 操作员限有效店铺（空 → 空形态）；keywords/item_name/item_bn/barcode 无命中 → 空形态 {list:[],total_count:0,warning_store,filter}。"
							+ "行 = toRow 标准行 + 富化（tagList/distributor_name/operator_name/supplier_name/commission_ratio/itemMainCatName/item_cat_id/itemCatName/"
							+ "promotion_activity/activity_price/type_labels/多语言 item_name・brief・intro）+ 药品条件键 + item_spec/item_spec_desc/logistics_store；"
							+ "店铺分支另附 item_owner_distributor_id/platform_price/platform_store/distributor_store/goods_can_sale/is_can_sale/is_total_store（价/库存/上架按店铺关系替换）；见 GoodsItemsOnsaleListRow。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list,total_count,warning_store,filter}}**；"
							+ "standard 且店铺>0 时 list 行附 offline_warehouse_enabled/platform_store（F-236）；"
							+ "非 standard 且店铺>0 另附 is_platform_store_buy（非 BBC 且平台库存购买门开启 → true）。只读，无写库。"
							+ "supplier_id/item_source/item_id/tag_id/main_cat_id/category/supplier_name/is_warning/pathSource/from_page 仅回显 filter，不参与本端点查询"
							+ "（tag_id/main_cat_id/category 非数字仍 → 真实 500）。"
							+ "数值键非数字（store_gt/store_lt/price_gt/price_lt/rebate/templates_id/is_market/is_medicine/is_prescription/created_time_start/created_time_end/"
							+ "JWT company_id/operator_id/merchant_id）→ 真实 500。",
			operationId = "goods.items.onsale.lists",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, description = "页码（必填；≥1 整数；缺失 → 包装 422 + errors.page validation.required；非数字/<1 → 包装 422 无 errors）", required = true, example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, description = "每页条数（必填；整数；上限 2000；≤0 回落 10；缺失 → 包装 422 + errors.pageSize validation.required；非数字 → 包装 422）", required = true, example = "10"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选；all_distributor → 全公司店铺（merchant 取交集）；逗号列表/单值；非数字 → 包装 422「distributor_id 格式无效」；缺省回落 Activated/JWT 选店；admin/staff 无店铺 → 0；>0 解析 → 店铺分支与条件键）", example = "0"),
				@Parameter(name = "item_name", in = ParameterIn.QUERY, description = "商品名称（可选；trim；LIKE 过滤 + 默认商品 ID 交集；无命中 → 空形态）"),
				@Parameter(name = "keywords", in = ParameterIn.QUERY, description = "关键词（可选；item_name/brief 模糊命中默认商品 ID；无命中 → 空形态；不回显 filter）"),
				@Parameter(name = "item_bn", in = ParameterIn.QUERY, description = "货号（可选；精确命中默认商品 ID + eq 过滤；无命中 → 空形态；不回显 filter）"),
				@Parameter(name = "barcode", in = ParameterIn.QUERY, description = "条码（可选；精确命中默认商品 ID；无命中 → 空形态；不回显 filter）"),
				@Parameter(name = "created_time_start", in = ParameterIn.QUERY, description = "创建时间起（可选；与 created_time_end 同时存在才生效；回显 created|gte；非数字 → 真实 500）"),
				@Parameter(name = "created_time_end", in = ParameterIn.QUERY, description = "创建时间止（可选；与 created_time_start 同时存在才生效；回显 created|lte；非数字 → 真实 500）"),
				@Parameter(name = "consume_type", in = ParameterIn.QUERY, description = "核销类型（可选；every/all eq 过滤）"),
				@Parameter(name = "templates_id", in = ParameterIn.QUERY, description = "运费模板 ID（可选；整数 eq；非数字 → 真实 500）"),
				@Parameter(name = "is_market", in = ParameterIn.QUERY, description = "供应商控制是否可售（可选；0/1 eq；非数字 → 真实 500）"),
				@Parameter(name = "goods_bn", in = ParameterIn.QUERY, description = "产品编号（可选；eq 过滤）"),
				@Parameter(name = "regions_id", in = ParameterIn.QUERY, description = "产地地区 ID（可选；regions_id[]/多值 → 逗号拼接 eq）"),
				@Parameter(name = "nospec", in = ParameterIn.QUERY, description = "是否单规格（可选；原样串 eq 过滤）"),
				@Parameter(name = "is_taobao", in = ParameterIn.QUERY, description = "是否淘宝商品（可选；真值 true/1/yes → is_taobao=1）"),
				@Parameter(name = "rebate", in = ParameterIn.QUERY, description = "推广商品（可选；整数 eq 过滤，无 0..3 限制（区别于商品列表）；非数字 → 真实 500）"),
				@Parameter(name = "rebate_type", in = ParameterIn.QUERY, description = "分佣计算方式（可选；eq 过滤）"),
				@Parameter(name = "special_type", in = ParameterIn.QUERY, description = "商品特殊类型（可选；normal/drug eq 过滤）"),
				@Parameter(name = "brand_id", in = ParameterIn.QUERY, description = "品牌 ID（可选；整数；0/非法忽略）"),
				@Parameter(name = "is_medicine", in = ParameterIn.QUERY, description = "是否药品（可选；0/1 eq；非数字 → 真实 500）"),
				@Parameter(name = "is_prescription", in = ParameterIn.QUERY, description = "是否处方药（可选；0/1 eq；非数字 → 真实 500）"),
				@Parameter(name = "store_status", in = ParameterIn.QUERY, description = "库存状态（可选；真值 → store>0；0 → store<1；不回显 filter）"),
				@Parameter(name = "store_gt", in = ParameterIn.QUERY, description = "库存大于（可选；整数；回显 store|gt；非数字 → 真实 500）"),
				@Parameter(name = "store_lt", in = ParameterIn.QUERY, description = "库存小于（可选；整数；回显 store|lt；非数字 → 真实 500）"),
				@Parameter(name = "price_gt", in = ParameterIn.QUERY, description = "价格大于（可选；元转分；回显 price|gt；非数字 → 真实 500）"),
				@Parameter(name = "price_lt", in = ParameterIn.QUERY, description = "价格小于（可选；元转分；回显 price|lt；非数字 → 真实 500）"),
				@Parameter(name = "distributor_approve_status", in = ParameterIn.QUERY, description = "店铺商品上架状态（可选；trim；onsale → onsale+approved；instock → 非 onsale 或非 approved）"),
				@Parameter(name = "item_type", in = ParameterIn.QUERY, description = "商品类型（**本端点固定 normal，query 覆盖无效**）", example = "normal"),
				@Parameter(name = "type", in = ParameterIn.QUERY, description = "商品类型（**本端点固定 0 普通，query 覆盖无效**）", example = "0"),
				@Parameter(name = "is_gift", in = ParameterIn.QUERY, description = "是否赠品（**本端点固定 0 非赠品，query 覆盖无效**）", example = "0"),
				@Parameter(name = "approve_status", in = ParameterIn.QUERY, description = "上架状态（**本端点固定 [onsale,offline_sale]，query 覆盖无效**）"),
				@Parameter(name = "audit_status", in = ParameterIn.QUERY, description = "审核状态（**本端点固定 approved，query 覆盖无效**）"),
				@Parameter(name = "is_sku", in = ParameterIn.QUERY, description = "SKU 模式（**本端点固定 true，query 覆盖无效**；不过滤 is_default、不汇总库存）"),
				@Parameter(name = "operate_source", in = ParameterIn.QUERY, description = "操作来源（**本端点移除，恒平台/店铺 onsale 分支，无供应商表路径**）"),
				@Parameter(name = "supplier_id", in = ParameterIn.QUERY, description = "供应商 ID（可选；**仅回显 filter，不参与本端点查询**）"),
				@Parameter(name = "item_source", in = ParameterIn.QUERY, description = "商品来源（可选；**仅回显 filter，不参与本端点查询**）"),
				@Parameter(name = "item_id", in = ParameterIn.QUERY, description = "商品 ID（可选；item_id[]/多值/逗号分隔；**仅回显 filter，不参与本端点查询**）"),
				@Parameter(name = "tag_id", in = ParameterIn.QUERY, description = "标签 ID（可选；tag_id[]/多值；0 忽略；**仅回显跳过，不参与本端点查询**；非数字 → 真实 500）"),
				@Parameter(name = "main_cat_id", in = ParameterIn.QUERY, description = "主类目 ID（可选；main_cat_id[]/多值取最后非零；**不参与本端点查询**；非数字 → 真实 500）"),
				@Parameter(name = "category", in = ParameterIn.QUERY, description = "分类 ID（可选；category[]/多值取最后非零；**不参与本端点查询**；非数字 → 真实 500）"),
				@Parameter(name = "supplier_name", in = ParameterIn.QUERY, description = "供应商名称（可选；**仅回显 filter，不参与本端点查询**）"),
				@Parameter(name = "is_warning", in = ParameterIn.QUERY, description = "仅预警库存（可选；**仅回显 filter，不参与本端点查询**）"),
				@Parameter(name = "pathSource", in = ParameterIn.QUERY, description = "仅店铺商品（可选；**仅回显 filter，不参与本端点查询**）"),
				@Parameter(name = "from_page", in = ParameterIn.QUERY, description = "来源页（可选；**仅回显 filter，不参与本端点查询**）"),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, description = "语言标签（可选；多语言覆盖 item_name/brief/intro；缺省回落 Accept-Language/zh-CN）", example = "zh-CN"),
				@Parameter(name = "Accept-Language", in = ParameterIn.HEADER, description = "语言回落（可选；query country_code 缺失时生效）", example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={list,total_count,warning_store,filter}（standard 行级 offline_warehouse_enabled；非 standard 另附 is_platform_store_buy；"
								+ "空形态 list=[]、total_count=0）；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422[,errors]}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsOnsaleListSuccessEnvelopeDoc.class,
													GoodsItemsOnsaleListBizFailEnvelopeDoc.class,
													GoodsItemsOnsaleListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中（行仅示意部分键，全量见 GoodsItemsOnsaleListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"item_id\":101,\"goods_id\":11,"
															+ "\"item_name\":\"口罩\",\"price\":10000,\"store\":100,\"nospec\":true,"
															+ "\"item_type\":\"normal\",\"approve_status\":\"onsale\",\"audit_status\":\"approved\","
															+ "\"tagList\":[],\"type_labels\":[],\"item_spec\":[],\"item_spec_desc\":\"\","
															+ "\"logistics_store\":100,\"commission_ratio\":0,\"promotion_activity\":[],"
															+ "\"activity_price\":null,\"itemId\":101,\"companyId\":1}],"
															+ "\"total_count\":1,\"warning_store\":10,"
															+ "\"filter\":{\"company_id\":1,\"item_type\":\"normal\",\"type\":0,\"is_gift\":\"0\","
															+ "\"approve_status\":[\"onsale\",\"offline_sale\"],\"audit_status\":\"approved\"}}}"),
									@ExampleObject(
											name = "success-shop",
											summary = "店铺分支（解析店铺>0，行附店铺替换键 + is_platform_store_buy）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"item_id\":101,\"item_name\":\"口罩\","
															+ "\"price\":9000,\"store\":5,\"platform_price\":10000,\"platform_store\":100,"
															+ "\"logistics_store\":100,\"distributor_store\":5,\"distributor_id\":7,"
															+ "\"item_owner_distributor_id\":0,\"goods_can_sale\":true,\"is_can_sale\":true,"
															+ "\"is_total_store\":false,\"approve_status\":\"onsale\",\"item_spec\":[],"
															+ "\"item_spec_desc\":\"\",\"tagList\":[]}],\"total_count\":1,\"warning_store\":10,"
															+ "\"filter\":{\"company_id\":1,\"item_type\":\"normal\",\"type\":0},\"is_platform_store_buy\":true}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "过滤无命中/merchant 无有效店铺（空形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0,"
															+ "\"warning_store\":10,\"filter\":{\"company_id\":1,\"item_type\":\"normal\",\"type\":0,"
															+ "\"is_gift\":\"0\",\"approve_status\":[\"onsale\",\"offline_sale\"],\"audit_status\":\"approved\"}}}"),
									@ExampleObject(
											name = "biz-paging-required",
											summary = "page/pageSize 缺失（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取商品列表出错.\",\"status_code\":422,"
															+ "\"errors\":{\"page\":[\"validation.required\"],\"pageSize\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "biz-paging-invalid",
											summary = "page 非数字/<1（包装 422 无 errors）",
											value = "{\"data\":{\"message\":\"获取商品列表出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-distributor-format",
											summary = "distributor_id 格式无效（包装 422）",
											value = "{\"data\":{\"message\":\"distributor_id 格式无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"公司信息缺失\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.items.onsale.lists】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "POS/Operator JWT 均缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsItemsOnsaleListPlainFailEnvelopeDoc.class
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
											name = "unauthorized",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（标准 ApiResult 无 data）：source≠salesperson 时公司不存在/禁用 → ForbiddenException「未激活或者被禁止登入」；"
								+ "过滤器/拦截器 checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "company-disabled",
											value = "{\"code\":403,\"msg\":\"未激活或者被禁止登入\"}"),
									@ExampleObject(
											name = "check-user-auth",
											value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；数值键非数字（NumberFormatException）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.items.onsale.lists")
	@GetMapping(value = "/items/onsale", name = "可售商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getOnsaleItemsList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> ud = DualJwtSupport.claims(request);
		if (ud == null || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		validateOnsaleDistributorQueryParam(request);
		Object companyObj = ud.get("company_id");
		if (companyObj == null) {
			throw new ResourceException("公司信息缺失");
		}
		long companyId = companyObj instanceof Number n ? n.longValue() : Long.parseLong(companyObj.toString().trim());
		Object sourceObj = ud.get("source");
		String source = sourceObj != null ? sourceObj.toString() : "";
		if (!"salesperson".equals(source)) {
			companysActivationService.assertShopOperatorCompanyActive(companyId);
		}
		Map<String, Object> data = goodsItemsListFacadeService.listOnsaleItems(request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void validateOnsaleDistributorQueryParam(HttpServletRequest request) {
		String did = request.getParameter("distributor_id");
		if (did == null || !StringUtils.hasText(did.trim())) {
			return;
		}
		if ("all_distributor".equalsIgnoreCase(did.trim())) {
			return;
		}
		try {
			for (String part : did.split(",")) {
				if (StringUtils.hasText(part)) {
					Long.parseLong(part.trim());
				}
			}
		} catch (NumberFormatException e) {
			throw new BadRequestException("distributor_id 格式无效");
		}
	}

	@Operation(
			summary = "SKU列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 Operator JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级与方法级均无 @DingoResponse → 真实 401 plain {code:401,msg:\"未登录\"}。仅 query 入参（GET，无 body）。"
							+ "page/pageSize 必填（缺失 → 包装 422「获取商品列表出错.」+ errors.page/pageSize=[\"validation.required\"]；非数字/page<1 → 包装 422 同文案无 errors）；"
							+ "pageSize 允许 -1（SKU 端点专用，不套上限）；JWT company_id 缺失 → 包装 422「公司信息缺失」。"
							+ "operate_source 缺省 platform（items 表）；supplier → supplier_items 表（行附 main_item_id、wire 字符串化，filter 精简回显）；"
							+ "其他非空值 → 包装 422「operate_source 仅支持 platform 或 supplier」。supplier 操作员走 supplier 路径时强制 supplier_id_eq=自身。"
							+ "is_sku=true → SKU 模式：不过滤 is_default、不汇总库存、移除店铺过滤，行附 item_spec/item_spec_desc；"
							+ "带 item_id/category/tag_id/item_bn 命中 ID 时全量返回（不分页）；无 ID 过滤且 pageSize<1 → 包装 422「获取商品列表出错.」；"
							+ "供应商 SKU 模式空结果 → 包装 422「查询条件不完整」。非 SKU 模式仅默认商品，store 按 goods_id 汇总，pageSize≤0 回落 10。"
							+ "keywords 覆盖 item_name（非独立模糊搜索）；approve_status=processing/rejected 转 audit_status 过滤；audit_status PHP truthy 且非 rebate 才生效；"
							+ "is_gift=true → 1 否则 0（恒参与过滤）；rebate 仅 0..3 生效；brand_id 0/非法忽略；distributor_id 非数字回落 0（不报错）；"
							+ "main_cat_id/category 取最后一个非零值；item_id 多值/逗号分隔与分类・标签结果求交；显式 item_id 且 distributor_id=0 → 移除店铺过滤；"
							+ "item_bn 预查默认商品 ID；category/tag_id/item_bn/item_id 交集无命中 → 空形态 {list:[],total_count:0,warning_store,filter}（filter 恒平台形态）。"
							+ "price_gt/lt 元转分；item_id/tag_id/main_cat_id/category/store_gt/store_lt/price_gt/price_lt 非数字 → 真实 500。"
							+ "商品列表其余 query 键（item_source/goods_bn/barcode/supplier_name/supplier_id/is_taobao/is_medicine/is_prescription/store_status/"
							+ "created_time_start/created_time_end/from_page/pathSource/distributor_approve_status/is_market/item_holder）本端点不读取。"
							+ "行 = toRow 标准行 + 富化（tagList/distributor_name/operator_name/supplier_name/commission_ratio/itemMainCatName/item_cat_id/itemCatName/"
							+ "promotion_activity/activity_price/多语言 item_name・brief・intro）+ 平台路径 type_labels + 药品条件键（17 键；供应商 SKU 模式不应用）；见 GoodsSkuListRow。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,errors]}}，无真实 400/422**；"
							+ "@Activated(goods.sku.lists) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list,total_count,warning_store,filter}}**。只读，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "goods.sku.lists",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, description = "页码（必填；≥1 整数；缺失 → 包装 422 + errors.page；非数字/<1 → 包装 422「获取商品列表出错.」）", required = true, example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, description = "每页条数（必填；整数，允许 -1；缺失 → 包装 422 + errors.pageSize；非 SKU 模式 ≤0 回落 10；SKU 模式无 ID 过滤且 <1 → 包装 422）", required = true, example = "10"),
				@Parameter(name = "operate_source", in = ParameterIn.QUERY, description = "操作来源（可选，缺省 platform；supplier → 供应商商品路径；其他非空值 → 包装 422）", example = "platform"),
				@Parameter(name = "is_sku", in = ParameterIn.QUERY, description = "SKU 模式（可选；true → 不过滤 is_default、不汇总库存、移除店铺过滤，行附 item_spec/item_spec_desc；带命中 ID 时全量返回）", example = "true"),
				@Parameter(name = "item_type", in = ParameterIn.QUERY, description = "商品类型（可选，缺省 services；normal 普通商品）", example = "normal"),
				@Parameter(name = "type", in = ParameterIn.QUERY, description = "商品类型（可选；0 普通/1 跨境；原样透传）", example = "0"),
				@Parameter(name = "item_name", in = ParameterIn.QUERY, description = "商品名称（可选；trim 过滤；被 keywords 覆盖）"),
				@Parameter(name = "keywords", in = ParameterIn.QUERY, description = "关键词（可选；trim 后覆盖 item_name 过滤，非独立模糊搜索）"),
				@Parameter(name = "consume_type", in = ParameterIn.QUERY, description = "核销类型（可选；every/all）"),
				@Parameter(name = "templates_id", in = ParameterIn.QUERY, description = "运费模板 ID（可选）"),
				@Parameter(name = "regions_id", in = ParameterIn.QUERY, description = "产地地区 ID（可选；regions_id[]/多值 → 逗号拼接）"),
				@Parameter(name = "nospec", in = ParameterIn.QUERY, description = "是否单规格（可选；原样透传）"),
				@Parameter(name = "is_gift", in = ParameterIn.QUERY, description = "是否赠品（可选；true → 1，其余 → 0；恒参与过滤）", example = "false"),
				@Parameter(name = "approve_status", in = ParameterIn.QUERY, description = "上架状态（可选；processing/rejected → 转 audit_status 过滤；其余 onsale/offline_sale/instock/only_show）"),
				@Parameter(name = "audit_status", in = ParameterIn.QUERY, description = "审核状态（可选；PHP truthy 才生效，值 rebate 被忽略；覆盖 approve_status 转来的 audit_status）"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选；long，非数字回落 0 不报错；非 SKU 模式 → distributor_id_eq 过滤；SKU 模式移除店铺过滤；supplier 操作员预警阈值按自身）", example = "0"),
				@Parameter(name = "rebate", in = ParameterIn.QUERY, description = "推广商品（可选；仅 0..3 整数生效；非数字/越界忽略）"),
				@Parameter(name = "rebate_type", in = ParameterIn.QUERY, description = "分佣计算方式（可选）"),
				@Parameter(name = "item_id", in = ParameterIn.QUERY, description = "商品 ID（可选；item_id[]/多值/逗号分隔；与分类・标签结果求交；非数字 → 真实 500；distributor_id=0 时移除店铺过滤；SKU 模式命中 → 全量返回）"),
				@Parameter(name = "main_cat_id", in = ParameterIn.QUERY, description = "主类目 ID（可选；main_cat_id[]/多值取最后非零；展开为分类键过滤；非数字 → 真实 500）"),
				@Parameter(name = "category", in = ParameterIn.QUERY, description = "分类 ID（可选；category[]/多值取最后非零；分类树商品 ID 并集；无命中 → 空形态；非数字 → 真实 500）"),
				@Parameter(name = "store_gt", in = ParameterIn.QUERY, description = "库存大于（可选；整数；非数字 → 真实 500）"),
				@Parameter(name = "store_lt", in = ParameterIn.QUERY, description = "库存小于（可选；整数；非数字 → 真实 500）"),
				@Parameter(name = "price_gt", in = ParameterIn.QUERY, description = "价格大于（可选；元转分；非数字 → 真实 500）"),
				@Parameter(name = "price_lt", in = ParameterIn.QUERY, description = "价格小于（可选；元转分；非数字 → 真实 500）"),
				@Parameter(name = "special_type", in = ParameterIn.QUERY, description = "特殊类型（可选；仅 normal/drug 生效，其余忽略）"),
				@Parameter(name = "is_warning", in = ParameterIn.QUERY, description = "仅预警库存（可选；真值 → store≤warning_store）"),
				@Parameter(name = "tag_id", in = ParameterIn.QUERY, description = "标签 ID（可选；tag_id[]/多值；0 忽略；无命中商品 → 空形态；非数字 → 真实 500）"),
				@Parameter(name = "brand_id", in = ParameterIn.QUERY, description = "品牌 ID（可选；整数；0/非法忽略）"),
				@Parameter(name = "item_bn", in = ParameterIn.QUERY, description = "货号（可选；预查命中默认商品 ID；无命中 → 空形态）"),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, description = "语言标签（可选；多语言覆盖 item_name/brief/intro；缺省回落 Accept-Language/zh-CN）", example = "zh-CN"),
				@Parameter(name = "Accept-Language", in = ParameterIn.HEADER, description = "语言回落（可选；query country_code 缺失时生效）", example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={list,total_count,warning_store,filter}（行见 GoodsSkuListRow；过滤无命中 → 空形态）；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422[,errors]}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsSkuListSuccessEnvelopeDoc.class,
													GoodsSkuListBizFailEnvelopeDoc.class,
													GoodsSkuListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "非 SKU 模式命中（行仅示意部分键，全量见 GoodsSkuListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"item_id\":101,\"goods_id\":11,"
															+ "\"item_name\":\"口罩\",\"price\":10000,\"store\":100,\"nospec\":true,"
															+ "\"item_type\":\"normal\",\"approve_status\":\"onsale\",\"tagList\":[],"
															+ "\"type_labels\":[],\"promotion_activity\":[],\"activity_price\":null,"
															+ "\"itemId\":101,\"companyId\":1}],\"total_count\":1,\"warning_store\":10,"
															+ "\"filter\":{\"company_id\":1,\"item_type\":\"normal\",\"is_default\":true,"
															+ "\"distributor_id\":0,\"is_gift\":0}}}"),
									@ExampleObject(
											name = "success-sku",
											summary = "SKU 模式（is_sku=true；行附 item_spec/item_spec_desc，filter 无 is_default）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"item_id\":102,\"default_item_id\":101,"
															+ "\"item_name\":\"口罩 红色 L\",\"store\":30,\"nospec\":false,"
															+ "\"item_spec\":[{\"item_id\":102,\"spec_id\":1,\"spec_value_id\":10,"
															+ "\"spec_name\":\"颜色\",\"spec_custom_value_name\":null,\"spec_value_name\":\"红色\","
															+ "\"item_image_url\":[],\"spec_image_url\":\"\"}],"
															+ "\"item_spec_desc\":\"颜色:红色\",\"type_labels\":[]}],\"total_count\":1,"
															+ "\"warning_store\":10,\"filter\":{\"company_id\":1,\"item_type\":\"normal\","
															+ "\"distributor_id\":0,\"is_gift\":0,\"item_id\":[101]}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "过滤无命中（空形态；filter 恒平台形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0,"
															+ "\"warning_store\":10,\"filter\":{\"company_id\":1,\"item_type\":\"services\","
															+ "\"is_default\":true,\"distributor_id\":0,\"is_gift\":0}}}"),
									@ExampleObject(
											name = "biz-paging-missing",
											summary = "page/pageSize 缺失（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取商品列表出错.\",\"status_code\":422,"
															+ "\"errors\":{\"page\":[\"validation.required\"],\"pageSize\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "biz-operate-source",
											summary = "operate_source 非法（包装 422）",
											value = "{\"data\":{\"message\":\"operate_source 仅支持 platform 或 supplier\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-supplier-sku-empty",
											summary = "供应商 SKU 模式空结果（包装 422）",
											value = "{\"data\":{\"message\":\"查询条件不完整\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.sku.lists】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 Operator JWT 属性缺失 → UnauthorizedException「未登录」，无 Dingo 包装 → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsSkuListPlainFailEnvelopeDoc.class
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
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "item_id/tag_id/main_cat_id/category/store_gt/store_lt/price_gt/price_lt 非数字（NumberFormatException）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.sku.lists")
	@GetMapping(value = "/sku", name = "SKU列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSkuList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> data = goodsItemsListFacadeService.listSku(request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/**
	 * Query {@code operate_source} is accepted for client compatibility; code generation uses a single path
	 * regardless of its value.
	 */
	@Operation(
			summary = "分销二维码",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（**方法级** @DingoResponse unauthorized=true → 真实 HTTP 401 包装信封 401001）；"
							+ "company_id 缺失/非数字 → BadRequest「company_id 缺失或无效」（方法级 DINGO_422 → HTTP 仍 200 + data.status_code=422）。"
							+ "item_id/distributor_id 空白 → BadRequest「获取小程序码参数出错，请检查.」（携带 fieldErrors，但全局处理器不展开 errors 键 → 仅 message+status_code=422）。"
							+ "未开通 yykweishop 小程序（无授权 appid）→ ResourceException「没有开通此小程序，不能下载.」（嵌入 422）。"
							+ "微信 getwxacodeunlimit：scene=\"id={item_id}&dtid={distributor_id}\"，width=430，auto_color，env=release；"
							+ "先试 page=pages/item/espier-detail，任意异常回落 pages/goodsdetail；两次均失败 → ResourceException（嵌入 422）："
							+ "41030「小程序页面尚未发布或未通过审核」/ 空响应「获取小程序码失败：响应为空」/ JSON 错误体 errmsg 透传（缺省「获取小程序码失败」）/ 其它微信错误原文。"
							+ "operate_source 仅兼容接收，不影响生成路径。"
							+ "**成功为 HTTP 200 + Content-Type: image/jpeg 的二进制小程序码图片（非 JSON）**；失败为 JSON Dingo 信封（HTTP 仍 200）。"
							+ "只读：查授权 appid + 调微信接口，无写库。"
							+ "@Activated(goods.items.distributiongoodswxacode) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "goods.items.distributiongoodswxacode")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → image/jpeg 二进制小程序码；失败 → application/json Dingo 信封 {data:{message,status_code}}——"
								+ "422（获取小程序码参数出错，请检查. / company_id 缺失或无效 / 没有开通此小程序，不能下载. / 小程序页面尚未发布或未通过审核 /"
								+ " 获取小程序码失败：响应为空 / 获取小程序码失败 / 微信 errmsg 透传）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content = {
					@Content(
							mediaType = "image/jpeg",
							schema = @Schema(type = "string", format = "binary", description = "微信小程序码 JPEG 图片字节流")),
					@Content(
							mediaType = "application/json",
							schema =
									@Schema(
											oneOf = {
												CompanysBizFailEnvelopeDoc.class,
												GoodsDistributionWxaCodeStreamActivatedFailEnvelopeDoc.class
											}),
							examples = {
								@ExampleObject(
										name = "fail-params",
										summary = "item_id/distributor_id 缺失（嵌入 422，errors 键不展开）",
										value = "{\"data\":{\"message\":\"获取小程序码参数出错，请检查.\",\"status_code\":422}}"),
								@ExampleObject(
										name = "fail-wxa",
										summary = "未开通小程序（嵌入 422）",
										value = "{\"data\":{\"message\":\"没有开通此小程序，不能下载.\",\"status_code\":422}}"),
								@ExampleObject(
										name = "fail-page",
										summary = "页面未发布/未过审（微信 41030，嵌入 422）",
										value = "{\"data\":{\"message\":\"小程序页面尚未发布或未通过审核\",\"status_code\":422}}"),
								@ExampleObject(
										name = "fail-activated",
										summary = "@Activated 菜单权限失败（status_code=500 + code）",
										value =
												"{\"data\":{\"message\":\"您没有操作权限【goods.items.distributiongoodswxacode】\","
														+ "\"status_code\":500,\"code\":400500}}")
							})
				}),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException 经方法级 unauthorized=true 包装 → {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailWrappedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-wrapped",
												value =
														"{\"data\":{\"message\":\"Unable to authenticate user.\","
																+ "\"code\":401001,\"status_code\":401}}"))),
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
	@Activated(routeAlias = "goods.items.distributiongoodswxacode")
	@GetMapping(value = "/distributionGoodsWxaCodeStream", name = "分销二维码")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	@SuppressWarnings("unused")
	public ResponseEntity<byte[]> getDistributionGoodsWxaCodeStream(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "商品 ID（必填；trim 后非空白，否则嵌入 422「获取小程序码参数出错，请检查.」；写入 scene id=）",
					required = true, example = "101")
					@RequestParam(value = "item_id", required = false) String itemId,
			@Parameter(description = "分销员 ID（必填；trim 后非空白，否则嵌入 422「获取小程序码参数出错，请检查.」；写入 scene dtid=）",
					required = true, example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorId,
			@Parameter(description = "操作来源（可选；仅兼容接收，不影响码生成路径）", required = false)
					@RequestParam(value = "operate_source", required = false) String operateSource) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		byte[] body = distributionGoodsWxaCodeStreamService.buildJpegBytes(companyId, itemId, distributorId);
		return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(body);
	}

	@Operation(
			summary = "预警库存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "store 必填（1–2147483647 整数；Number 须整值（Double/Float 小数拒绝）、BigDecimal longValueExact、字符串 trim 解析；"
							+ "null/空白/非数字/小数/越界/非法类型 → 包装 422「预警库存最少为1」）。"
							+ "operator_type trim==\"supplier\"（大小写敏感）→ JWT operator_id 必填（缺失/非数字 → 包装 422「operator_id 缺失或无效」），写供应商预警，不读 distributor_id；"
							+ "否则 distributor_id 可选（键缺失/null/空白 → 0；Number/数字串 → long；非数字串/非法类型 → 包装 422「distributor_id 格式无效」）："
							+ ">0 → 店铺预警；≤0 → 平台预警。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.items.warning_store) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用：Redis 预警阈值写入（供应商 companyId+operatorId / 店铺 companyId+distributorId / 平台 companyId），无 DB 写；"
							+ "类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.items.warning_store",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "预警库存入参（@FlexibleBody；store 必填；distributor_id 可选；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsWarningStoreSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "platform",
														summary = "平台预警阈值",
														value = "{\"store\":10}"),
												@ExampleObject(
														name = "distributor",
														summary = "店铺预警阈值",
														value = "{\"store\":5,\"distributor_id\":1}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsWarningStoreSetSuccessEnvelopeDoc.class,
													GoodsItemsWarningStoreSetBizFailEnvelopeDoc.class,
													GoodsItemsWarningStoreSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-store",
											summary = "store 缺省/非法/越界（包装 422）",
											value = "{\"data\":{\"message\":\"预警库存最少为1\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-distributor",
											summary = "distributor_id 非数字串（包装 422）",
											value = "{\"data\":{\"message\":\"distributor_id 格式无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.items.warning_store】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.items.warning_store")
	@PostMapping(value = "/warning_store", name = "预警库存")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> setItemWarningStore(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		long companyId = readRequiredLong(ud, "company_id");
		int store = parseRequiredStoreForSetItemWarningStore(merged.get("store"));
		String operatorType = ud.get("operator_type") != null ? ud.get("operator_type").toString() : "";
		if ("supplier".equals(operatorType.trim())) {
			long operatorId = readRequiredLong(ud, "operator_id");
			itemWarningStoreWriteService.applyWarningStore(companyId, store, operatorType, operatorId, 0L);
		} else {
			long distributorId = parseDistributorIdForWarningStore(merged);
			itemWarningStoreWriteService.applyWarningStore(companyId, store, operatorType, 0L, distributorId);
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "商品排序",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）；"
							+ "item_id 经 readRequiredLong(merged)（缺失/非数字 → 包装 422「item_id 缺失或无效」）。"
							+ "sort 必填（0–2147483647 整数；null/非数字/负数/超 int/非整数值小数 → 包装 422「请填写排序编号」）。"
							+ "operate_source 可选（trim 后精确 \"supplier\" → 供应商分支）。"
							+ "行不存在/他公司 → 包装 422「请确认您的商品信息后再提交。」。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.items.sort) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用：平台 UPDATE items.sort（按 item_id）；supplier 分支 UPDATE supplier_items.sort + updated（不置 is_sync_platform=0）；"
							+ "类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.items.sort",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "商品排序入参（@FlexibleBody；item_id/sort 必填；operate_source 可选；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsSortSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "platform",
														summary = "平台商品排序",
														value = "{\"item_id\":101,\"sort\":1}"),
												@ExampleObject(
														name = "supplier",
														summary = "供应商商品排序",
														value = "{\"item_id\":201,\"sort\":2,\"operate_source\":\"supplier\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsSortSetSuccessEnvelopeDoc.class,
													GoodsItemsSortSetBizFailEnvelopeDoc.class,
													GoodsItemsSortSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-item-id",
											summary = "item_id 缺失/非数字（包装 422）",
											value = "{\"data\":{\"message\":\"item_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-sort",
											summary = "sort 非法（包装 422）",
											value = "{\"data\":{\"message\":\"请填写排序编号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-item-not-found",
											summary = "行不存在/他公司（包装 422）",
											value = "{\"data\":{\"message\":\"请确认您的商品信息后再提交。\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.items.sort】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.items.sort")
	@PostMapping(value = "/setItemsSort", name = "商品排序")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> setItemsSort(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		long itemId = readRequiredLong(merged, "item_id");
		int sort = parseRequiredSort(merged.get("sort"));
		Object osRaw = merged.get("operate_source");
		String operateSource = (osRaw == null) ? "" : osRaw.toString().trim();
		itemsSortUpdateService.setItemsSort(companyId, itemId, sort, operateSource);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "批量库存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "items 必填：对象数组 [{item_id,store,is_default?}] 或等价 JSON 串；null/空白串/空数组 → 包装 422「未指定商品」；"
							+ "非法 JSON/非数组/元素非对象 → 包装 422「items 格式错误」；item_id ≥1 整数（小数须有限整数值）否则 → 包装 422「商品id必填」；"
							+ "store 0–999999999 整数否则 → 包装 422「库存为0-999999999的整数」；is_default trim 后精确 \"true\" → item_id 按 default_item_id 处理（SPU 全部 SKU）。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）；operator_type 取 JWT（supplier → 供应商分支）；"
							+ "operate_source=\"supplier\"（trim 精确）强制供应商分支（覆盖 JWT operator_type）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.store.upate，别名拼写以代码为准) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**（无匹配行亦 true）。"
							+ "副作用（逐行，无批量事务，中途失败前面已更新）：平台 UPDATE items.store（is_default=true 按 default_item_id 更新 SPU 全部 SKU，否则按 item_id；命中后 Redis item_store 覆盖）；"
							+ "supplier 分支 UPDATE supplier_items.store + audit_status=processing + updated（按 item_id 或 default_item_id）+ Redis 供应商库存写入；"
							+ "类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.store.upate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "批量库存入参（@FlexibleBody；items 必填；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsStoreUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "sku-store",
														summary = "按 SKU 更新库存",
														value = "{\"items\":[{\"item_id\":101,\"store\":100},{\"item_id\":102,\"store\":0}]}"),
												@ExampleObject(
														name = "spu-store",
														summary = "按 SPU 更新全部 SKU（is_default=true）",
														value = "{\"items\":[{\"item_id\":11,\"store\":50,\"is_default\":\"true\"}]}"),
												@ExampleObject(
														name = "supplier-string",
														summary = "供应商分支 + items JSON 串形态",
														value =
																"{\"operate_source\":\"supplier\",\"items\":\"[{\\\"item_id\\\":201,\\\"store\\\":8}]\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsStoreUpdateSuccessEnvelopeDoc.class,
													GoodsItemsStoreUpdateBizFailEnvelopeDoc.class,
													GoodsItemsStoreUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-items-required",
											summary = "items 缺省/空（包装 422）",
											value = "{\"data\":{\"message\":\"未指定商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-items-format",
											summary = "items 格式错误（包装 422）",
											value = "{\"data\":{\"message\":\"items 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-item-id",
											summary = "item_id 缺省/非数字/≤0（包装 422）",
											value = "{\"data\":{\"message\":\"商品id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-store",
											summary = "store 非整数/越界（包装 422）",
											value = "{\"data\":{\"message\":\"库存为0-999999999的整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.store.upate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.store.upate")
	@PutMapping(value = "/itemstoreupdate", name = "批量库存")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> batchUpdateItemStore(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		long companyId = readRequiredLong(ud, "company_id");
		Object opRaw = ud.get("operator_type");
		String operatorType = opRaw == null ? "" : opRaw.toString();
		Object osRaw = merged.get("operate_source");
		if (osRaw != null && "supplier".equals(String.valueOf(osRaw).trim())) {
			operatorType = "supplier";
		}
		Object itemsRaw = merged.get("items");
		List<ItemStoreBatchRow> rows = itemsBatchStoreRequestParser.parseAndValidateRows(itemsRaw);
		itemsBatchUpdateStoreOrchestrator.batchUpdate(companyId, operatorType, rows);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "批量状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body；"
							+ "JWT operator_type 注入 merged 覆盖 body 同名键；company_id/operator_id 经 readRequiredLong（缺失/非数字 → 包装 422「{key} 缺失或无效」）；merchant_id 可选（null/空白/非数字 → null）。"
							+ "items 与 query 二选一：items 为对象数组 [{goods_id}]（SPU ID）或 JSON 串（空白 → [] → 包装 422「未指定商品」；非法 JSON → 包装 422「items 格式错误」）；"
							+ "非数组/元素非对象/goods_id 缺省/空白/非数字 → 包装 422「商品id必填」。"
							+ "query 真值（对象/JSON 对象串；null/false/0/\"\"/\"0\"/空集合/空 map → 假；其他类型 → 包装 422「参数类型错误」；非法 JSON/非对象根 → 视为缺省）→ 过滤选品替代 items："
							+ "支持 item_type（缺省 services）/rebate（仅 0..3）/brand_id/consume_type/templates_id/rebate_type/nospec/item_name/keywords/regions_id/main_cat_id/"
							+ "approve_status（processing/rejected → audit_status）/special_type（normal/drug）/store_gt/store_lt/price_gt/price_lt/distributor_id（merchant 取有效店铺交集）/"
							+ "item_id/category/tag_id/item_bn/is_sku；无命中 → no-op 成功；query 数值键非数字 → 真实 500。"
							+ "status 必填非空白（否则 → 包装 422「状态必填」），**代码不校验枚举，原样写入 items.approve_status**（库值 onsale/offline_sale/instock/only_show）；"
							+ "onsale 且供应商关联商品不可售 → 包装 422「供应商商品不可售」；非 instock 且处方药未开启医药行业配置 → 包装 422「处方药商品需要开启医药行业配置才能上架」；"
							+ "非 instock 且处方药待审核（audit_status 1/3）→ 包装 422「处方药商品【{item_name}】审核通过后才能上架」。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.status.upate，别名拼写以代码为准) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**（query 无命中 no-op 亦 true）。"
							+ "副作用（逐 goods_id，无批量事务，中途失败前面已更新）：UPDATE items.approve_status（按 company_id+goods_id，SPU 全部 SKU）"
							+ "+ 异步 enqueue ItemBatchEditStatusEventJob；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.status.upate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "批量状态入参（@FlexibleBody；status 必填；items 与 query 二选一；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsStatusUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "items-onsale",
														summary = "按 SPU 列表上架",
														value = "{\"items\":[{\"goods_id\":11},{\"goods_id\":12}],\"status\":\"onsale\"}"),
												@ExampleObject(
														name = "items-string",
														summary = "items JSON 串形态",
														value = "{\"items\":\"[{\\\"goods_id\\\":11}]\",\"status\":\"instock\"}"),
												@ExampleObject(
														name = "query-instock",
														summary = "过滤选品下架（query 替代 items）",
														value = "{\"query\":{\"item_type\":\"normal\",\"approve_status\":\"onsale\"},\"status\":\"instock\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsStatusUpdateSuccessEnvelopeDoc.class,
													GoodsItemsStatusUpdateBizFailEnvelopeDoc.class,
													GoodsItemsStatusUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-items-required",
											summary = "items/query 均缺省（包装 422）",
											value = "{\"data\":{\"message\":\"未指定商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-items-format",
											summary = "items JSON 串非法（包装 422）",
											value = "{\"data\":{\"message\":\"items 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-goods-id-required",
											summary = "goods_id 缺省/非数字（包装 422）",
											value = "{\"data\":{\"message\":\"商品id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-status-required",
											summary = "status 空白（包装 422）",
											value = "{\"data\":{\"message\":\"状态必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-query-type",
											summary = "query 类型错误（包装 422）",
											value = "{\"data\":{\"message\":\"参数类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-supplier-not-saleable",
											summary = "上架供应商不可售商品（包装 422）",
											value = "{\"data\":{\"message\":\"供应商商品不可售\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-pharma-config",
											summary = "处方药未开启医药配置（包装 422）",
											value = "{\"data\":{\"message\":\"处方药商品需要开启医药行业配置才能上架\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-pharma-audit",
											summary = "处方药待审核（包装 422）",
											value = "{\"data\":{\"message\":\"处方药商品【口罩】审核通过后才能上架\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.status.upate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；query 数值键（store_gt/store_lt/price_gt/price_lt）非数字等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.status.upate")
	@PutMapping(value = "/itemstatusupdate", name = "批量状态")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> batchUpdateItemStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		decodeItemsStringForBatchItemStatus(merged);
		long companyId = readRequiredLong(ud, "company_id");
		long operatorId = readRequiredLong(ud, "operator_id");
		String operatorType = opTypeJwt != null ? opTypeJwt.toString() : "";
		Long merchantId = parseMerchantIdFromJwt(ud);
		goodsItemsBatchApproveStatusService.batchUpdate(request, companyId, operatorId, operatorType, merchantId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private void decodeItemsStringForBatchItemStatus(Map<String, Object> merged) {
		Object it = merged.get("items");
		if (it instanceof String s) {
			if (!StringUtils.hasText(s.trim())) {
				merged.put("items", List.of());
				return;
			}
			try {
				merged.put("items", objectMapper.readValue(s, Object.class));
			} catch (Exception e) {
				throw new BadRequestException("items 格式错误");
			}
		}
	}

	private static Long parseMerchantIdFromJwt(Map<?, ?> ud) {
		Object mid = ud.get("merchant_id");
		if (mid == null) {
			return null;
		}
		if (mid instanceof Number n) {
			return n.longValue();
		}
		String t = mid.toString().trim();
		if (!StringUtils.hasText(t)) {
			return null;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	@Operation(
			summary = "价格库存上下架",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "goods_id/item_id 二选一定位（goods_id 优先；单值/数组；≥1 整数，≤0/非数字 → 包装 422「请指定商品」；平台取首个 ID，supplier 取全部）；"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）；operator_type 取 JWT（trim 后精确 \"supplier\" → 供应商分支）。"
							+ "更新字段至少一项（price/cost_price/market_price/store/rebate/rebate_type/status/is_market/audit_status，否则 → 包装 422「params 错误」）："
							+ "price 元转分（×100 HALF_UP；非法/溢出 → 包装 422「价格格式错误」；平台：商品不存在 → 包装 422「商品不存在」；≤0 且非赠品 → 包装 422「非赠品价格须为正」；"
							+ "拼团活动价高于售价 → 包装 422「拼团名称【{name}】的活动价格大于商品价格，请检查后再提交！」；会员价高于售价 → 包装 422「商品会员价大于销售价，请检查后再提交！」）；"
							+ "cost_price/market_price 元转分（0 忽略；溢出 → 价格格式错误；非数字 → 真实 500）；store/rebate 整数（非数字/超 int → params 错误）；"
							+ "status → approve_status、audit_status → audit_status 原样写入（无枚举校验；audit_status=processing 附加过滤仅更新 submiting/submitting/rejected 行）；"
							+ "is_market 归一 0/1（supplier 分支：真值 → 仅更新 is_market=0 行并置 onsale；假值 → 仅更新 is_market=1 行并置 instock，覆盖 status；不改 audit_status）。"
							+ "平台且 item_id 定位时 item_name/brief/intro 触发多语言 upsert（country_code 解析，缺省回落 Accept-Language/zh-CN）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.itemsupdate) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**（supplier 无匹配行 no-op 亦 true）。"
							+ "副作用：平台 UPDATE items（首个 ID，上述列）+ 多语言 upsert + 搜索索引 upsert 扇出；supplier UPDATE supplier_items（全部匹配行）；仅 is_market/store（及 is_market 联动 approve_status）时不置 is_sync_platform=0；"
							+ "类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.itemsupdate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "价格库存上下架入参（@FlexibleBody；goods_id/item_id 二选一 + 至少一个更新字段；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsPriceStoreUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "price-store",
														summary = "按 SKU 改价改库存",
														value = "{\"item_id\":101,\"price\":\"99.90\",\"store\":100}"),
												@ExampleObject(
														name = "spu-onsale",
														summary = "按 SPU 上架",
														value = "{\"goods_id\":11,\"status\":\"onsale\"}"),
												@ExampleObject(
														name = "submit-audit",
														summary = "提交审核（仅待审/驳回行）",
														value = "{\"item_id\":[101,102],\"audit_status\":\"processing\"}"),
												@ExampleObject(
														name = "supplier-market",
														summary = "供应商可售控制（supplier 操作员）",
														value = "{\"goods_id\":[11,12],\"is_market\":1}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsPriceStoreUpdateSuccessEnvelopeDoc.class,
													GoodsItemsPriceStoreUpdateBizFailEnvelopeDoc.class,
													GoodsItemsPriceStoreUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-params",
											summary = "无更新字段/store 非整数（包装 422）",
											value = "{\"data\":{\"message\":\"params 错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-item-required",
											summary = "goods_id/item_id 缺省/非法（包装 422）",
											value = "{\"data\":{\"message\":\"请指定商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-price-format",
											summary = "price 非法/溢出（包装 422）",
											value = "{\"data\":{\"message\":\"价格格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-not-exist",
											summary = "平台改价商品不存在（包装 422）",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-price-positive",
											summary = "非赠品价格≤0（包装 422）",
											value = "{\"data\":{\"message\":\"非赠品价格须为正\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-group-price",
											summary = "拼团活动价高于售价（包装 422）",
											value =
													"{\"data\":{\"message\":\"拼团名称【年中拼团】的活动价格大于商品价格，请检查后再提交！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-member-price",
											summary = "会员价高于售价（包装 422）",
											value = "{\"data\":{\"message\":\"商品会员价大于销售价，请检查后再提交！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.itemsupdate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；cost_price/market_price 非数字（BigDecimal 未捕获）等也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.itemsupdate")
	@PutMapping(value = "/itemsupdate", name = "价格库存上下架")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateItemsPriceStoreStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		String operatorType = ud.get("operator_type") == null ? "" : ud.get("operator_type").toString().trim();
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		itemsPriceStoreStatusWriteService.updateFromRequest(companyId, operatorType, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "返利配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "**键名 rebateConf（驼峰）**必填：对象数组或等价 JSON 数组字符串；null/空白串 → 包装 422「rebateConf 不能为空」；"
							+ "元素非对象 → 包装 422「rebateConf 须为对象数组」；非法 JSON 数组 → 包装 422「rebateConf 不是合法 JSON 数组」；其他类型 → 包装 422「rebateConf 格式错误」。"
							+ "行固定键 item_id（必填，数字/数字串；缺失/非数字 → 包装 422「每项必须包含有效的 item_id」）；行内其余键动态透传（去除 item_id 后原样序列化写入 items.rebate_conf）。"
							+ "rebate_type 可选（trim 非空白才生效，缺省 default；原样写入 items.rebate_type，无枚举校验）。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.rebateconf) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**（无匹配行 no-op 亦 true）。"
							+ "副作用（逐行，无批量事务）：UPDATE items.rebate_conf + rebate_type + updated（按 item_id+company_id，无存在性校验）；"
							+ "类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.rebateconf",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "返利配置入参（@FlexibleBody；rebateConf 必填；rebate_type 可选；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsRebateConfSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "array",
														summary = "对象数组形态",
														value =
																"{\"rebateConf\":[{\"item_id\":101,\"profit\":10,\"popularize_profit\":5}],"
																		+ "\"rebate_type\":\"default\"}"),
												@ExampleObject(
														name = "json-string",
														summary = "JSON 数组字符串形态",
														value =
																"{\"rebateConf\":\"[{\\\"item_id\\\":101,\\\"profit\\\":10}]\",\"rebate_type\":\"default\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsRebateConfSaveSuccessEnvelopeDoc.class,
													GoodsRebateConfSaveBizFailEnvelopeDoc.class,
													GoodsRebateConfSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-conf-required",
											summary = "rebateConf 缺省/空白（包装 422）",
											value = "{\"data\":{\"message\":\"rebateConf 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-conf-array",
											summary = "rebateConf 元素非对象（包装 422）",
											value = "{\"data\":{\"message\":\"rebateConf 须为对象数组\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-conf-json",
											summary = "rebateConf JSON 串非法（包装 422）",
											value = "{\"data\":{\"message\":\"rebateConf 不是合法 JSON 数组\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-item-id",
											summary = "行 item_id 缺失/非数字（包装 422）",
											value = "{\"data\":{\"message\":\"每项必须包含有效的 item_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.rebateconf】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.rebateconf")
	@PostMapping(value = "/rebateconf", name = "返利配置")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateItemsRebateConf(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Object rebateConfRaw = merged.get("rebateConf");
		String rebateTypeStringOrNull = null;
		Object rt = merged.get("rebate_type");
		if (rt != null) {
			String ts = rt.toString().trim();
			if (StringUtils.hasText(ts)) {
				rebateTypeStringOrNull = ts;
			}
		}
		itemsRebateConfUpdateService.updateRebateConf(companyId, rebateTypeStringOrNull, rebateConfRaw);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "优惠券商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」；company_id 缺失/非数字 → BadRequest「company_id 缺失或无效」。"
							+ "**本方法无 @DingoResponse（类级亦无）：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "路径 coupon_id：空白/\"0\"/非数字 → **成功空列表形态** {total_count:0,list:[]}（不报错）。"
							+ "查询 rel_items（kaquan）company_id+card_id，item_id 升序取前 1000 行：无关联 → 空形态；"
							+ "关联行 item_id 全 ≤0/null → 公司全量前 1000（item_id 升序，total_count 为公司商品总数）；"
							+ "否则关联 ID 去重保序，total_count 为命中 ID 计数，list 按关联顺序。"
							+ "行 = GoodsItemsListRowMapper.toRow 标准行（全量键见 GoodsItemsListRow）+ 多语言覆盖 item_name/brief/intro"
							+ "（query country_code / Accept-Language）+ type_labels（items_rel_type，created 倒序，11 键 camelCase）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**。只读，无写库。"
							+ "@Activated(getGoodsByCoupon.get) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【getGoodsByCoupon.get】」/「未激活」）。",
			operationId = "getGoodsByCoupon.get",
			parameters = {
				@Parameter(
						name = "country_code",
						in = ParameterIn.QUERY,
						description = "语言标签（可选；多语言覆盖 item_name/brief/intro；缺省回落 Accept-Language/zh-CN）",
						required = false,
						example = "zh-CN"),
				@Parameter(
						name = "Accept-Language",
						in = ParameterIn.HEADER,
						description = "语言回落（可选；query country_code 缺失时生效；支持 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU 及别名）",
						required = false,
						example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}；"
								+ "list 为商品标准行（toRow 全量键 + 多语言 + type_labels，见 GoodsItemsListRow）；"
								+ "coupon_id 非法/无关联 → {total_count:0,list:[]}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsByCouponSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中（行仅示意部分键，全量见 GoodsItemsListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"item_id\":101,\"goods_id\":11,\"item_name\":\"口罩\",\"price\":10000,"
															+ "\"store\":100,\"nospec\":true,\"item_type\":\"normal\","
															+ "\"approve_status\":\"onsale\",\"type_labels\":[],\"itemId\":101,"
															+ "\"itemName\":\"口罩\",\"companyId\":1}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "coupon_id 非法/无关联",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——company_id 缺失或无效。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsByCouponPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-company",
												value = "{\"code\":400,\"msg\":\"company_id 缺失或无效\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsByCouponPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——@Activated(getGoodsByCoupon.get) 失败"
								+ "（您没有操作权限【getGoodsByCoupon.get】 / 未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsByCouponPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												value = "{\"code\":422,\"msg\":\"您没有操作权限【getGoodsByCoupon.get】\"}"))),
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
	@Activated(routeAlias = "getGoodsByCoupon.get")
	@GetMapping(value = "/goodsbycoupon/{coupon_id}", name = "优惠券商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> getGoodsByCoupon(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "优惠券 ID（card_id；空白/\"0\"/非数字 → 成功空列表形态，不报错）", example = "1")
					@PathVariable("coupon_id") String couponId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> data = goodsItemsByCouponService.getGoodsByCoupon(companyId, couponId, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "设置关键词",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "content 必填 String 且 trim 非空白；distributor_id 缺省/null/空白 → 0（全店默认），整数；id 缺省/null/空白 → 新增，存在 → 更新本公司行（≥1 整数）。"
							+ "校验失败 → 包装 422「参数必填.」+ errors：content → [validation.required]（null/空白）/[validation.string]（非 String）；"
							+ "distributor_id → [validation.integer]；id → [validation.integer]/[validation.min.numeric]（<1）。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "更新：id 不存在/他公司 → 包装 422「记录不存在」；更新/刷新失败 → 包装 422「未查询到更新数据」；distributor_id 非 0 才覆盖原值。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,errors][,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.Keywords.set) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{id,company_id,distributor_id,content}}**（关键词行；更新取刷新后行，新增取插入实体）。"
							+ "副作用（事务）：id 缺省 INSERT item_keywords；id 存在 UPDATE（distributor_id 非 0 才覆盖 + content）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.Keywords.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "设置关键词入参（@FlexibleBody；content 必填；id 缺省新增/存在更新；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsKeywordsSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "insert",
														summary = "新增全店关键词",
														value = "{\"content\":\"口罩\"}"),
												@ExampleObject(
														name = "insert-shop",
														summary = "新增店铺关键词",
														value = "{\"content\":\"口罩\",\"distributor_id\":7}"),
												@ExampleObject(
														name = "update",
														summary = "更新关键词",
														value = "{\"id\":1,\"content\":\"医用口罩\",\"distributor_id\":7}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={id,company_id,distributor_id,content}；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422[,errors]}}；@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsKeywordsSetSuccessEnvelopeDoc.class,
													GoodsKeywordsSetBizFailEnvelopeDoc.class,
													GoodsKeywordsSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增/更新成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"distributor_id\":0,\"content\":\"口罩\"}}"),
									@ExampleObject(
											name = "biz-content-required",
											summary = "content 缺省/空白（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"参数必填.\",\"status_code\":422,"
															+ "\"errors\":{\"content\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "biz-content-string",
											summary = "content 非 String（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"参数必填.\",\"status_code\":422,"
															+ "\"errors\":{\"content\":[\"validation.string\"]}}}"),
									@ExampleObject(
											name = "biz-id-min",
											summary = "id <1（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"参数必填.\",\"status_code\":422,"
															+ "\"errors\":{\"id\":[\"validation.min.numeric\"]}}}"),
									@ExampleObject(
											name = "biz-not-exist",
											summary = "id 不存在/他公司（包装 422）",
											value = "{\"data\":{\"message\":\"记录不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.Keywords.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.Keywords.set")
	@PostMapping(value = "/keywords", name = "设置关键词")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> setKeywords(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		validateKeywordsMerged(merged);
		long companyId = readRequiredLong(ud, "company_id");
		long distributorId = parseOptionalDistributorId(merged);
		Long idOrNull = parseOptionalKeywordId(merged);
		String content = ((String) merged.get("content")).trim();
		Map<String, Object> row = goodsKeywordsWriteService.addKeywords(companyId, idOrNull, distributorId, content);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "删除关键词",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "路径 id 按前导数字宽松解析（LeadingNumberParser：trim 取前导数字；无数字/空 → 0；溢出 → Long.MIN/MAX），**不产生校验失败**；"
							+ "删除 0/不存在/他公司行均 no-op 成功（幂等）。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.Keywords.delete) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**（固定 true）。"
							+ "副作用（事务）：DELETE item_keywords WHERE company_id + id（无存在性校验）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.Keywords.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}（幂等）；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsKeywordsDeleteSuccessEnvelopeDoc.class,
													GoodsKeywordsDeleteBizFailEnvelopeDoc.class,
													GoodsKeywordsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（无匹配行亦 true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.Keywords.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.Keywords.delete")
	@DeleteMapping(value = "/keywords/{id}", name = "删除关键词")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> delKeywords(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "关键词 ID（前导数字宽松解析；无数字/空 → 0，no-op 成功；不存在/他公司亦 no-op 成功）", example = "1")
					@PathVariable("id") String id) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long keywordId = parseKeywordDeletePathId(id);
		goodsKeywordsWriteService.deleteByCompanyAndKeywordId(companyId, keywordId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "获取关键词",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "query：distributor_id 非 0 → eq 过滤（0/缺省 → 不过滤）；content trim → LIKE 模糊；page 缺省 1（<1 回落 1）；pageSize 缺省 10（<1 回落 10）；"
							+ "page/pageSize/distributor_id 非数字 → 绑定失败 → 真实 400 plain「参数类型错误: {参数名}」（MethodArgumentTypeMismatch，Advice 不处理）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.Keywords.get) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "查询 item_keywords：company_id eq + distributor_id eq（可选）+ content LIKE（可选），id 升序分页。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**；行 4 键 id/company_id/distributor_id（null → 0）/content。只读，无写库。",
			operationId = "goods.Keywords.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={total_count,list}（无命中 total_count=0、list=[]）；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsKeywordsListSuccessEnvelopeDoc.class,
													GoodsKeywordsListBizFailEnvelopeDoc.class,
													GoodsKeywordsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"id\":1,\"company_id\":1,\"distributor_id\":0,\"content\":\"口罩\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.Keywords.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（query 参数绑定失败，标准 ApiResult 无 data）：参数类型错误: page / 参数类型错误: pageSize / 参数类型错误: distributor_id。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsKeywordsListPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-page-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.Keywords.get")
	@GetMapping(value = "/keywords", name = "获取关键词")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> getKeywords(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "店铺 ID（可选；非 0 → eq 过滤；0/缺省 → 不过滤；非数字 → 真实 400「参数类型错误: distributor_id」）", example = "0")
					@RequestParam(value = "distributor_id", required = false) Long distributorId,
			@Parameter(description = "关键词内容（可选；trim → LIKE 模糊过滤）", example = "口罩")
					@RequestParam(value = "content", required = false) String content,
			@Parameter(description = "页码（可选；缺省 1；<1 回落 1；非数字 → 真实 400「参数类型错误: page」）", example = "1")
					@RequestParam(value = "page", defaultValue = "1") long page,
			@Parameter(description = "每页条数（可选；缺省 10；<1 回落 10；非数字 → 真实 400「参数类型错误: pageSize」）", example = "10")
					@RequestParam(value = "pageSize", defaultValue = "10") long pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Long distributorIdEqOrNull = (distributorId != null && distributorId != 0L) ? distributorId : null;
		Map<String, Object> data = goodsKeywordsQueryService.listKeywords(
				companyId, distributorIdEqOrNull, content, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "关键词详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "query id 必填（≥1 整数）：null/空白 → 包装 422「参数必填.」+ errors{id:[validation.required]}；非数字 → errors{id:[validation.integer]}；"
							+ "<1 → errors{id:[validation.min.numeric]}。company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "查询 item_keywords 本公司行：命中 → data 为行 {id,company_id,distributor_id(null→0),content}；"
							+ "**未命中/他公司/公司为空 → 成功空列表形态 data=[]（HTTP 200，不报错）**。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,errors][,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.Keywords.getByShop) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**（行或 []）。只读，无写库。",
			operationId = "goods.Keywords.getByShop")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：命中 → 标准 ApiResult data={id,company_id,distributor_id,content}；未命中/他公司 → data=[]；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422[,errors]}}；@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsKeywordsDetailSuccessEnvelopeDoc.class,
													GoodsKeywordsDetailEmptyEnvelopeDoc.class,
													GoodsKeywordsDetailBizFailEnvelopeDoc.class,
													GoodsKeywordsDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "本公司行命中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"distributor_id\":0,\"content\":\"口罩\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未命中/他公司（空列表形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "biz-id-required",
											summary = "id 缺省/空白（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"参数必填.\",\"status_code\":422,"
															+ "\"errors\":{\"id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "biz-id-integer",
											summary = "id 非数字（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"参数必填.\",\"status_code\":422,"
															+ "\"errors\":{\"id\":[\"validation.integer\"]}}}"),
									@ExampleObject(
											name = "biz-id-min",
											summary = "id <1（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"参数必填.\",\"status_code\":422,"
															+ "\"errors\":{\"id\":[\"validation.min.numeric\"]}}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.Keywords.getByShop】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.Keywords.getByShop")
	@GetMapping(value = "/keywordsDetail", name = "关键词详情")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Object>> getKeyWordsDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "关键词 ID（必填；≥1 整数；null/空白 → 包装 422 errors.id validation.required；非数字 → validation.integer；<1 → validation.min.numeric）",
					required = true, example = "1")
					@RequestParam(value = "id", required = false) String id) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long idVal = parseKeywordsDetailQueryId(id);
		Map<String, Object> row = goodsKeywordsQueryService.getInfoById(companyId, idVal);
		if (row == null) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "批量赠品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "**item_id 键语义为 goods_id（产品 SPU ID）**：多形态（数字/数字串 → 单值；数组 → 批量；对象 → values）；"
							+ "null/空 → 包装 422「未指定商品」；元素 null/空白/非数字/其他类型 → 包装 422「商品id无效」。"
							+ "status 必填，trim 后精确 \"true\"/\"false\"（区分大小写），否则 → 包装 422「状态必填,且必须是 true 或 false」。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）；operator_type 取 JWT（supplier 忽略大小写 → 供应商分支）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）："
							+ "status=false 且存在 0 元 SKU → 422「存在价格设置为0元的商品无法设置为非赠品，请检查后再次提交」；"
							+ "status=true 且存在未结束秒杀/拼团/限购/营销/套餐/砍价活动 → 422「无法被设置为赠品」；"
							+ "@Activated(goods.isgift.upate，别名拼写以代码为准) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**（无匹配行/空更新亦 true）。"
							+ "副作用（逐 goods_id，无批量事务，中途失败前面已更新）：平台 UPDATE items.is_gift（按 goods_id）；"
							+ "supplier 操作员 UPDATE supplier_items.is_gift + audit_status=processing，并双写关联平台 items.is_gift；"
							+ "类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.isgift.upate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "批量赠品入参（@FlexibleBody；item_id/status 必填；item_id 语义 goods_id SPU；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsIsgiftUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "batch-gift",
														summary = "批量设为赠品",
														value = "{\"item_id\":[11,12],\"status\":\"true\"}"),
												@ExampleObject(
														name = "single-non-gift",
														summary = "单 SPU 取消赠品（数字/数字串形态）",
														value = "{\"item_id\":11,\"status\":\"false\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsIsgiftUpdateSuccessEnvelopeDoc.class,
													GoodsItemsIsgiftUpdateBizFailEnvelopeDoc.class,
													GoodsItemsIsgiftUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-items-required",
											summary = "item_id 缺省/空（包装 422）",
											value = "{\"data\":{\"message\":\"未指定商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-items-invalid",
											summary = "item_id 元素非数字（包装 422）",
											value = "{\"data\":{\"message\":\"商品id无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-status-invalid",
											summary = "status 非 true/false（包装 422）",
											value = "{\"data\":{\"message\":\"状态必填,且必须是 true 或 false\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-zero-price",
											summary = "取消赠品存在 0 元 SKU（包装 422）",
											value =
													"{\"data\":{\"message\":\"存在价格设置为0元的商品无法设置为非赠品，请检查后再次提交\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-activity-guard",
											summary = "设为赠品存在未结束活动（包装 422）",
											value = "{\"data\":{\"message\":\"无法被设置为赠品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.isgift.upate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.isgift.upate")
	@PutMapping(value = "/itemsisgiftupdate", name = "批量赠品")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> batchUpdateItemIsgift(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		String operatorType = ud.get("operator_type") != null ? ud.get("operator_type").toString() : "";
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		List<Long> goodsIds = parseRequiredGoodsIdsForIsGiftUpdate(merged.get("item_id"));
		Object st = merged.get("status");
		if (st == null) {
			throw new BadRequestException("状态必填,且必须是 true 或 false");
		}
		String statusString = st.toString().trim();
		if (!StringUtils.hasText(statusString) || (!"true".equals(statusString) && !"false".equals(statusString))) {
			throw new BadRequestException("状态必填,且必须是 true 或 false");
		}
		itemsIsGiftBatchUpdateService.batchUpdateItemGift(companyId, operatorType, goodsIds, statusString);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "同步药品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "goods_id 必填（SPU ID；多形态：数字 → 单值；逗号串 → 拆分（空白段跳过）；数组 → 批量）；"
							+ "null/空白串/空数组/解析空 → 包装 422「请选择要同步的商品」；非数字段/元素/其他类型 → 包装 422「goods_id 格式错误」。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "查询 items 按 goods_id（**不按公司过滤**）：无匹配 → 包装 422「商品不存在」；逐 SKU 守卫："
							+ "is_medicine≠1 → 包装 422「商品【{item_name}】非药品」；无 normal 药品行 → 包装 422「商品【{item_name}】药品数据缺失」；"
							+ "audit_status=2 → 包装 422「商品【{item_name}】药品审核已通过」（item_name 经多语言覆盖，Accept-Language/country_code）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.medicineItems.sync) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（无批量事务，中途失败前面已派发）：逐 SKU 派发 MedicineSubmitAuditPayload 提交审核事件（异步）"
							+ "+ UPDATE items_medicine.audit_status=1（待审核）+ updated（item_type=normal 行）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.medicineItems.sync",
			parameters = {
				@Parameter(name = "country_code", in = ParameterIn.QUERY, description = "语言标签（可选；多语言覆盖 item_name（用于事件载荷/错误文案）；缺省回落 Accept-Language/zh-CN）", example = "zh-CN"),
				@Parameter(name = "Accept-Language", in = ParameterIn.HEADER, description = "语言回落（可选；query country_code 缺失时生效）", example = "zh-CN")
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "同步药品入参（@FlexibleBody；goods_id 必填；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsMedicineSyncBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "batch",
														summary = "批量同步",
														value = "{\"goods_id\":[11,12]}"),
												@ExampleObject(
														name = "comma-string",
														summary = "逗号串形态",
														value = "{\"goods_id\":\"11,12\"}"),
												@ExampleObject(
														name = "single",
														summary = "单 SPU（数字形态）",
														value = "{\"goods_id\":11}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsMedicineSyncSuccessEnvelopeDoc.class,
													GoodsMedicineSyncBizFailEnvelopeDoc.class,
													GoodsMedicineSyncActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "同步成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-goods-required",
											summary = "goods_id 缺省/空（包装 422）",
											value = "{\"data\":{\"message\":\"请选择要同步的商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-goods-format",
											summary = "goods_id 非数字（包装 422）",
											value = "{\"data\":{\"message\":\"goods_id 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-not-exist",
											summary = "goods_id 无匹配行（包装 422）",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-not-medicine",
											summary = "非药品（包装 422）",
											value = "{\"data\":{\"message\":\"商品【口罩】非药品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-medicine-missing",
											summary = "药品数据缺失（包装 422）",
											value = "{\"data\":{\"message\":\"商品【阿莫西林】药品数据缺失\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-audit-passed",
											summary = "药品审核已通过（包装 422）",
											value = "{\"data\":{\"message\":\"商品【阿莫西林】药品审核已通过\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.medicineItems.sync】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.medicineItems.sync")
	@PostMapping(value = "/medicineItems/sync", name = "同步药品")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> syncMedicine(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		List<Long> goodsIds = parseRequiredGoodsIdList(merged.get("goods_id"));
		itemsMedicineService.syncMedicine(request, companyId, goodsIds);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "商品参数",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "方法级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body；"
							+ "attribute_id/attribute_value 必填；company_id 由 JWT readRequiredLong 注入覆盖（body 同名键无效，缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（方法级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）："
							+ "attribute_id 空白 → 422「必须填写attribute_id」；非数字/<1 → 422「attribute_id 缺失或无效」；attribute_value 空白 → 422「必须填写attribute_value」；"
							+ "属性不存在/跨公司 → 422「属性不存在attribute_id:{id}」；@Activated(goods.items.params.create) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "country_code 经 RequestCountryCode.resolve（merged 优先，支持标签忽略大小写，非法/缺省回落 Accept-Language/zh-CN）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:boolean}}**（插入自增 ID ≥1 → true；ID null/<1 → false）。"
							+ "副作用（事务）：INSERT items_attribute_values（attribute_id/company_id/shop_id/attribute_value/sort/image_url/created/updated）"
							+ "+ 多语言 upsert（attribute_value 字段，按 country_code）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.items.params.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "商品参数（属性值）创建入参（@FlexibleBody；attribute_id/attribute_value 必填；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsParamsCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "minimal",
														summary = "最小必填",
														value = "{\"attribute_id\":1,\"attribute_value\":\"白色\"}"),
												@ExampleObject(
														name = "full",
														summary = "全字段",
														value =
																"{\"attribute_id\":1,\"attribute_value\":\"白色\",\"shop_id\":0,\"sort\":\"1\","
																		+ "\"image_url\":\"https://example.com/spec/white.png\",\"country_code\":\"zh-CN\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:boolean}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsParamsCreateSuccessEnvelopeDoc.class,
													GoodsItemsParamsCreateBizFailEnvelopeDoc.class,
													GoodsItemsParamsCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-attribute-id-required",
											summary = "attribute_id 空白（包装 422）",
											value = "{\"data\":{\"message\":\"必须填写attribute_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-attribute-id-invalid",
											summary = "attribute_id 非数字/<1（包装 422）",
											value = "{\"data\":{\"message\":\"attribute_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-attribute-value-required",
											summary = "attribute_value 空白（包装 422）",
											value = "{\"data\":{\"message\":\"必须填写attribute_value\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-attribute-not-exist",
											summary = "属性不存在/跨公司（包装 422）",
											value = "{\"data\":{\"message\":\"属性不存在attribute_id:1\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.items.params.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.items.params.create")
	@PostMapping(value = "/items/params", name = "商品参数")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> createItemsParams(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		Object attributeIdObj = merged.get("attribute_id");
		if (attributeIdObj == null || !StringUtils.hasText(attributeIdObj.toString().trim())) {
			throw new BadRequestException("必须填写attribute_id");
		}
		Object attributeValueObj = merged.get("attribute_value");
		if (attributeValueObj == null || !StringUtils.hasText(attributeValueObj.toString().trim())) {
			throw new BadRequestException("必须填写attribute_value");
		}

		String countryCode = RequestCountryCode.resolve(langueProperties, merged);

		merged.put("company_id", companyId);
		boolean status = itemsAttributesCreateService.createItemsParamsAttributeValue(merged, countryCode);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", status)));
	}

	@Operation(
			summary = "删除商品响应数据",
			description =
					"鉴权面 admin：Operator JWT 过滤器 + AdminAuth 拦截器（Authorization Bearer 缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "过期/黑名单/校验失败 → 同形态「登录验证错误」；checkUserAuth 失败 → 真实 403 plain {code:403,msg}）。"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 真实 401 plain（方法/类级均无 @DingoResponse）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**："
							+ "company_id/operator_id 缺失/非数字 → status_code 422「{key} 缺失或无效」；商品不存在/跨公司 → 422「删除商品信息有误」；"
							+ "distributor_id 与商品归属店铺不符 → 422「店铺商品信息有误，不可删除」；@Activated(goods.items.delete.response) 失败 → status_code 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "路径 item_id：非数字 → **HTTP 200** 标准 ApiResult data={message:\"删除商品出错.\",status_code:422,errors:{item_id:[validation.integer]}}；<1 → validation.min.numeric。"
							+ "query distributor_id 缺省 0（LeadingNumberParser 取前导数字，非数字 → 0）；staff 操作员的 Activated 中间件亦按授权店铺列表校验该 query（越权 → 包装 500/400002「您没有权限管理此店铺」）。"
							+ "固定平台删除（PlatformItemsDeleteService.deletePlatformItems），无 supplier 分支、无前置门（区别于 DELETE /api/v1/goods/items/{item_id}）；多规格按 default_item_id 删除全部 SKU。"
							+ "JWT 隐含入参：company_id/operator_id 必填（readRequiredLong），merchant_id 可选（非数字 → 真实 500，日志阶段、删除已提交）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：删除 items/Redis 库存键/属性关系/分类关系/内容标签(services)/店铺商品/会员价/条码/操作员购物车；搜索索引删除扇出；提交后派发删除事件；"
							+ "写操作员日志（operator_name=删除商品）；类级 @ShopLog 于非 GET 完成后另写一条操作员日志。",
			operationId = "goods.items.delete.response",
			parameters = {
				@Parameter(name = "X-Forwarded-For", in = ParameterIn.HEADER, required = false,
						description = "客户端 IP（可选；操作员日志 ip 取首段，缺省回落 remoteAddr）", example = "203.0.113.7")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data={status:true}；路径 item_id 校验失败 → data={message:\"删除商品出错.\",status_code:422,errors:{item_id:[...]}}；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsDeleteResponseSuccessEnvelopeDoc.class,
													GoodsItemsDeleteResponseValidationFailDoc.class,
													GoodsItemsDeleteResponseBizFailEnvelopeDoc.class,
													GoodsItemsDeleteResponseActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "validation-integer",
											summary = "item_id 非数字（HTTP 200 校验体）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"删除商品出错.\","
															+ "\"status_code\":422,\"errors\":{\"item_id\":[\"validation.integer\"]}}}"),
									@ExampleObject(
											name = "validation-min",
											summary = "item_id <1（HTTP 200 校验体）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"删除商品出错.\","
															+ "\"status_code\":422,\"errors\":{\"item_id\":[\"validation.min.numeric\"]}}}"),
									@ExampleObject(
											name = "biz-not-exist",
											summary = "商品不存在/跨公司（包装 422）",
											value = "{\"data\":{\"message\":\"删除商品信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-shop-mismatch",
											summary = "distributor_id 与归属店铺不符（包装 422）",
											value = "{\"data\":{\"message\":\"店铺商品信息有误，不可删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.items.delete.response】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsItemsDeleteResponsePlainFailEnvelopeDoc.class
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
											name = "unauthorized",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；merchant_id 非数字（日志阶段，删除已提交）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.items.delete.response")
	@DeleteMapping(value = "/items/{item_id}/response", name = "删除商品响应数据")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteItemsResponseData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "商品 ID（正整数字符串；非数字 → HTTP 200 校验体 validation.integer；<1 → validation.min.numeric）", example = "101")
					@PathVariable("item_id") String itemId,
			@Parameter(description = "店铺 ID（可选，缺省 0；取前导数字，非数字 → 0；须与商品归属店铺一致，否则包装 422「店铺商品信息有误，不可删除」；staff 另受 Activated 授权店铺校验）",
					required = false, example = "0")
					@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdParam) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtRaw)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = (Map<String, Object>) jwtRaw;

		long parsedItemId;
		try {
			parsedItemId = Long.parseLong(itemId.trim());
		} catch (NumberFormatException e) {
			return ResponseEntity.ok(ApiResult.ok(validation422Body(
					"删除商品出错.",
					Map.of("item_id", List.of("validation.integer")))));
		}
		if (parsedItemId < 1) {
			return ResponseEntity.ok(ApiResult.ok(validation422Body(
					"删除商品出错.",
					Map.of("item_id", List.of("validation.min.numeric")))));
		}

		long distributorIdQuery = 0L;
		if (StringUtils.hasText(distributorIdParam.trim())) {
			distributorIdQuery = LeadingNumberParser.parseAsLong(distributorIdParam.trim());
		}

		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("company_id", readRequiredLong(ud, "company_id"));

		platformItemsDeleteService.deletePlatformItems(merged, parsedItemId, distributorIdQuery);

		long companyId = readRequiredLong(ud, "company_id");
		long operatorId = readRequiredLong(ud, "operator_id");
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/goods/items/" + parsedItemId + "/response");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(Map.of("item_id", parsedItemId, "distributor_id", distributorIdQuery)));
		} catch (Exception e) {
			logCtx.put("params", "item_id=" + parsedItemId);
		}
		logCtx.put("operator_name", "删除商品");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "商品详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」。"
							+ "**本方法无 @DingoResponse（类级亦无）：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "路径 item_id：非数字 → **HTTP 200** data={message:\"获取商品详情出错.\",status_code:422,errors:{item_id:[validation.integer]}}；<1 → validation.min.numeric。"
							+ "query：distributor_id（standard 模式 distributor 操作员 >0 → 店铺合并详情）；operate_source 缺省 platform（supplier 且无 page_from → 供应商详情）；"
							+ "page_from；attribute_ids（多值 → 参数/规格富化 item_params_list/item_spec_list）；country_code/Accept-Language（多语言，JWT country_code 在 zh-CN 时覆盖）。"
							+ "商品不存在/跨公司 → **HTTP 200** data={message:\"商品信息不存在，请确认商品ID.\"/\"获取商品信息出错.\",status_code:422}。"
							+ "buildDetailPayload 任意异常 → 真实 422「商品详情数据不完整」（getDetail try/catch 统一包装）。"
							+ "详情行 = 基础行（GoodsItemsListRow）+ 详情专属键（spec_items/item_category 数组/item_category_main/item_category_info/attribute_ids/attr_values_custom/"
							+ "item_params/item_spec_desc/spec_images/spec_pics/videos_url/tencent_vid/distributor_sale_status/item_total_store/item_total_sales/distributor_info/"
							+ "origincountry_name/origincountry_img_url/templates_name/tagList/item_params_list 等，见 GoodsItemsDetailRow）；intro 可能 JSON 化。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**（data 三形态）。只读，无写库。"
							+ "@Activated(goods.items.detail，与 MemberPriceController 共用别名) 失败 → 真实 HTTP 422 plain。",
			operationId = "goods.items.detail",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选；standard 模式 distributor 操作员 >0 → 店铺合并详情分支）", example = "0"),
				@Parameter(name = "operate_source", in = ParameterIn.QUERY, description = "操作来源（可选，缺省 platform；supplier 且无 page_from → 供应商详情）", example = "platform"),
				@Parameter(name = "page_from", in = ParameterIn.QUERY, description = "来源页（可选；非空时 supplier 不走供应商详情分支）"),
				@Parameter(name = "attribute_ids", in = ParameterIn.QUERY, description = "属性 ID（可选；attribute_ids[]/多值 → 富化 item_params_list/item_spec_list）"),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, description = "语言标签（可选；多语言覆盖 item_name/brief/intro；zh-CN 时 JWT country_code 覆盖；缺省回落 Accept-Language）", example = "zh-CN"),
				@Parameter(name = "Accept-Language", in = ParameterIn.HEADER, description = "语言回落（可选；query country_code 缺失时生效）", example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data 三形态：详情行（GoodsItemsDetailRow）；商品不存在/跨公司错误体 {message,status_code:422}；"
								+ "item_id 校验错误体 {message:\"获取商品详情出错.\",status_code:422,errors:{item_id:[...]}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（行仅示意部分键，全量见 GoodsItemsDetailRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":101,\"goods_id\":11,"
															+ "\"item_name\":\"口罩\",\"price\":10000,\"item_type\":\"normal\","
															+ "\"item_category\":[10],\"spec_items\":[],\"item_total_store\":100,"
															+ "\"item_total_sales\":0,\"distributor_sale_status\":true,\"tagList\":[]}}"),
									@ExampleObject(
											name = "not-exist",
											summary = "商品不存在（HTTP 200 错误体）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"商品信息不存在，请确认商品ID.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-integer",
											summary = "item_id 非数字（HTTP 200 校验体）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"获取商品详情出错.\","
															+ "\"status_code\":422,\"errors\":{\"item_id\":[\"validation.integer\"]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsDetailPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——商品详情数据不完整（构建异常统一包装）；"
								+ "@Activated(goods.items.detail) 失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsDetailPlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-incomplete",
											value = "{\"code\":422,\"msg\":\"商品详情数据不完整\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.items.detail】\"}")
								})),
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
	@Activated(routeAlias = "goods.items.detail")
	@GetMapping(value = "/items/{item_id}", name = "商品详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsDetail(
			@Parameter(description = "商品 ID（正整数字符串；非数字 → HTTP 200 校验体 validation.integer；<1 → validation.min.numeric）", example = "101")
					@PathVariable("item_id") String itemId,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtRaw)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt = (Map<String, Object>) jwtRaw;
		long parsedId;
		try {
			parsedId = Long.parseLong(itemId.trim());
		} catch (NumberFormatException e) {
			return ResponseEntity.ok(ApiResult.ok(validation422Body(
					"获取商品详情出错.",
					Map.of("item_id", List.of("validation.integer")))));
		}
		if (parsedId < 1) {
			return ResponseEntity.ok(ApiResult.ok(validation422Body(
					"获取商品详情出错.",
					Map.of("item_id", List.of("validation.min.numeric")))));
		}
		Object aid = jwt.get("authorizer_appid");
		String authorizerAppId = aid != null ? aid.toString() : null;
		Map<String, Object> data = goodsItemsDetailFacadeService.getDetail(request, jwt, parsedId, authorizerAppId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Map<String, Object> validation422Body(String message, Map<String, List<String>> errors) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("message", message);
		m.put("status_code", 422);
		m.put("errors", errors);
		return m;
	}

	@Operation(
			summary = "删除商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」。"
							+ "**本方法无 @DingoResponse（类级亦无）：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "路径 item_id：非数字 → **HTTP 200** {code:200,msg:success,data:{message:\"删除商品出错.\",status_code:422,errors:{item_id:[validation.integer]}}}；"
							+ "<1 → 同形态 errors:[validation.min.numeric]。"
							+ "query distributor_id 缺省 0（LeadingNumberParser 取前导数字，非数字 → 0）；须与商品归属店铺一致，否则真实 422「店铺商品信息有误，不可删除」。"
							+ "company_id/operator_id 缺失/非数字 → 真实 400「{key} 缺失或无效」；前置门 operator_type 空 → 400；"
							+ "激活/权限失败 → 真实 403（未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）。"
							+ "商品不存在/跨公司 → 真实 422「删除商品信息有误」；supplier 操作员走供应商删除（is_market=1 → 422「商品可售状态,不能删除」，并递归删除平台池商品）。"
							+ "多规格按 default_item_id 删除全部 SKU。**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：删除 items/库存/属性关系/分类关系/内容标签(services)/店铺商品/会员价/条码/操作员购物车；搜索索引删除扇出；提交后派发删除事件；写操作员日志。"
							+ "@Activated(goods.items.delete) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.items.delete】」/「未激活」）。",
			operationId = "goods.items.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={status:true}；路径 item_id 校验失败 → data={message:\"删除商品出错.\",status_code:422,errors:{item_id:[...]}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsDeleteSuccessEnvelopeDoc.class,
													GoodsItemsDeleteValidationFailDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "validation-integer",
											summary = "item_id 非数字（HTTP 200 校验体）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"删除商品出错.\","
															+ "\"status_code\":422,\"errors\":{\"item_id\":[\"validation.integer\"]}}}"),
									@ExampleObject(
											name = "validation-min",
											summary = "item_id <1（HTTP 200 校验体）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"删除商品出错.\","
															+ "\"status_code\":422,\"errors\":{\"item_id\":[\"validation.min.numeric\"]}}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——company_id 缺失或无效 / operator_id 缺失或无效 / operator_type 不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsDeletePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-company",
												value = "{\"code\":400,\"msg\":\"company_id 缺失或无效\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsDeletePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（无 Dingo 包装）：标准 ApiResult（无 data）——未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 /"
								+ " 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsDeletePlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-shop",
												value = "{\"code\":403,\"msg\":\"您没有权限管理此店铺\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——删除商品信息有误 / 店铺商品信息有误，不可删除 /"
								+ " 商品可售状态,不能删除（供应商 is_market=1）/ 商品id不能为空（供应商路径）；@Activated(goods.items.delete) 失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsItemsDeletePlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-info",
											value = "{\"code\":422,\"msg\":\"删除商品信息有误\"}"),
									@ExampleObject(
											name = "fail-shop-mismatch",
											value = "{\"code\":422,\"msg\":\"店铺商品信息有误，不可删除\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.items.delete】\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.items.delete")
	@DeleteMapping(value = "/items/{item_id}", name = "删除商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "商品 ID（正整数字符串；非数字 → HTTP 200 校验体 validation.integer；<1 → validation.min.numeric）", example = "101")
					@PathVariable("item_id") String itemId,
			@Parameter(description = "店铺 ID（可选，缺省 0；取前导数字，非数字 → 0；须与商品归属店铺一致，否则真实 422「店铺商品信息有误，不可删除」）",
					required = false, example = "0")
					@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdParam) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtRaw)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = (Map<String, Object>) jwtRaw;

		long parsedItemId;
		try {
			parsedItemId = Long.parseLong(itemId.trim());
		} catch (NumberFormatException e) {
			return ResponseEntity.ok(ApiResult.ok(validation422Body(
					"删除商品出错.",
					Map.of("item_id", List.of("validation.integer")))));
		}
		if (parsedItemId < 1) {
			return ResponseEntity.ok(ApiResult.ok(validation422Body(
					"删除商品出错.",
					Map.of("item_id", List.of("validation.min.numeric")))));
		}

		long distributorIdQuery = 0L;
		if (StringUtils.hasText(distributorIdParam.trim())) {
			distributorIdQuery = LeadingNumberParser.parseAsLong(distributorIdParam.trim());
		}

		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("company_id", readRequiredLong(ud, "company_id"));
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		merged.put("distributor_id", distributorIdQuery);

		goodsItemsCreateRequestGate.validateBeforeDelete(request, merged);
		long distributorId = parseDistributorIdForWarningStore(merged);
		itemsDeleteOrchestrator.delete(merged, parsedItemId, distributorId);

		long companyId = readRequiredLong(ud, "company_id");
		long operatorId = readRequiredLong(ud, "operator_id");
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/goods/items/" + parsedItemId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(Map.of("item_id", parsedItemId, "distributor_id", distributorId)));
		} catch (Exception e) {
			logCtx.put("params", "item_id=" + parsedItemId);
		}
		logCtx.put("operator_name", "删除商品");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "更新商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（**方法级** @DingoResponse unauthorized=true → 真实 HTTP 401 包装信封 401001，固定英文文案）。"
							+ "**方法级 @DingoResponse(resource=DINGO, badRequest=DINGO_422)：BadRequest/Resource/Forbidden 失败 HTTP 仍 200，错误在 data.status_code（422/403）**。"
							+ "路径 item_id：非数字/<1 → 422「请确认您所编辑的商品是否存在」；body item_id 非 0 且与路径不一致 → 同文案。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：JSON 时 query/form + body 合并（body 覆盖），非 JSON 取 query+form 参数映射。"
							+ "控制器强制：company_id/operator_id/merchant_id/authorizer_appid/operator_type 取自 JWT（company_id/operator_id 缺失/非数字 → 422「{key} 缺失或无效」）；"
							+ "item_id 恒为路径值；origincountry_id/taxstrategy_id/taxation_num 缺省 0。"
							+ "前置门（GoodsItemsCreateRequestGate.validateBeforeUpdate）：operator_type 空 → 422；company_id 缺失/≤0 → 403「未激活」；"
							+ "公司禁用 → 403「未激活或者被禁止登入」（salesperson 来源跳过激活检查，salesperson_workwechat 来源跳过路由权限）；"
							+ "distributor 无店铺列表 → 403「权限信息有误」；越权选店 → 403「您没有权限管理此店铺」；"
							+ "菜单权限（check-superadmin-permission 开启时）→ 403「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」。"
							+ "参数校验（422）：item_name/pics/sort 必填；consume_type every/all/notconsume；normal 需 templates_id/brand_id/分类（供应商商品需 audit_status）；"
							+ "other_product_materials ≤20 项且 url 必填。"
							+ "**三分支**：operator_type=supplier（JWT）→ supplier_id=operator_id、audit_status→submitting（除非 processing）走供应商 upsert；"
							+ "入参 supplier_id>0 → 供应商商品分支（audit_status=approved 先 upsert，再 reviewGoods 写审核，rejected 重置已同步副本；"
							+ "商品不存在/跨公司 → 422「商品不存在或无权」）；其余走平台 upsert。"
							+ "平台路径 goods_id 缺省/0 → 更新前清理（ItemProcessUpdateItemService：商品须存在且 distributor_id 与库一致，否则 422「更新的商品无效」；"
							+ "多规格删除未出现在 spec_items 行 item_id 列表中的既有 SKU 及其库存/条码/积分/店铺商品/分类关系；清理规格/参数关系；services 清理内容标签）。"
							+ "业务校验（422）：approve_status 四值；非赠品 price>0；金额元转分格式；normal store 0..999999999；rebate≥0；delivery_time 非负整数天；"
							+ "分类/主类目/品牌/规格/参数/运费模板存在性；item_bn 重复；多规格 spec_items 非空；services type_labels 必填；"
							+ "赠品活动守卫「无法被设置为赠品」；拼团活动价/会员价高于售价守卫；供应商同步起订量「起订量格式错误」。"
							+ "nospec=false/0 → 多规格（spec_items）；否则单规格（顶层即 SKU）。金额键元转分；item_bn/goods_bn 空自动生成 KC/PC。"
							+ "平台路径 audit_status 固定 approved（店铺/门店开启商品审核 → processing），入参 audit_status 被忽略；country_code 决定多语言切片。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：更新前清理 + upsert items/supplier_items + 条码/库存/规格关系 + 分类/品牌/参数关联 + 多语言 + 药品 + 默认标记；"
							+ "提交后派发商品事件/店铺同步/搜索索引；供应商编辑同步已链接平台副本；写操作员日志（operator_name=更新商品）。"
							+ "@Activated(goods.items.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "goods.items.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新商品入参（@FlexibleBody；item_name/pics/sort 必填；normal 另需 templates_id/brand_id/分类；多规格用 spec_items；JSON 时同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsItemsUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-single-normal",
														summary = "单规格普通商品更新（顶层即 SKU）",
														value =
																"{\"item_name\":\"口罩\",\"item_type\":\"normal\",\"pics\":[\"https://img/1.jpg\"],"
																		+ "\"sort\":1,\"templates_id\":1,\"brand_id\":1,\"item_main_cat_id\":1,"
																		+ "\"item_category\":[10],\"approve_status\":\"onsale\",\"price\":100,\"store\":100}"),
												@ExampleObject(
														name = "body-multi-spec",
														summary = "多规格更新（nospec=false + spec_items；未列出的既有 SKU 将被删除）",
														value =
																"{\"item_name\":\"服装\",\"item_type\":\"normal\",\"pics\":[\"https://img/1.jpg\"],"
																		+ "\"sort\":1,\"templates_id\":1,\"brand_id\":1,\"nospec\":false,"
																		+ "\"spec_items\":[{\"item_id\":101,\"approve_status\":\"onsale\",\"price\":100,\"store\":10,"
																		+ "\"item_spec\":[{\"spec_id\":1,\"spec_value_id\":2}]}]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 多形态：成功 → 标准 ApiResult code=200、msg=success，data={status:true}；"
								+ "BadRequest/Resource 失败 → Dingo 信封 {data:{message,status_code:422}}（请确认您所编辑的商品是否存在 / 商品名称必填 /"
								+ " 核销类型参数不正确 / 请上传商品图片 / 排序值必须为整数 / 运费模板必填 / 请选择品牌 / 请选择销售分类 / 审核状态不能为空 /"
								+ " operator_type 不能为空 / company_id 缺失或无效 / operator_id 缺失或无效 / 其他产品资料格式不正确 /"
								+ " 其他产品资料最多上传20个文件 / 其他产品资料文件地址不能为空 / 更新的商品无效 / 无权更新该供应商商品 / 商品不存在或无权 /"
								+ " 请填写正确的规格数据 / 请选择正确的商品状态 / 非赠品商品销售价必须大于0 / 价格格式错误：{值} / 数值格式错误：{值} /"
								+ " 库存为0-999999999的整数 / 请输入正确的分销佣金 / 发货时间格式错误，请填写非负整数天数（如 2） / 选中的分类不存在 或 错误 /"
								+ " 您选中的主类目不存在 / 您选中的品牌不存在 / 您选中的规格不存在 / 您选中的规格值不存在 / 您选中的参数不存在 /"
								+ " 您选中的参数值不存在 / 您选中的运费模板不存在 / SKU编码重复: {bn} / SKU编码不能重复: {bn} / 该货号商品已存在: {bn} /"
								+ " 无法被设置为赠品 / 请选择商品内容 / 缺少参数数值属性ID / 起订量格式错误 / 拼团名称【{名}】的活动价格大于商品价格，请检查后再提交！ /"
								+ " 商品会员价大于销售价，请检查后再提交！）；"
								+ "Forbidden（前置门）→ {data:{message,status_code:403}}（未激活 / 权限信息有误 / 您没有权限管理此店铺 /"
								+ " 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）；"
								+ "@Activated 失败 → {data:{message,code,status_code:500}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsItemsUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													GoodsItemsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "商品名称缺失（BadRequest → DINGO_422）",
											value = "{\"data\":{\"message\":\"商品名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item-id",
											summary = "路径 item_id 非法或与 body 不一致",
											value = "{\"data\":{\"message\":\"请确认您所编辑的商品是否存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-invalid-item",
											summary = "商品不存在/跨公司/店铺不符（更新前清理）",
											value = "{\"data\":{\"message\":\"更新的商品无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "前置门越权（Forbidden → data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有权限管理此店铺\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活/菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.items.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException 经方法级 unauthorized=true 包装 →"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（「该账号已被禁用.」→ code=401002）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailWrappedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-wrapped",
												value =
														"{\"data\":{\"message\":\"Unable to authenticate user.\","
																+ "\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；未捕获数值解析异常等也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.items.update")
	@PutMapping(value = "/items/{item_id}", name = "更新商品")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false
	)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "商品 ID（正整数字符串；非数字/<1 → HTTP 200 data.status_code=422「请确认您所编辑的商品是否存在」；body item_id 非 0 时须与本值一致）", example = "101")
					@PathVariable("item_id") String itemId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		if (!merged.containsKey("origincountry_id")) {
			merged.put("origincountry_id", 0);
		}
		if (!merged.containsKey("taxstrategy_id")) {
			merged.put("taxstrategy_id", 0);
		}
		if (!merged.containsKey("taxation_num")) {
			merged.put("taxation_num", 0);
		}
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		long pathItemId;
		try {
			pathItemId = Long.parseLong(itemId.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("请确认您所编辑的商品是否存在");
		}
		if (pathItemId < 1L) {
			throw new BadRequestException("请确认您所编辑的商品是否存在");
		}
		long companyIdForTiming = readRequiredLong(ud, "company_id");
		GoodsItemsUpdateTiming.begin(companyIdForTiming, pathItemId, presaleEnabledHint(merged.get("presale")));
		try {
			return updateItemsBody(request, ud, merged, pathItemId);
		} finally {
			GoodsItemsUpdateTiming.end();
		}
	}

	private ResponseEntity<ApiResult<Map<String, Object>>> updateItemsBody(
			HttpServletRequest request,
			Map<?, ?> ud,
			Map<String, Object> merged,
			long pathItemId) {
		long isSupplierGoodsFlag = toLongOrZeroForSupplierFlag(merged.get("supplier_id"));
		boolean isSupplierGoods = isSupplierGoodsFlag > 0;
		merged.put("company_id", readRequiredLong(ud, "company_id"));
		merged.put("merchant_id", ud.get("merchant_id"));
		merged.put("operator_id", readRequiredLong(ud, "operator_id"));
		Object aid = ud.get("authorizer_appid");
		merged.put("authorizer_appid", aid != null ? aid.toString() : "");

		GoodsItemsUpdateTiming.mark("validate");
		goodsItemsCreateRequestGate.validateBeforeUpdate(request, merged);
		GoodsItemsCreateParamValidator.validateForUpdate(merged, pathItemId);
		merged.put("item_id", pathItemId);
		GoodsItemsUpdateTiming.mark("orchestrator");
		itemsUpdateOrchestrator.updateItems(merged, pathItemId, isSupplierGoods);
		// F-201（ECX-10653）：编辑保存同样嵌入预售配置（契约 S1）
		String operatorType = merged.get("operator_type") != null ? merged.get("operator_type").toString() : "";
		long presaleGoodsId =
				goodsPresaleEmbedGoodsIdResolver.resolveForEmbedSave(readRequiredLong(ud, "company_id"), pathItemId, operatorType);
		GoodsItemsUpdateTiming.mark("presale_embed");
		savePresaleIfNeeded(ud, merged, presaleGoodsId);

		long companyId = readRequiredLong(ud, "company_id");
		long operatorId = readRequiredLong(ud, "operator_id");
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/goods/items/" + pathItemId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "更新商品");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		GoodsItemsUpdateTiming.mark("operator_log");
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static Boolean presaleEnabledHint(Object presaleRaw) {
		if (!(presaleRaw instanceof Map<?, ?> m)) {
			return null;
		}
		Object en = m.get("enabled");
		if (en instanceof Boolean b) {
			return b;
		}
		if (en == null) {
			return null;
		}
		return Boolean.parseBoolean(en.toString());
	}

	private static long toLongOrZeroForSupplierFlag(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		String s = o.toString().trim();
		if (s.isEmpty() || "0".equals(s)) {
			return 0L;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
