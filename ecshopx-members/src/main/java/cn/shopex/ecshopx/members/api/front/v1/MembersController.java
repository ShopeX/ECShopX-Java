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

import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.ValuePresence;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.service.setting.WhitelistSettingRedisService;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.members.service.address.MemberAddressAreaService;
import cn.shopex.ecshopx.members.service.address.MemberAddressCreateService;
import cn.shopex.ecshopx.members.service.address.MemberAddressDeleteService;
import cn.shopex.ecshopx.members.service.address.MemberAddressGetService;
import cn.shopex.ecshopx.members.service.address.MemberAddressListService;
import cn.shopex.ecshopx.members.service.address.MemberAddressUpdateService;
import cn.shopex.ecshopx.members.service.invoice.MemberInvoiceCreateService;
import cn.shopex.ecshopx.members.service.invoice.MemberInvoiceDeleteService;
import cn.shopex.ecshopx.members.service.invoice.MemberInvoiceGetService;
import cn.shopex.ecshopx.members.service.invoice.MemberInvoiceListService;
import cn.shopex.ecshopx.members.service.invoice.MemberInvoiceUpdateService;
import cn.shopex.ecshopx.members.service.h5.H5LoginOrchestrator;
import cn.shopex.ecshopx.members.service.h5.H5LoginRequestAssembler;
import cn.shopex.ecshopx.members.service.h5.H5MemberTokenRefreshService;
import cn.shopex.ecshopx.members.service.h5.MemberNoAuthDecryptPhoneService;
import cn.shopex.ecshopx.members.service.h5.bind.WxappBindSalespersonService;
import cn.shopex.ecshopx.members.service.h5.bind.WxappMemberBindFacade;
import cn.shopex.ecshopx.members.service.h5.bind.WxappSalespersonUniqueVisitoService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberEditInfoService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberGetMemberInfoService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberRegAgreementService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberRegSettingService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberSmsCodeSendService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberMobileChangeService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberNotUseValidationUpdateService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberDeleteMemberService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberUpdateMemberService;
import cn.shopex.ecshopx.members.service.h5.register.WxappMemberCreatMemberFacade;
import cn.shopex.ecshopx.members.service.admin.AdminMemberRegisterSettingService;
import cn.shopex.ecshopx.members.domain.Members;
import cn.shopex.ecshopx.members.mapper.MembersMapper;
import cn.shopex.ecshopx.members.service.wxapp.MemberBarcodeGenerateService;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBarcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBarcode411EnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBarcodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontLoginBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontLoginSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontLoginBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberDeleteBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberCreateBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressCreateBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontRegAgreementSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBindBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBindSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBindBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBindSalespersonBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBindSalespersonSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBindSalespersonBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBrowseHistoryListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBrowseHistoryItemRowDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBrowseHistorySaveBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBrowseHistorySaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBrowseHistorySaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontArticleFavDeleteBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontArticleFavDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontArticleFavDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontArticleFavListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontArticleFavRowDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontArticleFavAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontArticleFavAddParam400EnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontArticleFavInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontArticleFavInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontArticleFavInfoRowDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontArticleFavNumSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDistributionFavDeleteBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDistributionFavDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDistributionFavDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDistributionFavListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDistributionFavRowDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDistributionFavAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDistributionFavAddBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDistributionFavCheckSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDistributionFavNumSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontItemsFavDeleteBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontItemsFavDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontItemsFavDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontItemsFavListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontItemsFavTrailingSlash405EnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontItemsFavAddBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontItemsFavAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontItemsFavAddBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontItemsFavNumSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDecryptPhoneSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontDecryptPhoneBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontImageVcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontImageVcodeParam400EnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontInvoiceCreateBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontInvoiceCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontInvoiceCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontInvoiceDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontInvoiceDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontInvoiceGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontInvoiceGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontInvoiceUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontInvoiceUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontInvoiceUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontInvoiceListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontIsNewBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontIsNewSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontIsSubscribeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMobileUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMobileUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontResetPasswordBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontResetPasswordSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontResetPasswordBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontResetPasswordDataDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontSalespersonUvBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontSalespersonUvSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontSalespersonUvBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontRegSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontSmsCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontSmsCodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontStatisticalSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontItemsSubscribeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontItemsSubscribeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberEditInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberinfoUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberinfoUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontMemberinfoUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontTokenRefreshSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontTokenRefresh401NoCodeEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontWhitelistStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontAddressAreaSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.members.service.wxapp.WxappGoodsArrivalNoticeSubscribeService;
import cn.shopex.ecshopx.members.service.wxapp.WxappPresaleStartNoticeSubscribeService;
import cn.shopex.ecshopx.members.service.wxapp.WxappMemberStatisticalService;
import cn.shopex.ecshopx.members.service.h5.dto.H5LoginAttemptResult;
import cn.shopex.ecshopx.members.service.h5.dto.H5LoginResponseData;
import cn.shopex.ecshopx.members.service.articlefav.MemberArticleFavAddService;
import cn.shopex.ecshopx.members.service.articlefav.MemberArticleFavGetInfoService;
import cn.shopex.ecshopx.members.service.articlefav.MemberArticleFavGetNumService;
import cn.shopex.ecshopx.members.service.articlefav.MemberArticleFavListService;
import cn.shopex.ecshopx.members.service.articlefav.MemberArticleFavRemoveService;
import cn.shopex.ecshopx.members.service.distributionfav.MemberDistributionFavAddService;
import cn.shopex.ecshopx.members.service.distributionfav.MemberDistributionFavCheckService;
import cn.shopex.ecshopx.members.service.distributionfav.MemberDistributionFavGetNumService;
import cn.shopex.ecshopx.members.service.distributionfav.MemberDistributionFavListService;
import cn.shopex.ecshopx.members.service.distributionfav.MemberDistributionFavRemoveService;
import cn.shopex.ecshopx.members.service.itemsfav.MemberItemsFavAddService;
import cn.shopex.ecshopx.members.service.itemsfav.MemberItemsFavGetNumService;
import cn.shopex.ecshopx.members.service.itemsfav.MemberItemsFavListService;
import cn.shopex.ecshopx.members.service.itemsfav.MemberItemsFavRemoveService;
import cn.shopex.ecshopx.members.service.browse.MemberBrowseHistoryListService;
import cn.shopex.ecshopx.members.service.browse.MemberBrowseHistorySaveService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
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

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-会员", description = "会员资料/会员码/统计/地址等（members front）")
@RestController("membersFrontV1Members")
@RequiredArgsConstructor
@RequestMapping("/api/v1/h5app")
public class MembersController {

	private static final Pattern ZH_NAME = Pattern.compile("^[a-z0-9A-Z\\u4e00-\\u9fa5]+$");
	private static final Pattern MOBILE_CN = Pattern.compile("^1[3456789][0-9]{9}$");
	private static final Pattern POSITIVE_ITEM_ID = Pattern.compile("^[1-9]\\d*$");
	private static final Pattern LEADING_ZH_MARKET_CHARS =
			Pattern.compile("^市+", Pattern.UNICODE_CHARACTER_CLASS);
	private static final Pattern TRAILING_ZH_MARKET_CHARS =
			Pattern.compile("市+$", Pattern.UNICODE_CHARACTER_CLASS);
	private static final Pattern DELETE_ITEMS_FAV_ITEM_IDS_INDEXED =
			Pattern.compile("^item_ids\\[(\\d+)\\]$");

	private static final Set<String> MEMBER_IMAGE_VCODE_TYPES =
			Set.of("sign", "forgot_password", "login", "update", "merchant_login");

	private final H5LoginRequestAssembler h5LoginRequestAssembler;

	private final H5LoginOrchestrator h5LoginOrchestrator;

	private final H5MemberTokenRefreshService h5MemberTokenRefreshService;

	private final MemberAccountService memberAccountService;

	private final MemberAddressCreateService memberAddressCreateService;

	private final MemberAddressUpdateService memberAddressUpdateService;

	private final MemberAddressGetService memberAddressGetService;

	private final MemberAddressDeleteService memberAddressDeleteService;

	private final MemberAddressListService memberAddressListService;

	private final MemberInvoiceCreateService memberInvoiceCreateService;

	private final MemberInvoiceUpdateService memberInvoiceUpdateService;

	private final MemberInvoiceGetService memberInvoiceGetService;

	private final MemberInvoiceListService memberInvoiceListService;

	private final MemberInvoiceDeleteService memberInvoiceDeleteService;

	private final MemberBrowseHistorySaveService memberBrowseHistorySaveService;

	private final MemberBrowseHistoryListService memberBrowseHistoryListService;

	private final WhitelistSettingRedisService whitelistSettingRedisService;

	private final WxappMemberBindFacade wxappMemberBindFacade;

	private final WxappBindSalespersonService wxappBindSalespersonService;

	private final WxappSalespersonUniqueVisitoService wxappSalespersonUniqueVisitoService;

	private final WxappGoodsArrivalNoticeSubscribeService wxappGoodsArrivalNoticeSubscribeService;

	private final WxappPresaleStartNoticeSubscribeService wxappPresaleStartNoticeSubscribeService;

	private final MemberBarcodeGenerateService memberBarcodeGenerateService;

	private final MembersMapper membersMapper;

	private final WxappMemberCreatMemberFacade wxappMemberCreatMemberFacade;

	private final WxappMemberUpdateMemberService wxappMemberUpdateMemberService;

	private final WxappMemberDeleteMemberService wxappMemberDeleteMemberService;

	private final WxappMemberNotUseValidationUpdateService wxappMemberNotUseValidationUpdateService;

	private final WxappMemberMobileChangeService wxappMemberMobileChangeService;

	private final WxappMemberGetMemberInfoService wxappMemberGetMemberInfoService;

	private final WxappMemberEditInfoService wxappMemberEditInfoService;

	private final WxappMemberRegAgreementService wxappMemberRegAgreementService;

	private final WxappMemberRegSettingService wxappMemberRegSettingService;

	private final WxappMemberStatisticalService wxappMemberStatisticalService;

	private final MemberArticleFavAddService memberArticleFavAddService;

	private final MemberArticleFavListService memberArticleFavListService;

	private final MemberArticleFavGetInfoService memberArticleFavGetInfoService;

	private final MemberArticleFavGetNumService memberArticleFavGetNumService;

	private final MemberArticleFavRemoveService memberArticleFavRemoveService;

	private final MemberDistributionFavAddService memberDistributionFavAddService;

	private final MemberDistributionFavListService memberDistributionFavListService;

	private final MemberDistributionFavCheckService memberDistributionFavCheckService;

	private final MemberDistributionFavGetNumService memberDistributionFavGetNumService;

	private final MemberDistributionFavRemoveService memberDistributionFavRemoveService;

	private final MemberItemsFavAddService memberItemsFavAddService;

	private final MemberItemsFavListService memberItemsFavListService;

	private final MemberItemsFavGetNumService memberItemsFavGetNumService;

	private final MemberItemsFavRemoveService memberItemsFavRemoveService;

	private final MemberAddressAreaService memberAddressAreaService;

	private final MemberNoAuthDecryptPhoneService memberNoAuthDecryptPhoneService;

	private final AdminMemberRegisterSettingService adminMemberRegisterSettingService;

	private final WxappMemberSmsCodeSendService wxappMemberSmsCodeSendService;

	private final LangueProperties langueProperties;

