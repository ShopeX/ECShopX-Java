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

package cn.shopex.ecshopx.companys.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.crypto.MailSettingPasswordCodec;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.dto.MailSettingResponse;
import cn.shopex.ecshopx.companys.service.setting.CategoryPageSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.DianwuSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.GiftSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.CompanyBaseSettingService;
import cn.shopex.ecshopx.companys.service.setting.InvoiceSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ItemPriceSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ItemSalesSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ItemStartNumSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.SupplierItemStartNumSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.KujialeConfigRedisService;
import cn.shopex.ecshopx.companys.service.setting.ItemShareSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.MailSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.NostoresSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.OpenDistributorDividedSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.PickupcodeSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.RechargeSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.SelfdeliveryAddressRedisService;
import cn.shopex.ecshopx.companys.service.setting.SendOmsSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.CompanysPharmaIndustrySettingSaveService;
import cn.shopex.ecshopx.companys.service.setting.ItemStoreSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ShareParametersSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ShareSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.AllSettingsAggregateService;
import cn.shopex.ecshopx.companys.service.setting.TradeRateSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.WebUrlSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.WhitelistSettingRedisService;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAllSettingsGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAllSettingsGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCategoryPageSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCategoryPageSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCategoryPageSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCompanyBaseSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCompanyBaseSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCompanyBaseSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDianwuSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDianwuSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDianwuSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysGiftSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysGiftSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysGiftSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysInvoiceSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysInvoiceSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysInvoiceSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysItemPriceSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysItemPriceSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysItemSalesSettingBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysItemSalesSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysItemShareSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysItemShareSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysItemShareSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysItemStartNumSettingBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysItemStartNumSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysItemStoreSettingBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysItemStoreSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysKujialeConfigGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysKujialeConfigSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysKujialeConfigSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysMailSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysMailSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysMailSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysNostoresSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysNostoresSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysNostoresSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOpenDividedSettingReadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOpenDividedSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOpenDividedSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPharmaIndustrySettingSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPharmaIndustrySettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPharmaIndustrySettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPickupcodeSettingActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPickupcodeSettingBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysPickupcodeSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRechargeSettingActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRechargeSettingBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysRechargeSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSendOmsSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSendOmsSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSendOmsSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSendOmsSettingSetBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSendOmsSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSelfdeliveryAddressGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSelfdeliveryAddressGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSelfdeliveryAddressSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSelfdeliveryAddressSetBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSelfdeliveryAddressSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShareParametersSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShareParametersSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShareParametersSettingGetSuccessNullEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShareParametersSettingSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShareParametersSettingSaveBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShareParametersSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShareSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShareSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShareSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShareSettingSetBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShareSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSupplierItemStartNumSettingActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSupplierItemStartNumSettingBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysSupplierItemStartNumSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysTradeRateSettingActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysTradeRateSettingBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysTradeRateSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWebUrlSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWebUrlSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWebUrlSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWebUrlSettingSetBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWebUrlSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWhitelistSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysWhitelistSettingSaveBodyDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Companys 企业设置（管理端）", description = "企业基础/分享/分类页/发票/邮件等各类设置的读取与保存")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("companysAdminV1Setting")
@RequestMapping("/api/v1")
public class SettingController {

	/** Request attribute name set by the admin JWT filter (string literal avoids ecshopx-companys depending on ecshopx-espier). */
	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private static final String ITEM_SHARE_IS_OPEN_REQUIRED = "商品分享是否限制不能为空";
	private static final String ITEM_SHARE_IS_OPEN_INVALID = "商品分享是否限制取值无效";
	private static final String ITEM_SHARE_VALID_GRADE_REQUIRED = "可分享会员等级至少选择一个";
	private static final String ITEM_SHARE_MSG_REQUIRED = "分享限制提示语不能为空";
	private static final String ITEM_SHARE_MSG_TOO_LONG = "分享限制提示语不能超过20个字";
	private static final String ITEM_SHARE_PAGE_REQUIRED = "分享跳转页面不能为空";
	private static final String ITEM_SHARE_SAVE_FAILED = "保存商品分享设置失败";

	private static final String MAIL_SETTING_SMTP_PORT_REQUIRED = "SMTP端口不能为空";
	private static final String MAIL_SETTING_RELAY_HOST_REQUIRED = "SMTP服务器地址不能为空";
	private static final String MAIL_SETTING_SENDER_REQUIRED_OR_INVALID = "发件人邮箱不能为空且格式正确";
	private static final String MAIL_SETTING_USER_REQUIRED = "SMTP用户名不能为空";
	private static final String MAIL_SETTING_PASSWORD_REQUIRED = "SMTP密码不能为空";

	private static final String NOSTORES_STATUS_REQUIRED = "设置状态不能为空";

	private static final String[] SHARE_SETTING_SCENES = {
		"index", "planting", "itemlist", "group", "seckill", "coupon"
	};
	private static final String[] SHARE_SETTING_FIELDS = {"title", "desc", "imageUrl"};

	private final ItemShareSettingRedisService itemShareSettingRedisService;
	private final ItemStoreSettingRedisService itemStoreSettingRedisService;
	private final ItemSalesSettingRedisService itemSalesSettingRedisService;
	private final ShareSettingRedisService shareSettingRedisService;
	private final CategoryPageSettingRedisService categoryPageSettingRedisService;
	private final DianwuSettingRedisService dianwuSettingRedisService;
	private final GiftSettingRedisService giftSettingRedisService;
	private final CompanyBaseSettingService companyBaseSettingService;
	private final InvoiceSettingRedisService invoiceSettingRedisService;
	private final ItemPriceSettingRedisService itemPriceSettingRedisService;
	private final ItemStartNumSettingRedisService itemStartNumSettingRedisService;
	private final SupplierItemStartNumSettingRedisService supplierItemStartNumSettingRedisService;
	private final KujialeConfigRedisService kujialeConfigRedisService;
	private final MailSettingRedisService mailSettingRedisService;
	private final MailSettingPasswordCodec mailSettingPasswordCodec;
	private final WhitelistSettingRedisService whitelistSettingRedisService;
	private final NostoresSettingRedisService nostoresSettingRedisService;
	private final OpenDistributorDividedSettingRedisService openDistributorDividedSettingRedisService;
	private final PickupcodeSettingRedisService pickupcodeSettingRedisService;
	private final RechargeSettingRedisService rechargeSettingRedisService;
	private final SendOmsSettingRedisService sendOmsSettingRedisService;
	private final SelfdeliveryAddressRedisService selfdeliveryAddressRedisService;
	private final CompanysPharmaIndustrySettingSaveService companysPharmaIndustrySettingSaveService;
	private final WebUrlSettingRedisService webUrlSettingRedisService;
	private final ShareParametersSettingRedisService shareParametersSettingRedisService;
	private final TradeRateSettingRedisService tradeRateSettingRedisService;
	private final AllSettingsAggregateService allSettingsAggregateService;

	public SettingController(
			ItemShareSettingRedisService itemShareSettingRedisService,
			ItemStoreSettingRedisService itemStoreSettingRedisService,
			ItemSalesSettingRedisService itemSalesSettingRedisService,
			ShareSettingRedisService shareSettingRedisService,
			CategoryPageSettingRedisService categoryPageSettingRedisService,
			DianwuSettingRedisService dianwuSettingRedisService,
			GiftSettingRedisService giftSettingRedisService,
			CompanyBaseSettingService companyBaseSettingService,
			InvoiceSettingRedisService invoiceSettingRedisService,
			ItemPriceSettingRedisService itemPriceSettingRedisService,
			ItemStartNumSettingRedisService itemStartNumSettingRedisService,
			SupplierItemStartNumSettingRedisService supplierItemStartNumSettingRedisService,
			KujialeConfigRedisService kujialeConfigRedisService,
			MailSettingRedisService mailSettingRedisService,
			MailSettingPasswordCodec mailSettingPasswordCodec,
			WhitelistSettingRedisService whitelistSettingRedisService,
			NostoresSettingRedisService nostoresSettingRedisService,
			OpenDistributorDividedSettingRedisService openDistributorDividedSettingRedisService,
			PickupcodeSettingRedisService pickupcodeSettingRedisService,
			RechargeSettingRedisService rechargeSettingRedisService,
			SendOmsSettingRedisService sendOmsSettingRedisService,
			SelfdeliveryAddressRedisService selfdeliveryAddressRedisService,
			CompanysPharmaIndustrySettingSaveService companysPharmaIndustrySettingSaveService,
			WebUrlSettingRedisService webUrlSettingRedisService,
			ShareParametersSettingRedisService shareParametersSettingRedisService,
			TradeRateSettingRedisService tradeRateSettingRedisService,
			AllSettingsAggregateService allSettingsAggregateService) {
		this.itemShareSettingRedisService = itemShareSettingRedisService;
		this.itemStoreSettingRedisService = itemStoreSettingRedisService;
		this.itemSalesSettingRedisService = itemSalesSettingRedisService;
		this.shareSettingRedisService = shareSettingRedisService;
		this.categoryPageSettingRedisService = categoryPageSettingRedisService;
		this.dianwuSettingRedisService = dianwuSettingRedisService;
		this.giftSettingRedisService = giftSettingRedisService;
		this.companyBaseSettingService = companyBaseSettingService;
		this.invoiceSettingRedisService = invoiceSettingRedisService;
		this.itemPriceSettingRedisService = itemPriceSettingRedisService;
		this.itemStartNumSettingRedisService = itemStartNumSettingRedisService;
		this.supplierItemStartNumSettingRedisService = supplierItemStartNumSettingRedisService;
		this.kujialeConfigRedisService = kujialeConfigRedisService;
		this.mailSettingRedisService = mailSettingRedisService;
		this.mailSettingPasswordCodec = mailSettingPasswordCodec;
		this.whitelistSettingRedisService = whitelistSettingRedisService;
		this.nostoresSettingRedisService = nostoresSettingRedisService;
		this.openDistributorDividedSettingRedisService = openDistributorDividedSettingRedisService;
		this.pickupcodeSettingRedisService = pickupcodeSettingRedisService;
		this.rechargeSettingRedisService = rechargeSettingRedisService;
		this.sendOmsSettingRedisService = sendOmsSettingRedisService;
		this.selfdeliveryAddressRedisService = selfdeliveryAddressRedisService;
		this.companysPharmaIndustrySettingSaveService = companysPharmaIndustrySettingSaveService;
		this.webUrlSettingRedisService = webUrlSettingRedisService;
		this.shareParametersSettingRedisService = shareParametersSettingRedisService;
		this.tradeRateSettingRedisService = tradeRateSettingRedisService;
		this.allSettingsAggregateService = allSettingsAggregateService;
	}

