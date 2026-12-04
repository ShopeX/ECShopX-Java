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

package cn.shopex.ecshopx.wechat.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatOffiaccountQrcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatOffiaccountQrcodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatOffiaccountQrcodeUnboundFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatOffiaccountQrcodeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaUploadBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaUploadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaUploadBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaUploadUnboundFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaUploadActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaAuthorizerSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaAuthorizerBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaAuthorizerActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaCartremindGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaCartremindGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaCartremindGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaCartremindSetBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaCartremindSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaCartremindSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaCartremindSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaCodeunlimitSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaCodeunlimitBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaCodeunlimitActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaConfigDetailPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSaveConfigBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSaveConfigSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSaveConfigBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSaveConfigActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaDomainListBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaDomainListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaDomainListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaDomainListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTemplateDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTemplateDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTemplateDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTemplateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTemplateListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTemplateListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaOnlycodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaOnlycodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaOnlycodeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsSetBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsUpdateBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsSettingAllBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsSettingAllSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsSettingAllParamFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsSettingAllMissingRowFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPageParamsSettingAllActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPrivacyGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPrivacyGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPrivacyGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPrivacySetBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPrivacySetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPrivacySetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPrivacySetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaRevertSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaRevertBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaRevertActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSaveDomainBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSaveDomainSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSaveDomainBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSaveDomainUnboundAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSaveDomainActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSubmitReviewBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSubmitReviewSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSubmitReviewBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSubmitReviewCheckFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSubmitReviewWxFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaSubmitReviewActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTemplatesListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTestQrcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTestQrcodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTestQrcodeSecretFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTestQrcodeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTryReleaseBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTryReleaseSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTryReleaseBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTryReleaseWxFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaTryReleaseActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaUndocodeauditSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaUndocodeauditBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaUndocodeauditActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPrivacyExtFileBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPrivacyExtFileSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPrivacyExtFileBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaPrivacyExtFileActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaDetailWeappDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.wechat.service.WechatAuthQueryService;
import cn.shopex.ecshopx.wechat.service.WechatOpenUserPlatformService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaAuthorizerListService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaCartremindSettingService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaGetDomainListService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaGetWxaDetailService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaGetTemplateListService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaGetTestQrcodeService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaGetPrivacySettingService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaGetTemplateWeappDetailService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaGetTemplateWeappListService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaSaveDomainService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaPageParamsSettingService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaSetPrivacySettingService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaUploadPrivacyExtFileService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaSaveConfigService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaRevertCodeReleaseService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaTryReleaseService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaUndocodeauditService;
import cn.shopex.ecshopx.wechat.service.wxa.OffiaccountForeverQrcodeService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaUploadWxaCodeUnlimitService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaUploadWxaInputMergeService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaUploadWxaService;
import cn.shopex.ecshopx.wechat.service.wxa.model.MergedUploadWxaInput;
import cn.shopex.ecshopx.wechat.service.wxa.model.SavePageAllParamsRow;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

@AdminAuth
@ShopLog
@Tag(name = "管理端-微信小程序/公众号码", description = "微信小程序管理与二维码（wechat wxa）")
@RestController("wechatAdminV1Wxa")
@RequestMapping("/api/v1")
public class WxaController {

	private final WxaUploadWxaInputMergeService mergeService;
	private final WxaUploadWxaService wxaUploadWxaService;
	private final WechatAuthQueryService wechatAuthQueryService;
	private final WxaUploadPrivacyExtFileService wxaUploadPrivacyExtFileService;
	private final WxaCartremindSettingService wxaCartremindSettingService;
	private final WxaGetDomainListService wxaGetDomainListService;
	private final WxaSaveDomainService wxaSaveDomainService;
	private final WxaPageParamsSettingService wxaPageParamsSettingService;
	private final WxaSetPrivacySettingService wxaSetPrivacySettingService;
	private final WxaGetPrivacySettingService wxaGetPrivacySettingService;
	private final WxaTryReleaseService wxaTryReleaseService;
	private final WxaRevertCodeReleaseService wxaRevertCodeReleaseService;
	private final WxaSaveConfigService wxaSaveConfigService;
	private final OffiaccountForeverQrcodeService offiaccountForeverQrcodeService;
	private final WxaAuthorizerListService wxaAuthorizerListService;
	private final WxaGetWxaDetailService wxaGetWxaDetailService;
	private final ObjectMapper objectMapper;
	private final WxaUploadWxaCodeUnlimitService wxaUploadWxaCodeUnlimitService;
	private final WxaGetTemplateWeappDetailService wxaGetTemplateWeappDetailService;
	private final WxaGetTemplateWeappListService wxaGetTemplateWeappListService;
	private final WxaGetTemplateListService wxaGetTemplateListService;
	private final WxaGetTestQrcodeService wxaGetTestQrcodeService;
	private final WxaUndocodeauditService wxaUndocodeauditService;

