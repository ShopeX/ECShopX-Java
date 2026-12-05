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

package cn.shopex.ecshopx.distribution.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.distribution.port.DistributionCheckInRulePort;
import cn.shopex.ecshopx.distribution.service.DistributionStoreEntryRuleRedisService;
import cn.shopex.ecshopx.distribution.service.DistributorAftersalesAddressReadService;
import cn.shopex.ecshopx.distribution.service.DistributorCategoryService;
import cn.shopex.ecshopx.distribution.service.DistributorCheckSmsVcodeService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetAllDistributorListService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetDistributorListService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetAllDistributorMinimalService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetDistributionDefaultDetailService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetAreaByAddressService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetAreaByJwdService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetAreaInfoService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetDeliveryTypeService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetDistributorCountService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetDistributorIsValidService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetDistributorInfoService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetDistributorService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetSelfShopDetailService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetSalespersonQrcodeService;
import cn.shopex.ecshopx.distribution.service.DistributorH5GetSliderService;
import cn.shopex.ecshopx.distribution.service.DistributorH5MerchantAvailableService;
import cn.shopex.ecshopx.distribution.service.DistributorH5NearPickupLocationService;
import cn.shopex.ecshopx.distribution.service.DistributorH5ShopCaptchaSmsService;
import cn.shopex.ecshopx.distribution.service.DistributorWhiteListCheckUserValidService;
import cn.shopex.ecshopx.distribution.service.DistributorWhiteListMemberShopListService;
import cn.shopex.ecshopx.distribution.service.ShopScreenAdvertisementStartAdsService;
import cn.shopex.ecshopx.distribution.service.distributorvalid.dto.DistributorIsValidQuery;
import cn.shopex.ecshopx.distribution.service.wxappdistributorlist.dto.DistributorWxappShopListQuery;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionDistributorDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionAdvertisementSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionAftersaleAddressSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionNearAftersalesSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionAllListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionAreaInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCategoryListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCheckUserInWhiteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionConfigInRuleGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionInRuleFrontFail422EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCheckInRuleBodyDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionDistributorCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionDefaultDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionDeliveryTypeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionMinimalShopSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAreaByAddressSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionAreaByAddressFail400EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionAreaByJwdSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionDistributorInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionImageVcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionIsValidSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionShopListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionMerchantIsvaildSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionPickupSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionSalespersonQrcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionSelfDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionSliderSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionSmsCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCheckSmsVcodeBodyDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionWhitelistShopsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCheckSmsVcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCheckSmsVcodeFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionSmsCodeFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionSalespersonQrcodeFail422EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionPickupCoordsFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionMerchantIsvaildFail422EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionShopListCoords400EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionIsValidBizFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionImageVcodeType422EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionAreaByAddressFail422EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCheckInRuleOkEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCheckInRuleNegEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCategoryCompany422EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionAreaInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionAreaInfoCoords400EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionNearAftersalesCoords400EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionAdvertisementParamFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.PLAIN,
		badRequest = DingoResponse.BadRequestStyle.NONE,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@Tag(name = "H5-店铺信息", description = "店铺（分销商）详情/列表/配送/验证码等（distribution front）")
@RestController("distributionFrontV1Distributor")
@RequestMapping("/api/v1/h5app")
public class DistributorController {

	private static final String MSG_H5_COMPANY_UNAUTHORIZED = "无权访问该API,非法访问！";

	private final DistributionCheckInRulePort distributionCheckInRulePort;
	private final DistributorCheckSmsVcodeService distributorCheckSmsVcodeService;
	private final DistributorH5GetDistributorService distributorH5GetDistributorService;
	private final DistributorH5GetDistributorInfoService distributorH5GetDistributorInfoService;
	private final DistributorH5GetDistributorCountService distributorH5GetDistributorCountService;
	private final DistributorH5GetAllDistributorListService distributorH5GetAllDistributorListService;
	private final DistributorH5GetDistributorListService distributorH5GetDistributorListService;
	private final DistributorH5GetAreaInfoService distributorH5GetAreaInfoService;
	private final ShopScreenAdvertisementStartAdsService shopScreenAdvertisementStartAdsService;
	private final DistributorAftersalesAddressReadService distributorAftersalesAddressReadService;
	private final DistributorWhiteListCheckUserValidService distributorWhiteListCheckUserValidService;
	private final DistributionStoreEntryRuleRedisService distributionStoreEntryRuleRedisService;
	private final DistributorH5GetDistributionDefaultDetailService distributorH5GetDistributionDefaultDetailService;
	private final DistributorH5GetDeliveryTypeService distributorH5GetDeliveryTypeService;
	private final DistributorH5GetAreaByAddressService distributorH5GetAreaByAddressService;
	private final DistributorH5GetAreaByJwdService distributorH5GetAreaByJwdService;
	private final DistributorH5GetAllDistributorMinimalService distributorH5GetAllDistributorMinimalService;
	private final DistributorH5GetSelfShopDetailService distributorH5GetSelfShopDetailService;
	private final DistributorH5ShopCaptchaSmsService distributorH5ShopCaptchaSmsService;
	private final DistributorH5MerchantAvailableService distributorH5MerchantAvailableService;
	private final DistributorH5NearPickupLocationService distributorH5NearPickupLocationService;
	private final DistributorWhiteListMemberShopListService distributorWhiteListMemberShopListService;
	private final DistributorH5GetDistributorIsValidService distributorH5GetDistributorIsValidService;
	private final DistributorH5GetSliderService distributorH5GetSliderService;
	private final DistributorCategoryService distributorCategoryService;
	private final DistributorH5GetSalespersonQrcodeService distributorH5GetSalespersonQrcodeService;
	private final LangueProperties langueProperties;

	public DistributorController(
			DistributionCheckInRulePort distributionCheckInRulePort,
			DistributorCheckSmsVcodeService distributorCheckSmsVcodeService,
			DistributorH5GetDistributorService distributorH5GetDistributorService,
			DistributorH5GetDistributorInfoService distributorH5GetDistributorInfoService,
			DistributorH5GetDistributorCountService distributorH5GetDistributorCountService,
			DistributorH5GetAllDistributorListService distributorH5GetAllDistributorListService,
			DistributorH5GetDistributorListService distributorH5GetDistributorListService,
			DistributorH5GetAreaInfoService distributorH5GetAreaInfoService,
			ShopScreenAdvertisementStartAdsService shopScreenAdvertisementStartAdsService,
			DistributorAftersalesAddressReadService distributorAftersalesAddressReadService,
			DistributorWhiteListCheckUserValidService distributorWhiteListCheckUserValidService,
			DistributionStoreEntryRuleRedisService distributionStoreEntryRuleRedisService,
			DistributorH5GetDistributionDefaultDetailService distributorH5GetDistributionDefaultDetailService,
			DistributorH5GetDeliveryTypeService distributorH5GetDeliveryTypeService,
			DistributorH5GetAreaByAddressService distributorH5GetAreaByAddressService,
			DistributorH5GetAreaByJwdService distributorH5GetAreaByJwdService,
			DistributorH5GetAllDistributorMinimalService distributorH5GetAllDistributorMinimalService,
			DistributorH5GetSelfShopDetailService distributorH5GetSelfShopDetailService,
			DistributorH5ShopCaptchaSmsService distributorH5ShopCaptchaSmsService,
			DistributorH5MerchantAvailableService distributorH5MerchantAvailableService,
			DistributorH5NearPickupLocationService distributorH5NearPickupLocationService,
			DistributorWhiteListMemberShopListService distributorWhiteListMemberShopListService,
			DistributorH5GetDistributorIsValidService distributorH5GetDistributorIsValidService,
			DistributorH5GetSliderService distributorH5GetSliderService,
			DistributorCategoryService distributorCategoryService,
			DistributorH5GetSalespersonQrcodeService distributorH5GetSalespersonQrcodeService,
			LangueProperties langueProperties) {
		this.distributionCheckInRulePort = distributionCheckInRulePort;
		this.distributorCheckSmsVcodeService = distributorCheckSmsVcodeService;
		this.distributorH5GetDistributorService = distributorH5GetDistributorService;
		this.distributorH5GetDistributorInfoService = distributorH5GetDistributorInfoService;
		this.distributorH5GetDistributorCountService = distributorH5GetDistributorCountService;
		this.distributorH5GetAllDistributorListService = distributorH5GetAllDistributorListService;
		this.distributorH5GetDistributorListService = distributorH5GetDistributorListService;
		this.distributorH5GetAreaInfoService = distributorH5GetAreaInfoService;
		this.shopScreenAdvertisementStartAdsService = shopScreenAdvertisementStartAdsService;
		this.distributorAftersalesAddressReadService = distributorAftersalesAddressReadService;
		this.distributorWhiteListCheckUserValidService = distributorWhiteListCheckUserValidService;
		this.distributionStoreEntryRuleRedisService = distributionStoreEntryRuleRedisService;
		this.distributorH5GetDistributionDefaultDetailService = distributorH5GetDistributionDefaultDetailService;
		this.distributorH5GetDeliveryTypeService = distributorH5GetDeliveryTypeService;
		this.distributorH5GetAreaByAddressService = distributorH5GetAreaByAddressService;
		this.distributorH5GetAreaByJwdService = distributorH5GetAreaByJwdService;
		this.distributorH5GetAllDistributorMinimalService = distributorH5GetAllDistributorMinimalService;
		this.distributorH5GetSelfShopDetailService = distributorH5GetSelfShopDetailService;
		this.distributorH5ShopCaptchaSmsService = distributorH5ShopCaptchaSmsService;
		this.distributorH5MerchantAvailableService = distributorH5MerchantAvailableService;
		this.distributorH5NearPickupLocationService = distributorH5NearPickupLocationService;
		this.distributorWhiteListMemberShopListService = distributorWhiteListMemberShopListService;
		this.distributorH5GetDistributorIsValidService = distributorH5GetDistributorIsValidService;
		this.distributorH5GetSliderService = distributorH5GetSliderService;
		this.distributorCategoryService = distributorCategoryService;
		this.distributorH5GetSalespersonQrcodeService = distributorH5GetSalespersonQrcodeService;
		this.langueProperties = langueProperties;
	}

	/**
	 * True only when {@code distributor_id} is missing ({@code null}) or blank after {@link String#trim()}.
	 * Any other query string (including {@code "0"}) is false here and is parsed in
	 * {@link #getAftersaleAddressByDistributor} with {@link Long#parseLong(String)}; after a successful parse,
	 * {@code distributorId == 0L} yields an empty list without calling the aftersale address read service.
	 */
	private static boolean isMissingOrBlankDistributorIdForAftersaleQuery(String distributorIdRaw) {
		return distributorIdRaw == null || distributorIdRaw.trim().isEmpty();
	}

	/**
	 * Quick branch when {@code distributor_id} is absent, blank, or exactly the literal {@code undefined} (case
	 * sensitive). Explicit {@code "0"} is not quick; other numeric-zero spellings are resolved via the shop path.
	 */
	private static boolean isDeliveryTypeQuickBranch(String distributorIdRaw) {
		if (distributorIdRaw == null) {
			return true;
		}
		String trim = distributorIdRaw.trim();
		if (trim.isEmpty()) {
			return true;
		}
		if ("undefined".equals(trim)) {
			return true;
		}
		if ("0".equals(trim)) {
			return false;
		}
		try {
			Long.parseLong(trim);
		} catch (NumberFormatException ignored) {
			// non-numeric (except handled above) uses conservative shop path
		}
		return false;
	}

	private static long resolveH5CompanyIdWithLegacyDefault(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (companyAttr == null) {
			return 1L;
		}
		if (companyAttr instanceof Number n) {
			return n.longValue();
		}
		if (companyAttr instanceof String s) {
			String trim = s.trim();
			if (!StringUtils.hasText(trim)) {
				return 0L;
			}
			try {
				return Long.parseLong(trim);
			} catch (NumberFormatException e) {
				throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
			}
		}
		throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
	}