	@Operation(
			summary = "设置当前企业的基础设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：query 首个非空白值并入、body 覆盖后取 4 键白名单"
							+ "（community_config/withdraw_bank/consumer_hotline/customer_switch）。"
							+ " upsert（@Transactional）：存在行逐键 patch + 刷新 updated（0 行/重查空报「未查询到更新数据」"
							+ "HTTP 200+422）；无行 INSERT（created/updated=当前秒）。"
							+ " community_config/withdraw_bank：truthy 才写（Map/List JSON 序列化；字符串须 JSON 对象/数组文本，"
							+ "否则「{key} 格式错误」；非 truthy 静默忽略）；consumer_hotline：truthy 才写（trim，无法清空）；"
							+ "customer_switch：键出现即处理（Number/数字字符串转 int；null/Boolean/非法报「customer_switch 格式错误」）。"
							+ " fapiao_config/fapiao_switch 本接口不可改。成功 data=重查行 9 键（withdraw_bank 剔除 groupskf/pintuan）。",
			operationId = "company.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "基础设置请求体（4 键白名单；键出现才处理；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysCompanyBaseSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-setting",
															summary = "保存社区/银行/客服设置",
															value =
																	"{\"community_config\":{\"community_switch\":1},\"withdraw_bank\":{\"bank_list\":[\"ICBC\",\"CCB\"]},\"consumer_hotline\":\"400-000-0000\",\"customer_switch\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=保存后 9 键；"
								+ "业务失败也走 HTTP 200：data.status_code=422（未查询到更新数据 / community_config 格式错误 /"
								+ " withdraw_bank 格式错误 / customer_switch 格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysCompanyBaseSettingSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 9 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,"
															+ "\"community_config\":{\"community_switch\":1},"
															+ "\"withdraw_bank\":{\"bank_list\":[\"ICBC\",\"CCB\"]},"
															+ "\"consumer_hotline\":\"400-000-0000\",\"customer_switch\":1,"
															+ "\"fapiao_config\":{\"fapiao_type\":\"normal\"},\"fapiao_switch\":0,"
															+ "\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-json",
											summary = "community_config 非 JSON 对象/数组文本（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"community_config 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-switch",
											summary = "customer_switch null/布尔/非数字",
											value = "{\"data\":{\"message\":\"customer_switch 格式错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【company.setting.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用，事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "company.setting.set")
	@PostMapping(value = "/company/setting", name = "设置当前企业的基础设置")
	public ApiResult<Map<String, Object>> setSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		LinkedHashMap<String, Object> present = new LinkedHashMap<>();
		for (String key :
				new String[] {"community_config", "withdraw_bank", "consumer_hotline", "customer_switch"}) {
			if (merged.containsKey(key)) {
				present.put(key, merged.get(key));
			}
		}
		Map<String, Object> result = companyBaseSettingService.upsertCompanySetting(companyId, present);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "获取当前企业的基础设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。读 companys_setting 表（主键 company_id）。"
							+ " **双模式**：4 个 query 均为存在性探测开关（trim 非空且非 \"0\" 即 truthy，值本身不参与业务）——"
							+ "全部非 truthy → 全量 toApiMap 9 键（community_config/withdraw_bank/fapiao_config JSON 解析，"
							+ "空/失败 null；withdraw_bank 剔除 groupskf/pintuan；customer_switch/fapiao_switch null 归 0；"
							+ "查无行 data={}）；任一 truthy → **仅返回 truthy 探测键子集**"
							+ "（community_config/withdraw_bank：已设置 true 否则 []；consumer_hotline：true 否则 \"\"；"
							+ "customer_switch：int，查无行 0）。"
							+ " 副作用：无（只读 DB）。无业务失败分支。",
			operationId = "company.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data=全量 9 键 / 探测键子集 / 查无行 {}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysCompanyBaseSettingGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-full",
											summary = "无探测参数（全量 9 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,"
															+ "\"community_config\":{\"community_switch\":1},"
															+ "\"withdraw_bank\":{\"bank_list\":[\"ICBC\",\"CCB\"]},"
															+ "\"consumer_hotline\":\"400-000-0000\",\"customer_switch\":1,"
															+ "\"fapiao_config\":{\"fapiao_type\":\"normal\"},\"fapiao_switch\":0,"
															+ "\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "success-probe",
											summary = "探测 community_config=1&consumer_hotline=1（仅 2 键，值为存在性标记）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"community_config\":true,"
															+ "\"consumer_hotline\":true}}"),
									@ExampleObject(
											name = "success-probe-unset",
											summary = "探测未设置项（community_config=[]，consumer_hotline=\"\"）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"community_config\":[],"
															+ "\"consumer_hotline\":\"\"}}"),
									@ExampleObject(
											name = "success-no-row",
											summary = "查无设置行且无探测（data={}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【company.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用；JSON 列解析失败已静默归 null）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "company.setting.get")
	@GetMapping(value = "/company/setting", name = "获取当前企业的基础设置")
	public ApiResult<Map<String, Object>> getSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "社区设置存在性探测（trim 非空且非 \"0\" 生效；生效后 data 仅含 truthy 探测键，本键值=已设置 true / 未设置 []）",
					example = "1")
			@RequestParam(name = "community_config", required = false) String communityConfig,
			@Parameter(
					description = "提现银行设置存在性探测（同 community_config 规则：true / []）",
					example = "1")
			@RequestParam(name = "withdraw_bank", required = false) String withdrawBank,
			@Parameter(
					description = "客服电话存在性探测（truthy 生效；本键值=已设置 true / 未设置 \"\"）",
					example = "1")
			@RequestParam(name = "consumer_hotline", required = false) String consumerHotline,
			@Parameter(
					description = "客服开关探测（truthy 生效；本键值=开关 int，查无行 0）",
					example = "1")
			@RequestParam(name = "customer_switch", required = false) String customerSwitch) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data =
				companyBaseSettingService.getSetting(
						companyId, communityConfig, withdrawBank, consumerHotline, customerSwitch);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "设置分享设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：query 首个非空白值并入、body 覆盖。"
							+ "白名单：仅 6 场景键 index/planting/itemlist/group/seckill/coupon，场景值为对象时仅取内层"
							+ " title/desc/imageUrl（存在的键，值原样透传不校验类型）；场景值非对象时改读平铺键 scene.field"
							+ "（18 个）；空内层不落库；其余键忽略。country_code：String 原样 / 其他非 null 值 String.valueOf；"
							+ "null/空白回落 zh-CN，否则 trim（不校验 langue.list）。"
							+ "副作用：整键覆盖写 Redis shareSetting:{companyId}，**仅存当前语言切片，其他语言切片丢失**；"
							+ "序列化/Redis 写异常吞掉（仅 log.error）仍返回 status=true。"
							+ "langue.list 未配置 → HTTP 200 + data.status_code=422；"
							+ "@Activated(share.setting.set) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "share.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysShareSettingSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "nested",
														summary = "嵌套场景对象（仅存在的内层键落库）",
														value =
																"{\"country_code\":\"zh-CN\","
																		+ "\"index\":{\"title\":\"好物推荐\",\"desc\":\"分享描述\","
																		+ "\"imageUrl\":\"https://example.com/share-index.png\"},"
																		+ "\"coupon\":{\"title\":\"优惠券\"}}"),
												@ExampleObject(
														name = "flat",
														summary = "平铺键通道（场景键非对象时读取 scene.field）",
														value =
																"{\"country_code\":\"en-CN\",\"index.title\":\"Home\","
																		+ "\"index.desc\":\"Share\","
																		+ "\"index.imageUrl\":\"https://example.com/share-index.png\"}"),
												@ExampleObject(
														name = "empty",
														summary = "空体（写入当前语言空切片，仍返回 status=true）",
														value = "{}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true"
								+ "（写异常被吞掉时仍为 true，不保证写入成功）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（不存在的多语言配置,请检查 application.yml 中 langue.list 配置）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysShareSettingSetSuccessEnvelopeDoc.class,
													CompanysShareSettingSetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-langue-422",
											summary = "langue.list 未配置（HTTP 仍 200，status_code=422）",
											value =
													"{\"data\":{\"message\":\"不存在的多语言配置,请检查 application.yml 中 langue.list 配置\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【share.setting.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "share.setting.set")
	@PostMapping(value = "/share/setting", name = "设置分享设置")
	public ApiResult<Map<String, Object>> setShareSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> nested = buildShareSettingNestedWhitelist(merged);
		String countryCodeRaw =
				merged == null
						? null
						: (merged.get("country_code") instanceof String s
								? s
								: merged.get("country_code") == null
										? null
										: String.valueOf(merged.get("country_code")));
		shareSettingRedisService.saveSingleLangWholeKeyReplace(companyId, nested, countryCodeRaw);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@Operation(
			summary = "获取分享设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。只读，无副作用。data 恒 6 场景键"
							+ "（index/planting/itemlist/group/seckill/coupon，缺省各 {title:\"\",desc:\"\",imageUrl:\"\"}），"
							+ "再被 country_code 对应语言切片**整键覆盖**（非逐字段合并，内层键可缺失）；"
							+ "切片全键透传，遗留/外部写入可引入其余顶层键。country_code 不校验 langue.list，"
							+ "null/空白回落 zh-CN，切片不存在时仅返回缺省值。"
							+ "langue.list 未配置 → HTTP 200 + data.status_code=422；Redis 读取异常未捕获 → 500；"
							+ "JSON 解析失败静默归缺省。@Activated(share.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "share.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 6 场景键（语言切片整键覆盖）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（不存在的多语言配置,请检查 application.yml 中 langue.list 配置）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysShareSettingGetSuccessEnvelopeDoc.class,
													CompanysShareSettingGetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未设置/切片不存在（恒 6 场景缺省值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"index\":{\"title\":\"\",\"desc\":\"\",\"imageUrl\":\"\"},"
															+ "\"planting\":{\"title\":\"\",\"desc\":\"\",\"imageUrl\":\"\"},"
															+ "\"itemlist\":{\"title\":\"\",\"desc\":\"\",\"imageUrl\":\"\"},"
															+ "\"group\":{\"title\":\"\",\"desc\":\"\",\"imageUrl\":\"\"},"
															+ "\"seckill\":{\"title\":\"\",\"desc\":\"\",\"imageUrl\":\"\"},"
															+ "\"coupon\":{\"title\":\"\",\"desc\":\"\",\"imageUrl\":\"\"}}}"),
									@ExampleObject(
											name = "success-configured",
											summary = "zh-CN 切片命中（整键覆盖，内层键可缺失；其余场景仍缺省）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"index\":{\"title\":\"好物推荐\",\"desc\":\"分享描述\","
															+ "\"imageUrl\":\"https://example.com/share-index.png\"},"
															+ "\"planting\":{\"title\":\"\",\"desc\":\"\",\"imageUrl\":\"\"},"
															+ "\"itemlist\":{\"title\":\"商品列表\"},"
															+ "\"group\":{\"title\":\"\",\"desc\":\"\",\"imageUrl\":\"\"},"
															+ "\"seckill\":{\"title\":\"\",\"desc\":\"\",\"imageUrl\":\"\"},"
															+ "\"coupon\":{\"title\":\"优惠券\",\"desc\":\"领券分享\","
															+ "\"imageUrl\":\"https://example.com/share-coupon.png\"}}}"),
									@ExampleObject(
											name = "fail-langue-422",
											summary = "langue.list 未配置（HTTP 仍 200，status_code=422）",
											value =
													"{\"data\":{\"message\":\"不存在的多语言配置,请检查 application.yml 中 langue.list 配置\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【share.setting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
								+ "Redis 读取异常（DataAccessException）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "share.setting.get")
	@GetMapping(value = "/share/setting", name = "获取分享设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getShareSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"语言标签（可选；null/空白回落 zh-CN，否则 trim 原样作存储根下切片键，"
									+ "不校验 langue.list；切片不存在时仅返回 6 场景缺省值。"
									+ "配置缺省支持 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU）",
					example = "zh-CN",
					schema = @Schema(type = "string"))
			@RequestParam(name = "country_code", required = false) String countryCode) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data = shareSettingRedisService.getEffective(companyId, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "配置固定的自提地址",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog POST 写店铺日志。"
							+ " @Activated(routeAlias=company.selfdelivery.set.address)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " POST 双通道：query（首值非空白）与 JSON body 经 CompanysAdminRequestMerge 合并，同名键 body 优先；"
							+ "@FlexibleBody(required=false)。仅读 addreeList 一键（**源码拼写 addree**）："
							+ "缺失/null/空数组/非数组/元素非对象 →「地址参数有误」422（query 字符串形态无法构成数组，须 JSON body）。"
							+ " 行 5 键必填（null 或 String.valueOf trim 空）：username「收货人姓名不能为空」/telephone「手机号不能为空」/"
							+ "regions_id「地区不能为空」/adrdetail「详细地址不能为空」/regions「地区不能为空」（均 422）；其余键原样透传存储。"
							+ " 整表覆盖写 Redis selfDeliveryAddress:{companyId}（序列化/写入异常吞掉仍返回 status=true）。"
							+ " 成功 data 恒 1 键 status=true（不回显保存值）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 200+500+code；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：Redis 整表覆盖写；无数据库写、无第三方网络。",
			operationId = "company.selfdelivery.set.address",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "配置固定的自提地址请求体（addreeList 必填数组，行 5 键必填；空体报「地址参数有误」）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysSelfdeliveryAddressSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set",
															summary = "配置一条自提地址",
															value =
																	"{\"addreeList\":[{\"username\":\"张三\",\"telephone\":\"13800138000\","
																			+ "\"regions_id\":\"310100\",\"adrdetail\":\"某某路 100 号\","
																			+ "\"regions\":[\"上海市\",\"上海市\",\"黄浦区\"]}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（地址参数有误 / 收货人姓名不能为空 / 手机号不能为空 / 地区不能为空 / 详细地址不能为空）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysSelfdeliveryAddressSetSuccessEnvelopeDoc.class,
													CompanysSelfdeliveryAddressSetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 恒 1 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "addreeList 缺失/非数组/空（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"地址参数有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-username",
											summary = "行 username 缺失",
											value = "{\"data\":{\"message\":\"收货人姓名不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "company.selfdelivery.set.address")
	@PostMapping(value = "/setting/selfdelivery", name = "配置固定的自提地址")
	public ApiResult<Map<String, Object>> setSelfdeliveryAddress(
			HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		List<Map<String, Object>> list = normalizeSelfdeliveryAddreeList(merged);
		if (list.isEmpty()) {
			throw new BadRequestException("地址参数有误");
		}
		validateSelfdeliveryRows(list);
		selfdeliveryAddressRedisService.saveWholeList(companyId, list);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@Operation(
			summary = "获取自提地址配置",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 跳过 GET。"
							+ " @Activated(routeAlias=company.selfdelivery.get.address)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " 无请求参数。读 Redis selfDeliveryAddress:{companyId}：缺失/空白 → []；"
							+ "JSON 数组 → 行列表；单 Map 回退 [map]；解析失败 → []（静默）。"
							+ " **行 Map 透传**（保存侧原样写入）：5 个固定键由保存侧 validateSelfdeliveryRows 证实必填——"
							+ "username（收货人姓名）/telephone（手机号）/regions_id（地区 ID）/adrdetail（详细地址）/regions（地区），"
							+ "值原样透传；其余保存时传入的键运行时原样返回。"
							+ " 无业务 422 形态（读取不抛业务异常）；401 Dingo（过滤器/拦截器）或包装 401001（控制器）；"
							+ "403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：Redis 只读；无写库、无第三方网络。",
			operationId = "company.selfdelivery.get.address")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 为地址行数组（未配置/解析失败 []；"
								+ "行 5 固定键 + 透传键）。@Activated 失败也走 HTTP 200：data.message + data.status_code=500 + data.code。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysSelfdeliveryAddressGetSuccessEnvelopeDoc.class,
													CompanysSelfdeliveryAddressGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "地址列表（行 5 固定键，值原样透传）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"username\":\"张三\","
															+ "\"telephone\":\"13800138000\",\"regions_id\":\"310100\","
															+ "\"adrdetail\":\"某某路 100 号\",\"regions\":[\"上海市\",\"上海市\",\"黄浦区\"]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置（[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "company.selfdelivery.get.address")
	@GetMapping(value = "/setting/selfdelivery", name = "获取自提地址配置")
	public ApiResult<List<Map<String, Object>>> getSelfdeliveryAddress(HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		List<Map<String, Object>> data = selfdeliveryAddressRedisService.readWholeList(companyId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "配置外部链接",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog POST 写店铺日志。"
							+ " @Activated(routeAlias=company.setting.weburl.set)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " POST 双通道：query（首值非空白）与 JSON body 经 CompanysAdminRequestMerge 合并，同名键 body 优先；"
							+ "@FlexibleBody(required=false)。仅读 FOUR_KEYS 四键：mycoach/aftersales/classhour/arranged，"
							+ "值原样透传（通常为 URL 字符串），其余键忽略；**未传键会被重置为 null**。"
							+ " 整键覆盖写 Redis webUrlSetting:{companyId}（序列化/写入异常吞掉仍返回 fourKeys）。"
							+ " 成功 data 恒 4 键（归一后回显，缺失 null）。"
							+ " 无业务 422 形态；@Activated 200+500+code；401 Dingo（过滤器/拦截器）或包装 401001（控制器）；"
							+ "403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：Redis 整键覆盖写；无数据库写、无第三方网络。",
			operationId = "company.setting.weburl.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "配置外部链接请求体（仅四键生效；可改用等价 query 传参；未传键重置 null）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysWebUrlSettingSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set",
															summary = "配置教练与售后链接（其余键重置 null）",
															value =
																	"{\"mycoach\":\"https://example.com/mycoach\","
																			+ "\"aftersales\":\"https://example.com/aftersales\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 4 键（mycoach/aftersales/classhour/arranged，缺失 null）。"
								+ "@Activated 失败也走 HTTP 200：data.message + data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWebUrlSettingSetSuccessEnvelopeDoc.class,
													CompanysWebUrlSettingSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 恒 4 键回显）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"mycoach\":\"https://example.com/mycoach\","
															+ "\"aftersales\":\"https://example.com/aftersales\",\"classhour\":null,\"arranged\":null}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "company.setting.weburl.set")
	@PostMapping(value = "/setting/weburl", name = "配置外部链接")
	public ApiResult<Map<String, Object>> saveWebUrlSetting(
			HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> fourKeys = webUrlSettingRedisService.buildFourKeysFromMerged(merged);
		webUrlSettingRedisService.saveFourKeys(companyId, fourKeys);
		return ApiResult.ok(fourKeys);
	}

	@Operation(
			summary = "获取外部链接配置",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 跳过 GET。"
							+ " @Activated(routeAlias=company.setting.weburl.get)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " 无请求参数。读 Redis webUrlSetting:{companyId}，**多形态透传**（readPayload）："
							+ "常规存储为保存侧 FOUR_KEYS 四键对象——mycoach/aftersales/classhour/arranged（值原样透传，保存缺失存 null）；"
							+ "JSON 对象→Map / 数组→List / 标量→标量 / JSON null→null；"
							+ "Redis 缺失/空白/读取失败 → []；解析失败 → null（均静默）。"
							+ " 无业务 422 形态；401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：Redis 只读；无写库、无第三方网络。",
			operationId = "company.setting.weburl.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 多形态透传"
								+ "（常规四键对象 mycoach/aftersales/classhour/arranged；亦可能数组/标量/null；未配置/读取失败 []）。"
								+ "@Activated 失败也走 HTTP 200：data.message + data.status_code=500 + data.code。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWebUrlSettingGetSuccessEnvelopeDoc.class,
													CompanysWebUrlSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-four-keys",
											summary = "常规四键对象（值原样透传）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"mycoach\":\"https://example.com/mycoach\","
															+ "\"aftersales\":\"https://example.com/aftersales\",\"classhour\":null,\"arranged\":null}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置/读取失败（[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "company.setting.weburl.get")
	@GetMapping(value = "/setting/weburl", name = "获取外部链接配置")
	public ApiResult<Object> getWebUrlSetting(HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		return ApiResult.ok(webUrlSettingRedisService.readPayload(companyId));
	}

	@Operation(
			summary = "评价状态读写",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。**共享 GET+POST 映射**（同一 handler；springdoc 对 POST 自动去重"
							+ " operationId 加 _1 后缀；操作级 requestBody 同时出现在 GET 与 POST）。"
							+ "双通道：query 首个非空白值并入、body 覆盖；query 空白特例：parameterMap 含 rate_status"
							+ " 但 merge 丢弃空白值时回填原始首值或 \"\"。**键存在且非 null → 写分支**"
							+ "（归一：Boolean 原值；数值 0→true/非0→false；字符串 \"true\"→true、\"\"→false、"
							+ "零值数值串→true、其余→false；结构化类型→false；整键覆盖写 Redis"
							+ " TradeRateSetting:{companyId} 并回显；**序列化/写异常吞掉仍回显**）；"
							+ "否则读分支（null/空白 → {rate_status:false}；命中对象透传；"
							+ "**JSON 解析失败 → data 键省略**，响应仅 code/msg）。无 422 业务分支；"
							+ "Redis 读取异常未捕获 → 500。"
							+ "@Activated(trade.rate.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "trade.rate.setting.get",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysTradeRateSettingBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "write-true",
														summary = "写分支：Boolean true → 归一 true",
														value = "{\"rate_status\":true}"),
												@ExampleObject(
														name = "read",
														summary = "读分支：空体/键缺失",
														value = "{}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 读缺省/写回显 {rate_status}"
								+ "（读命中透传 Map；**读解析失败 data 键省略**）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysTradeRateSettingSuccessEnvelopeDoc.class,
													CompanysTradeRateSettingActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-read-default",
											summary = "读分支未设置（缺省 false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"rate_status\":false}}"),
									@ExampleObject(
											name = "success-write-echo",
											summary = "写分支归一回显",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"rate_status\":true}}"),
									@ExampleObject(
											name = "success-read-parse-fail",
											summary = "读解析失败（data 键省略，NON_NULL）",
											value = "{\"code\":200,\"msg\":\"success\"}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.rate.setting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
								+ "Redis 读取异常（DataAccessException）未捕获也走此形态（写异常被吞掉，不在此列）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "trade.rate.setting.get")
	@RequestMapping(
			value = "/traderate/setting",
			method = {RequestMethod.GET, RequestMethod.POST},
			name = "评价状态读写")
	public ApiResult<Object> rateSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		overlayRateStatusFromParameterMap(request, merged);
		Map<String, Object> data = tradeRateSettingRedisService.rateSetting(companyId, merged);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "获取白名单设置状态",
			parameters = {
				@Parameter(
						name = "whitelist_status",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "白名单开关（可选；**键出现且非 null 即触发条件写入**——含显式空串（overlay 补入）；"
								+ "仅 Boolean true 或字面量 \"true\"（区分大小写）存 true，其余存 false）",
						example = "true"),
				@Parameter(
						name = "whitelist_tips",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "白名单拦截提示语（可选；键出现且非 null 即触发条件写入；String.valueOf 后 trim，"
								+ "空串归默认「登录失败，手机号不在白名单内！」）",
						example = "登录失败，手机号不在白名单内！")
			},
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。无 body；query 首个非空白值并入，whitelist_status/whitelist_tips"
							+ " 显式空串也经 overlay 补入。**无参 GET 为纯读**：读 Redis WhitelistSetting:{companyId}，"
							+ "status 仅 Boolean true 或字面量 \"true\"（区分大小写）→true，其余→false；"
							+ "tips 缺失/null/trim 空→默认「登录失败，手机号不在白名单内！」；"
							+ "无值/解析或 Redis 读取异常静默归 {false,默认文案}。data 恒 2 键。"
							+ "**带 whitelist_status/whitelist_tips query 键（非 null）时触发条件写入**："
							+ "归一后覆盖 SET 两键配置（序列化/Redis 写入异常「保存白名单设置失败」HTTP 200+422）。"
							+ "副作用：无参时无；带上述 query 键时覆盖写 Redis。",
			operationId = "companys.member.whitelist.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={whitelist_status:布尔,whitelist_tips:字符串}"
								+ "（未设置/读取异常归 {false,默认文案}）；带 query 写键时业务失败也走 HTTP 200："
								+ "data.status_code=422（保存白名单设置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWhitelistSettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未设置/读取异常（false + 默认文案）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"whitelist_status\":false,"
															+ "\"whitelist_tips\":\"登录失败，手机号不在白名单内！\"}}"),
									@ExampleObject(
											name = "success-configured",
											summary = "已开启白名单（自定义提示语）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"whitelist_status\":true,"
															+ "\"whitelist_tips\":\"仅限内部会员登录\"}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "带 query 写键时序列化/Redis 写入失败（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"保存白名单设置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value =
														"{\"code\":403,\"msg\":\"您没有操作权限【member.whitelist.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（读取/解析异常已静默归默认；写入异常已捕获为 200+422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.whitelist.setting.get")
	@GetMapping(value = "/member/whitelist/setting", name = "获取白名单设置状态")
	public ApiResult<Map<String, Object>> getWhitelistSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		return handleWhitelistSetting(request, null);
	}

	@Operation(
			summary = "设置白名单状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：query 首个非空白值并入、body 覆盖；"
							+ "whitelist_status/whitelist_tips 显式空串也经 overlay 补入。仅读此两键（其余键忽略）："
							+ "**两键均缺失/null 时纯读回显不写入**；任一键非 null 触发条件写入——"
							+ "status 仅 Boolean true 或字面量 \"true\"（区分大小写）存 true，其余存 false；"
							+ "tips String.valueOf 后 trim，空串归默认「登录失败，手机号不在白名单内！」；"
							+ "缺失键沿用已存归一值。先读 Redis WhitelistSetting:{companyId}（异常静默归默认），"
							+ "写入时覆盖 SET 两键配置（序列化/Redis 写入异常「保存白名单设置失败」HTTP 200+422）。"
							+ "成功 data 恒 {whitelist_status:布尔,whitelist_tips:字符串}（与 GET 同形）。",
			operationId = "companys.member.whitelist.setting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "白名单设置（whitelist_status/whitelist_tips 两键；均缺失/null 等价读回显）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysWhitelistSettingSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "write-on",
														summary = "开启白名单（自定义提示语）",
														value =
																"{\"whitelist_status\":true,\"whitelist_tips\":\"仅限内部会员登录\"}"),
												@ExampleObject(
														name = "write-off",
														summary = "关闭白名单（tips 空串归默认）",
														value = "{\"whitelist_status\":false,\"whitelist_tips\":\"\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={whitelist_status:布尔,whitelist_tips:字符串}"
								+ "（写入后回显；两键均缺失时为当前配置读回显）；业务失败也走 HTTP 200："
								+ "data.status_code=422（保存白名单设置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWhitelistSettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-write-on",
											summary = "开启白名单（自定义提示语）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"whitelist_status\":true,"
															+ "\"whitelist_tips\":\"仅限内部会员登录\"}}"),
									@ExampleObject(
											name = "success-write-off",
											summary = "关闭白名单（tips 空串归默认文案）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"whitelist_status\":false,"
															+ "\"whitelist_tips\":\"登录失败，手机号不在白名单内！\"}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "序列化/Redis 写入失败（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"保存白名单设置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value =
														"{\"code\":403,\"msg\":\"您没有操作权限【member.whitelist.setting.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（读取/解析异常已静默归默认；写入异常已捕获为 200+422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.whitelist.setting.set")
	@PostMapping(value = "/member/whitelist/setting", name = "设置白名单状态")
	public ApiResult<Map<String, Object>> saveWhitelistSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		return handleWhitelistSetting(request, body);
	}

	private static void overlayWhitelistKeysFromParameterMap(
			HttpServletRequest request, Map<String, Object> merged) {
		Map<String, String[]> parameterMap = request.getParameterMap();
		for (String key : new String[] {"whitelist_status", "whitelist_tips"}) {
			if (!parameterMap.containsKey(key)) {
				continue;
			}
			if (merged.containsKey(key)) {
				continue;
			}
			String[] arr = parameterMap.get(key);
			String raw = (arr != null && arr.length > 0 && arr[0] != null) ? arr[0] : "";
			merged.put(key, raw);
		}
	}

	private static void overlayPickupcodeStatusFromParameterMap(
			HttpServletRequest request, Map<String, Object> merged) {
		Map<String, String[]> parameterMap = request.getParameterMap();
		for (String key : new String[] {"pickupcode_status"}) {
			if (!parameterMap.containsKey(key)) {
				continue;
			}
			if (merged.containsKey(key)) {
				continue;
			}
			String[] arr = parameterMap.get(key);
			String raw = (arr != null && arr.length > 0 && arr[0] != null) ? arr[0] : "";
			merged.put(key, raw);
		}
	}

	private static void overlayRechargeStatusFromParameterMap(
			HttpServletRequest request, Map<String, Object> merged) {
		Map<String, String[]> parameterMap = request.getParameterMap();
		for (String key : new String[] {"recharge_status"}) {
			if (!parameterMap.containsKey(key)) {
				continue;
			}
			if (merged.containsKey(key)) {
				continue;
			}
			String[] arr = parameterMap.get(key);
			String raw = (arr != null && arr.length > 0 && arr[0] != null) ? arr[0] : "";
			merged.put(key, raw);
		}
	}

	private static void overlayRateStatusFromParameterMap(
			HttpServletRequest request, Map<String, Object> merged) {
		Map<String, String[]> parameterMap = request.getParameterMap();
		for (String key : new String[] {"rate_status"}) {
			if (!parameterMap.containsKey(key)) {
				continue;
			}
			if (merged.containsKey(key)) {
				continue;
			}
			String[] arr = parameterMap.get(key);
			String raw = (arr != null && arr.length > 0 && arr[0] != null) ? arr[0] : "";
			merged.put(key, raw);
		}
	}

	private ApiResult<Map<String, Object>> handleWhitelistSetting(
			HttpServletRequest request, Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		overlayWhitelistKeysFromParameterMap(request, merged);
		return ApiResult.ok(whitelistSettingRedisService.getMergedConfig(companyId, merged));
	}

	@Operation(
			summary = "预售提货码状态读写",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 跳过 GET。"
							+ " @Activated(routeAlias=presale.pickupcode.setting.get)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " 本映射同时接受 GET 与 POST（同一处理器；POST 形态清单另条，operationId 由 springdoc 自动追加 _1 后缀）。"
							+ " 操作级 requestBody 为两形态共享声明（springdoc 在 GET 亦输出；运行期 GET 同样合并 body，GET 客户端按等价 query 传参）。"
							+ " GET 双通道：query 首个非空白值并入，"
							+ "JSON body 同名键覆盖（POST 时）；pickupcode_status 显式空串经 overlay 补入（parameterMap 有键而 merged 无键时）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " **无参（或 pickupcode_status 缺失/null）为纯读**：读 Redis PresalePickupcodeSetting:{companyId}，"
							+ "缺失/空白/解析失败 → {pickupcode_status:false}；存储值仅 Boolean true 或字面量 \"true\"（区分大小写）→true。"
							+ " **pickupcode_status 键出现且非 null 触发写入**：仅 Boolean true 或字面量 \"true\"（区分大小写）存 true，"
							+ "其余（含 1/\"1\"/\"TRUE\"）存 false；整键覆盖写 Redis（无 TTL；序列化/写入异常吞掉仍返回归一值）。"
							+ " 成功 data 恒 1 键 pickupcode_status（布尔）。无业务 422 形态（服务不抛业务异常）；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：读分支 Redis 只读；写分支覆盖写 Redis；无数据库写、无第三方网络。",
			operationId = "companys.pickupcode.setting",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "预售提货码状态读写 POST 请求体（仅 pickupcode_status 一键；可改用等价 query 传参；GET 形态不输出 requestBody）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysPickupcodeSettingBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "write-on",
														summary = "开启提货码（JSON 布尔 true）",
														value = "{\"pickupcode_status\":true}"),
												@ExampleObject(
														name = "write-off",
														summary = "关闭提货码（非 true 值一律存 false）",
														value = "{\"pickupcode_status\":false}"),
												@ExampleObject(
														name = "read",
														summary = "纯读（空体或缺键）",
														value = "{}")
											})),
			parameters = {
				@Parameter(
						name = "pickupcode_status",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						required = false,
						description = "预售提货码开关（可选；**键出现且非 null 即触发写入**——含显式空串（overlay 补入）；"
								+ "仅 Boolean true 或字面量 \"true\"（区分大小写）存 true，其余存 false；缺失/null 为纯读）",
						example = "true",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success，data 恒 1 键 pickupcode_status（布尔；"
								+ "未设置/读取异常 false；带键写入后为归一值）。@Activated 失败也走 HTTP 200："
								+ "data.message + data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPickupcodeSettingSuccessEnvelopeDoc.class,
													CompanysPickupcodeSettingActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-read",
											summary = "纯读（未设置 → false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"pickupcode_status\":false}}"),
									@ExampleObject(
											name = "success-write",
											summary = "带 pickupcode_status=true 写入后回显",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"pickupcode_status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "presale.pickupcode.setting.get")
	@RequestMapping(
			value = "/pickupcode/setting",
			method = {RequestMethod.GET, RequestMethod.POST},
			name = "预售提货码状态读写")
	public ApiResult<Map<String, Object>> pickupcodeSetting(
			HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		overlayPickupcodeStatusFromParameterMap(request, merged);
		return ApiResult.ok(pickupcodeSettingRedisService.handle(companyId, merged));
	}

	@Operation(
			summary = "赠品相关设置查询",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。无显式入参。读 Redis giftSetting:{companyId}：Map 透传，"
							+ "minus_shop_gift_store/check_gift_store 缺失/JSON null 补 false（保存接口仅写此两键布尔）；"
							+ "**无值/解析失败/Redis 异常一律静默返回 {两键:false}，不报错**。"
							+ " 副作用：无（只读 Redis）。无业务失败分支。",
			operationId = "trade.gift.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={minus_shop_gift_store,check_gift_store}（异常也归缺省 false）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysGiftSettingGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未设置/读取异常（两键 false）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"minus_shop_gift_store\":false,\"check_gift_store\":false}}"),
									@ExampleObject(
											name = "success-enabled",
											summary = "已开启扣减与校验",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"minus_shop_gift_store\":true,\"check_gift_store\":true}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【trade.gift.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（本方法读取异常已全量静默归缺省，正常不可达）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "trade.gift.setting.get")
	@GetMapping(value = "/gift/setting", name = "赠品相关设置查询")
	public ApiResult<Map<String, Object>> getGiftSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		return ApiResult.ok(giftSettingRedisService.getGiftSetting(companyId));
	}

	@Operation(
			summary = "赠品相关设置保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：query 首个非空白值并入、body 覆盖。"
							+ " 仅读 minus_shop_gift_store/check_gift_store：**布尔 true 或字符串 \"true\"（区分大小写）判 true**"
							+ "（query 字符串形态可生效）；缺失/null/1/\"1\"/\"TRUE\" 一律存 false——**未传键会被重置为 false**。"
							+ " 副作用：整键覆盖 SET Redis giftSetting:{companyId}（两键布尔 JSON，无 TTL）；"
							+ "序列化/Redis 异常报「保存赠品设置失败」（HTTP 200+422）。成功 data={status:true}（不回显保存值）。",
			operationId = "trade.gift.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "赠品设置保存请求体（2 键；true/\"true\" 开启，未传键重置 false）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysGiftSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-gift",
															summary = "开启扣减与校验",
															value = "{\"minus_shop_gift_store\":true,\"check_gift_store\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（保存赠品设置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysGiftSettingSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 恒 {status:true}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "Redis 写入/序列化失败（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"保存赠品设置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【trade.gift.setting.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（Redis/序列化异常已捕获为 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "trade.gift.setting.set")
	@PostMapping(value = "/gift/setting", name = "赠品相关设置保存")
	public ApiResult<Map<String, Object>> setGiftSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> result = giftSettingRedisService.saveGiftSetting(companyId, merged);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "获取推 OMS 设置",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 跳过 GET。"
							+ " @Activated(routeAlias=trade.sendoms.setting.get)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " 无请求参数。读 Redis sendOmsSetting:{companyId}：缺失/空白/解析失败 → {ziti_send_oms:false}；"
							+ "存储值归一：Boolean true 或字面量 \"true\"（区分大小写、不 trim）→ true，其余 → false。"
							+ " 成功 data 恒 1 键 ziti_send_oms（布尔）。无业务 422 形态（读取不抛业务异常）；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：Redis 只读；无写库、无第三方网络。",
			operationId = "trade.sendoms.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 ziti_send_oms（布尔；未设置/读取异常 false）。"
								+ "@Activated 失败也走 HTTP 200：data.message + data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysSendOmsSettingGetSuccessEnvelopeDoc.class,
													CompanysSendOmsSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未设置（false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"ziti_send_oms\":false}}"),
									@ExampleObject(
											name = "success-on",
											summary = "已开启",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"ziti_send_oms\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "trade.sendoms.setting.get")
	@GetMapping(value = "/sendoms/setting", name = "获取推 OMS 设置")
	public ApiResult<Map<String, Object>> getSendOmsSetting(HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		return ApiResult.ok(sendOmsSettingRedisService.readZitiSendOms(companyId));
	}

	@Operation(
			summary = "设置推 OMS 设置",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog POST 写店铺日志。"
							+ " @Activated(routeAlias=trade.sendoms.setting.set)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " POST 双通道：query（首值非空白）与 JSON body 经 CompanysAdminRequestMerge 合并，同名键 body 优先；"
							+ "@FlexibleBody(required=false)。仅读 ziti_send_oms 一键：Boolean true 或字面量 \"true\""
							+ "（区分大小写、不 trim）存 true，其余（含缺失/null/1/\"1\"/\"TRUE\"/带空白串）存 false；"
							+ "**未传键会被重置为 false**（整键覆盖写 Redis sendOmsSetting:{companyId}，无 TTL）。"
							+ " 成功 data 恒 1 键 status=true（不回显保存值；序列化/Redis 写入异常吞掉仍 true）。"
							+ " 无业务 422 形态；@Activated 200+500+code；401 Dingo（过滤器/拦截器）或包装 401001（控制器）；"
							+ "403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：Redis 整键覆盖写；无数据库写、无第三方网络。",
			operationId = "trade.sendoms.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "设置推 OMS 设置请求体（仅 ziti_send_oms 一键；可改用等价 query 传参；未传键重置 false）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysSendOmsSettingSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "set-on",
														summary = "开启自提推 OMS（JSON 布尔 true）",
														value = "{\"ziti_send_oms\":true}"),
												@ExampleObject(
														name = "set-off",
														summary = "关闭（缺失同效）",
														value = "{\"ziti_send_oms\":false}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "@Activated 失败也走 HTTP 200：data.message + data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysSendOmsSettingSetSuccessEnvelopeDoc.class,
													CompanysSendOmsSettingSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 恒 1 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "trade.sendoms.setting.set")
	@PostMapping(value = "/sendoms/setting", name = "设置推 OMS 设置")
	public ApiResult<Map<String, Object>> setSendOmsSetting(
			HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> result = sendOmsSettingRedisService.saveZitiSendOms(companyId, merged);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "获取前端店铺展示开关",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。无显式入参。读 Redis NostoresSetting:{companyId}："
							+ "**Map 透传**——nostores_status 恒有且归一为布尔（**仅存储值为字符串 \"true\" 才 true**；"
							+ "Boolean true/数值/其他字符串/缺失/null 均 false），其余存储键原样返回"
							+ "（POST 保存接口整 merged map 写入，键名运行时决定）。"
							+ "无值/空白/解析 null → 仅 {nostores_status:false}；"
							+ "**Redis 读取异常/JSON 解析失败 →「无店铺展示设置读写失败」HTTP 200+422（非静默）**。"
							+ "副作用：无（只读 Redis）。",
			operationId = "companys.nostores.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=nostores_status 恒有（布尔）+ 存储其余键透传；"
								+ "业务失败也走 HTTP 200：data.status_code=422（无店铺展示设置读写失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysNostoresSettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未设置/无值（false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"nostores_status\":false}}"),
									@ExampleObject(
											name = "success-on",
											summary = "已开启（存储字符串 \"true\"）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"nostores_status\":true}}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 读取/JSON 解析失败（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"无店铺展示设置读写失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【nostores.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（Redis 读取/解析异常已捕获为 200+422，本分支仅兜底意外异常）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "nostores.setting.get")
	@GetMapping(value = "/nostores/setting", name = "获取前端店铺展示开关")
	public ApiResult<Map<String, Object>> getNostoresSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		return ApiResult.ok(nostoresSettingRedisService.readSetting(companyId));
	}

	@Operation(
			summary = "设置前端店铺展示开关",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：query 首个非空白值并入、body 覆盖。"
							+ "nostores_status 必填（缺失/null/字符串 trim 空 →「设置状态不能为空」"
							+ "BadRequestException，badRequest=DINGO_422 → HTTP 200+422）；其余取值不校验。"
							+ "副作用：**整 merged map 原样 JSON 序列化覆盖 SET Redis NostoresSetting:{companyId}**"
							+ "（无白名单/无值归一，其余键透传存储并在 GET 读回；**读侧仅字符串 \"true\" 判开启**，"
							+ "JSON 布尔 true 写入后读回归一为 false）。序列化/Redis 写入异常「无店铺展示设置读写失败」200+422。"
							+ "成功 data 恒 {status:true}。",
			operationId = "companys.nostores.setting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "前端店铺展示开关（nostores_status 必填；整 merged map 原样存储，其余键透传）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysNostoresSettingSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "write-on",
														summary = "开启（字符串 \"true\"，读侧判 true）",
														value = "{\"nostores_status\":\"true\"}"),
												@ExampleObject(
														name = "write-off",
														summary = "关闭（字符串 \"false\"）",
														value = "{\"nostores_status\":\"false\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（设置状态不能为空/无店铺展示设置读写失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysNostoresSettingSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-save",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "nostores_status 缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"设置状态不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "序列化/Redis 写入失败（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"无店铺展示设置读写失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【nostores.setting.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（序列化/Redis 写入异常已捕获为 200+422，本分支仅兜底意外异常）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "nostores.setting.set")
	@PostMapping(value = "/nostores/setting", name = "设置前端店铺展示开关")
	public ApiResult<Map<String, Object>> setNostoresSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		validateNostoresStatusRequired(merged);
		nostoresSettingRedisService.writeWholePayload(companyId, merged);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	private static void validateNostoresStatusRequired(Map<String, Object> merged) {
		if (merged == null
				|| !merged.containsKey("nostores_status")
				|| merged.get("nostores_status") == null) {
			throw new BadRequestException(NOSTORES_STATUS_REQUIRED);
		}
		Object v = merged.get("nostores_status");
		if (v instanceof String s && s.trim().isEmpty()) {
			throw new BadRequestException(NOSTORES_STATUS_REQUIRED);
		}
	}

	private static List<Map<String, Object>> normalizeSelfdeliveryAddreeList(Map<String, Object> merged) {
		if (merged == null || !merged.containsKey("addreeList")) {
			return new ArrayList<>();
		}
		Object raw = merged.get("addreeList");
		if (raw == null) {
			return new ArrayList<>();
		}
		if (!(raw instanceof List<?> list)) {
			throw new BadRequestException("地址参数有误");
		}
		List<Map<String, Object>> out = new ArrayList<>(list.size());
		for (Object elem : list) {
			if (!(elem instanceof Map<?, ?> m)) {
				throw new BadRequestException("地址参数有误");
			}
			LinkedHashMap<String, Object> row = new LinkedHashMap<>(m.size());
			for (Map.Entry<?, ?> e : m.entrySet()) {
				row.put(String.valueOf(e.getKey()), e.getValue());
			}
			out.add(row);
		}
		return out;
	}

	private static void validateSelfdeliveryRows(List<Map<String, Object>> list) {
		for (Map<String, Object> row : list) {
			requireSelfdeliveryField(row, "username", "收货人姓名不能为空");
			requireSelfdeliveryField(row, "telephone", "手机号不能为空");
			requireSelfdeliveryField(row, "regions_id", "地区不能为空");
			requireSelfdeliveryField(row, "adrdetail", "详细地址不能为空");
			requireSelfdeliveryField(row, "regions", "地区不能为空");
		}
	}

	private static void requireSelfdeliveryField(Map<String, Object> row, String field, String message) {
		Object v = row.get(field);
		if (v == null) {
			throw new BadRequestException(message);
		}
		if (String.valueOf(v).trim().isEmpty()) {
			throw new BadRequestException(message);
		}
	}

	@Operation(
			summary = "储值功能状态读写",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog 跳过 GET。"
							+ " @Activated(routeAlias=presale.recharge.setting.get)：失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}（菜单权限码 400500 仅"
							+ " common.check-superadmin-permission=true 时可能出现，缺省 false）。"
							+ " 本映射同时接受 GET 与 POST（同一处理器；POST 形态清单另条，operationId 由 springdoc 自动追加 _1 后缀）。"
							+ " 操作级 requestBody 为两形态共享声明（springdoc 在 GET 亦输出；运行期 GET 同样合并 body，GET 客户端按等价 query 传参）。"
							+ " query 首个非空白值并入，JSON body 同名键覆盖；recharge_status 显式空串经 overlay 补入。"
							+ " company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException「无权访问该API,非法访问！」，"
							+ "jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " **无参（或 recharge_status 缺失/null）为纯读**：读 Redis PresaleRechargeSetting:{companyId}，"
							+ "缺失/空白/解析失败 → {recharge_status:true}（缺省开启）；存储值归一：Boolean 原样 / "
							+ "String 仅字面量 \"false\" → false（不 trim，\"0\" → true）/ Number 非 0 → true / 其他 → true。"
							+ " **recharge_status 键出现且非 null 触发写入**：stored = !松散等于\"false\"——"
							+ "仅 Boolean true、数值 0、字面量 \"false\"（区分大小写、不 trim）、求值为 0 的数值串（\"0\"/\"0.0\"/\"-0\" 等）存 false，"
							+ "其余（含布尔 false、\"true\"/\"1\"/空串/非数字串）存 true；整键覆盖写 Redis（无 TTL；序列化/写入异常吞掉仍返回归一值）。"
							+ " 成功 data 恒 1 键 recharge_status（布尔）。无业务 422 形态（服务不抛业务异常）；"
							+ "401 Dingo（过滤器/拦截器）或包装 401001（控制器）；403 标准信封（checkUserAuth）；500 兜底。"
							+ " 副作用：读分支 Redis 只读；写分支覆盖写 Redis；无数据库写、无第三方网络。",
			operationId = "companys.recharge.setting",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "储值功能状态读写请求体（仅 recharge_status 一键；JSON / form-urlencoded / multipart 均由 @FlexibleBody 解析；可改用等价 query 传参）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysRechargeSettingBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "write-off",
														summary = "关闭储值（字面量 \"false\"）",
														value = "{\"recharge_status\":\"false\"}"),
												@ExampleObject(
														name = "write-on",
														summary = "开启储值（非松散 false 值一律存 true）",
														value = "{\"recharge_status\":\"true\"}"),
												@ExampleObject(
														name = "read",
														summary = "纯读（空体或缺键）",
														value = "{}")
											})),
			parameters = {
				@Parameter(
						name = "recharge_status",
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						required = false,
						description = "储值功能开关（可选；**键出现且非 null 即触发写入**——含显式空串（overlay 补入）；"
								+ "仅 Boolean true / 数值 0 / 字面量 \"false\" / 求值为 0 的数值串存 false，其余存 true；缺失/null 为纯读）",
						example = "false",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success，data 恒 1 键 recharge_status（布尔；"
								+ "未设置/读取异常 true；带键写入后为归一值）。@Activated 失败也走 HTTP 200："
								+ "data.message + data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysRechargeSettingSuccessEnvelopeDoc.class,
													CompanysRechargeSettingActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-read",
											summary = "纯读（未设置 → true，缺省开启）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"recharge_status\":true}}"),
									@ExampleObject(
											name = "success-write",
											summary = "带 recharge_status=\"false\" 写入后回显",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"recharge_status\":false}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 激活失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "presale.recharge.setting.get")
	@RequestMapping(
			value = "/recharge/setting",
			method = {RequestMethod.GET, RequestMethod.POST},
			name = "储值功能状态读写")
	public ApiResult<Map<String, Object>> rechargeSetting(
			HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		overlayRechargeStatusFromParameterMap(request, merged);
		return ApiResult.ok(rechargeSettingRedisService.handle(companyId, merged));
	}

	@Operation(
			summary = "商品库存显示状态读写",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。**GET/POST 同方法读写双分支**：query 首个非空白值并入、body 覆盖；"
							+ "item_store_status 存在且非 null → 写分支：**严格 Boolean.TRUE.equals**（仅 JSON true 开启，"
							+ "query 字符串/数值形态均存 false），仅写此一键覆盖 SET Redis ItemStoreSetting:{companyId}"
							+ "（序列化失败**静默转读回显**；Redis 异常未捕获 → 500）。否则读分支：存储归一为布尔"
							+ "（布尔原样/整数非 0→true、整数 0→false/字符串 trim 后 \"1\"/\"true\" 忽略大小写→true、"
							+ "其余字符串含 \"0\"/\"false\"→false/null/缺键/其他节点类型→true；"
							+ "无值/空白/非对象/解析异常→true）。data 恒 {item_store_status} 布尔。"
							+ " 路由别名 item.store.setting.get。",
			operationId = "companys.itemstore.setting",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "库存显示开关（item_store_status 非 null 触发写分支；仅 JSON true 开启）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysItemStoreSettingBodyDoc.class),
											examples =
													@ExampleObject(
															name = "write-on",
															summary = "开启库存显示（JSON true）",
															value = "{\"item_store_status\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={item_store_status:布尔}（写/读分支同形）。"
								+ "本方法无业务失败分支（序列化失败静默转读）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysItemStoreSettingSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-read-default",
											summary = "读分支缺省（true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_store_status\":true}}"),
									@ExampleObject(
											name = "success-write-off",
											summary = "写分支关闭（JSON false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_store_status\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【item.store.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（读/写分支 Redis 访问异常未捕获；解析异常已静默归 true）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "item.store.setting.get")
	@RequestMapping(
			value = "/itemStore/setting",
			method = {RequestMethod.GET, RequestMethod.POST},
			name = "商品库存显示状态读写")
	public ApiResult<Map<String, Object>> itemStoreSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		boolean writeBranch =
				input.containsKey("item_store_status") && input.get("item_store_status") != null;
		if (writeBranch) {
			Map<String, Object> data = itemStoreSettingRedisService.setItemStoreSetting(companyId, input);
			return ApiResult.ok(data);
		}
		Map<String, Object> data = itemStoreSettingRedisService.getItemStoreSetting(companyId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "商品销量显示状态读写",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。**GET/POST 同方法读写双分支**：query 首个非空白值并入、body 覆盖；"
							+ "item_sales_status 存在且非 null → 写分支：**严格 Boolean.TRUE.equals**（仅 JSON true 开启，"
							+ "query 字符串/数值形态均存 false），覆盖 SET Redis ItemSalesSetting:{companyId}"
							+ "（序列化失败**静默转读回显**；Redis 异常未捕获 → 500）。否则读分支：存储归一为布尔"
							+ "（布尔原样/整数非 0/字符串 \"1\"/\"true\" 忽略大小写→true；\"0\"/\"false\"/整数 0→false；"
							+ "null/缺键/无值/非对象/异常→true）。data 恒 {item_sales_status} 布尔。"
							+ " 路由别名复用 item.store.setting.get。",
			operationId = "companys.itemsales.setting",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "销量显示开关（item_sales_status 非 null 触发写分支；仅 JSON true 开启）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysItemSalesSettingBodyDoc.class),
											examples =
													@ExampleObject(
															name = "write-on",
															summary = "开启销量显示（JSON true）",
															value = "{\"item_sales_status\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={item_sales_status:布尔}（写/读分支同形）。"
								+ "本方法无业务失败分支（序列化失败静默转读）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysItemSalesSettingSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-read-default",
											summary = "读分支缺省（true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_sales_status\":true}}"),
									@ExampleObject(
											name = "success-write-off",
											summary = "写分支关闭（JSON false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_sales_status\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）；路由别名复用 item.store.setting.get。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【item.store.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（读/写分支 Redis 访问异常未捕获；解析异常已静默归 true）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "item.store.setting.get")
	@RequestMapping(
			value = "/itemSales/setting",
			method = {RequestMethod.GET, RequestMethod.POST},
			name = "商品销量显示状态读写")
	public ApiResult<Map<String, Object>> itemSalesSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		boolean writeBranch =
				input.containsKey("item_sales_status") && input.get("item_sales_status") != null;
		if (writeBranch) {
			Map<String, Object> data = itemSalesSettingRedisService.setItemSalesSetting(companyId, input);
			return ApiResult.ok(data);
		}
		Map<String, Object> data = itemSalesSettingRedisService.getItemSalesSetting(companyId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "发票选项显示状态查询",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。无显式入参。读 Redis InvoiceSetting:{companyId}："
							+ "非空 JSON 对象透传（固定键归纳自写入方：本控制器 POST 整 map 透传 + orders 开票配置 11 键白名单）；"
							+ "**无值/非对象/空对象/读取或解析异常一律 data=[]（静默，不报错）**。"
							+ " 副作用：无（只读 Redis）。无业务失败分支。路由别名复用 item.store.setting.get。",
			operationId = "companys.invoice.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data=发票选项对象（11 键上限）；未设置/异常 data=[]。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysInvoiceSettingGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置开票选项（11 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"invoice_status\":\"1\","
															+ "\"invoice_limit\":\"order\",\"invoice_method\":\"online\","
															+ "\"freight_invoice\":\"1\",\"freight_name\":\"运费\","
															+ "\"apply_type\":\"1\",\"invoice_open_term\":30,"
															+ "\"special_invoice\":\"1\",\"apply_node\":\"1\","
															+ "\"invoice_seller_type\":\"1\",\"freight_tax_rate\":6}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未设置/读取异常（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）；路由别名复用 item.store.setting.get。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【item.store.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（读取/解析异常已静默归 []，正常不可达）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "item.store.setting.get")
	@GetMapping(value = "/invoice/setting", name = "发票选项显示状态查询")
	public ApiResult<Object> getInvoiceSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		return ApiResult.ok(invoiceSettingRedisService.getInvoiceSetting(companyId));
	}

	@Operation(
			summary = "发票选项显示状态设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：query 首个非空白值并入、body 覆盖。"
							+ " **读写双分支**：merged 中 invoice_status 存在且非 null → 写分支——"
							+ "**整 merged map 原样 JSON 序列化覆盖 SET Redis InvoiceSetting:{companyId}（无白名单/无取值校验，"
							+ "任意键透传）**，成功 data={status:true}；序列化失败报「companys 发票选项设置 JSON 序列化失败」、"
							+ "Redis 写入失败报「companys 发票选项设置 Redis 写入失败」（均 HTTP 200+422）。"
							+ " invoice_status 缺失/null → 读分支：等价 GET（对象透传或异常/未设置 []，静默）。"
							+ " 规范 11 键与校验在 orders 开票配置端点（本端点不强制）。路由别名复用 item.store.setting.set。",
			operationId = "companys.invoice.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "发票选项设置请求体（invoice_status 非 null 触发整 map 写入；否则读回显）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysInvoiceSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-invoice",
															summary = "写入开票选项（规范 11 键）",
															value =
																	"{\"invoice_status\":\"1\",\"invoice_limit\":\"order\",\"invoice_method\":\"online\",\"freight_invoice\":\"1\",\"freight_name\":\"运费\",\"apply_type\":\"1\",\"invoice_open_term\":30,\"special_invoice\":\"1\",\"apply_node\":\"1\",\"invoice_seller_type\":\"1\",\"freight_tax_rate\":6}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。写分支成功：data={status:true}；读分支：data=发票选项对象或 []；"
								+ "业务失败也走 HTTP 200：data.status_code=422（companys 发票选项设置 JSON 序列化失败 /"
								+ " companys 发票选项设置 Redis 写入失败 / companys 发票选项设置 inputdata 不能为空）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysInvoiceSettingSaveSuccessEnvelopeDoc.class,
													CompanysInvoiceSettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-write",
											summary = "写分支成功（invoice_status 非 null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-read",
											summary = "读分支（invoice_status 缺失/null，回显存储对象）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"invoice_status\":\"1\","
															+ "\"invoice_limit\":\"order\",\"invoice_method\":\"online\"}}"),
									@ExampleObject(
											name = "success-read-empty",
											summary = "读分支且未设置（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 写入失败（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"companys 发票选项设置 Redis 写入失败\","
															+ "\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）；路由别名复用 item.store.setting.set。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【item.store.setting.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（序列化/Redis 异常已捕获为 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "item.store.setting.set")
	@PostMapping(value = "/invoice/setting", name = "发票选项显示状态设置")
	public ApiResult<Object> postInvoiceSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		boolean writeBranch =
				input != null
						&& input.containsKey("invoice_status")
						&& input.get("invoice_status") != null;
		if (writeBranch) {
			invoiceSettingRedisService.setInvoiceSetting(companyId, input);
			LinkedHashMap<String, Object> successPayload = new LinkedHashMap<>();
			successPayload.put("status", Boolean.TRUE);
			return ApiResult.ok(successPayload);
		}
		Object data = invoiceSettingRedisService.getInvoiceSetting(companyId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "商品分享设置读写",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。**无 @Activated**（无路由别名权限门）。**GET/POST 同方法读写双分支**："
							+ "双通道 query 首个非空白值并入、body 覆盖（CompanysAdminRequestMerge）。"
							+ " GET → 读分支：Redis ItemShareSetting:{companyId} 对象逐键覆盖默认"
							+ "（is_open=\"false\"/valid_grade=[]/msg=\"\"/page=[]），解析失败保留默认；"
							+ "is_open **反向判定**（文本化值非 \"false\" 即 true）；valid_grade 数组元素字符串化；"
							+ "page JSON 结构透传。data 恒 4 键（ItemShareSettingView）。读分支副作用：无。"
							+ " POST → 恒走写分支：校验 is_open 必填（布尔或 trim 后 \"true\"/\"false\" 字符串，其余取值无效）；"
							+ "is_open=\"true\" 时 valid_grade 须非空数组、msg 须非空且 trim 后 ≤20 字符、"
							+ "page 须为非空白字符串/数值/非空数组（Map/布尔/空值无效）；is_open 非 \"true\" 时跳过其余校验。"
							+ "校验通过后**整 merged map 原样 JSON 序列化覆盖 SET Redis ItemShareSetting:{companyId}**"
							+ "（其余键透传存储）；校验/序列化/Redis 异常均 ResourceException → HTTP 200 + data.status_code=422"
							+ "（7 条文案见失败示例）。成功 data 恒 {status:true}。",
			operationId = "companys.itemshare.setting",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "商品分享设置请求体（POST 恒写入；query 首个非空白值并入、body 覆盖；整 merged map 原样存 Redis）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysItemShareSettingSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "write-on",
														summary = "开启分享限制（4 键齐全）",
														value =
																"{\"is_open\":\"true\",\"valid_grade\":[\"1\",\"2\"],\"msg\":\"升级会员后可分享\",\"page\":[\"index\",\"itemlist\"]}"),
												@ExampleObject(
														name = "write-off",
														summary = "关闭分享限制（is_open=false 时其余键不校验）",
														value = "{\"is_open\":\"false\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。GET 读分支：ApiResult code=200、msg=success、data=分享设置 4 键"
								+ "（缺省 is_open=false/两数组 []/msg 空串；解析失败静默保留默认，无业务失败）。"
								+ "POST 写分支成功：data 恒 {status:true}；业务失败也走 HTTP 200：data.status_code=422"
								+ "（商品分享是否限制不能为空/商品分享是否限制取值无效/可分享会员等级至少选择一个/"
								+ "分享限制提示语不能为空/分享限制提示语不能超过20个字/分享跳转页面不能为空/保存商品分享设置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysItemShareSettingGetSuccessEnvelopeDoc.class,
													CompanysItemShareSettingSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-read-default",
											summary = "GET 未设置（默认 4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":false,"
															+ "\"valid_grade\":[],\"msg\":\"\",\"page\":[]}}"),
									@ExampleObject(
											name = "success-read-configured",
											summary = "GET 已开启分享限制（等级/提示语/页面）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":true,"
															+ "\"valid_grade\":[\"1\",\"2\"],\"msg\":\"升级会员后可分享\","
															+ "\"page\":[\"index\",\"itemlist\"]}}"),
									@ExampleObject(
											name = "success-write",
											summary = "POST 写入成功（恒 {status:true}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "POST 校验失败（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"商品分享是否限制不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "POST 序列化/Redis 写入失败（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"保存商品分享设置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）；本方法无 @Activated，无路由别名权限门。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-inactive",
												summary = "企业未激活（拦截器）",
												value = "{\"code\":403,\"msg\":\"未激活\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（GET 读分支 Redis 访问异常未捕获、解析异常已静默保留默认；POST 校验/保存异常已捕获为 200+422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@RequestMapping(
			value = "/itemshare/setting",
			method = {RequestMethod.GET, RequestMethod.POST},
			name = "商品分享设置读写")
	public ApiResult<Object> itemShareSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		if ("GET".equalsIgnoreCase(request.getMethod())) {
			return ApiResult.ok(itemShareSettingRedisService.getEffective(companyId));
		}
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		validateItemShareSaveBody(merged);
		try {
			itemShareSettingRedisService.save(companyId, merged);
		} catch (Exception e) {
			throw new ResourceException(ITEM_SHARE_SAVE_FAILED);
		}
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	private static String mailSettingTrimmed(Map<String, Object> merged, String key) {
		if (merged == null || !merged.containsKey(key) || merged.get(key) == null) {
			return "";
		}
		return merged.get(key).toString().trim();
	}

	private MailSettingResponse buildMailSettingResponse(Map<String, Object> data) {
		MailSettingResponse resp = new MailSettingResponse();
		resp.setEmailSmtpPort(mailSettingTrimmed(data, MailSettingRedisService.EMAIL_SMTP_PORT));
		resp.setEmailRelayHost(mailSettingTrimmed(data, MailSettingRedisService.EMAIL_RELAY_HOST));
		resp.setEmailSender(mailSettingTrimmed(data, MailSettingRedisService.EMAIL_SENDER));
		resp.setEmailUser(mailSettingTrimmed(data, MailSettingRedisService.EMAIL_USER));
		String plainPassword = mailSettingTrimmed(data, MailSettingRedisService.EMAIL_PASSWORD);
		resp.setEmailPassword(
				plainPassword.isEmpty() ? "" : mailSettingPasswordCodec.encryptMailPasswordForApiResponse(plainPassword));
		resp.setEmailActivationH5Domain(
				mailSettingTrimmed(data, MailSettingRedisService.EMAIL_ACTIVATION_H5_DOMAIN));
		resp.setEmailActivationPcDomain(
				mailSettingTrimmed(data, MailSettingRedisService.EMAIL_ACTIVATION_PC_DOMAIN));
		return resp;
	}

	private static String sanitizeStoredDomain(String value) {
		String s = value == null ? "" : value.trim();
		s = s.replace("\r", "").replace("\n", "");
		if (s.length() > 512) {
			s = s.substring(0, 512);
		}
		return s;
	}

	private static String mailSettingDomainValue(
			Map<String, Object> merged, Map<String, Object> existing, String key) {
		if (merged != null && merged.containsKey(key)) {
			Object v = merged.get(key);
			return v == null ? "" : String.valueOf(v);
		}
		return mailSettingTrimmed(existing, key);
	}

	private LinkedHashMap<String, String> validateAndBuildMailConfig(
			Map<String, Object> merged, Map<String, Object> existing) {
		String port = mailSettingTrimmed(merged, MailSettingRedisService.EMAIL_SMTP_PORT);
		if (port.isEmpty()) {
			throw new BadRequestException(MAIL_SETTING_SMTP_PORT_REQUIRED);
		}
		String relay = mailSettingTrimmed(merged, MailSettingRedisService.EMAIL_RELAY_HOST);
		if (relay.isEmpty()) {
			throw new BadRequestException(MAIL_SETTING_RELAY_HOST_REQUIRED);
		}
		String sender = mailSettingTrimmed(merged, MailSettingRedisService.EMAIL_SENDER);
		if (sender.isEmpty()) {
			throw new BadRequestException(MAIL_SETTING_SENDER_REQUIRED_OR_INVALID);
		}
		try {
			new InternetAddress(sender).validate();
		} catch (AddressException e) {
			throw new BadRequestException(MAIL_SETTING_SENDER_REQUIRED_OR_INVALID);
		}
		String user = mailSettingTrimmed(merged, MailSettingRedisService.EMAIL_USER);
		if (user.isEmpty()) {
			throw new BadRequestException(MAIL_SETTING_USER_REQUIRED);
		}
		String existingPassword = mailSettingTrimmed(existing, MailSettingRedisService.EMAIL_PASSWORD);
		String passwordInput = mailSettingTrimmed(merged, MailSettingRedisService.EMAIL_PASSWORD);
		String password =
				mailSettingPasswordCodec.resolveMailPasswordFromSaveInput(passwordInput, existingPassword);
		if (password.isEmpty()) {
			throw new BadRequestException(MAIL_SETTING_PASSWORD_REQUIRED);
		}
		String activationH5Domain =
				sanitizeStoredDomain(
						mailSettingDomainValue(
								merged, existing, MailSettingRedisService.EMAIL_ACTIVATION_H5_DOMAIN));
		String activationPcDomain =
				sanitizeStoredDomain(
						mailSettingDomainValue(
								merged, existing, MailSettingRedisService.EMAIL_ACTIVATION_PC_DOMAIN));
		LinkedHashMap<String, String> out = new LinkedHashMap<>(7);
		out.put(MailSettingRedisService.EMAIL_SMTP_PORT, port);
		out.put(MailSettingRedisService.EMAIL_RELAY_HOST, relay);
		out.put(MailSettingRedisService.EMAIL_SENDER, sender);
		out.put(MailSettingRedisService.EMAIL_USER, user);
		out.put(MailSettingRedisService.EMAIL_PASSWORD, password);
		out.put(MailSettingRedisService.EMAIL_ACTIVATION_H5_DOMAIN, activationH5Domain);
		out.put(MailSettingRedisService.EMAIL_ACTIVATION_PC_DOMAIN, activationPcDomain);
		return out;
	}

	private static Map<String, Object> buildShareSettingNestedWhitelist(Map<String, Object> merged) {
		LinkedHashMap<String, Object> output = new LinkedHashMap<>();
		if (merged == null) {
			return output;
		}
		for (String scene : SHARE_SETTING_SCENES) {
			LinkedHashMap<String, Object> outInner = new LinkedHashMap<>();
			Object sceneVal = merged.get(scene);
			if (sceneVal instanceof Map<?, ?> inner) {
				for (String field : SHARE_SETTING_FIELDS) {
					if (inner.containsKey(field)) {
						outInner.put(field, inner.get(field));
					}
				}
			} else {
				for (String field : SHARE_SETTING_FIELDS) {
					String flatKey = scene + "." + field;
					if (merged.containsKey(flatKey)) {
						outInner.put(field, merged.get(flatKey));
					}
				}
			}
			if (!outInner.isEmpty()) {
				output.put(scene, outInner);
			}
		}
		return output;
	}

	private static long readCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	private static void validateItemShareSaveBody(Map<String, Object> body) {
		if (!body.containsKey("is_open") || body.get("is_open") == null) {
			throw new ResourceException(ITEM_SHARE_IS_OPEN_REQUIRED);
		}
		Object rawOpen = body.get("is_open");
		final String openStr;
		if (rawOpen instanceof Boolean b) {
			openStr = b.booleanValue() ? "true" : "false";
		} else {
			String s = rawOpen.toString().trim();
			if (!"true".equals(s) && !"false".equals(s)) {
				throw new ResourceException(ITEM_SHARE_IS_OPEN_INVALID);
			}
			openStr = s;
		}
		if (!"true".equals(openStr)) {
			return;
		}
		Object vg = body.get("valid_grade");
		if (!isNonEmptyItemShareArrayLike(vg)) {
			throw new ResourceException(ITEM_SHARE_VALID_GRADE_REQUIRED);
		}
		Object msgObj = body.get("msg");
		if (msgObj == null) {
			throw new ResourceException(ITEM_SHARE_MSG_REQUIRED);
		}
		String text =
				(msgObj instanceof String) ? ((String) msgObj).trim() : String.valueOf(msgObj).trim();
		if (text.isEmpty()) {
			throw new ResourceException(ITEM_SHARE_MSG_REQUIRED);
		}
		if (text.length() > 20) {
			throw new ResourceException(ITEM_SHARE_MSG_TOO_LONG);
		}
		validateItemSharePageWhenOpen(body);
	}

	private static int lengthOfJavaArray(Object value) {
		if (value instanceof Object[] a) {
			return a.length;
		}
		if (value instanceof boolean[] a) {
			return a.length;
		}
		if (value instanceof byte[] a) {
			return a.length;
		}
		if (value instanceof short[] a) {
			return a.length;
		}
		if (value instanceof char[] a) {
			return a.length;
		}
		if (value instanceof int[] a) {
			return a.length;
		}
		if (value instanceof long[] a) {
			return a.length;
		}
		if (value instanceof float[] a) {
			return a.length;
		}
		if (value instanceof double[] a) {
			return a.length;
		}
		return 0;
	}

	private static boolean isNonEmptyItemShareArrayLike(Object value) {
		if (value == null) {
			return false;
		}
		if (value instanceof List<?> list) {
			return !list.isEmpty();
		}
		if (value instanceof Collection<?> c) {
			return !c.isEmpty();
		}
		if (value.getClass().isArray()) {
			return lengthOfJavaArray(value) > 0;
		}
		return false;
	}

	private static void validateItemSharePageWhenOpen(Map<String, Object> body) {
		if (!body.containsKey("page")) {
			throw new ResourceException(ITEM_SHARE_PAGE_REQUIRED);
		}
		Object value = body.get("page");
		if (value == null) {
			throw new ResourceException(ITEM_SHARE_PAGE_REQUIRED);
		}
		if (value instanceof String s) {
			if (s.trim().isEmpty()) {
				throw new ResourceException(ITEM_SHARE_PAGE_REQUIRED);
			}
			return;
		}
		if (value instanceof Number) {
			return;
		}
		if (value instanceof Map<?, ?>) {
			throw new ResourceException(ITEM_SHARE_PAGE_REQUIRED);
		}
		if (value instanceof Collection<?> c) {
			if (c.isEmpty()) {
				throw new ResourceException(ITEM_SHARE_PAGE_REQUIRED);
			}
			return;
		}
		if (value.getClass().isArray()) {
			if (lengthOfJavaArray(value) == 0) {
				throw new ResourceException(ITEM_SHARE_PAGE_REQUIRED);
			}
			return;
		}
		if (value instanceof Boolean) {
			throw new ResourceException(ITEM_SHARE_PAGE_REQUIRED);
		}
		throw new ResourceException(ITEM_SHARE_PAGE_REQUIRED);
	}

	@Operation(
			summary = "获取小程序分享参数设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。无显式入参。只读，无副作用。读 Redis ShareParametersSetting:{companyId}："
							+ "读取异常/缺失/空白 → {distributor_param_status:false}（静默）；命中对象 → 整 Map 透传"
							+ "（写侧仅 distributor_param_status 布尔一键，读侧不归一，遗留/外部写入可引入其余键）；"
							+ "**根非对象/JSON 解析失败 → 控制器手工输出 {code:200,msg:success,data:null}**"
							+ "（原始 Map，data:null 显式序列化，非省略）。本路径无 422 业务失败。"
							+ "@Activated(share.parameters.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "share.parameters.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功两形态：data={distributor_param_status}（透传 Map）或 data=null"
								+ "（存储根非对象/解析失败，显式输出）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysShareParametersSettingGetSuccessEnvelopeDoc.class,
													CompanysShareParametersSettingGetSuccessNullEnvelopeDoc.class,
													CompanysShareParametersSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未设置/Redis 异常（缺省 false）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_param_status\":false}}"),
									@ExampleObject(
											name = "success-open",
											summary = "已开启分销参数",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_param_status\":true}}"),
									@ExampleObject(
											name = "success-null",
											summary = "存储根非对象/JSON 解析失败（data 显式 null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":null}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【share.parameters.setting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "share.parameters.setting.get")
	@GetMapping(value = "/shareParameters/setting", name = "获取小程序分享参数设置")
	public ResponseEntity<?> getShareParametersSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> payload = shareParametersSettingRedisService.read(companyId);
		if (payload == null) {
			Map<String, Object> envelope = new LinkedHashMap<>();
			envelope.put("code", 200);
			envelope.put("msg", "success");
			envelope.put("data", null);
			return ResponseEntity.ok(envelope);
		}
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "保存小程序分享参数设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：query 首个非空白值并入、body 覆盖。"
							+ "仅读 distributor_param_status 一键，Boolean.TRUE.equals 归一："
							+ "**仅 Boolean true → true，字符串 \"true\"/数值/null/缺失一律 false**；其余键忽略。"
							+ "副作用：整键覆盖写 Redis ShareParametersSetting:{companyId}；"
							+ "序列化/Redis 写异常吞掉（仅 log.error）仍返回归一回显。本路径无 422 业务失败。"
							+ "@Activated(share.parameters.setting.save) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "share.parameters.setting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysShareParametersSettingSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "open",
														summary = "Boolean true → 开启",
														value = "{\"distributor_param_status\":true}"),
												@ExampleObject(
														name = "string-true-normalized-false",
														summary = "字符串 \"true\" 不归 true（归一为 false）",
														value = "{\"distributor_param_status\":\"true\"}"),
												@ExampleObject(
														name = "empty",
														summary = "空体（缺失归 false，仍写入并回显）",
														value = "{}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 distributor_param_status"
								+ "（归一后布尔回显；写异常被吞掉时仍回显，不保证写入成功）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysShareParametersSettingSaveSuccessEnvelopeDoc.class,
													CompanysShareParametersSettingSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-true",
											summary = "入参 Boolean true（回显 true）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_param_status\":true}}"),
									@ExampleObject(
											name = "success-false",
											summary = "入参字符串 \"true\"/缺失（归一回显 false）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_param_status\":false}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【share.parameters.setting.save】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "share.parameters.setting.save")
	@PostMapping(value = "/shareParameters/setting", name = "保存小程序分享参数设置")
	public ApiResult<Map<String, Object>> saveShareParametersSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		return ApiResult.ok(shareParametersSettingRedisService.save(companyId, merged));
	}

	@Operation(
			summary = "获取店务端设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。无显式入参。读 Redis DianwuSetting:{companyId}："
							+ "无值/空白/JSON 损坏/解析 null → {dianwu_show_status:false}；命中 Map 透传且"
							+ " dianwu_show_status 恒有（**仅布尔 true 才 true**，字符串/数值一律 false；保存接口仅写此一键）。"
							+ " Redis 读取异常 → ResourceException「获取店务端设置失败」（HTTP 200+422）。"
							+ " 副作用：无（只读 Redis）。",
			operationId = "item.dianwu.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={dianwu_show_status}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（获取店务端设置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysDianwuSettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未设置/缓存损坏（缺省 false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"dianwu_show_status\":false}}"),
									@ExampleObject(
											name = "success-open",
											summary = "已开启店务端展示",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"dianwu_show_status\":true}}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 读取异常（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"获取店务端设置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【item.dianwu.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（Redis 读取异常已捕获为 422；JSON 损坏静默归缺省）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "item.dianwu.setting.get")
	@GetMapping(value = "/dianwu/setting", name = "获取店务端设置")
	public ApiResult<Map<String, Object>> getDianwuSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data = dianwuSettingRedisService.getDianwuSetting(companyId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "保存店务端设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：query 首个非空白值并入、body 覆盖。"
							+ " 仅读 dianwu_show_status：**严格 Boolean.TRUE.equals 判定**——仅 JSON 布尔 true 开启；"
							+ "query 字符串形态（\"true\"/\"1\"）、数值 1、缺失/null 均存 false（其余键忽略）。"
							+ " 副作用：覆盖式 SET Redis DianwuSetting:{companyId} = {\"dianwu_show_status\":布尔}"
							+ "（序列化/Redis 异常报「保存店务端设置失败」HTTP 200+422）。成功 data={dianwu_show_status}。",
			operationId = "item.dianwu.setting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存店务端设置请求体（仅 dianwu_show_status；须 JSON 布尔 true 才开启）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysDianwuSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-open",
															summary = "开启店务端展示",
															value = "{\"dianwu_show_status\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={dianwu_show_status}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（保存店务端设置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysDianwuSettingSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-open",
											summary = "开启店务端展示（JSON true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"dianwu_show_status\":true}}"),
									@ExampleObject(
											name = "success-close",
											summary = "关闭（false/缺失/字符串形态均存 false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"dianwu_show_status\":false}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "Redis 写入/序列化失败（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"保存店务端设置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【item.dianwu.setting.save】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（Redis/序列化异常已捕获为 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "item.dianwu.setting.save")
	@PostMapping(value = "/dianwu/setting", name = "保存店务端设置")
	public ApiResult<Map<String, Object>> saveDianwuSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> result = dianwuSettingRedisService.saveDianwuSetting(companyId, merged);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "获取商品价格显示配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。无显式入参。读 Redis ItemPriceSetting:{companyId}："
							+ "无值 → 默认三页结构（cart_page/order_page 各 market_price=true；item_page market=true、"
							+ "member/svip=false）；命中 → ensureFullThreePageStructure（**恒三页固定顺序、各页仅保留固定布尔键**，"
							+ "存储布尔原样、其余仅字符串 \"true\"（区分大小写）判 true，多余键丢弃）。"
							+ " Redis 读取异常报「读取商品价格显示配置失败」、JSON 损坏报「商品价格显示配置数据格式无效」"
							+ "（均 HTTP 200+422）。副作用：无（只读 Redis）。",
			operationId = "item.price.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=三页结构；"
								+ "业务失败也走 HTTP 200：data.status_code=422（读取商品价格显示配置失败 / 商品价格显示配置数据格式无效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysItemPriceSettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未设置（默认三页结构）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"cart_page\":{\"market_price\":true},"
															+ "\"order_page\":{\"market_price\":true},"
															+ "\"item_page\":{\"market_price\":true,\"member_price\":false,"
															+ "\"svip_price\":false}}}"),
									@ExampleObject(
											name = "success-custom",
											summary = "已配置（隐藏市场价、显示会员/SVIP 价）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"cart_page\":{\"market_price\":false},"
															+ "\"order_page\":{\"market_price\":false},"
															+ "\"item_page\":{\"market_price\":false,\"member_price\":true,"
															+ "\"svip_price\":true}}}"),
									@ExampleObject(
											name = "fail-corrupt",
											summary = "存储 JSON 损坏（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"商品价格显示配置数据格式无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【item.price.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（Redis/解析异常已捕获为 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "item.price.setting.get")
	@GetMapping(value = "/itemPrice/setting", name = "获取商品价格显示配置")
	public ApiResult<Map<String, Object>> getItemPriceSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data = itemPriceSettingRedisService.getItemPriceSetting(companyId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "保存商品价格显示配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：query 首个非空白值并入、body 覆盖。"
							+ " 3 页键均可选：页值须为 JSON 对象（否则忽略）；cart/order 仅 market_price 非 null 才 patch，"
							+ "item 3 键非 null 才 patch（布尔原样，其余仅字符串 \"true\"（区分大小写）判 true）；"
							+ "未传键保留现值；全部缺失等价现值回写。"
							+ " 副作用：先读现值（读取异常/JSON 损坏同 GET 的 422 文案），浅合并后整键覆盖 SET Redis"
							+ " ItemPriceSetting:{companyId}（序列化失败「保存商品价格显示配置失败」/Redis 失败"
							+ "「写入商品价格显示配置失败」，均 HTTP 200+422）。成功 data=合并后三页结构（同 GET）。",
			operationId = "item.price.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "价格显示配置保存请求体（3 页 patch；非 null 键才覆盖，未传保留现值）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysItemPriceSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-price",
															summary = "隐藏市场价、开启会员价",
															value =
																	"{\"cart_page\":{\"market_price\":false},\"order_page\":{\"market_price\":false},\"item_page\":{\"market_price\":false,\"member_price\":true,\"svip_price\":false}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=合并后三页结构；"
								+ "业务失败也走 HTTP 200：data.status_code=422（读取商品价格显示配置失败 /"
								+ " 商品价格显示配置数据格式无效 / 保存商品价格显示配置失败 / 写入商品价格显示配置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysItemPriceSettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data=合并后三页结构）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"cart_page\":{\"market_price\":false},"
															+ "\"order_page\":{\"market_price\":true},"
															+ "\"item_page\":{\"market_price\":false,\"member_price\":true,"
															+ "\"svip_price\":false}}}"),
									@ExampleObject(
											name = "fail-write",
											summary = "Redis 写入失败（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"写入商品价格显示配置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【item.price.setting.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（读取/序列化/Redis 异常已捕获为 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "item.price.setting.set")
	@PostMapping(value = "/itemPrice/setting", name = "保存商品价格显示配置")
	public ApiResult<Map<String, Object>> saveItemPriceSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> result = itemPriceSettingRedisService.saveItemPriceSetting(companyId, merged);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "获取分类页页面风格设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（company_id 取自 JWT，缺失/异常经"
							+ " unauthorized=true 包装为 401001）。无显式入参。"
							+ " 读 Redis CategoryPageSetting:{companyId}：无值/空白 → data={style:\"category\"}（缺省）；"
							+ "正常存储（保存接口仅写 {style}，枚举 category/items）→ data={style}；"
							+ "**存储 JSON 解析失败/非容器（标量/null）→ data=null（NON_NULL 序列化时省略）**；"
							+ "对象/数组原样透传（防御分支，正常写入不可达）。"
							+ " Redis 读取异常 → ResourceException「获取分类页设置失败」（HTTP 200+422）。"
							+ " 副作用：无（只读 Redis）。",
			operationId = "category.page.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={style}（缺省 category）；"
								+ "存储损坏时 data=null；业务失败也走 HTTP 200：data.status_code=422（获取分类页设置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysCategoryPageSettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未设置过（Redis 无值，缺省 category）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"style\":\"category\"}}"),
									@ExampleObject(
											name = "success-items",
											summary = "已保存为商品风格",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"style\":\"items\"}}"),
									@ExampleObject(
											name = "success-corrupt-null",
											summary = "存储 JSON 损坏/非容器（data=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":null}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "Redis 读取异常（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"获取分类页设置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【category.page.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（Redis 读取异常已被捕获为 422，不会 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "category.page.setting.get")
	@GetMapping(value = "/categoryPage/setting", name = "获取分类页页面风格设置")
	public ApiResult<Object> getCategoryPageSetting(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Object data = categoryPageSettingRedisService.getCategoryPageSetting(companyId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "保存分类页页面风格设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（company_id 取自 JWT，缺失/异常经"
							+ " unauthorized=true 包装为 401001）。双通道：query 参数取**首个非空白值**并入，body 同名键覆盖"
							+ "（CompanysAdminRequestMerge；JSON / form / multipart 均可，@FlexibleBody required=false）。"
							+ " 仅读 style：toString 后 trim，仅 category/items（区分大小写）；缺失/null/空白/其他值均报"
							+ "「页面风格必填」（HTTP 200+422）。"
							+ " 副作用：写 Redis CategoryPageSetting:{companyId} = {\"style\":值}（覆盖式 SET），"
							+ "随后**回读校验**（空/非对象/缺 style/非文本/值不一致均报「保存分类页设置失败」HTTP 200+422，"
							+ "此时 Redis 可能已写入）；序列化/Redis 异常同文案。成功 data={style:入参值}。",
			operationId = "category.page.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存分类页风格请求体（仅 style 一键，枚举 category/items；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysCategoryPageSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-items",
															summary = "保存为商品风格",
															value = "{\"style\":\"items\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={style}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（页面风格必填 / 保存分类页设置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysCategoryPageSettingSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data={style:入参值}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"style\":\"items\"}}"),
									@ExampleObject(
											name = "fail-style-required",
											summary = "style 缺失/空白/非枚举（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"页面风格必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "Redis 写入/回读校验失败",
											value = "{\"data\":{\"message\":\"保存分类页设置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【category.page.setting.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（Redis/序列化异常已被捕获为 422；JSON body 语法错误 required=false 时按空体处理）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "category.page.setting.set")
	@PostMapping(value = "/categoryPage/setting", name = "保存分类页页面风格设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveCategoryPageSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		String style = validateCategoryPageStyle(input);
		Map<String, Object> result = categoryPageSettingRedisService.save(companyId, style);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static String validateCategoryPageStyle(Map<String, Object> input) {
		Object raw = input == null ? null : input.get("style");
		if (raw == null) {
			throw new BadRequestException("页面风格必填");
		}
		String s = raw.toString().trim();
		if (s.isEmpty()) {
			throw new BadRequestException("页面风格必填");
		}
		if (!"category".equals(s) && !"items".equals(s)) {
			throw new BadRequestException("页面风格必填");
		}
		return s;
	}

	@Operation(
			summary = "保存医药行业设置",
			description =
					"**admin JWT**：OperatorJwtAuthenticationFilter 未排除本路径，类级 @AdminAuth；"
							+ "沿用分组默认 AdminBearer。类级 @DingoResponse(unauthorized=true)；@ShopLog POST 写店铺日志。"
							+ " @Activated(routeAlias=pharma.industry.setting.set)：激活/菜单权限失败 HTTP 200 + "
							+ "data{message,status_code=500,code=400500/400002/42014}。"
							+ " POST 双通道：query（首值非空白）与 JSON body 经 CompanysAdminRequestMerge 合并，同名键 body 优先；"
							+ "@FlexibleBody(required=false)。company_id 取自 JWT（缺失/≤0/非数字 → UnauthorizedException"
							+ "「无权访问该API,非法访问！」，jwt 属性空防御分支「未登录」；unauthorized=true 不透传 → 401 包装 code=401001）。"
							+ " 实际读取 3 键：is_pharma_industry（必填，缺失/null/空白/空集合/空 Map「是否为医药行业必填」422；"
							+ "原样存 Redis；关闭判定 null/false/0/\"0\"/\"false\"/空白，关闭时存在未下架处方药"
							+ "「关闭医药行业开关需要下架所有处方药商品」422）、use_third_party_system（可选，trim 归一，缺省 \"\"）、"
							+ "kuaizhen580_config（条件：仅 use_third_party_system=kuaizhen580 且非空；对象或 JSON 对象字符串，"
							+ "clientId/clientSecret/storeId 必填，storeId 须 long；失败「kuaizhen580 配置不能为空」/"
							+ "「kuaizhen580 配置格式无效」/「请填写580clientId」/「请填写580clientSecret」/「请填写580门店Id」422）。"
							+ " 成功 data 恒 2 键（is_pharma_industry 原样 / use_third_party_system 归一）+ 条件第 3 键 kuaizhen580"
							+ "（company_rel_kuaizhen upsert 行，恒 9 键；更新影响行≠1「未查询到更新数据」422；"
							+ "online 由 ecshopx.is-dev-mode 决定，新建 is_open=1）。"
							+ " 失败信封：401 Dingo（过滤器/拦截器，无 code 键）或包装 401001（控制器）；403 标准信封（checkUserAuth）；"
							+ "业务失败 HTTP 200 + data.status_code=422；500 兜底。"
							+ " 副作用：Redis 写 PharmaIndustrySetting:{companyId}（2 键 JSON，TTL 由"
							+ " ecshopx.companys.pharma-industry-setting-ttl-seconds 配置，缺省 0=不过期）；"
							+ "DB 只读 items 处方药计数（关闭分支）；条件 DB 写 company_rel_kuaizhen upsert；无第三方网络。",
			operationId = "companys.pharma.industry.setting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存医药行业设置请求体（is_pharma_industry 必填；可改用等价 query 传参）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysPharmaIndustrySettingSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "pharma-on",
														summary = "开启医药行业（不启用第三方）",
														value = "{\"is_pharma_industry\":true}"),
												@ExampleObject(
														name = "pharma-kuaizhen580",
														summary = "开启并配置快诊 580",
														value =
																"{\"is_pharma_industry\":1,\"use_third_party_system\":\"kuaizhen580\","
																		+ "\"kuaizhen580_config\":{\"clientId\":\"kz-client-001\","
																		+ "\"clientSecret\":\"kz-secret-abc\",\"storeId\":\"12345\"}}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 + 条件 kuaizhen580（9 键）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（是否为医药行业必填 / 关闭医药行业开关需要下架所有处方药商品 / kuaizhen580 配置不能为空 /"
								+ " kuaizhen580 配置格式无效 / 请填写580clientId / 请填写580clientSecret / 请填写580门店Id /"
								+ " 未查询到更新数据）；@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysPharmaIndustrySettingSaveSuccessEnvelopeDoc.class,
													CompanysPharmaIndustrySettingSaveActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（恒 2 键回显）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"is_pharma_industry\":true,"
															+ "\"use_third_party_system\":\"\"}}"),
									@ExampleObject(
											name = "success-kuaizhen580",
											summary = "保存并 upsert 快诊 580（条件第 3 键，恒 9 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"is_pharma_industry\":1,"
															+ "\"use_third_party_system\":\"kuaizhen580\",\"kuaizhen580\":{\"id\":1,"
															+ "\"company_id\":100,\"client_id\":\"kz-client-001\","
															+ "\"client_secret\":\"kz-secret-abc\",\"online\":1,\"is_open\":1,"
															+ "\"kuaizhen_store_id\":12345,\"created\":1700000000,\"updated\":1700000000}}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "is_pharma_industry 缺失（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"是否为医药行业必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-close-blocked",
											summary = "关闭开关但存在未下架处方药",
											value = "{\"data\":{\"message\":\"关闭医药行业开关需要下架所有处方药商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pharma.industry.setting.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Activated(routeAlias = "pharma.industry.setting.set")
	@PostMapping(value = "/pharmaIndustry/setting", name = "保存医药行业设置")
	public ApiResult<Map<String, Object>> saveMedicineSetting(
			HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = companysPharmaIndustrySettingSaveService.save(companyId, merged);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "获取全部配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。无显式入参：company_id 取自 JWT。只读聚合，无副作用："
							+ "AllSettingsAggregateService.getAllSetting 恒 17 个顶层键（固定顺序），全部走各 Redis 读分支。"
							+ "分支失败行为：nostores/dianwu/item_price/category_style/open_distributor_divided"
							+ " 读取・解析异常 → HTTP 200 + data.status_code=422；traderate/cancel 的 Redis 读取异常未捕获 → 500；"
							+ "traderate_setting/share_parameters_setting JSON 解析失败与 category_style 损坏时对应键为 null；"
							+ "invoice_setting 未设置/异常时为 []（空数组）。@Activated(all.setting.get) 失败 →"
							+ " HTTP 200 + data.status_code=500 + data.code。",
			operationId = "all.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 17 个顶层键（各子对象键集合见 schema）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（无店铺展示设置读写失败 / 获取店务端设置失败 / 获取分类页设置失败 /"
								+ " 店铺隔离白名单设置读写失败 / 商品价格显示设置专属文案）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAllSettingsGetSuccessEnvelopeDoc.class,
													CompanysAllSettingsGetActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "全部未设置（各分支缺省值；invoice_setting 为 []）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"traderate_setting\":{\"rate_status\":false},"
															+ "\"share_parameters_setting\":{\"distributor_param_status\":false},"
															+ "\"whitelist_setting\":{\"whitelist_status\":false,"
															+ "\"whitelist_tips\":\"登录失败，手机号不在白名单内！\"},"
															+ "\"pickupcode_setting\":{\"pickupcode_status\":false},"
															+ "\"gift_setting\":{\"minus_shop_gift_store\":false,\"check_gift_store\":false},"
															+ "\"sendoms_setting\":{\"ziti_send_oms\":false},"
															+ "\"nostores_setting\":{\"nostores_status\":false},"
															+ "\"recharge_setting\":{\"recharge_status\":true},"
															+ "\"cancel_setting\":{\"repeat_cancel\":false},"
															+ "\"item_store_setting\":{\"item_store_status\":true},"
															+ "\"item_sales_setting\":{\"item_sales_status\":true},"
															+ "\"invoice_setting\":[],"
															+ "\"dianwu_setting\":{\"dianwu_show_status\":false},"
															+ "\"item_price_setting\":{\"cart_page\":{\"market_price\":true},"
															+ "\"order_page\":{\"market_price\":true},"
															+ "\"item_page\":{\"market_price\":true,\"member_price\":false,\"svip_price\":false}},"
															+ "\"category_style\":{\"style\":\"category\"},"
															+ "\"medicine_setting\":{\"is_pharma_industry\":0,\"use_third_party_system\":\"\","
															+ "\"kuaizhen580_config\":{\"client_id\":\"\",\"client_secret\":\"\","
															+ "\"kuaizhen_store_id\":0}},"
															+ "\"open_distributor_divided\":{\"status\":false,\"template_id\":0}}}"),
									@ExampleObject(
											name = "success-configured",
											summary = "已配置（invoice_setting 为 11 键对象；medicine_setting 走 kuaizhen580 分支）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"traderate_setting\":{\"rate_status\":true},"
															+ "\"share_parameters_setting\":{\"distributor_param_status\":true},"
															+ "\"whitelist_setting\":{\"whitelist_status\":true,"
															+ "\"whitelist_tips\":\"登录失败，手机号不在白名单内！\"},"
															+ "\"pickupcode_setting\":{\"pickupcode_status\":true},"
															+ "\"gift_setting\":{\"minus_shop_gift_store\":true,\"check_gift_store\":true},"
															+ "\"sendoms_setting\":{\"ziti_send_oms\":true},"
															+ "\"nostores_setting\":{\"nostores_status\":true},"
															+ "\"recharge_setting\":{\"recharge_status\":false},"
															+ "\"cancel_setting\":{\"repeat_cancel\":true},"
															+ "\"item_store_setting\":{\"item_store_status\":false},"
															+ "\"item_sales_setting\":{\"item_sales_status\":false},"
															+ "\"invoice_setting\":{\"invoice_status\":\"1\",\"invoice_limit\":\"order\","
															+ "\"invoice_method\":\"online\",\"freight_invoice\":\"1\",\"freight_name\":\"运费\","
															+ "\"apply_type\":\"1\",\"invoice_open_term\":30,\"special_invoice\":\"1\","
															+ "\"apply_node\":\"1\",\"invoice_seller_type\":\"1\",\"freight_tax_rate\":6},"
															+ "\"dianwu_setting\":{\"dianwu_show_status\":true},"
															+ "\"item_price_setting\":{\"cart_page\":{\"market_price\":false},"
															+ "\"order_page\":{\"market_price\":false},"
															+ "\"item_page\":{\"market_price\":true,\"member_price\":true,\"svip_price\":true}},"
															+ "\"category_style\":{\"style\":\"items\"},"
															+ "\"medicine_setting\":{\"is_pharma_industry\":1,"
															+ "\"use_third_party_system\":\"kuaizhen580\","
															+ "\"kuaizhen580_config\":{\"client_id\":\"kz-client-001\","
															+ "\"client_secret\":\"kz-secret-abc\",\"kuaizhen_store_id\":12345}},"
															+ "\"open_distributor_divided\":{\"status\":true,\"template_id\":123}}}"),
									@ExampleObject(
											name = "fail-biz-422",
											summary = "分支读取/解析异常（HTTP 仍 200，status_code=422）",
											value = "{\"data\":{\"message\":\"无店铺展示设置读写失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【all.setting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
								+ "traderate/cancel 分支的 Redis 读取异常（DataAccessException）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "all.setting.get")
	@GetMapping(value = "/settings", name = "获取全部配置")
	public ApiResult<Map<String, Object>> getAllSetting(HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data = allSettingsAggregateService.getAllSetting(companyId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "保存店铺隔离白名单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：query 首个非空白值并入、body 覆盖。"
							+ "open_distributor_divided 存在且非 null → 写分支：**仅该键被存储**——原值包进"
							+ " {open_distributor_divided:值} 覆盖 SET Redis OpenDistributorDivided:{companyId}"
							+ "（其余 merged 键忽略；值不校验不归一；序列化/Redis 异常「店铺隔离白名单设置读写失败」"
							+ "HTTP 200+422），data 回显提交原值。否则读回显分支：读同 key，"
							+ "无值/空白/非对象根/内层缺失或非对象 → 默认 {status:false,template_id:0}；"
							+ "命中对象时内层键透传 + status 恒有归一布尔（仅非空字符串 \"true\" 忽略大小写→true）；"
							+ "Redis 读取/解析异常同样「店铺隔离白名单设置读写失败」200+422。"
							+ "副作用：写分支覆盖 SET Redis；读回显分支无。",
			operationId = "companys.opendivided.setting",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "店铺隔离白名单（open_distributor_divided 非 null 触发写入；缺失/null 等价读回显）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOpenDividedSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "write-on",
															summary = "开启店铺隔离（内层 status 字符串 \"true\"）",
															value =
																	"{\"open_distributor_divided\":{\"status\":\"true\",\"template_id\":123}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。写分支成功：data={open_distributor_divided:提交原值}；"
								+ "读回显：data={status:布尔,template_id,...内层透传键}（缺省 {status:false,template_id:0}）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（店铺隔离白名单设置读写失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOpenDividedSettingSaveSuccessEnvelopeDoc.class,
													CompanysOpenDividedSettingReadSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-write",
											summary = "写分支（提交对象原样回显）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"open_distributor_divided\":"
															+ "{\"status\":\"true\",\"template_id\":123}}}"),
									@ExampleObject(
											name = "success-read-default",
											summary = "读回显缺省（open_distributor_divided 缺失/null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"template_id\":0}}"),
									@ExampleObject(
											name = "fail-redis",
											summary = "读写 Redis/序列化失败（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"店铺隔离白名单设置读写失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【distributor.white.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（Redis 读写/序列化异常已捕获为 200+422，本分支仅兜底意外异常）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.white.set")
	@PostMapping(value = "/openDivided/setting", name = "保存店铺隔离白名单")
	public ApiResult<Map<String, Object>> openDistributorDividedSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		boolean writeBranch =
				merged.containsKey("open_distributor_divided")
						&& merged.get("open_distributor_divided") != null;
		if (writeBranch) {
			return ApiResult.ok(
					openDistributorDividedSettingRedisService.setOpenDistributorDivided(companyId, merged));
		}
		return ApiResult.ok(openDistributorDividedSettingRedisService.getOpenDistributorDivided(companyId));
	}

	@Operation(
			summary = "自营商品起订量读写",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。**GET/POST 同方法读写双分支**：query 首个非空白值并入、body 覆盖；"
							+ "query 显式 item_start_num（含空串）补入。merged 中 item_start_num 存在且非 null → 写分支："
							+ "存布尔 = !looselyEqualsFalseString（**布尔 true、字符串 \"false\"、LEGACY 模式下数值 0 判等**"
							+ "→ 存 false；其余含字符串 \"0\"/\"true\"/数值 → 存 true；模式配置"
							+ " ecshopx.companys.item-start-num.weak-string-equals-mode 缺省 MODERN）；"
							+ "覆盖 SET Redis ItemStartNum:{companyId}（序列化失败「保存自营商品起订量设置失败」200+422；"
							+ "**Redis 写入异常未捕获 → 500**）。否则读分支：Redis 值类型原样透传（布尔/数值/字符串），"
							+ "无值/非对象/缺键/null/异常均 {item_start_num:true}。data 恒 1 键。",
			operationId = "item.startnum.setting.get",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "起订量开关（item_start_num 非 null 触发写分支；query 同名键含空串也并入）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysItemStartNumSettingBodyDoc.class),
											examples =
													@ExampleObject(
															name = "write-off",
															summary = "关闭起订量（\"false\" 字符串）",
															value = "{\"item_start_num\":\"false\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={item_start_num}（写分支布尔/读分支存储类型）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（保存自营商品起订量设置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysItemStartNumSettingSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-read-default",
											summary = "读分支缺省（true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_start_num\":true}}"),
									@ExampleObject(
											name = "success-write",
											summary = "写分支（item_start_num=\"false\" → 存 false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_start_num\":false}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "序列化失败（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"保存自营商品起订量设置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【item.startnum.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（写分支 Redis 写入异常未捕获；读分支异常已静默归 true）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "item.startnum.setting.get")
	@RequestMapping(
			value = "/items/startNum/setting",
			method = {RequestMethod.GET, RequestMethod.POST},
			name = "自营商品起订量读写")
	public ApiResult<Map<String, Object>> itemStartNumSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		if (request.getParameterMap().containsKey("item_start_num") && !input.containsKey("item_start_num")) {
			input.put(
					"item_start_num",
					request.getParameter("item_start_num") != null ? request.getParameter("item_start_num") : "");
		}
		boolean writeBranch = input.containsKey("item_start_num") && input.get("item_start_num") != null;
		if (writeBranch) {
			return ApiResult.ok(itemStartNumSettingRedisService.setItemStartNumSetting(companyId, input));
		}
		return ApiResult.ok(itemStartNumSettingRedisService.getItemStartNumSetting(companyId));
	}

	@Operation(
			summary = "供应商商品起订量读写",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。**共享 GET+POST 映射**（同一 handler；springdoc 对 POST 自动去重"
							+ " operationId 加 _1 后缀；操作级 requestBody 同时出现在 GET 与 POST）。"
							+ "双通道：query 首个非空白值并入、body 覆盖；query 空白特例：parameterMap 含"
							+ " supplier_item_start_num 但 merge 丢弃空白值时回填原始参数值或 \"\"。"
							+ "**键存在且非 null → 写分支**（归一 flag=!looselyEqualsFalseString，缺省 MODERN："
							+ "Boolean 取反；字符串仅精确 \"false\" → false，其余 → true；数值 MODERN 一律 true，"
							+ "LEGACY 0→false；整键覆盖写 Redis SupplierItemStartNum:{companyId} 并回显）；"
							+ "否则读分支（null/空白/非对象/解析异常 → {supplier_item_start_num:true}；"
							+ "命中对象透传不归一）。副作用：写分支整键覆盖 Redis；序列化失败 → 422"
							+ "「保存供应商商品起订量设置失败」；Redis 读写异常未捕获 → 500。"
							+ "@Activated(supplieritem.startnum.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "supplieritem.startnum.setting.get",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CompanysSupplierItemStartNumSettingBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "write-false",
														summary = "写分支：字符串 \"false\" → 归一 false",
														value = "{\"supplier_item_start_num\":\"false\"}"),
												@ExampleObject(
														name = "read",
														summary = "读分支：空体/键缺失",
														value = "{}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键"
								+ " supplier_item_start_num（读缺省 true / 写归一回显）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（保存供应商商品起订量设置失败）；"
								+ "@Activated 失败 data.status_code=500 + data.code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysSupplierItemStartNumSettingSuccessEnvelopeDoc.class,
													CompanysSupplierItemStartNumSettingActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-read-default",
											summary = "读分支未设置/损坏（缺省 true）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"supplier_item_start_num\":true}}"),
									@ExampleObject(
											name = "success-write-echo",
											summary = "写分支归一回显（字符串 \"false\" → false）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"supplier_item_start_num\":false}}"),
									@ExampleObject(
											name = "fail-serialize",
											summary = "写序列化失败（HTTP 仍 200）",
											value =
													"{\"data\":{\"message\":\"保存供应商商品起订量设置失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【supplieritem.startnum.setting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401。过滤器/拦截器 Dingo 形态（无 code 键）：缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」。控制器 company_id 缺失/非法（原文不透出）→"
								+ " 包装形态 message=Unable to authenticate user. + code=401001。",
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
											name = "unauthorized-bad-credentials",
											summary = "缺失/非法 Authorization（过滤器/拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 company_id 非法（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden）：checkUserAuth 失败「用户信息错误，checkUserAuth」/「登录验证错误」"
								+ "→ 标准 ApiResult（NON_NULL，data 省略）。",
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
								+ "Redis 读写异常（DataAccessException）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "supplieritem.startnum.setting.get")
	@RequestMapping(
			value = "/supplierItems/startNum/setting",
			method = {RequestMethod.GET, RequestMethod.POST},
			name = "供应商商品起订量读写")
	public ApiResult<Map<String, Object>> supplirItemStartNumSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		if (request.getParameterMap().containsKey("supplier_item_start_num")
				&& !input.containsKey("supplier_item_start_num")) {
			input.put(
					"supplier_item_start_num",
					request.getParameter("supplier_item_start_num") != null
							? request.getParameter("supplier_item_start_num")
							: "");
		}
		boolean writeBranch =
				input.containsKey("supplier_item_start_num") && input.get("supplier_item_start_num") != null;
		if (writeBranch) {
			return ApiResult.ok(
					supplierItemStartNumSettingRedisService.setSupplierItemStartNumSetting(companyId, input));
		}
		return ApiResult.ok(supplierItemStartNumSettingRedisService.getSupplierItemStartNumSetting(companyId));
	}

	@Operation(
			summary = "获取邮件配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。无显式入参。读 Redis mailSetting:{companyId}："
							+ "data 恒 7 键大写 Redis key 字符串（toString 后 trim；缺失/null 归空串）；"
							+ "无值/空白/JSON 解析失败/Redis 访问异常均静默归 7 空串（无业务失败分支）。"
							+ "EMAIL_PASSWORD 空则空串，非空经 MailSettingPasswordCodec 加密返回"
							+ "（Laravel 兼容 Base64(JSON{iv,value,mac})，AES-CBC 固定 IV + HMAC-SHA256；"
							+ "**密钥缺失（ecshopx.mail.password.app-key）或加密失败降级返回明文**）。"
							+ "副作用：无（只读 Redis）。",
			operationId = "companys.mail.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data=邮件配置恒 7 键"
								+ "（EMAIL_SMTP_PORT/EMAIL_RELAY_HOST/EMAIL_SENDER/EMAIL_USER/EMAIL_PASSWORD/"
								+ "EMAIL_ACTIVATION_H5_DOMAIN/EMAIL_ACTIVATION_PC_DOMAIN；未设置/异常归 7 空串）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysMailSettingGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未设置/缓存损坏/Redis 异常（7 空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"EMAIL_SMTP_PORT\":\"\","
															+ "\"EMAIL_RELAY_HOST\":\"\",\"EMAIL_SENDER\":\"\",\"EMAIL_USER\":\"\","
															+ "\"EMAIL_PASSWORD\":\"\",\"EMAIL_ACTIVATION_H5_DOMAIN\":\"\","
															+ "\"EMAIL_ACTIVATION_PC_DOMAIN\":\"\"}}"),
									@ExampleObject(
											name = "success-configured",
											summary = "已配置（EMAIL_PASSWORD 为加密载荷）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"EMAIL_SMTP_PORT\":\"465\","
															+ "\"EMAIL_RELAY_HOST\":\"smtp.example.com\","
															+ "\"EMAIL_SENDER\":\"noreply@example.com\","
															+ "\"EMAIL_USER\":\"noreply@example.com\","
															+ "\"EMAIL_PASSWORD\":"
															+ "\"eyJpdiI6IldETjRUWGd6Wkc1dlEzUlRjSEprWVE9PSIsInZhbHVlIjoiYTlRY004TWxIQlB4MjVpRkxrM1ZwUT09IiwibWFjIjoiMjVjM2U4YzhiNmMzNGZmNTk1Y2JjZjM1NTU1MjFiYTc1NWVkMWUyOGUxNTIxNWE1MzExNWZiYTZkMmYzNDM2ZSJ9\","
															+ "\"EMAIL_ACTIVATION_H5_DOMAIN\":\"https://m.example.com\","
															+ "\"EMAIL_ACTIVATION_PC_DOMAIN\":\"https://www.example.com\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【mail.setting.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（readMailSetting 已捕获解析/Redis 异常归默认，本分支仅兜底意外异常）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "mail.setting.get")
	@GetMapping(value = "/mail/setting", name = "获取邮件配置")
	public ApiResult<MailSettingResponse> getMailSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data = mailSettingRedisService.readMailSetting(companyId);
		return ApiResult.ok(buildMailSettingResponse(data));
	}

	@Operation(
			summary = "保存邮件配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。双通道：query 首个非空白值并入、body 覆盖。7 键大写 Redis key 白名单"
							+ "（其余键忽略，值 toString 后 trim）：EMAIL_SMTP_PORT/EMAIL_RELAY_HOST/EMAIL_USER 必填非空；"
							+ "EMAIL_SENDER 必填非空且经 InternetAddress.validate；EMAIL_PASSWORD 空沿用已存明文、"
							+ "非空先尝试 Laravel 兼容解密（GET 加密载荷可原样回传）失败视为新明文，最终为空报错；"
							+ "两激活域名可选（键存在取 String.valueOf、null 归空串，缺省沿用已存值；trim 去 \\r\\n 截断 512）。"
							+ "校验失败 BadRequestException（badRequest=DINGO_422 → HTTP 200 + data.status_code=422）。"
							+ "副作用：先读后覆盖 SET Redis mailSetting:{companyId} = 7 键配置（**密码明文存储**；"
							+ "序列化/Redis 异常「保存邮件配置失败」200+422）。成功 data 恒 {status:true}。",
			operationId = "companys.mail.setting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "邮件配置（7 键大写 Redis key 白名单；port/relay/sender/user 必填，password 空沿用已存值）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysMailSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-config",
															summary = "保存完整配置（新明文密码）",
															value =
																	"{\"EMAIL_SMTP_PORT\":\"465\",\"EMAIL_RELAY_HOST\":\"smtp.example.com\",\"EMAIL_SENDER\":\"noreply@example.com\",\"EMAIL_USER\":\"noreply@example.com\",\"EMAIL_PASSWORD\":\"smtp-pass-123\",\"EMAIL_ACTIVATION_H5_DOMAIN\":\"https://m.example.com\",\"EMAIL_ACTIVATION_PC_DOMAIN\":\"https://www.example.com\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（SMTP端口不能为空/SMTP服务器地址不能为空/"
								+ "发件人邮箱不能为空且格式正确/SMTP用户名不能为空/SMTP密码不能为空/保存邮件配置失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysMailSettingSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-save",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "SMTP 端口缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"SMTP端口不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "序列化/Redis 写入失败（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"保存邮件配置失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【mail.setting.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（saveMailSetting 已捕获序列化/Redis 异常为 200+422；读取已有配置异常已静默归默认）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "mail.setting.set")
	@PostMapping(value = "/mail/setting", name = "保存邮件配置")
	public ApiResult<Map<String, Object>> saveMailSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> existing = mailSettingRedisService.readMailSetting(companyId);
		LinkedHashMap<String, String> config = validateAndBuildMailConfig(merged, existing);
		mailSettingRedisService.saveMailSetting(companyId, config);
		return ApiResult.ok(Map.of("status", Boolean.TRUE));
	}

	@Operation(
			summary = "酷家乐路由配置查询",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（readCompanyIdForKujiale："
							+ "JWT 缺失/空 → UnauthorizedException「未登录」经 unauthorized=true 包装为 401001；"
							+ "company_id null/≤0/非数值 → ResourceException「无法获取公司ID」HTTP 200+422）。"
							+ "无显式入参。读共享 Redis kujiale:config:{companyId}（sharedStringRedisTemplate）："
							+ "data 恒 2 键 {appKey,appSecret}，存储文本节点原样（**appSecret 明文返回不脱敏**），"
							+ "非文本/null/缺键归空串；无值/空白/解析或 Redis 异常均静默归两空串"
							+ "（存储中的 updated 时间戳不透出）。**成功响应为裸 {success:true,data} 体，"
							+ "非 ApiResult code/msg 信封**。副作用：无（只读 Redis）。",
			operationId = "companys.kujiale.config.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸体 {success:true,data:{appKey,appSecret}}（未设置/异常归两空串）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（无法获取公司ID）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysKujialeConfigGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-configured",
											summary = "已配置（appSecret 明文原样）",
											value =
													"{\"success\":true,\"data\":{\"appKey\":\"3001234567\","
															+ "\"appSecret\":\"9f8e7d6c5b4a3210\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未设置/缓存损坏/Redis 异常（两空串）",
											value = "{\"success\":true,\"data\":{\"appKey\":\"\",\"appSecret\":\"\"}}"),
									@ExampleObject(
											name = "fail-company-id",
											summary = "company_id 缺失/非法（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/空经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【kujiale.config.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（readConfig 已捕获全部读取/解析异常归默认，本分支仅兜底意外异常）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "kujiale.config.get")
	@GetMapping(value = "/kujiale/config", name = "酷家乐路由配置查询")
	public ResponseEntity<Map<String, Object>> getKujialeConfig(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdForKujiale(request);
		Map<String, Object> data = kujialeConfigRedisService.readConfig(companyId);
		LinkedHashMap<String, Object> body = new LinkedHashMap<>();
		body.put("success", Boolean.TRUE);
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	@Operation(
			summary = "酷家乐路由配置保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（readCompanyIdForKujiale："
							+ "JWT 缺失/空 → UnauthorizedException「未登录」经 unauthorized=true 包装为 401001；"
							+ "company_id null/≤0/非数值 → ResourceException「无法获取公司ID」HTTP 200+422）。"
							+ "双通道：query 首个非空白值并入、body 覆盖。仅读 appKey/appSecret 两键（其余键忽略）："
							+ "均必填、须为字符串（CharSequence）、trim 后非空，违反 → BadRequestException"
							+ "（badRequest=DINGO_422 → HTTP 200 + data.status_code=422）。"
							+ "副作用：trim 后覆盖 SET 共享 Redis kujiale:config:{companyId} = "
							+ "{appKey,appSecret,updated:当前 epoch 秒}（序列化失败「酷家乐配置序列化失败」200+422；"
							+ "Redis 写入异常未捕获 → 500）。成功 data 恒 {success:true,message:\"保存成功\"}。",
			operationId = "companys.kujiale.config.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "酷家乐应用凭据（appKey/appSecret 均必填、须为字符串、trim 后非空；query 同名键并入）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysKujialeConfigSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-config",
															summary = "保存凭据（两键齐全）",
															value =
																	"{\"appKey\":\"3001234567\",\"appSecret\":\"9f8e7d6c5b4a3210\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={success:true,message:\"保存成功\"}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（无法获取公司ID/酷家乐 appKey 不能为空/"
								+ "酷家乐 appKey 须为字符串/酷家乐 appSecret 不能为空/酷家乐 appSecret 须为字符串/"
								+ "酷家乐配置序列化失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysKujialeConfigSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-save",
											summary = "保存成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true,"
															+ "\"message\":\"保存成功\"}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "appKey 缺失（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"酷家乐 appKey 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-serialize",
											summary = "序列化失败（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"酷家乐配置序列化失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/空经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【kujiale.config.set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（Redis 写入异常未捕获；序列化异常已捕获为 200+422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "kujiale.config.set")
	@PostMapping(value = "/kujiale/config", name = "酷家乐路由配置保存")
	public ApiResult<Map<String, Object>> saveKujialeConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdForKujiale(request);
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		validateKujialeSaveBody(input);
		Object ak = input.get("appKey");
		Object sk = input.get("appSecret");
		String appKey = ak instanceof String s ? s.trim() : ((CharSequence) ak).toString().trim();
		String appSecret = sk instanceof String s ? s.trim() : ((CharSequence) sk).toString().trim();
		kujialeConfigRedisService.writeConfig(companyId, appKey, appSecret);
		LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
		payload.put("success", Boolean.TRUE);
		payload.put("message", "保存成功");
		return ApiResult.ok(payload);
	}

	private static long readCompanyIdForKujiale(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new ResourceException("无法获取公司ID");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new ResourceException("无法获取公司ID");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new ResourceException("无法获取公司ID");
		}
	}

	private static void validateKujialeSaveBody(Map<String, Object> input) {
		if (input == null) {
			throw new BadRequestException("酷家乐保存参数体无效");
		}
		if (!input.containsKey("appKey") || input.get("appKey") == null) {
			throw new BadRequestException("酷家乐 appKey 不能为空");
		}
		Object rawKey = input.get("appKey");
		if (!(rawKey instanceof CharSequence)) {
			throw new BadRequestException("酷家乐 appKey 须为字符串");
		}
		String appKey = rawKey.toString().trim();
		if (appKey.isEmpty()) {
			throw new BadRequestException("酷家乐 appKey 不能为空");
		}
		if (!input.containsKey("appSecret") || input.get("appSecret") == null) {
			throw new BadRequestException("酷家乐 appSecret 不能为空");
		}
		Object rawSecret = input.get("appSecret");
		if (!(rawSecret instanceof CharSequence)) {
			throw new BadRequestException("酷家乐 appSecret 须为字符串");
		}
		String appSecret = rawSecret.toString().trim();
		if (appSecret.isEmpty()) {
			throw new BadRequestException("酷家乐 appSecret 不能为空");
		}
	}
}