	public WxaController(
			WxaUploadWxaInputMergeService mergeService,
			WxaUploadWxaService wxaUploadWxaService,
			WechatAuthQueryService wechatAuthQueryService,
			WxaUploadPrivacyExtFileService wxaUploadPrivacyExtFileService,
			WxaCartremindSettingService wxaCartremindSettingService,
			WxaGetDomainListService wxaGetDomainListService,
			WxaSaveDomainService wxaSaveDomainService,
			WxaPageParamsSettingService wxaPageParamsSettingService,
			WxaSetPrivacySettingService wxaSetPrivacySettingService,
			WxaGetPrivacySettingService wxaGetPrivacySettingService,
			WxaTryReleaseService wxaTryReleaseService,
			WxaRevertCodeReleaseService wxaRevertCodeReleaseService,
			WxaSaveConfigService wxaSaveConfigService,
			OffiaccountForeverQrcodeService offiaccountForeverQrcodeService,
			WxaAuthorizerListService wxaAuthorizerListService,
			WxaGetWxaDetailService wxaGetWxaDetailService,
			ObjectMapper objectMapper,
			WxaUploadWxaCodeUnlimitService wxaUploadWxaCodeUnlimitService,
			WxaGetTemplateWeappDetailService wxaGetTemplateWeappDetailService,
			WxaGetTemplateWeappListService wxaGetTemplateWeappListService,
			WxaGetTemplateListService wxaGetTemplateListService,
			WxaGetTestQrcodeService wxaGetTestQrcodeService,
			WxaUndocodeauditService wxaUndocodeauditService) {
		this.mergeService = mergeService;
		this.wxaUploadWxaService = wxaUploadWxaService;
		this.wechatAuthQueryService = wechatAuthQueryService;
		this.wxaUploadPrivacyExtFileService = wxaUploadPrivacyExtFileService;
		this.wxaCartremindSettingService = wxaCartremindSettingService;
		this.wxaGetDomainListService = wxaGetDomainListService;
		this.wxaSaveDomainService = wxaSaveDomainService;
		this.wxaPageParamsSettingService = wxaPageParamsSettingService;
		this.wxaSetPrivacySettingService = wxaSetPrivacySettingService;
		this.wxaGetPrivacySettingService = wxaGetPrivacySettingService;
		this.wxaTryReleaseService = wxaTryReleaseService;
		this.wxaRevertCodeReleaseService = wxaRevertCodeReleaseService;
		this.wxaSaveConfigService = wxaSaveConfigService;
		this.offiaccountForeverQrcodeService = offiaccountForeverQrcodeService;
		this.wxaAuthorizerListService = wxaAuthorizerListService;
		this.wxaGetWxaDetailService = wxaGetWxaDetailService;
		this.objectMapper = objectMapper;
		this.wxaUploadWxaCodeUnlimitService = wxaUploadWxaCodeUnlimitService;
		this.wxaGetTemplateWeappDetailService = wxaGetTemplateWeappDetailService;
		this.wxaGetTemplateWeappListService = wxaGetTemplateWeappListService;
		this.wxaGetTemplateListService = wxaGetTemplateListService;
		this.wxaGetTestQrcodeService = wxaGetTestQrcodeService;
		this.wxaUndocodeauditService = wxaUndocodeauditService;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "公众号永久二维码",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；类级无 @DingoResponse，**方法级 DINGO/DINGO_422/unau"
					+ "thorized=true**）。query authorizer_appid：trim 空白 → **200 {url:\"\",base64Image:\"\"}**（不报"
					+ "错）；非空但本公司无 bind+未删除行 → **嵌入 400 + code 400001**「小程序未绑定，请重新绑定」（原文措辞）。query is_base64：trim"
					+ " 后非空且非「0」→ true（微信式真值），否则 false。副作用：微信 qrcode/create 永久二维码（scene=appid 字符串）写调用；is_base64"
					+ " 真时下载图片转 data:image/jpg;base64, 前缀（下载空 → 空串）。data 键集三态：正常假 → 仅 {url}；正常真 → {url,base64Im"
					+ "age}；appid 空白/非 Resource 异常 → {url:\"\",base64Image:\"\"}。WxErrorException → 422 {微信errm"
					+ "sg}（空时「微信接口调用失败」）。成功为标准 ApiResult {code:200,msg:success,data}。类级 @ShopLog；produces=appli"
					+ "cation/json。@Activated(**wechat.wxa.codeunlimit**，复用小程序码 alias，代码原样) 失败 → HTTP 200 + dat"
					+ "a.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.offiaccountcodeforever",
			parameters = {
				@Parameter(name = "authorizer_appid", in = ParameterIn.QUERY,
						description = "公众号 appid（trim；空白 → 200 双空串键；非空未绑定本公司 → 嵌入 400+400001）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "is_base64", in = ParameterIn.QUERY,
						description = "是否返回 Base64 图片（trim 非空且非「0」→ true；缺省 false）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 键集三态（{url} / {url,base64Image} / 双空串）"
						+ "。参数失败：data.status_code=422（登录上下文无效 / 微信errmsg）；未绑定：data.status_code=400 + code=400001。@A"
						+ "ctivated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatOffiaccountQrcodeSuccessEnvelopeDoc.class,
													WechatOffiaccountQrcodeBizFailEnvelopeDoc.class,
													WechatOffiaccountQrcodeUnboundFailEnvelopeDoc.class,
													WechatOffiaccountQrcodeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "仅 url（is_base64 假）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":\"https://mp.weixin.qq.com/cgi-bin/s"
													+ "howqrcode?ticket=TICKET_DEMO\"}}"),
									@ExampleObject(
											name = "success-base64",
											summary = "url + base64Image",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":\"https://mp.weixin.qq.com/cgi-bin/s"
													+ "howqrcode?ticket=TICKET_DEMO\",\"base64Image\":\"data:image/jpg;base64,/9j/4AAQSkZJRg=="
													+ "\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "appid 空白/异常（双空串键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":\"\",\"base64Image\":\"\"}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定（嵌入 400 + code 400001）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.codeunlimit】\",\"status_code\":500,\"code\":"
													+ "400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（服务内非 Resource 异常已捕获转双空串）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.codeunlimit")
	@GetMapping(
			value = "/wechat/offiaccountcodeforever",
			name = "公众号永久二维码",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getOffiaccountCodeForever(
			@Parameter(hidden = true) @RequestParam(value = "authorizer_appid", required = false) String authorizerAppid,
			@Parameter(hidden = true) @RequestParam(value = "is_base64", required = false) String isBase64Raw) {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		String appid = authorizerAppid == null ? "" : authorizerAppid.trim();
		Map<String, Object> data = offiaccountForeverQrcodeService.getOffiaccountCodeForever(
				companyId, appid, isBase64QueryTruthyLikeWechat(isBase64Raw));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static boolean isBase64QueryTruthyLikeWechat(String raw) {
		if (raw == null) {
			return false;
		}
		String s = raw.trim();
		if (s.isEmpty()) {
			return false;
		}
		if ("0".equals(s)) {
			return false;
		}
		return true;
	}

	// 本接口直接返回统一 ApiResult 封装，由 Spring MVC 消息转换器写入 JSON 响应体。
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "获取授权小程序列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO）。无 query/path/body 入参。来源本公司 bind+未删"
					+ "除小程序行（无绑定 → list=[]）；weapp 行按 appid 匹配（查询异常静默按无行）。行恒 12 键（与详情差异：多 is_direct，无 service_ty"
					+ "pe_info/business_info/operator_id/bind_status/company_id）；weapp 12 键子对象或空串；weappTemplate"
					+ " 模板元数据对象或空串（template_name 回退解析）。只读，无写副作用。成功为标准 ApiResult {code:200,msg:success,data:{lis"
					+ "t}}。类级 @ShopLog；produces=application/json。@Activated(wechat.wxa.authorizer) 失败 → HTTP 20"
					+ "0 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.authorizer")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={list}（行恒 12 键；无绑定 []）。参数失败：data.stat"
						+ "us_code=422（登录上下文无效）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaAuthorizerSuccessEnvelopeDoc.class,
													WechatWxaAuthorizerBizFailEnvelopeDoc.class,
													WechatWxaAuthorizerActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一小程序（12 键，weapp 12 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"authorizer_appid\":\"wx12345678"
													+ "90abcdef\",\"authorizer_appsecret\":null,\"auto_publish\":0,\"is_direct\":0,\"nick_name"
													+ "\":\"示例小程序\",\"head_img\":null,\"verify_type_info\":0,\"qrcode_url\":null,\"principal_na"
													+ "me\":\"示例科技有限公司\",\"signature\":null,\"weapp\":{\"authorizer_appid\":\"wx1234567890abcde"
													+ "f\",\"operator_id\":10,\"company_id\":1,\"reason\":\"\",\"audit_status\":0,\"release_sta"
													+ "tus\":0,\"audit_time\":\"1764892800\",\"template_id\":0,\"template_name\":\"yykweishop\""
													+ ",\"template_ver\":\"1\",\"release_ver\":\"1.0.0\",\"visitstatus\":1},\"weappTemplate\":{"
													+ "\"domain\":{\"requestdomain\":[\"https://api.example.com\"]}}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无绑定（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[]}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.authorizer】\",\"status_code\":500,\"code\":4"
													+ "00500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（weapp 查询异常已捕获静默）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.authorizer")
	@GetMapping(
			value = "/wxa/authorizer",
			name = "获取授权小程序列表",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getWxaList() {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		List<Map<String, Object>> list = wxaAuthorizerListService.getWxaList(companyId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("list", list);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "获取小程序模版列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO）。无 query/path/body 入参。模板集来自配置 ecsho"
					+ "px.wechat.wxa-template-list-fallback-keys（逗号分隔 key，缺省 yykweishop），每 key 一行（含 DB 无行的 fall"
					+ "back）。行恒 5 键：template_id（key_name LIMIT 1，**不过滤禁用**；null/无行 → 0）、domain（恒五列空数组）、name（tag"
					+ " trim 优先否则 name，无行空串）、key_name、authorizer（本公司绑定小程序按 weappTemplate.key_name 匹配 → 12 键行；无匹"
					+ "配 → {}）。只读，无写副作用。成功为标准 ApiResult {code:200,msg:success,data:{list}}。类级 @ShopLog；produces"
					+ "=application/json。@Activated(wechat.wxa.template.list) 失败 → HTTP 200 + data.status_code="
					+ "500 + data.code（400500/400002/42014）。**同 alias 另有 /wxa/templates/list 端点（后续条目），operation"
					+ "Id 以路径区分**。",
			operationId = "wechat.wxa.gettemplateweapplist")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={list}（每配置 key 一行，恒 5 键）。参数失败：data.st"
						+ "atus_code=422（登录上下文无效）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaTemplateListSuccessEnvelopeDoc.class,
													WechatWxaTemplateListBizFailEnvelopeDoc.class,
													WechatWxaTemplateListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "默认模板一行（authorizer={} 无绑定）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"template_id\":12,\"domain\":{\""
													+ "requestdomain\":[],\"wsrequestdomain\":[],\"uploaddomain\":[],\"downloaddomain\":[],\"we"
													+ "bviewdomain\":[]},\"name\":\"default\",\"key_name\":\"yykweishop\",\"authorizer\":{}}]}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.template.list】\",\"status_code\":500,\"code"
													+ "\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.template.list")
	@GetMapping(
			value = "/wxa/gettemplateweapplist",
			name = "获取小程序模版列表",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getTemplateWeappList() {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		List<Map<String, Object>> list = wxaGetTemplateWeappListService.getTemplateWeappList(companyId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("list", list);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "获取小程序模版详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO）。query template_id：trim 后**前导数字解析**"
					+ "（PHP intval 式；缺省 → null 参与查询）。模板按 template_id+未禁用 LIMIT 1（无行 → 422「小程序模板不存在或已禁用」）。data=模"
					+ "板行 14 键（template_id/template_id_2 null→0；is_only/is_disabled Boolean；domain JSON+Redis 五"
					+ "列合并；**desc 与 description 同值重复键**，代码原样）+ authorizer 恒有：本公司 weapp 行（company+key_name）无 → {"
					+ "}；有但 appid 空/授权行缺失 → 422「授权数据不一致」；命中 → 16 键子对象（business_info JSON 解码 + weapp 12 键子对象）。只读"
					+ "，无写副作用。成功为标准 ApiResult {code:200,msg:success,data}。类级 @ShopLog；produces=application/json"
					+ "。@Activated(wechat.wxa.template.detail) 失败 → HTTP 200 + data.status_code=500 + data.code"
					+ "（400500/400002/42014）。",
			operationId = "wechat.wxa.template.detail",
			parameters = {
				@Parameter(name = "template_id", in = ParameterIn.QUERY,
						description = "微信模板ID（trim 前导数字解析；缺省 null；无启用行 → 422「小程序模板不存在或已禁用」）",
						example = "12", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=模板 14 键 + authorizer（16 键子对象或 {}）。参数/"
						+ "业务失败：data.status_code=422（模板不存在或已禁用 / 授权数据不一致 / 登录上下文无效）。@Activated 失败：data.status_code="
						+ "500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaTemplateDetailSuccessEnvelopeDoc.class,
													WechatWxaTemplateDetailBizFailEnvelopeDoc.class,
													WechatWxaTemplateDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "模板详情（authorizer={} 无绑定）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":3,\"key_name\":\"yykweishop\",\"name"
													+ "\":\"标准商城模板\",\"tag\":\"default\",\"template_id\":12,\"template_id_2\":0,\"version\":\"1"
													+ ".0.0\",\"is_only\":false,\"description\":\"标准商城\",\"domain\":{\"requestdomain\":[\"https"
													+ "://api.example.com\"]},\"is_disabled\":false,\"created\":1764892800,\"updated\":17648928"
													+ "00,\"desc\":\"标准商城\",\"authorizer\":{}}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "模板不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"小程序模板不存在或已禁用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.template.detail】\",\"status_code\":500,\"cod"
													+ "e\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.template.detail")
	@GetMapping(
			value = "/wxa/gettemplateweappdetail",
			name = "获取小程序模版详情",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getTemplateWeappDetail(
			@Parameter(hidden = true) @RequestParam(value = "template_id", required = false) String templateIdRaw) {
		Integer templateIdNullable;
		if (templateIdRaw == null) {
			templateIdNullable = null;
		} else {
			String s = templateIdRaw.trim();
			templateIdNullable = (int) LeadingNumberParser.parseAsLong(s);
		}
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		LinkedHashMap<String, Object> data =
				wxaGetTemplateWeappDetailService.getTemplateWeappDetail(companyId, templateIdNullable);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "上架小程序审核",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d/operator_id 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；类级无 @DingoResponse，方法级 DINGO）。aut"
					+ "horizer_appid 链：JWT 有效值 → 用之；否则回退本公司已绑定小程序（仅入编排参数）。**标准 @RequestBody Map（JSON 对象）**：wxaA"
					+ "ppId/wxa_name/templateName/templateOptions 四键，**query 非空白优先**（templateName query 存在即优先，缺"
					+ "省 yykweishop）；templateOptions **仅 body 且须 Map/List<Map>**（query 提供 → 422「模板参数格式错误」；List "
					+ "逐 Map 合并；null → {}；透传 ext_json）。wxaAppId 须本公司 bind+未删除（否则 **嵌入 400+400001**「小程序未绑定，请重新绑定"
					+ "」）；模板不存在 → 422「选择的小程序模板不存在」/「小程序模板不存在」。副作用（自动提审开关 ecshopx.wechat.is-automatic-submit-rev"
					+ "iew）：true → submitAudit（类目校验「请在微信小程序中设置服务类目」/微信 submit_audit「微信审核提交失败」{errmsg}/模板行缺失写占位 "
					+ "weapp audit_status=3 仍成功）；false → onlyCommitTempCode（绑定模板冲突「授权小程序已绑定其他模版，请换一个重试」400/开放平台"
					+ "校验 400/modify_domain「域名配置失败」400/commit 代码）。成功为标准 ApiResult {code:200,msg:success,data:{s"
					+ "tatus:true}}（恒 1 键）。POST 触发类级 @ShopLog；produces=application/json。@Activated(wechat.wxa.c"
					+ "reate) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON 对象；query 同名参数优先（templateOptions 仅 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaUploadBodyDoc.class),
											examples =
													@ExampleObject(
															name = "upload-body",
															summary = "上传默认模板",
															value =
															"{\"wxaAppId\":\"wx1234567890abcdef\",\"wxa_name\":\"示例小程序\",\"templateName\":\"yykweisho"
															+ "p\",\"templateOptions\":{\"extEnable\":true}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（占位 weapp 行也 true）。参数/业务"
						+ "失败：data.status_code=422 缺省/部分分支 400；未绑定：400 + code=400001。@Activated 失败：data.status_code"
						+ "=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaUploadSuccessEnvelopeDoc.class,
													WechatWxaUploadBizFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaUploadActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "上架成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "模板不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"选择的小程序模板不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "小程序未绑定（嵌入 400 + code 400001）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.create】\",\"status_code\":500,\"code\":40050"
													+ "0}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：body 非法 JSON/非对象（HttpMessageNotReadable）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；token/序列化异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.create")
	@PostMapping(value = "/wxa", name = "上架小程序审核", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadWxa(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Object operatorIdObj = map.get("operator_id");
		if (operatorIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long operatorId;
		try {
			operatorId = Long.parseLong(String.valueOf(operatorIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAuth = map.get("authorizer_appid");
		String jwtAuthorizer = rawAuth == null ? null : String.valueOf(rawAuth).trim();
		String authorizerAppid;
		if (!WechatOpenUserPlatformService.hasEffectiveAuthorizerAppid(jwtAuthorizer)) {
			authorizerAppid =
					Objects.requireNonNullElse(wechatAuthQueryService.findBoundMiniProgramAuthorizerAppid(companyId), "");
		} else {
			authorizerAppid = jwtAuthorizer;
		}
		MergedUploadWxaInput merged = mergeService.merge(request, body);
		wxaUploadWxaService.uploadWxa(companyId, authorizerAppid, operatorId, merged);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", true);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "上传小程序码base64",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO）。appid 链：query wxaAppId 非空白 → 用之；否则"
					+ " JWT authorizer_appid；均空 → 422「需显式 wxaAppId 或 JWT authorizer_appid」。须本公司 bind+未删除（否则嵌入 4"
					+ "00+400001「小程序未绑定，请重新绑定」）。query page：trim 空白 → 缺省 pages/index。**其余全部 query 参数进 scene**：原始"
					+ " queryString 逐段 URL 解码（非法编码 → 422「查询参数编码无效」；首个同名保留；剔除 regionauth_id/wxaAppId/page/collec"
					+ "tion_id；空/「undefined」/「0」值剔除；distributor_id 改名 did）；空集 → scene=「1」。副作用：微信 getwxacodeunli"
					+ "mit（env_version=release，auto_color=true）；41030 → 422「小程序页面尚未发布或未通过审核」；其他 WxError → 422 {"
					+ "errmsg}；响应空 →「获取小程序码失败：响应为空」。成功为标准 ApiResult {code:200,msg:success,data:{base64Image}}（d"
					+ "ata:image/jpg;base64, 前缀）。类级 @ShopLog；produces=application/json。@Activated(wechat.wxa.co"
					+ "deunlimit) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.codeunlimit.qrcode",
			parameters = {
				@Parameter(name = "wxaAppId", in = ParameterIn.QUERY,
						description = "小程序 appid（非空白优先于 JWT authorizer_appid；均空 → 422；须本公司已绑定）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "小程序页面路径（trim；缺省 pages/index；未发布 → 422「小程序页面尚未发布或未通过审核」）",
						example = "pages/index", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺ID（可选；非空非「0」时进 scene 并改名 did）",
						example = "12", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={base64Image}。参数/业务失败：data.status_cod"
						+ "e=422（文案清单见 WechatWxaCodeunlimitBizFailData）；未绑定：400 + code=400001。@Activated 失败：data.st"
						+ "atus_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaCodeunlimitSuccessEnvelopeDoc.class,
													WechatWxaCodeunlimitBizFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaCodeunlimitActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "小程序码 Base64",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"base64Image\":\"data:image/jpg;base64,/9j/"
													+ "4AAQSkZJRg==\"}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "页面未发布（嵌入 422）",
											value = "{\"data\":{\"message\":\"小程序页面尚未发布或未通过审核\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定（嵌入 400 + code 400001）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.codeunlimit】\",\"status_code\":500,\"code\":"
													+ "400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.codeunlimit")
	@GetMapping(
			value = "/wxa/codeunlimit",
			name = "上传小程序码base64",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadWxaCodeUnlimit(@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAuth = map.get("authorizer_appid");
		String jwtAuthorizer = rawAuth == null ? null : String.valueOf(rawAuth).trim();
		Map<String, Object> data = wxaUploadWxaCodeUnlimitService.uploadWxaCodeUnlimit(companyId, jwtAuthorizer, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "体验二维码base64",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO/DINGO_422）。query wxaAppId：trim 后缺失/"
					+ "空白/**字符串0** → 422「wxaAppId 不能为空」；须本公司绑定行（无 → **code=400001+status_code=400「小程序未绑定，请重新绑定」"
					+ "**）。query is_direct（缺省 0）：空白/0 → 微信 getwxacode（无 path 体验码）；非空非 0 → createwxaqrcode（**pat"
					+ "h=/pages/index，width=430**）。绑定行 is_direct=1 走直连（secret 空白 → **code=400001+status_code=40"
					+ "0「当前公众号或小程序未配置secret」**），否则第三方运行时。微信失败：WxErrorException → **toResource 嵌入 422 微信原文（不映射真实"
					+ " 401）**；响应空 → 422「获取体验版二维码失败：响应为空」；响应为 JSON（首非空白字符 {）→ 422 errmsg 原文/「获取体验版二维码失败」。成功 dat"
					+ "a={base64Image:\"data:image/jpg;base64,...\"}（恒 1 键）。副作用：微信二维码生成调用；无本地写库。produces=applic"
					+ "ation/json。@Activated(wechat.wxa.testqrcode) 失败 → HTTP 200 + data.status_code=500 + data"
					+ ".code（400500/400002/42014）。",
			operationId = "wechat.wxa.testqrcode",
			parameters = {
				@Parameter(name = "wxaAppId", in = ParameterIn.QUERY, required = true,
						description = "小程序 appid（Spring 可缺省但业务必填：缺失/空白/字符串0 → 422；须本公司绑定）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "is_direct", in = ParameterIn.QUERY,
						description = "带页面路径开关（缺省 0；空白/0 → getwxacode 无 path；非空非 0 → createwxaqrcode path=/pages/index width=430）",
						example = "0", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={base64Image}（data URI）。参数/微信失败：data."
						+ "status_code=422（登录上下文无效 / wxaAppId 不能为空 / 响应为空 / 微信 errmsg 原文）。未绑定/直连 secret 缺失：data.cod"
						+ "e=400001 + status_code=400（两种文案）。@Activated 失败：data.status_code=500 + code（400500/400002"
						+ "/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaTestQrcodeSuccessEnvelopeDoc.class,
													WechatWxaTestQrcodeBizFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaTestQrcodeSecretFailEnvelopeDoc.class,
													WechatWxaTestQrcodeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "体验二维码 data URI（示例 Base64 截断）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"base64Image\":\"data:image/jpg;base64,/9j/4AAQSkZJRg==\"}}"),
									@ExampleObject(
											name = "fail-appid",
											summary = "wxaAppId 不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"wxaAppId 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "小程序未绑定（code=400001 + status_code=400）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-secret",
											summary = "直连 secret 缺失（code=400001 + status_code=400）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未配置secret\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.testqrcode】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422；微信 WxError 走 toResource 嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；运行时异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.testqrcode")
	@GetMapping(
			value = "/wxa/testqrcode",
			name = "体验二维码base64",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getTestQrcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "wxaAppId", required = false) String wxaAppId,
			@Parameter(hidden = true) @RequestParam(value = "is_direct", defaultValue = "0") String isDirect) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Map<String, Object> data = wxaGetTestQrcodeService.getTestQrcode(companyId, wxaAppId, isDirect);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "尝试发布",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO/DINGO_422）。**@FlexibleBody(required"
					+ "=false) Map**：走上架同款 merge（wxaAppId/wxa_name query 非空白优先、templateName 缺省 yykweishop、templ"
					+ "ateOptions 仅 body），**本端点仅使用 wxaAppId**（其余键解析但不使用；templateOptions query 非空白仍 422「模板参数格式错误"
					+ "」）；JSON body 非法 → 真实 400。wxaAppId 缺失/空白/字符串0 → 422「wxaAppId 不能为空」；未绑定本公司 → **code=400001"
					+ "+status_code=400**。微信 getlatestauditstatus：errcode>0 → 422 errmsg 原文/「微信接口错误」；status=1 →"
					+ " message=「小程序审核失败，请查看失败原因」（weapp audit_status=2 行回写 1+reason）；status=2 → 「小程序正在审核」；其他 → "
					+ "release（**errcode 0/85052 均成功**；≠0 且 ≠85052 → **嵌入 400** errmsg/「微信接口错误」）→ weapp 回写（audi"
					+ "t_status=2 → 0+release_status=1+release_ver；=0 → release_status=1+release_ver；其他/无行不写）→ "
					+ "「小程序发布成功」。WxError：40001/40014/41001/42001 → 真实 401；-1 → 嵌入 500；其他 → errmsg+errcode 原值。成功"
					+ "为标准 ApiResult {code:200,msg:success,data:{message}}（恒 1 键，三种文案）。POST 触发类级 @ShopLog；produ"
					+ "ces=application/json。@Activated(wechat.wxa.tryrelease) 失败 → HTTP 200 + data.status_code="
					+ "500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.tryrelease",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "仅 wxaAppId 被使用（query 非空白优先）；merge 其余键解析但不使用",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaTryReleaseBodyDoc.class),
											examples =
													@ExampleObject(
															name = "tryrelease-body",
															summary = "尝试发布指定小程序",
															value = "{\"wxaAppId\":\"wx1234567890abcdef\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={message}（发布成功/正在审核/审核失败三种文案）。参数/查询失败"
						+ "：data.status_code=422（登录上下文无效 / wxaAppId 不能为空 / 模板参数格式错误 / 微信接口错误・errmsg）。release 业务失败：d"
						+ "ata.status_code=400（errmsg；85052 视为成功）；WxError -1 → 500 / 其他 errcode 原值。未绑定：data.code=40"
						+ "0001 + status_code=400。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaTryReleaseSuccessEnvelopeDoc.class,
													WechatWxaTryReleaseBizFailEnvelopeDoc.class,
													WechatWxaTryReleaseWxFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaTryReleaseActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-released",
											summary = "发布成功（weapp 回写 release_status=1）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"小程序发布成功\"}}"),
									@ExampleObject(
											name = "success-auditing",
											summary = "审核中（status=2，无写库）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"小程序正在审核\"}}"),
									@ExampleObject(
											name = "fail-appid",
											summary = "wxaAppId 不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"wxaAppId 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx-release",
											summary = "release 业务失败（嵌入 400）",
											value = "{\"data\":{\"message\":\"微信接口错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "小程序未绑定（code=400001 + status_code=400）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.tryrelease】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "或微信 WxErrorException errcode 40001/40014/41001/42001 → UnauthorizedException（文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/运行时异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.tryrelease")
	@PostMapping(value = "/wxa/tryrelease", name = "尝试发布", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> tryRelease(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		MergedUploadWxaInput merged = mergeService.merge(request, body);
		String raw = merged.wxaAppId() == null ? "" : merged.wxaAppId().trim();
		if (!WxaUploadWxaService.wxaAppIdHasText(raw)) {
			throw new BadRequestException("wxaAppId 不能为空");
		}
		if (!wechatAuthQueryService.isMiniProgramWxaBoundToCompany(companyId, raw)) {
			throw new ResourceException("小程序未绑定，请重新绑定", 400, 400001);
		}
		String message = wxaTryReleaseService.tryRelease(companyId, raw);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "审核撤回",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO/DINGO_422）。query wxaAppId：**原始参数（不 "
					+ "trim）null/空串/字符串0 → 跳过绑定校验**；其他值 trim 后校验本公司绑定（未绑定 → **code=400001+status_code=400**）。本公"
					+ "司 weapp 无该 appid 行 → 422「没有需要撤回的版本」（wxaAppId 缺省时通常走此分支）。**GET 触发微信审核撤回**（undocodeaudit，写"
					+ "操作走 GET，代码原样）：errcode=0 → weapp 行回写 audit_status=0+release_status=1（无行不写）→ 成功 data={mess"
					+ "age:null}（恒 1 键）；87013 → 422「撤回次数达到上限（每天一次，每个月10次）」；-1 → 422「微信系统错误」；其他非 0 → 422 errmsg "
					+ "原文（空白 → 「微信接口错误」）。WxError：40001/40014/41001/42001 → 真实 401；-1 → 嵌入 500「微信系统繁忙, 请稍后重试」；其他"
					+ " → errmsg+errcode 原值；非 WxError → 422「微信接口请求失败」。produces=application/json。@Activated(wech"
					+ "at.wxa.undocodeaudit) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/420"
					+ "14）。",
			operationId = "wechat.wxa.undocodeaudit",
			parameters = {
				@Parameter(name = "wxaAppId", in = ParameterIn.QUERY,
						description = "小程序 appid（原始参数 null/空串/字符串0 跳过绑定校验；其他值须本公司绑定 + weapp 行存在）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={message:null}（恒 1 键；weapp 回写 audit_s"
						+ "tatus=0+release_status=1）。参数/微信失败：data.status_code=422（登录上下文无效 / 没有需要撤回的版本 / 撤回次数达到上限 / "
						+ "微信系统错误 / errmsg 原文）。未绑定：data.code=400001 + status_code=400。@Activated 失败：data.status_cod"
						+ "e=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaUndocodeauditSuccessEnvelopeDoc.class,
													WechatWxaUndocodeauditBizFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaUndocodeauditActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "撤回成功（message 恒 null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":null}}"),
									@ExampleObject(
											name = "fail-no-version",
											summary = "没有需要撤回的版本（嵌入 422）",
											value = "{\"data\":{\"message\":\"没有需要撤回的版本\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "errcode 87013 撤回次数上限（嵌入 422）",
											value =
"{\"data\":{\"message\":\"撤回次数达到上限（每天一次，每个月10次）\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "小程序未绑定（code=400001 + status_code=400）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.undocodeaudit】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "或微信 WxErrorException errcode 40001/40014/41001/42001 → UnauthorizedException（文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/运行时异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.undocodeaudit")
	@GetMapping(
			value = "/wxa/undocodeaudit",
			name = "审核撤回",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> undocodeaudit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "wxaAppId", required = false) String wxaAppId) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		String raw = wxaAppId == null ? "" : wxaAppId.trim();
		if (WxaUploadWxaService.wxaAppIdRawParamRequiresBindingCheck(wxaAppId)) {
			if (!wechatAuthQueryService.isMiniProgramWxaBoundToCompany(companyId, raw)) {
				throw new ResourceException("小程序未绑定，请重新绑定", 400, 400001);
			}
		}
		wxaUndocodeauditService.undocodeaudit(companyId, raw);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", null);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "回退版本",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO/DINGO_422）。query wxaAppId：trim 后缺失/"
					+ "空白/**\"0\"** → **不调微信直接成功 data={message:null}**；非空校验本公司绑定（未绑定 → **code=400001+status_cod"
					+ "e=400**）。**GET 触发微信版本回退**（REVERT_CODE_RELEASE，写操作走 GET，代码原样）：client 捕获一切异常 → null；errcod"
					+ "e=0（含无 errcode 键）→ message=微信响应整体透传；87011 → 422「现网已经在灰度发布，不能进行版本回退」；87012 → 422「该版本不能回退」"
					+ "；-1 → 422「微信系统错误」；**其他非 0 errcode → 成功 data={message:null}**。成功为标准 ApiResult {code:200,m"
					+ "sg:success,data:{message}}（恒 1 键）。无本地写库。produces=application/json。@Activated(wechat.wxa."
					+ "revertcoderelease) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）"
					+ "。",
			operationId = "wechat.wxa.revertcoderelease",
			parameters = {
				@Parameter(name = "wxaAppId", in = ParameterIn.QUERY,
						description = "小程序 appid（trim 后缺失/空白/字符串0 → 不调微信，成功 message=null；非空校验本公司绑定）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={message}（微信 errcode=0 → 响应透传；no-op/异"
						+ "常吞掉/其他非 0 errcode → null）。参数/微信业务失败：data.status_code=422（登录上下文无效 / 87011 灰度 / 87012 不能回退"
						+ " / -1 微信系统错误）。未绑定：data.code=400001 + status_code=400。@Activated 失败：data.status_code=500 "
						+ "+ code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaRevertSuccessEnvelopeDoc.class,
													WechatWxaRevertBizFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaRevertActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "回退成功（微信 errcode=0 响应透传）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":{\"errcode\":0,\"errmsg\":\"ok\"}}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "wxaAppId 缺失/0 或异常吞掉/其他非 0 errcode（message=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":null}}"),
									@ExampleObject(
											name = "fail-revert",
											summary = "errcode 87012 该版本不能回退（嵌入 422）",
											value = "{\"data\":{\"message\":\"该版本不能回退\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "小程序未绑定（code=400001 + status_code=400）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.revertcoderelease】\",\"status_code\":500,\"c"
													+ "ode\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；微信调用异常已被 client 吞掉，通常仅绑定查询等未捕获异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.revertcoderelease")
	@GetMapping(
			value = "/wxa/revertcoderelease",
			name = "回退版本",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> revertcoderelease(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "wxaAppId", required = false) String wxaAppId) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		String raw = wxaAppId == null ? "" : wxaAppId.trim();
		if (!WxaUploadWxaService.wxaAppIdHasText(raw)) {
			Map<String, Object> data = new LinkedHashMap<>();
			data.put("message", null);
			return ResponseEntity.ok(ApiResult.ok(data));
		}
		if (!wechatAuthQueryService.isMiniProgramWxaBoundToCompany(companyId, raw)) {
			throw new ResourceException("小程序未绑定，请重新绑定", 400, 400001);
		}
		JsonNode message = wxaRevertCodeReleaseService.revertcoderelease(companyId, raw);
		Map<String, Object> data = new LinkedHashMap<>();
		if (message == null) {
			data.put("message", null);
		} else {
			data.put("message", message);
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "保存页面挂件配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 方法级 DINGO_400 → HTTP 200 嵌入 status_code=400**）。**@Flex"
					+ "ibleBody(required=false) Map**：template_name/page_name/name query 优先 body String 化覆盖；par"
					+ "ams body containsKey 优先否则 query 参数；JSON body 非法 → 真实 400「请求体格式错误」。template_name pc/h5/ap"
					+ "p 直通否则须模板行（400「小程序模板不存在」）；page_name 空白 → index；name=组件名可 null。params：Map 深拷贝 / List → 数字"
					+ "键索引 Map / JSON 字符串须对象或数组（否则 400「params 须为 JSON 对象或数组」）；null → {}。副作用：INSERT weapp_settin"
					+ "g（version=v1.0.0/pages_template_id=0/sort_by=0，params 旧序列化格式）+ **回填新 id 进 params 再 UPDAT"
					+ "E**（无语言分表写入）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。POST 触发类级 "
					+ "@ShopLog；produces=application/json。@Activated(wechat.wxa.pageparams.setting.set) 失败 → HT"
					+ "TP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.pageparams.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "template_name/page_name/name query 优先；params body 优先（Map/List/JSON 串）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaPageParamsSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "保存 goodsScroll 挂件",
															value =
															"{\"template_name\":\"yykweishop\",\"page_name\":\"index\",\"name\":\"goodsScroll\",\"par"
															+ "ams\":{\"is_open\":true,\"data\":[{\"item_id\":4001}]}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/业务失败：data.status_cod"
						+ "e=400（模板不存在 / params 格式 / 登录上下文无效；方法级 DINGO_400）。@Activated 失败：data.status_code=500 + co"
						+ "de（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaPageParamsSetSuccessEnvelopeDoc.class,
													WechatWxaPageParamsSetBizFailEnvelopeDoc.class,
													WechatWxaPageParamsSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-params",
											summary = "params 格式非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"params 须为 JSON 对象或数组\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.pageparams.setting.set】\",\"status_code\":50"
													+ "0,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 400 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/序列化异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.pageparams.setting.set")
	@PostMapping(
			value = "/wxa/pageparams/setting",
			name = "保存页面挂件配置",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> setPageParams(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		String templateName = mergedString(request, body, "template_name");
		String pageName = mergedString(request, body, "page_name");
		if (pageName == null || pageName.isBlank()) {
			pageName = "index";
		}
		String configName = mergedString(request, body, "name");
		LinkedHashMap<String, Object> params = normalizePageParams(request, body);
		wxaPageParamsSettingService.setPageParams(companyId, templateName, pageName, configName, params);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String mergedString(HttpServletRequest request, Map<String, Object> body, String key) {
		String v = request.getParameter(key);
		if (body != null && body.containsKey(key) && body.get(key) != null) {
			v = String.valueOf(body.get(key));
		}
		return v;
	}

	private static Object mergedObject(HttpServletRequest request, Map<String, Object> body, String key) {
		if (body != null && body.containsKey(key) && body.get(key) != null) {
			return body.get(key);
		}
		if (request.getParameterMap().containsKey(key)) {
			return request.getParameter(key);
		}
		return null;
	}

	private static boolean isDistributorIdTruthy(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Boolean b) {
			return Boolean.TRUE.equals(b);
		}
		if (v instanceof Number n) {
			return n.longValue() != 0;
		}
		String s = String.valueOf(v).trim();
		return !s.isEmpty() && !"0".equals(s);
	}

	private static String distributorIdToShopVersionSuffix(Object v) {
		if (v instanceof Boolean b && Boolean.TRUE.equals(b)) {
			return "1";
		}
		if (v instanceof Number n) {
			if (n.doubleValue() == (double) n.longValue()) {
				return Long.toString(n.longValue());
			}
			return String.valueOf(v).trim();
		}
		return String.valueOf(v).trim();
	}

	private static int oneBasedRowIndexFromKey(Object key) {
		if (key instanceof Number n) {
			return n.intValue() + 1;
		}
		if (key == null) {
			return 1;
		}
		if (key instanceof String s) {
			s = s.trim();
			if (s.isEmpty()) {
				return 1;
			}
			if (s.matches("-?(0|[1-9]\\d*)")) {
				return Integer.parseInt(s) + 1;
			}
			return 1;
		}
		return oneBasedRowIndexFromKey(String.valueOf(key));
	}

	private List<SavePageAllParamsRow> parseConfigRowsForSavePageAllParams(
			HttpServletRequest request, Map<String, Object> body) {
		Object raw = null;
		if (body != null && body.containsKey("config")) {
			raw = body.get("config");
		} else if (request.getParameterMap().containsKey("config")) {
			raw = request.getParameter("config");
		}
		if (raw == null) {
			throw new BadRequestException("config 须为合法 JSON");
		}
		if (raw instanceof List<?> list) {
			List<SavePageAllParamsRow> out = new ArrayList<>(list.size());
			for (int i = 0; i < list.size(); i++) {
				Object item = list.get(i);
				if (!(item instanceof Map<?, ?> m)) {
					throw new BadRequestException("config 须为合法 JSON");
				}
				out.add(new SavePageAllParamsRow(i + 1, deepCopyParamMap(m)));
			}
			return out;
		}
		if (raw instanceof Map<?, ?>) {
			JsonNode root = objectMapper.valueToTree(raw);
			if (!root.isObject()) {
				throw new BadRequestException("config 须为合法 JSON");
			}
			List<SavePageAllParamsRow> out = new ArrayList<>();
			for (Iterator<Entry<String, JsonNode>> it = root.fields(); it.hasNext(); ) {
				Entry<String, JsonNode> e = it.next();
				String k = e.getKey();
				JsonNode vNode = e.getValue();
				if (!vNode.isObject()) {
					throw new BadRequestException("config 须为合法 JSON");
				}
				out.add(
						new SavePageAllParamsRow(
								oneBasedRowIndexFromKey(k), deepCopyParamMap(jsonObjectToParamMap(vNode))));
			}
			return out;
		}
		JsonNode root;
		if (raw instanceof String s) {
			try {
				root = objectMapper.readTree(s.trim());
			} catch (Exception e) {
				throw new BadRequestException("config 须为合法 JSON");
			}
		} else if (raw instanceof JsonNode jn) {
			root = jn;
		} else {
			throw new BadRequestException("config 须为合法 JSON");
		}
		if (root == null || root.isNull()) {
			throw new BadRequestException("config 须为合法 JSON");
		}
		if (root.isArray()) {
			List<SavePageAllParamsRow> out = new ArrayList<>(root.size());
			for (int i = 0; i < root.size(); i++) {
				JsonNode el = root.get(i);
				if (!el.isObject()) {
					throw new BadRequestException("config 须为合法 JSON");
				}
				out.add(new SavePageAllParamsRow(i + 1, jsonObjectToParamMap(el)));
			}
			return out;
		}
		if (root.isObject()) {
			List<SavePageAllParamsRow> out = new ArrayList<>();
			for (Iterator<Entry<String, JsonNode>> it = root.fields(); it.hasNext(); ) {
				Entry<String, JsonNode> e = it.next();
				JsonNode vNode = e.getValue();
				if (!vNode.isObject()) {
					throw new BadRequestException("config 须为合法 JSON");
				}
				out.add(new SavePageAllParamsRow(oneBasedRowIndexFromKey(e.getKey()), jsonObjectToParamMap(vNode)));
			}
			return out;
		}
		throw new BadRequestException("config 须为合法 JSON");
	}

	private LinkedHashMap<String, Object> normalizePageParams(HttpServletRequest request, Map<String, Object> body) {
		Object raw = null;
		if (body != null && body.containsKey("params")) {
			raw = body.get("params");
		} else if (request.getParameterMap().containsKey("params")) {
			raw = request.getParameter("params");
		}
		if (raw == null) {
			return new LinkedHashMap<>();
		}
		if (raw instanceof Map<?, ?> m) {
			return deepCopyParamMap(m);
		}
		if (raw instanceof List<?> list) {
			return listToIndexedParamMap(list);
		}
		if (raw instanceof String s) {
			JsonNode root;
			try {
				root = objectMapper.readTree(s.trim());
			} catch (Exception e) {
				throw new BadRequestException("params 须为 JSON 对象或数组");
			}
			if (root.isObject()) {
				return jsonObjectToParamMap(root);
			}
			if (root.isArray()) {
				return jsonArrayToIndexedParamMap(root);
			}
			throw new BadRequestException("params 须为 JSON 对象或数组");
		}
		throw new BadRequestException("params 须为 JSON 对象或数组");
	}

	private LinkedHashMap<String, Object> deepCopyParamMap(Map<?, ?> m) {
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), normalizeParamValue(e.getValue()));
		}
		return out;
	}

	private Object normalizeParamValue(Object v) {
		if (v instanceof Map<?, ?> m) {
			return deepCopyParamMap(m);
		}
		if (v instanceof List<?> list) {
			List<Object> out = new ArrayList<>(list.size());
			for (Object item : list) {
				out.add(normalizeParamValue(item));
			}
			return out;
		}
		return v;
	}

	private LinkedHashMap<String, Object> listToIndexedParamMap(List<?> list) {
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (int i = 0; i < list.size(); i++) {
			out.put(String.valueOf(i), normalizeParamValue(list.get(i)));
		}
		return out;
	}

	private LinkedHashMap<String, Object> jsonObjectToParamMap(JsonNode node) {
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		node.fields().forEachRemaining(e -> out.put(e.getKey(), jsonNodeToParamValue(e.getValue())));
		return out;
	}

	private LinkedHashMap<String, Object> jsonArrayToIndexedParamMap(JsonNode arr) {
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (int i = 0; i < arr.size(); i++) {
			out.put(String.valueOf(i), jsonNodeToParamValue(arr.get(i)));
		}
		return out;
	}

	private Object jsonNodeToParamValue(JsonNode n) {
		if (n.isObject()) {
			return jsonObjectToParamMap(n);
		}
		if (n.isArray()) {
			List<Object> out = new ArrayList<>(n.size());
			for (JsonNode c : n) {
				out.add(jsonNodeToParamValue(c));
			}
			return out;
		}
		if (n.isNull()) {
			return null;
		}
		if (n.isBoolean()) {
			return n.booleanValue();
		}
		if (n.isNumber()) {
			if (n.isIntegralNumber()) {
				return n.longValue();
			}
			return n.doubleValue();
		}
		if (n.isTextual()) {
			return n.asText();
		}
		throw new BadRequestException("params 须为 JSON 对象或数组");
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "获取页面配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO）。template_name：pc/h5/app 直通，否则须模板行存"
					+ "在（无 → 422「小程序模板不存在」）。page_name 空白 → index；distributor_id 真值 → version=shop_{distributor_"
					+ "id}，否则 version trim 缺省 v1.0.0；country_code 空白 → zh-CN（语言译文优先覆盖 params）。**name 假值（null/空白"
					+ "/「0」）→ 聚合模式 data={list,config}**（config=params 同时含 name+base 键的行浅拷贝）；name 真值 → data=行数组（"
					+ "name trim 过滤）。行恒 6 键（page_name 空白→index）；params 解码 Map（非 Map → 422「装修配置格式无效」）+ user_id/d"
					+ "istributor_id 恒 0 + e_activity_id 缺失补 0 + 首行 is_open 缺失补 true；goodsScroll/goodsGrid（data"
					+ " 非空 List）/goodsGridTab（list 容器）触发商品价格回填。**空结果 → 合成单行 {params:{is_open:true}}**。只读，无写副作用。"
					+ "成功为标准 ApiResult {code:200,msg:success,data}。类级 @ShopLog；produces=application/json。@Activ"
					+ "ated(wechat.wxa.pageparams.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code"
					+ "（400500/400002/42014）。",
			operationId = "wechat.wxa.pageparams.setting.get",
			parameters = {
				@Parameter(name = "template_name", in = ParameterIn.QUERY,
						description = "模板 key（pc/h5/app 直通；否则须模板存在）",
						example = "yykweishop", schema = @Schema(type = "string")),
				@Parameter(name = "name", in = ParameterIn.QUERY,
						description = "组件名过滤（**假值 null/空白/「0」→ 聚合模式 {list,config}**；真值 trim 过滤 → 行数组）",
						example = "goodsScroll", schema = @Schema(type = "string")),
				@Parameter(name = "page_name", in = ParameterIn.QUERY,
						description = "页面名（空白 → index）",
						example = "index", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺ID（真值 → version=shop_{id}）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(name = "version", in = ParameterIn.QUERY,
						description = "版本（distributor_id 假值时生效；缺省 v1.0.0）",
						example = "v1.0.0", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语言标签（空白 → zh-CN；译文命中覆盖 params）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=行数组（name 真值）或 {list,config}（name 假值）；"
						+ "空结果合成 {params:{is_open:true}} 单行。参数/业务失败：data.status_code=422（模板不存在 / 装修配置格式无效 / 登录上下文无效"
						+ "）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaPageParamsGetSuccessEnvelopeDoc.class,
													WechatWxaPageParamsGetBizFailEnvelopeDoc.class,
													WechatWxaPageParamsGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-array",
											summary = "name 真值 → 行数组（6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":501,\"template_name\":\"yykweishop\""
													+ ",\"company_id\":1,\"name\":\"goodsScroll\",\"page_name\":\"index\",\"params\":{\"user_id"
													+ "\":0,\"distributor_id\":0,\"e_activity_id\":0,\"is_open\":true}}]}"),
									@ExampleObject(
											name = "success-aggregate",
											summary = "name 假值 → {list,config}",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":501,\"template_name\":\"yy"
													+ "kweishop\",\"company_id\":1,\"name\":\"goodsScroll\",\"page_name\":\"index\",\"params\":"
													+ "{\"user_id\":0,\"distributor_id\":0,\"e_activity_id\":0,\"is_open\":true}}],\"config\":["
													+ "]}}"),
									@ExampleObject(
											name = "success-synthetic",
											summary = "空结果（合成 1 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"params\":{\"is_open\":true}}],"
													+ "\"config\":[]}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "模板不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"小程序模板不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.pageparams.setting.get】\",\"status_code\":50"
													+ "0,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/语言分表异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.pageparams.setting.get")
	@GetMapping(
			value = "/wxa/pageparams/setting",
			name = "获取页面配置",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getParamByTempName(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "template_name", required = false) String templateName,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String name,
			@Parameter(hidden = true) @RequestParam(value = "page_name", required = false) String pageName,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId,
			@Parameter(hidden = true) @RequestParam(value = "version", required = false) String version,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCode) {
		long companyId = requireCompanyIdFromOperatorJwt(request);
		String localeTagForI18n =
				(countryCode == null || countryCode.isBlank()) ? "zh-CN" : countryCode.trim();
		Object body =
				wxaPageParamsSettingService.getParamByTempName(
						companyId, templateName, name, pageName, distributorId, version, localeTagForI18n);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	private static long requireCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "更新页面配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 方法级 DINGO_400 → HTTP 200 嵌入 status_code=400**）。**@Flex"
					+ "ibleBody(required=false) Map**：id/params body 非 null 值优先，否则 query/表单参数；JSON body 非法 → 真实"
					+ " 400「请求体格式错误」。id：数字/整数串 → WHERE id=值；**null/空白 → WHERE id IS NULL**；非整数 → -1（均不校验影响行数，0 "
					+ "行仍成功）。params：**serializeLoose 宽松序列化原样存**（null → N;；字符串尝试 JSON；Map/List/标量均可，无格式校验）。副作用：U"
					+ "PDATE weapp_setting params（company_id+id）+ **id>0 时同步默认语言分表**。成功为标准 ApiResult {code:200,"
					+ "msg:success,data:{status:true}}（恒 1 键）。PUT 触发类级 @ShopLog；produces=application/json。@Acti"
					+ "vated(wechat.wxa.pageparams.setting.update) 失败 → HTTP 200 + data.status_code=500 + data."
					+ "code（400500/400002/42014）。",
			operationId = "wechat.wxa.pageparams.setting.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "id/params body 非 null 值优先，否则 query/表单参数",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaPageParamsUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "按 id 更新 params",
															value = "{\"id\":501,\"params\":{\"is_open\":true,\"data\":[{\"item_id\":4001}]}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（0 行更新也 true）。参数失败：data."
						+ "status_code=400（登录上下文无效；方法级 DINGO_400）。@Activated 失败：data.status_code=500 + code（400500/"
						+ "400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaPageParamsUpdateSuccessEnvelopeDoc.class,
													WechatWxaPageParamsUpdateBizFailEnvelopeDoc.class,
													WechatWxaPageParamsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 400）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.pageparams.setting.update】\",\"status_code\""
													+ ":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 400 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/语言分表异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.pageparams.setting.update")
	@PutMapping(
			value = "/wxa/pageparams/setting",
			name = "更新页面配置",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateParamsById(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Object idRaw = mergedObject(request, body, "id");
		Object paramsRaw = mergedObject(request, body, "params");
		wxaPageParamsSettingService.updateParamsById(companyId, idRaw, paramsRaw);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "保存页面配置全集",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 方法级 DINGO_400 → HTTP 200 嵌入 status_code=400**）。**@Flex"
					+ "ibleBody(required=false) Map**：template_name/page_name/version query 优先 body String 化覆盖（"
					+ "不 trim）；distributor_id/config body 非 null 值优先（config 含 null 也优先）否则 query；JSON body 非法 → "
					+ "真实 400「请求体格式错误」。template_name pc/h5/app 直通否则须 wxapp_template 行或 fallback 配置（400「小程序模板不存在"
					+ "」；fallback domain 非法 → 400「选择的小程序模板不存在」）。page_name 空白 → index。distributor_id truthy（非 nu"
					+ "ll/false/0/\"0\"/空串）→ version=shop_+后缀（true→1；整数值数字→long 串；其余 String trim）且 version 参数忽略"
					+ "；否则 version 空白 → **v1.0.1**。config：数组（元素须对象，sort=下标+1）/ 对象（值须对象，sort=整数键+1，非整数键→1）/ JSON"
					+ " 字符串（解析后同上）；缺失/null/非法 → 400「config 须为合法 JSON」；空集合 → 清空该页面既有配置。副作用（事务）：行 id>0 → UPDATE 既"
					+ "有行（company/template/page/version 不匹配 → **422「配置不存在」回滚**）；否则 INSERT 并回填自增 id 进 params；均同步"
					+ "默认语言分表；**未出现的既有行连语言分表一并删除**（pages_template_id 固定 0）。成功为标准 ApiResult {code:200,msg:succes"
					+ "s,data:{status:true}}（恒 1 键）。POST 触发类级 @ShopLog；produces=application/json。@Activated(wec"
					+ "hat.wxa.pageparams.setting.all.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400"
					+ "500/400002/42014）。",
			operationId = "wechat.wxa.pageparams.setting.all.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "template_name/page_name/version query 优先；distributor_id/config body 非 null 值优先（config 亦可为对象或 JSON 字符串）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaPageParamsSettingAllBodyDoc.class),
											examples =
													@ExampleObject(
															name = "setting-all-body",
															summary = "更新一行 + 新增一行（未列出的既有行被删除）",
															value =
													"{\"template_name\":\"yykweishop\",\"page_name\":\"index\",\"version\":\"v1.0.1\",\"confi"
													+ "g\":[{\"id\":501,\"name\":\"goodsScroll\",\"is_open\":true,\"data\":[{\"item_id\":4001}]"
													+ "},{\"name\":\"searchBar\",\"is_open\":true}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数失败：data.status_code=4"
						+ "00（登录上下文无效 / 模板不存在 / config 须为合法 JSON；方法级 DINGO_400）。更新行不存在或归属不符：data.status_code=422（配置"
						+ "不存在；resource=DINGO，事务回滚）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaPageParamsSettingAllSuccessEnvelopeDoc.class,
													WechatWxaPageParamsSettingAllParamFailEnvelopeDoc.class,
													WechatWxaPageParamsSettingAllMissingRowFailEnvelopeDoc.class,
													WechatWxaPageParamsSettingAllActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "全集保存成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-config",
											summary = "config 非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"config 须为合法 JSON\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-missing-row",
											summary = "更新行不存在/归属不符（嵌入 422，事务回滚）",
											value = "{\"data\":{\"message\":\"配置不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.pageparams.setting.all.set】\",\"status_code"
													+ "\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 400 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/语言分表异常未捕获走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.pageparams.setting.all.set")
	@PostMapping(
			value = "/wxa/pageparams/setting_all",
			name = "保存页面配置全集",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> savePageAllParams(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		String templateName = mergedString(request, body, "template_name");
		String pageName = mergedString(request, body, "page_name");
		if (pageName == null || pageName.isBlank()) {
			pageName = "index";
		}
		Object distributorRaw = mergedObject(request, body, "distributor_id");
		String resolvedVersion;
		if (isDistributorIdTruthy(distributorRaw)) {
			resolvedVersion = "shop_" + distributorIdToShopVersionSuffix(distributorRaw);
		} else {
			String ver = mergedString(request, body, "version");
			if (ver == null || ver.isBlank()) {
				resolvedVersion = "v1.0.1";
			} else {
				resolvedVersion = ver;
			}
		}
		List<SavePageAllParamsRow> configRows = parseConfigRowsForSavePageAllParams(request, body);
		wxaPageParamsSettingService.savePageAllParams(
				companyId, templateName, pageName, resolvedVersion, configRows);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "已有模版列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**桩端点**：方法体仅返回 HTTP 200 空响应体（Re"
					+ "sponseEntity<Void>），无入参、不读取 JWT、无任何业务逻辑/副作用。**本方法与类级均无 @DingoResponse** → @Ac"
					+ "tivated 失败时 GlobalExceptionHandler 走非 Dingo 分支：**真实 HTTP 500 标准 ApiResult {code:500,msg:"
					+ "异常文案}**（非嵌入 200）。@Activated(routeAlias=\"wechat.wxa.opentemplate.list\")；类级 @ShopLog。",
			operationId = "wechat.wxa.opentemplate.list"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 **空响应体**（桩端点，无 JSON）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"真实 HTTP 500：@Activated(wechat.wxa.opentemplate.list) 失败（无 Dingo 注解 → 非 Dingo 分支）→ {code:500,msg:异常文案}；其他未处理异常固定「服务器内部错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatWxaConfigDetailPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												value = "{\"code\":500,\"msg\":\"未激活\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.opentemplate.list")
	@GetMapping(value = "/wxa/templates/openlist", name = "已有模版列表")
	public ResponseEntity<Void> getOpenTemplateList() {
		return ResponseEntity.ok().build();
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "wechat.wxa.template.list")
	@Operation(
			summary = "模版列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；方法级 DINGO/DINGO_422）。无显式入参；JWT a"
					+ "uthorizer_appid 被读取但 **service 未使用（代码原样）**。数据源：ecshopx.wechat.template-list-use-fallback"
					+ "-only=true 或 wxapp_template 未禁用行为空 → **fallback 分支**（配置 ecshopx.wechat.wxa-template-list"
					+ "-fallback-keys 逗号分隔 key，逐 key 读 wxa-template-fallback.{key}.* 5 属性；缺省空 → list=[]）；否则 **D"
					+ "B 分支**（未禁用 created 倒序 LIMIT 100，domain JSON + Redis 五列合并去重）。行形态：DB 分支 16 键（toTemplateRow"
					+ "Map 14 键含 **desc 与 description 同值重复键** + template_name + is_open=true）；fallback 分支**裁剪为 "
					+ "9 键**（key_name/name/tag/template_id/version/desc/domain/template_name/is_open；domain 五列各"
					+ "字符串数组）。只读，无写副作用；GET 不触发类级 @ShopLog；produces=application/json。@Activated(wechat.wxa.templ"
					+ "ate.list，与 /wxa/gettemplateweapplist 共用) 失败 → HTTP 200 + data.status_code=500 + data.cod"
					+ "e（400500/400002/42014）。",
			operationId = "wechat.wxa.templates.list"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={list}（DB 分支 16 键行 / fallback 分支 9 键行"
						+ "；无数据 → []）。无业务失败形态。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaTemplatesListSuccessEnvelopeDoc.class,
													WechatWxaTemplateListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-db",
											summary = "DB 分支（16 键行；desc/description 重复键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":3,\"key_name\":\"yykweisho"
													+ "p\",\"name\":\"默认商城模板\",\"tag\":\"default\",\"template_id\":12,\"template_id_2\":0,\"ver"
													+ "sion\":\"v1.0.0\",\"is_only\":false,\"description\":\"默认模板\",\"domain\":{\"requestdomain"
													+ "\":[],\"wsrequestdomain\":[],\"uploaddomain\":[],\"downloaddomain\":[],\"webviewdomain\""
													+ ":[]},\"is_disabled\":false,\"created\":\"2026-01-01T00:00:00\",\"updated\":\"2026-01-01T"
													+ "00:00:00\",\"desc\":\"默认模板\",\"template_name\":\"yykweishop\",\"is_open\":true}]}}"),
									@ExampleObject(
											name = "success-fallback",
											summary = "fallback 分支（9 键裁剪行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"key_name\":\"yykweishop\",\"nam"
													+ "e\":\"默认商城模板\",\"tag\":\"default\",\"template_id\":12,\"version\":\"v1.0.0\",\"desc\":\""
													+ "默认模板\",\"domain\":{\"requestdomain\":[],\"wsrequestdomain\":[],\"uploaddomain\":[],\"dow"
													+ "nloaddomain\":[],\"webviewdomain\":[]},\"template_name\":\"yykweishop\",\"is_open\":true"
													+ "}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无模板且无 fallback 配置（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.template.list】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/wxa/templates/list",
			name = "模版列表",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getTemplateList(@Parameter(hidden = true) HttpServletRequest request) {
		String authorizerAppid = null;
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (attr instanceof Map<?, ?> map) {
			Object rawAuth = map.get("authorizer_appid");
			authorizerAppid = rawAuth == null ? null : String.valueOf(rawAuth).trim();
			if (authorizerAppid != null && authorizerAppid.isEmpty()) {
				authorizerAppid = null;
			}
		}
		List<Map<String, Object>> list = wxaGetTemplateListService.getTemplateList(authorizerAppid);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("list", list);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "开通模版",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**桩端点**：方法体仅返回 HTTP 200 空响应体（Re"
					+ "sponseEntity<Void>），无入参、不读取 JWT、无任何业务逻辑/副作用。**本方法与类级均无 @DingoResponse** → @Ac"
					+ "tivated 失败时 GlobalExceptionHandler 走非 Dingo 分支：**真实 HTTP 500 标准 ApiResult {code:500,msg:"
					+ "异常文案}**（非嵌入 200）。@Activated(routeAlias=\"wechat.wxa.opentemplate\")；POST 触发类级 @ShopLog。",
			operationId = "wechat.wxa.opentemplate"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 **空响应体**（桩端点，无 JSON）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"真实 HTTP 500：@Activated(wechat.wxa.opentemplate) 失败（无 Dingo 注解 → 非 Dingo 分支）→ {code:500,msg:异常文案}；其他未处理异常固定「服务器内部错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatWxaConfigDetailPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												value = "{\"code\":500,\"msg\":\"未激活\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.opentemplate")
	@PostMapping(value = "/wxa/templates/open", name = "开通模版")
	public ResponseEntity<Void> openTemplate() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "weappid",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**桩端点**：方法体仅返回 HTTP 200 空响应体（Re"
					+ "sponseEntity<Void>），无入参、不读取 JWT、无任何业务逻辑/副作用。**本方法与类级均无 @DingoResponse** → @Ac"
					+ "tivated 失败时 GlobalExceptionHandler 走非 Dingo 分支：**真实 HTTP 500 标准 ApiResult {code:500,msg:"
					+ "异常文案}**（非嵌入 200）。@Activated(routeAlias=\"wechat.wxa.weappid\")；类级 @ShopLog。",
			operationId = "wechat.wxa.weappid"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 **空响应体**（桩端点，无 JSON）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"真实 HTTP 500：@Activated(wechat.wxa.weappid) 失败（无 Dingo 注解 → 非 Dingo 分支）→ {code:500,msg:异常文案}；其他未处理异常固定「服务器内部错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatWxaConfigDetailPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												value = "{\"code\":500,\"msg\":\"未激活\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.weappid")
	@GetMapping(value = "/wxa/templates/weappid", name = "weappid")
	public ResponseEntity<Void> getWeappId() {
		return ResponseEntity.ok().build();
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "小程序配置保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**方法不读取 JWT**（无 company 归属校验：se"
					+ "lectById(appid) 存在即更新，跨公司可写，代码原样）；方法级 DINGO。路径 wxaAppId：trim 后 selectById（无行 → 422「未查询到更"
					+ "新数据」）。**@FlexibleBody(required=false) Map**：body 非 null 值优先，否则 query/表单参数；JSON body 非法 →"
					+ " 真实 400「请求体格式错误」。auto_publish 必填：Boolean → 1/0；数字仅 0/1；字符串 trim 仅「0」「1」（null/其他 → 422「自动"
					+ "发布参数错误」）；authorizer_appsecret 可选 String.valueOf trim（null → 空串**覆盖清空**）。副作用：UPDATE wecha"
					+ "t_auth（auto_publish/authorizer_appsecret/updated_at=now）。成功为标准 ApiResult {code:200,msg:s"
					+ "uccess,data:{status:true}}（恒 1 键）。PUT 触发类级 @ShopLog；produces=application/json。@Activated"
					+ "(wechat.wxa.config) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014"
					+ "）。",
			operationId = "wechat.wxa.config",
			parameters = {
				@Parameter(name = "wxaAppId", in = ParameterIn.PATH, required = true,
						description = "小程序 appid（trim selectById；无行 → 422「未查询到更新数据」；无公司归属校验）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "body 非 null 值优先，否则 query/表单参数",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaSaveConfigBodyDoc.class),
											examples =
													@ExampleObject(
															name = "config-body",
															summary = "开启自动发布并设置 secret",
															value = "{\"auto_publish\":1,\"authorizer_appsecret\":\"demo-appsecret\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/业务失败：data.status_cod"
						+ "e=422（自动发布参数错误 / 未查询到更新数据）。@Activated 失败：data.status_code=500 + code（400500/400002/42014"
						+ "）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaSaveConfigSuccessEnvelopeDoc.class,
													WechatWxaSaveConfigBizFailEnvelopeDoc.class,
													WechatWxaSaveConfigActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-auto-publish",
											summary = "auto_publish 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"自动发布参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.config】\",\"status_code\":500,\"code\":40050"
													+ "0}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内无 JWT 校验。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.config")
	@PutMapping(value = "/wxa/config/{wxaAppId}", name = "小程序配置保存", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> saveConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("wxaAppId") String wxaAppId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAutoPublish = mergedObject(request, body, "auto_publish");
		int autoPublish = parseSaveConfigAutoPublish(rawAutoPublish);
		String authorizerAppsecret = mergedString(request, body, "authorizer_appsecret");
		String secretTrimmed = authorizerAppsecret == null ? "" : authorizerAppsecret.trim();
		wxaSaveConfigService.saveConfig(wxaAppId, autoPublish, secretTrimmed);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", true);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseSaveConfigAutoPublish(Object raw) {
		if (raw == null) {
			throw new BadRequestException("自动发布参数错误", 422);
		}
		if (raw instanceof Boolean b) {
			return Boolean.TRUE.equals(b) ? 1 : 0;
		}
		if (raw instanceof Number n) {
			int v = n.intValue();
			if (v == 0 || v == 1) {
				return v;
			}
			throw new BadRequestException("自动发布参数错误", 422);
		}
		String s = String.valueOf(raw).trim();
		if ("0".equals(s)) {
			return 0;
		}
		if ("1".equals(s)) {
			return 1;
		}
		throw new BadRequestException("自动发布参数错误", 422);
	}

	@Operation(
			summary = "获取上架配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**桩端点**：方法体仅返回 HTTP 200 空响应体（Re"
					+ "sponseEntity<Void>），不读取 JWT、不读取路径 wxaAppId、无任何业务逻辑/副作用。**本方法与类级均无 @DingoResponse** → @Ac"
					+ "tivated 失败时 GlobalExceptionHandler 走非 Dingo 分支：**真实 HTTP 500 标准 ApiResult {code:500,msg:"
					+ "异常文案}**（非嵌入 200）。@Activated(routeAlias=\"wechat.wxa.config.detail\")；类级 @ShopLog。",
			operationId = "wechat.wxa.config.detail",
			parameters = {
				@Parameter(name = "wxaAppId", in = ParameterIn.PATH, required = true,
						description = "小程序 appid（**桩端点不读取**，任意值均 200 空体）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 **空响应体**（桩端点，无 JSON）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"真实 HTTP 500：@Activated(wechat.wxa.config.detail) 失败（无 Dingo 注解 → 非 Dingo 分支）→ {code:500,msg:异常文案}；其他未处理异常固定「服务器内部错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatWxaConfigDetailPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												value = "{\"code\":500,\"msg\":\"未激活\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.config.detail")
	@GetMapping(value = "/wxa/config/{wxaAppId}", name = "获取上架配置")
	public ResponseEntity<Void> getConfigDetail(@Parameter(hidden = true) @PathVariable("wxaAppId") String wxaAppId) {
		return ResponseEntity.ok().build();
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "仅上传代码",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d/operator_id 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO）。authorizer_appid 取 JWT"
					+ "（入编排参数）。**@FlexibleBody(required=false) Map，键表同上架审核（WechatWxaUploadBodyDoc：wxaAppId/wxa_"
					+ "name/templateName/templateOptions，query 非空白优先）**。wxaAppId 非空白 → 须本公司 bind+未删除（否则嵌入 400+4"
					+ "00001「小程序未绑定，请重新绑定」）；空白且开放平台开关 openThird=false → 嵌入 400「未配置小程序 AppId 且开放平台已关闭，无法完成域名修改与代"
					+ "码提交」（openThird=true 允许空白走第三方链）。副作用：onlyCommitTempCode 链（模板校验「授权小程序已绑定其他模版，请换一个重试」400/「当前"
					+ "小程序未绑定开放平台，请到微信->开放平台开通」400；模板不存在 422；modify_domain「域名配置失败」400；commit 代码）。成功为标准 ApiResul"
					+ "t {code:200,msg:success,data:{status:true}}（恒 1 键）。POST 触发类级 @ShopLog；produces=applicati"
					+ "on/json。@Activated(wechat.wxa.onlycode) 失败 → HTTP 200 + data.status_code=500 + data.code"
					+ "（400500/400002/42014）。",
			operationId = "wechat.wxa.onlycode",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "键表同上架审核；query 非空白优先（templateOptions 仅 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaUploadBodyDoc.class),
											examples =
													@ExampleObject(
															name = "onlycode-body",
															summary = "仅上传默认模板代码",
															value =
															"{\"wxaAppId\":\"wx1234567890abcdef\",\"wxa_name\":\"示例小程序\",\"templateName\":\"yykweisho"
															+ "p\",\"templateOptions\":{\"extEnable\":true}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/业务失败：data.status_cod"
						+ "e=422 缺省/部分分支 400；未绑定：400 + code=400001。@Activated 失败：data.status_code=500 + code（400500"
						+ "/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaOnlycodeSuccessEnvelopeDoc.class,
													WechatWxaOnlycodeBizFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaOnlycodeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "上传成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-template-conflict",
											summary = "模板冲突（嵌入 400）",
											value =
"{\"data\":{\"message\":\"授权小程序已绑定其他模版，请换一个重试\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定（嵌入 400 + code 400001）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.onlycode】\",\"status_code\":500,\"code\":400"
													+ "500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；token/序列化异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.onlycode")
	@PostMapping(
			value = "/wxa/onlycode",
			name = "仅上传代码",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> commitTempCode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Object operatorIdObj = map.get("operator_id");
		if (operatorIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long operatorId;
		try {
			operatorId = Long.parseLong(String.valueOf(operatorIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAuth = map.get("authorizer_appid");
		String authorizerAppid = rawAuth == null ? "" : String.valueOf(rawAuth).trim();
		MergedUploadWxaInput merged = mergeService.merge(request, body);
		wxaUploadWxaService.commitTempCode(companyId, authorizerAppid, operatorId, merged);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "提交审核",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d/operator_id 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO/DINGO_422）。authorizer_a"
					+ "ppid 取 JWT（无效则查本公司绑定小程序 appid，缺省空串）。**@FlexibleBody(required=false) Map**：wxaAppId/wxa_n"
					+ "ame query 非空白优先否则 body（trim）；templateName **query containsKey 即优先（可 null），无默认值**；templat"
					+ "eOptions 仅 body Map/List<Map>（query 非空白 → 422「模板参数格式错误」；**本端点合并结果未被使用，代码原样**）；JSON body "
					+ "非法 → 真实 400。wxaAppId 非空且非 0 → 本公司绑定校验（未绑定 → **400001+400**）+ token 预检（未绑定/解绑同 400001+400"
					+ "；组件/ticket/直连密钥配置 → 422）。前置校验：weapp 行 template_name 不一致 → **嵌入 400「授权小程序已绑定其他模版，请换一个重试」*"
					+ "*；open-third=true 且开放平台绑定缺失且 openCreate 失败 → 嵌入 400「当前小程序未绑定开放平台，请到微信->开放平台开通」。模板查无 → 42"
					+ "2「选择的小程序模板不存在」。副作用：微信 modify_domain（failOnWechatErrcode=true；异常 → 422 异常原文/「域名配置失败」）→ ge"
					+ "tcategory（category_list 空 → 422「请在微信小程序中设置服务类目」）→ **weapp 行预写 audit_status=2** → submit_"
					+ "audit（errcode>0 且 ≠85009 → **嵌入 400 errmsg 缺省「微信审核提交失败」；weapp 预写行不回滚，无事务**；85009 视为成功）。成"
					+ "功为标准 ApiResult {code:200,msg:success,data:{status:true}}。POST 触发类级 @ShopLog；produces=app"
					+ "lication/json。@Activated(wechat.wxa.submitreview) 失败 → HTTP 200 + data.status_code=500 +"
					+ " data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.submitreview",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "wxaAppId/wxa_name query 非空白优先；templateName query containsKey 即优先（无默认值）；templateOptions 仅 body",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaSubmitReviewBodyDoc.class),
											examples =
													@ExampleObject(
															name = "submitreview-body",
															summary = "按模板提交审核",
															value =
													"{\"wxaAppId\":\"wx1234567890abcdef\",\"wxa_name\":\"示例小程序\",\"templateName\":\"yykweisho"
													+ "p\",\"templateOptions\":{\"extEnable\":true}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（errcode 0/85009）。参数/业务失"
						+ "败：data.status_code=422（登录上下文无效 / 模板参数格式错误 / 选择的小程序模板不存在 / 服务类目 / 域名配置失败 / 组件配置 / 微信接口请求失"
						+ "败）。前置校验失败：data.status_code=400（已绑定其他模版 / 未绑定开放平台）。微信 submit_audit 失败：data.status_code=40"
						+ "0（errmsg；weapp 预写不回滚）；WxError -1 → 500 / 其他 errcode 原值。未绑定：data.code=400001 + status_cod"
						+ "e=400（两种文案）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaSubmitReviewSuccessEnvelopeDoc.class,
													WechatWxaSubmitReviewBizFailEnvelopeDoc.class,
													WechatWxaSubmitReviewCheckFailEnvelopeDoc.class,
													WechatWxaSubmitReviewWxFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaSaveDomainUnboundAuthFailEnvelopeDoc.class,
													WechatWxaSubmitReviewActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "提交成功（status=true；errcode 0/85009）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-category",
											summary = "未设置服务类目（嵌入 422）",
											value = "{\"data\":{\"message\":\"请在微信小程序中设置服务类目\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-template-bound",
											summary = "已绑定其他模版（嵌入 400）",
											value =
"{\"data\":{\"message\":\"授权小程序已绑定其他模版，请换一个重试\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-wx-audit",
											summary = "微信 submit_audit 失败（嵌入 400；weapp 预写不回滚）",
											value = "{\"data\":{\"message\":\"微信审核提交失败\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "绑定校验未绑定（code=400001 + status_code=400）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-unbound-auth",
											summary = "token 服务未绑定/已解绑（code=400001 + status_code=400）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.submitreview】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "或微信 WxErrorException errcode 40001/40014/41001/42001 → UnauthorizedException（文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/运行时异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.submitreview")
	@PostMapping(
			value = "/wxa/submitreview",
			name = "提交审核",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> submitReview(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Object operatorIdObj = map.get("operator_id");
		if (operatorIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long operatorId;
		try {
			operatorId = Long.parseLong(String.valueOf(operatorIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAuth = map.get("authorizer_appid");
		String jwtAuthorizer = rawAuth == null ? null : String.valueOf(rawAuth).trim();
		String authorizerAppid;
		if (!WechatOpenUserPlatformService.hasEffectiveAuthorizerAppid(jwtAuthorizer)) {
			authorizerAppid =
					Objects.requireNonNullElse(wechatAuthQueryService.findBoundMiniProgramAuthorizerAppid(companyId), "");
		} else {
			authorizerAppid = jwtAuthorizer;
		}
		MergedUploadWxaInput merged = mergeService.mergeForSubmitReview(request, body);
		wxaUploadWxaService.submitReview(companyId, authorizerAppid, operatorId, merged);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "获取域名",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO）。**@FlexibleBody(required=false) Ma"
					+ "p**：wxaAppId/templateName body 非 null 值优先，否则 query/表单参数（均 trim）；JSON body 非法 → 真实 400「请求"
					+ "体格式错误」。wxaAppId 空白/未绑定本公司 → **BadRequest「小程序未绑定，请重新绑定」嵌入 status_code=400001**（业务码作嵌入状态码，"
					+ "代码原样）。wxDomain=微信 modify_domain(action=get)+setwebviewdomain(action=get) 响应合并（**异常静默 → {"
					+ "}**）；localDomain=模板 domain JSON（key_name+未禁用 LIMIT 1；无行 → 环境 fallback ecshopx.wechat.wxa"
					+ "-template-fallback.{key}.*，配置不齐 → {}）+ Redis 五列（requestdomain/wsrequestdomain/uploaddoma"
					+ "in/downloaddomain/webviewdomain）token 合并去重。成功为标准 ApiResult {code:200,msg:success,data:{w"
					+ "xDomain,localDomain}}（恒 2 键）。POST 触发类级 @ShopLog；produces=application/json。@Activated(wec"
					+ "hat.wxa.getdomainlist) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42"
					+ "014）。",
			operationId = "wechat.wxa.getdomainlist",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "body 非 null 值优先，否则 query/表单参数",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaDomainListBodyDoc.class),
											examples =
													@ExampleObject(
															name = "domain-body",
															summary = "查询指定小程序与模板域名",
															value = "{\"wxaAppId\":\"wx1234567890abcdef\",\"templateName\":\"yykweishop\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={wxDomain,localDomain}（微信异常 wxDomain="
						+ "{}）。参数失败：data.status_code=422（登录上下文无效）/ **400001**（未绑定，代码原样）。@Activated 失败：data.status_c"
						+ "ode=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaDomainListSuccessEnvelopeDoc.class,
													WechatWxaDomainListBizFailEnvelopeDoc.class,
													WechatWxaDomainListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "域名结构（已证键样例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"wxDomain\":{\"requestdomain\":[\"https://a"
													+ "pi.example.com\"],\"webviewdomain\":[\"https://m.example.com\"]},\"localDomain\":{\"requ"
													+ "estdomain\":[\"https://api.example.com\"]}}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定（嵌入 400001，代码原样）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"status_code\":400001}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.getdomainlist】\",\"status_code\":500,\"code"
													+ "\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（微信域名查询异常已静默）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.getdomainlist")
	@PostMapping(value = "/wxa/getdomainlist", name = "获取域名", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getDomainList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		String wxaAppId = request.getParameter("wxaAppId");
		if (body != null && body.containsKey("wxaAppId") && body.get("wxaAppId") != null) {
			wxaAppId = String.valueOf(body.get("wxaAppId"));
		}
		String templateNameRaw = request.getParameter("templateName");
		if (body != null && body.containsKey("templateName") && body.get("templateName") != null) {
			templateNameRaw = String.valueOf(body.get("templateName"));
		}
		Map<String, Object> data = wxaGetDomainListService.getDomainList(
				companyId,
				wxaAppId == null ? "" : wxaAppId.trim(),
				templateNameRaw == null ? "" : templateNameRaw.trim());
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "保存域名",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO/DINGO_422）。**@FlexibleBody(required"
					+ "=false) Map**：wxaAppId/templateName query 优先、body 非 null 值 String 化覆盖；trim；JSON body 非法 "
					+ "→ 真实 400「请求体格式错误」。wxaAppId 空白或未绑定本公司 → **ResourceException(msg,400,400001)「小程序未绑定，请重新绑定」"
					+ "**。获取 authorizer token：wechat_auth 无行/bind_status≠bind/refresh_token 空白 → **「当前公众号或小程序未绑"
					+ "定或已解绑，请重新授权」（400001+400）**；组件配置不完整/verify_ticket 未配置/直连密钥未配置 → 422；token WxErrorExceptio"
					+ "n → 422 微信原文。域名结构：模板 key_name+未禁用行 domain JSON（无行 → wxa-template-fallback.<key> 5 属性齐备才用"
					+ "）+ **五列与 Redis 全局域名合并去重**（fallback 路径不并 Redis）；**空 Map → 静默成功不调微信**。副作用：微信 modifyDomain（"
					+ "action=set，六列含 udp/tcp）+ webviewdomain 非空列表再 setwebviewdomain；**均 failOnWechatErrcode=fa"
					+ "lse 不校验响应 errcode**（WxErrorException token 类 40001/40014/41001/42001 → 真实 401）；无本地写库。成功为"
					+ "标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。POST 触发类级 @ShopLog；produce"
					+ "s=application/json。@Activated(wechat.wxa.saveDomain) 失败 → HTTP 200 + data.status_code=50"
					+ "0 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.saveDomain",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "wxaAppId/templateName query 优先、body 非 null 值覆盖",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaSaveDomainBodyDoc.class),
											examples =
													@ExampleObject(
															name = "savedomain-body",
															summary = "按模板保存服务器域名",
															value = "{\"wxaAppId\":\"wx1234567890abcdef\",\"templateName\":\"yykweishop\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（domain 空 Map 静默跳过也 true"
						+ "）。参数/微信失败：data.status_code=422（登录上下文无效 / 组件・ticket・直连密钥配置 / 微信 errorMsg 原文 / 微信接口请求失败）。未"
						+ "绑定：data.code=400001 + status_code=400（两种文案：绑定校验「小程序未绑定，请重新绑定」/ token 服务「当前公众号或小程序未绑定或已解绑"
						+ "，请重新授权」）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaSaveDomainSuccessEnvelopeDoc.class,
													WechatWxaSaveDomainBizFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaSaveDomainUnboundAuthFailEnvelopeDoc.class,
													WechatWxaSaveDomainActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true；空域名静默跳过也 true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-component",
											summary = "开放平台组件配置不完整（嵌入 422）",
											value = "{\"data\":{\"message\":\"微信开放平台组件配置不完整\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "绑定校验未绑定（code=400001 + status_code=400）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-unbound-auth",
											summary = "token 服务未绑定/已解绑（code=400001 + status_code=400）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.saveDomain】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "或域名调用 WxErrorException errcode 40001/40014/41001/42001 → UnauthorizedException（unauthorized=true，文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.saveDomain")
	@PostMapping(value = "/wxa/savedomain", name = "保存域名", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> saveDomain(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		String wxaAppId = request.getParameter("wxaAppId");
		if (body != null && body.containsKey("wxaAppId") && body.get("wxaAppId") != null) {
			wxaAppId = String.valueOf(body.get("wxaAppId"));
		}
		String templateNameRaw = request.getParameter("templateName");
		if (body != null && body.containsKey("templateName") && body.get("templateName") != null) {
			templateNameRaw = String.valueOf(body.get("templateName"));
		}
		String mergedWxaAppId = wxaAppId == null ? "" : wxaAppId.trim();
		String templateNameTrimmed = templateNameRaw == null ? "" : templateNameRaw.trim();
		wxaSaveDomainService.saveDomain(companyId, mergedWxaAppId, templateNameTrimmed);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "购物车提醒保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO）。**@FlexibleBody(required=false) Ma"
					+ "p**：body 非 null 值优先，否则 query/表单参数；JSON body 非法 → 真实 400「请求体格式错误」。is_open：String.valueOf "
					+ "后**仅「true」→ 开启**（1/yes 等均 false）。remind_content **键必须存在**（均无/body null → 422「提醒内容必填」）。开启"
					+ "时内容校验（**UTF-8 字节数，文案称字符**，代码原样）：≤0 → 嵌入 400「提醒内容必填」；>100 字节：纯 ASCII → 422「提醒内容必填」，含非 ASC"
					+ "II → 嵌入 400「提醒内容长度最大100字符」。副作用：Redis HSET wxaCartremind:{companyId} 字段 {companyId}（{is_o"
					+ "pen,remind_content} JSON；无 DB 写入）。成功为标准 ApiResult {code:200,msg:success,data:{status:tru"
					+ "e}}（恒 1 键）。POST 触发类级 @ShopLog；produces=application/json。@Activated(wechat.wxa.cartremind"
					+ ".setting.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.cartremind.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "body 非 null 值优先，否则 query/表单参数；remind_content 键必须存在",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaCartremindSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "开启并设置提醒内容",
															value =
"{\"is_open\":true,\"remind_content\":\"您的购物车还有商品未结算哦\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数失败：data.status_code=4"
						+ "22（内容缺失/ASCII 超长）或 400（开启空内容/非 ASCII 超长）。@Activated 失败：data.status_code=500 + code（40050"
						+ "0/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaCartremindSetSuccessEnvelopeDoc.class,
													WechatWxaCartremindSetBizFailEnvelopeDoc.class,
													WechatWxaCartremindSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-content",
											summary = "内容缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"提醒内容必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-length",
											summary = "非 ASCII 超 100 字节（嵌入 400）",
											value = "{\"data\":{\"message\":\"提醒内容长度最大100字符\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.cartremind.setting.set】\",\"status_code\":50"
													+ "0,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/序列化异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.cartremind.setting.set")
	@PostMapping(
			value = "/wxa/cartremind/setting",
			name = "购物车提醒保存",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> setCartremindSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		String isOpenRaw = request.getParameter("is_open");
		if (body != null && body.containsKey("is_open") && body.get("is_open") != null) {
			isOpenRaw = String.valueOf(body.get("is_open"));
		}
		boolean isOpen = isOpenRaw != null && "true".equals(isOpenRaw);
		boolean remindContentKeyPresent = request.getParameterMap().containsKey("remind_content")
				|| (body != null && body.containsKey("remind_content"));
		if (!remindContentKeyPresent) {
			throw new ResourceException("提醒内容必填");
		}
		if (body != null && body.containsKey("remind_content") && body.get("remind_content") == null) {
			throw new ResourceException("提醒内容必填");
		}
		String mergedRemindContent = request.getParameter("remind_content");
		if (body != null && body.containsKey("remind_content") && body.get("remind_content") != null) {
			mergedRemindContent = String.valueOf(body.get("remind_content"));
		}
		wxaCartremindSettingService.setCartremindSetting(companyId, isOpen, mergedRemindContent);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", true);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "购物车提醒获取",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO）。无 query/path/body 入参。只读 Redis HGET"
					+ " wxaCartremind:{companyId} 字段 {companyId}：缺失/空白/非法 JSON → {is_open:false,remind_content:"
					+ "空串}。is_open 归一化 Boolean（非0数字/「true」「1」「yes」忽略大小写 → true）；remind_content String.valueOf（n"
					+ "ull → 空串）；存储未知键透传。成功为标准 ApiResult {code:200,msg:success,data}（2 恒有键）。只读，无写副作用。类级 @ShopLo"
					+ "g；produces=application/json。@Activated(wechat.wxa.cartremind.setting.get) 失败 → HTTP 200 "
					+ "+ data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.cartremind.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={is_open,remind_content}（未配置 false+空串"
						+ "）。参数失败：data.status_code=422（登录上下文无效）。@Activated 失败：data.status_code=500 + code（400500/40"
						+ "0002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaCartremindGetSuccessEnvelopeDoc.class,
													WechatWxaCartremindGetBizFailEnvelopeDoc.class,
													WechatWxaCartremindGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":true,\"remind_content\":\"您的购物车还"
													+ "有商品未结算哦\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（false+空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":false,\"remind_content\":\"\"}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.cartremind.setting.get】\",\"status_code\":50"
													+ "0,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.cartremind.setting.get")
	@GetMapping(
			value = "/wxa/cartremind/setting",
			name = "购物车提醒获取",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getCartremindSetting(@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		Map<String, Object> data = wxaCartremindSettingService.getCartremindSetting(companyId);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "隐私指引查询",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO/DINGO_422）。query wxaAppId：Spring 声明"
					+ "可缺省但业务必填（null/空白 → 422「缺少小程序 appid」）；trim 后校验本公司绑定（未绑定 → **ResourceException(msg,400,400"
					+ "001) → 嵌入 code=400001+status_code=400**）。调用微信 OPEN_GET_PRIVACY_SETTING（POST 空对象）：WxError"
					+ "Exception 或响应非法 JSON → 422「微信接口请求失败」。成功 data=微信响应 JSON 整体透传（键由微信定义）：固定可证键 owner_setting（"
					+ "**store_expire_timestamp 秒级时间戳>0 → yyyy-MM-dd 系统时区**；Number→long、true→1、字符串→前导数字；≤0 原样）、"
					+ "setting_list（同族 SET 端点提交键）、errcode/errmsg（微信接口族信封键）；**本 GET 不校验 errcode 非 0**。只读，无写副作用。成"
					+ "功为标准 ApiResult {code:200,msg:success,data}。produces=application/json。@Activated(wechat.w"
					+ "xa.privacy.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/4"
					+ "2014）。",
			operationId = "wechat.wxa.privacy.setting.get",
			parameters = {
				@Parameter(name = "wxaAppId", in = ParameterIn.QUERY, required = true,
						description = "小程序 appid（Spring 可缺省但业务必填：null/空白 → 422「缺少小程序 appid」；trim 后校验本公司绑定）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=微信隐私设置透传（owner_setting.store_expire_t"
						+ "imestamp 有转换；errcode 非 0 也原样返回）。参数/微信调用失败：data.status_code=422（登录上下文无效 / 缺少小程序 appid / 微"
						+ "信接口请求失败）。未绑定：data.code=400001 + status_code=400。@Activated 失败：data.status_code=500 + cod"
						+ "e（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaPrivacyGetSuccessEnvelopeDoc.class,
													WechatWxaPrivacyGetBizFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaPrivacyGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（store_expire_timestamp 已转 yyyy-MM-dd）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"errcode\":0,\"errmsg\":\"ok\",\"owner_sett"
													+ "ing\":{\"store_expire_timestamp\":\"2026-12-31\"},\"setting_list\":[]}}"),
									@ExampleObject(
											name = "fail-appid",
											summary = "缺少小程序 appid（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少小程序 appid\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "小程序未绑定（code=400001 + status_code=400）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.privacy.setting.get】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；微信运行时未捕获异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.privacy.setting.get")
	@GetMapping(
			value = "/wxa/privacy/setting",
			name = "隐私指引查询",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getPrivacySetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "wxaAppId", required = false) String wxaAppId) {
		long companyId = requireCompanyIdFromOperatorJwt(request);
		if (wxaAppId == null || !StringUtils.hasText(wxaAppId.trim())) {
			throw new BadRequestException("缺少小程序 appid");
		}
		Map<String, Object> data = wxaGetPrivacySettingService.getPrivacySetting(companyId, wxaAppId.trim());
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "隐私指引设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO/DINGO_422）。**@FlexibleBody(required"
					+ "=false) Map**：wxaAppId/owner_setting/setting_list 均 query 优先、body 非 null 值覆盖（Map/List → "
					+ "JSON 串，其他 String 化）；JSON body 非法 → 真实 400「请求体格式错误」。wxaAppId 业务必填（null/空白 → 422「缺少小程序 app"
					+ "id」）；trim 后校验本公司绑定（未绑定 → **code=400001+status_code=400**）。owner_setting/setting_list：空白 "
					+ "→ 空对象；非法 JSON → 422「owner_setting/setting_list 不是合法 JSON」。owner_setting.store_expire_tim"
					+ "estamp：falsy（缺席/null/false/0/空串）原样；整数>0 秒级原样；字符串 yyyy-MM-dd（系统时区零点）/ISO Instant/正整数串归一化为"
					+ "秒；整数≤0 → 422「store_expire_timestamp 无效」；小数/true/数组/对象/无法解析 → 422「store_expire_timestamp "
					+ "格式无效」。副作用：POST 微信 OPEN_SET_PRIVACY_SETTING（owner_setting+setting_list 原样透传）；WxErrorExcep"
					+ "tion/响应非法 JSON → 422「微信接口请求失败」；**errcode 非 0 → ResourceException(errmsg，缺省「微信接口错误」) → 嵌入"
					+ " 422**。无本地写库。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。POST 触发类级 "
					+ "@ShopLog；produces=application/json。@Activated(wechat.wxa.privacy.setting.set) 失败 → HTTP "
					+ "200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.privacy.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "三键均 query 优先、body 非 null 值覆盖；owner_setting/setting_list 可为对象/数组或等价 JSON 字符串",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaPrivacySetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "privacy-set-body",
															summary = "设置存储期限（yyyy-MM-dd 归一化为秒）",
															value =
													"{\"wxaAppId\":\"wx1234567890abcdef\",\"owner_setting\":{\"store_expire_timestamp\":\"202"
													+ "6-12-31\"},\"setting_list\":[]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/微信失败：data.status_cod"
						+ "e=422（登录上下文无效 / 缺少小程序 appid / owner_setting・setting_list 非法 JSON / store_expire_timestam"
						+ "p 无效・格式无效 / 微信接口请求失败 / 微信 errmsg 原文）。未绑定：data.code=400001 + status_code=400。@Activated 失"
						+ "败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaPrivacySetSuccessEnvelopeDoc.class,
													WechatWxaPrivacySetBizFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaPrivacySetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-owner-json",
											summary = "owner_setting 非法 JSON（嵌入 422）",
											value = "{\"data\":{\"message\":\"owner_setting 不是合法 JSON\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "小程序未绑定（code=400001 + status_code=400）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.privacy.setting.set】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；微信运行时未捕获异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.privacy.setting.set")
	@PostMapping(value = "/wxa/privacy/setting", name = "隐私指引设置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> setPrivacySetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		String wxaAppId = request.getParameter("wxaAppId");
		if (body != null && body.containsKey("wxaAppId") && body.get("wxaAppId") != null) {
			wxaAppId = String.valueOf(body.get("wxaAppId"));
		}
		if (wxaAppId == null || !StringUtils.hasText(wxaAppId.trim())) {
			throw new BadRequestException("缺少小程序 appid");
		}
		String ownerSettingRaw = mergeJsonRawFromRequest(request, body, "owner_setting", "owner_setting 不是合法 JSON");
		String settingListRaw =
				mergeJsonRawFromRequest(request, body, "setting_list", "setting_list 不是合法 JSON");
		wxaSetPrivacySettingService.setPrivacySetting(companyId, wxaAppId.trim(), ownerSettingRaw, settingListRaw);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", true);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private String mergeJsonRawFromRequest(
			HttpServletRequest request, Map<String, Object> body, String key, String illegalJsonMessage) {
		String raw = request.getParameter(key);
		if (body != null && body.containsKey(key) && body.get(key) != null) {
			Object v = body.get(key);
			if (v instanceof Map<?, ?> || v instanceof List<?>) {
				try {
					raw = objectMapper.writeValueAsString(v);
				} catch (JsonProcessingException e) {
					throw new BadRequestException(illegalJsonMessage);
				}
			} else {
				raw = String.valueOf(v);
			}
		}
		return raw;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "上传隐私指引文件",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO/DINGO_422）。**multipart/form-data**（"
					+ "consumes 限定）：wxaAppId part 业务必填（null/空白 → 422「缺少小程序 appid」）；companyId>0 校验本公司绑定（未绑定 → **"
					+ "code=400001+status_code=400**）。file part：缺失/空/size≤0 → 422「上传文件失败」；**扩展名须 txt（大小写不敏感）**否"
					+ "则 422「仅支持txt」；**>100KB → 422「大小不超过100kb」**。副作用：写临时目录 → 微信 OPEN_UPLOAD_PRIVACY_FILE 上传 → "
					+ "finally 递归删除；无本地持久写库。成功 data=微信响应 JSON 对象整体透传（固定可证键 errcode/errmsg；**不校验 errcode 非 0**；非"
					+ "对象 → 422）。微信 WxErrorException/响应非法 JSON/其他异常 → 统一 422「微信接口请求失败」（不映射真实 401）；IO 异常 → 422「上"
					+ "传文件失败」。POST 触发类级 @ShopLog；produces=application/json。@Activated(wechat.wxa.privacy.extfil"
					+ "e.upload) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.privacy.extfile.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "multipart 双 part：wxaAppId + file（txt ≤100KB）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = WechatWxaPrivacyExtFileBodyDoc.class),
											examples =
													@ExampleObject(
															name = "extfile-body",
															summary = "上传隐私指引 txt（file 为二进制 part）",
															value = "{\"wxaAppId\":\"wx1234567890abcdef\",\"file\":\"(binary)\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=微信上传响应透传（errcode/errmsg；不校验非 0）。参数/微信"
						+ "失败：data.status_code=422（登录上下文无效 / 缺少小程序 appid / 上传文件失败 / 仅支持txt / 大小不超过100kb / 微信接口请求失败）"
						+ "。未绑定：data.code=400001 + status_code=400。@Activated 失败：data.status_code=500 + code（400500"
						+ "/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaPrivacyExtFileSuccessEnvelopeDoc.class,
													WechatWxaPrivacyExtFileBizFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaPrivacyExtFileActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "上传成功（微信响应透传）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"errcode\":0,\"errmsg\":\"ok\"}}"),
									@ExampleObject(
											name = "fail-ext",
											summary = "扩展名非 txt（嵌入 422）",
											value = "{\"data\":{\"message\":\"仅支持txt\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "小程序未绑定（code=400001 + status_code=400）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.privacy.extfile.upload】\",\"status_code\":50"
													+ "0,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422；微信 WxError 统一 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；service 已捕获 IO/微信异常，通常仅框架级异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.privacy.extfile.upload")
	@PostMapping(
			value = "/wxa/uploadprivacy/extfile",
			name = "上传隐私指引文件",
			consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadPrivacyExtFile(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "wxaAppId", required = false) String wxaAppId,
			@Parameter(hidden = true) @RequestParam(value = "file", required = false) MultipartFile file) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		if (wxaAppId == null || !StringUtils.hasText(wxaAppId.trim())) {
			throw new BadRequestException("缺少小程序 appid");
		}
		Map<String, Object> result =
				wxaUploadPrivacyExtFileService.uploadPrivacyExtFile(companyId, wxaAppId.trim(), file);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "授权小程序详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **BadRequest「登录上下文无效」→ 嵌入 422**；方法级 DINGO）。路径 wxaAppId：trim 后须本公司 bind+未删除行（否"
					+ "则 **嵌入 400+code 400001**「小程序未绑定，请重新绑定」）。data 恒 16 键：wechat_auth 行字段（business_info JSON 解"
					+ "码，空白/非法 → null）+ weapp（weapp 行 12 键子对象或 \"\" 无行）+ weappTemplate（模板元数据对象含 domain，或 \"\" 无"
					+ "模板；template_name 回退解析）。副作用：token 获取（微信第三方）。成功为标准 ApiResult {code:200,msg:success,data}。类"
					+ "级 @ShopLog；produces=application/json。@Activated(wechat.wxa.detail) 失败 → HTTP 200 + data."
					+ "status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.detail",
			parameters = {
				@Parameter(name = "wxaAppId", in = ParameterIn.PATH, required = true,
						description = "小程序 appid（trim；须本公司已绑定，否则嵌入 400+400001）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 16 键（weapp 12 键子对象或空串；weappTemplate"
						+ " 对象或空串）。参数失败：data.status_code=422（登录上下文无效）；未绑定：400 + code=400001。@Activated 失败：data.stat"
						+ "us_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaDetailSuccessEnvelopeDoc.class,
													WechatWxaDetailBizFailEnvelopeDoc.class,
													WechatWxaUploadUnboundFailEnvelopeDoc.class,
													WechatWxaDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（16 键，weapp 12 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"authorizer_appid\":\"wx1234567890abcdef\","
													+ "\"authorizer_appsecret\":null,\"auto_publish\":0,\"nick_name\":\"示例小程序\",\"head_img\":\""
													+ "https://wx.qlogo.cn/mmopen/demo/0\",\"service_type_info\":3,\"verify_type_info\":0,\"sig"
													+ "nature\":null,\"principal_name\":\"示例科技有限公司\",\"business_info\":{},\"qrcode_url\":null,"
													+ "\"operator_id\":10,\"bind_status\":\"bind\",\"company_id\":1,\"weapp\":{\"authorizer_app"
													+ "id\":\"wx1234567890abcdef\",\"operator_id\":10,\"company_id\":1,\"reason\":\"\",\"audit_"
													+ "status\":0,\"release_status\":0,\"audit_time\":\"1764892800\",\"template_id\":0,\"templa"
													+ "te_name\":\"yykweishop\",\"template_ver\":\"1\",\"release_ver\":\"1.0.0\",\"visitstatus"
													+ "\":1},\"weappTemplate\":{\"domain\":{\"requestdomain\":[\"https://api.example.com\"]}}}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定（嵌入 400 + code 400001）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.detail】\",\"status_code\":500,\"code\":40050"
													+ "0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；token 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.detail")
	@GetMapping(
			value = "/wxa/{wxaAppId}",
			name = "授权小程序详情",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getWxaDetail(@Parameter(hidden = true) @PathVariable("wxaAppId") String wxaAppId) {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("登录上下文无效");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("登录上下文无效");
		}
		return ApiResult.ok(wxaGetWxaDetailService.getWxaDetail(companyId, wxaAppId));
	}
}