	private static long requirePositiveH5CompanyId(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
			}
		} else {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		return companyId;
	}

	private static Long readNullableH5CompanyIdFromRequestAttributes(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (companyAttr == null) {
			return null;
		}
		if (companyAttr instanceof Number n) {
			return Long.valueOf(n.longValue());
		}
		if (companyAttr instanceof String s) {
			String trim = (s == null) ? "" : s.trim();
			if (!StringUtils.hasText(trim)) {
				return 0L;
			}
			try {
				return Long.parseLong(trim);
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		return 0L;
	}

	private static long parseH5DistributorIdLoose(String distributorIdRaw) {
		if (distributorIdRaw == null || !StringUtils.hasText(distributorIdRaw.trim())) {
			return 0L;
		}
		try {
			return Long.parseLong(distributorIdRaw.trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int parseIntLoose(String raw, int defaultVal) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return defaultVal;
		}
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static long resolveH5UserId(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> m)) {
			return 0L;
		}
		Object uid = m.get("user_id");
		if (uid == null) {
			return 0L;
		}
		if (uid instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(uid).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static String resolveWorkUseridFromBody(Map<String, Object> body) {
		if (body == null) {
			return null;
		}
		Object v = body.get("work_userid");
		if (v == null) {
			return null;
		}
		if (v instanceof String s) {
			String t = s.trim();
			return t.isEmpty() ? null : t;
		}
		String t = String.valueOf(v).trim();
		return t.isEmpty() ? null : t;
	}

	@Operation(
			summary = "获取分销商详情",
			description =
					"鉴权面 front：**方法级 @FrontAuth 覆盖类级 @FrontNoAuth**（H5 Bearer JWT 必需；拦截器 401 Dingo 40"
					+ "1001 / disabled 403 Dingo 403001）；H5_COMPANY_ID 缺失/非数字/≤0 → 401 Dingo 401001（原文不"
					+ "透传）。**无业务入参**。店铺解析 resolveForCompanyShop(companyId,0)：默认店（is_default=1；is_valid="
					+ "false 或 distributor_self=0 时改取总店且 **distributor_id 覆写 0**）→ 总店 → 均无 → data 仅 {co"
					+ "nfig}。data=店铺行 79 键（DistributorRowMaps.toApiRow 73 + store_address/store_name/ph"
					+ "one/rate/distance_show/distance_unit/selfDeliveryRule；**mobile/contact 解密明文**；ra"
					+ "te 比例字符串 /100 两位，0 → 空串；13 个 is_* 归一 Boolean、is_dada 0/1；selfDeliveryRule Redis "
					+ "缺省 4 键模板）+ **config**（basic_config 命中 11 键，limit_rebate null/0 → 100；无行 → []）。类级"
					+ " resource=PLAIN/badRequest=NONE 本方法无触发路径。只读无副作用。",
			operationId = "h5app.wxapp.distributor")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=店铺行 79 键平铺 + config（无店铺仅 {config}；config 无行 []）。schema 以 allOf 合并店铺行与 config，example 为节选代表键（完整 80 键见 DistributionFrontStoreRow/DistributionBasicConfigData）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionDistributorDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "默认店命中（节选代表键；完整 80 键见 schema）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":1,\"name\":\"示例店铺\",\"mob"
											+ "ile\":\"13800138000\",\"contact\":\"张三\",\"rate\":\"0.05\",\"is_ziti\":true,\"selfDelive"
											+ "ryRule\":{\"is_open\":false,\"min_amount\":0,\"freight_fee\":0,\"rule\":[{\"selected\":f"
											+ "alse,\"full\":0,\"freight_fee\":0},{\"selected\":false,\"full\":0,\"freight_fee\":0}]},"
											+ "\"config\":{\"company_id\":11,\"is_buy\":true,\"limit_rebate\":100,\"limit_time\":\"7\","
											+ "\"return_name\":\"张三\",\"return_address\":\"上海市浦东新区世纪大道100号\",\"return_phone\":\"1380013"
											+ "8000\",\"is_income_tax\":\"0\",\"income_tax_params\":null,\"created\":1767225600,\"updat"
											+ "ed\":1767225600}}}"),
									@ExampleObject(
											name = "success-no-store",
											summary = "无店铺且无配置（仅 config=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"config\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：方法级 FrontAuth 拦截器或 H5_COMPANY_ID 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/wxapp/distributor", name = "获取分销商详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributor(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		Map<String, Object> data = distributorH5GetDistributorService.getDistributor(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取分销商统计",
			description =
					"鉴权面 front：方法级 @FrontAuth 覆盖类级 @FrontNoAuth（H5 Bearer JWT 必需；拦截器 401 Dingo 401001"
					+ " / disabled 403 Dingo 403001）；H5_COMPANY_ID 缺陷 → 401。无业务入参。店铺解析 getDistributorIn"
					+ "foForCompanyShop(companyId,0)：默认店/总店；无 → **data=[]**。命中 → Redis promoterPopulari"
					+ "zeCount:{distributorId/20} 读 5 指标（**camelCase 键** itemTotalPrice/rebateTotal/noC"
					+ "loseRebate/cashWithdrawalRebate/freezeCashWithdrawalRebate，Long 分；缺失/非法 → 0）。只读无"
					+ "副作用；无业务失败分支。",
			operationId = "h5app.wxapp.distributor.count")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 二态（命中 5 键 camelCase Long 分 / 无店铺 []）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionDistributorCountSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有佣金记录（5 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"itemTotalPrice\":10000,\"rebateTotal\":100"
											+ "0,\"noCloseRebate\":500,\"cashWithdrawalRebate\":400,\"freezeCashWithdrawalRebate\":100}"
											+ "}"),
									@ExampleObject(
											name = "success-zero",
											summary = "Redis 无记录（全 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"itemTotalPrice\":0,\"rebateTotal\":0,\"noC"
											+ "loseRebate\":0,\"cashWithdrawalRebate\":0,\"freezeCashWithdrawalRebate\":0}}"),
									@ExampleObject(
											name = "success-no-store",
											summary = "无店铺（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：方法级 FrontAuth 拦截器或 H5_COMPANY_ID 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/wxapp/distributor/count", name = "获取分销商统计")
	public ResponseEntity<ApiResult<Object>> getDistributorCount(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		Object data = distributorH5GetDistributorCountService.getDistributorCount(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "店铺售后地址",
			description =
					"鉴权面 front：方法级 @FrontAuth 覆盖类级 @FrontNoAuth（H5 Bearer JWT 必需；拦截器 401 Dingo 401001"
					+ " / disabled 403 Dingo 403001）；H5_COMPANY_ID 缺陷 → 401。**data 三态**：distributor_id "
					+ "缺失/空白/字面 0 → **[]**；非 Long → {address:{total_count:0,list:[]},distributor_info:["
					+ "]}（不报错）；正常 → {address,distributor_info}。address：return_type=logistics 全量（无分页），ad"
					+ "dress_id DESC，行 22 键（**contact/mobile 解密明文**；regions_id/regions 存储字符串原样；is_defau"
					+ "lt 1/2）+ 语言表命中主字段覆盖与 *_lang 追加（6 种条件键）。distributor_info：原始 toApiRow 73 键（**未格式化："
					+ "mobile/contact 加密原样、rate 原始 Integer、is_* 未归一**）+ *_lang 8 种条件键；无行 → []。语言取 Reque"
					+ "stLangTag（请求语言配置）。只读。",
			operationId = "h5app.wxapp.distributor.aftersaleaddress",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（缺失/空白/0 → data=[]；非 Long → 空 payload 不报错；正常查询 logistics 售后地址）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 三态（正常 {address,distributor_info} / [] / 空 payload）。example 中 distributor_info 为节选代表键（完整 73 键见 DistributionRawDistributorInfoRow）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionAftersaleAddressSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中地址与店铺（distributor_info 节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"address\":{\"total_count\":1,\"list\":[{\""
											+ "address_id\":5,\"distributor_id\":1,\"company_id\":11,\"province\":\"上海市\",\"city\":\"上海"
											+ "市\",\"area\":\"浦东新区\",\"regions_id\":\"[\\\"310000\\\",\\\"310100\\\",\\\"310115\\\"]\","
											+ "\"regions\":\"[\\\"上海市\\\",\\\"上海市\\\",\\\"浦东新区\\\"]\",\"address\":\"世纪大道100号\",\"lng\":"
											+ "\"121.47\",\"lat\":\"31.23\",\"contact\":\"张三\",\"mobile\":\"13800138000\",\"post_code\""
											+ ":200120,\"created\":1767225600,\"updated\":1767225600,\"is_default\":1,\"merchant_id\":0"
											+ ",\"name\":\"浦东退货点\",\"hours\":\"09:00-18:00\",\"return_type\":\"logistics\",\"supplier_i"
											+ "d\":0}]},\"distributor_info\":{\"distributor_id\":1,\"name\":\"示例店铺\",\"mobile\":\"ENC(a"
											+ "bc123)\",\"rate\":5,\"is_ziti\":1}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "distributor_id 缺失/空白/0（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "success-invalid-id",
											summary = "distributor_id 非 Long（空 payload）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"address\":{\"total_count\":0,\"list\":[]},"
											+ "\"distributor_info\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：方法级 FrontAuth 拦截器或 H5_COMPANY_ID 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/wxapp/distributor/aftersaleaddress", name = "店铺售后地址")
	public ResponseEntity<ApiResult<Object>> getAftersaleAddressByDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw) {
		long companyId = requirePositiveH5CompanyId(request);
		if (isMissingOrBlankDistributorIdForAftersaleQuery(distributorIdRaw)) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		String t = distributorIdRaw.trim();
		long distributorId;
		try {
			distributorId = Long.parseLong(t);
		} catch (NumberFormatException e) {
			Map<String, Object> emptyPayload = new LinkedHashMap<>();
			Map<String, Object> addr = new LinkedHashMap<>();
			addr.put("total_count", 0L);
			addr.put("list", List.of());
			emptyPayload.put("address", addr);
			emptyPayload.put("distributor_info", Collections.emptyList());
			return ResponseEntity.ok(ApiResult.ok(emptyPayload));
		}
		if (distributorId == 0L) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> payload =
				distributorAftersalesAddressReadService.getAftersaleAddressByDistributor(
						companyId, distributorId, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "用户白名单店铺列表",
			description =
					"鉴权面 front：方法级 @FrontAuth 覆盖类级 @FrontNoAuth（H5 Bearer JWT 必需；拦截器 401 Dingo 401001"
					+ " / disabled 403 Dingo 403001）；H5_COMPANY_ID 缺陷 → 401。user_id 取 claims（匿名 0 → 手机号"
					+ "查询无 → []）。判定：members.mobile（加密存储值）匹配 distributor_white_list → 有效店铺（is_valid=1/tr"
					+ "ue）按 distributor_id ASC。**data 直接为数组**：行=原始 toApiRow 73 键（**未格式化未解密**：mobile/con"
					+ "tact 加密原样、rate 原始 Integer、is_* 未归一）；无命中 []。只读无副作用。",
			operationId = "h5app.wxapp.distributor.whitelistByMember")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=原始店铺行数组（73 键；无命中 []）。example 为节选代表键（完整键集见 DistributionRawDistributorInfoRow）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionWhitelistShopsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "白名单命中（节选代表键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"distributor_id\":1,\"name\":\"示例店铺\",\"mo"
											+ "bile\":\"ENC(abc123)\",\"rate\":5,\"is_ziti\":1,\"is_valid\":\"true\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未登录/无手机号/无白名单（[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：方法级 FrontAuth 拦截器或 H5_COMPANY_ID 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/wxapp/distributor/whitelistByMember", name = "用户白名单店铺列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getDistributorListByWhiteMember(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		long userId = resolveH5UserId(request);
		List<Map<String, Object>> data =
				distributorWhiteListMemberShopListService.listShopsForMember(companyId, userId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "验证分销商id是否有效",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）：company_id 解析失败或 ≤0 → 40"
					+ "1 Dingo 401001。**多分支**：show_type=self → 白名单店铺（无命中 {}）；distributor_id 非空（含 false/"
					+ "非法 → 0）→ 指定查询（空 → 嵌入 422 店铺查询错误.；命中追加 status=is_valid 反转/old_valid=true）；isNosto"
					+ "res=1 → 购物车店铺集合最近自提店（无坐标用固定地址北京市东城区东长安街地理编码）；lng/lat 有效非 0 → 最近店（haversine+dista"
					+ "nce，公开或白名单混合过滤）；显式 0 → 总店（distributor_id=0）；无参且进店规则 radio_type=1 → 总店；否则默认店。**兜底"
					+ "**：is_valid 未设/false/0 → 默认店（is_default=1,is_valid=true）原始行或最小 3 键 {distributor_"
					+ "id:0,is_delivery:true,is_ziti:false}；is_valid=true → 尾字段 status=false/old_valid="
					+ "false/phone 解密 + show_score/show_marketing_activity/show_sales_count 附加。**lng/la"
					+ "t 范围校验**（±180/±90）→ 嵌入 422 经纬度范围错误.（方法级 DINGO；fieldErrors 不展开）。坐标缺失时可从会员默认地址回填（地"
					+ "理编码出站腾讯，失败 → 嵌入 422 地图服务未配置/地址识别失败）。行=SELECT * 72 列 snake 原样（mobile/contact 加密，仅"
					+ "尾字段 phone 解密）+ 格式化覆写（rate 字符串/12 is_* Boolean/is_dada 0-1）+ selfDeliveryRule。只读为"
					+ "主（地址经纬度补全可能异步 enqueue）。",
			operationId = "h5app.wxapp.distributor.is_valid",
			parameters = {
				@Parameter(name = "lng", in = ParameterIn.QUERY,
						description = "经度（缺省 0；±180 越界 → 嵌入 422；非 0 有效数字 → 最近店分支）", example = "121.47", schema = @Schema(type = "string")),
				@Parameter(name = "lat", in = ParameterIn.QUERY,
						description = "纬度（缺省 0；±90 越界 → 嵌入 422）", example = "31.23", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（非空即走指定查询；false/非法 → 0；显式 0 → 总店）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "show_type", in = ParameterIn.QUERY,
						description = "self → 白名单店铺分支（无命中 {}）", example = "self", schema = @Schema(type = "string")),
				@Parameter(name = "show_score", in = ParameterIn.QUERY,
						description = "非空 → 附加 scoreList{avg_star,default}", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "show_marketing_activity", in = ParameterIn.QUERY,
						description = "非空 → 附加 marketingActivityList（13 列行）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "show_sales_count", in = ParameterIn.QUERY,
						description = "非空 → 附加 sales_count", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "isNostores", in = ParameterIn.QUERY,
						description = "1 → 购物车店铺集合最近自提店分支（缺省 0）", example = "0", schema = @Schema(type = "integer")),
				@Parameter(name = "cart_type", in = ParameterIn.QUERY,
						description = "购物车类型（nostores 分支用；缺省 cart）", example = "cart", schema = @Schema(type = "string", defaultValue = "cart")),
				@Parameter(name = "order_type", in = ParameterIn.QUERY,
						description = "订单类型（nostores 分支用；缺省 service）", example = "service", schema = @Schema(type = "string", defaultValue = "service")),
				@Parameter(name = "seckill_id", in = ParameterIn.QUERY,
						description = "秒杀活动 id（nostores 分支用；缺省空串）", schema = @Schema(type = "string")),
				@Parameter(name = "seckill_ticket", in = ParameterIn.QUERY,
						description = "秒杀票据（nostores 分支用；缺省空串）", schema = @Schema(type = "string")),
				@Parameter(name = "iscrossborder", in = ParameterIn.QUERY,
						description = "跨境标记（nostores 分支用；缺省空串）", schema = @Schema(type = "string")),
				@Parameter(name = "bargain_id", in = ParameterIn.QUERY,
						description = "砍价活动 id（nostores 分支用；缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 多分支（原始 72 列 + 格式化覆写 + 分支附加键 / 最小 3 键兜底 / whitelist 无命中 {}）。业务失败：data.status_code=422（店铺查询错误. / 经纬度范围错误. / 地图服务未配置 / 地址识别失败）。schema allOf 合并；example 为各分支节选代表键（完整键集见 DistributionIsValidRawRow/DistributionIsValidData）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionIsValidSuccessEnvelopeDoc.class,
													DistributionIsValidBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-minimal",
											summary = "兜底最小 3 键",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":0,\"is_delivery\":true,\""
											+ "is_ziti\":false}}"),
									@ExampleObject(
											name = "success-explicit",
											summary = "指定 id 命中（status 反转/old_valid=true，节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":1,\"company_id\":11,\"nam"
											+ "e\":\"示例店铺\",\"is_valid\":\"true\",\"status\":false,\"old_valid\":true,\"phone\":\"ENC(a"
											+ "bc)\",\"store_address\":\"世纪大道100号\",\"store_name\":\"示例店铺\",\"rate\":\"0.05\",\"is_ziti"
											+ "\":true}}"),
									@ExampleObject(
											name = "success-tail",
											summary = "is_valid=true 尾字段（phone 解密 + show_* 附加，节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":1,\"company_id\":11,\"nam"
											+ "e\":\"示例店铺\",\"is_valid\":\"true\",\"status\":false,\"old_valid\":false,\"phone\":\"1380"
											+ "0138000\",\"store_address\":\"世纪大道100号\",\"store_name\":\"示例店铺\",\"scoreList\":{\"avg_st"
											+ "ar\":\"4.8\",\"default\":0},\"sales_count\":120}}"),
									@ExampleObject(
											name = "success-whitelist-empty",
											summary = "show_type=self 白名单无命中（{}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{}}"),
									@ExampleObject(
											name = "fail-shop",
											summary = "指定 id 查询空（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺查询错误.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-coords",
											summary = "经纬度越界（嵌入 422）",
											value = "{\"data\":{\"message\":\"经纬度范围错误.\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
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
	@GetMapping(value = "/wxapp/distributor/is_valid", name = "验证分销商id是否有效")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorIsValid(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "lng", required = false) String lngParam,
			@Parameter(hidden = true) @RequestParam(name = "lat", required = false) String latParam,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "show_type", required = false) String showType,
			@Parameter(hidden = true) @RequestParam(name = "show_score", required = false) String showScoreRaw,
			@Parameter(hidden = true) @RequestParam(name = "show_marketing_activity", required = false) String showMarketingRaw,
			@Parameter(hidden = true) @RequestParam(name = "show_sales_count", required = false) String showSalesCountRaw,
			@Parameter(hidden = true) @RequestParam(name = "isNostores", required = false) Integer isNostoresRaw,
			@Parameter(hidden = true) @RequestParam(name = "cart_type", required = false) String cartTypeRaw,
			@Parameter(hidden = true) @RequestParam(name = "order_type", required = false) String orderTypeRaw,
			@Parameter(hidden = true) @RequestParam(name = "seckill_id", required = false) String seckillIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "seckill_ticket", required = false) String seckillTicketRaw,
			@Parameter(hidden = true) @RequestParam(name = "iscrossborder", required = false) String iscrossborderRaw,
			@Parameter(hidden = true) @RequestParam(name = "bargain_id", required = false) String bargainIdRaw) {
		long companyId = requirePositiveH5CompanyId(request);
		long userId = resolveH5UserId(request);
		long filterCompanyId = companyId;
		long authCompanyId = companyId;
		DistributorIsValidQuery query =
				DistributorIsValidQuery.of(
						lngParam,
						latParam,
						distributorIdRaw,
						showType,
						showScoreRaw,
						showMarketingRaw,
						showSalesCountRaw,
						isNostoresRaw,
						cartTypeRaw,
						orderTypeRaw,
						seckillIdRaw,
						seckillTicketRaw,
						iscrossborderRaw,
						bargainIdRaw);
		Map<String, Object> data =
				distributorH5GetDistributorIsValidService.getDistributorIsValid(
						companyId, userId, filterCompanyId, authCompanyId, query);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取店铺列表",
			description =
					"鉴权面 front 公开（方法级 @FrontNoAuth，security=[]，无 403 面）：company_id 解析失败或 ≤0 → 401 Din"
					+ "go 401001。**坐标校验**：lng/lat 仅传其一 → 嵌入 400 errors validation.required；非数字 → valida"
					+ "tion.numeric；越界（±180/±90）→ 中文范围文案（Advice 展开 errors）。type：1 省市区 LIKE+请求坐标/默认地址；2 "
					+ "默认地址坐标；3 省市区+city/address 地理编码；缺省 请求坐标→默认地址→is_recommend=1。sort_type：1/2 有 geo 距"
					+ "离升/降序否则默认店优先；3/4 净销量/净额 FIELD 排序；其他 created DESC。is_valid 缺省 IN(true,false)；show"
					+ "_type=self 白名单（无命中空结果，无坐标附 sort_id）；否则公开或白名单混合。isNostores 非 0 → 购物车店铺集合+is_ziti="
					+ "1；card_id/distributor_tag_id/item_tag_id/exclude_distributor_id 过滤；禁用商家店铺剔除。data"
					+ " 恒 5 键（total_count/list/tagList 6 键标签/**defualt_address 拼写原样** 17 键或{}/is_recomm"
					+ "end）。行 79 键格式化+distance 三件套+*_lang+sort_id+distributor_category_name+show_* 条件块（"
					+ "tagList 13 键/discountCardList 16 列/marketingActivityList 13 列/sales_count/scoreL"
					+ "ist/itemList 7 键每店 10 条）。副作用：默认地址坐标非数字异步 enqueue；地理编码出站。",
			operationId = "h5app.wxapp.distributor.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；非法 → 1）", example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 10；非法 → 10；<1 归一 1）", example = "10", schema = @Schema(type = "string", defaultValue = "10")),
				@Parameter(name = "lng", in = ParameterIn.QUERY,
						description = "经度（与 lat 成对；仅传其一/非数字/越界 → 嵌入 400）", example = "121.47", schema = @Schema(type = "string")),
				@Parameter(name = "lat", in = ParameterIn.QUERY,
						description = "纬度（同上）", example = "31.23", schema = @Schema(type = "string")),
				@Parameter(name = "province", in = ParameterIn.QUERY,
						description = "省 LIKE（type=1/3）", example = "上海", schema = @Schema(type = "string")),
				@Parameter(name = "city", in = ParameterIn.QUERY,
						description = "市 LIKE（type=1/3；type=3 兼地理编码）", example = "上海", schema = @Schema(type = "string")),
				@Parameter(name = "area", in = ParameterIn.QUERY,
						description = "区 LIKE（去「区」后缀）", example = "浦东", schema = @Schema(type = "string")),
				@Parameter(name = "address", in = ParameterIn.QUERY,
						description = "详细地址（type=3 地理编码）", example = "世纪大道100号", schema = @Schema(type = "string")),
				@Parameter(name = "type", in = ParameterIn.QUERY,
						description = "定位模式（1 省市区/2 默认地址/3 地址编码/缺省 0 坐标或推荐）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "show_tag", in = ParameterIn.QUERY,
						description = "非 0 → 行附 tagList（缺省 1）", example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "show_discount", in = ParameterIn.QUERY,
						description = "非 0 → 行附 discountCardList（缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "show_marketing_activity", in = ParameterIn.QUERY,
						description = "非 0 → 行附 marketingActivityList（缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "show_sales_count", in = ParameterIn.QUERY,
						description = "非 0 → 行附 sales_count（缺省 1）", example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "show_score", in = ParameterIn.QUERY,
						description = "非 0 → 行附 scoreList（缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "show_items", in = ParameterIn.QUERY,
						description = "非 0 → 行附 itemList（每店 10 条；缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "item_tag_id", in = ParameterIn.QUERY,
						description = "商品标签 id 逗号分隔（show_items 过滤）", schema = @Schema(type = "string")),
				@Parameter(name = "search_type", in = ParameterIn.QUERY,
						description = "1 店名或商品名命中 / 其他仅店名（缺省 1）", example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "name", in = ParameterIn.QUERY,
						description = "店名 LIKE（search_type=1 兼商品名）", example = "示例", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（非 0/false 精确过滤）", schema = @Schema(type = "string")),
				@Parameter(name = "distributorIds", in = ParameterIn.QUERY,
						description = "店铺 id 多值（distributor_id 缺省时生效）", schema = @Schema(type = "string")),
				@Parameter(name = "is_ziti", in = ParameterIn.QUERY,
						description = "自提过滤（Integer）", schema = @Schema(type = "string")),
				@Parameter(name = "is_delivery", in = ParameterIn.QUERY,
						description = "配送过滤（Integer）", schema = @Schema(type = "string")),
				@Parameter(name = "is_dada", in = ParameterIn.QUERY,
						description = "达达过滤（Integer）", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_category_id", in = ParameterIn.QUERY,
						description = "店铺分类等值（非数字忽略）", schema = @Schema(type = "string")),
				@Parameter(name = "exclude_distributor_id", in = ParameterIn.QUERY,
						description = "排除店铺 id（正 Long）", schema = @Schema(type = "string")),
				@Parameter(name = "is_valid", in = ParameterIn.QUERY,
						description = "有效状态精确匹配（缺省 IN(true,false)）", schema = @Schema(type = "string")),
				@Parameter(name = "get_shop", in = ParameterIn.QUERY,
						description = "非 0/false → 要求 shop_id 非空", schema = @Schema(type = "string")),
				@Parameter(name = "card_id", in = ParameterIn.QUERY,
						description = "卡券 id → 关联店铺集合过滤", schema = @Schema(type = "string")),
				@Parameter(name = "isNostores", in = ParameterIn.QUERY,
						description = "非 0 → 购物车店铺集合+自提（缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "cart_type", in = ParameterIn.QUERY,
						description = "购物车类型（nostores 用；缺省 cart）", example = "cart", schema = @Schema(type = "string", defaultValue = "cart")),
				@Parameter(name = "order_type", in = ParameterIn.QUERY,
						description = "订单类型（nostores 用；缺省 service）", example = "service", schema = @Schema(type = "string", defaultValue = "service")),
				@Parameter(name = "seckill_id", in = ParameterIn.QUERY,
						description = "秒杀 id（nostores 用；缺省空串）", schema = @Schema(type = "string", defaultValue = "")),
				@Parameter(name = "seckill_ticket", in = ParameterIn.QUERY,
						description = "秒杀票据（nostores 用；缺省空串）", schema = @Schema(type = "string", defaultValue = "")),
				@Parameter(name = "iscrossborder", in = ParameterIn.QUERY,
						description = "跨境标记（nostores 用；缺省空串）", schema = @Schema(type = "string", defaultValue = "")),
				@Parameter(name = "bargain_id", in = ParameterIn.QUERY,
						description = "砍价 id（nostores 用；缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "distributor_tag_id", in = ParameterIn.QUERY,
						description = "店铺标签 id 逗号分隔过滤", schema = @Schema(type = "string")),
				@Parameter(name = "sort_type", in = ParameterIn.QUERY,
						description = "排序（1/2 距离或默认店；3/4 销量/销售额；其他 created DESC；缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "show_type", in = ParameterIn.QUERY,
						description = "self → 白名单店铺（附 sort_id）", schema = @Schema(type = "string", defaultValue = ""))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 5 键（total_count/list/tagList/defualt_address/is_recommend）。业务失败：data.status_code=400（经纬度范围错误. + errors）。行 example 为节选代表键（完整键集见 DistributionShopListRow）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionShopListSuccessEnvelopeDoc.class,
													DistributionShopListCoords400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "geo 列表（行节选 + show_sales_count/show_score 块）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"distributor_i"
											+ "d\":1,\"name\":\"示例店铺\",\"mobile\":\"13800138000\",\"rate\":\"0.05\",\"is_ziti\":true,\""
											+ "distance\":\"1.25\",\"distance_show\":\"1.25\",\"distance_unit\":\"km\",\"distributor_ca"
											+ "tegory_name\":\"餐饮\",\"sales_count\":120,\"scoreList\":{\"avg_star\":\"4.8\",\"default\""
											+ ":0}}],\"tagList\":[{\"tag_id\":3,\"tag_name\":\"优质\",\"tag_color\":\"#FF0000\",\"font_co"
											+ "lor\":\"#FFFFFF\",\"description\":null,\"tag_icon\":null}],\"defualt_address\":{},\"is_r"
											+ "ecommend\":0}}"),
									@ExampleObject(
											name = "success-recommend",
											summary = "无定位兜底（is_recommend=1，空列表）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],\"tagList\":[]"
											+ ",\"defualt_address\":{},\"is_recommend\":1}}"),
									@ExampleObject(
											name = "fail-coords",
											summary = "坐标非数字（嵌入 400 + errors）",
											value = "{\"data\":{\"message\":\"经纬度范围错误.\",\"errors\":{\"lng\":[\"validation.numeric\"],\"lat\""
											+ ":[\"validation.numeric\"]},\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis/地理编码异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@GetMapping(value = "/wxapp/distributor/list", name = "获取店铺列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false, defaultValue = "10") String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(name = "lng", required = false) String lng,
			@Parameter(hidden = true) @RequestParam(name = "lat", required = false) String lat,
			@Parameter(hidden = true) @RequestParam(name = "province", required = false) String province,
			@Parameter(hidden = true) @RequestParam(name = "city", required = false) String city,
			@Parameter(hidden = true) @RequestParam(name = "area", required = false) String area,
			@Parameter(hidden = true) @RequestParam(name = "address", required = false) String address,
			@Parameter(hidden = true) @RequestParam(name = "type", required = false, defaultValue = "0") String typeRaw,
			@Parameter(hidden = true) @RequestParam(name = "show_tag", required = false, defaultValue = "1") String showTagRaw,
			@Parameter(hidden = true) @RequestParam(name = "show_discount", required = false, defaultValue = "0") String showDiscountRaw,
			@Parameter(hidden = true) @RequestParam(name = "show_marketing_activity", required = false, defaultValue = "0") String showMarketingActivityRaw,
			@Parameter(hidden = true) @RequestParam(name = "show_sales_count", required = false, defaultValue = "1") String showSalesCountRaw,
			@Parameter(hidden = true) @RequestParam(name = "show_score", required = false, defaultValue = "0") String showScoreRaw,
			@Parameter(hidden = true) @RequestParam(name = "show_items", required = false, defaultValue = "0") String showItemsRaw,
			@Parameter(hidden = true) @RequestParam(name = "item_tag_id", required = false) String itemTagIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "search_type", required = false, defaultValue = "1") String searchTypeRaw,
			@Parameter(hidden = true) @RequestParam(name = "name", required = false) String name,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "distributorIds", required = false) List<String> distributorIds,
			@Parameter(hidden = true) @RequestParam(name = "is_ziti", required = false) Integer isZiti,
			@Parameter(hidden = true) @RequestParam(name = "is_delivery", required = false) Integer isDelivery,
			@Parameter(hidden = true) @RequestParam(name = "is_dada", required = false) Integer isDada,
			@Parameter(hidden = true) @RequestParam(name = "distributor_category_id", required = false) String distributorCategoryIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "exclude_distributor_id", required = false) String excludeDistributorIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "is_valid", required = false) String isValidRaw,
			@Parameter(hidden = true) @RequestParam(name = "get_shop", required = false) String getShopRaw,
			@Parameter(hidden = true) @RequestParam(name = "card_id", required = false) String cardId,
			@Parameter(hidden = true) @RequestParam(name = "isNostores", required = false, defaultValue = "0") String isNostoresRaw,
			@Parameter(hidden = true) @RequestParam(name = "cart_type", required = false, defaultValue = "cart") String cartType,
			@Parameter(hidden = true) @RequestParam(name = "order_type", required = false, defaultValue = "service") String orderType,
			@Parameter(hidden = true) @RequestParam(name = "seckill_id", required = false, defaultValue = "") String seckillId,
			@Parameter(hidden = true) @RequestParam(name = "seckill_ticket", required = false, defaultValue = "") String seckillTicket,
			@Parameter(hidden = true) @RequestParam(name = "iscrossborder", required = false, defaultValue = "") String iscrossborder,
			@Parameter(hidden = true) @RequestParam(name = "bargain_id", required = false, defaultValue = "0") String bargainIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "distributor_tag_id", required = false) String distributorTagIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "sort_type", required = false, defaultValue = "0") String sortTypeRaw,
			@Parameter(hidden = true) @RequestParam(name = "show_type", required = false, defaultValue = "") String showType) {
		long companyId = requirePositiveH5CompanyId(request);
		long userId = resolveH5UserId(request);
		String requestLangTag = RequestLangTag.current(langueProperties);
		DistributorWxappShopListQuery q = buildWxappShopListQuery(
				pageRaw,
				pageSizeRaw,
				lng,
				lat,
				province,
				city,
				area,
				address,
				typeRaw,
				showTagRaw,
				showDiscountRaw,
				showMarketingActivityRaw,
				showSalesCountRaw,
				showScoreRaw,
				showItemsRaw,
				itemTagIdRaw,
				searchTypeRaw,
				name,
				distributorIdRaw,
				distributorIds,
				isZiti,
				isDelivery,
				isDada,
				distributorCategoryIdRaw,
				excludeDistributorIdRaw,
				isValidRaw,
				getShopRaw,
				cardId,
				isNostoresRaw,
				cartType,
				orderType,
				seckillId,
				seckillTicket,
				iscrossborder,
				bargainIdRaw,
				distributorTagIdRaw,
				sortTypeRaw,
				showType);
		Map<String, Object> body = distributorH5GetDistributorListService.getDistributorList(companyId, userId, q, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	private static DistributorWxappShopListQuery buildWxappShopListQuery(
			String pageRaw,
			String pageSizeRaw,
			String lng,
			String lat,
			String province,
			String city,
			String area,
			String address,
			String typeRaw,
			String showTagRaw,
			String showDiscountRaw,
			String showMarketingActivityRaw,
			String showSalesCountRaw,
			String showScoreRaw,
			String showItemsRaw,
			String itemTagIdRaw,
			String searchTypeRaw,
			String name,
			String distributorIdRaw,
			List<String> distributorIds,
			Integer isZiti,
			Integer isDelivery,
			Integer isDada,
			String distributorCategoryIdRaw,
			String excludeDistributorIdRaw,
			String isValidRaw,
			String getShopRaw,
			String cardId,
			String isNostoresRaw,
			String cartType,
			String orderType,
			String seckillId,
			String seckillTicket,
			String iscrossborder,
			String bargainIdRaw,
			String distributorTagIdRaw,
			String sortTypeRaw,
			String showType) {
		int page = parseIntLoose(pageRaw, 1);
		int pageSize = parseIntLoose(pageSizeRaw, 10);
		int type = parseIntLoose(typeRaw, 0);
		int showTag = parseIntLoose(showTagRaw, 1);
		int showDiscount = parseIntLoose(showDiscountRaw, 0);
		int showMarketingActivity = parseIntLoose(showMarketingActivityRaw, 0);
		int showSalesCount = parseIntLoose(showSalesCountRaw, 1);
		int showScore = parseIntLoose(showScoreRaw, 0);
		int showItems = parseIntLoose(showItemsRaw, 0);
		int searchType = parseIntLoose(searchTypeRaw, 1);
		int sortType = parseIntLoose(sortTypeRaw, 0);
		String bargainId = bargainIdRaw == null ? "0" : bargainIdRaw;
		List<String> dids = distributorIds == null ? List.of() : distributorIds;
		return new DistributorWxappShopListQuery(
				page,
				pageSize,
				lng,
				lat,
				province,
				city,
				area,
				address,
				type,
				showTag,
				showDiscount,
				showMarketingActivity,
				showSalesCount,
				showScore,
				showItems,
				itemTagIdRaw,
				searchType,
				name,
				distributorIdRaw,
				dids,
				isZiti,
				isDelivery,
				isDada,
				distributorCategoryIdRaw,
				excludeDistributorIdRaw,
				isValidRaw,
				getShopRaw,
				cardId,
				isNostoresRaw,
				cartType,
				orderType,
				seckillId,
				seckillTicket,
				iscrossborder,
				bargainId,
				distributorTagIdRaw,
				sortType,
				showType);
	}

	@Operation(
			summary = "获取店铺分类列表",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，本方法无 @FrontAuth → 匿名链，security=[]，无 403 面）：匿名解析失败 →"
					+ " 401 Dingo 401001。**company_id 解析**：鉴权 company_id 优先（>0），否则 query company_id（纯 L"
					+ "ong）；均无效 → **真实 HTTP 422 标准 ApiResult「公司ID不能为空」**（类级 resource=PLAIN）。page 缺省 1、p"
					+ "ageSize 缺省 20（非法回落缺省；**无下限/上限校验**）。category_name LIKE 模糊（escapeSqlLike 后再经 MyBat"
					+ "is-Plus like 补 % → 双重 %% 包裹）。created DESC。data={total_count(int),list}，行恒 6 键（ca"
					+ "tegory_id/company_id/category_name/category_code 8 位 HEX/created/updated）。只读无副作用"
					+ "。",
			operationId = "h5app.wxapp.distributor.category.list",
			parameters = {
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "企业 id（鉴权 company_id 优先；均无效 → 真实 422 公司ID不能为空）", example = "11", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；非法 → 1；无下限校验）", example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；非法 → 20；无上限校验）", example = "20", schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(name = "category_name", in = ParameterIn.QUERY,
						description = "分类名称 LIKE 模糊（双重 %% 包裹）", example = "餐饮", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count(int),list}（行 6 键）。无业务失败嵌入分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionCategoryListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "分类一页（6 键行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"category_id\""
											+ ":3,\"company_id\":11,\"category_name\":\"餐饮\",\"category_code\":\"A1B2C3D4\",\"created\""
											+ ":1767225600,\"updated\":1767225600}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无分类（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（类级 unauthorized=true）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（**类级 resource=PLAIN → 标准 ApiResult**）：company_id 均无效 → {code:422,msg:公司ID不能为空}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionCategoryCompany422EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-company",
												value = "{\"code\":422,\"msg\":\"公司ID不能为空\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/distributor/category/list", name = "获取店铺分类列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorCategoryList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "company_id", required = false) String companyIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "category_name", required = false) String categoryName) {
		long companyId = resolveCompanyIdForCategoryList(request, companyIdRaw);
		if (companyId <= 0L) {
			throw new ResourceException("公司ID不能为空");
		}
		int page = parseIntLoose(pageRaw, 1);
		int pageSize = parseIntLoose(pageSizeRaw, 20);
		Map<String, Object> data = distributorCategoryService.list(companyId, page, pageSize, categoryName);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/**
	 * 对齐 PHP：{@code GET /wxapp/distributor/salesperson/qrcode}（frontnoauth）。
	 */
	@Operation(
			summary = "获取单门店导购二维码",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）：匿名解析失败 → 401 Dingo 40100"
					+ "1。company_id 鉴权优先兜底 query（≤0 → **真实 422 公司ID不能为空**，类级 PLAIN）；distributor_id 宽松 L"
					+ "ong ≤0 → **真实 422 店铺ID不能为空**。unionid：claims 优先，缺失且登录 → 会员关联查询。**恒成功**：店铺无/shop_c"
					+ "ode 空/营销中心异常 → 6 键空串形态；命中 → 营销中心（members.store.salesperson.qrcode.single 签名出站）返回"
					+ "键 putAll 覆盖 6 键基础（work_qrcode/work_qrcode_configid/salesperson_name/salesperson_"
					+ "avatar/salesperson_common_name/bg_avatar_url）；有二维码无头像 → 回填企微配置头像 + 通用名 客服。副作用：出站"
					+ "营销中心签名查询；企微配置读取异常被吞。",
			operationId = "h5app.wxapp.distributor.salesperson.qrcode",
			parameters = {
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "企业 id（鉴权优先；均无效 → 真实 422）", example = "11", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松 Long；≤0 → 真实 422 店铺ID不能为空）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 **恒成功**：标准 ApiResult data=6 键基础形态（营销中心命中时其键覆盖；无命中全空串）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionSalespersonQrcodeSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导购二维码命中（6 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"work_qrcode\":\"https://work.weixin.qq.com"
											+ "/ca/abc123\",\"work_qrcode_configid\":\"cfg123\",\"salesperson_name\":\"张三\",\"salespers"
											+ "on_avatar\":\"https://cdn.example.com/avatar.png\",\"salesperson_common_name\":\"\",\"bg"
											+ "_avatar_url\":\"https://cdn.example.com/bg.png\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "店铺无编码/营销中心异常（全空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"work_qrcode\":\"\",\"work_qrcode_configid"
											+ "\":\"\",\"salesperson_name\":\"\",\"salesperson_avatar\":\"\",\"salesperson_common_name"
											+ "\":\"\",\"bg_avatar_url\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（**类级 resource=PLAIN → 标准 ApiResult**）：公司ID不能为空 / 店铺ID不能为空。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionSalespersonQrcodeFail422EnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "fail-company",
												value = "{\"code\":422,\"msg\":\"公司ID不能为空\"}"),
										@ExampleObject(
												name = "fail-shop",
												value = "{\"code\":422,\"msg\":\"店铺ID不能为空\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（营销中心/企微配置异常已被吞）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/distributor/salesperson/qrcode", name = "获取单门店导购二维码")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDistributorSalespersonQrcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "company_id", required = false) String companyIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw) {
		long companyId = resolveCompanyIdForCategoryList(request, companyIdRaw);
		if (companyId <= 0L) {
			throw new ResourceException("公司ID不能为空");
		}
		long distributorId = parseH5DistributorIdLoose(distributorIdRaw);
		if (distributorId <= 0L) {
			throw new ResourceException("店铺ID不能为空");
		}
		long userId = resolveH5UserId(request);
		String unionid = resolveH5Unionid(request);
		Map<String, Object> data =
				distributorH5GetSalespersonQrcodeService.getSalespersonQrcode(
						companyId, distributorId, userId, unionid);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/**
	 * 对齐 PHP：{@code auth.company_id} 优先，否则 query {@code company_id}。
	 */
	private static long resolveCompanyIdForCategoryList(HttpServletRequest request, String companyIdRaw) {
		Long fromAuth = readNullableH5CompanyIdFromRequestAttributes(request);
		if (fromAuth != null && fromAuth > 0L) {
			return fromAuth;
		}
		if (companyIdRaw != null && StringUtils.hasText(companyIdRaw.trim())) {
			try {
				return Long.parseLong(companyIdRaw.trim());
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		return fromAuth == null ? 0L : fromAuth;
	}

	private static String resolveH5Unionid(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> m)) {
			return "";
		}
		Object unionid = m.get("unionid");
		if (unionid == null) {
			return "";
		}
		String s = String.valueOf(unionid).trim();
		return StringUtils.hasText(s) ? s : "";
	}

	@Operation(
			summary = "店铺全量列表",
			description =
					"鉴权面 front 公开（方法级 @FrontNoAuth，security=[]）：有效 JWT 取 company_id（无 403 面）；否则匿名链 ap"
					+ "pid/固定租户/query company_id/Origin；失败或 ≤0 → 401 Dingo 401001。查询固定 **distributor_se"
					+ "lf=0（不含总店）** 且 is_valid IN(true,false)；name/province/city LIKE 模糊（转义）。page 缺省 1（"
					+ "<1 归一 1）、pageSize 缺省 10（≤0 → 10，**无上限**；非法回落缺省）。**lng/lat 均传非 0 且 Double 可解析 → g"
					+ "eo**：haversine 公里，delivery_distance>0 的店按 distance≤delivery_distance 过滤；行含 dista"
					+ "nce（公里字符串）+ distance_show（<1km 米取整/否则公里 2 位）+ distance_unit（m/km）。**无 ORDER BY（D"
					+ "B 自然序）**。data={total_count(int),list}，行 79 键（formatStoreRow，mobile/contact 解密明文）"
					+ "+ 条件 distance/*_lang（8 种）。只读。",
			operationId = "h5app.wxapp.distributor.alllist",
			parameters = {
				@Parameter(name = "lng", in = ParameterIn.QUERY,
						description = "经度（与 lat 均传非 0 且可解析 → geo 距离过滤/展示）", example = "121.47", schema = @Schema(type = "string")),
				@Parameter(name = "lat", in = ParameterIn.QUERY,
						description = "纬度（同上）", example = "31.23", schema = @Schema(type = "string")),
				@Parameter(name = "name", in = ParameterIn.QUERY,
						description = "店铺名 LIKE 模糊", example = "示例", schema = @Schema(type = "string")),
				@Parameter(name = "province", in = ParameterIn.QUERY,
						description = "省 LIKE 模糊", example = "上海", schema = @Schema(type = "string")),
				@Parameter(name = "city", in = ParameterIn.QUERY,
						description = "市 LIKE 模糊", example = "上海", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 归一 1；非法 → 1）", example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 10；≤0 → 10；无上限；非法 → 10）", example = "10", schema = @Schema(type = "string", defaultValue = "10"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count(int),list}（行 79 键 + 条件 distance/*_lang）。example 为节选代表键（完整键集见 DistributionAllListRow）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionAllListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-geo",
											summary = "geo 启用（节选代表键，含 distance 三件套）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"distributor_i"
											+ "d\":1,\"name\":\"示例店铺\",\"mobile\":\"13800138000\",\"contact\":\"张三\",\"rate\":\"0.05\","
											+ "\"is_ziti\":true,\"distance\":\"1.25\",\"distance_show\":\"1.25\",\"distance_unit\":\"km"
											+ "\",\"selfDeliveryRule\":{\"is_open\":false,\"min_amount\":0,\"freight_fee\":0,\"rule\":["
											+ "{\"selected\":false,\"full\":0,\"freight_fee\":0},{\"selected\":false,\"full\":0,\"freig"
											+ "ht_fee\":0}]}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配店铺",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@GetMapping(value = "/wxapp/distributor/alllist", name = "店铺全量列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAllDistributorList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "lng", required = false) String lng,
			@Parameter(hidden = true) @RequestParam(value = "lat", required = false) String lat,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String name,
			@Parameter(hidden = true) @RequestParam(value = "province", required = false) String province,
			@Parameter(hidden = true) @RequestParam(value = "city", required = false) String city,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "10") String pageSizeRaw) {
		long companyId = requirePositiveH5CompanyId(request);
		int page = 1;
		if (pageRaw != null && StringUtils.hasText(pageRaw.trim())) {
			try {
				page = Integer.parseInt(pageRaw.trim());
			} catch (NumberFormatException ignored) {
				page = 1;
			}
		}
		int pageSize = 10;
		if (pageSizeRaw != null && StringUtils.hasText(pageSizeRaw.trim())) {
			try {
				pageSize = Integer.parseInt(pageSizeRaw.trim());
			} catch (NumberFormatException ignored) {
				pageSize = 10;
			}
		}
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				distributorH5GetAllDistributorListService.getAllDistributorList(
						companyId, lng, lat, name, province, city, page, pageSize, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取全部门店",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）：company_id 解析失败或 ≤0 → 40"
					+ "1 Dingo 401001。查询固定 **distributor_self=0 且 is_valid=true**；distributor_id/region"
					+ "auth_id >0 等值过滤；first_letter 非空等值；**category_id 仅回显 filter 不参与查询**；sort_type=5 →"
					+ " first_letter ASC + distributor_id DESC，其他 → created DESC + distributor_id DESC。"
					+ "page 缺省 1（<1 归一）；pageSize 缺省 10（**≤0 → 不分页全量**）。**total_count 恒 0**（searchCount="
					+ "false 响应契约）；tagList 恒 []；filter 回显固定 3 键 + 条件 4 键。行恒 4 键（distributor_id/name/log"
					+ "o/first_letter；name/logo 语言覆盖）。只读。",
			operationId = "h5app.wxapp.distributor.get_all_distributor",
			parameters = {
				@Parameter(name = "regionauth_id", in = ParameterIn.QUERY,
						description = "区域授权 id（>0 等值过滤；缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "category_id", in = ParameterIn.QUERY,
						description = "分类 id（**仅回显 filter，不参与查询过滤**；缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "first_letter", in = ParameterIn.QUERY,
						description = "名称首字母（非空等值过滤）", example = "S", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（>0 等值过滤；缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 归一 1；非法 → 1）", example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 10；**≤0 → 不分页全量**；非法 → 10）", example = "10", schema = @Schema(type = "string", defaultValue = "10")),
				@Parameter(name = "sort_type", in = ParameterIn.QUERY,
						description = "排序（5 → first_letter ASC；其他 → created DESC；均次级 distributor_id DESC）", example = "0", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 4 键（total_count 恒 0 / list 4 键行 / tagList 恒 [] / filter 回显）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionMinimalShopSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "首字母过滤命中（filter 含 first_letter）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[{\"distributor_i"
											+ "d\":1,\"name\":\"示例店铺\",\"logo\":\"https://cdn.example.com/logo.png\",\"first_letter\":"
											+ "\"S\"}],\"tagList\":[],\"filter\":{\"company_id\":11,\"distributor_self\":0,\"is_valid\""
											+ ":\"true\",\"first_letter\":\"S\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（filter 仅固定 3 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],\"tagList\":[]"
											+ ",\"filter\":{\"company_id\":11,\"distributor_self\":0,\"is_valid\":\"true\"}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/distributor/get_all_distributor", name = "获取全部门店")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAllDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "regionauth_id", required = false, defaultValue = "0") String regionauthIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "category_id", required = false, defaultValue = "0") String categoryIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "first_letter", required = false) String firstLetter,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "10") String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "sort_type", required = false, defaultValue = "0") String sortTypeRaw) {
		long companyId = requirePositiveH5CompanyId(request);
		int regionauthId = parseIntLoose(regionauthIdRaw, 0);
		int categoryId = parseIntLoose(categoryIdRaw, 0);
		long distributorIdFilter = parseH5DistributorIdLoose(distributorIdRaw);
		int sortType = parseIntLoose(sortTypeRaw, 0);
		int page = parseIntLoose(pageRaw, 1);
		int pageSize = parseIntLoose(pageSizeRaw, 10);
		String countryCode = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				distributorH5GetAllDistributorMinimalService.getAllDistributor(
						companyId,
						regionauthId,
						categoryId,
						distributorIdFilter,
						firstLetter,
						sortType,
						page,
						pageSize,
						countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "总部自提点店铺详情",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）：匿名解析失败 → 401 Dingo 40100"
					+ "1。**company_id 特例**：属性缺失兜底 1；空白/解析 0/≤0 → data=[]（不报错）。无业务入参。总店 SQL：distributor_"
					+ "self=1 LIMIT 1（不校验 is_valid）；无 → data=[]。命中 → 79 键格式化行（mobile/contact 解密明文；**dis"
					+ "tributor_id 保留真实 id**，区别 detail 虚拟总店覆写 0）+ 条件 *_lang 8 种（语言覆盖同时替换主字段）。只读无副作用。",
			operationId = "h5app.wxapp.distributor.self")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 二态（总店 79 键行 / []）。example 为节选代表键（完整键集见 DistributionDefaultDetailRow）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionSelfDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "总店命中（节选代表键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":1,\"name\":\"总部店铺\",\"mob"
											+ "ile\":\"13800138000\",\"contact\":\"张三\",\"rate\":\"0.05\",\"is_ziti\":true,\"distributo"
											+ "r_self\":1,\"selfDeliveryRule\":{\"is_open\":false,\"min_amount\":0,\"freight_fee\":0,\""
											+ "rule\":[{\"selected\":false,\"full\":0,\"freight_fee\":0},{\"selected\":false,\"full\":0"
											+ ",\"freight_fee\":0}]}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无总店或 company_id≤0（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/distributor/self", name = "总部自提点店铺详情")
	public ResponseEntity<ApiResult<Object>> getDistributionSelfDetail(
			@Parameter(hidden = true) HttpServletRequest request) {
		Long authNullable = readNullableH5CompanyIdFromRequestAttributes(request);
		long companyIdForFilter = Optional.ofNullable(authNullable).orElse(1L);
		if (companyIdForFilter <= 0L) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> row =
				distributorH5GetSelfShopDetailService.getSelfShopRow(companyIdForFilter, requestLangTag);
		if (row == null || row.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "默认店铺详情",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）：**company_id 解析特例**（reso"
					+ "lveH5CompanyIdWithLegacyDefault）：属性缺失 → **兜底 1**；空白串/解析 0 → data=[]；非数字串 → 401 D"
					+ "ingo 401001。无业务入参。默认店 SQL：is_default=1，created DESC LIMIT 1（**不校验 is_valid、不回退总店"
					+ "**）；无 → data=[]。命中 → 79 键格式化行（mobile/contact 解密明文；rate /100 字符串；is_* 归一 Boolean；"
					+ "selfDeliveryRule Redis 缺省模板）+ 条件 *_lang 8 种。只读无副作用。",
			operationId = "h5app.wxapp.distributor.default")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 二态（默认店 79 键行 / []）。example 为节选代表键（完整键集见 DistributionDefaultDetailRow）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionDefaultDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "默认店命中（节选代表键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":1,\"name\":\"示例店铺\",\"mob"
											+ "ile\":\"13800138000\",\"contact\":\"张三\",\"rate\":\"0.05\",\"is_ziti\":true,\"is_default"
											+ "\":true,\"selfDeliveryRule\":{\"is_open\":false,\"min_amount\":0,\"freight_fee\":0,\"rul"
											+ "e\":[{\"selected\":false,\"full\":0,\"freight_fee\":0},{\"selected\":false,\"full\":0,\""
											+ "freight_fee\":0}]}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无默认店或 company_id≤0（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败（Dingo 401001）或 H5_COMPANY_ID 属性为非数字串 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/distributor/default", name = "默认店铺详情")
	public ResponseEntity<ApiResult<Object>> getDistributionDefaultDetail(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = resolveH5CompanyIdWithLegacyDefault(request);
		if (companyId <= 0L) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> row =
				distributorH5GetDistributionDefaultDetailService.getDistributionDefaultDetail(
						companyId, requestLangTag);
		if (row.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "店铺配送方式",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）。**quick 分支**：distributor"
					+ "_id 缺失/空白/字面 undefined（大小写敏感）→ **不校验租户**恒返回 [{快递配送,delivery}]；字面 0 与其他值走店铺路径（非 L"
					+ "ong → 0）。店铺路径：company_id 缺陷 → 401 Dingo 401001；resolveForCompanyShop（指定 id 有效行 →"
					+ " 默认店 → 总店）；is_ziti=true → ziti 行（含 address，null → 空串）在前，is_delivery=true → deliv"
					+ "ery 行（无 address 键）在后；均否/无店铺 → []。**lng/lat 签名接收但方法体未使用**。只读无副作用。",
			operationId = "h5app.wxapp.distributor.deliverytype",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（缺失/空白/undefined → quick 恒快递配送；0/非法 → 默认店/总店解析）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "lng", in = ParameterIn.QUERY,
						description = "经度（签名接收但当前实现未使用）", schema = @Schema(type = "string")),
				@Parameter(name = "lat", in = ParameterIn.QUERY,
						description = "纬度（签名接收但当前实现未使用）", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=配送方式数组（quick 单 delivery 行 / 店铺 0~2 行，ziti 行含 address）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionDeliveryTypeSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-quick",
											summary = "quick 分支（恒快递配送）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"delivery_name\":\"快递配送\",\"delivery_type"
											+ "\":\"delivery\"}]}"),
									@ExampleObject(
											name = "success-both",
											summary = "自提+快递（ziti 在前含 address）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"delivery_name\":\"自提\",\"delivery_type\":"
											+ "\"ziti\",\"address\":\"世纪大道100号\"},{\"delivery_name\":\"快递配送\",\"delivery_type\":\"deliv"
											+ "ery\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无店铺/均未开启（[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（仅店铺路径）：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。quick 分支不触发。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SuppressWarnings("unused")
	@GetMapping(value = "/wxapp/distributor/deliverytype", name = "店铺配送方式")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getDeliveryType(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "lng", required = false) String lng,
			@Parameter(hidden = true) @RequestParam(value = "lat", required = false) String lat) {
		if (isDeliveryTypeQuickBranch(distributorIdRaw)) {
			List<Map<String, Object>> quick = new ArrayList<>();
			Map<String, Object> one = new LinkedHashMap<>();
			one.put("delivery_name", "快递配送");
			one.put("delivery_type", "delivery");
			quick.add(one);
			return ResponseEntity.ok(ApiResult.ok(quick));
		}
		long companyId = requirePositiveH5CompanyId(request);
		long distributorIdForResolve;
		if (distributorIdRaw != null && StringUtils.hasText(distributorIdRaw.trim())) {
			try {
				distributorIdForResolve = Long.parseLong(distributorIdRaw.trim());
			} catch (NumberFormatException e) {
				distributorIdForResolve = 0L;
			}
		} else {
			distributorIdForResolve = 0L;
		}
		List<Map<String, Object>> data =
				distributorH5GetDeliveryTypeService.getDeliveryType(companyId, distributorIdForResolve);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "逆地址解析",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，本方法无 @FrontAuth → 匿名链，security=[]，无 403 面）：company_"
					+ "id 解析失败或 ≤0 → 401 Dingo 401001。lat/lng 可选字符串。**公司默认地图配置**（resolveDefaultMapConfi"
					+ "gForThirdParty）：无 → 嵌入 422「地图配置无效，无法完成地理编码」（多语言）；type 非 amap/tencent → 嵌入 422「参数"
					+ "有误」。**tencent 通道 lat/lng 须 BigDecimal 数字**否则嵌入 400「参数有误！经纬度不是数字！」（amap 不校验直接拼接）。"
					+ "出站高德 regeo / 腾讯 geocoder；**HTTP 失败/非法 JSON/status 异常 → 6 键全空串仍成功**；解析结果空 → 嵌入 42"
					+ "2「地理位置信息获取失败」。data 恒 6 键全字符串（nation/province/city/district/street/street_number；"
					+ "amap city 空回落 province、street=township 优先、street_number=street+number 拼接）。副作用：出站"
					+ "第三方地图 API（只读查询）。",
			operationId = "h5app.wxapp.distributor.areainfo",
			parameters = {
				@Parameter(name = "lat", in = ParameterIn.QUERY,
						description = "纬度（tencent 通道须数字；amap 直接拼接）", example = "31.23", schema = @Schema(type = "string")),
				@Parameter(name = "lng", in = ParameterIn.QUERY,
						description = "经度（同上）", example = "121.47", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=地址组件恒 6 键（第三方异常时全空串仍成功）。业务失败：data.status_code=422（地图配置无效，无法完成地理编码 / 参数有误 / 地理位置信息获取失败）或 400（参数有误！经纬度不是数字！，仅 tencent）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionAreaInfoSuccessEnvelopeDoc.class,
													DistributionAreaInfoBizFailEnvelopeDoc.class,
													DistributionAreaInfoCoords400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "解析命中（6 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"nation\":\"中国\",\"province\":\"上海市\",\"cit"
											+ "y\":\"上海市\",\"district\":\"浦东新区\",\"street\":\"陆家嘴街道\",\"street_number\":\"世纪大道100号\"}}"),
									@ExampleObject(
											name = "success-blank",
											summary = "第三方异常（6 键全空串仍成功）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"nation\":\"\",\"province\":\"\",\"city\":"
											+ "\"\",\"district\":\"\",\"street\":\"\",\"street_number\":\"\"}}"),
									@ExampleObject(
											name = "fail-config",
											summary = "无默认地图配置（嵌入 422，多语言）",
											value = "{\"data\":{\"message\":\"地图配置无效，无法完成地理编码\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-coords",
											summary = "tencent 经纬度非数字（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数有误！经纬度不是数字！\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（第三方 HTTP 异常已被捕获归空串）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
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
	@GetMapping(value = "/wxapp/distributor/areainfo", name = "逆地址解析")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAreaInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "lat", required = false) String lat,
			@Parameter(hidden = true) @RequestParam(value = "lng", required = false) String lng) {
		long companyId = requirePositiveH5CompanyId(request);
		Map<String, Object> data = distributorH5GetAreaInfoService.getAreaInfo(companyId, lat, lng);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "大屏首屏广告",
			description =
					"鉴权面 front 公开（方法级 @FrontNoAuth，security=[]）：有效 H5 Bearer JWT 取 company_id（不校验 dis"
					+ "abled，无 403 面）；否则匿名链 appid(query/header authorizer-appid) → 固定租户 → query company"
					+ "_id → Origin；全失败或 company_id≤0 → 401 Dingo 401001（方法级 unauthorized=true）。**distr"
					+ "ibutor_id 必填纯 Long**：缺失/空白 → 嵌入 422 errors.distributor_id=[validation.required]；"
					+ "非 Long → [validation.integer]（**DistributionFrontV1BadRequestFieldErrorsAdvice 展"
					+ "开 errors**，message 恒「参数错误.」，DINGO_422）。查询 release_status=true，sort DESC,created "
					+ "DESC；店铺无已发布广告 → 回落总部（distributor_id=0）。**data 恒单元素数组 [payload]**：有广告 total_count"
					+ " 恒 3（不足复制末行补齐；实际多于 3 时 list 为全部行但仍写 3）+ list 12 键行（11 列 + media{url,type}）+ thum"
					+ "b_img/media 平铺数组；均无 → {total_count:0,list:[]}（无 thumb_img/media 键）。只读。",
			operationId = "h5app.wxapp.distributor.advertisements",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = true,
						description = "店铺 id（纯 Long；缺失/空白 → 422 validation.required；非 Long → 422 validation.integer；0 查总部）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid（匿名租户解析第一优先；等价 header authorizer-appid）", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：企业 id（匿名链第三优先，正整数生效）", example = "11", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=[payload]（有广告 total_count=3 + list/thumb_img/media；均无 {total_count:0,list:[]}）。业务失败：data.status_code=422（参数错误. + errors.distributor_id）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionAdvertisementSuccessEnvelopeDoc.class,
													DistributionAdvertisementParamFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条广告复制补齐至 3",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"total_count\":3,\"list\":[{\"id\":1,\"tit"
											+ "le\":\"开业大促\",\"company_id\":11,\"thumb_img\":\"https://cdn.example.com/ad1_thumb.jpg\","
											+ "\"media_url\":\"https://cdn.example.com/ad1.jpg\",\"release_time\":1767225600,\"release_"
											+ "status\":true,\"created\":1767225600,\"sort\":1,\"distributor_id\":1,\"media_type\":\"im"
											+ "age\",\"media\":{\"url\":\"https://cdn.example.com/ad1.jpg\",\"type\":\"image\"}},{\"id"
											+ "\":1,\"title\":\"开业大促\",\"company_id\":11,\"thumb_img\":\"https://cdn.example.com/ad1_th"
											+ "umb.jpg\",\"media_url\":\"https://cdn.example.com/ad1.jpg\",\"release_time\":1767225600,"
											+ "\"release_status\":true,\"created\":1767225600,\"sort\":1,\"distributor_id\":1,\"media_t"
											+ "ype\":\"image\",\"media\":{\"url\":\"https://cdn.example.com/ad1.jpg\",\"type\":\"image"
											+ "\"}},{\"id\":1,\"title\":\"开业大促\",\"company_id\":11,\"thumb_img\":\"https://cdn.example."
											+ "com/ad1_thumb.jpg\",\"media_url\":\"https://cdn.example.com/ad1.jpg\",\"release_time\":1"
											+ "767225600,\"release_status\":true,\"created\":1767225600,\"sort\":1,\"distributor_id\":1"
											+ ",\"media_type\":\"image\",\"media\":{\"url\":\"https://cdn.example.com/ad1.jpg\",\"type"
											+ "\":\"image\"}}],\"thumb_img\":[\"https://cdn.example.com/ad1_thumb.jpg\",\"https://cdn.e"
											+ "xample.com/ad1_thumb.jpg\",\"https://cdn.example.com/ad1_thumb.jpg\"],\"media\":[{\"url"
											+ "\":\"https://cdn.example.com/ad1.jpg\",\"type\":\"image\"},{\"url\":\"https://cdn.exampl"
											+ "e.com/ad1.jpg\",\"type\":\"image\"},{\"url\":\"https://cdn.example.com/ad1.jpg\",\"type"
											+ "\":\"image\"}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "店铺与总部均无广告",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"total_count\":0,\"list\":[]}]}"),
									@ExampleObject(
											name = "fail-required",
											summary = "distributor_id 缺失（嵌入 422 + errors）",
											value = "{\"data\":{\"message\":\"参数错误.\",\"errors\":{\"distributor_id\":[\"validation.required\""
											+ "]},\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-integer",
											summary = "distributor_id 非 Long（嵌入 422 + errors）",
											value = "{\"data\":{\"message\":\"参数错误.\",\"errors\":{\"distributor_id\":[\"validation.integer\"]"
											+ "},\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（方法级 unauthorized=true）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.PLAIN,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@GetMapping(value = "/wxapp/distributor/advertisements", name = "大屏首屏广告")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getAdvertisements(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw) {
		if (distributorIdRaw == null || !StringUtils.hasText(distributorIdRaw.trim())) {
			throw new BadRequestException(
					"参数错误.", Map.of("distributor_id", List.of("validation.required")));
		}
		String t = distributorIdRaw.trim();
		long distributorId;
		try {
			distributorId = Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException(
					"参数错误.", Map.of("distributor_id", List.of("validation.integer")));
		}
		long companyId = requirePositiveH5CompanyId(request);
		Map<String, Object> payload =
				shopScreenAdvertisementStartAdsService.getAdvertisements(companyId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(List.of(payload)));
	}

	@Operation(
			summary = "大屏首页轮播",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）：company_id 解析失败或 ≤0 → 40"
					+ "1 Dingo 401001。distributor_id 宽松 Long（缺省 0）。查询 company+distributor 单行；无 → **总部 d"
					+ "istributor_id=0 兜底**；均无 → data=[]（区别管理端默认模板）。命中 → 8 键（slide_id/title/sub_title/c"
					+ "ompany_id/style_params/image_list/desc_status Boolean/distributor_id）；style_para"
					+ "ms/image_list JSON 解码（空白/非法 → {}/[]；键值管理端保存透传，样例见 example）。只读无副作用。",
			operationId = "h5app.wxapp.distributor.slider",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松 Long 缺省 0；店铺无配置 → 总部 0 兜底）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 二态（8 键轮播对象 / 均无 []）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionSliderSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "轮播命中（8 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"slide_id\":1,\"title\":\"示例轮播\",\"sub_titl"
											+ "e\":\"副标题\",\"company_id\":11,\"style_params\":{\"shape\":\"circle\"},\"image_list\":[\""
											+ "https://cdn.example.com/1.jpg\"],\"desc_status\":true,\"distributor_id\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "店铺与总部均无配置（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/distributor/slider", name = "大屏首页轮播")
	public ResponseEntity<ApiResult<Object>> getSlider(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw) {
		long companyId = requirePositiveH5CompanyId(request);
		long distributorId = parseH5DistributorIdLoose(distributorIdRaw);
		Object data = distributorH5GetSliderService.getSlider(companyId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "图片验证码",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）：company_id 解析失败或 ≤0 → 40"
					+ "1 Dingo 401001。type 缺省 bind（**白名单仅 bind**；其他值/非法字符 → ResourceException → **类级 PL"
					+ "AIN → 真实 HTTP 422 标准 ApiResult「图片验证码类型错误」**；方法级 DINGO/NONE 的 badRequest 不影响 Reso"
					+ "urce 分派）。data 恒 2 键 camelCase：imageToken（随机熵 MD5 hex 32 位）+ imageData（data:image"
					+ "/png;base64 PNG 150x48，4 位去混淆字符）。**副作用**：Redis distributor-bind:company{id}:{tok"
					+ "en} 写入验证码 TTL 300 秒（供 sms/code 校验，一次性不区分大小写）；日志记录 phrase。",
			operationId = "h5app.wxapp.distributor.image.code",
			parameters = {
				@Parameter(name = "type", in = ParameterIn.QUERY,
						description = "验证码类型（缺省 bind；白名单仅 bind，其他 → 真实 422）", example = "bind", schema = @Schema(type = "string", defaultValue = "bind"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={imageToken,imageData}（PNG data URL）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionImageVcodeSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"imageToken\":\"9e107d9d372bb6826bd81d3542a419d6\",\"imageData\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUg==\"}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（**类级 resource=PLAIN → 标准 ApiResult**）：type 非 bind → {code:422,msg:图片验证码类型错误}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionImageVcodeType422EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-type",
												value = "{\"code\":422,\"msg\":\"图片验证码类型错误\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常/PNG 渲染 UncheckedIOException 走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.NONE,
			unauthorized = true,
			notFound = false)
	@GetMapping(value = "/wxapp/distributor/image/code", name = "图片验证码")
	public ResponseEntity<ApiResult<Map<String, String>>> getImageVcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "type", required = false, defaultValue = "bind") String type) {
		long companyId = requirePositiveH5CompanyId(request);
		Map<String, String> data = distributorH5ShopCaptchaSmsService.generateImageVcode(companyId, type);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "短信验证码",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）：company_id 解析失败或 ≤0 → 40"
					+ "1 Dingo 401001。**distributor_id/token/yzm 业务必填**：缺失逐项追加「validation.required，」→ 嵌"
					+ "入 422（方法级 DINGO_422）。type 白名单仅 bind（缺省 bind）否则 422 手机验证码类型错误。店铺解析（同 getDistribut"
					+ "orInfo）无行/mobile 空或 0 → 422 店铺或店铺联系手机不存在。**图片码校验**：Redis distributor-{type}:comp"
					+ "any{id}:{token} 不区分大小写匹配 yzm，命中即删（一次性），失败 → 422 验证码错误。**限频**：同手机号当日 ≥5 次 → 422 验"
					+ "证码发送过多。**副作用**：发送计数 Redis INCR（TTL 24h）+ 6 位随机码写入 Redis（TTL 300 秒）+ 出站短信（Company"
					+ "SmsSendPort）。成功 data 恒 {message:短信发送成功}。",
			operationId = "h5app.wxapp.distributor.sms.code",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = true,
						description = "店铺 id（必填纯 Long；缺失 → 422 validation.required，；店铺/手机无 → 422）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "yzm", in = ParameterIn.QUERY, required = true,
						description = "图片验证码（必填；不区分大小写；错误/过期 → 422 验证码错误）", example = "A3K9", schema = @Schema(type = "string")),
				@Parameter(name = "token", in = ParameterIn.QUERY, required = true,
						description = "图片验证码 token（必填；image/code 返回的 imageToken）", example = "9e107d9d372bb6826bd81d3542a419d6", schema = @Schema(type = "string")),
				@Parameter(name = "type", in = ParameterIn.QUERY,
						description = "验证码类型（缺省 bind；白名单仅 bind）", example = "bind", schema = @Schema(type = "string", defaultValue = "bind"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={message:短信发送成功}。业务失败：data.status_code=422（validation.required， / 手机验证码类型错误 / 店铺或店铺联系手机不存在 / 验证码错误 / 验证码发送过多）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionSmsCodeSuccessEnvelopeDoc.class,
													DistributionSmsCodeFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"短信发送成功\"}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "三项全缺（逐段追加）",
											value = "{\"data\":{\"message\":\"validation.required，validation.required，validation.required，\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-vcode",
											summary = "图片码错误/过期",
											value = "{\"data\":{\"message\":\"验证码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "当日发送 ≥5 次",
											value = "{\"data\":{\"message\":\"验证码发送过多\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/短信通道异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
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
	@GetMapping(value = "/wxapp/distributor/sms/code", name = "短信验证码")
	public ResponseEntity<ApiResult<Map<String, String>>> getSmsCode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "yzm", required = false) String yzmRaw,
			@Parameter(hidden = true) @RequestParam(value = "token", required = false) String tokenRaw,
			@Parameter(hidden = true) @RequestParam(value = "type", required = false, defaultValue = "bind") String type) {
		long companyId = requirePositiveH5CompanyId(request);
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, String> data =
				distributorH5ShopCaptchaSmsService.getSmsCode(
						companyId, distributorIdRaw, yzmRaw, tokenRaw, type, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "验证短信验证码",
			description =
					"鉴权面 front 公开（方法级 @FrontNoAuth，security=[]，无 403 面）：company_id 解析失败或 ≤0 → 401 Din"
					+ "go 401001。body 双键 distributor_id/vcode（String.valueOf+trim）：双缺 → 422 validation."
					+ "required，×2、单缺 ×1（方法级 DINGO_422）。店铺解析：>0 显式（无 row 走兜底）→ 默认店（is_valid=false 或 sel"
					+ "f=0 需切总店）→ 总店（distributor_id 覆写 0）；无/mobile 空或 0 → 422 店铺或店铺联系手机不存在。**验证码**：Redi"
					+ "s distributor-bind:company{id}:{mobile}（**mobile 为加密原样拼接 key**）与 vcode trim 精确匹配"
					+ "（区分大小写），失败 → 422 验证码错误；命中删 key（一次性）。成功 data=79 键格式化店铺行（**mobile/contact 加密原样未解密*"
					+ "*）。副作用：Redis 验证码删除。",
			operationId = "h5app.wxapp.distributor.sms.code.check",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON body 可选（required=false，非法 JSON/空体被吞 → null → 双缺 422）；固定 2 键",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionCheckSmsVcodeBodyDoc.class),
											examples =
													@ExampleObject(
															name = "check-body",
															value = "{\"distributor_id\":\"1\",\"vcode\":\"123456\"}"))))
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=79 键店铺行（mobile/contact 加密原样；example 节选，完整键集见 DistributionDefaultDetailRow）。业务失败：data.status_code=422（validation.required，×1/×2 / 店铺或店铺联系手机不存在 / 验证码错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCheckSmsVcodeSuccessEnvelopeDoc.class,
													DistributionCheckSmsVcodeFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "验证通过（店铺行节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":1,\"name\":\"示例店铺\",\"mob"
											+ "ile\":\"ENC(abc123)\",\"contact\":\"ENC(def456)\",\"rate\":\"0.05\",\"is_ziti\":true,\"s"
											+ "elfDeliveryRule\":{\"is_open\":false,\"min_amount\":0,\"freight_fee\":0,\"rule\":[{\"sel"
											+ "ected\":false,\"full\":0,\"freight_fee\":0},{\"selected\":false,\"full\":0,\"freight_fee"
											+ "\":0}]}}}"),
									@ExampleObject(
											name = "fail-vcode",
											summary = "验证码不匹配",
											value = "{\"data\":{\"message\":\"验证码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "双键全缺",
											value = "{\"data\":{\"message\":\"validation.required，validation.required，\",\"status_code\":422}"
											+ "}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@PostMapping(value = "/wxapp/distributor/sms/code", name = "验证短信验证码", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> checkSmsVcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = requirePositiveH5CompanyId(request);
		Object did = body == null ? null : body.get("distributor_id");
		String distributorIdRaw = did == null ? null : String.valueOf(did).trim();
		Object vc = body == null ? null : body.get("vcode");
		String vcodeRaw = vc == null ? null : String.valueOf(vc).trim();
		Map<String, Object> data =
				distributorCheckSmsVcodeService.checkSmsVcode(companyId, distributorIdRaw, vcodeRaw);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "指定或默认门店信息",
			description =
					"鉴权面 front 公开（方法级 @FrontNoAuth，security=[]，无 403 面）：company_id 解析失败或 ≤0 → 401 Din"
					+ "go 401001。distributor_id 宽松 Long（缺省 0）。解析：**>0 且行存在（显式路径不校验 is_valid）→ 该行**；否则 r"
					+ "esolveForCompanyShop（指定有效行 → 默认店（需切总店时）→ 总店，**总店 distributor_id 覆写 0**）；均无 → dat"
					+ "a=[]。命中 → 79 键格式化行（mobile/contact 解密明文；rate /100 字符串；is_* 归一 Boolean；selfDeliver"
					+ "yRule Redis 缺省模板）+ 条件 *_lang 8 种。**company_id query 签名接收但方法体未使用**（租户仅取 H5_COMPAN"
					+ "Y_ID）。只读无副作用。",
			operationId = "h5app.wxapp.distributor.getDistributorInfo",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松 Long 缺省 0；>0 显式查找不校验 is_valid；否则默认店/总店）", example = "1", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "签名接收但当前实现未使用（租户仅取鉴权解析）", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 二态（79 键行 / []）。example 为节选代表键（完整键集见 DistributionDefaultDetailRow）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionDistributorInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "指定/默认店命中（节选代表键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":1,\"name\":\"示例店铺\",\"mob"
											+ "ile\":\"13800138000\",\"contact\":\"张三\",\"rate\":\"0.05\",\"is_ziti\":true,\"selfDelive"
											+ "ryRule\":{\"is_open\":false,\"min_amount\":0,\"freight_fee\":0,\"rule\":[{\"selected\":f"
											+ "alse,\"full\":0,\"freight_fee\":0},{\"selected\":false,\"full\":0,\"freight_fee\":0}]}}}"),
									@ExampleObject(
											name = "success-virtual-main",
											summary = "总店兜底（distributor_id 覆写 0，节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_id\":0,\"name\":\"总部店铺\",\"mob"
											+ "ile\":\"13800138000\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无店铺（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SuppressWarnings("unused")
	@FrontNoAuth
	@GetMapping(value = "/wxapp/distributor/getDistributorInfo", name = "指定或默认门店信息")
	public ResponseEntity<ApiResult<Object>> getDistributorInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "company_id", required = false) String companyIdRaw) {
		long companyId = requirePositiveH5CompanyId(request);
		long parsedDistributorId = parseH5DistributorIdLoose(distributorIdRaw);
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				distributorH5GetDistributorInfoService.getDistributorInfo(companyId, parsedDistributorId, requestLangTag);
		if (data.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "店铺关联商家是否可用",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）：company_id 解析失败或 ≤0 → 40"
					+ "1 Dingo 401001。distributor_id 宽松 Long（缺省 0）。判定：0 → status=true；店铺行不存在 → Resource"
					+ "Exception → **方法级 DINGO → 嵌入 422「店铺信息查询失败」**；merchant_id null/0 或商家行不存在 → true；否"
					+ "则 !merchant.disabled（**商家按 id 直查无 company 过滤**）。data 恒 {status:Boolean}。只读无副作用。*"
					+ "*路径拼写 isvaild 原样**。",
			operationId = "h5app.wxapp.distributor.merchant.isvaild",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松 Long 缺省 0；0 → true；>0 店铺无 → 嵌入 422）", example = "1", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status:Boolean}。业务失败：data.status_code=422（店铺信息查询失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionMerchantIsvaildSuccessEnvelopeDoc.class,
													DistributionMerchantIsvaildFail422EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-true",
											summary = "未关联商家或商家可用",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-false",
											summary = "商家已禁用",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-shop",
											summary = "店铺不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺信息查询失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.NONE,
			unauthorized = true,
			notFound = false)
	@GetMapping(value = "/wxapp/distributor/merchant/isvaild", name = "店铺关联商家是否可用")
	public ResponseEntity<ApiResult<Map<String, Boolean>>> getDistributorMerchantIsvaild(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw) {
		long companyId = requirePositiveH5CompanyId(request);
		long distributorId = parseH5DistributorIdLoose(distributorIdRaw);
		boolean status = distributorH5MerchantAvailableService.merchantAvailableForDistributor(companyId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", status)));
	}

	@Operation(
			summary = "附近自提点",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）：company_id 解析失败或 ≤0 → 40"
					+ "1 Dingo 401001。店铺集合：isNostores=1（BigDecimal 判等）→ 购物车自提店铺集合（空 → 空结果）；否则 distribut"
					+ "or_id>0 单店或总店（无 → 空结果）。lng/lat 各自可选 BigDecimal（±180/±90，非法 → 嵌入 422 请授权当前所在位置或传入"
					+ "正确的经纬度）；均非 0 → SQL haversine distance ASC，否则 created DESC 且 **distance 键存在值 null"
					+ "**。自提点 LIMIT 100；**anchor 店铺 address 非空 → 首插店铺地址合成行**（id=-distributor_id 字符串/数值键"
					+ "字符串化/hours/workdays 数组/is_store_address=true/created与updated=当前秒/contract_phone="
					+ "解密 mobile），total+1，geo 时混合按距离排序。行=pl.* 18 列（hours JSON 解码非法→null、workdays CSV 数组"
					+ "）。只读。",
			operationId = "h5app.wxapp.distributor.pickuplocation",
			parameters = {
				@Parameter(name = "lng", in = ParameterIn.QUERY,
						description = "经度（±180；与 lat 均非 0 → 距离排序；非法 → 嵌入 422）", example = "121.47", schema = @Schema(type = "string")),
				@Parameter(name = "lat", in = ParameterIn.QUERY,
						description = "纬度（±90）", example = "31.23", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（>0 单店；缺省总店；nostores 时作购物车店铺范围）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "isNostores", in = ParameterIn.QUERY,
						description = "1 → 购物车自提店铺集合分支", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "cart_type", in = ParameterIn.QUERY,
						description = "购物车类型（nostores 用；缺省 cart）", example = "cart", schema = @Schema(type = "string", defaultValue = "cart")),
				@Parameter(name = "seckill_id", in = ParameterIn.QUERY,
						description = "秒杀 id（nostores 用；缺省空串）", schema = @Schema(type = "string", defaultValue = "")),
				@Parameter(name = "seckill_ticket", in = ParameterIn.QUERY,
						description = "秒杀票据（nostores 用；缺省空串）", schema = @Schema(type = "string", defaultValue = "")),
				@Parameter(name = "iscrossborder", in = ParameterIn.QUERY,
						description = "跨境标记（nostores 用；缺省空串）", schema = @Schema(type = "string", defaultValue = "")),
				@Parameter(name = "bargain_id", in = ParameterIn.QUERY,
						description = "砍价 id（nostores 用；缺省 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（首行可为店铺地址合成行）。业务失败：data.status_code=422（请授权当前所在位置或传入正确的经纬度）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionPickupSuccessEnvelopeDoc.class,
													DistributionPickupCoordsFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-geo",
											summary = "店铺地址行 + 自提点（距离排序）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":[{\"id\":\"-1\","
											+ "\"company_id\":\"11\",\"distributor_id\":\"1\",\"rel_distributor_id\":\"1\",\"name\":\"示"
											+ "例店铺\",\"lng\":\"121.47\",\"lat\":\"31.23\",\"province\":\"上海市\",\"city\":\"上海市\",\"area"
											+ "\":\"浦东新区\",\"address\":\"世纪大道100号\",\"contract_phone\":\"13800138000\",\"hours\":[[\"09"
											+ ":00\",\"18:00\"]],\"workdays\":[\"1\",\"2\",\"3\",\"4\",\"5\"],\"wait_pickup_days\":\"0"
											+ "\",\"latest_pickup_time\":null,\"created\":\"1767225600\",\"updated\":\"1767225600\",\"i"
											+ "s_store_address\":true,\"distance\":0.0},{\"id\":8,\"company_id\":11,\"distributor_id\":"
											+ "2,\"rel_distributor_id\":1,\"name\":\"便利店自提点\",\"lng\":\"121.48\",\"lat\":\"31.24\",\"pr"
											+ "ovince\":\"上海市\",\"city\":\"上海市\",\"area\":\"浦东新区\",\"address\":\"张杨路500号\",\"contract_p"
											+ "hone\":\"021-12345678\",\"hours\":[[\"08:00\",\"22:00\"]],\"workdays\":[\"1\",\"2\",\"3"
											+ "\",\"4\",\"5\",\"6\",\"7\"],\"wait_pickup_days\":\"1\",\"latest_pickup_time\":\"18:00\","
											+ "\"created\":1767225600,\"updated\":1767225600,\"distance\":1.25}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "nostores 空/无总店",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-coords",
											summary = "坐标非法/越界（嵌入 422）",
											value = "{\"data\":{\"message\":\"请授权当前所在位置或传入正确的经纬度\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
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
	@GetMapping(value = "/wxapp/distributor/pickuplocation", name = "附近自提点")
	public ResponseEntity<ApiResult<Map<String, Object>>> getNearPickupLocation(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "lng", required = false) String lng,
			@Parameter(hidden = true) @RequestParam(value = "lat", required = false) String lat,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "isNostores", required = false) String isNostoresRaw,
			@Parameter(hidden = true) @RequestParam(value = "cart_type", required = false, defaultValue = "cart") String cartType,
			@Parameter(hidden = true) @RequestParam(value = "seckill_id", required = false, defaultValue = "") String seckillId,
			@Parameter(hidden = true) @RequestParam(value = "seckill_ticket", required = false, defaultValue = "") String seckillTicket,
			@Parameter(hidden = true) @RequestParam(value = "iscrossborder", required = false, defaultValue = "") String iscrossborder,
			@Parameter(hidden = true) @RequestParam(value = "bargain_id", required = false, defaultValue = "0") String bargainIdRaw) {
		long companyId = requirePositiveH5CompanyId(request);
		long userId = resolveH5UserId(request);
		long distributorId = parseH5DistributorIdLoose(distributorIdRaw);
		Map<String, Object> data =
				distributorH5NearPickupLocationService.getNearPickupLocation(
						companyId,
						userId,
						lng,
						lat,
						distributorId,
						isNostoresRaw,
						cartType,
						seckillId,
						seckillTicket,
						iscrossborder,
						bargainIdRaw);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "附近退货点",
			description =
					"鉴权面 front：类级 @FrontNoAuth 公开但**本方法无方法级 @FrontAuth → 走匿名链**（有效 JWT 取 company_id；否"
					+ "则 appid/固定租户/query company_id/Origin；失败或 ≤0 → 401 Dingo 401001）。类级 FrontNoAuth → security=[]（无 403 面）。lng/lat 各自可选：传入项 BigDecimal 校"
					+ "验（lng ±180 / lat ±90，非法 → 嵌入 400 请授权当前所在位置或传入正确的经纬度，方法级 DINGO_400）；**均传且非 0 → 行含"
					+ " distance（公里 haversine）按距离 ASC**，否则 created DESC 无 distance。distributor_id 正 Lon"
					+ "g → 指定头店（offline_aftersales=1），否则总店（distributor_self=1）；头店无 → 空。地址集合=头店 offline_"
					+ "aftersales_distributor_id（JSON/CSV）关联店（is_valid=true 且 offline_aftersales_other="
					+ "1）+ 头店自身（is_valid=true 且 offline_aftersales_self 开启）；return_type=offline 全量。**di"
					+ "stributor_name 关键词**：关联店名或 address 包含 → 内存过滤且 total_count=过滤后条数。行 22 键（contact/m"
					+ "obile 解密明文）+ 语言覆盖/*_lang。只读。",
			operationId = "h5app.wxapp.distributor.aftersaleslocation",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "头店 id（正 Long 生效；缺失/非法 → 总店；头店须 offline_aftersales=1）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_name", in = ParameterIn.QUERY,
						description = "关键词（关联店名或地址包含匹配；命中时 total_count=过滤后条数）", example = "浦东", schema = @Schema(type = "string")),
				@Parameter(name = "lng", in = ParameterIn.QUERY,
						description = "经度（±180；与 lat 均传且非 0 → distance ASC；非法 → 嵌入 400）", example = "121.47", schema = @Schema(type = "string")),
				@Parameter(name = "lat", in = ParameterIn.QUERY,
						description = "纬度（±90；非法 → 嵌入 400）", example = "31.23", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 22 键 + 条件 distance/*_lang；无匹配 total_count=0）。业务失败：data.status_code=400（请授权当前所在位置或传入正确的经纬度，DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionNearAftersalesSuccessEnvelopeDoc.class,
													DistributionNearAftersalesCoords400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-distance",
											summary = "lng/lat 均传（distance ASC，行含 distance）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"address_id\":"
											+ "8,\"distributor_id\":1,\"company_id\":11,\"province\":\"上海市\",\"city\":\"上海市\",\"area\":"
											+ "\"浦东新区\",\"regions_id\":\"[\\\"310000\\\",\\\"310100\\\",\\\"310115\\\"]\",\"regions\":"
											+ "\"[\\\"上海市\\\",\\\"上海市\\\",\\\"浦东新区\\\"]\",\"address\":\"世纪大道100号\",\"lng\":\"121.47\","
											+ "\"lat\":\"31.23\",\"contact\":\"张三\",\"mobile\":\"13800138000\",\"post_code\":200120,\"i"
											+ "s_default\":1,\"created\":1767225600,\"updated\":1767225600,\"merchant_id\":0,\"name\":"
											+ "\"浦东退货点\",\"hours\":\"09:00-18:00\",\"return_type\":\"offline\",\"supplier_id\":0,\"dist"
											+ "ance\":1.25}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无头店/无关联退货点",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-coords",
											summary = "经纬度越界/非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"请授权当前所在位置或传入正确的经纬度\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.PLAIN,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@GetMapping(
			value = "/wxapp/distributor/aftersaleslocation",
			name = "附近退货点",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getNearAftersalesLocation(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "distributor_name", required = false) String distributorNameRaw,
			@Parameter(hidden = true) @RequestParam(value = "lng", required = false) String lngRaw,
			@Parameter(hidden = true) @RequestParam(value = "lat", required = false) String latRaw) {
		long companyId = requirePositiveH5CompanyId(request);
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data = distributorAftersalesAddressReadService.getNearAftersalesLocation(
				companyId, distributorIdRaw, distributorNameRaw, lngRaw, latRaw, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "检查用户是否在白名单",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，本方法无 @FrontAuth → 匿名链，security=[]，无 403 面）：company_"
					+ "id 解析失败或 ≤0 → 401 Dingo 401001。distributor_id 宽松 Long（缺失/非法 → 0 → 店铺无 → status=f"
					+ "alse）。user_id 取 claims（匿名 0）。判定：店铺行无（仅按 distributor_id 查）→ false；open_divided nu"
					+ "ll/0 → true；否则 members.mobile（加密存储值）匹配 distributor_white_list 命中 → true。**恒成功 da"
					+ "ta={status:Boolean}**，无业务失败分支。只读无副作用。",
			operationId = "h5app.wxapp.distributor.checkUserInWhite",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松 Long；缺失/非法 → 0 → status=false）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 **恒成功**：标准 ApiResult data={status:Boolean}（未开分账 true；开启后须白名单命中）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionCheckUserInWhiteSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-true",
											summary = "未开分账或白名单命中",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-false",
											summary = "店铺不存在或白名单未命中",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/wxapp/distributor/checkUserInWhite",
			name = "检查用户是否在白名单",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> checkUserValidInDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw) {
		long distributorId = parseH5DistributorIdLoose(distributorIdRaw);
		long companyId = requirePositiveH5CompanyId(request);
		long userId = resolveH5UserId(request);
		boolean status =
				distributorWhiteListCheckUserValidService.checkUserValidInDistributor(
						distributorId, userId, companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", status)));
	}

	@Operation(
			summary = "店铺进店规则",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，本方法无 @FrontAuth → 匿名链，security=[]，无 403 面）：company_"
					+ "id 解析失败或 ≤0 → 401 Dingo 401001。无业务入参。读 Redis distribution:config:inRule:{sha1(co"
					+ "mpanyId)}：**保存态 8 键**（distributor_code/shop_assistant/shop_white/shop_assistant_"
					+ "pro 各 block + shop_lbs Boolean + radio_type/default_shop Integer + intro_page St"
					+ "ring）；空/null/解析失败 → **默认态 7 键（无 shop_lbs）并回写 Redis**（副作用；缺省 sort 1/2/3/4、radio_t"
					+ "ype=1、default_shop=0、intro_page 空串）。Redis DataAccessException → ResourceExceptio"
					+ "n「服务暂不可用」→ **类级 PLAIN → 真实 HTTP 422 标准 ApiResult**。schema 复用管理端 DistributionConf"
					+ "igInRuleGetSuccessEnvelope（同 service 同形态）。",
			operationId = "h5app.wxapp.distributor.config.inRule")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=进店规则（保存态 8 键 / 默认态 7 键无 shop_lbs，默认时回写 Redis）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionConfigInRuleGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-saved",
											summary = "保存态（8 键，含 shop_lbs）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_code\":{\"status\":true,\"sort"
											+ "\":1},\"shop_assistant\":{\"status\":false,\"express_time\":0,\"sort\":2},\"shop_white\""
											+ ":{\"status\":false,\"sort\":3},\"shop_assistant_pro\":{\"status\":true,\"sort\":4},\"sho"
											+ "p_lbs\":false,\"radio_type\":1,\"default_shop\":0,\"intro_page\":\"\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "默认态（7 键，无 shop_lbs，回写 Redis）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_code\":{\"status\":true,\"sort"
											+ "\":1},\"shop_assistant\":{\"status\":false,\"express_time\":0,\"sort\":2},\"shop_white\""
											+ ":{\"status\":false,\"sort\":3},\"shop_assistant_pro\":{\"status\":true,\"sort\":4},\"rad"
											+ "io_type\":1,\"default_shop\":0,\"intro_page\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（**类级 resource=PLAIN → 标准 ApiResult**）：Redis 读写异常 → {code:422,msg:服务暂不可用}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionInRuleFrontFail422EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-redis",
												value = "{\"code\":422,\"msg\":\"服务暂不可用\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JSON 序列化 IllegalStateException 走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/distributor/config/inRule", name = "店铺进店规则")
	public ResponseEntity<ApiResult<Map<String, Object>>> getInRule(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		Map<String, Object> data = distributionStoreEntryRuleRedisService.getInRule(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "验证进店规则",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]）：company_id 解析失败或 ≤0 → 401 Dingo "
					+ "401001（在 try 之外）。**响应非标准 ApiResult：{status,msg,data} 三键**。work_userid（body 唯一键，t"
					+ "rim）非空 → 企微导购分支：导购不存在/失效、店铺不存在/失效 → 异常；否则命中。缺省 → 会员绑定分支：user_id≤0 → Unauthorized"
					+ "Exception(请先登录)；无专属导购 → {status:false,msg:用户没有专属导购,data:[]}；绑定导购后按 store_bn 店铺编码"
					+ "或导购 distributor_id 兜底解析店铺。**Port 任何异常被 controller catch(Exception) → HTTP 200 {s"
					+ "tatus:false,msg:异常原文,data:[]}**（无 422/401 业务面，请先登录也走此形态）。命中 → {status:true,msg:成"
					+ "功,data:{distributor_id,distributor_ids,salesperson_id}}。副作用：会员分支出站营销中心签名查询（batch"
					+ "GetBindSalesperson）。",
			operationId = "h5app.wxapp.distributor.config.inRule.check",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON body 可选（required=false，非法 JSON/空体被吞 → null → 会员分支）；唯一键 work_userid",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionCheckInRuleBodyDoc.class),
											examples =
													@ExampleObject(
															name = "check-body",
															summary = "企微导购分支",
															value = "{\"work_userid\":\"zhangsan\"}"))))
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200（**非标准 ApiResult，恒 {status,msg,data} 三键**）。命中 {status:true,msg:成功,data:3 键}；无专属导购或 Port 任何异常（请先登录/导购员不存在/导购员失效/店铺不存在/店铺失效等）→ {status:false,msg:原因,data:[]}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCheckInRuleOkEnvelopeDoc.class,
													DistributionCheckInRuleNegEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中导购与店铺",
											value = "{\"status\":true,\"msg\":\"成功\",\"data\":{\"distributor_id\":1,\"distributor_ids\":[1,2]"
											+ ",\"salesperson_id\":10}}"),
									@ExampleObject(
											name = "no-salesperson",
											summary = "会员无专属导购",
											value = "{\"status\":false,\"msg\":\"用户没有专属导购\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-login",
											summary = "未登录（异常原文透传）",
											value = "{\"status\":false,\"msg\":\"请先登录\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-invalid",
											summary = "导购失效（异常原文透传）",
											value = "{\"status\":false,\"msg\":\"导购员失效\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（requirePositiveH5CompanyId 在 try 之外）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；仅 try 之外路径（本方法业务异常均被 catch 归 200 neg）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/distributor/config/inRule/check", name = "验证进店规则", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> checkInRule(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = requirePositiveH5CompanyId(request);
		long userId = resolveH5UserId(request);
		String workUserid = resolveWorkUseridFromBody(body);
		try {
			return ResponseEntity.ok(distributionCheckInRulePort.checkInRule(companyId, userId, workUserid));
		} catch (Exception e) {
			Map<String, Object> err = new LinkedHashMap<>();
			err.put("status", false);
			err.put("msg", e.getMessage() != null ? e.getMessage() : "");
			err.put("data", Collections.emptyList());
			return ResponseEntity.ok(err);
		}
	}

	@Operation(
			summary = "根据地址获取地区",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）。**address 业务必填且先于租户校验**："
					+ "null/空串/字面 0 → BadRequestException → **类级 badRequest=NONE → 真实 HTTP 400 标准 ApiRe"
					+ "sult「详细地址必填」**；租户解析失败 → 401 Dingo 401001。地图配置（默认 amap/tencent 有 key 优先，否则任意有 key"
					+ " 行）：无/type 无效 → ResourceException → **类级 PLAIN → 真实 HTTP 422「地图配置无效，无法完成地理编码」**（"
					+ "多语言）。data=**第三方原始透传**：腾讯整段 {status,message,result{location{lat,lng}}}；高德 geocode"
					+ "s 数组（location=lng,lat 字符串）；地址 trim 空白/第三方异常 → []。schema 复用管理端 DistributionAreaBy"
					+ "AddressSuccessEnvelope（同 Port 同形态）。副作用：出站高德/腾讯地理编码 HTTP。",
			operationId = "h5app.wxapp.distributor.getAreaByAddress",
			parameters = {
				@Parameter(name = "address", in = ParameterIn.QUERY, required = true,
						description = "详细地址（业务必填；null/空串/0 → 真实 400 详细地址必填；trim 空白 → data=[]）", example = "上海市浦东新区世纪大道100号", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=第三方地理编码原始结果（腾讯对象 / 高德 geocodes 数组 / []）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionAreaByAddressSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-tencent",
											summary = "腾讯地图（data 整段对象）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":0,\"message\":\"query ok\",\"result\":{\"location\":{\"lat\":31.23,\"lng\":121.47}}}}"),
									@ExampleObject(
											name = "success-amap",
											summary = "高德地图（data geocodes 数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"formatted_address\":\"上海市浦东新区\",\"country\":\"中国\",\"province\":\"上海市\",\"city\":\"上海市\",\"district\":\"浦东新区\",\"adcode\":\"310115\",\"location\":\"121.47,31.23\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "地址空白/第三方异常（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（**类级 badRequest=NONE → 标准 ApiResult**）：address null/空串/0 → {code:400,msg:详细地址必填}（先于租户校验）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionAreaByAddressFail400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-address",
												value = "{\"code\":400,\"msg\":\"详细地址必填\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（**类级 resource=PLAIN → 标准 ApiResult**）：地图配置无效 → {code:422,msg:地图配置无效，无法完成地理编码}（多语言）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionAreaByAddressFail422EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-mapconfig",
												value = "{\"code\":422,\"msg\":\"地图配置无效，无法完成地理编码\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；第三方 HTTP 异常再抛走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/distributor/getAreaByAddress", name = "根据地址获取地区")
	public ResponseEntity<ApiResult<Object>> getAreaByAddress(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "address", required = false) String address) {
		if (address == null || address.isEmpty() || "0".equals(address)) {
			throw new BadRequestException("详细地址必填");
		}
		long companyId = requirePositiveH5CompanyId(request);
		Object data = distributorH5GetAreaByAddressService.getAreaByAddress(companyId, address);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "根据经纬度逆解析地区",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth → 匿名链，security=[]，无 403 面）。**lat/lng 均业务必填且先于租户校验**"
					+ "：任一 null/空串/字面 0 → BadRequestException → **类级 NONE → 真实 HTTP 400 标准 ApiResult「详细"
					+ "地址必填」**（文案与地址端点相同）；租户解析失败 → 401 Dingo 401001。**service catch(Exception) 全吞**：非 B"
					+ "igDecimal 数字/地图配置无效/第三方异常 → **恒成功 data=[]**（无 422 面）。命中 → data：高德 {address forma"
					+ "tted_address, address_component 6 键}；腾讯 **result 整段动态对象**（location/address_compo"
					+ "nent 等键由腾讯 API 决定，样例见 example）。副作用：出站高德 regeo/腾讯 reverse geocoder。",
			operationId = "h5app.wxapp.distributor.getAreaByJwd",
			parameters = {
				@Parameter(name = "lat", in = ParameterIn.QUERY, required = true,
						description = "纬度（业务必填；null/空串/0 → 真实 400；非 BigDecimal 数字 → data=[]）", example = "31.23", schema = @Schema(type = "string")),
				@Parameter(name = "lng", in = ParameterIn.QUERY, required = true,
						description = "经度（同上）", example = "121.47", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 三态（高德 2 键对象 / 腾讯 result 动态对象 / []——非数字/配置无效/第三方异常均归 []）。无嵌入业务失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionAreaByJwdSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-amap",
											summary = "高德（address + address_component 6 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"address\":\"上海市浦东新区陆家嘴街道世纪大道100号\",\"addre"
											+ "ss_component\":{\"nation\":\"中国\",\"province\":\"上海市\",\"city\":\"上海市\",\"district\":\"浦"
											+ "东新区\",\"street\":\"陆家嘴街道\",\"street_number\":\"世纪大道100号\"}}}"),
									@ExampleObject(
											name = "success-tencent",
											summary = "腾讯（result 动态透传，键为 API 真实样例）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"location\":{\"lat\":31.23,\"lng\":121.47},"
											+ "\"address\":\"上海市浦东新区世纪大道100号\",\"address_component\":{\"nation\":\"中国\",\"province\":\""
											+ "上海市\",\"city\":\"上海市\",\"district\":\"浦东新区\",\"street\":\"世纪大道\",\"street_number\":\"100"
											+ "号\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "非数字/配置无效/第三方异常（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（**类级 badRequest=NONE → 标准 ApiResult**）：lat/lng 任一 null/空串/0 → {code:400,msg:详细地址必填}（先于租户校验）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionAreaByAddressFail400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-coords",
												value = "{\"code\":400,\"msg\":\"详细地址必填\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户解析全失败或 H5_COMPANY_ID≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；service 已全吞业务异常，仅框架级异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/distributor/getAreaByJwd", name = "根据经纬度逆解析地区")
	public ResponseEntity<ApiResult<Object>> getAreaByJwd(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "lat", required = false) String lat,
			@Parameter(hidden = true) @RequestParam(value = "lng", required = false) String lng) {
		if (lat == null || lat.isEmpty() || "0".equals(lat) || lng == null || lng.isEmpty() || "0".equals(lng)) {
			throw new BadRequestException("详细地址必填");
		}
		long companyId = requirePositiveH5CompanyId(request);
		Object data = distributorH5GetAreaByJwdService.getAreaByJwd(companyId, lat, lng);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