	@Operation(
			summary = "会员详情",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 属性→claims 回退全缺 → 真实 401；**user_id 可选**（匿名 → 无 memberInfo/列表/计数键，仅公共键）。@DataPass 脱敏出口。"
							+ "query activity_id（缺省 0）/code（邀请码）：命中时员工购亲属判定（is_relative）。"
							+ "登录命中：memberInfo=基础 44 键（mapMembersTable+toMembersInfoApiMap 去 region_mobile）+9 富化键"
							+ "（requestFields/datapassRequestFields/is_employee/is_relative/gradeInfo 14 键/nextGradeInfo 17 键或 []/totalConsumption 分/nickname/open_id）；"
							+ "**数云 enhance 覆写 username/birthday/sex（第三方，失败不影响）**；mobile 与 requestFields.birthday/address/sex 脱敏；"
							+ "avatar/nickname/username 回退链（claims → wechat_users）；salesPersonList 导购 32 键行前 100；deliveryStaffList 4 键行；"
							+ "userDiscountCount/deposit（分 Int 截断）/coupon 计数。"
							+ "公共恒在键：point_open_status/point（关闭或匿名=0）/frozen_point 仅 CRM 覆写/cardInfo 9 键或 {}/vipgrade（四形态或 {is_vip:false}）/"
							+ "is_open_popularize/is_promoter/is_staff/staff_discount 仅员工/weburl 配置存在时/is_recharge_status。只读+第三方 enhance。",
			operationId = "h5app.wxapp.members.member.get",
			parameters = {
				@Parameter(name = "activity_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "员工购活动 ID（缺省 0=不判定；有效值 → is_relative 活动亲属判定）", example = "0",
						schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "code", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "邀请码（activity_id 无效时读取；命中 → is_relative 邀请亲属判定）",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=聚合（键集随登录态/命中分支；example 登录命中节选）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontMemberInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-member",
											summary = "登录命中（各层节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"memberInfo\":{\"user_id\":101,\"company_id\":38,\"grade_id\":1,\"mobile\":\"138****0000\","
															+ "\"username\":\"wx_nick\",\"name\":\"张三\",\"avatar\":\"https://cdn.example.com/a.png\","
															+ "\"nickname\":\"wx_nick\",\"open_id\":\"oABC\",\"requestFields\":{\"sex\":\"-\"},"
															+ "\"datapassRequestFields\":{\"mobile\":[]},\"is_employee\":false,\"is_relative\":false,"
															+ "\"gradeInfo\":{\"grade_id\":1,\"grade_name\":\"普通会员\",\"default_grade\":true},"
															+ "\"nextGradeInfo\":[],\"totalConsumption\":10000},"
															+ "\"salesPersonList\":[],\"deliveryStaffList\":{\"total_count\":0,\"list\":[]},"
															+ "\"userDiscountCount\":3,\"deposit\":0,\"coupon\":2,"
															+ "\"point_open_status\":true,\"point\":100,"
															+ "\"cardInfo\":{\"company_id\":38,\"brand_name\":\"某商城\",\"title\":\"会员卡\",\"color\":\"Color010\",\"code_type\":\"1\"},"
															+ "\"vipgrade\":{\"is_vip\":false},\"is_open_popularize\":false,\"is_promoter\":false,"
															+ "\"is_staff\":false,\"is_recharge_status\":true}}"),
									@ExampleObject(
											name = "success-anonymous",
											summary = "匿名（无 memberInfo/列表/计数键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"point_open_status\":true,\"point\":0,"
															+ "\"cardInfo\":{},\"vipgrade\":{\"is_vip\":false},\"is_open_popularize\":false,"
															+ "\"is_promoter\":false,\"is_staff\":false,\"is_recharge_status\":true}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（数云 enhance 失败已内部吞掉）。",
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
	@GetMapping(
			value = "/wxapp/member",
			name = "会员详情",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getMemberInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", defaultValue = "0") String activityId,
			@Parameter(hidden = true) @RequestParam(value = "code", required = false) String code) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long authUserId = parseOptionalAuthUserId(claims);
		Map<String, Object> data =
				wxappMemberGetMemberInfoService.getMemberInfo(
						companyId, authUserId, claims, activityId, code, request);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "会员编辑信息",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**无业务入参**；语言 country_code/Accept-Language 决定配置 label 多语言。"
							+ "**data 恒 2 键 {info,registerSetting}**：info=members_info 19 键基础行（username 解密；未命中 → []；"
							+ "配置开启且值非空的键 JSON 解码；habbit 归一选中项名数组；other_params 空形态 \"[]\"）；"
							+ "registerSetting=espier 字段配置归一动态键 Map（entry 4 键+checkbox/select 条件 items；**配置空兜底 username 必填项**）。"
							+ "副作用：配置缓存重建/行数不符自动初始化（同会员配置端点）；info 本身只读。"
							+ "失败：company_id 超 Integer → 嵌入 400 参数 company_id 错误；配置解析失败 → 嵌入 422 配置字段数据解析失败。",
			operationId = "h5app.wxapp.members.editinfo",
			parameters = {
				@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
						description = "语言标签（优先于 Accept-Language；决定配置 label 多语言）",
						schema = @Schema(type = "string"), example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={info,registerSetting}（info 19 键或 []；registerSetting 动态键 Map 真实样例；完整键集见嵌套 schema）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontMemberEditInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（info 节选 + username 兜底配置）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"info\":{\"user_id\":99,\"company_id\":1,\"username\":\"小明\",\"name\":null,\"avatar\":null,"
															+ "\"sex\":0,\"birthday\":null,\"address\":null,\"email\":null,\"industry\":null,\"income\":null,\"edu_background\":null,\"habbit\":null,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"have_consume\":false,\"other_params\":\"[]\",\"dm_member_id\":null,\"dm_card_no\":null},"
															+ "\"registerSetting\":{\"username\":{\"name\":\"姓名\",\"element_type\":\"input\",\"is_open\":true,\"is_required\":true}}}}"),
									@ExampleObject(
											name = "success-no-info",
											summary = "members_info 未命中（info=[]）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"info\":[],"
															+ "\"registerSetting\":{\"username\":{\"name\":\"姓名\",\"element_type\":\"input\",\"is_open\":true,\"is_required\":true}}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/memberinfo",
			name = "会员编辑信息",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getMemberEditInfo(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		String lang = RequestLangTag.current(langueProperties);
		return ApiResult.ok(wxappMemberEditInfoService.getMemberEditInfo(companyId, userId, lang));
	}

	@Operation(
			summary = "更新会员",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 全缺/claims.user_id 缺陷 → 真实 401 固定文案。"
							+ "@FlexibleBody Map **仅 body**（不合并 query 业务键）；query 独立读 country/province/city/language（wechat 资料补丁）与 isGetWxInfo 兜底。"
							+ "**脱敏回传剔除**：birthday 含 ****-*-*、address 含 ******、sex 含 * 或 - → 移除；company_id/mobile 强制移除；剔除后空 → 422 请填写数据!。"
							+ "字段配置 lazy 校验（仅开启+可编辑；文案公司可配 alert_*_message，缺省 请填写该字段/格式不正确）；"
							+ "自定义字段收进 other_params.custom_data（**动态键=公司字段配置**）+isGetWxInfo。"
							+ "成功 data=更新后完整会员行 47 键（**未脱敏、含 region_mobile、无 GET 详情端富化键**；schema 为 53 键超集）。"
							+ "副作用（@Transactional）：**开放平台 member.modify 先远端后本地** → UPDATE members_info → 回读缺失 422 未查询到更新数据 → "
							+ "**afterCommit 异步 dispatch**（CRM/数云监听器）→ wechat_users 资料补丁（claims unionid+open_id 时 avatar/username + query 四键）→ "
							+ "OEM 数云 profile 修改 → 大润发 CRM 积分开启时第三方资料同步。",
			operationId = "h5app.wxapp.members.member.update",
			parameters = {
				@Parameter(name = "country", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "国家（wechat_users 资料补丁；claims unionid+open_id 时生效）", schema = @Schema(type = "string")),
				@Parameter(name = "province", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "省份（同上）", schema = @Schema(type = "string")),
				@Parameter(name = "city", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "城市（同上）", schema = @Schema(type = "string")),
				@Parameter(name = "language", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "语言（同上）", schema = @Schema(type = "string")),
				@Parameter(name = "isGetWxInfo", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "已获取微信信息标记兜底（body 同名键优先；宽松真值）", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新入参（@FlexibleBody 仅 body；14 键至少一项有效；脱敏回传自动剔除）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontMemberUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"username\":\"张三\",\"sex\":1,\"birthday\":\"1990-01-01\",\"address\":\"上海市\",\"email\":\"a@example.com\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=47 键完整行（example 节选）；失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontMemberUpdateSuccessEnvelopeDoc.class,
													MembersFrontMemberUpdateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（节选；未脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":101,\"company_id\":38,\"grade_id\":1,"
															+ "\"mobile\":\"13800000000\",\"region_mobile\":\"86-13800000000\",\"username\":\"张三\","
															+ "\"sex\":1,\"birthday\":\"1990-01-01\",\"address\":\"上海市\",\"email\":\"a@example.com\","
															+ "\"requestFields\":{},\"datapassRequestFields\":{\"mobile\":[]},"
															+ "\"created\":1780848000,\"updated\":1780848001}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "剔除后空 body（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写数据!\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-field",
											summary = "字段校验（嵌入 422，缺省文案）",
											value = "{\"data\":{\"message\":\"格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-readback",
											summary = "回读缺失（嵌入 422）",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方网络异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(value = "/wxapp/member", name = "更新会员", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateMember(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		String acceptLanguage = RequestLangTag.current(langueProperties);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		Map<String, Object> mergedBody = body == null ? new LinkedHashMap<>() : new LinkedHashMap<>(body);
		String country = nullToEmptyQuery(request.getParameter("country"));
		String province = nullToEmptyQuery(request.getParameter("province"));
		String city = nullToEmptyQuery(request.getParameter("city"));
		String language = nullToEmptyQuery(request.getParameter("language"));
		boolean isGetWxInfo = resolveIsGetWxInfoFlag(mergedBody, request);
		Map<String, Object> result =
				wxappMemberUpdateMemberService.updateMember(
						companyId,
						userId,
						claims,
						mergedBody,
						country,
						province,
						city,
						language,
						isGetWxInfo,
						acceptLanguage);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "更新会员免校验",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin；"
							+ "**仅透传 username/avatar 两键（containsKey 才更新，无必填、无字段配置校验）**。"
							+ "members_info 行缺失 → 嵌入 422 用户不存在；更新 0 行 → 422 未查询到更新数据。"
							+ "**副作用注意：未传 other_params 时该字段被重置为 \"[]\"**；claims.unionid+open_id 齐备时同步 wechat_users（nickname/headimgurl）。"
							+ "**成功 data=更新后会员行 47 键（getMemberInfo 重读；other_params 空形态归一 []，本路由特有）**。",
			operationId = "h5app.wxapp.members.memberinfo.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新入参（@FlexibleBody required=false；仅 username/avatar 生效，containsKey 语义）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontMemberinfoUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															summary = "微信资料同步（用户名+头像）",
															value = "{\"username\":\"小明\",\"avatar\":\"https://cdn.example.com/a.png\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data=会员行 47 键（example 节选，完整键集见 MembersFrontResetPasswordData）；"
								+ "失败 → {data:{message:用户不存在|未查询到更新数据,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontMemberinfoUpdateSuccessEnvelopeDoc.class,
													MembersFrontMemberinfoUpdateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（行节选真实键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":99,\"company_id\":1,\"grade_id\":1,\"mobile\":\"13800138000\",\"region_mobile\":\"13800138000\","
															+ "\"username\":\"小明\",\"avatar\":\"https://cdn.example.com/a.png\",\"sex\":0,\"other_params\":[],\"requestFields\":[],\"datapassRequestFields\":[],"
															+ "\"created\":1700000000,\"updated\":1700000001,\"disabled\":false}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "行缺失（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"用户不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@PutMapping(value = "/wxapp/memberinfo", name = "更新会员免校验", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateMemberNotUseValidationConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		LinkedHashMap<String, Object> requestData = new LinkedHashMap<>();
		if (merged.containsKey("username")) {
			requestData.put("username", merged.get("username"));
		}
		if (merged.containsKey("avatar")) {
			requestData.put("avatar", merged.get("avatar"));
		}
		Map<String, Object> result =
				wxappMemberNotUseValidationUpdateService.updateMemberNotUseValidationConfig(
						companyId, userId, claims, requestData);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "更新手机",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**入参全部 query（PUT 无 body 通道）**：new_mobile 须 ^1[3456789][0-9]{9}$；smsCode 与 Redis member-update:company{id}:{new_mobile} 精确匹配"
							+ "（update 场景发送端，一次性）；old_mobile/old_region_mobile/old_country_code 仅写操作日志 oldData（不参与校验）；"
							+ "new_region_mobile/new_country_code 原样写库（null → 空串）。"
							+ "**校验顺序**：30 天冷却（Redis updateMemberMobileCD）→ 新号格式 → 短信码 → 会员存在 → 新号加密查重（**含本人同号也拒绝**）。"
							+ "**成功 data=更新后会员行 29 键（mapMembersTable，mobile 覆写明文新号）**。"
							+ "副作用：members 手机三字段+updated 更新；member_operate_log 插入（新旧号 JSON）；Redis 30 天冷却键（缺省 2592000s）。",
			operationId = "h5app.wxapp.members.mobile.update",
			parameters = {
				@Parameter(name = "new_mobile", in = ParameterIn.QUERY, required = true,
						description = "新手机号（^1[3456789][0-9]{9}$，否则 422 请输入合法的手机号；加密查重命中 → 422 用户手机号已经存在）",
						schema = @Schema(type = "string"), example = "13900139000"),
				@Parameter(name = "smsCode", in = ParameterIn.QUERY, required = true,
						description = "短信验证码（update 场景发送；Redis member-update:company{id}:{new_mobile} 精确匹配，否则 422 短信验证码错误）",
						schema = @Schema(type = "string"), example = "123456"),
				@Parameter(name = "new_region_mobile", in = ParameterIn.QUERY, required = false,
						description = "新带区号手机号（原样写库；null → 空串）",
						schema = @Schema(type = "string"), example = "13900139000"),
				@Parameter(name = "new_country_code", in = ParameterIn.QUERY, required = false,
						description = "新手机国家码（原样写库；null → 空串）",
						schema = @Schema(type = "string"), example = "86"),
				@Parameter(name = "old_mobile", in = ParameterIn.QUERY, required = false,
						description = "旧手机号（仅写操作日志 oldData，不参与校验）",
						schema = @Schema(type = "string"), example = "13800138000"),
				@Parameter(name = "old_region_mobile", in = ParameterIn.QUERY, required = false,
						description = "旧带区号手机号（仅写操作日志）",
						schema = @Schema(type = "string")),
				@Parameter(name = "old_country_code", in = ParameterIn.QUERY, required = false,
						description = "旧手机国家码（仅写操作日志）",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data=会员行 29 键（mobile 明文新号；example 节选，完整键集见 MembersFrontMemberCreateResult）；"
								+ "失败 → {data:{message,status_code:422}}（手机号每30天只可修改一次/请输入合法的手机号/短信验证码错误/更新的用户不存在！/用户手机号已经存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontMobileUpdateSuccessEnvelopeDoc.class,
													MembersFrontMobileUpdateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（行节选真实键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":99,\"company_id\":1,\"grade_id\":1,\"mobile\":\"13900139000\",\"region_mobile\":\"13900139000\","
															+ "\"mobile_country_code\":\"86\",\"user_card_code\":\"\",\"inviter_id\":0,\"source_from\":\"default\",\"created\":1700000000,\"updated\":1700000001,"
															+ "\"disabled\":false,\"reg_distributor\":0,\"op_distributor\":0}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "冷却期内（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"手机号每30天只可修改一次\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@PutMapping(value = "/wxapp/member/mobile", name = "更新手机", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateMemberMobile(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "old_mobile", required = false) String oldMobile,
			@Parameter(hidden = true) @RequestParam(value = "old_region_mobile", required = false) String oldRegionMobile,
			@Parameter(hidden = true) @RequestParam(value = "old_country_code", required = false) String oldCountryCode,
			@Parameter(hidden = true) @RequestParam(value = "new_mobile", required = false) String newMobile,
			@Parameter(hidden = true) @RequestParam(value = "new_region_mobile", required = false) String newRegionMobile,
			@Parameter(hidden = true) @RequestParam(value = "new_country_code", required = false) String newCountryCode,
			@Parameter(hidden = true) @RequestParam(value = "smsCode", required = false) String smsCode) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		Map<String, Object> data =
				wxappMemberMobileChangeService.updateMemberMobile(
						companyId,
						userId,
						nullToEmptyQuery(oldMobile),
						nullToEmptyQuery(oldRegionMobile),
						nullToEmptyQuery(oldCountryCode),
						nullToEmptyQuery(newMobile),
						nullToEmptyQuery(newRegionMobile),
						nullToEmptyQuery(newCountryCode),
						smsCode);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "会员码",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）。"
							+ "company 解析：属性 → claims.company_id（均正 Long；全缺 → 真实 401 Dingo 401001 固定文案）；"
							+ "claims.user_id 空白/非 Long/≤0 → UnauthorizedException「还未授权，请授权手机号」→ unauthorized=true 且 passMessage=false → **真实 401 固定文案**（原文案不透出）。"
							+ "**无业务入参**。user_card_code 取 claims 优先（归一：String trim/Number 十进制串/Boolean true→1；false/数组/Map/Collection 不可归一），"
							+ "claims 缺失（null/空白/0/空数组）回退 members 表 user_card_code。"
							+ "**两处均缺失或不可归一 → 控制器直写 HTTP 200 {data:{message:获取失败！,status_code:411}}（专属嵌入码 411，非异常路径）**。"
							+ "成功：payload MC_{code} 生成条形码/二维码 PNG Base64（前缀恒 data:image/jpg;base64,），data 2 键；生成异常 → 嵌入 422 会员码生成失败。只读+生成，无写库。",
			operationId = "h5app.wxapp.members.barcode")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={barcode_url,qrcode_url}；会员码缺失 → {data:{message:获取失败！,status_code:411}}；"
								+ "生成失败 → {data:{message:会员码生成失败,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontBarcodeSuccessEnvelopeDoc.class,
													MembersFrontBarcode411EnvelopeDoc.class,
													MembersFrontBarcodeBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "生成成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"barcode_url\":\"data:image/jpg;base64,iVBORw0KGgo=\",\"qrcode_url\":\"data:image/jpg;base64,iVBORw0KGgo=\"}}"),
									@ExampleObject(
											name = "fail-absent-411",
											summary = "会员码缺失（专属嵌入 411）",
											value = "{\"data\":{\"message\":\"获取失败！\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-generate",
											summary = "生成失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员码生成失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 全缺/claims.user_id 缺陷（「还未授权，请授权手机号」固定文案化）"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（生成异常已转 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/barcode", name = "会员码", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> getBarcode(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);

		Object claimRaw = claims.get("user_card_code");
		String normalized = null;
		if (!isAbsentUserCardCode(claimRaw)) {
			normalized = normalizeUserCardCodeOrNull(claimRaw);
			if (normalized == null) {
				return absentUserCardCode411();
			}
		}
		if (normalized == null) {
			Members row =
					membersMapper.selectOne(
							new LambdaQueryWrapper<Members>()
									.eq(Members::getCompanyId, companyId)
									.eq(Members::getUserId, userId)
									.select(Members::getUserCardCode)
									.last("LIMIT 1"));
			Object dbRaw = row != null ? row.getUserCardCode() : null;
			if (isAbsentUserCardCode(dbRaw)) {
				return absentUserCardCode411();
			}
			normalized = normalizeUserCardCodeOrNull(dbRaw);
			if (normalized == null) {
				return absentUserCardCode411();
			}
		}
		Map<String, String> payload = memberBarcodeGenerateService.generateBarCode(normalized);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(payload));
	}

	@Operation(
			summary = "会员统计",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "query page（缺省/非法/<1 → 1）、pageSize（缺省/非法/<1 → 100）作用于商品收藏分页——"
							+ "**本页富化命中失效店铺行时从收藏总数逐行扣减**（分页参数影响 fav_total_count 口径）。"
							+ "**成功 data 恒 3 键 {discount_total_count:Int, point_total_count:Long, fav_total_count:Long}**"
							+ "（fav=商品收藏调整后+心愿单+店铺收藏）。只读（DB + kaquan/point/goods port），无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.members.statistical",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
						description = "商品收藏分页页码（缺省/非法/<1 → 1；影响失效店铺扣减范围）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
						description = "商品收藏分页每页条数（缺省/非法/<1 → 100）",
						schema = @Schema(type = "string", defaultValue = "100"), example = "100")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data 恒 3 键（优惠券/积分/收藏合计）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontStatisticalSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"discount_total_count\":2,\"point_total_count\":100,\"fav_total_count\":5}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/statistical",
			name = "会员统计",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getMemberStatistical(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeRaw) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		int page = parseItemsFavListPage(pageRaw);
		int pageSize = parseItemsFavListPageSize(pageSizeRaw);
		Map<String, Object> data =
				wxappMemberStatisticalService.getMemberStatistical(
						companyId, userId, page, pageSize, RequestLangTag.current(langueProperties));
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "地址列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 全缺/claims.user_id 缺陷 → 真实 401 固定文案。**查询恒限登录者本人地址**。"
							+ "过滤：address_id trim 后空/0/非正整数 → 忽略，正 Long → eq；receipt_type=dada（trim 精确匹配）且 city 非空 → "
							+ "city 去首尾「市」字后 LIKE 包含匹配（其他 receipt_type 时 city 被忽略）。"
							+ "越权（ECX-10923）：promoter_user_id 真值且数值=登录者、buy_user_id 真值时，buy_user_id 正 Long 且 ≠登录者 → "
							+ "嵌入 422 无权访问该数据；其余组合恒查登录者本人（buy_user_id 指向他人不生效也不报错，除非同时满足上述条件）。"
							+ "分页：page 缺省 1、pageSize 缺省 20；**显式传空/非整数 → 0**（page=0 → offset=-pageSize；pageSize=0 → LIMIT 0 行）→ "
							+ "list=[] 但 total_count 照常；无上限截断。排序 is_def DESC,updated DESC。"
							+ "副作用：只读事务；每行 lat/lng 任一非数字 → 入队异步地理编码重算任务（updateAddressLatAndLng job，不阻塞响应）。"
							+ "成功 data={total_count,list:[17 键地址行]}。",
			operationId = "h5app.wxapp.members.addresslist",
			parameters = {
				@Parameter(name = "address_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "地址 ID 过滤（trim 后空/0/非正整数 → 忽略；正 Long → 精确匹配单条）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页码（缺省 1；显式空/非整数 → 0 → offset 负值 → list=[]）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "每页条数（缺省 20；显式空/非整数 → 0 → LIMIT 0 行 → list=[]；无上限截断）",
						example = "20", schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(name = "receipt_type", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "收货类型（trim 后恰为 dada 时启用 city LIKE 过滤；其他值无效果）",
						example = "dada", schema = @Schema(type = "string")),
				@Parameter(name = "city", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "城市包含匹配（仅 receipt_type=dada 时生效；trim 后去首尾「市」字 → city LIKE）",
						example = "上海市", schema = @Schema(type = "string")),
				@Parameter(name = "promoter_user_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "导购用户 ID（真值且数值=登录者时才联动 buy_user_id 越权校验；查询范围不变恒登录者）",
						example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "buy_user_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "购买用户 ID（promoter_user_id=登录者且本参数真值时：正 Long 且 ≠登录者 → 嵌入 422 无权访问该数据；"
								+ "真值=trim 后非空且非 0）",
						example = "101", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={total_count,list}；越权 → {data:{message:无权访问该数据,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontAddressListSuccessEnvelopeDoc.class,
													MembersFrontAddressListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（1 行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"address_id\":1,"
															+ "\"company_id\":38,\"user_id\":101,\"username\":\"张三\",\"telephone\":\"13800000000\","
															+ "\"area\":null,\"province\":\"上海\",\"city\":\"上海市\",\"county\":\"浦东新区\","
															+ "\"adrdetail\":\"某某路100号\",\"postalCode\":null,\"is_def\":true,\"created\":1780848000,"
															+ "\"updated\":1780848000,\"third_data\":null,\"lng\":\"121.5\",\"lat\":\"31.2\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无（空列表）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "buy_user_id 指向他人（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该数据\",\"status_code\":422}}")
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
			value = "/wxapp/member/addresslist",
			name = "地址列表",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getAddressList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "address_id", required = false) String addressIdParam,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageParam,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeParam,
			@Parameter(hidden = true) @RequestParam(value = "receipt_type", required = false) String receiptTypeParam,
			@Parameter(hidden = true) @RequestParam(value = "city", required = false) String cityParam,
			@Parameter(hidden = true) @RequestParam(value = "promoter_user_id", required = false) String promoterUserIdParam,
			@Parameter(hidden = true) @RequestParam(value = "buy_user_id", required = false) String buyUserIdParam) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long authUserId = resolveUserId(claims);

		Long addressIdOrNull = resolveAddressIdFilterOrNull(addressIdParam);

		String cityContainsOrNull = null;
		String receiptTrim = receiptTypeParam == null ? "" : receiptTypeParam.trim();
		if ("dada".equals(receiptTrim)) {
			String c = cityParam == null ? "" : cityParam.trim();
			if (StringUtils.hasText(c)) {
				cityContainsOrNull = trimLeadingTrailingShi(c);
			}
		}

		Long filterUserId =
				resolveFilterUserIdForAddressList(
						request, promoterUserIdParam, buyUserIdParam, authUserId);

		int page = parseAddressListPageParam(request);
		int pageSize = parseAddressListPageSizeParam(request);

		Map<String, Object> data =
				memberAddressListService.getAddressList(
						companyId, filterUserId, addressIdOrNull, cityContainsOrNull, page, pageSize);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "添加地址",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 全缺/claims.user_id 缺陷 → 真实 401 固定文案。@FlexibleBody Map **仅 body**。"
							+ "6 必填键正则校验（姓名/省/市/区县 ^[a-z0-9A-Z\\u4e00-\\u9fa5]+$；手机号 ^1[3456789][0-9]{9}$；详细地址非空）→ 各自 422 文案；"
							+ "is_def 仅 Boolean/0/1/字符串 0/1（其他 → 422 默认地址开启错误）；地址数 ≥20 → 422 最多添加20个地址。"
							+ "promoter_user_id=登录者且 buy_user_id 真值时：buy_user_id≠登录者 → 422 无权访问该数据（**写入者恒登录者**）。"
							+ "副作用：**第三方地理编码**（city+adrdetail → lat/lng，失败空串）→ 事务 INSERT members_address"
							+ "（**首条强制 is_def=1**；设默认先 UPDATE 清其他默认，清 0 行 → 422 未查询到更新数据）。"
							+ "成功 data=新地址行 17 键。",
			operationId = "h5app.wxapp.members.address.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "添加地址入参（@FlexibleBody 仅 body；6 必填 + 5 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontAddressCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"username\":\"张三\",\"telephone\":\"13800000000\",\"province\":\"上海\",\"city\":\"上海市\",\"county\":\"浦东新区\",\"adrdetail\":\"某某路100号\",\"is_def\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=17 键新地址行；校验失败 → {data:{message,status_code:422}}（10 文案见 BizFail schema）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontAddressCreateSuccessEnvelopeDoc.class,
													MembersFrontAddressCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（首条默认）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"address_id\":1,\"company_id\":38,\"user_id\":101,"
															+ "\"username\":\"张三\",\"telephone\":\"13800000000\",\"area\":null,\"province\":\"上海\","
															+ "\"city\":\"上海市\",\"county\":\"浦东新区\",\"adrdetail\":\"某某路100号\",\"postalCode\":null,"
															+ "\"is_def\":true,\"created\":1780848000,\"updated\":1780848000,\"third_data\":null,"
															+ "\"lng\":\"121.5\",\"lat\":\"31.2\"}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "姓名格式（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写正确的收货人姓名\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "超 20 条（嵌入 422）",
											value = "{\"data\":{\"message\":\"最多添加20个地址\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-isdef",
											summary = "is_def 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"默认地址开启错误\",\"status_code\":422}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/地理编码网络异常未捕获走此形态。",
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
			value = "/wxapp/member/address",
			name = "添加地址",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> createAddress(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> b = body == null ? Collections.emptyMap() : body;

		String username = trimToNull(b.get("username"));
		if (username == null || !ZH_NAME.matcher(username).matches()) {
			throw new ResourceException("请填写正确的收货人姓名");
		}
		String telephone = trimToNull(b.get("telephone"));
		if (telephone == null || !MOBILE_CN.matcher(telephone).matches()) {
			throw new ResourceException("请填写正确的手机号");
		}
		String province = trimToNull(b.get("province"));
		if (province == null || !ZH_NAME.matcher(province).matches()) {
			throw new ResourceException("请填写正确的省份");
		}
		String city = trimToNull(b.get("city"));
		if (city == null || !ZH_NAME.matcher(city).matches()) {
			throw new ResourceException("请填写正确的城市");
		}
		String county = trimToNull(b.get("county"));
		if (county == null || !ZH_NAME.matcher(county).matches()) {
			throw new ResourceException("请填写正确的区/县");
		}
		String adrdetail = trimToNull(b.get("adrdetail"));
		if (adrdetail == null) {
			throw new ResourceException("请填写正确的详细地址");
		}

		int isDef = resolveIsDefNormalized01(b);

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long authUserId = resolveUserId(claims);

		long effectiveUserId = resolveEffectiveUserIdForCreate(b, authUserId);

		String postalCodeOrNull = trimToNull(b.get("postalCode"));
		String thirdDataOrNull = b.containsKey("third_data") ? trimToNull(b.get("third_data")) : null;

		Map<String, Object> result =
				memberAddressCreateService.createAddress(
						companyId,
						effectiveUserId,
						username,
						telephone,
						province,
						city,
						county,
						adrdetail,
						postalCodeOrNull,
						isDef,
						thirdDataOrNull);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "修改地址",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 全缺/claims.user_id 缺陷 → 真实 401 固定文案。**path 校验先于 body/会话**。"
							+ "path address_id：空白 → 422 缺少地址id；非正整数 → 422 地址ID格式不正确（无 fieldErrors）。"
							+ "@FlexibleBody Map 仅 body；6 必填键正则校验同创建端（各自 422 文案）；"
							+ "**is_def 键存在才更新**（Boolean 原值/Number==1/串 true 或 1 → true，**其余一律 false 不抛错**，区别创建端严格校验）；"
							+ "**postalCode 键存在且非空白才更新**。"
							+ "副作用：**第三方地理编码**（重新计算 lat/lng）→ 事务 UPDATE（设默认先清其他默认；"
							+ "查无/清默认 0 行/UPDATE 0 行/回读缺失 → 422 未查询到更新数据）。成功 data=回读 17 键行。",
			operationId = "h5app.wxapp.members.address.update",
			parameters = {
				@Parameter(name = "address_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "地址 ID（正 Long；空白 → 422 缺少地址id；非正整数 → 422 地址ID格式不正确）",
						example = "1", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "修改地址入参（@FlexibleBody 仅 body；6 必填 + is_def/postalCode 键存在语义）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontAddressUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"username\":\"张三\",\"telephone\":\"13800000000\",\"province\":\"上海\",\"city\":\"上海市\",\"county\":\"浦东新区\",\"adrdetail\":\"某某路200号\",\"is_def\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=17 键更新后行；失败 → {data:{message,status_code:422}}（9 文案见 BizFail schema）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontAddressUpdateSuccessEnvelopeDoc.class,
													MembersFrontAddressUpdateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（回读行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"address_id\":1,\"company_id\":38,\"user_id\":101,"
															+ "\"username\":\"张三\",\"telephone\":\"13800000000\",\"area\":null,\"province\":\"上海\","
															+ "\"city\":\"上海市\",\"county\":\"浦东新区\",\"adrdetail\":\"某某路200号\",\"postalCode\":null,"
															+ "\"is_def\":true,\"created\":1780848000,\"updated\":1780848001,\"third_data\":null,"
															+ "\"lng\":\"121.6\",\"lat\":\"31.3\"}}"),
									@ExampleObject(
											name = "fail-path",
											summary = "path 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"地址ID格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无/更新未命中（嵌入 422）",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/地理编码网络异常未捕获走此形态。",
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
			value = "/wxapp/member/address/{address_id}",
			name = "修改地址",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateAddress(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("address_id") String addressId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> b = body == null ? Collections.emptyMap() : body;

		String rawId = addressId == null ? "" : addressId.trim();
		if (rawId.isEmpty()) {
			throw new ResourceException("缺少地址id");
		}
		if (!POSITIVE_ITEM_ID.matcher(rawId).matches()) {
			throw new ResourceException("地址ID格式不正确");
		}
		long parsedAddressId = Long.parseLong(rawId);

		String username = trimToNull(b.get("username"));
		if (username == null || !ZH_NAME.matcher(username).matches()) {
			throw new ResourceException("请填写正确的收货人姓名");
		}
		String telephone = trimToNull(b.get("telephone"));
		if (telephone == null || !MOBILE_CN.matcher(telephone).matches()) {
			throw new ResourceException("请填写正确的手机号");
		}
		String province = trimToNull(b.get("province"));
		if (province == null || !ZH_NAME.matcher(province).matches()) {
			throw new ResourceException("请填写正确的省份");
		}
		String city = trimToNull(b.get("city"));
		if (city == null || !ZH_NAME.matcher(city).matches()) {
			throw new ResourceException("请填写正确的城市");
		}
		String county = trimToNull(b.get("county"));
		if (county == null || !ZH_NAME.matcher(county).matches()) {
			throw new ResourceException("请填写正确的区/县");
		}
		String adrdetail = trimToNull(b.get("adrdetail"));
		if (adrdetail == null) {
			throw new ResourceException("请填写正确的详细地址");
		}

		boolean isDefKeyPresent = b.containsKey("is_def");
		boolean normalizedIsDef = false;
		if (isDefKeyPresent) {
			Object rawIsDef = b.get("is_def");
			if (rawIsDef instanceof Boolean bool) {
				normalizedIsDef = bool;
			} else if (rawIsDef instanceof Number n) {
				normalizedIsDef = (n.intValue() == 1);
			} else if (rawIsDef != null) {
				String t = String.valueOf(rawIsDef).trim();
				normalizedIsDef = "true".equals(t) || "1".equals(t);
			}
		}

		boolean postalKeyPresent = b.containsKey("postalCode");
		String postalVal = trimToNull(b.get("postalCode"));

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);

		return ApiResult.ok(
				memberAddressUpdateService.updateAddress(
						companyId,
						userId,
						parsedAddressId,
						username,
						telephone,
						province,
						city,
						county,
						adrdetail,
						postalKeyPresent,
						postalVal,
						isDefKeyPresent,
						normalizedIsDef));
	}

	@Operation(
			summary = "地址详情",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 全缺/claims.user_id 缺陷 → 真实 401 固定文案。**path 校验先于会话解析**。"
							+ "path address_id：空白/负数/非整数 → 422 查询地址详情出错.（fieldErrors 携带但通用 handler 不展开，无 errors 键）。"
							+ "查询：address_id+company+user selectOne；**查无/非本人 → data=[]（HTTP 200 空形态非错误）**；命中 → 17 键地址行。只读。",
			operationId = "h5app.wxapp.members.address.get",
			parameters = {
				@Parameter(name = "address_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "地址 ID（正 Long；空白/负数/非整数 → 嵌入 422 查询地址详情出错.）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：命中 → 标准 ApiResult data=17 键行；查无 → data=[]；path 校验失败 → {data:{message:查询地址详情出错.,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontAddressGetSuccessEnvelopeDoc.class,
													MembersFrontAddressGetBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"address_id\":1,\"company_id\":38,\"user_id\":101,"
															+ "\"username\":\"张三\",\"telephone\":\"13800000000\",\"area\":null,\"province\":\"上海\","
															+ "\"city\":\"上海市\",\"county\":\"浦东新区\",\"adrdetail\":\"某某路100号\",\"postalCode\":null,"
															+ "\"is_def\":true,\"created\":1780848000,\"updated\":1780848000,\"third_data\":null,"
															+ "\"lng\":\"121.5\",\"lat\":\"31.2\"}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "查无/非本人（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-param",
											summary = "path 非法（嵌入 422，无 errors 键）",
											value = "{\"data\":{\"message\":\"查询地址详情出错.\",\"status_code\":422}}")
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
			value = "/wxapp/member/address/{address_id}",
			name = "地址详情",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getAddress(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("address_id") String addressId) {
		String rawId = addressId == null ? "" : addressId.trim();
		if (rawId.isEmpty()) {
			throw new ResourceException(
					"查询地址详情出错.",
					Map.of("address_id", List.of("address id 不能为空。")));
		}

		long parsedAddressId;
		if (POSITIVE_ITEM_ID.matcher(rawId).matches()) {
			parsedAddressId = Long.parseLong(rawId);
		} else {
			try {
				long v = Long.parseLong(rawId);
				if (v < 1L) {
					throw new ResourceException(
							"查询地址详情出错.",
							Map.of("address_id", List.of("address id 必须大于等于 1。")));
				}
				throw new ResourceException(
						"查询地址详情出错.",
						Map.of("address_id", List.of("address id 必须是整数。")));
			} catch (NumberFormatException e) {
				throw new ResourceException(
						"查询地址详情出错.",
						Map.of("address_id", List.of("address id 必须是整数。")));
			}
		}

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		Map<String, Object> row = memberAddressGetService.getAddress(companyId, userId, parsedAddressId);
		if (row == null) {
			return ApiResult.ok(Collections.emptyList());
		}
		return ApiResult.ok(row);
	}

	@Operation(
			summary = "删除地址",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 全缺/claims.user_id 缺陷 → 真实 401 固定文案。**path 校验先于会话解析**。"
							+ "path address_id：空白 → 422 删除地址出错.（fieldErrors address_id 不能为空。）；负数 → 必须大于等于 1；"
							+ "非整数/超 Long → 必须是整数——**fieldErrors 携带但通用 handler 不展开，响应无 errors 键**，message 恒 删除地址出错.。"
							+ "删除：address_id+company+user 三条件物理 DELETE；删 0 行 → status:false（HTTP 200 软失败）。"
							+ "成功 data={status:Boolean,address_id:trim 字符串回显}。",
			operationId = "h5app.wxapp.members.address.delete",
			parameters = {
				@Parameter(name = "address_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "地址 ID（正 Long；空白/负数/非整数 → 嵌入 422 删除地址出错.）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功/软失败 → 标准 ApiResult data={status,address_id}；path 校验失败 → {data:{message:删除地址出错.,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontAddressDeleteSuccessEnvelopeDoc.class,
													MembersFrontAddressDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"address_id\":\"1\"}}"),
									@ExampleObject(
											name = "soft-fail",
											summary = "查无/非本人（软失败，仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"address_id\":\"999\"}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "path 非法（嵌入 422，无 errors 键）",
											value = "{\"data\":{\"message\":\"删除地址出错.\",\"status_code\":422}}")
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
			value = "/wxapp/member/address/{address_id}",
			name = "删除地址",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> deleteAddress(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("address_id") String addressId) {
		String rawId = addressId == null ? "" : addressId.trim();
		if (rawId.isEmpty()) {
			throw new ResourceException(
					"删除地址出错.",
					Map.of("address_id", List.of("address id 不能为空。")));
		}

		long parsedAddressId;
		if (POSITIVE_ITEM_ID.matcher(rawId).matches()) {
			parsedAddressId = Long.parseLong(rawId);
		} else {
			try {
				long v = Long.parseLong(rawId);
				if (v < 1L) {
					throw new ResourceException(
							"删除地址出错.",
							Map.of("address_id", List.of("address id 必须大于等于 1。")));
				}
				throw new ResourceException(
						"删除地址出错.",
						Map.of("address_id", List.of("address id 必须是整数。")));
			} catch (NumberFormatException e) {
				throw new ResourceException(
						"删除地址出错.",
						Map.of("address_id", List.of("address id 必须是整数。")));
			}
		}

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		boolean status = memberAddressDeleteService.deleteAddress(companyId, userId, parsedAddressId);

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("status", Boolean.valueOf(status));
		body.put("address_id", rawId);
		return ApiResult.ok(body);
	}

	@Operation(
			summary = "收藏商品（路径尾斜杠）",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "**无入参、无成功分支**：方法体恒抛 ResourceException(\"405 Method Not Allowed\", 405) → "
							+ "MembersFrontV1ExceptionAdvice 写出 HTTP 200 {data:{message:405 Method Not Allowed,status_code:405}}。"
							+ "兼容旧客户端尾斜杠路径的显式拒绝；正确路径为 POST /wxapp/member/collect/item/{item_id}。无副作用。",
			operationId = "h5app.wxapp.members.itemsfav.add.trailingslash")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 恒失败：{data:{message:405 Method Not Allowed,status_code:405}}（无成功形态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontItemsFavTrailingSlash405EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "rejected-405",
												value = "{\"data\":{\"message\":\"405 Method Not Allowed\",\"status_code\":405}}"))),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；本方法恒抛已处理 ResourceException，此形态罕见。",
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
			value = "/wxapp/member/collect/item/",
			name = "收藏商品（路径尾斜杠）",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> addItemsFavTrailingSlash() {
		throw new ResourceException("405 Method Not Allowed", 405);
	}

	@Operation(
			summary = "收藏商品",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "入参：path item_id（trim 空白 → 嵌入 400 没有选择收藏的商品；非 Long → 嵌入 422 商品不存在）；"
							+ "item_type query 非空白优先 → body → 缺省 normal（pointsmall=积分商城）。"
							+ "**上限**：当前用户收藏数 ≥100 → 嵌入 422 最多可以收藏100个商品（先于幂等判定）。"
							+ "**幂等**：已收藏返回既有行；未收藏按 SKU 快照插入（normal 查 items / pointsmall 查 pointsmall_items，主键未命中 → 嵌入 422 商品不存在；"
							+ "首图=pics 首元素，多规格取首个 item_spec 规格图；point 仅 pointsmall 取快照值）。"
							+ "**成功 data=收藏行恒 11 键快照**。"
							+ "副作用：member_items_fav 插入（仅首次）；会员任务 favorite 完成回调（同步事务，进行中任务规则匹配 → tryComplete，已完成后跳过）。",
			operationId = "h5app.wxapp.members.itemsfav.add",
			parameters = {
				@Parameter(name = "item_id", in = ParameterIn.PATH, required = true,
						description = "商品 SKU ID（Long 数字串；空白 → 400；非数字/商品未命中 → 422 商品不存在）",
						schema = @Schema(type = "string"), example = "101"),
				@Parameter(name = "item_type", in = ParameterIn.QUERY, required = false,
						description = "商品类型（非空白优先于 body item_type；缺省 normal；pointsmall=积分商城）",
						schema = @Schema(type = "string", defaultValue = "normal"), example = "normal")
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "body 入参（@FlexibleBody required=false；仅读 item_type，query 优先）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontItemsFavAddBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-normal",
														summary = "普通商品（可省略 body）",
														value = "{\"item_type\":\"normal\"}"),
												@ExampleObject(
														name = "body-pointsmall",
														summary = "积分商城商品",
														value = "{\"item_type\":\"pointsmall\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 data=收藏行 11 键快照（幂等）；path 空白 → {data:{message:没有选择收藏的商品,status_code:400}}；"
								+ "非数字/商品未命中/上限 → {data:{message:商品不存在|最多可以收藏100个商品,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontItemsFavAddSuccessEnvelopeDoc.class,
													MembersFrontItemsFavAddBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "收藏成功（或已收藏幂等返回）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"fav_id\":1,\"company_id\":1,\"user_id\":99,\"item_id\":101,"
															+ "\"item_name\":\"口罩\",\"item_image\":\"\",\"item_price\":10000,\"item_type\":\"normal\",\"point\":0,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "商品不存在（HTTP 仍 200，嵌入 422；另文案：最多可以收藏100个商品）",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-fail-400",
											summary = "path 空白（HTTP 仍 200，嵌入 400）",
											value = "{\"data\":{\"message\":\"没有选择收藏的商品\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@PostMapping(
			value = "/wxapp/member/collect/item/{item_id}",
			name = "收藏商品",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> addItemsFav(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("item_id") String itemId,
			@Parameter(hidden = true) @RequestParam(value = "item_type", required = false) String itemTypeQuery,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		String raw = itemId == null ? "" : itemId.trim();
		if (raw.isEmpty()) {
			throw new BadRequestException("没有选择收藏的商品");
		}
		long parsed;
		try {
			parsed = Long.parseLong(raw);
		} catch (NumberFormatException e) {
			throw new ResourceException("商品不存在");
		}

		String normalizedItemType;
		if (itemTypeQuery != null && !itemTypeQuery.isBlank()) {
			normalizedItemType = itemTypeQuery.trim();
		} else {
			String fromBody = "";
			if (body != null && body.get("item_type") != null) {
				fromBody = Objects.toString(body.get("item_type"), "").trim();
			}
			normalizedItemType = fromBody.isEmpty() ? "normal" : fromBody;
		}

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);

		Map<String, Object> data =
				memberItemsFavAddService.addItemsFav(companyId, userId, parsed, normalizedItemType);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "商品收藏列表",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "query page（缺省/非法/<1 → 1）、pageSize（缺省/非法/<1 → **100**，无上限）、distributor_id（有效非\"0\"且 Long → 富化上下文与行回填；非法忽略）。"
							+ "语言：query country_code 优先，其次 Accept-Language（传入商品富化）。"
							+ "member_items_fav 按 company_id+user_id fav_id 倒序分页；data 恒 {total_count:收藏总数,list}；"
							+ "行=**收藏快照 11 固定键** + 富化条件键 distributor_id/market_price/price（商品命中时；price 优先级 activity_price>member_price>price）。"
							+ "**商品已删除行仍在**（仅快照键）。只读（DB + 商品富化 lookup），无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.members.itemsfav.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
						description = "页码（整数字符串；缺省/非法/<1 → 1）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
						description = "每页条数（整数字符串；缺省/非法/<1 → 100；无上限）",
						schema = @Schema(type = "string", defaultValue = "100"), example = "100"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID（有效非\"0\"且 Long → 富化上下文；行 distributor_id 无值时回填；非法忽略）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
						description = "语言标签（优先于 Accept-Language；非法回落默认 zh-CN；传入商品富化）",
						schema = @Schema(type = "string"), example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}；行 11 快照键 + 富化条件键（example 节选，完整键集见 MembersFrontItemsFavListRow）。无记录 → 0/[]。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontItemsFavListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（商品富化含 price/market_price/distributor_id）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"fav_id\":1,\"company_id\":1,\"user_id\":99,\"item_id\":101,"
															+ "\"item_name\":\"口罩\",\"item_image\":\"\",\"item_price\":10000,\"item_type\":\"normal\",\"point\":0,\"created\":1700000000,\"updated\":1700000000,"
															+ "\"distributor_id\":0,\"market_price\":12000,\"price\":10000}]}}"),
									@ExampleObject(
											name = "success-item-deleted",
											summary = "商品已删除（仅快照键，无富化键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"fav_id\":1,\"company_id\":1,\"user_id\":99,\"item_id\":101,"
															+ "\"item_name\":\"口罩\",\"item_image\":\"\",\"item_price\":10000,\"item_type\":\"normal\",\"point\":0,\"created\":1700000000,\"updated\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无收藏",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/collect/item",
			name = "商品收藏列表",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getItemsFavList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		int page = parseItemsFavListPage(pageRaw);
		int pageSize = parseItemsFavListPageSize(pageSizeRaw);
		Long distributorIdOrNull = null;
		if (isEffectiveDistributorIdQueryParam(distributorIdRaw)) {
			try {
				distributorIdOrNull = Long.parseLong(distributorIdRaw.trim());
			} catch (NumberFormatException e) {
				distributorIdOrNull = null;
			}
		}
		Map<String, Object> data =
				memberItemsFavListService.getItemsFavList(
						companyId, userId, page, pageSize, distributorIdOrNull, RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "收藏数量",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**无 query/body 入参**。member_items_fav 按 company_id+user_id 计数（null → 0）。"
							+ "**成功 data 恒 1 键 {fav_total_count}（Long；键名区别心愿单/店铺的 total_count）**。只读，无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.members.itemsfav.num")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={fav_total_count}（无收藏 0）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontItemsFavNumSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有收藏",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"fav_total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无收藏",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"fav_total_count\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/collect/item/num",
			name = "收藏数量",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getItemsFavNum(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		long total = memberItemsFavGetNumService.getItemsFavNum(companyId, userId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("fav_total_count", Long.valueOf(total));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除收藏商品",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**入参特例（不走 merge）**：is_empty body 键优先（null 也占用）→ query 回退；双缺/null → 嵌入 422（validation.required）；"
							+ "**必须字符串 true/false（忽略大小写）**，Boolean/数字/其他串 → 嵌入 422（validation.in）。失败文案恒 删除收藏商品出错.（errors 不透出）。"
							+ "is_empty=true → 删除当前用户全部收藏（忽略 item_ids）；false → item_ids 必填，来源优先级："
							+ "query item_ids[]（多值/单值）→ query item_ids → body item_ids → **item_ids[0..n] 索引键**（索引升序，query 优先 body 补）；"
							+ "叶子归一 Long/原串（非数字串原样 SQL 绑定，不命中不报错）；缺失/全空 → 嵌入 422（validation.required_if）。"
							+ "**成功 data={status:删除行数 Integer}（0 行命中也成功）**。副作用：member_items_fav 删除；无异步/第三方。",
			operationId = "h5app.wxapp.members.itemsfav.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 回退 query；is_empty 必填字符串 true/false；索引键样例 {\"is_empty\":\"false\",\"item_ids[0]\":\"101\"}）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontItemsFavDeleteBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-ids",
														summary = "按 ID 集删除",
														value = "{\"is_empty\":\"false\",\"item_ids\":[101,102]}"),
												@ExampleObject(
														name = "body-indexed",
														summary = "索引键形态（item_ids[0..n]）",
														value = "{\"is_empty\":\"false\",\"item_ids[0]\":\"101\",\"item_ids[1]\":\"102\"}"),
												@ExampleObject(
														name = "body-empty-all",
														summary = "清空全部收藏",
														value = "{\"is_empty\":\"true\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data={status:删除行数 Integer}（0 行命中也成功）；"
								+ "is_empty/item_ids 校验失败 → {data:{message:删除收藏商品出错.,status_code:422}}（errors 不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontItemsFavDeleteSuccessEnvelopeDoc.class,
													MembersFrontItemsFavDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除 2 行",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":2}}"),
									@ExampleObject(
											name = "success-zero",
											summary = "0 行命中（仍成功）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":0}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "校验失败（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"删除收藏商品出错.\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@DeleteMapping(
			value = "/wxapp/member/collect/item",
			name = "删除收藏商品",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> deleteItemsFav(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> b = body == null ? Collections.emptyMap() : body;
		Object isEmptyRaw = b.containsKey("is_empty") ? b.get("is_empty") : request.getParameter("is_empty");
		if (isEmptyRaw == null
				&& !b.containsKey("is_empty")
				&& request.getParameter("is_empty") == null) {
			throw new BadRequestException(
					"删除收藏商品出错.", Map.of("is_empty", List.of("validation.required")), 422);
		}
		if (b.containsKey("is_empty") && b.get("is_empty") == null) {
			throw new BadRequestException(
					"删除收藏商品出错.", Map.of("is_empty", List.of("validation.required")), 422);
		}
		if (isEmptyRaw instanceof Boolean) {
			throw new BadRequestException(
					"删除收藏商品出错.", Map.of("is_empty", List.of("validation.in")), 422);
		}
		if (!isDeleteItemsFavIsEmptyValueAllowed(isEmptyRaw)) {
			throw new BadRequestException(
					"删除收藏商品出错.", Map.of("is_empty", List.of("validation.in")), 422);
		}
		boolean isEmpty = "true".equalsIgnoreCase(String.valueOf(isEmptyRaw).trim());

		List<Object> boundIdsOrNull = null;
		if (!isEmpty) {
			Object itemIdsSource;
			String[] bracketVals = request.getParameterValues("item_ids[]");
			if (bracketVals != null && bracketVals.length > 0) {
				if (bracketVals.length == 1) {
					itemIdsSource = bracketVals[0] == null ? "" : bracketVals[0].trim();
				} else {
					itemIdsSource =
							List.copyOf(Arrays.stream(bracketVals).map(s -> s == null ? "" : s.trim()).toList());
				}
			} else {
				String single = request.getParameter("item_ids");
				if (single != null && !single.trim().isEmpty()) {
					itemIdsSource = single.trim();
				} else {
					itemIdsSource = b.get("item_ids");
					if (isArticleIdRequiredFailure(itemIdsSource)) {
						List<String> indexed = collectDeleteItemsFavIndexedItemIds(request, b);
						if (!indexed.isEmpty()) {
							itemIdsSource = indexed;
						}
					}
				}
			}
			if (isArticleIdRequiredFailure(itemIdsSource)) {
				throw new BadRequestException(
						"删除收藏商品出错.", Map.of("item_ids", List.of("validation.required_if")), 422);
			}
			boundIdsOrNull = buildItemIdsBoundListForDeleteItemsFav(itemIdsSource);
			if (boundIdsOrNull.isEmpty()) {
				throw new BadRequestException(
						"删除收藏商品出错.", Map.of("item_ids", List.of("validation.required_if")), 422);
			}
		}

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		int rows = memberItemsFavRemoveService.removeItemsFav(companyId, userId, isEmpty, boundIdsOrNull);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Integer.valueOf(rows));
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "浏览记录",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "**company_id/user_id 合并语义**（本端点特例，允许 0）：claims 键优先（值 null → 401）→ company_id 再请求属性 → query company_id；user_id 再 query user_id；全缺/非数字 → 401（固定 Unable to authenticate user.，原文案不透出）。"
							+ "query page（缺省/非法/<1 → 1）、pageSize（缺省/非法/<1 → 10，无上限）。"
							+ "语言：query country_code 优先，其次 Accept-Language 头（CountryCodeLocaleFilter），非法回落配置默认 zh-CN——仅影响 itemData 的 item_name/brief/intro 多语言覆盖。"
							+ "member_browse_history 按 company_id+user_id 过滤、updated 倒序分页；data 恒 {total_count,list}；行恒 7 键；"
							+ "itemData=商品行 103 键（toRow 全量 + 多语言覆盖，item_id IN 主键查询不按 company 过滤）或 **[]（商品未命中/已删除）**。只读，无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.members.browsehistory.list",
			parameters = {
		@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
				description = "页码（整数字符串；缺省/非法/<1 → 1）",
				schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
		@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
				description = "每页条数（整数字符串；缺省/非法/<1 → 10；无上限）",
				schema = @Schema(type = "string", defaultValue = "10"), example = "10"),
		@Parameter(name = "company_id", in = ParameterIn.QUERY, required = false,
				description = "公司 ID 回退（claims.company_id 优先，其次拦截器属性，再本参数；允许 0；非数字 → 401）",
				schema = @Schema(type = "string"), example = "1"),
		@Parameter(name = "user_id", in = ParameterIn.QUERY, required = false,
				description = "会员 ID 回退（claims.user_id 优先，再本参数；允许 0；非数字 → 401）",
				schema = @Schema(type = "string"), example = "99"),
		@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
				description = "语言标签（优先于 Accept-Language；支持 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU，非法回落默认 zh-CN；仅影响商品多语言字段）",
				schema = @Schema(type = "string"), example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}；行 7 键，itemData=商品行 103 键（example 节选，完整键集见 MembersFrontBrowseHistoryItemRow）或 []（商品未命中）。无记录 → 0/[]。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontBrowseHistoryListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（itemData 节选真实键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"history_id\":1,\"company_id\":1,\"user_id\":99,\"item_id\":101,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"itemData\":{\"item_id\":101,\"goods_id\":11,\"item_name\":\"口罩\",\"price\":10000,"
															+ "\"store\":100,\"nospec\":true,\"approve_status\":\"onsale\",\"pics\":[],\"type_labels\":[],\"itemId\":101,\"itemName\":\"口罩\",\"company_id\":1,\"companyId\":1}}]}}"),
									@ExampleObject(
											name = "success-item-missing",
											summary = "商品已删除（itemData=[]）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"history_id\":1,\"company_id\":1,\"user_id\":99,\"item_id\":101,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"itemData\":[]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无浏览记录",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或 company_id/user_id 合并解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/browse/history/list",
			name = "浏览记录",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getBrowseHistory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeRaw) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveBrowseHistoryCompanyId(request, claims);
		long userId = resolveBrowseHistoryUserId(request, claims);
		int page = parseBrowseHistoryPage(pageRaw);
		int pageSize = parseBrowseHistoryPageSize(pageSizeRaw);
		String languageTag = RequestLangTag.current(langueProperties);
		return ApiResult.ok(
				memberBrowseHistoryListService.getBrowseHistory(companyId, userId, page, pageSize, languageTag));
	}

	@Operation(
			summary = "保存浏览",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**入参特例（不走 merge）**：仅读 item_id 一键——body 优先（trimToNull），缺失/空白回退同名 query；双缺 → 嵌入 422 参数错误 + errors.item_id=[validation.required]。"
							+ "宽松解析：trim 后非 ^[1-9]\\d*$ → 归 0；item_id ≤0 或商品主键未命中（findByItemId）→ **200 data.status=false（软失败，无 msg）**。"
							+ "命中：按 default_item_id 归一查重（同商品历史行 → updated 刷新；无行 → 插入，item_id 存请求原值）。"
							+ "**成功 data={status:true}；未记录 data={status:false}（写库异常吞掉同样 false）**。"
							+ "副作用：member_browse_history 插入/updated 刷新；Redis memberHistory:c:{cid}:u:{uid}:sum INCR（≤1 按 DB 计数回填，异常不阻断）。",
			operationId = "h5app.wxapp.members.browsehistory.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 回退 query item_id；恒 1 键）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontBrowseHistorySaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															summary = "商品 SKU ID",
															value = "{\"item_id\":\"101\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：已记录 data={status:true}；未记录软失败 data={status:false}（item_id 归 0/商品不存在/写库失败）；"
								+ "item_id 双缺 → {data:{message:参数错误,status_code:422,errors:{item_id:[validation.required]}}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontBrowseHistorySaveSuccessEnvelopeDoc.class,
													MembersFrontBrowseHistorySaveBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已记录",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "soft-fail",
											summary = "未记录（商品不存在/非法 item_id）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "item_id 双缺（HTTP 仍 200，嵌入 422 + errors）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422,\"errors\":{\"item_id\":[\"validation.required\"]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；写库 RuntimeException 已在服务内吞为 status=false，此形态罕见。",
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
			value = "/wxapp/member/browse/history/save",
			name = "保存浏览",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> saveBrowseHistory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> b = body == null ? Collections.emptyMap() : body;
		Object fromBody = b.get("item_id");
		String fromQuery = request.getParameter("item_id");
		String raw = trimToNull(fromBody);
		if (raw == null) {
			raw = trimToNull(fromQuery);
		}
		if (raw == null) {
			throw new ResourceException("参数错误", Map.of("item_id", List.of("validation.required")));
		}
		long requestItemId = parseBrowseHistoryItemIdLenient(raw);

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);

		boolean ok = memberBrowseHistorySaveService.saveBrowseHistory(companyId, userId, requestItemId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", ok);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "心愿单添加",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**唯一入参 path article_id**（无 body/query）：trim 后空白或非 Long 数字串 → 嵌入 400 没有选择收藏的心愿单；"
							+ "**不校验文章存在性**（0/负数也放行）。"
							+ "**幂等**：已收藏（company_id+user_id+article_id 命中）返回既有行；未收藏插入 member_article_fav。"
							+ "**成功 data=收藏行恒 5 键（fav_id/company_id/user_id/article_id/created）**。"
							+ "副作用：member_article_fav 插入（仅首次）；无异步/第三方。",
			operationId = "h5app.wxapp.members.articlefav.add",
			parameters = {
				@Parameter(name = "article_id", in = ParameterIn.PATH, required = true,
						description = "文章 ID（Long 数字串；空白/非数字 → 嵌入 400；不校验存在性，0/负数放行）",
						schema = @Schema(type = "string"), example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data=收藏行 5 键（幂等，已收藏返回既有行）；path 非法 → {data:{message:没有选择收藏的心愿单,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontArticleFavAddSuccessEnvelopeDoc.class,
													MembersFrontArticleFavAddParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "收藏成功（或已收藏幂等返回）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"fav_id\":1,\"company_id\":1,\"user_id\":99,\"article_id\":1,\"created\":1700000000}}"),
									@ExampleObject(
											name = "param-fail-400",
											summary = "path article_id 非法（HTTP 仍 200，嵌入 400）",
											value = "{\"data\":{\"message\":\"没有选择收藏的心愿单\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@PostMapping(
			value = "/wxapp/member/collect/article/{article_id}",
			name = "心愿单添加",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> addArticleFav(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("article_id") String articleId) {
		String raw = articleId == null ? "" : articleId.trim();
		if (raw.isEmpty()) {
			throw new BadRequestException("没有选择收藏的心愿单");
		}
		long parsedArticleId;
		try {
			parsedArticleId = Long.parseLong(raw);
		} catch (NumberFormatException e) {
			throw new BadRequestException("没有选择收藏的心愿单");
		}

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);

		Map<String, Object> data =
				memberArticleFavAddService.addArticleFav(companyId, userId, parsedArticleId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "心愿单删除",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**入参特例（不走 merge）**：仅读 article_id 一键——body 含该键即用 body 值（null/空白也占用不回退），否则回退 query article_id。"
							+ "校验：null/空白串/空数组 → 嵌入 422 删除收藏心愿单出错.（构造携带 errors.article_id=[validation.required]，**全局 DINGO_400 路径不展开 errors**）；"
							+ "单元素数组/Collection 解包 ≤8 层；多元素/Map/布尔/非数字串 → 嵌入 400 参数有误；数字/数字串 → Long（负数放行）。"
							+ "服务层：articleId==0 → 嵌入 400 参数有误；否则按 company_id+user_id+article_id 删除 member_article_fav（**幂等**，0 行命中不报错）。"
							+ "**成功恒 data={status:true}**。副作用：member_article_fav 删除；无异步/第三方。",
			operationId = "h5app.wxapp.members.articlefav.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 回退 query article_id；恒 1 键）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontArticleFavDeleteBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body",
														summary = "文章 ID",
														value = "{\"article_id\":\"1\"}"),
												@ExampleObject(
														name = "body-array",
														summary = "单元素数组（逐层解包）",
														value = "{\"article_id\":[1]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 data={status:true}（幂等）；必填缺失 → {data:{message:删除收藏心愿单出错.,status_code:422}}（errors 不透出）；"
								+ "参数形态/取值非法 → {data:{message:参数有误,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontArticleFavDeleteSuccessEnvelopeDoc.class,
													MembersFrontArticleFavDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（幂等）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "article_id 缺失（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"删除收藏心愿单出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-fail-400",
											summary = "参数非法（HTTP 仍 200，嵌入 400）",
											value = "{\"data\":{\"message\":\"参数有误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@DeleteMapping(
			value = "/wxapp/member/collect/article",
			name = "心愿单删除",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> deleteArticleFav(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> b = body == null ? Collections.emptyMap() : body;
		Object v = b.containsKey("article_id") ? b.get("article_id") : request.getParameter("article_id");
		if (isArticleIdRequiredFailure(v)) {
			throw new BadRequestException(
					"删除收藏心愿单出错.",
					Map.of("article_id", List.of("validation.required")),
					422);
		}
		long parsedArticleId = parseArticleIdForDeleteArticleFav(v);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		memberArticleFavRemoveService.deleteArticleFav(companyId, userId, parsedArticleId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "心愿单列表",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "query page（缺省/非法/<1 → 1）、pageSize（缺省/非法/<1 → **20**，无上限）作用于收藏表分页（fav_id 倒序取本页 ids）；"
							+ "语言：query country_code 优先，其次 Accept-Language（仅影响文章字段语言切片）。"
							+ "**data 双形态**：本页无收藏 → data=[]（空数组）；有收藏 → {total_count,list}——文章按 ids IN 查询（**created 倒序，≤100 行**，不过滤发布状态），"
							+ "total_count=命中文章数（非收藏总数，已删除文章不计）；行=基础 24 键（content 恒空串）+ isPraise（Redis 点赞 HGET 逐行覆写，恒在）+ 8 个 *_lang 条件键（请求语言有译文才出现）。"
							+ "只读（DB + Redis HGET），无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.members.articlefav.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
						description = "收藏分页页码（整数字符串；缺省/非法/<1 → 1）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
						description = "收藏分页每页条数（整数字符串；缺省/非法/<1 → 20；无上限）",
						schema = @Schema(type = "string", defaultValue = "20"), example = "20"),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
						description = "语言标签（优先于 Accept-Language；支持 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU，非法回落默认 zh-CN；仅影响文章语言切片）",
						schema = @Schema(type = "string"), example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult；本页无收藏 data=[]；有收藏 data={total_count,list}（行 25 固定键 + 8 *_lang 条件键；example 节选，完整键集见 MembersFrontArticleFavRow）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontArticleFavListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选真实键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"article_id\":1,\"company_id\":1,\"title\":\"示例文章\","
															+ "\"summary\":\"\",\"content\":\"\",\"sort\":0,\"image_url\":\"\",\"share_image_url\":\"\",\"created\":1700000000,\"updated\":1700000000,"
															+ "\"author\":\"\",\"operator_id\":1,\"release_status\":true,\"release_time\":1700000000,\"article_type\":\"general\",\"distributor_id\":0,"
															+ "\"head_portrait\":\"\",\"province\":\"\",\"city\":\"\",\"area\":\"\",\"regions\":[],\"regions_id\":[],\"category_id\":1,\"is_ai\":false,\"isPraise\":false}]}}"),
									@ExampleObject(
											name = "success-lang",
											summary = "语言切片（请求 en-CN 有译文：主键覆盖 + *_lang 条件键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"article_id\":1,\"company_id\":1,\"title\":\"Sample article\","
															+ "\"title_lang\":{\"en-CN\":\"Sample article\"},\"content\":\"\",\"article_type\":\"general\",\"distributor_id\":0,\"regions\":[],\"regions_id\":[],\"is_ai\":false,\"isPraise\":true}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "本页无收藏（data=[] 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/collect/article",
			name = "心愿单列表",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getArticleFavList(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		int page = parseArticleFavListPage(request.getParameter("page"));
		int pageSize = parseArticleFavListPageSize(request.getParameter("pageSize"));
		String requestLang = RequestLangTag.current(langueProperties);
		Object body =
				memberArticleFavListService.getArticleFavList(
						companyId, userId, page, pageSize, requestLang);
		return ApiResult.ok(body);
	}

	@Operation(
			summary = "心愿单总数",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**无 query/body 入参**。member_article_fav 按 company_id+user_id 计数（null → 0）。"
							+ "**成功 data 恒 1 键 {total_count}（Long）**。只读，无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.members.articlefav.num")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={total_count}（无收藏 0）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontArticleFavNumSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有收藏",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无收藏",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/collect/article/num",
			name = "心愿单总数",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getArticleFavNum(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		long total = memberArticleFavGetNumService.getArticleFavNum(companyId, userId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("total_count", Long.valueOf(total));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "心愿单查询",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "**query article_id 参数缺失 → 直接 data=[]（先于鉴权合并判定）**。"
							+ "鉴权合并：全部 query 铺底 → 拦截器 company_id 属性覆写 → claims putAll 覆写；缺 user_id/company_id 键或值空白/非 Long/≤0 → 嵌入 422 获取用户信息失败。"
							+ "语言：query country_code 优先，其次 Accept-Language（仅影响文章字段语言切片）。"
							+ "**data 双形态**：article_id 非 Long/≤0、收藏未命中、文章已删除 → data=[]（空数组）；"
							+ "命中 → 文章详情行 24 固定键（**content 为解码正文**，无运营账号回填/bring 附加键/isPraise）+ 8 个 *_lang 条件键（请求语言有译文才出现）。"
							+ "只读（DB），无副作用。",
			operationId = "h5app.wxapp.members.articlefav.info",
			parameters = {
				@Parameter(name = "article_id", in = ParameterIn.QUERY, required = false,
						description = "文章 ID（Long 数字串且 >0；**参数缺失/非法/≤0 → data=[] 不报错**）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
						description = "语言标签（优先于 Accept-Language；支持 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU，非法回落默认 zh-CN；仅影响文章语言切片）",
						schema = @Schema(type = "string"), example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：命中 → data=文章详情行（24 固定键 + 8 *_lang 条件键；example 节选，完整键集见 MembersFrontArticleFavInfoRow）；"
								+ "缺失/非法/未收藏/文章删除 → data=[]；鉴权合并失败 → {data:{message:获取用户信息失败,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontArticleFavInfoSuccessEnvelopeDoc.class,
													MembersFrontArticleFavInfoBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选真实键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"article_id\":1,\"company_id\":1,\"title\":\"示例文章\",\"summary\":\"\",\"content\":\"\","
															+ "\"sort\":0,\"image_url\":\"\",\"share_image_url\":\"\",\"created\":1700000000,\"updated\":1700000000,\"author\":\"\",\"operator_id\":1,"
															+ "\"release_status\":true,\"release_time\":1700000000,\"article_type\":\"general\",\"distributor_id\":0,\"head_portrait\":\"\","
															+ "\"province\":\"\",\"city\":\"\",\"area\":\"\",\"regions\":[],\"regions_id\":[],\"category_id\":1,\"is_ai\":false}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "参数缺失/未收藏/文章删除（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "鉴权合并失败（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"获取用户信息失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/collect/article/info",
			name = "心愿单查询",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getArticleFavInfo(@Parameter(hidden = true) HttpServletRequest request) {
		if (request.getParameter("article_id") == null) {
			return ApiResult.ok(Collections.emptyList());
		}
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		Map<String, Object> merged = new LinkedHashMap<>();
		Enumeration<String> names = request.getParameterNames();
		while (names.hasMoreElements()) {
			String name = names.nextElement();
			merged.put(name, request.getParameter(name));
		}
		if (request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID) != null) {
			merged.put("company_id", request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		merged.putAll(claims);
		if (!merged.containsKey("user_id") || !merged.containsKey("company_id")) {
			throw new ResourceException("获取用户信息失败");
		}
		long userId = parseMergedAuthBusinessIdForArticleFav(merged, "user_id");
		long companyId = parseMergedAuthBusinessIdForArticleFav(merged, "company_id");
		String requestLang = RequestLangTag.current(langueProperties);
		Object body =
				memberArticleFavGetInfoService.getArticleFavInfo(
						companyId, userId, request.getParameter("article_id"), requestLang);
		return ApiResult.ok(body);
	}

	@Operation(
			summary = "收藏店铺",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**唯一入参 path distributor_id**（无 body/query）：trim 后空白 → 嵌入 422 没有选择收藏的店铺；非 Long 数字串 → 嵌入 422 店铺信息有误。"
							+ "**校验店铺存在性**：distribution_distributor 主键查询（**不按 company 过滤、不校验 is_valid**），未命中 → 嵌入 422 店铺信息有误。"
							+ "**幂等**：已收藏（company_id+user_id+distributor_id 命中）返回既有行；未收藏插入 member_distribution_fav。"
							+ "**成功 data=收藏行恒 5 键（fav_id/company_id/user_id/distributor_id/created）**。"
							+ "副作用：member_distribution_fav 插入（仅首次）；无异步/第三方。",
			operationId = "h5app.wxapp.members.distributionfav.add",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.PATH, required = true,
						description = "店铺 ID（Long 数字串；空白 → 422 没有选择收藏的店铺；非数字/店铺不存在 → 422 店铺信息有误）",
						schema = @Schema(type = "string"), example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data=收藏行 5 键（幂等，已收藏返回既有行）；"
								+ "path/店铺非法 → {data:{message:没有选择收藏的店铺|店铺信息有误,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontDistributionFavAddSuccessEnvelopeDoc.class,
													MembersFrontDistributionFavAddBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "收藏成功（或已收藏幂等返回）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"fav_id\":1,\"company_id\":1,\"user_id\":99,\"distributor_id\":1,\"created\":1700000000}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "店铺不存在/非数字（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@PostMapping(
			value = "/wxapp/member/collect/distribution/{distributor_id}",
			name = "收藏店铺",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> addDistributionFav(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("distributor_id") String distributorId) {
		String raw = distributorId == null ? "" : distributorId.trim();
		if (raw.isEmpty()) {
			throw new ResourceException("没有选择收藏的店铺");
		}
		long parsedDistributorId;
		try {
			parsedDistributorId = Long.parseLong(raw);
		} catch (NumberFormatException e) {
			throw new ResourceException("店铺信息有误");
		}

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);

		Map<String, Object> data =
				memberDistributionFavAddService.addDistributionFav(companyId, userId, parsedDistributorId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "取消收藏店铺",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**入参特例（不走 merge）**：仅读 distributor_id 一键——body 含该键即用 body 值（null/空白也占用不回退），否则回退 query distributor_id。"
							+ "校验：null/空白串/空数组 → 嵌入 422 删除收藏店铺出错.（构造携带 errors.distributor_id=[validation.required]，**全局 DINGO_400 路径不展开 errors**）；"
							+ "单元素数组/Collection 解包 ≤8 层；多元素/Map/布尔/0 值 → 嵌入 422 参数有误；数字/数字串 → Long（负数放行）；**非数字串原样作 SQL 等值参数**（不命中仍成功）。"
							+ "按 company_id+user_id+distributor_id 等值删除 member_distribution_fav（**幂等**，0 行命中不报错）。"
							+ "**成功恒 data={status:true}**；失败全部嵌入 422（无嵌入 400 分支）。副作用：member_distribution_fav 删除；无异步/第三方。",
			operationId = "h5app.wxapp.members.distributionfav.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 回退 query distributor_id；恒 1 键）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontDistributionFavDeleteBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body",
														summary = "店铺 ID",
														value = "{\"distributor_id\":\"1\"}"),
												@ExampleObject(
														name = "body-array",
														summary = "单元素数组（逐层解包）",
														value = "{\"distributor_id\":[1]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 data={status:true}（幂等）；必填缺失 → {data:{message:删除收藏店铺出错.,status_code:422}}（errors 不透出）；"
								+ "形态/0 值非法 → {data:{message:参数有误,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontDistributionFavDeleteSuccessEnvelopeDoc.class,
													MembersFrontDistributionFavDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（幂等）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-fail-422-required",
											summary = "distributor_id 缺失（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"删除收藏店铺出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-fail-422-invalid",
											summary = "形态/0 值非法（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"参数有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@DeleteMapping(
			value = "/wxapp/member/collect/distribution",
			name = "取消收藏店铺",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> deleteDistributionFav(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> b = body == null ? Collections.emptyMap() : body;
		Object v = b.containsKey("distributor_id") ? b.get("distributor_id") : request.getParameter("distributor_id");
		if (isDistributorIdRequiredFailure(v)) {
			throw new BadRequestException(
					"删除收藏店铺出错.",
					Map.of("distributor_id", List.of("validation.required")),
					422);
		}
		Object distributorIdForEq = resolveDistributorIdForDeleteDistributionFav(v);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		memberDistributionFavRemoveService.deleteDistributionFav(companyId, userId, distributorIdForEq);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "收藏店铺列表",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "鉴权合并（同心愿单查询）：全部 query 铺底 → 拦截器 company_id 属性覆写 → claims putAll 覆写；缺 user_id/company_id 键或值 null/空白/非 Long/≤0 → 嵌入 422 获取用户信息失败。"
							+ "query page（缺省/非法/<1 → 1）、pageSize（缺省/非法/<1 → **100**，无上限）作用于收藏表分页（fav_id 倒序取本页 ids）。"
							+ "**data 三形态**：本页无收藏 → data=[]；收藏存在但有效店未命中 → {total_count:收藏总数,list:[]}；"
							+ "命中 → {total_count:有效店数,list}——店铺按本页 ids 顺序输出（仅 is_valid=true），行=formatStoreRow 79 键 + fav_num（全租户被收藏次数）= 80 键；"
							+ "**mobile/contact/phone 加密原样未解密；无 *_lang 语言键**（requestLang 传入但 port 未使用）。"
							+ "只读（DB + Redis 自配送配置），无副作用。",
			operationId = "h5app.wxapp.members.distributionfav.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
						description = "收藏分页页码（整数字符串；缺省/非法/<1 → 1）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
						description = "收藏分页每页条数（整数字符串；缺省/非法/<1 → 100；无上限）",
						schema = @Schema(type = "string", defaultValue = "100"), example = "100")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：命中 → data={total_count:有效店数,list}（行 80 键；example 节选，完整键集见 MembersFrontDistributionFavRow）；"
								+ "本页无收藏 → data=[]；有效店未命中 → {total_count:收藏总数,list:[]}；鉴权合并失败 → {data:{message:获取用户信息失败,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontDistributionFavListSuccessEnvelopeDoc.class,
													MembersFrontArticleFavInfoBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选真实键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"distributor_id\":1,\"shop_id\":0,\"is_distributor\":false,\"company_id\":1,"
															+ "\"name\":\"张三店铺\",\"is_valid\":\"true\",\"province\":\"上海市\",\"city\":\"上海市\",\"area\":\"浦东新区\",\"address\":\"世纪大道100号\","
															+ "\"store_address\":\"上海市浦东新区世纪大道100号\",\"store_name\":\"张三店铺\",\"phone\":\"\",\"rate\":\"\",\"distance_show\":\"\",\"distance_unit\":\"\","
															+ "\"selfDeliveryRule\":{\"is_open\":false,\"min_amount\":0,\"freight_fee\":0,\"rule\":[{\"selected\":false,\"full\":0,\"freight_fee\":0},{\"selected\":false,\"full\":0,\"freight_fee\":0}]},"
															+ "\"fav_num\":1}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "本页无收藏（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "success-shop-missing",
											summary = "收藏存在但有效店未命中（total_count=收藏总数）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":[]}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "鉴权合并失败（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"获取用户信息失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/collect/distribution",
			name = "收藏店铺列表",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getDistributionFavList(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> merged = new LinkedHashMap<>();
		Enumeration<String> names = request.getParameterNames();
		while (names.hasMoreElements()) {
			String name = names.nextElement();
			merged.put(name, request.getParameter(name));
		}
		if (request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID) != null) {
			merged.put("company_id", request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		merged.putAll(readH5AuthClaimsMap(request));
		if (!merged.containsKey("user_id") || !merged.containsKey("company_id")) {
			throw new ResourceException("获取用户信息失败");
		}
		if (merged.get("user_id") == null || merged.get("company_id") == null) {
			throw new ResourceException("获取用户信息失败");
		}
		long userId = parseMergedAuthBusinessIdForArticleFav(merged, "user_id");
		long companyId = parseMergedAuthBusinessIdForArticleFav(merged, "company_id");
		int page = parseDistributionFavListPage(request.getParameter("page"));
		int pageSize = parseDistributionFavListPageSize(request.getParameter("pageSize"));
		String requestLang = RequestLangTag.current(langueProperties);
		Object body =
				memberDistributionFavListService.getDistributionFavList(
						companyId, userId, page, pageSize, requestLang);
		return ApiResult.ok(body);
	}

	@Operation(
			summary = "收藏店铺数",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "company_id（属性→claims 回退，全缺 → 401）。"
							+ "**双分支**：query distributor_id 有效（trim 非空且非\"0\"）→ 按 company_id+distributor_id 计数"
							+ "（该店铺**全租户被收藏次数**，不要求 user_id；非 Long → total_count=0 不报错）；"
							+ "否则 → 按 company_id+user_id 当前用户收藏总数（claims.user_id 缺失/非法 → 401）。"
							+ "**成功 data 恒 1 键 {total_count}（Long）**。只读，无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.members.distributionfav.num",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID（有效值 → 该店铺全租户被收藏次数分支；缺失/空白/\"0\" → 当前用户收藏总数分支；非数字 → 0）",
						schema = @Schema(type = "string"), example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={total_count}（双分支语义见 description；无记录 0）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontDistributionFavNumSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-user",
											summary = "当前用户收藏总数（无 distributor_id）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1}}"),
									@ExampleObject(
											name = "success-shop",
											summary = "店铺被收藏次数（distributor_id=1）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":5}}"),
									@ExampleObject(
											name = "success-zero",
											summary = "无记录/非数字 distributor_id",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写；company_id 解析失败；或用户分支 claims.user_id 缺失/非法（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/collect/distribution/num",
			name = "收藏店铺数",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getDistributionFavNum(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long total;
		if (isEffectiveDistributorIdQueryParam(distributorId)) {
			String t = distributorId.trim();
			try {
				long distId = Long.parseLong(t);
				total =
						memberDistributionFavGetNumService.getDistributionFavNum(
								companyId, 0L, Long.valueOf(distId));
			} catch (NumberFormatException e) {
				total = 0L;
			}
		} else {
			long userId = resolveUserId(claims);
			total = memberDistributionFavGetNumService.getDistributionFavNum(companyId, userId, null);
		}
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("total_count", Long.valueOf(total));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "是否收藏店铺",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "**软失败恒 200 data={is_fav:false}**：query distributor_id 缺失/空白/非 Long；claims.user_id 空值形态"
							+ "（null/false/0/空串/\"0\"/空集合/空 Map/空数组）或非数字串——均不报错。"
							+ "company_id（属性→claims 回退，全缺 → 真实 401）。"
							+ "member_distribution_fav 按 company_id+user_id+distributor_id LIMIT 1 存在性判定。"
							+ "**成功 data 恒 1 键 {is_fav}（Boolean）**。只读，无副作用；无嵌入失败分支。",
			operationId = "h5app.wxapp.members.distributionfav.check",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID（Long 数字串；缺失/空白/非数字 → 200 is_fav=false 不报错）",
						schema = @Schema(type = "string"), example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 {is_fav}：true=已收藏；false=未收藏或软失败（参数缺失/非法、匿名 user_id）。无嵌入失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontDistributionFavCheckSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-fav",
											summary = "已收藏",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_fav\":true}}"),
									@ExampleObject(
											name = "success-not-fav",
											summary = "未收藏/软失败（参数缺失/非法、匿名）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_fav\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或 company_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/collect/distribution/check",
			name = "是否收藏店铺",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> checkDistributionFav(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId) {
		String rawDist = distributorId == null ? "" : distributorId.trim();
		if (rawDist.isEmpty()) {
			return softFalseIsFav();
		}
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		if (isEmptyUserIdForDistributionFavCheck(claims.get("user_id"))) {
			return softFalseIsFav();
		}
		long distId;
		try {
			distId = Long.parseLong(rawDist);
		} catch (NumberFormatException e) {
			return softFalseIsFav();
		}
		long userId;
		Object rawUser = claims.get("user_id");
		if (rawUser instanceof Number n) {
			userId = n.longValue();
		} else if (rawUser instanceof String s) {
			try {
				userId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				return softFalseIsFav();
			}
		} else {
			return softFalseIsFav();
		}
		long companyId = resolveCompanyId(request, claims);
		boolean fav =
				memberDistributionFavCheckService.checkDistributionFav(companyId, userId, distId);
		return ApiResult.ok(isFavResponseBody(fav));
	}

	@Operation(
			summary = "缺货订阅",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "path item_id：空白 → 嵌入 400 商品ID不能为空；非 ^[1-9]\\d*$ → 400 商品ID格式不正确；"
							+ "query distributor_id 缺省 0（空白/负数归 0；非整数 → 400 分销商ID格式不正确）。"
							+ "open_id/wxa_appid 取 claims；claims.alipay_user_id 非空 → source=alipay 且 openId=alipay_user_id，否则 wechat。"
							+ "**切换语义**：已订阅（subscribe_notice sub_type=goods/sub_status=NO 行）→ 删除取消（不校验商品）；"
							+ "未订阅 → items 主键校验（未命中 → 嵌入 422 商品不存在）后插入（remarks=多语言商品名快照）；Redis 到货通知 hash 同步切换。"
							+ "**data 双形态**：订阅后 → 3 键 {user_id,item_id,item_name}（全 String）；取消后 → data=[]。"
							+ "副作用：subscribe_notice 插入/删除；Redis hash 写入（{open_id,wxa_appid} JSON）/删除。",
			operationId = "h5app.wxapp.members.items.subscribe",
			parameters = {
				@Parameter(name = "item_id", in = ParameterIn.PATH, required = true,
						description = "商品 SKU ID（^[1-9]\\d*$；空白/格式错 → 400）",
						schema = @Schema(type = "string"), example = "101"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID（缺省 0；空白/负数归 0；非整数 → 400 分销商ID格式不正确）",
						schema = @Schema(type = "string", defaultValue = "0"), example = "0"),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
						description = "语言标签（优先于 Accept-Language；决定商品名快照语言）",
						schema = @Schema(type = "string"), example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 多形态：订阅后 data=3 键对象（全 String）；取消后 data=[]；"
								+ "参数错 → {data:{message,status_code:400}}；商品未命中 → {data:{message:商品不存在,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontItemsSubscribeSuccessEnvelopeDoc.class,
													MembersFrontItemsSubscribeBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-subscribed",
											summary = "订阅成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":\"99\",\"item_id\":\"101\",\"item_name\":\"口罩\"}}"),
									@ExampleObject(
											name = "success-cancelled",
											summary = "取消订阅（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "商品不存在（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@PostMapping(
			value = "/wxapp/member/subscribe/item/{item_id}",
			name = "缺货订阅",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> itemsSubscribe(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("item_id") String itemId,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", defaultValue = "0") String distributorIdParam) {
		long parsedItemId = parseSubscribeItemId(itemId);
		int distributorId = parseDistributorIdParam(distributorIdParam);

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);

		String openId = Objects.toString(claims.get("open_id"), "").trim();
		Object wxaAppid = claims.get("wxapp_appid");
		String source = "wechat";
		if (StringUtils.hasText(String.valueOf(claims.getOrDefault("alipay_user_id", "")).trim())) {
			openId = String.valueOf(claims.get("alipay_user_id")).trim();
			source = "alipay";
		}

		String acceptLanguage = RequestLangTag.current(langueProperties);
		Object data =
				wxappGoodsArrivalNoticeSubscribeService.itemsSubscribe(
						companyId,
						userId,
						openId,
						wxaAppid,
						source,
						distributorId,
						parsedItemId,
						acceptLanguage);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "绑定导购",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，缺失/非法 → 401，GlobalExceptionHandler 固定文案不透出原文案）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin；**方法仅读 work_userid 一键**（trimToNull）；unionid/mobile 取自 claims（缺省空串），body 传无效。"
							+ "**流程**：work_userid 空 → 嵌入 422 导购员工编号不能为空；按 company_id+work_userid 查有效导购（shopping_guide/is_valid=true），未命中或 salesperson_id 非法 → **200 软失败 data={status:false,msg:导购不存在}**；"
							+ "已有 is_bind=true 绑定行 → 软失败 已与当前导购员绑定；同导购历史行 → is_bind 置 true（更新 0 行 → 嵌入 422 未查询到更新数据）；无行 → 插入 work_wechat_rel（is_bind=true、is_friend=false、bound_time=now）。"
							+ "**成功 data={status:true}（1 键）；软失败 data={status:false,msg}（2 键，仍 200）**。"
							+ "副作用：work_wechat_rel 写库；job:194 异步 Redis slow 队列（payload company_id/unionid/work_userid/customer_type=2/mobile/user_id；消费侧营销中心导购绑定 + 数云 CRM 会员同步，失败仅告警）。",
			operationId = "h5app.wxapp.members.bindsalesperson",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "绑定入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → work_userid 缺 → 嵌入 422；恒 1 键）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontBindSalespersonBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															summary = "导购企微员工编号",
															value = "{\"work_userid\":\"ZhangSan\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 data={status:true}；软失败 data={status:false,msg:导购不存在|已与当前导购员绑定}；"
								+ "ResourceException → {data:{message,status_code:422}}（导购员工编号不能为空 / 未查询到更新数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontBindSalespersonSuccessEnvelopeDoc.class,
													MembersFrontBindSalespersonBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "绑定成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "soft-fail",
											summary = "软失败（导购不存在；另文案：已与当前导购员绑定）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"msg\":\"导购不存在\"}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "业务失败（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"导购员工编号不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@PostMapping(
			value = "/wxapp/member/subscribe/presale/{goods_id}",
			name = "预售开售订阅",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> presaleSubscribe(
			HttpServletRequest request, @PathVariable("goods_id") String goodsId) {
		long parsedGoodsId = parseSubscribeItemId(goodsId);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		String openId = Objects.toString(claims.get("open_id"), "").trim();
		Object wxaAppid = claims.get("wxapp_appid");
		String source = "wechat";
		if (StringUtils.hasText(String.valueOf(claims.getOrDefault("alipay_user_id", "")).trim())) {
			openId = String.valueOf(claims.get("alipay_user_id")).trim();
			source = "alipay";
		}
		Object data =
				wxappPresaleStartNoticeSubscribeService.goodsSubscribe(
						companyId,
						userId,
						openId,
						wxaAppid,
						source,
						parsedGoodsId,
						RequestLangTag.current(langueProperties));
		return ApiResult.ok(data);
	}

	@PostMapping(
			value = "/wxapp/member/bindSalesperson",
			name = "绑定导购",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> bindSalesperson(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		String workUserid = trimToNull(merged.get("work_userid"));
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		String unionid = Objects.toString(claims.get("unionid"), "").trim();
		String mobile = Objects.toString(claims.get("mobile"), "").trim();
		return ApiResult.ok(wxappBindSalespersonService.bindSalesperson(companyId, userId, unionid, mobile, workUserid));
	}

	@Operation(
			summary = "导购UV",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）；unionid 取自 claims（缺省空串）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin；**仅读 work_userid 一键**"
							+ "（缺失 → 嵌入 422 导购员工编号不能为空）。"
							+ "营销中心签名 POST salesperson.unique.visito（payload gu_user_id=work_userid/unionid）；"
							+ "**第三方失败（配置缺失/网络/非 200）静默吞掉，不影响响应**。"
							+ "**成功恒 data={status:true}**。副作用：第三方营销中心同步调用；无写库/异步。",
			operationId = "h5app.wxapp.members.salesperson.uv",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "上报入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → work_userid 缺 → 422；恒 1 键）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontSalespersonUvBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															summary = "导购企微员工编号",
															value = "{\"work_userid\":\"ZhangSan\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功恒 data={status:true}（第三方失败静默）；work_userid 缺失 → {data:{message:导购员工编号不能为空,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontSalespersonUvSuccessEnvelopeDoc.class,
													MembersFrontSalespersonUvBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "上报成功（或第三方失败静默）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "work_userid 缺失（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"导购员工编号不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或 company_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；第三方异常已吞掉，此形态罕见。",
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
			value = "/wxapp/member/salesperson/uniquevisito",
			name = "导购UV",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> salespersonUniqueVisito(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		String workUserid = trimToNull(merged.get("work_userid"));
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String unionid = Objects.toString(claims.get("unionid"), "").trim();
		if (workUserid == null) {
			throw new ResourceException("导购员工编号不能为空");
		}
		wxappSalespersonUniqueVisitoService.salespersonUniqueVisito(companyId, workUserid, unionid);
		return ApiResult.ok(Map.of("status", true));
	}

	@Operation(
			summary = "会员注销",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 属性→claims 回退，user_id claims；任一 ≤0 或手机号（claims.mobile → 会员表解密回退）全空 → UnauthorizedException「未登录」→ 真实 401 固定文案。"
							+ "@FlexibleBody Map：query 铺底 → body 覆盖 → Origin 覆写 origin；**仅读取 is_delete**（有效值=非空非 0）。"
							+ "**三分支（均 HTTP 200）**：①会员查无/存在未完成普通订单 → {status:false,msg:member_logout_config.title 或默认「订单完成之前，无法注销会员。如有疑问，请联系客服」}；"
							+ "②可注销且 is_delete 未确认 → {status:true,msg:脱敏手机号 138****0000}（**预检不删除**）；"
							+ "③is_delete 确认 → 注销事务 → {status:true,msg:注销成功}。"
							+ "注销事务副作用（@Transactional）：开放平台/数云**第三方解绑** → DELETE wechat_users（unionid）/members_associations/"
							+ "members_address/members_info/members + 新客标签回收 + 禁用分销员 + 删除付费会员关联 + INSERT 注销记录（手机号固定加密）；"
							+ "内部异常统一转嵌入 422 注销失败（Resource 原文透传）。",
			operationId = "h5app.wxapp.members.member.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "注销入参（@FlexibleBody；仅 is_delete 确认开关；缺失=预检模式）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontMemberDeleteBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-confirm",
														summary = "确认注销",
														value = "{\"is_delete\":1}"),
												@ExampleObject(
														name = "body-precheck",
														summary = "预检（空 body 或 is_delete 缺省）",
														value = "{}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：阻止 {status:false,msg:阻止文案}；预检 {status:true,msg:脱敏手机号}；成功 {status:true,msg:注销成功}；"
								+ "事务失败 → {data:{message:注销失败,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontMemberDeleteSuccessEnvelopeDoc.class,
													MembersFrontMemberDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "注销成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"msg\":\"注销成功\"}}"),
									@ExampleObject(
											name = "precheck",
											summary = "预检（脱敏手机号，不删除）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"msg\":\"138****0000\"}}"),
									@ExampleObject(
											name = "blocked",
											summary = "未完成订单阻止（默认文案）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"msg\":\"订单完成之前，无法注销会员。如有疑问，请联系客服\"}}"),
									@ExampleObject(
											name = "fail-tx",
											summary = "事务失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"注销失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company/user_id/手机号缺陷（「未登录」固定文案化）"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；事务外异常走此形态（事务内已转 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/wxapp/member", name = "会员注销", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> deleteMember(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		long companyId = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		if (companyId <= 0L) {
			companyId = parsePositiveLongOrZero(readH5AuthClaimsMap(request).get("company_id"));
		}
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parsePositiveLongOrZero(claims.get("user_id"));
		String mobile = Objects.toString(claims.get("mobile"), "").trim();
		if (companyId <= 0L || userId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		if (!StringUtils.hasText(mobile)) {
			mobile = memberAccountService.resolvePlainMobileForMember(companyId, userId).trim();
		}
		if (!StringUtils.hasText(mobile)) {
			throw new UnauthorizedException("未登录");
		}
		String protocolLang = RequestLangTag.current(langueProperties);
		boolean isDeleteConfirmed = ValuePresence.hasEffectiveValue(merged.get("is_delete"));
		Map<String, Object> data =
				wxappMemberDeleteMemberService.deleteMember(
						companyId, userId, mobile, isDeleteConfirmed, protocolLang);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "发票列表",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "query page（键缺省 1；显式空白/非法 → 0）、pageSize（键缺省 20；显式空白/非法/≤0 → **0=不分页全量**）。"
							+ "members_invoices 按 company_id+user_id 过滤，**is_def 倒序+created 倒序**（默认发票排前）。"
							+ "**成功 data 恒 {total_count,list}**；行 13 键（MembersFrontInvoiceRow 复用）。只读，无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.members.invoice.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
						description = "页码（键缺省 1；显式空白/非数字 → 0）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
						description = "每页条数（键缺省 20；显式空白/非法/≤0 → 0=不分页返回全量）",
						schema = @Schema(type = "string", defaultValue = "20"), example = "20")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={total_count,list}（行 13 键，默认发票排前；无记录 0/[]）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontInvoiceListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选真实键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"invoices_id\":1,\"company_id\":1,\"user_id\":99,\"invoices_type\":\"personal\","
															+ "\"name\":\"张三\",\"telephone\":null,\"tax_number\":null,\"business_address\":null,\"bank\":null,\"bank_account\":null,\"is_def\":1,\"created\":1700000000,\"updated\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无发票",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；如显式非法 page=0 致负 offset DB 异常。",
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
			value = "/wxapp/member/invoicelist",
			name = "发票列表",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getInvoiceList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageParam,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeParam) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		int page = parseAddressListPageParam(request);
		int pageSize = parseAddressListPageSizeParam(request);
		return ApiResult.ok(memberInvoiceListService.getInvoiceList(companyId, userId, page, pageSize));
	}

	@Operation(
			summary = "添加发票",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**入参特例（不走 merge，仅读 body）**：invoices_type 枚举 personal/corporate（其他 → 422 请选择抬头类型）；name 必填；"
							+ "corporate 时 telephone/tax_number/business_address/bank/bank_account 全必填（telephone **无格式校验**）；"
							+ "is_def 归一 Boolean/0/1/\"0\"/\"1\"（其他 → 422 默认地址开启错误）。"
							+ "**首张发票强制 is_def=1；置 1 时旧默认全部清 0（事务内）**。"
							+ "**成功 data=发票行恒 13 键（is_def 输出 Integer 0/1）**。副作用：members_invoices 插入/旧默认更新；无异步/第三方。",
			operationId = "h5app.wxapp.members.invoice.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "添加发票入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → invoices_type 缺 → 422；仅读 body，query 不参与）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontInvoiceCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-personal",
														summary = "个人抬头",
														value = "{\"invoices_type\":\"personal\",\"name\":\"张三\",\"is_def\":\"1\"}"),
												@ExampleObject(
														name = "body-corporate",
														summary = "企业抬头（5 键全必填）",
														value = "{\"invoices_type\":\"corporate\",\"name\":\"某某公司\",\"telephone\":\"13800000000\",\"tax_number\":\"91310000MA1FL0000X\","
																+ "\"business_address\":\"世纪大道100号\",\"bank\":\"某某银行\",\"bank_account\":\"6222000000000000\",\"is_def\":1}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data=发票行 13 键；校验失败 → {data:{message,status_code:422}}"
								+ "（请选择抬头类型/请填写发票抬头/请填写正确的手机号/请填写税号/请填写详细地址/请填写银行/请填写银行账号/默认地址开启错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontInvoiceCreateSuccessEnvelopeDoc.class,
													MembersFrontInvoiceCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（首张强制默认）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"invoices_id\":1,\"company_id\":1,\"user_id\":99,\"invoices_type\":\"personal\",\"name\":\"张三\","
															+ "\"telephone\":null,\"tax_number\":null,\"business_address\":null,\"bank\":null,\"bank_account\":null,\"is_def\":1,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "抬头类型缺失（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择抬头类型\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@PostMapping(
			value = "/wxapp/member/invoice",
			name = "添加发票",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> createInvoice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> b = body == null ? Collections.emptyMap() : body;

		String invoicesType = trimToNull(b.get("invoices_type"));
		if (!"personal".equals(invoicesType) && !"corporate".equals(invoicesType)) {
			throw new ResourceException("请选择抬头类型");
		}

		String name = trimToNull(b.get("name"));
		if (name == null) {
			throw new ResourceException("请填写发票抬头");
		}

		String telephoneOrNull = trimToNull(b.get("telephone"));
		String taxNumberOrNull = trimToNull(b.get("tax_number"));
		String businessAddressOrNull = trimToNull(b.get("business_address"));
		String bankOrNull = trimToNull(b.get("bank"));
		String bankAccountOrNull = trimToNull(b.get("bank_account"));

		if ("corporate".equals(invoicesType)) {
			if (telephoneOrNull == null) {
				throw new ResourceException("请填写正确的手机号");
			}
			if (taxNumberOrNull == null) {
				throw new ResourceException("请填写税号");
			}
			if (businessAddressOrNull == null) {
				throw new ResourceException("请填写详细地址");
			}
			if (bankOrNull == null) {
				throw new ResourceException("请填写银行");
			}
			if (bankAccountOrNull == null) {
				throw new ResourceException("请填写银行账号");
			}
		}

		int isDef = resolveIsDefNormalized01(b);

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);

		Map<String, Object> result =
				memberInvoiceCreateService.createInvoice(
						companyId,
						userId,
						invoicesType,
						name,
						telephoneOrNull,
						taxNumberOrNull,
						businessAddressOrNull,
						bankOrNull,
						bankAccountOrNull,
						isDef);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "修改发票",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "path invoice_id：BigDecimal 整数校验（null/空白/小数/<1/非数字/溢出 → 422 缺少发票信息id）。"
							+ "**入参特例（不走 merge，仅读 body）**：invoices_type/name 必填；corporate 5 键全必填全覆盖；"
							+ "**personal 5 键 containsKey 才更新（可显式 null 清空，未传保持原值）**；is_def containsKey 且非 null 才处理。"
							+ "**is_def 宽松等于 1（true/1/1.0/\"1\"/\"1.0\"）→ 先清当前用户全部默认（含本行，事务内）再置本行**；非 0/1 归一形态 → 422 默认地址开启错误。"
							+ "行不存在/更新 0 行/重读为空 → 422 未查询到更新数据。"
							+ "**成功 data=更新后发票行 13 键（selectById 重读）**。副作用：members_invoices 更新（updated=now）；无异步/第三方。",
			operationId = "h5app.wxapp.members.invoice.update",
			parameters = {
				@Parameter(name = "invoice_id", in = ParameterIn.PATH, required = true,
						description = "发票 ID（正整数；小数/<1/非数字 → 422 缺少发票信息id）",
						schema = @Schema(type = "string"), example = "1")
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "修改入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → invoices_type 缺 → 422；仅读 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontInvoiceUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-personal-partial",
														summary = "个人抬头部分更新（未传键保持原值）",
														value = "{\"invoices_type\":\"personal\",\"name\":\"李四\"}"),
												@ExampleObject(
														name = "body-corporate",
														summary = "企业抬头全覆盖 + 置默认",
														value = "{\"invoices_type\":\"corporate\",\"name\":\"某某公司\",\"telephone\":\"13800000000\",\"tax_number\":\"91310000MA1FL0000X\","
																+ "\"business_address\":\"世纪大道100号\",\"bank\":\"某某银行\",\"bank_account\":\"6222000000000000\",\"is_def\":\"1\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data=更新后发票行 13 键；校验/更新失败 → {data:{message,status_code:422}}"
								+ "（缺少发票信息id/请选择抬头类型/请填写发票抬头/请填写正确的手机号/请填写税号/请填写详细地址/请填写银行/请填写银行账号/默认地址开启错误/未查询到更新数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontInvoiceUpdateSuccessEnvelopeDoc.class,
													MembersFrontInvoiceUpdateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（重读行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"invoices_id\":1,\"company_id\":1,\"user_id\":99,\"invoices_type\":\"personal\",\"name\":\"李四\","
															+ "\"telephone\":null,\"tax_number\":null,\"business_address\":null,\"bank\":null,\"bank_account\":null,\"is_def\":1,\"created\":1700000000,\"updated\":1700000001}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "行不存在（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@PutMapping(
			value = "/wxapp/member/invoice/{invoice_id}",
			name = "修改发票",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateInvoice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("invoice_id") String invoiceId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long invoicesId = parseInvoiceIdForUpdate(invoiceId);
		Map<String, Object> b = body == null ? Collections.emptyMap() : body;

		String invoicesType = trimToNull(b.get("invoices_type"));
		if (!"personal".equals(invoicesType) && !"corporate".equals(invoicesType)) {
			throw new ResourceException("请选择抬头类型");
		}

		String name = trimToNull(b.get("name"));
		if (name == null) {
			throw new ResourceException("请填写发票抬头");
		}

		String telephoneOrNull = trimToNull(b.get("telephone"));
		String taxNumberOrNull = trimToNull(b.get("tax_number"));
		String businessAddressOrNull = trimToNull(b.get("business_address"));
		String bankOrNull = trimToNull(b.get("bank"));
		String bankAccountOrNull = trimToNull(b.get("bank_account"));

		if ("corporate".equals(invoicesType)) {
			if (telephoneOrNull == null) {
				throw new ResourceException("请填写正确的手机号");
			}
			if (taxNumberOrNull == null) {
				throw new ResourceException("请填写税号");
			}
			if (businessAddressOrNull == null) {
				throw new ResourceException("请填写详细地址");
			}
			if (bankOrNull == null) {
				throw new ResourceException("请填写银行");
			}
			if (bankAccountOrNull == null) {
				throw new ResourceException("请填写银行账号");
			}
		}

		LinkedHashMap<String, Object> patchBase = new LinkedHashMap<>();
		patchBase.put("invoices_type", invoicesType);
		patchBase.put("name", name);
		if ("corporate".equals(invoicesType)) {
			patchBase.put("telephone", telephoneOrNull);
			patchBase.put("tax_number", taxNumberOrNull);
			patchBase.put("business_address", businessAddressOrNull);
			patchBase.put("bank", bankOrNull);
			patchBase.put("bank_account", bankAccountOrNull);
		} else {
			if (b.containsKey("telephone")) {
				patchBase.put("telephone", trimToNull(b.get("telephone")));
			}
			if (b.containsKey("tax_number")) {
				patchBase.put("tax_number", trimToNull(b.get("tax_number")));
			}
			if (b.containsKey("business_address")) {
				patchBase.put("business_address", trimToNull(b.get("business_address")));
			}
			if (b.containsKey("bank")) {
				patchBase.put("bank", trimToNull(b.get("bank")));
			}
			if (b.containsKey("bank_account")) {
				patchBase.put("bank_account", trimToNull(b.get("bank_account")));
			}
		}

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);

		Map<String, Object> result =
				memberInvoiceUpdateService.updateInvoice(companyId, userId, invoicesId, b, patchBase);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "发票详情",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**唯一入参 path invoice_id**：trim 空白/<1/非整数 → 嵌入 422 查询发票详情出错. + errors.invoices_id 三形态文案（Advice 展开）。"
							+ "按 invoices_id+company_id+user_id LIMIT 1 查询。"
							+ "**data 双形态**：命中 → 发票行 13 键（MembersFrontInvoiceRow，is_def Integer 0/1）；未命中 → data=[]（空数组，不报错）。"
							+ "只读，无副作用。",
			operationId = "h5app.wxapp.members.invoice.get",
			parameters = {
				@Parameter(name = "invoice_id", in = ParameterIn.PATH, required = true,
						description = "发票 ID（正整数字符串；空白/<1/非整数 → 422 + errors.invoices_id 三形态文案；未命中 → data=[]）",
						schema = @Schema(type = "string"), example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：命中 data=发票行 13 键；未命中 data=[]；path 非法 → "
								+ "{data:{message:查询发票详情出错.,status_code:422,errors:{invoices_id:[...]}}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontInvoiceGetSuccessEnvelopeDoc.class,
													MembersFrontInvoiceGetBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（13 键发票行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"invoices_id\":1,\"company_id\":1,\"user_id\":99,\"invoices_type\":\"personal\",\"name\":\"张三\","
															+ "\"telephone\":null,\"tax_number\":null,\"business_address\":null,\"bank\":null,\"bank_account\":null,\"is_def\":1,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未命中（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "path 非整数（HTTP 仍 200，嵌入 422 + errors）",
											value = "{\"data\":{\"message\":\"查询发票详情出错.\",\"status_code\":422,\"errors\":{\"invoices_id\":[\"invoices id 必须是整数。\"]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/invoice/{invoice_id}",
			name = "发票详情",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getInvoice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("invoice_id") String invoiceId) {
		String rawId = invoiceId == null ? "" : invoiceId.trim();
		if (rawId.isEmpty()) {
			throw new ResourceException(
					"查询发票详情出错.",
					Map.of("invoices_id", List.of("invoices id 不能为空。")));
		}

		long parsedInvoicesId;
		if (POSITIVE_ITEM_ID.matcher(rawId).matches()) {
			parsedInvoicesId = Long.parseLong(rawId);
		} else {
			try {
				long v = Long.parseLong(rawId);
				if (v < 1L) {
					throw new ResourceException(
							"查询发票详情出错.",
							Map.of("invoices_id", List.of("invoices id 必须大于等于 1。")));
				}
				throw new ResourceException(
						"查询发票详情出错.",
						Map.of("invoices_id", List.of("invoices id 必须是整数。")));
			} catch (NumberFormatException e) {
				throw new ResourceException(
						"查询发票详情出错.",
						Map.of("invoices_id", List.of("invoices id 必须是整数。")));
			}
		}

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		Map<String, Object> row =
				memberInvoiceGetService.getInvoice(companyId, userId, parsedInvoicesId);
		if (row == null) {
			return ApiResult.ok(Collections.emptyList());
		}
		return ApiResult.ok(row);
	}

	@Operation(
			summary = "删除发票",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）与 user_id（claims.user_id 必须 >0，否则 401，固定文案不透出）。"
							+ "**唯一入参 path invoice_id**（无 body/query）：trim 空白 → 422 errors.invoices_id=[invoices id 不能为空。]；"
							+ "<1 → [invoices id 必须大于等于 1。]；非数字/其他 → [invoices id 必须是整数。]（文案恒 删除发票信息出错.，**Advice 展开 errors**）。"
							+ "按 invoices_id+company_id+user_id 删除 members_invoices（**幂等**，0 行命中不报错）。"
							+ "**成功 data={status:true, invoices_id:path 原串 String}（恒 2 键）**。副作用：members_invoices 删除；无异步/第三方。",
			operationId = "h5app.wxapp.members.invoice.delete",
			parameters = {
				@Parameter(name = "invoice_id", in = ParameterIn.PATH, required = true,
						description = "发票 ID（正整数字符串；空白/<1/非整数 → 422 + errors.invoices_id 三形态文案）",
						schema = @Schema(type = "string"), example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data={status:true,invoices_id}（幂等）；path 非法 → "
								+ "{data:{message:删除发票信息出错.,status_code:422,errors:{invoices_id:[...]}}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontInvoiceDeleteSuccessEnvelopeDoc.class,
													MembersFrontInvoiceDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（幂等）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"invoices_id\":\"1\"}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "path 非整数（HTTP 仍 200，嵌入 422 + errors）",
											value = "{\"data\":{\"message\":\"删除发票信息出错.\",\"status_code\":422,\"errors\":{\"invoices_id\":[\"invoices id 必须是整数。\"]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或方法内 company_id/user_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
	@DeleteMapping(
			value = "/wxapp/member/invoice/{invoice_id}",
			name = "删除发票",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> deleteInvoice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("invoice_id") String invoiceId) {
		String rawId = invoiceId == null ? "" : invoiceId.trim();
		if (rawId.isEmpty()) {
			throw new ResourceException(
					"删除发票信息出错.",
					Map.of("invoices_id", List.of("invoices id 不能为空。")));
		}

		long parsedInvoicesId;
		if (POSITIVE_ITEM_ID.matcher(rawId).matches()) {
			parsedInvoicesId = Long.parseLong(rawId);
		} else {
			try {
				long v = Long.parseLong(rawId);
				if (v < 1L) {
					throw new ResourceException(
							"删除发票信息出错.",
							Map.of("invoices_id", List.of("invoices id 必须大于等于 1。")));
				}
				throw new ResourceException(
						"删除发票信息出错.",
						Map.of("invoices_id", List.of("invoices id 必须是整数。")));
			} catch (NumberFormatException e) {
				throw new ResourceException(
						"删除发票信息出错.",
						Map.of("invoices_id", List.of("invoices id 必须是整数。")));
			}
		}

		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = resolveUserId(claims);
		memberInvoiceDeleteService.deleteInvoice(companyId, userId, parsedInvoicesId);

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("status", Boolean.TRUE);
		body.put("invoices_id", rawId);
		return ApiResult.ok(body);
	}

	@Operation(
			summary = "注册会员",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；匿名可访问但拦截器须解析 company_id，失败直写真实 401 Dingo 401001）。"
							+ "@FlexibleBody Map：query 铺底 → body 覆盖 → Origin 覆写 → **company_id 拦截器属性覆写** → claims putIfAbsent 补 12 键；user_name→username 别名。"
							+ "必填：mobile（^1[3456789][0-9]{9}$）/user_type；h5 手机注册分支（api_from=h5app 且 auth_type≠wxapp）另必填 password/vcode"
							+ "（**服务端短信验证码校验分支已注释停用**，vcode 非空即过）；手机号被占用（非导入会员）→ 422。"
							+ "wxapp 分支：unionid/open_id 至少一且 wechat_users 命中（否则 422 请确认您的信息是否正确）；inviter 回退链 uid→puid→wechat_users.inviter_id。"
							+ "白名单开启且不在名单 → 422 whitelist_tips。"
							+ "**data 双形态**：h5 手机注册 → 注册后自动登录 {token:JWT 或 false}；其余 → 注册结果会员行 29 键。"
							+ "副作用（@Transactional）：INSERT/复用 members+members_info+wechat 关联；默认等级（缺 → 422 缺少默认等级）；随机会员卡号；密码 bcrypt；h5 分支签发 JWT。",
			operationId = "h5app.wxapp.members.member.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "注册入参（@FlexibleBody；36 键；mobile/user_type 必填，h5 分支另需 password/vcode）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontMemberCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-h5-phone",
														summary = "h5 手机号注册（注册后自动登录）",
														value = "{\"mobile\":\"13800000000\",\"user_type\":\"member\",\"password\":\"secret123\",\"vcode\":\"123456\"}"),
												@ExampleObject(
														name = "body-wxapp",
														summary = "微信标识注册",
														value = "{\"mobile\":\"13800000000\",\"user_type\":\"member\",\"auth_type\":\"wxapp\",\"unionid\":\"uABC\",\"open_id\":\"oABC\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：h5 注册成功 → data={token:JWT}；登录被拒 → data={token:false}；wxapp 等 → data=会员行 29 键（example 节选）；"
								+ "校验失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontMemberCreateSuccessEnvelopeDoc.class,
													MembersFrontMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-h5-token",
											summary = "h5 注册+自动登录",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"token\":\"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMDEifQ.sig\"}}"),
									@ExampleObject(
											name = "success-wxapp-row",
											summary = "wxapp 注册（会员行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":101,\"company_id\":38,\"grade_id\":1,"
															+ "\"mobile\":\"13800000000\",\"region_mobile\":null,\"user_card_code\":\"ABCD2345EFGH\","
															+ "\"inviter_id\":0,\"source_from\":\"default\",\"source_id\":\"0\",\"monitor_id\":\"0\","
															+ "\"created\":1780848000,\"updated\":1780848000,\"disabled\":false}}"),
									@ExampleObject(
											name = "fail-occupied",
											summary = "手机号被占用（嵌入 422）",
											value = "{\"data\":{\"message\":\"该手机号已被占用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号格式（嵌入 422）",
											value = "{\"data\":{\"message\":\"手机号格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-whitelist",
											summary = "白名单拦截（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录失败，手机号不在白名单内！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontNoAuth 拦截器公司解析全失败直写；unauthorized=true → Dingo）：{data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/wxapp/member",
			name = "注册会员",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> creatMember(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		long cid = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		merged.put("company_id", cid);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		mergeH5ClaimsIntoCreatMemberPayload(merged, claims);
		applyWxappIdentifiersFromH5ClaimsOnly(merged, claims);
		if (merged.containsKey("user_name") && !merged.containsKey("username")) {
			Object un = merged.get("user_name");
			if (un != null) {
				String t = String.valueOf(un).trim();
				if (StringUtils.hasText(t)) {
					merged.put("username", t);
				}
			}
		}
		return wxappMemberCreatMemberFacade.creatMember(merged);
	}

	@Operation(
			summary = "会员配置",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001）。"
							+ "company_id（属性→claims 回退，全缺 → 401 固定文案）；超 Integer 上限 → 嵌入 400 参数 company_id 错误。"
							+ "query is_edite_page：非空且非\"0\" → 真值（宽松字符串判定）；**非真值 → data=[]（空数组，不查配置）**。"
							+ "真值 → espier 会员信息字段配置（config_request_fields，module=会员信息、distributor_id=0、**仅 is_open=true**）："
							+ "**data=动态键 Map {key_name:entry13键}**（键集租户配置决定，如 birthday/sex/industry/habbit 及自定义 md5 键；entry 见 MembersFrontRegSettingEntry）。"
							+ "语言 country_code/Accept-Language 决定 label 多语言与 Redis 缓存语言段。"
							+ "Redis 60s 缓存+防击穿锁（30 次×50ms 重试，超时 → 空 Map）。"
							+ "**副作用：配置行数与默认不符时自动初始化默认字段（写库）；缓存重建写 Redis**。"
							+ "失败：validate_condition JSON 解析失败 → 嵌入 422 配置字段数据解析失败。",
			operationId = "h5app.wxapp.members.regsetting",
			parameters = {
				@Parameter(name = "is_edite_page", in = ParameterIn.QUERY, required = false,
						description = "编辑页标记（非空且非\"0\" → 返回配置 Map；缺省/空/\"0\" → data=[]）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
						description = "语言标签（优先于 Accept-Language；决定 label 多语言与缓存语言段）",
						schema = @Schema(type = "string"), example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：is_edite_page 真值 → data={key_name:entry13键} 动态键 Map（真实样例）；非真值 → data=[]；"
								+ "解析失败 → {data:{message:配置字段数据解析失败,status_code:422}}；company_id 超限 → {data:{message:参数 company_id 错误,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontRegSettingSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑页配置（动态键真实样例：birthday/habbit）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"birthday\":{\"name\":\"生日\",\"key\":\"birthday\",\"is_open\":true,\"is_required\":false,\"is_edit\":true,\"is_default\":true,"
															+ "\"element_type\":\"date\",\"field_type\":3,\"required_message\":\"\",\"validate_message\":\"\",\"range\":{\"start\":\"1900\",\"end\":\"2026\"},\"select\":[],\"checkbox\":[]},"
															+ "\"habbit\":{\"name\":\"爱好\",\"key\":\"habbit\",\"is_open\":true,\"is_required\":false,\"is_edit\":true,\"is_default\":true,"
															+ "\"element_type\":\"checkbox\",\"field_type\":5,\"required_message\":\"\",\"validate_message\":\"\",\"range\":[],\"select\":[],"
															+ "\"checkbox\":[{\"name\":\"运动\",\"ischecked\":false},{\"name\":\"阅读\",\"ischecked\":true}]}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "is_edite_page 非真值（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写（固定 Unable to authenticate user. / 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true)
	@GetMapping(
			value = "/wxapp/member/setting",
			name = "会员配置",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getRegSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "is_edite_page", required = false) String isEditePage) {
		boolean edited = parseH5IsEditePageTruthy(isEditePage);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyIdForUnauthorizedBody(request, claims);
		String acceptLanguage = RequestLangTag.current(langueProperties);
		Object data = wxappMemberRegSettingService.getRegSetting(companyId, edited, acceptLanguage);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "注册协议",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；匿名可访问但须解析 company_id）。"
							+ "公司解析链（FrontNoAuthInterceptor）：Bearer JWT 有效 → 直接用 claims.company_id（**不检查 disabled**，无效静默降级匿名链）→ "
							+ "query appid / header authorizer-appid（wx 前缀查微信授权表，否则支付宝小程序 port；查无 → 真实 401）→ "
							+ "固定系统公司配置（非 SaaS system-companys-id / SaaS 主租户）→ query company_id 正整数 → Origin 域名解析；"
							+ "全失败 → 真实 401 Dingo 401001（类级 unauthorized=true，原文案不透出）。"
							+ "query open_id/union_id 仅写入匿名 claims（本端点不消费）；appid 命中微信授权表时可覆写匿名 claims.company_id。"
							+ "country_code：缺省/空串/0 → zh-CN；其他值原样 lowercase 去横杠拼 Redis 语言键（companyProtocol[_lang]:sha1(companyId)）。"
							+ "读取 member_register 协议：Redis 空 → 回源 protocol_update_log 最新一条并**回写 Redis（缓存重建副作用）**；"
							+ "均无 → title 默认 注册协议、type/content 空串。成功 data 恒 {type,title,content} 3 键（content HTML）。无业务失败分支。",
			operationId = "h5app.wxapp.members.agreement",
			parameters = {
				@Parameter(name = "country_code", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "语言/国家码（缺省/空串/0 → zh-CN；其他值决定 Redis 语言切片，如 en-US → companyProtocol_enus）",
						example = "zh-CN", schema = @Schema(type = "string", defaultValue = "zh-CN")),
				@Parameter(name = "appid", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "授权方 appid（匿名公司解析链第 2 步；wx 前缀查微信授权表，否则支付宝小程序；查无 → 真实 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "authorizer-appid", in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
						description = "授权方 appid 头（query appid 缺失时的等价通道）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "公司 ID（匿名链第 4 步；正整数生效；appid/固定系统公司优先）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(name = "open_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "微信 open_id（仅写入匿名 claims，本端点不消费）",
						schema = @Schema(type = "string")),
				@Parameter(name = "union_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "微信 unionid（仅写入匿名 claims，本端点不消费）",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 {type,title,content}（无配置时 title=注册协议、type/content 空串）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontRegAgreementSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有配置（测试同源正文）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"type\":\"member_register\",\"title\":\"注册协议\","
															+ "\"content\":\"<p>注册协议</p>\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "无配置（默认标题）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"type\":\"\",\"title\":\"注册协议\",\"content\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名公司解析链全失败（FrontNoAuthInterceptor 直写；类级 unauthorized=true → Dingo 固定文案）"
								+ "→ {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(
			value = "/wxapp/member/agreement",
			name = "注册协议",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getRegAgreementSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCode) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		Map<String, Object> data =
				wxappMemberRegAgreementService.getRegAgreementSetting(companyId, countryCode);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "短信码",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001）。"
							+ "company_id（属性→claims 回退，全缺 → 401）；authUserId=claims.user_id（可 0 匿名）。"
							+ "query type 缺省 sign，枚举 sign/forgot_password/login/update/merchant_login（其他 → 422 手机验证码类型错误）。"
							+ "**场景规则**：sign 已注册非导入会员 → 422 该手机号已注册；forgot_password 未注册 → 422 该手机号未注册"
							+ "（已登录 forgot_password 按 user_id 取注册号发送）；update 手机号空/非 ^1\\d{10}$ → **嵌入 403 登录有误,请重新登录**；"
							+ "其他场景手机号须 ^1[3-9]\\d{9}$（否则 400 手机号码错误）。"
							+ "**非 update 场景图形码必填**（token/yzm 缺失 → 400；不匹配 → 422 图片验证码错误，命中删除一次性）。"
							+ "验证码 6 位写 Redis member-{type}:company{id}:{mobile}（TTL 300s，**明文不返回**）；日限缺省 5 次（超限 → 422 验证码发送过多）。"
							+ "**成功 data={message:短信发送成功}（恒 1 键）**。副作用：图形码消费；Redis 验证码/日限；短信第三方发送。",
			operationId = "h5app.wxapp.members.smscode",
			parameters = {
				@Parameter(name = "mobile", in = ParameterIn.QUERY, required = false,
						description = "手机号（update 场景 ^1\\d{10}$；其他 ^1[3-9]\\d{9}$；已登录 forgot_password 可省略——按 user_id 取注册号）",
						schema = @Schema(type = "string"), example = "13800138000"),
				@Parameter(name = "type", in = ParameterIn.QUERY, required = false,
						description = "验证码场景（缺省 sign；枚举 sign/forgot_password/login/update/merchant_login）",
						schema = @Schema(type = "string", defaultValue = "sign"), example = "sign"),
				@Parameter(name = "token", in = ParameterIn.QUERY, required = false,
						description = "图形验证码 token（非 update 场景必填；缺失 → 400 请输入图片验证码token）",
						schema = @Schema(type = "string"), example = "img-token"),
				@Parameter(name = "yzm", in = ParameterIn.QUERY, required = false,
						description = "图形验证码答案（非 update 场景必填；缺失 → 400 请输入图片验证码；不匹配 → 422）",
						schema = @Schema(type = "string"), example = "a1b2")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 多形态：成功 data={message:短信发送成功}；失败 → {data:{message,status_code:400|422|403}}"
								+ "（400 图形码缺失/手机号码错误；422 类型/注册态/图片码/百度绑定/日限/短信失败；403 update 手机号特例）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontSmsCodeSuccessEnvelopeDoc.class,
													MembersFrontSmsCodeBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发送成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"短信发送成功\"}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "图片码错误（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"图片验证码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-fail-403",
											summary = "update 手机号特例（HTTP 仍 200，嵌入 403）",
											value = "{\"data\":{\"message\":\"登录有误,请重新登录\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写（固定 Unable to authenticate user. / 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true)
	@GetMapping(
			value = "/wxapp/member/sms/code",
			name = "短信码",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getSmsCode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "type", required = false) String type,
			@Parameter(hidden = true) @RequestParam(value = "token", required = false) String token,
			@Parameter(hidden = true) @RequestParam(value = "yzm", required = false) String yzm) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long authUserId = parsePositiveLongOrZero(claims.get("user_id"));
		wxappMemberSmsCodeSendService.getSmsCode(companyId, authUserId, claims, mobile, type, token, yzm);
		return ApiResult.ok(Map.of("message", "短信发送成功"));
	}

	@FrontNoAuth
	@Operation(
			summary = "图片码",
			description =
					"鉴权面 front：类级 @FrontAuth（沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "方法内 company_id（属性→claims 回退，全缺 → 401）。"
							+ "query type（缺省 sign；枚举 sign/forgot_password/login/update/merchant_login，其他 → 嵌入 400 图片验证码类型错误）。"
							+ "生成 4 位字符图片码：token=MD5 随机熵，答案写 Redis（TTL 300s，**答案不返回**），PNG 渲染。"
							+ "**成功 data 恒 2 键 {imageToken,imageData}（驼峰键；imageData 为 data:image/png;base64 URI）**。"
							+ "副作用：Redis 图片码写入（校验命中删除一次性）。",
			operationId = "h5app.wxapp.members.imagevcode",
			parameters = {
				@Parameter(name = "type", in = ParameterIn.QUERY, required = false,
						description = "验证码场景（缺省 sign；枚举 sign/forgot_password/login/update/merchant_login；其他 → 400）",
						schema = @Schema(type = "string", defaultValue = "sign"), example = "sign")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data={imageToken,imageData}；type 非法 → {data:{message:图片验证码类型错误,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontImageVcodeSuccessEnvelopeDoc.class,
													MembersFrontImageVcodeParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "图片码生成（base64 节选示意）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"imageToken\":\"5d41402abc4b2a76b9719d911017c592\",\"imageData\":\"data:image/png;base64,iVBORw0KGgo=\"}}"),
									@ExampleObject(
											name = "param-fail-400",
											summary = "type 非法（HTTP 仍 200，嵌入 400）",
											value = "{\"data\":{\"message\":\"图片验证码类型错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuthInterceptor JWT 缺失/非法直写，或 company_id 解析失败（固定 Unable to authenticate user. / 401001）。",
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
				description = "真实 HTTP 403：FrontAuthInterceptor claims.disabled 真值直写（该账号已被禁用. / 403001）。",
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
			value = "/wxapp/member/image/code",
			name = "图片码",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, String>> getImageVcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "type", required = false) String typeRaw) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String type =
				(typeRaw != null && StringUtils.hasText(typeRaw.trim())) ? typeRaw.trim() : "sign";
		if (!MEMBER_IMAGE_VCODE_TYPES.contains(type)) {
			throw new BadRequestException("图片验证码类型错误");
		}
		Map<String, String> data = adminMemberRegisterSettingService.generateImageVcode(companyId, type);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "重置密码",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001）。"
							+ "company_id（属性→claims 回退，全缺 → 401）；claims.user_id >0 → 已登录分支（按 user_id 定位，Redis 短信 key 用 **DB 加密 mobile 原串**），"
							+ "否则匿名分支（按 mobile 加密查重定位）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin；mobile 数值归一。"
							+ "校验：mobile/password 缺失、密码非字母数字或非 6–16 位 → 嵌入 400；未注册 → 422 该手机号还没有注册；"
							+ "vcode（forgot_password 场景，一次性）缺失 → 422 验证码必填、不匹配 → 422 短信验证码错误。"
							+ "**api_from=wechat 时实际存随机 10 位密码**（入参 password 校验仍先行）。"
							+ "**成功 data=重置后会员行 47 键（getMemberInfo 直出：45 基础键含 region_mobile + requestFields/datapassRequestFields 恒 []；updated 覆写重置时间；无脱敏/富化）**。"
							+ "副作用：members.password/updated 事务更新；短信码命中删除。",
			operationId = "h5app.wxapp.members.resetpassword",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "重置入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 回退 query；mobile/password/vcode 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontResetPasswordBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body",
														summary = "手机号 + 新密码 + 短信码",
														value = "{\"mobile\":\"13800138000\",\"password\":\"abc12345\",\"vcode\":\"123456\"}"),
												@ExampleObject(
														name = "body-wechat",
														summary = "wechat 来源（实际存随机密码）",
														value = "{\"mobile\":\"13800138000\",\"password\":\"abc12345\",\"vcode\":\"123456\",\"api_from\":\"wechat\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 data=会员行 47 键（example 节选，完整键集见 MembersFrontResetPasswordData）；"
								+ "参数/密码格式 → {data:{message,status_code:400}}（手机号必填！/密码必填！/密码只能是字母和数字的组合！/密码长度6～16个字符之间！）；"
								+ "业务失败 → {data:{message,status_code:422}}（该手机号还没有注册/手机号必填/验证码必填/短信验证码错误/更新的用户不存在！）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontResetPasswordSuccessEnvelopeDoc.class,
													MembersFrontResetPasswordBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重置成功（行节选真实键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":99,\"company_id\":1,\"grade_id\":1,\"mobile\":\"13800138000\",\"region_mobile\":\"13800138000\","
															+ "\"mobile_country_code\":\"86\",\"username\":\"\",\"sex\":0,\"have_consume\":false,\"other_params\":[],\"isGetWxInfo\":false,"
															+ "\"requestFields\":[],\"datapassRequestFields\":[],\"created\":1700000000,\"updated\":1700000001,\"disabled\":false}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "短信码错误（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"短信验证码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-fail-400",
											summary = "密码格式（HTTP 仍 200，嵌入 400）",
											value = "{\"data\":{\"message\":\"密码只能是字母和数字的组合！\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写（固定 Unable to authenticate user. / 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/wxapp/member/reset/password",
			name = "重置密码",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> resetMemberPassword(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		merged.put("mobile", coerceH5MobileInput(merged.get("mobile")));
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long authUserId = parsePositiveLongOrZero(claims.get("user_id"));
		Map<String, Object> result =
				memberAccountService.resetMemberPassword(companyId, authUserId, merged);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "白名单状态",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001）。"
							+ "company_id（属性→claims 回退，全缺 → 401 固定文案）。**无业务入参**。"
							+ "Redis 白名单配置读 whitelist_status：配置缺失/解析失败/字段缺 → Boolean false；有值原样（Boolean 或字符串 \"true\"）。"
							+ "**成功 data 恒 1 键 {status}**。只读，无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.whitelist.status")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 {status}：缺省 false；开启为 true/\"true\"。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontWhitelistStatusSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-off",
											summary = "未开启/无配置",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "success-on",
											summary = "已开启",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写（固定 Unable to authenticate user. / 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 读异常已内部吞掉，此形态罕见。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(
			value = "/wxapp/whitelist/status",
			name = "白名单状态",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getWhitelistStatus(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyIdForUnauthorizedBody(request, claims);
		Object status = whitelistSettingRedisService.getWhitelistStatusFieldValue(companyId);
		return ApiResult.ok(Map.of("status", status));
	}

	@Operation(
			summary = "是否订阅商品",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001）。"
							+ "company_id（属性→claims 回退，全缺 → 401）；**claims.user_id 空值形态（匿名）→ data=[] 不报错**；"
							+ "非空但非数字 → 401（resolveUserId）。"
							+ "path item_id **原串参与 Redis key，不做数字校验**；query distributor_id 宽松归一（空白/负数/非数字 → 0）。"
							+ "source：claims.alipay_user_id 非空 → alipay，否则 wechat。语言 country_code/Accept-Language 仅影响 item_name。"
							+ "Redis HGET 到货通知 hash（field=user_id）：命中 → data 恒 3 键 {user_id,item_id,item_name}（**全 String**）；未命中 → data=[]。"
							+ "只读（Redis + 商品名 lookup），无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.members.item.issubscribe",
			parameters = {
				@Parameter(name = "item_id", in = ParameterIn.PATH, required = true,
						description = "商品 ID（原串参与 Redis key，不校验；仅 ^[1-9]\\d*$ 时解析 item_name）",
						schema = @Schema(type = "string"), example = "101"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID（缺省 0；空白/负数/非数字宽松归 0）",
						schema = @Schema(type = "string", defaultValue = "0"), example = "0"),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
						description = "语言标签（优先于 Accept-Language；仅影响 item_name 多语言）",
						schema = @Schema(type = "string"), example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。已订阅 data=3 键对象（全 String）；未订阅/匿名 data=[]。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontIsSubscribeSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-subscribed",
											summary = "已订阅",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":\"99\",\"item_id\":\"101\",\"item_name\":\"口罩\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未订阅/匿名（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写；company_id 解析失败；或 claims.user_id 非空但非数字（固定 Unable to authenticate user. / 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(
			value = "/wxapp/member/item/is_subscribe/{item_id}",
			name = "是否订阅商品",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> IsSubscribe(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("item_id") String itemId,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", defaultValue = "0") String distributorIdParam) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		if (isEmptyUserIdForDistributionFavCheck(claims.get("user_id"))) {
			return ApiResult.ok(Collections.emptyList());
		}
		int distributorId = parseDistributorIdLenientForIsSubscribe(distributorIdParam);
		String source = "wechat";
		if (StringUtils.hasText(String.valueOf(claims.getOrDefault("alipay_user_id", "")).trim())) {
			source = "alipay";
		}
		long userId = resolveUserId(claims);
		Object data =
				wxappGoodsArrivalNoticeSubscribeService.isSubscribe(
						companyId,
						userId,
						source,
						distributorId,
						itemId,
						RequestLangTag.current(langueProperties));
		return ApiResult.ok(data);
	}

	@GetMapping(
			value = "/wxapp/member/presale/is_subscribe/{goods_id}",
			name = "是否订阅预售开售",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> isPresaleSubscribe(
			HttpServletRequest request, @PathVariable("goods_id") String goodsId) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		if (isEmptyUserIdForDistributionFavCheck(claims.get("user_id"))) {
			return ApiResult.ok(Collections.emptyList());
		}
		String source = "wechat";
		if (StringUtils.hasText(String.valueOf(claims.getOrDefault("alipay_user_id", "")).trim())) {
			source = "alipay";
		}
		long userId = resolveUserId(claims);
		Object data =
				wxappPresaleStartNoticeSubscribeService.isSubscribe(
						companyId,
						userId,
						source,
						goodsId,
						RequestLangTag.current(langueProperties));
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "是否新会员",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001；"
							+ "匿名 appid/authorizer-appid 头/固定租户配置/query company_id/Origin 均可解析）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin；**仅读 mobile 一键**"
							+ "（trim/整数值 Double 归一 Long 串；无格式校验）。company_id 取拦截器属性（客户端传值无效）。"
							+ "getInfoByMobile 命中 → is_new=0；未命中/company_id ≤0/mobile 缺失/空白/\"0\" → is_new=1（不查库）。"
							+ "**成功 data 恒 1 键 {is_new}（Integer 0/1，非 Boolean）**。只读，无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.members.isnew",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "判定入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → is_new=1；恒 1 键）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontIsNewBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															summary = "手机号",
															value = "{\"mobile\":\"13800138000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 {is_new}：1=新会员（未注册/参数缺失）；0=已注册。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontIsNewSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-new",
											summary = "新会员",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_new\":1}}"),
									@ExampleObject(
											name = "success-existing",
											summary = "已注册",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_new\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写（固定 Unable to authenticate user. / 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/wxapp/member/is_new",
			name = "是否新会员",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> isNewMember(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged =
				h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		String mobileNorm = coerceH5MobileInput(merged.get("mobile"));
		long companyId = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		boolean mobileOk = StringUtils.hasText(mobileNorm) && !"0".equals(mobileNorm);
		int isNew;
		if (companyId > 0L && mobileOk) {
			Map<String, Object> userInfo = memberAccountService.getInfoByMobile(companyId, mobileNorm);
			isNew = (userInfo == null || userInfo.isEmpty()) ? 1 : 0;
		} else {
			isNew = 1;
		}
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("is_new", isNew);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "绑定会员",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；匿名可访问但须解析 company_id——FrontNoAuthInterceptor 失败直写真实 401 Dingo 401001）。"
							+ "租户解析：有效 Bearer JWT → claims.company_id；匿名：appid query/authorizer-appid 头 → 微信/支付宝授权方反查 → 固定系统租户配置 → query company_id → Origin 域名；均失败 → 401。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin；**company_id 由拦截器属性覆写（客户端传值无效）**。"
							+ "**分支**：user_type ∈ apple/google/facebook/line（大小写不敏感）→ 海外社交分支（不查 wechat_users，未注册直接建号+平台关联）；其他/缺省 → 微信分支（company_id+union_id 查 wechat_users，未命中 → 422 用户的微信信息有误！）。"
							+ "**校验**：username 必填且 ^1[3456789][0-9]{9}$；union_id 必填非空；password 非空须同时满足字母数字与 6–16 位数字双正则（**实际仅 6–16 位纯数字**）；password 缺省 → check_type+vcode 必填，check_type 非空即校验 Redis member-{type}:company{id}:{手机号}（一次性，命中删除）。"
							+ "已有会员：password 非空须匹配存储密码（微信 422 用户名或密码错误 / 社交 422 账号或密码错误），随后写关联；未注册：微信分支 createMemberForWxappBind（默认等级缺失 → 422 缺少默认等级），社交分支 creatMemberForH5Post。"
							+ "**成功 data={token:JWT 串}（HS256；claims user_id/company_id/operator_type=user/unionid/openid/is_new(新建1/已有0)/mobile）**；本端点无 token:false 软失败。"
							+ "业务失败 → HTTP 200 嵌入 422（MembersFrontV1ExceptionAdvice，文案见 MembersFrontBindBizFailEnvelope）。"
							+ "副作用：绑定/建号事务写库（members/members_info/关联表）；登录协议记录（members_protocol_log，按企业注册/隐私协议逐条插入）；签发 JWT；"
							+ "新建会员 afterCommit 异步发布建号成功事件（Redis dispatch，携 distributor_id/salesperson_id/member_task_id 等）+ Redis 当日新会员集合；短信验证码命中删除。",
			operationId = "h5app.wxapp.members.bind",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "绑定入参（@FlexibleBody required=false，空体/非法 JSON 吞为 null → 校验 422；query 铺底 body 覆盖；company_id 服务端覆写）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontBindBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-sms",
														summary = "短信验证码绑定（微信分支）",
														value = "{\"username\":\"13800138000\",\"union_id\":\"union-test\",\"check_type\":\"login\",\"vcode\":\"123456\"}"),
												@ExampleObject(
														name = "body-password",
														summary = "密码绑定（微信分支新建会员）",
														value = "{\"username\":\"13700137000\",\"union_id\":\"union-pwd\",\"password\":\"12345678\"}"),
												@ExampleObject(
														name = "body-social",
														summary = "海外社交绑定（apple 分支）",
														value = "{\"username\":\"13800138000\",\"union_id\":\"apple-union-001\",\"user_type\":\"apple\",\"check_type\":\"login\",\"vcode\":\"123456\",\"nickname\":\"小明\",\"avatar\":\"https://cdn.example.com/a.png\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={token:HS256 JWT 串}（is_new 新建 1/已有 0 在 claims 中）。"
								+ "业务失败：同 200 信封变体 data.status_code=422（手机号必填！/手机号格式有误！/参数有误！/短信验证码必填！/validation.alpha_num/validation.digits_between/"
								+ "短信验证码错误（社交分支带！）/用户的微信信息有误！/用户名或密码错误（社交：账号或密码错误）/缺少默认等级/未知错误！）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontBindSuccessEnvelopeDoc.class,
													MembersFrontBindBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "绑定成功（JWT 节选示意）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"token\":\"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI5OV9lc3BpZXJfY29tcGFueWlkX2VzcGllcl8xIn0.sig\"}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "业务失败（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"短信验证码错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuthInterceptor 租户解析失败直写 Dingo 信封（固定 Unable to authenticate user. / 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；如 JWT 密钥未配置 IllegalStateException。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(
			value = "/wxapp/member/bind",
			name = "绑定会员",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<H5LoginResponseData>> bindMember(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = h5LoginRequestAssembler.merge(request, body == null ? Collections.emptyMap() : body);
		long cid = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		merged.put("company_id", cid);
		String token = wxappMemberBindFacade.bindMember(merged);
		return ResponseEntity.ok(ApiResult.ok(new H5LoginResponseData(token)));
	}

	@Operation(
			summary = "地区json",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；**方法无参数**，不读 company/claims，匿名直接可访问）。"
							+ "读取 classpath static/district.json（**仓库静态资源**，34 省节点三层树：省/市 {value,label,children}，区县 {value,label}）原样透传；"
							+ "文件缺失/解析失败 → data=[]（不抛错）。**data 直接为省节点数组**。只读静态资源，无 DB/副作用；无业务失败分支。",
			operationId = "h5app.wxapp.members.addressarea")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult **data=省节点数组**（三层树；example 北京节选；资源缺失 → []）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontAddressAreaSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（北京节选，真实资源值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"value\":\"110000\",\"label\":\"北京市\","
															+ "\"children\":[{\"value\":\"110100\",\"label\":\"北京市\","
															+ "\"children\":[{\"value\":\"110101\",\"label\":\"东城区\"},{\"value\":\"110102\",\"label\":\"西城区\"}]}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "资源缺失/解析失败（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；读取异常已内部吞掉，此形态罕见。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(
			value = "/wxapp/member/addressarea",
			name = "地区json",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getAddressArea() {
		return ResponseEntity.ok(ApiResult.ok(memberAddressAreaService.getAddressArea()));
	}

	@Operation(
			summary = "解密手机",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；**本端点无 401 面**——FrontNoAuthInterceptor 对 decryptPhone 特判："
							+ "租户解析失败置 company_id=0 放行，不直写 401）。有效 Bearer JWT 仍可用（不强制）。"
							+ "query 4 键：appid/encryptedData/iv 缺失 → 嵌入 400+code=400001 当前公众号或小程序未绑定或已解绑，请重新授权；"
							+ "code 缺失/无效、secret 未配置（DB wechat_authorizer → yaml 回退）、微信 code2Session 失败 → 同一 400001 信封（DECRYPT_PHONE_PARITY 策略）。"
							+ "解密（AES/CBC，session_key+iv+encryptedData）或 payload JSON 解析失败 → 嵌入 400 授权手机号失败（无 code 键）。"
							+ "**成功 data=微信手机号 payload 原样透传**（phoneNumber/purePhoneNumber/countryCode/watermark{timestamp,appid}；"
							+ "键集证据 WxJava WxMaPhoneNumberInfo/Watermark，值由微信运行时决定）。"
							+ "副作用：第三方微信 code2Session 调用；无写库。",
			operationId = "h5app.wxapp.members.decryptphone",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY, required = true,
						description = "小程序 appid（缺失 → 400001；用于 secret 解析与 code2Session）",
						schema = @Schema(type = "string"), example = "wx1234567890abcdef"),
				@Parameter(name = "code", in = ParameterIn.QUERY, required = true,
						description = "wx.login 临时凭证（缺失/无效 → 400001）",
						schema = @Schema(type = "string"), example = "081abc"),
				@Parameter(name = "encryptedData", in = ParameterIn.QUERY, required = true,
						description = "getPhoneNumber 加密数据 Base64（缺失 → 400001；解密失败 → 400 授权手机号失败）",
						schema = @Schema(type = "string"), example = "encData"),
				@Parameter(name = "iv", in = ParameterIn.QUERY, required = true,
						description = "加密初始向量 Base64（缺失 → 400001）",
						schema = @Schema(type = "string"), example = "abcIV")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 data=微信手机号 payload；未绑定/参数缺失/code2Session 失败 → "
								+ "{data:{message:当前公众号或小程序未绑定或已解绑，请重新授权,code:400001,status_code:400}}；解密/解析失败 → {data:{message:授权手机号失败,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontDecryptPhoneSuccessEnvelopeDoc.class,
													MembersFrontDecryptPhoneBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "解密成功（微信 payload 透传）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"phoneNumber\":\"13800138000\",\"purePhoneNumber\":\"13800138000\",\"countryCode\":\"86\","
															+ "\"watermark\":{\"timestamp\":\"1700000000\",\"appid\":\"wx1234567890abcdef\"}}}"),
									@ExampleObject(
											name = "biz-fail-400001",
											summary = "未绑定/参数缺失（HTTP 仍 200，嵌入 400 + code=400001）",
											value = "{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "biz-fail-decrypt",
											summary = "解密失败（HTTP 仍 200，嵌入 400 无 code）",
											value = "{\"data\":{\"message\":\"授权手机号失败\",\"status_code\":400}}")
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
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(
			value = "/wxapp/member/decryptPhone",
			name = "解密手机",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getNoAuthDecryptPhoneNumber(
			@Parameter(hidden = true) @RequestParam(value = "appid", required = false) String appid,
			@Parameter(hidden = true) @RequestParam(value = "code", required = false) String code,
			@Parameter(hidden = true) @RequestParam(value = "encryptedData", required = false) String encryptedData,
			@Parameter(hidden = true) @RequestParam(value = "iv", required = false) String iv) {
		return ResponseEntity.ok(
				ApiResult.ok(
						memberNoAuthDecryptPhoneService.getNoAuthDecryptPhoneNumber(
								appid, code, encryptedData, iv)));
	}

	@Operation(
			summary = "C端登录",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；匿名可访问但须解析 company_id——拦截器链失败直写真实 401 Dingo 401001）。"
							+ "@FlexibleBody Map：query/form 首值铺底 → JSON body 覆盖 → **Origin 头覆写 origin**；"
							+ "credentials.company_id 缺失时由 Origin 域名解析补齐。"
							+ "**auth_type 缺省 local**（可选 local/wxapp/oauth/wx_offiaccount/pc_wxqrcode/aliapp/social_oauth；未知 → UNKNOWN 策略恒软失败）。"
							+ "local：username（手机号或邮箱自动识别）+check_type（缺省 password；mobile 短信/email_otp 邮箱验证码；其他 → 422 验证类型有误！）；"
							+ "auto_register 真值 → 未注册自动建号；**silent 真值且未注册 → 仍签发 token（claims.user_id null、is_new=1）**；"
							+ "silent 假 → 422 手机号码未注册，请注册后登陆。"
							+ "wxapp：appid/code/iv/encryptedData（第三方 code2Session/解密）；aliapp：code；oauth/wx_offiaccount/social_oauth 各自 resolver。"
							+ "**成功 data={token:JWT 串}（HS256）；凭据被拒（resolver 空）→ data={token:false}（HTTP 200 软失败，Boolean）**；"
							+ "策略校验失败 → 嵌入 422（文案见 MembersFrontLoginBizFailEnvelope）。"
							+ "副作用：签发 JWT + 登录协议记录（accepted_protocols）；local auto_register 建号；wxapp 第三方调用。",
			operationId = "h5app.wxapp.members.login",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "登录入参（@FlexibleBody；auth_type 分支键集；query 铺底 body 覆盖、Origin 覆写 origin）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersFrontLoginBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-local-password",
														summary = "手机号密码（缺省 auth_type=local）",
														value = "{\"username\":\"13800000000\",\"password\":\"secret123\"}"),
												@ExampleObject(
														name = "body-local-sms",
														summary = "短信验证码登录",
														value = "{\"auth_type\":\"local\",\"username\":\"13800000000\",\"check_type\":\"mobile\",\"vcode\":\"123456\"}"),
												@ExampleObject(
														name = "body-wxapp",
														summary = "小程序授权登录",
														value = "{\"auth_type\":\"wxapp\",\"appid\":\"wx1234567890abcdef\",\"code\":\"081abc\",\"iv\":\"abcIV\",\"encryptedData\":\"encData\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → data={token:JWT}；凭据被拒 → data={token:false}（软失败）；策略失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontLoginSuccessEnvelopeDoc.class,
													MembersFrontLoginBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "登录成功（JWT）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"token\":\"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMDEifQ.sig\"}}"),
									@ExampleObject(
											name = "soft-fail",
											summary = "凭据被拒（token=false 布尔，仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"token\":false}}"),
									@ExampleObject(
											name = "fail-password",
											summary = "密码错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户名或密码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少企业信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-registered",
											summary = "未注册且非 silent（嵌入 422）",
											value = "{\"data\":{\"message\":\"手机号码未注册，请注册后登陆\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontNoAuth 拦截器公司解析全失败直写；unauthorized=true → Dingo）：{data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT 签名配置缺失（IllegalStateException）/DB/第三方网络异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(value = "/wxapp/login", name = "C端登录")
	public ResponseEntity<ApiResult<H5LoginResponseData>> login(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> credentials = h5LoginRequestAssembler.merge(request, body);
		H5LoginAttemptResult r = h5LoginOrchestrator.attempt(credentials);
		if (r.success()) {
			return ResponseEntity.ok(ApiResult.ok(new H5LoginResponseData(r.jwtToken())));
		}
		if (r.credentialsRejected()) {
			return ResponseEntity.ok(ApiResult.ok(new H5LoginResponseData(Boolean.FALSE)));
		}
		return ResponseEntity.ok(ApiResult.ok(new H5LoginResponseData(Boolean.FALSE)));
	}

	@Operation(
			summary = "C端刷新token",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器对无效 JWT 静默降级匿名链，不直写 401——**鉴权由服务层执行**）。"
							+ "Authorization 头须 Bearer 前缀（忽略大小写）且 token 非空，否则真实 401 英文长句（无 code 键，原文透出）。"
							+ "签发器校验：黑名单（401 The token has been blacklisted，无 code 键）→ HS256 签名/issuer/必需 claims → "
							+ "**刷新窗口 now-iat ≤ refresh-ttl-minutes**（超窗/校验失败 → 401 固定 Unable to authenticate user. + code=401001）。"
							+ "**成功 data={result:true}（恒 1 键）；新 JWT 经响应头 Authorization: Bearer 返回（不在 body）**。"
							+ "副作用：旧 token 加入黑名单（TTL=旧 exp）；签发新 JWT（claims 保留，缺 id 回填 sub）。"
							+ "密钥缺失签发 JOSEException → 500。",
			operationId = "h5app.wxapp.members.token.refresh",
			parameters = {
				@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true,
						description = "Bearer <当前 JWT>（须在刷新窗口内且未入黑名单；刷新后旧 token 失效）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9.example.token")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={result:true}；**新 JWT 在响应头 Authorization: Bearer**。无嵌入失败分支。",
				headers = @io.swagger.v3.oas.annotations.headers.Header(
						name = "Authorization",
						description = "成功时返回 Bearer <新 JWT>（旧 token 已加入黑名单）",
						schema = @Schema(type = "string")),
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontTokenRefreshSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "刷新成功（新 token 见响应头）",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：Bearer 缺失/空 token/黑名单 → {data:{message:原文案,status_code:401}}（**无 code 键**）；"
								+ "签名/issuer/claims/刷新窗口失败 → {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontTokenRefresh401NoCodeEnvelopeDoc.class,
													MembersFrontUnauthorizedDingoEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-blacklisted",
											summary = "黑名单（原文透出，无 code）",
											value = "{\"data\":{\"message\":\"The token has been blacklisted\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-window",
											summary = "超刷新窗口/校验失败（固定文案 + 401001）",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；如密钥缺失签发 JOSEException → IllegalStateException。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/wxapp/token/refresh", name = "C端刷新token")
	public ResponseEntity<ApiResult<Map<String, Boolean>>> tokenRefresh(@Parameter(hidden = true) HttpServletRequest request) {
		String newJwt = h5MemberTokenRefreshService.tokenRefresh(request);
		return ResponseEntity.ok()
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + newJwt)
				.body(ApiResult.ok(Map.of("result", Boolean.TRUE)));
	}

	private static void mergeH5ClaimsIntoCreatMemberPayload(
			Map<String, Object> merged, Map<String, Object> claims) {
		if (claims == null || claims.isEmpty()) {
			if (!merged.containsKey("api_from")
					|| !StringUtils.hasText(String.valueOf(merged.get("api_from")).trim())) {
				merged.put("api_from", "h5app");
			}
			return;
		}
		putIfAbsentNonBlank(merged, "user_id", claims.get("user_id"));
		putIfAbsentNonBlank(merged, "unionid", claims.get("unionid"));
		putIfAbsentNonBlank(merged, "open_id", claims.get("open_id"));
		if (!merged.containsKey("open_id") || !StringUtils.hasText(String.valueOf(merged.get("open_id")).trim())) {
			putIfAbsentNonBlank(merged, "open_id", claims.get("openid"));
		}
		putIfAbsentNonBlank(merged, "wxapp_appid", claims.get("wxapp_appid"));
		putIfAbsentNonBlank(merged, "wxa_appid", claims.get("wxa_appid"));
		putIfAbsentNonBlank(merged, "woa_appid", claims.get("woa_appid"));
		putIfAbsentNonBlank(merged, "authorizer_appid", claims.get("authorizer_appid"));
		if (!merged.containsKey("api_from")
				|| !StringUtils.hasText(String.valueOf(merged.get("api_from")).trim())) {
			Object af = claims.get("api_from");
			String apiFrom =
					af != null && StringUtils.hasText(String.valueOf(af).trim())
							? String.valueOf(af).trim()
							: "h5app";
			merged.put("api_from", apiFrom);
		}
		if (!merged.containsKey("auth_type")
				|| !StringUtils.hasText(String.valueOf(merged.get("auth_type")).trim())) {
			putIfAbsentNonBlank(merged, "auth_type", claims.get("auth_type"));
		}
		if (!merged.containsKey("sex")) {
			merged.put("sex", claims.get("sex") != null ? claims.get("sex") : 0);
		}
		if (!merged.containsKey("avatar")
				|| !StringUtils.hasText(String.valueOf(merged.get("avatar")).trim())) {
			putIfAbsentNonBlank(merged, "avatar", claims.get("headimgurl"));
		}
		if (!merged.containsKey("inviter_id")) {
			putIfAbsentNonBlank(merged, "inviter_id", claims.get("inviter_id"));
		}
		if (!merged.containsKey("source_from")) {
			putIfAbsentNonBlank(merged, "source_from", claims.get("source_from"));
		}
	}

	private static void applyWxappIdentifiersFromH5ClaimsOnly(
			Map<String, Object> merged, Map<String, Object> claims) {
		String authType = Objects.toString(merged.get("auth_type"), "").trim();
		if (!"wxapp".equals(authType)) {
			return;
		}
		Map<String, Object> c = claims != null ? claims : Collections.emptyMap();
		putOrRemoveFromClaimsTrimmed(merged, c, "unionid", "unionid");
		String openFromClaims = trimToNull(c.get("open_id"));
		if (openFromClaims == null) {
			openFromClaims = trimToNull(c.get("openid"));
		}
		if (openFromClaims != null) {
			merged.put("open_id", openFromClaims);
		} else {
			merged.remove("open_id");
			merged.remove("openid");
		}
		putOrRemoveFromClaimsTrimmed(merged, c, "wxapp_appid", "wxapp_appid");
		putOrRemoveFromClaimsTrimmed(merged, c, "wxa_appid", "wxa_appid");
		putOrRemoveFromClaimsTrimmed(merged, c, "woa_appid", "woa_appid");
		putOrRemoveFromClaimsTrimmed(merged, c, "authorizer_appid", "authorizer_appid");
	}

	private static void putOrRemoveFromClaimsTrimmed(
			Map<String, Object> merged, Map<String, Object> claims, String payloadKey, String claimsKey) {
		String v = trimToNull(claims.get(claimsKey));
		if (v != null) {
			merged.put(payloadKey, v);
		} else {
			merged.remove(payloadKey);
		}
	}

	private static void putIfAbsentNonBlank(Map<String, Object> m, String key, Object fromClaims) {
		Object cur = m.get(key);
		if (cur != null && StringUtils.hasText(String.valueOf(cur).trim())) {
			return;
		}
		if (fromClaims == null) {
			return;
		}
		String t = String.valueOf(fromClaims).trim();
		if (StringUtils.hasText(t)) {
			m.put(key, t);
		}
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	/**
	 * {@code distributor_id} 查询参数是否在「按店铺维度计数」分支下视为有效（非空、非零字符串）。
	 */
	private static boolean isEffectiveDistributorIdQueryParam(String raw) {
		if (raw == null) {
			return false;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return false;
		}
		return !"0".equals(t);
	}

	/**
	 * JWT {@code user_id} 是否应按「未登录/无效用户」处理为未收藏（HTTP 200、{@code is_fav=false}）。
	 */
	private static boolean isEmptyUserIdForDistributionFavCheck(Object raw) {
		if (raw == null) {
			return true;
		}
		if (raw instanceof Boolean b) {
			return !Boolean.TRUE.equals(b);
		}
		if (raw instanceof Number n) {
			return n.doubleValue() == 0.0d;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			return t.isEmpty() || "0".equals(t);
		}
		if (raw instanceof Collection<?> c) {
			return c.isEmpty();
		}
		if (raw instanceof Map<?, ?> m) {
			return m.isEmpty();
		}
		if (raw instanceof Object[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof int[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof long[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof short[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof byte[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof char[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof float[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof double[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof boolean[] arr) {
			return arr.length == 0;
		}
		return false;
	}

	private static ApiResult<Map<String, Object>> softFalseIsFav() {
		return ApiResult.ok(isFavResponseBody(false));
	}

	private static Map<String, Object> isFavResponseBody(boolean fav) {
		LinkedHashMap<String, Object> m = new LinkedHashMap<>();
		m.put("is_fav", Boolean.valueOf(fav));
		return m;
	}

	private static boolean isAbsentUserCardCode(Object raw) {
		if (raw instanceof Object[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof int[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof long[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof short[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof byte[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof char[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof float[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof double[] arr) {
			return arr.length == 0;
		}
		if (raw instanceof boolean[] arr) {
			return arr.length == 0;
		}
		return !ValuePresence.hasEffectiveValue(raw);
	}

	private static String normalizeUserCardCodeOrNull(Object raw) {
		if (raw instanceof String s) {
			return s.trim();
		}
		if (raw instanceof Number n) {
			return numberClaimToPlainDecimalString(n);
		}
		if (raw instanceof Boolean b) {
			return Boolean.TRUE.equals(b) ? "1" : null;
		}
		if (raw != null && raw.getClass().isArray()) {
			return null;
		}
		if (raw instanceof Map<?, ?> m && !m.isEmpty()) {
			return null;
		}
		if (raw instanceof Collection<?> c && !c.isEmpty()) {
			return null;
		}
		return null;
	}

	private static String numberClaimToPlainDecimalString(Number n) {
		if (n instanceof BigDecimal bd) {
			return bd.stripTrailingZeros().toPlainString();
		}
		if (n instanceof BigInteger bi) {
			return bi.toString();
		}
		if (n instanceof Double || n instanceof Float) {
			double d = n.doubleValue();
			if (Double.isNaN(d) || Double.isInfinite(d)) {
				return null;
			}
			if (d == Math.rint(d)) {
				return Long.toString((long) d);
			}
			return BigDecimal.valueOf(d).stripTrailingZeros().toPlainString();
		}
		return Long.toString(n.longValue());
	}

	private static ResponseEntity<Map<String, Object>> absentUserCardCode411() {
		Map<String, Object> inner = new LinkedHashMap<>();
		inner.put("message", "获取失败！");
		inner.put("status_code", 411);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", inner);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(body);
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

	private static boolean parseH5IsEditePageTruthy(String raw) {
		if (raw == null) {
			return false;
		}
		String t = raw.trim();
		if (t.isEmpty() || "0".equals(t)) {
			return false;
		}
		return true;
	}

	private static long resolveCompanyIdForUnauthorizedBody(
			HttpServletRequest request, Map<String, Object> claims) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long fromAttr = parsePositiveLongOrZero(companyAttr);
		if (fromAttr > 0L) {
			return fromAttr;
		}
		long fromClaims = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (fromClaims > 0L) {
			return fromClaims;
		}
		throw new UnauthorizedException("无权访问该API,非法访问！");
	}

	/**
	 * 浏览足迹列表：company_id 合并语义（auth claims 键优先，其次请求属性，再 query），允许 0。
	 */
	private static long resolveBrowseHistoryCompanyId(HttpServletRequest request, Map<String, Object> claims) {
		Map<String, Object> c = claims != null ? claims : Collections.emptyMap();
		if (c.containsKey("company_id")) {
			Object v = c.get("company_id");
			if (v == null) {
				throw new UnauthorizedException("获取用户信息失败");
			}
			return parseBrowseHistoryLong(v);
		}
		if (request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID) != null) {
			return parseBrowseHistoryLong(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		if (request.getParameter("company_id") != null) {
			return parseBrowseHistoryLong(request.getParameter("company_id"));
		}
		throw new UnauthorizedException("获取用户信息失败");
	}

	/** 浏览足迹列表：user_id 合并语义（auth claims 键优先，再 query），允许 0。 */
	private static long resolveBrowseHistoryUserId(HttpServletRequest request, Map<String, Object> claims) {
		Map<String, Object> c = claims != null ? claims : Collections.emptyMap();
		if (c.containsKey("user_id")) {
			Object v = c.get("user_id");
			if (v == null) {
				throw new UnauthorizedException("获取用户信息失败");
			}
			return parseBrowseHistoryLong(v);
		}
		if (request.getParameter("user_id") != null) {
			return parseBrowseHistoryLong(request.getParameter("user_id"));
		}
		throw new UnauthorizedException("获取用户信息失败");
	}

	private static long parseBrowseHistoryLong(Object raw) {
		if (raw == null) {
			throw new UnauthorizedException("获取用户信息失败");
		}
		if (raw instanceof Boolean b) {
			return Boolean.TRUE.equals(b) ? 1L : 0L;
		}
		if (raw instanceof Number n) {
			if (n instanceof Double || n instanceof Float) {
				String s = numberClaimToPlainDecimalString(n);
				if (s == null) {
					throw new UnauthorizedException("获取用户信息失败");
				}
				try {
					return Long.parseLong(s);
				} catch (NumberFormatException e) {
					throw new UnauthorizedException("获取用户信息失败");
				}
			}
			return n.longValue();
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				return 0L;
			}
			try {
				return Long.parseLong(t);
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("获取用户信息失败");
			}
		}
		throw new UnauthorizedException("获取用户信息失败");
	}

	private static int parseBrowseHistoryPage(String pageRaw) {
		if (pageRaw == null || pageRaw.isBlank()) {
			return 1;
		}
		try {
			int v = Integer.parseInt(pageRaw.trim());
			return v < 1 ? 1 : v;
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static int parseBrowseHistoryPageSize(String pageSizeRaw) {
		if (pageSizeRaw == null || pageSizeRaw.isBlank()) {
			return 10;
		}
		try {
			int v = Integer.parseInt(pageSizeRaw.trim());
			return v < 1 ? 10 : v;
		} catch (NumberFormatException e) {
			return 10;
		}
	}

	private static int parseArticleFavListPage(String pageRaw) {
		if (pageRaw == null || pageRaw.isBlank()) {
			return 1;
		}
		try {
			int v = Integer.parseInt(pageRaw.trim());
			return v < 1 ? 1 : v;
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static int parseArticleFavListPageSize(String pageSizeRaw) {
		if (pageSizeRaw == null || pageSizeRaw.isBlank()) {
			return 20;
		}
		try {
			int v = Integer.parseInt(pageSizeRaw.trim());
			return v < 1 ? 20 : v;
		} catch (NumberFormatException e) {
			return 20;
		}
	}

	private static final int ARTICLE_ID_UNWRAP_MAX = 8;

	private static final int DISTRIBUTOR_ID_UNWRAP_MAX = 8;

	private static boolean isArticleIdRequiredFailure(Object v) {
		if (v == null) {
			return true;
		}
		if (v instanceof String s) {
			return s.trim().isEmpty();
		}
		if (v instanceof Collection<?> c) {
			return c.isEmpty();
		}
		if (v instanceof Object[] arr) {
			return arr.length == 0;
		}
		if (v instanceof int[] arr) {
			return arr.length == 0;
		}
		if (v instanceof long[] arr) {
			return arr.length == 0;
		}
		if (v instanceof short[] arr) {
			return arr.length == 0;
		}
		if (v instanceof byte[] arr) {
			return arr.length == 0;
		}
		if (v instanceof char[] arr) {
			return arr.length == 0;
		}
		if (v instanceof float[] arr) {
			return arr.length == 0;
		}
		if (v instanceof double[] arr) {
			return arr.length == 0;
		}
		if (v instanceof boolean[] arr) {
			return arr.length == 0;
		}
		return false;
	}

	private static boolean isDeleteItemsFavIsEmptyValueAllowed(Object raw) {
		if (raw instanceof String s) {
			String t = s.trim();
			return "true".equalsIgnoreCase(t) || "false".equalsIgnoreCase(t);
		}
		return false;
	}

	private static List<String> collectDeleteItemsFavIndexedItemIds(
			HttpServletRequest request, Map<String, Object> body) {
		Map<Integer, String> byIndex = new TreeMap<>();
		for (Map.Entry<String, String[]> e : request.getParameterMap().entrySet()) {
			Matcher m = DELETE_ITEMS_FAV_ITEM_IDS_INDEXED.matcher(e.getKey());
			if (!m.matches()) {
				continue;
			}
			int idx = Integer.parseInt(m.group(1));
			String[] vals = e.getValue();
			if (vals == null || vals.length == 0) {
				continue;
			}
			String v = vals[0] == null ? "" : vals[0].trim();
			if (!v.isEmpty()) {
				byIndex.putIfAbsent(idx, v);
			}
		}
		for (Map.Entry<String, Object> e : body.entrySet()) {
			Matcher m = DELETE_ITEMS_FAV_ITEM_IDS_INDEXED.matcher(e.getKey());
			if (!m.matches()) {
				continue;
			}
			int idx = Integer.parseInt(m.group(1));
			String v = deleteItemsFavIndexedParamScalar(e.getValue());
			if (v != null && !v.isEmpty()) {
				byIndex.putIfAbsent(idx, v);
			}
		}
		return new ArrayList<>(byIndex.values());
	}

	private static String deleteItemsFavIndexedParamScalar(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			return t.isEmpty() ? null : t;
		}
		if (raw instanceof Collection<?> c && c.size() == 1) {
			return deleteItemsFavIndexedParamScalar(c.iterator().next());
		}
		String t = Objects.toString(raw, "").trim();
		return t.isEmpty() ? null : t;
	}

	private static List<Object> buildItemIdsBoundListForDeleteItemsFav(Object itemIdsSource) {
		List<Object> boundIds = new ArrayList<>();
		addItemIdLeavesFromDeleteItemsFavSource(itemIdsSource, boundIds);
		return boundIds;
	}

	private static void addItemIdLeavesFromDeleteItemsFavSource(Object itemIdsSource, List<Object> boundIds) {
		if (itemIdsSource instanceof String s) {
			addItemIdLeafForDeleteItemsFav(s, boundIds);
			return;
		}
		if (itemIdsSource instanceof Collection<?> c) {
			for (Object elem : c) {
				addItemIdLeafForDeleteItemsFav(elem, boundIds);
			}
			return;
		}
		if (itemIdsSource instanceof Object[] arr) {
			for (Object elem : arr) {
				addItemIdLeafForDeleteItemsFav(elem, boundIds);
			}
			return;
		}
		if (itemIdsSource instanceof int[] arr) {
			for (int v : arr) {
				addItemIdLeafForDeleteItemsFav(v, boundIds);
			}
			return;
		}
		if (itemIdsSource instanceof long[] arr) {
			for (long v : arr) {
				addItemIdLeafForDeleteItemsFav(v, boundIds);
			}
			return;
		}
		if (itemIdsSource instanceof short[] arr) {
			for (short v : arr) {
				addItemIdLeafForDeleteItemsFav(v, boundIds);
			}
			return;
		}
		if (itemIdsSource instanceof byte[] arr) {
			for (byte v : arr) {
				addItemIdLeafForDeleteItemsFav(v, boundIds);
			}
			return;
		}
		if (itemIdsSource instanceof char[] arr) {
			for (char v : arr) {
				addItemIdLeafForDeleteItemsFav(v, boundIds);
			}
			return;
		}
		if (itemIdsSource instanceof float[] arr) {
			for (float v : arr) {
				addItemIdLeafForDeleteItemsFav(v, boundIds);
			}
			return;
		}
		if (itemIdsSource instanceof double[] arr) {
			for (double v : arr) {
				addItemIdLeafForDeleteItemsFav(v, boundIds);
			}
			return;
		}
		if (itemIdsSource instanceof boolean[] arr) {
			for (boolean v : arr) {
				addItemIdLeafForDeleteItemsFav(v, boundIds);
			}
			return;
		}
		addItemIdLeafForDeleteItemsFav(itemIdsSource, boundIds);
	}

	private static void addItemIdLeafForDeleteItemsFav(Object raw, List<Object> boundIds) {
		if (raw == null) {
			return;
		}
		if (raw instanceof Number n) {
			boundIds.add(Long.valueOf(n.longValue()));
			return;
		}
		String s = String.valueOf(raw).trim();
		if (s.isEmpty()) {
			return;
		}
		try {
			boundIds.add(Long.valueOf(Long.parseLong(s)));
		} catch (NumberFormatException e) {
			boundIds.add(s);
		}
	}

	private static long parseArticleIdForDeleteArticleFav(Object v) {
		Object cur = v;
		for (int i = 0; i < ARTICLE_ID_UNWRAP_MAX; i++) {
			if (cur instanceof Collection<?> c) {
				if (c.size() != 1) {
					throw new BadRequestException("参数有误");
				}
				cur = c.iterator().next();
				continue;
			}
			if (cur instanceof Object[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误");
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof int[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误");
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof long[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误");
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof short[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误");
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof byte[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误");
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof char[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误");
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof float[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误");
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof double[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误");
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof boolean[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误");
				}
				cur = arr[0];
				continue;
			}
			break;
		}
		if (isArticleIdRequiredFailure(cur)) {
			throw new BadRequestException(
					"删除收藏心愿单出错.", Map.of("article_id", List.of("validation.required")), 422);
		}
		if (cur instanceof Map<?, ?>) {
			throw new BadRequestException("参数有误");
		}
		if (cur instanceof Number n) {
			return n.longValue();
		}
		if (cur instanceof String s) {
			String t = s.trim();
			try {
				return Long.parseLong(t);
			} catch (NumberFormatException e) {
				throw new BadRequestException("参数有误");
			}
		}
		throw new BadRequestException("参数有误");
	}

	private static boolean isDistributorIdRequiredFailure(Object v) {
		if (v == null) {
			return true;
		}
		if (v instanceof String s) {
			return s.trim().isEmpty();
		}
		if (v instanceof Collection<?> c) {
			return c.isEmpty();
		}
		if (v instanceof Object[] arr) {
			return arr.length == 0;
		}
		if (v instanceof int[] arr) {
			return arr.length == 0;
		}
		if (v instanceof long[] arr) {
			return arr.length == 0;
		}
		if (v instanceof short[] arr) {
			return arr.length == 0;
		}
		if (v instanceof byte[] arr) {
			return arr.length == 0;
		}
		if (v instanceof char[] arr) {
			return arr.length == 0;
		}
		if (v instanceof float[] arr) {
			return arr.length == 0;
		}
		if (v instanceof double[] arr) {
			return arr.length == 0;
		}
		if (v instanceof boolean[] arr) {
			return arr.length == 0;
		}
		return false;
	}

	private static Object resolveDistributorIdForDeleteDistributionFav(Object v) {
		Object cur = v;
		for (int i = 0; i < DISTRIBUTOR_ID_UNWRAP_MAX; i++) {
			if (cur instanceof Collection<?> c) {
				if (c.size() != 1) {
					throw new BadRequestException("参数有误", 422);
				}
				cur = c.iterator().next();
				continue;
			}
			if (cur instanceof Object[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误", 422);
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof int[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误", 422);
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof long[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误", 422);
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof short[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误", 422);
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof byte[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误", 422);
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof char[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误", 422);
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof float[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误", 422);
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof double[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误", 422);
				}
				cur = arr[0];
				continue;
			}
			if (cur instanceof boolean[] arr) {
				if (arr.length != 1) {
					throw new BadRequestException("参数有误", 422);
				}
				cur = arr[0];
				continue;
			}
			break;
		}
		if (isDistributorIdRequiredFailure(cur)) {
			throw new BadRequestException(
					"删除收藏店铺出错.", Map.of("distributor_id", List.of("validation.required")), 422);
		}
		if (cur instanceof Map<?, ?>) {
			throw new BadRequestException("参数有误", 422);
		}
		if (cur instanceof Number n) {
			if (n.longValue() == 0L) {
				throw new BadRequestException("参数有误", 422);
			}
			return Long.valueOf(n.longValue());
		}
		if (cur instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				throw new BadRequestException(
						"删除收藏店铺出错.", Map.of("distributor_id", List.of("validation.required")), 422);
			}
			if ("0".equals(t)) {
				throw new BadRequestException("参数有误", 422);
			}
			try {
				long parsed = Long.parseLong(t);
				if (parsed == 0L) {
					throw new BadRequestException("参数有误", 422);
				}
				return Long.valueOf(parsed);
			} catch (NumberFormatException e) {
				return t;
			}
		}
		throw new BadRequestException("参数有误", 422);
	}

	private static int parseItemsFavListPage(String pageRaw) {
		if (pageRaw == null || pageRaw.isBlank()) {
			return 1;
		}
		try {
			int v = Integer.parseInt(pageRaw.trim());
			return v < 1 ? 1 : v;
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static int parseItemsFavListPageSize(String pageSizeRaw) {
		if (pageSizeRaw == null || pageSizeRaw.isBlank()) {
			return 100;
		}
		try {
			int v = Integer.parseInt(pageSizeRaw.trim());
			return v < 1 ? 100 : v;
		} catch (NumberFormatException e) {
			return 100;
		}
	}

	private static int parseDistributionFavListPage(String pageRaw) {
		if (pageRaw == null || pageRaw.isBlank()) {
			return 1;
		}
		try {
			int v = Integer.parseInt(pageRaw.trim());
			return v < 1 ? 1 : v;
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static int parseDistributionFavListPageSize(String pageSizeRaw) {
		if (pageSizeRaw == null || pageSizeRaw.isBlank()) {
			return 100;
		}
		try {
			int v = Integer.parseInt(pageSizeRaw.trim());
			return v < 1 ? 100 : v;
		} catch (NumberFormatException e) {
			return 100;
		}
	}

	private static long parseMergedAuthBusinessIdForArticleFav(Map<String, Object> merged, String key) {
		String raw = Objects.toString(merged.get(key), "").trim();
		if (raw.isEmpty()) {
			throw new ResourceException("获取用户信息失败");
		}
		long v;
		try {
			v = Long.parseLong(raw);
		} catch (NumberFormatException e) {
			throw new ResourceException("获取用户信息失败");
		}
		if (v <= 0L) {
			throw new ResourceException("获取用户信息失败");
		}
		return v;
	}

	private static long parseOptionalAuthUserId(Map<String, Object> claims) {
		if (claims == null || claims.isEmpty()) {
			return 0L;
		}
		return parsePositiveLongOrZero(claims.get("user_id"));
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

	private static String coerceH5MobileInput(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			return t.isEmpty() ? null : t;
		}
		if (raw instanceof Number n) {
			if (raw instanceof Double || raw instanceof Float) {
				double d = n.doubleValue();
				if (d == Math.rint(d)) {
					return Long.toString((long) d);
				}
				return String.valueOf(raw);
			}
			return String.valueOf(n.longValue());
		}
		String t = String.valueOf(raw).trim();
		return t.isEmpty() ? null : t;
	}

	private static String trimToNull(Object raw) {
		if (raw == null) {
			return null;
		}
		String s = String.valueOf(raw).trim();
		return s.isEmpty() ? null : s;
	}

	private static long parseInvoiceIdForUpdate(String invoiceId) {
		if (invoiceId == null) {
			throw new ResourceException("缺少发票信息id");
		}
		String t = invoiceId.trim();
		if (!StringUtils.hasText(t)) {
			throw new ResourceException("缺少发票信息id");
		}
		try {
			BigDecimal bd = new BigDecimal(t);
			if (bd.scale() > 0) {
				throw new ResourceException("缺少发票信息id");
			}
			long v = bd.longValueExact();
			if (v < 1L) {
				throw new ResourceException("缺少发票信息id");
			}
			return v;
		} catch (NumberFormatException | ArithmeticException e) {
			throw new ResourceException("缺少发票信息id");
		}
	}

	private static int resolveIsDefNormalized01(Map<String, Object> b) {
		if (!b.containsKey("is_def")) {
			return 0;
		}
		Object raw = b.get("is_def");
		if (raw == null) {
			return 0;
		}
		return normalizeNonNullIsDef(raw);
	}

	private static int normalizeNonNullIsDef(Object raw) {
		if (raw instanceof Boolean b) {
			return b ? 1 : 0;
		}
		if (raw instanceof Number n) {
			double d = n.doubleValue();
			if (d == 0.0d) {
				return 0;
			}
			if (d == 1.0d) {
				return 1;
			}
			throw new ResourceException("默认地址开启错误");
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if ("0".equals(t)) {
				return 0;
			}
			if ("1".equals(t)) {
				return 1;
			}
			throw new ResourceException("默认地址开启错误");
		}
		throw new ResourceException("默认地址开启错误");
	}

	private static boolean promoterLooselyEqualsAuth(Object promoter, long authUserId) {
		return authUserId > 0L && parsePositiveLongOrZero(promoter) == authUserId;
	}

	/** 无法解析为十进制正整数商品 ID 时视为无有效商品，由服务层返回 {@code status:false}。 */
	private static long parseBrowseHistoryItemIdLenient(String raw) {
		String t = raw.trim();
		if (!StringUtils.hasText(t)) {
			return 0L;
		}
		if (!POSITIVE_ITEM_ID.matcher(t).matches()) {
			return 0L;
		}
		return Long.parseLong(t);
	}

	private static long parseSubscribeItemId(String raw) {
		if (raw == null) {
			throw new BadRequestException("商品ID不能为空");
		}
		String t = raw.trim();
		if (!StringUtils.hasText(t)) {
			throw new BadRequestException("商品ID不能为空");
		}
		if (!POSITIVE_ITEM_ID.matcher(t).matches()) {
			throw new BadRequestException("商品ID格式不正确");
		}
		return Long.parseLong(t);
	}

	private static int parseDistributorIdParam(String raw) {
		if (raw == null) {
			return 0;
		}
		String t = raw.trim();
		if (!StringUtils.hasText(t)) {
			return 0;
		}
		try {
			int v = Integer.parseInt(t);
			if (v < 0) {
				return 0;
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("分销商ID格式不正确");
		}
	}

	private static int parseDistributorIdLenientForIsSubscribe(String raw) {
		if (raw == null) {
			return 0;
		}
		String t = raw.trim();
		if (!StringUtils.hasText(t)) {
			return 0;
		}
		try {
			int v = Integer.parseInt(t);
			if (v < 0) {
				return 0;
			}
			return v;
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private static boolean buyUserIdIsTruthy(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Boolean b) {
			return b;
		}
		if (v instanceof Number n) {
			return n.longValue() != 0L;
		}
		if (v instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				return false;
			}
			return !"0".equals(t);
		}
		return true;
	}

	/**
	 * ECX-10913：创建地址的 acting user 解析。对齐 PHP
	 * MembersOwnerScopeGuard::assertActingUserBoundToAuth；Java 无导购代客体系，
	 * {@code buy_user_id} 仅允许等于登录用户（自购），指向他人一律拒绝。
	 */
	static long resolveEffectiveUserIdForCreate(Map<String, Object> b, long authUserId) {
		if (b.containsKey("promoter_user_id")
				&& promoterLooselyEqualsAuth(b.get("promoter_user_id"), authUserId)
				&& buyUserIdIsTruthy(b.get("buy_user_id"))) {
			long buyId = parsePositiveLongOrZero(b.get("buy_user_id"));
			if (buyId > 0L && buyId != authUserId) {
				throw new ResourceException("无权访问该数据");
			}
		}
		return authUserId;
	}

	private static String nullToEmptyQuery(String raw) {
		return raw == null ? "" : raw;
	}

	private static boolean resolveIsGetWxInfoFlag(Map<String, Object> body, HttpServletRequest request) {
		if (body != null && body.containsKey("isGetWxInfo")) {
			return looseTruthy(body.get("isGetWxInfo"));
		}
		return looseTruthy(request.getParameter("isGetWxInfo"));
	}

	private static boolean looseTruthy(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Boolean b) {
			return b;
		}
		if (v instanceof Number n) {
			return n.longValue() != 0L;
		}
		String s = String.valueOf(v).trim();
		if (s.isEmpty()) {
			return false;
		}
		return !"0".equals(s) && !"false".equalsIgnoreCase(s);
	}

	private static String trimLeadingTrailingShi(String city) {
		if (city == null || city.isEmpty()) {
			return city;
		}
		String s = city;
		for (;;) {
			String next = LEADING_ZH_MARKET_CHARS.matcher(s).replaceFirst("");
			next = TRAILING_ZH_MARKET_CHARS.matcher(next).replaceFirst("");
			if (next.equals(s)) {
				return s;
			}
			s = next;
		}
	}

	private static boolean promoterUserIdIsTruthyForAddressList(String promoterUserIdParam) {
		return buyUserIdIsTruthy(promoterUserIdParam);
	}

	/**
	 * ECX-10923：地址列表的 filter user 解析。对齐 PHP
	 * MembersOwnerScopeGuard::assertActingUserBoundToAuth；buy_user_id 仅允许
	 * 等于登录用户（自购），指向他人一律拒绝；不再回退 null（孤儿地址旁路）。
	 */
	static Long resolveFilterUserIdForAddressList(
			HttpServletRequest request,
			String promoterUserIdParam,
			String buyUserIdParam,
			long authUserId) {
		if (request.getParameterMap().containsKey("promoter_user_id")
				&& promoterUserIdIsTruthyForAddressList(promoterUserIdParam)
				&& promoterLooselyEqualsAuth(promoterUserIdParam, authUserId)
				&& buyUserIdIsTruthy(buyUserIdParam)) {
			long buyId = parsePositiveLongOrZero(buyUserIdParam);
			if (buyId > 0L && buyId != authUserId) {
				throw new ResourceException("无权访问该数据");
			}
		}
		return Long.valueOf(authUserId);
	}

	private static Long resolveAddressIdFilterOrNull(String addressIdParam) {
		String t = addressIdParam == null ? "" : addressIdParam.trim();
		if (t.isEmpty() || "0".equals(t)) {
			return null;
		}
		long parsed = parsePositiveLongOrZero(t);
		return parsed > 0L ? Long.valueOf(parsed) : null;
	}

	private static int parseAddressListPageParam(HttpServletRequest request) {
		if (!request.getParameterMap().containsKey("page")) {
			return 1;
		}
		String[] vals = request.getParameterMap().get("page");
		String raw = (vals == null || vals.length == 0 || vals[0] == null) ? "" : vals[0];
		String trimmed = raw.trim();
		if (trimmed.isEmpty()) {
			return 0;
		}
		try {
			return Integer.parseInt(trimmed);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private static int parseAddressListPageSizeParam(HttpServletRequest request) {
		if (!request.getParameterMap().containsKey("pageSize")) {
			return 20;
		}
		String[] vals = request.getParameterMap().get("pageSize");
		String raw = (vals == null || vals.length == 0 || vals[0] == null) ? "" : vals[0];
		String trimmed = raw.trim();
		if (trimmed.isEmpty()) {
			return 0;
		}
		try {
			return Integer.parseInt(trimmed);
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
