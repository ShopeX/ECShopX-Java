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

package cn.shopex.ecshopx.popularize.api.front.v1;

import cn.shopex.ecshopx.common.util.DataMasking;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsBaseInfoService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.members.domain.Members;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontChildrenPromoterListParam400EnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontChildrenPromoterListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontChildrenPromoterNullEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontNewQrcodePngBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontNewQrcodePngParamFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontPromoterBannerSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontPromoterChildrenListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontPromoterCustompageSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontPromoterIndexBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontPromoterIndexSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontPromoterInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontPromoterQrcodeFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontPromoterQrcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontQrcodePngBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontQrcodePngParamFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontQrcodeLogBodyDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontQrcodeLogSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontRelGoodsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontRelGoodsBodyDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontRelGoodsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontChangePromoterBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontChangePromoterSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontDeleteRelGoodsBodyDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontDeleteRelGoodsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontUpdatePromoterBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontUpdatePromoterBodyDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontUpdatePromoterSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.service.PopularizeSettingSaveService;
import cn.shopex.ecshopx.popularize.service.PromoterChangePromoterService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontChildrenPromoterListService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontGetPromoterGoodsService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontGetPromoterInfoService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontGetPromoterQrcodeService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontNewQrcodePngService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontQrcodePngService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontIndexCountService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontPromoterChildrenListService;
import cn.shopex.ecshopx.popularize.service.PromoterRelGoodsService;
import cn.shopex.ecshopx.popularize.service.PromoterUpdateInfoService;
import cn.shopex.ecshopx.popularize.support.PopularizeQueryFlagTruthy;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-推广员", description = "H5/wxapp 推广员信息、下级列表、商品与二维码")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("popularizeFrontV1Promoter")
@RequestMapping("/api/v1/h5app/wxapp")
public class PromoterController {

	private static final Logger log = LoggerFactory.getLogger(PromoterController.class);

	/**
	 * Tenant id for the second baseline read when the first read’s {@code banner_img} is empty or
	 * whitespace-only and the resolved {@code company_id} is not this id.
	 */
	private static final long DEFAULT_FALLBACK_PROMOTER_BANNER_COMPANY_ID = 1L;

	/**
	 * Records how {@code company_id} was resolved for a single request (request-scoped attribute).
	 */
	private static final class FrontNoAuthCompanyContext {

		private static final String REQUEST_ATTR_SOURCE =
				FrontNoAuthCompanyContext.class.getName() + ".SOURCE";

		enum Source {
			NONE,
			ATTRIBUTE,
			JWT_CLAIMS,
			QUERY_ONLY
		}

		static void setSource(HttpServletRequest request, Source source) {
			request.setAttribute(REQUEST_ATTR_SOURCE, source);
		}

		static Source getSource(HttpServletRequest request) {
			Object raw = request.getAttribute(REQUEST_ATTR_SOURCE);
			return raw instanceof Source s ? s : Source.NONE;
		}

		private FrontNoAuthCompanyContext() {}
	}

	private final PromoterChangePromoterService promoterChangePromoterService;
	private final PromoterRelGoodsService promoterRelGoodsService;
	private final PromoterUpdateInfoService promoterUpdateInfoService;
	private final PromoterFrontChildrenPromoterListService promoterFrontChildrenPromoterListService;
	private final PromoterFrontPromoterChildrenListService promoterFrontPromoterChildrenListService;
	private final PopularizeSettingSaveService popularizeSettingSaveService;
	private final MemberAccountService memberAccountService;
	private final PromoterFrontIndexCountService promoterFrontIndexCountService;
	private final PromoterFrontGetPromoterInfoService promoterFrontGetPromoterInfoService;
	private final PromoterFrontGetPromoterGoodsService promoterFrontGetPromoterGoodsService;
	private final PromoterFrontNewQrcodePngService promoterFrontNewQrcodePngService;
	private final PromoterFrontGetPromoterQrcodeService promoterFrontGetPromoterQrcodeService;
	private final PromoterFrontQrcodePngService promoterFrontQrcodePngService;
	private final LangueProperties langueProperties;
	private final boolean oemShuyun;

	public PromoterController(
			PromoterChangePromoterService promoterChangePromoterService,
			PromoterRelGoodsService promoterRelGoodsService,
			PromoterUpdateInfoService promoterUpdateInfoService,
			PromoterFrontChildrenPromoterListService promoterFrontChildrenPromoterListService,
			PromoterFrontPromoterChildrenListService promoterFrontPromoterChildrenListService,
			PopularizeSettingSaveService popularizeSettingSaveService,
			MemberAccountService memberAccountService,
			PromoterFrontIndexCountService promoterFrontIndexCountService,
			PromoterFrontGetPromoterInfoService promoterFrontGetPromoterInfoService,
			PromoterFrontGetPromoterGoodsService promoterFrontGetPromoterGoodsService,
			PromoterFrontNewQrcodePngService promoterFrontNewQrcodePngService,
			PromoterFrontGetPromoterQrcodeService promoterFrontGetPromoterQrcodeService,
			PromoterFrontQrcodePngService promoterFrontQrcodePngService,
			LangueProperties langueProperties,
			@Value("${ecshopx.request-field.oem-shuyun:false}") boolean oemShuyun) {
		this.promoterChangePromoterService = promoterChangePromoterService;
		this.promoterRelGoodsService = promoterRelGoodsService;
		this.promoterUpdateInfoService = promoterUpdateInfoService;
		this.promoterFrontChildrenPromoterListService = promoterFrontChildrenPromoterListService;
		this.promoterFrontPromoterChildrenListService = promoterFrontPromoterChildrenListService;
		this.popularizeSettingSaveService = popularizeSettingSaveService;
		this.memberAccountService = memberAccountService;
		this.promoterFrontIndexCountService = promoterFrontIndexCountService;
		this.promoterFrontGetPromoterInfoService = promoterFrontGetPromoterInfoService;
		this.promoterFrontGetPromoterGoodsService = promoterFrontGetPromoterGoodsService;
		this.promoterFrontNewQrcodePngService = promoterFrontNewQrcodePngService;
		this.promoterFrontGetPromoterQrcodeService = promoterFrontGetPromoterQrcodeService;
		this.promoterFrontQrcodePngService = promoterFrontQrcodePngService;
		this.langueProperties = langueProperties;
		this.oemShuyun = oemShuyun;
	}

	@Operation(
			summary = "成为推广员",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 属性/claims 全缺或 claims.user_id 缺失/非 Long/≤0 → 真实 401 固定文案。**无入参读取**（无 query/body 业务键）。"
							+ "**副作用（@Transactional）**：资格校验（失败 → 嵌入 422 不满足条件）→ promoter 无行 INSERT"
							+ "（inviter 挂 pid + 邀请人等级升级）→ UPDATE is_promoter=1/disabled=0（0 行 → 422 更新失败）→ 本人等级升级触发；"
							+ "既有行 company 不符 → 422 数据异常；已是推广员 → 422 该用户已经是推广员。"
							+ "data 恒 {status:\"true\"}（**字符串**；服务 {list:[{pid}]} 返回被控制器丢弃）。",
			operationId = "h5app.wxapp.promoter")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功 data 恒 {status:\"true\"}。失败同 200：嵌入 422（不满足条件/更新失败/数据异常/已是推广员）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontChangePromoterSuccessEnvelopeDoc.class,
									PopularizeFrontChangePromoterBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":\"true\"}}"),
									@ExampleObject(
											name = "fail-already",
											summary = "已是推广员（嵌入 422）",
											value = "{\"data\":{\"message\":\"该用户已经是推广员\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company/claims.user_id 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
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
	@PostMapping(value = "/promoter", name = "成为推广员", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, String>>> changePromoter(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String userIdStr = Objects.toString(claims.get("user_id"), "").trim();
		if (!StringUtils.hasText(userIdStr)) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		long userId;
		try {
			userId = Long.parseLong(userIdStr);
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		promoterChangePromoterService.changePromoter(companyId, userId, false, null);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", "true")));
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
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

	private static long resolveCompanyIdForFrontNoAuth(HttpServletRequest request, Map<String, Object> claims) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long fromAttr = parsePositiveLongOrZero(companyAttr);
		if (fromAttr > 0L) {
			FrontNoAuthCompanyContext.setSource(request, FrontNoAuthCompanyContext.Source.ATTRIBUTE);
			return fromAttr;
		}
		long fromClaims = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (fromClaims > 0L) {
			FrontNoAuthCompanyContext.setSource(request, FrontNoAuthCompanyContext.Source.JWT_CLAIMS);
			return fromClaims;
		}
		long fromQuery = parsePositiveLongOrZero(
				FlexibleHttpServletParameterMap.toObjectMap(request).get("company_id"));
		if (fromQuery > 0L) {
			FrontNoAuthCompanyContext.setSource(request, FrontNoAuthCompanyContext.Source.QUERY_ONLY);
			return fromQuery;
		}
		throw new UnauthorizedException("无权访问该API,非法访问！");
	}

	private static boolean hasNonEmptyBannerImg(Map<String, Object> data) {
		if (data == null) {
			return false;
		}
		Object raw = data.get("banner_img");
		if (raw == null) {
			return false;
		}
		return StringUtils.hasText(String.valueOf(raw));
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

	@Operation(
			summary = "更新推广员",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 属性/claims.company_id 全缺或 ≤0 → 真实 401「Unable to authenticate user.」；"
							+ "claims.user_id 缺失/非 Long/≤0 → 真实 401（类级 unauthorized=true 且 unauthorizedPassMessage=false → **固定英文文案**，「还未授权，请授权手机号」不透出）。"
							+ "**双通道**：input = FlexibleHttpServletParameterMap.toObjectMap(request) 后 putAll(body) —— **同名 body 键覆盖 query**；"
							+ "非 JSON Content-Type 时 @FlexibleBody(required=false) 走 form-urlencoded/multipart 字段并入 query（空体/非法 JSON 回落 null，不报错）。"
							+ "**服务只读 6 键**（alipay_name/brief/shop_pic/alipay_account/shop_name/shop_status），其余键忽略；"
							+ "前 5 键经 nonEmptyFilterObject 判真（null/false/数字 0/空白串/\"0\"/\"0.0\" 视为未提供）后 String.valueOf().trim() 落库；"
							+ "**shop_status 仅作判真开关，取值不参与写入**（目标状态服务内硬编码 \"2\" 申请中）。"
							+ "**副作用**：shop_status 判真 → PromoterShopStatusUpdateService.updatePromoterShop（@Transactional）"
							+ "按 company_id+user_id+is_promoter=1+disabled=0 LIMIT 1 定位（查无 → 嵌入 422「当前推广员无权限」），"
							+ "目标 2 且当前 shop_status==1 → **直接成功不写库**，否则 UPDATE shop_status=2 WHERE id（reason 传 null 不改）；"
							+ "有字段补丁 → UPDATE popularize_promoter SET <命中列> WHERE user_id（**不带 company_id 条件**，影响行数不校验）"
							+ "+ 回读 WHERE user_id LIMIT 1。无异步、无第三方调用、无操作员日志。"
							+ "**成功 data 三形态**：无补丁且 shop_status 未判真 → **空数组 []**；无补丁但 shop_status 判真 → {status:true}（布尔）；"
							+ "有补丁 → {total_count:1,list:[25 键数据库行]}（**未脱敏**；回读无行时元素退化为布尔 true）。",
			operationId = "h5app.wxapp.promoter.put",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description =
									"更新入参（6 键，全部可选；同名 body 覆盖 query；非 JSON CT 时等价 form/multipart 字段）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizeFrontUpdatePromoterBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-shop-info",
														summary = "更新店铺资料",
														value =
																"{\"shop_name\":\"张三的小店\",\"brief\":\"好物精选，欢迎选购\","
																		+ "\"shop_pic\":\"https://cdn.example.com/shop-cover.jpg\"}"),
												@ExampleObject(
														name = "body-alipay",
														summary = "更新提现支付宝信息",
														value = "{\"alipay_name\":\"张三\",\"alipay_account\":\"zhangsan@example.com\"}"),
												@ExampleObject(
														name = "body-shop-apply",
														summary = "仅提交开店申请（shop_status 判真即置 2）",
														value = "{\"shop_status\":\"1\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功三形态：data=[]（无补丁且 shop_status 未判真）/ data={status:true}（仅开店申请）/ "
								+ "data={total_count:1,list:[25 键行]}（有补丁；回读无行时 list=[true]）。"
								+ "业务失败同 200：{data:{message:当前推广员无权限,status_code:422}}（仅 shop_status 判真分支可达）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontUpdatePromoterSuccessEnvelopeDoc.class,
									PopularizeFrontUpdatePromoterBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-patch",
											summary = "有字段补丁（25 键行，未脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":2,\"promoter_id\":\"2\",\"company_id\":38,\"user_id\":102,"
															+ "\"identity_id\":0,\"is_subordinates\":0,\"pid\":0,\"pmobile\":\"13800000000\","
															+ "\"pname\":\"\",\"shop_name\":\"张三的小店\",\"alipay_name\":\"张三\","
															+ "\"brief\":\"好物精选，欢迎选购\",\"shop_pic\":\"https://cdn.example.com/shop-cover.jpg\","
															+ "\"alipay_account\":\"zhangsan@example.com\",\"grade_level\":1,\"is_promoter\":1,"
															+ "\"shop_status\":0,\"reason\":\"\",\"disabled\":0,\"is_buy\":0,\"promoter_name\":\"\","
															+ "\"regions_id\":\"\",\"address\":\"\",\"created\":1765123200,\"updated\":1765123200}]}}"),
									@ExampleObject(
											name = "success-patch-no-row",
											summary = "有补丁但回读无行（UPDATE 影响 0 行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[true]}}"),
									@ExampleObject(
											name = "success-shop-only",
											summary = "仅开店申请（无字段补丁）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "6 键全假值（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-no-permission",
											summary = "非有效推广员却提交开店申请（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前推广员无权限\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 全缺 / claims.user_id 缺失/非法 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(value = "/promoter", name = "更新推广员", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> updatePromoterInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String userIdStr = Objects.toString(claims.get("user_id"), "").trim();
		if (!StringUtils.hasText(userIdStr)) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		long userId;
		try {
			userId = Long.parseLong(userIdStr);
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		Map<String, Object> input = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			input.putAll(body);
		}
		Map<String, Object> payload = promoterUpdateInfoService.updatePromoterInfo(companyId, userId, input);
		if (payload.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "推广员首页",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 均非正或 claims.user_id 缺失/非 Long/≤0 → 真实 401（固定英文文案，「还未授权，请授权手机号」不透出）。**无入参**（无 query/body 业务键）。"
							+ "前置：company_id+user_id LIMIT 1 查无推广员行 → 嵌入 422「当前用户不是推广员」。"
							+ "查询（只读）：popularize_brokerage 计数两次（source=order|order_team 且 **price>0**）"
							+ "+ popularize_brokerage_statistics 单行（无行/null → 0）+ task_brokerage_count SUM(rebate_money)"
							+ "+ 关系树 **2 层 BFS** 下级计数两次（is_buy=1|0，含 disabled=0 与非活跃会员剔除）。"
							+ "data 恒 12 键（**snake_case 与 camelCase 混用**），**全部整数**（long 截断到 [0, Integer.MAX_VALUE]）；"
							+ "金额单位**分**；**taskBrokerageItemTotalPoint 服务写死 0**。副作用：无。",
			operationId = "h5app.wxapp.promoter.index")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 12 键（全部整数；无统计行时金额为 0）。"
								+ "业务失败同 200：{data:{message:当前用户不是推广员,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontPromoterIndexSuccessEnvelopeDoc.class,
									PopularizeFrontPromoterIndexBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"promoter_order_count\":3,"
															+ "\"promoter_grade_order_count\":1,\"itemTotalPrice\":19900,"
															+ "\"cashWithdrawalRebate\":1500,\"noCloseRebate\":500,\"rebateTotal\":2000,"
															+ "\"freezeCashWithdrawalRebate\":0,\"taskBrokerageItemTotalFee\":0,"
															+ "\"taskBrokerageItemTotalPoint\":0,\"isbuy_promoter\":1,"
															+ "\"notbuy_promoter\":2,\"pointTotal\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "是推广员但无业绩（全 0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"promoter_order_count\":0,"
															+ "\"promoter_grade_order_count\":0,\"itemTotalPrice\":0,"
															+ "\"cashWithdrawalRebate\":0,\"noCloseRebate\":0,\"rebateTotal\":0,"
															+ "\"freezeCashWithdrawalRebate\":0,\"taskBrokerageItemTotalFee\":0,"
															+ "\"taskBrokerageItemTotalPoint\":0,\"isbuy_promoter\":0,"
															+ "\"notbuy_promoter\":0,\"pointTotal\":0}}"),
									@ExampleObject(
											name = "fail-not-promoter",
											summary = "非推广员（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前用户不是推广员\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 缺失或非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/promoter/index", name = "推广员首页", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<LinkedHashMap<String, Object>>> indexCount(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String userIdStr = Objects.toString(claims.get("user_id"), "").trim();
		if (!StringUtils.hasText(userIdStr)) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		long userId;
		try {
			userId = Long.parseLong(userIdStr);
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		LinkedHashMap<String, Object> data = promoterFrontIndexCountService.indexCount(companyId, userId);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(data));
	}

	@Operation(
			summary = "下级列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 均非正或 claims.user_id 缺失/非 Long/≤0 → 真实 401（固定英文文案，「还未授权，请授权手机号」不透出）。无 body。"
							+ "**userName / mobile / shopName 三个筛选键被忽略**（控制器注释明示：接受但不作为列表过滤条件）。"
							+ "pageSize 缺省 20、page 缺省 1；非整数/<1 → **嵌入 400「参数错误」**（DINGO_400，HTTP 仍 200）。"
							+ "**buy_type 只影响 page 归属与外层形状**：buy → page 作用于已购段（未购段固定第 1 页）；not_buy 反之；其他 → 两段都取第 1 页。"
							+ "**isBuy 决定外层**（直接读 query，无 Spring 默认值）：缺省 → 真；trim 后空串或 \"0\" → 假；其余非空 → 真。"
							+ "真 → data={buy,not_buy,all}（**all 实为 not_buy 段覆盖 buy 段的结果，非合并**）；"
							+ "假 + buy_type=buy|not_buy → data 直接为对应单段；假 + 其他 → data={buy,not_buy}。"
							+ "查询：以本人推广员 id 为根 **2 层 BFS**（relationship_depth 1/2），company_id + disabled=0 + is_buy=1|0"
							+ "（数云 OEM 追加 is_promoter=0），created DESC 后**内存分页**，再剔除 disabled≠0/user_id≤0/非活跃会员；"
							+ "本人无推广员行 → {total_count:0,list:[]}。"
							+ "行 22 基础键 + 条件 identity_name；**username/nickname 姓名脱敏、mobile/pmobile/region_mobile 手机脱敏**，headimgurl 不脱敏。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.promoter.children",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（可选，缺省 1；非整数/<1 → 嵌入 400 参数错误；仅作用于 buy_type 指定的段）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（可选，缺省 20；非整数/<1 → 嵌入 400；**无上限**；两段共用）",
						schema = @Schema(type = "string", defaultValue = "20"), example = "20"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "buy_type", required = false,
						description = "购买分组（可选；buy → page 作用于已购段；not_buy → 作用于未购段；其他 → 两段均第 1 页。isBuy 假值时还决定 data 是否退化为单段）",
						schema = @Schema(type = "string", allowableValues = {"buy", "not_buy"}), example = "buy"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "isBuy", required = false,
						description = "是否返回 all 汇总键（可选；**缺省视为真**；trim 后空串或 \"0\" → 假；其余非空字符串 → 真）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "userName", required = false,
						description = "用户名筛选（可选；**控制器忽略**，不参与过滤）",
						schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "mobile", required = false,
						description = "手机号筛选（可选；**控制器忽略**，不参与过滤）",
						schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "shopName", required = false,
						description = "店铺名筛选（可选；**控制器忽略**，不参与过滤）",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult；data 缺省为 {buy,not_buy,all}（all 内容等同 not_buy 段），"
								+ "isBuy 假值时为 {buy,not_buy} 或对应单段 {total_count,list}。"
								+ "参数失败同 200：{data:{message:参数错误,status_code:400}}（page/pageSize 非整数或 <1）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontPromoterChildrenListSuccessEnvelopeDoc.class,
									PopularizeFrontChildrenPromoterListParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "缺省（isBuy 真）三段；all 内容等同 not_buy",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"buy\":{\"total_count\":1,\"list\":[{"
															+ "\"username\":\"*三\",\"mobile\":\"139******0000\",\"relationship_depth\":1,"
															+ "\"id\":5,\"promoter_id\":5,\"company_id\":38,\"user_id\":105,\"pid\":2,"
															+ "\"grade_level\":1,\"shop_status\":0,\"is_promoter\":1,\"disabled\":0,\"is_buy\":1,"
															+ "\"created\":1765123200,\"identity_id\":0,\"pmobile\":\"138******0000\","
															+ "\"children_count\":0,\"bind_date\":\"2026-12-07\","
															+ "\"promoter_grade_name\":\"初级推广员\",\"is_open_promoter_grade\":\"true\","
															+ "\"nickname\":\"**昵称\",\"headimgurl\":\"https://cdn.example.com/h.jpg\","
															+ "\"region_mobile\":\"\"}]},"
															+ "\"not_buy\":{\"total_count\":0,\"list\":[]},"
															+ "\"all\":{\"total_count\":0,\"list\":[]}}}"),
									@ExampleObject(
											name = "success-buy-only",
											summary = "isBuy=0 且 buy_type=buy（单段）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "success-pair",
											summary = "isBuy=0 且 buy_type 缺省（双段）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"buy\":{\"total_count\":0,\"list\":[]},"
															+ "\"not_buy\":{\"total_count\":0,\"list\":[]}}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "page/pageSize 非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 缺失或非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SuppressWarnings("unused")
	@GetMapping(value = "/promoter/children", name = "下级列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getPromoterchildrenList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw,
			@RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@RequestParam(value = "buy_type", required = false) String buyType,
			@RequestParam(value = "userName", required = false) String userName,
			@RequestParam(value = "mobile", required = false) String mobile,
			@RequestParam(value = "shopName", required = false) String shopName) {
		// userName / mobile / shopName: accepted on the query string but not applied as list filters here.
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String userIdStr = Objects.toString(claims.get("user_id"), "").trim();
		if (!StringUtils.hasText(userIdStr)) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		long userId;
		try {
			userId = Long.parseLong(userIdStr);
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}

		int pageSize = parsePageOrPageSize(pageSizeRaw, 20);
		int buyPage;
		int notBuyPage;
		if ("buy".equals(buyType)) {
			buyPage = parsePageOrPageSize(pageRaw, 1);
			notBuyPage = 1;
		} else if ("not_buy".equals(buyType)) {
			notBuyPage = parsePageOrPageSize(pageRaw, 1);
			buyPage = 1;
		} else {
			buyPage = 1;
			notBuyPage = 1;
		}

		String isBuyRaw = request.getParameter("isBuy");
		boolean isBuyTruthy = isBuyTruthyDefaultOneWhenAbsent(isBuyRaw);

		LinkedHashMap<String, Object> filterBuy = new LinkedHashMap<>();
		filterBuy.put("company_id", companyId);
		filterBuy.put("user_id", userId);
		if (oemShuyun) {
			filterBuy.put("is_promoter", 0);
		}
		filterBuy.put("disabled", 0);
		filterBuy.put("is_buy", 1);
		Map<String, Object> buyData =
				promoterFrontPromoterChildrenListService.getPromoterchildrenList(filterBuy, buyPage, pageSize);

		LinkedHashMap<String, Object> filterNotBuy = new LinkedHashMap<>();
		filterNotBuy.put("company_id", companyId);
		filterNotBuy.put("user_id", userId);
		if (oemShuyun) {
			filterNotBuy.put("is_promoter", 0);
		}
		filterNotBuy.put("disabled", 0);
		filterNotBuy.put("is_buy", 0);
		Map<String, Object> notBuyData =
				promoterFrontPromoterChildrenListService.getPromoterchildrenList(
						filterNotBuy, notBuyPage, pageSize);

		applyChildrenPromoterListSensitiveMasking(buyData);
		applyChildrenPromoterListSensitiveMasking(notBuyData);

		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("buy", buyData);
		data.put("not_buy", notBuyData);

		if (isBuyTruthy) {
			@SuppressWarnings("unchecked")
			Map<String, Object> buyMap = (Map<String, Object>) data.get("buy");
			@SuppressWarnings("unchecked")
			Map<String, Object> notBuyMap = (Map<String, Object>) data.get("not_buy");
			LinkedHashMap<String, Object> payload = new LinkedHashMap<>(data);
			LinkedHashMap<String, Object> all = new LinkedHashMap<>(buyMap);
			all.putAll(notBuyMap);
			payload.put("all", all);
			return ResponseEntity.ok(ApiResult.ok(payload));
		}
		if ("buy".equals(buyType)) {
			@SuppressWarnings("unchecked")
			Map<String, Object> buyOnly = (Map<String, Object>) data.get("buy");
			return ResponseEntity.ok(ApiResult.ok(buyOnly));
		}
		if ("not_buy".equals(buyType)) {
			@SuppressWarnings("unchecked")
			Map<String, Object> notBuyOnly = (Map<String, Object>) data.get("not_buy");
			return ResponseEntity.ok(ApiResult.ok(notBuyOnly));
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/**
	 * Resolves whether the {@code isBuy} request parameter should be treated as “active” for response shaping.
	 * Values come from {@link HttpServletRequest#getParameter(String)} (no Spring {@code defaultValue} is applied).
	 * <ul>
	 *   <li>{@code null} when the parameter is omitted → {@code true} (same end result as if the value were
	 *       default {@code "1"})</li>
	 *   <li>After {@link String#trim()}, an empty string → {@code false}</li>
	 *   <li>After trim, exactly {@code "0"} → {@code false}</li>
	 *   <li>Any other non-empty string (including other digits or non-numeric text) → {@code true}</li>
	 * </ul>
	 */
	private static boolean isBuyTruthyDefaultOneWhenAbsent(String rawFromRequest) {
		if (rawFromRequest == null) {
			return true;
		}
		String t = rawFromRequest.trim();
		if (t.isEmpty()) {
			return false;
		}
		return !"0".equals(t);
	}

	@Operation(
			summary = "下级推广员",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims.user_id 缺失/非 Long/≤0 → 真实 401 固定文案（「还未授权，请授权手机号」不透出）。无 body。"
							+ "page 默认 1、pageSize 默认 20（非整数/<1 → **嵌入 400** 参数错误）；"
							+ "promoter_mobile 可选（按手机号查会员过滤；查无 → 空结果）；"
							+ "**buy_type=buy/not_buy → data=null 省略**（仅 {code,msg}，服务照常执行——代码现状）。"
							+ "查询：pid=本人推广员 ID/is_promoter=1/disabled=0，created DESC 内存分页；本人非推广员 → 空结果。"
							+ "data 恒 {total_count,list}（行 22 基础键 + 条件 identity_name〔数云 OEM〕；"
							+ "**username/nickname 姓名脱敏、mobile/pmobile/region_mobile 手机脱敏**）。只读无副作用。",
			operationId = "h5app.wxapp.childrenpromoter.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（可选；默认 1；非整数/<1 → 嵌入 400 参数错误）",
						schema = @Schema(type = "integer", defaultValue = "1"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（可选；默认 20；非整数/<1 → 400；无上限）",
						schema = @Schema(type = "integer", defaultValue = "20"), example = "20"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "promoter_mobile", required = false,
						description = "下级手机号过滤（可选；查会员映射 user_id；查无 → {total_count:0,list:[]}）",
						schema = @Schema(type = "string"), example = "13800000000"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "buy_type", required = false,
						description = "购买过滤（可选；**=buy/not_buy → data=null 省略**，仅 {code,msg}；其余值忽略）",
						schema = @Schema(type = "string"), example = "")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={total_count,list}（行脱敏）；buy_type=buy/not_buy → 仅 {code,msg}。"
								+ "失败同 200：**嵌入 400** 参数错误。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontChildrenPromoterListSuccessEnvelopeDoc.class,
									PopularizeFrontChildrenPromoterNullEnvelopeDoc.class,
									PopularizeFrontChildrenPromoterListParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "下级推广员分页（行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":5,\"list\":[{\"relationship_depth\":1,"
															+ "\"promoter_id\":2,\"id\":2,\"company_id\":38,\"user_id\":102,\"pid\":1,\"grade_level\":1,"
															+ "\"shop_status\":1,\"is_promoter\":1,\"disabled\":0,\"is_buy\":1,\"created\":1765123200,"
															+ "\"pmobile\":\"138****0000\",\"children_count\":0,\"bind_date\":\"2026-12-07\","
															+ "\"mobile\":\"139****0000\",\"username\":\"*四\",\"region_mobile\":\"\",\"nickname\":\"**昵称\","
															+ "\"headimgurl\":\"https://cdn.example.com/h.jpg\",\"promoter_grade_name\":\"初级推广员\","
															+ "\"is_open_promoter_grade\":\"true\"}]}}"),
									@ExampleObject(
											name = "success-null",
											summary = "buy_type=buy/not_buy（data 省略）",
											value = "{\"code\":200,\"msg\":\"success\"}"),
									@ExampleObject(
											name = "fail-param",
											summary = "分页非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims.user_id 缺失/非法/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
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
	@GetMapping(value = "/childrenpromoter/list", name = "下级推广员", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getChildrenpromoterList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "promoter_mobile", required = false) String promoterMobile,
			@Parameter(hidden = true) @RequestParam(value = "buy_type", required = false) String buyType) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String userIdStr = Objects.toString(claims.get("user_id"), "").trim();
		if (!StringUtils.hasText(userIdStr)) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		long userId;
		try {
			userId = Long.parseLong(userIdStr);
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}

		int page = parsePageOrPageSize(pageRaw, 1);
		int pageSize = parsePageOrPageSize(pageSizeRaw, 20);

		Optional<Long> promoterFilter;
		if (!StringUtils.hasText(promoterMobile)) {
			promoterFilter = Optional.empty();
		} else {
			Members m = memberAccountService.findMemberByCompanyAndMobile(companyId, promoterMobile.trim());
			if (m == null || m.getUserId() == null || m.getUserId() <= 0L) {
				promoterFilter = Optional.of(-1L);
			} else {
				promoterFilter = Optional.of(m.getUserId());
			}
		}

		Map<String, Object> data =
				promoterFrontChildrenPromoterListService.getChildrenpromoterList(
						companyId, userId, promoterFilter, page, pageSize);
		applyChildrenPromoterListSensitiveMasking(data);

		if ("buy".equals(buyType) || "not_buy".equals(buyType)) {
			return ResponseEntity.ok(ApiResult.ok(null));
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parsePageOrPageSize(String raw, int defaultValue) {
		if (!StringUtils.hasText(raw)) {
			return defaultValue;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return defaultValue;
		}
		try {
			int v = Integer.parseInt(t);
			if (v < 1) {
				throw new BadRequestException("参数错误");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数错误");
		}
	}

	@SuppressWarnings("unchecked")
	private void applyChildrenPromoterListSensitiveMasking(Map<String, Object> data) {
		Object listObj = data.get("list");
		if (!(listObj instanceof List<?> rawList)) {
			return;
		}
		for (Object o : rawList) {
			if (!(o instanceof Map<?, ?> rawMap)) {
				continue;
			}
			Map<String, Object> row = (Map<String, Object>) rawMap;
			Object username = row.get("username");
			if (username != null && StringUtils.hasText(String.valueOf(username))) {
				row.put(
						"username",
						DataMasking.maskTruenameIfBlocked(String.valueOf(username), 1));
			}
			Object nickname = row.get("nickname");
			if (nickname != null && StringUtils.hasText(String.valueOf(nickname))) {
				row.put(
						"nickname",
						DataMasking.maskTruenameIfBlocked(String.valueOf(nickname), 1));
			}
			Object regionMobile = row.get("region_mobile");
			if (regionMobile != null && StringUtils.hasText(String.valueOf(regionMobile))) {
				row.put("region_mobile", DataMasking.maskMobile(String.valueOf(regionMobile)));
			}
			Object pmobile = row.get("pmobile");
			if (pmobile != null && StringUtils.hasText(String.valueOf(pmobile))) {
				row.put("pmobile", DataMasking.maskMobile(String.valueOf(pmobile)));
			}
			Object mobile = row.get("mobile");
			if (mobile != null && StringUtils.hasText(String.valueOf(mobile))) {
				row.put("mobile", DataMasking.maskMobile(String.valueOf(mobile)));
			}
		}
	}

	@Operation(
			summary = "推广员码",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 属性/claims.company_id 均非正 → 真实 401（固定英文文案）。**本方法不校验 claims.user_id**。无 body。"
							+ "path 可选（缺省 pages/index；trim 后去掉前导 /）。"
							+ "**小程序 appid 取自 claims.wxapp_appid，不接受 query 覆盖**：缺失/空白 → **直接返回 {qrcode:\"\"}**（不调微信、不报错）；"
							+ "未绑定到该公司 → **嵌入 400001「小程序未绑定，请重新绑定」**。"
							+ "scene 固定 `uid={claims.user_id}`（claims 缺该键时字面 \"null\"）。"
							+ "data 恒 1 键 {qrcode}：**data:image/jpg;base64,…（前缀源码写死 jpg，实际字节为微信 PNG）**。"
							+ "**第三方副作用**：调用微信 getwxacodeunlimit（宽 430px、auto_color、env release），请求/响应写 INFO 日志；无写库。"
							+ "微信侧失败 → 嵌入 422（小程序页面尚未发布或未通过审核 / 获取小程序码失败：响应为空 / 获取小程序码失败 / errmsg 原样透传）。",
			operationId = "h5app.wxapp.promoter.qrcode",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "path", required = false,
						description = "小程序落地页（可选；缺省 pages/index；trim 后去掉前导 /；页面未发布 → 嵌入 422）",
						schema = @Schema(type = "string", defaultValue = "pages/index"), example = "pages/index")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 {qrcode}（data URL；claims.wxapp_appid 缺失/空白 → 空串）。"
								+ "失败同 200：{data:{message,status_code}} —— 400001（小程序未绑定，请重新绑定）、"
								+ "422（小程序 AppId 无效 / 小程序码 page 无效 / 小程序码 scene 无效 / 小程序页面尚未发布或未通过审核 / "
								+ "获取小程序码失败：响应为空 / 获取小程序码失败 / 微信 errmsg 动态透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontPromoterQrcodeSuccessEnvelopeDoc.class,
									PopularizeFrontPromoterQrcodeFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"qrcode\":\"data:image/jpg;base64,iVBORw0KGgo=\"}}"),
									@ExampleObject(
											name = "success-no-appid",
											summary = "claims 无 wxapp_appid（空串，不调微信）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"qrcode\":\"\"}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "小程序未绑定（嵌入 400001）",
											value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"status_code\":400001}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "页面未发布（嵌入 422）",
											value = "{\"data\":{\"message\":\"小程序页面尚未发布或未通过审核\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性/claims 均非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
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
	@GetMapping(value = "/promoter/qrcode", name = "推广员码", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, String>>> getPromoterQrcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "path", required = false, defaultValue = "pages/index") String path) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		Map<String, String> data = promoterFrontGetPromoterQrcodeService.getPromoterQrcode(companyId, claims, path);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(data));
	}

	@Operation(
			summary = "关联商品",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 均非正或 claims.user_id 缺失/非 Long/≤0 → 真实 401（固定英文文案，「还未授权，请授权手机号」不透出）。"
							+ "**双通道**：input = toObjectMap(request) 后 putAll(body) —— **同名 body 覆盖 query**；"
							+ "非 JSON CT 走 form/multipart（required=false，空体/非法 JSON 回落 null）。"
							+ "**只读 goods_id 一键**，其余键忽略。"
							+ "**两套解析**：查重条件用 resolveQueryGoodsId（null/空白/非数字 → goods_id IS NULL；否则字面等值，不校验正负）；"
							+ "落库值用 resolveInsertGoodsId（空白/非数字/**≤0 → null → 不插入**）。"
							+ "**副作用（@Transactional）**：SELECT … LIMIT 1 查重；无命中且落库值非 null → "
							+ "INSERT popularize_promoter_goods(company_id,user_id,goods_id,created)；**已存在则幂等不插入**。"
							+ "成功 data 恒 {status:true}（布尔，**未插入时同样为 true**）。无业务 400/422 分支。",
			operationId = "h5app.wxapp.promoter.relgoods.post",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "关联入参（goods_id 单键；同名 body 覆盖 query）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizeFrontRelGoodsBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-goods",
														summary = "关联指定商品",
														value = "{\"goods_id\":1001}"),
												@ExampleObject(
														name = "body-invalid",
														summary = "goods_id 缺失/≤0（不插入，仍返回 true）",
														value = "{\"goods_id\":0}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 {status:true}（布尔；已存在或 goods_id 无效未插入时同样为 true）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PopularizeFrontRelGoodsSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 缺失或非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/promoter/relgoods", name = "关联商品", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> relPromoterGoods(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String userIdStr = Objects.toString(claims.get("user_id"), "").trim();
		if (!StringUtils.hasText(userIdStr)) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		long userId;
		try {
			userId = Long.parseLong(userIdStr);
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		Map<String, Object> input = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			input.putAll(body);
		}
		Object goodsIdRaw = input.get("goods_id");
		promoterRelGoodsService.relPromoterGoods(companyId, userId, goodsIdRaw);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "删关联商品",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 均非正或 claims.user_id 缺失/非 Long/≤0 → 真实 401（固定英文文案，「还未授权，请授权手机号」不透出）。"
							+ "**双通道**：input = toObjectMap(request) 后 putAll(body) —— **同名 body 覆盖 query**；"
							+ "非 JSON CT 走 form/multipart（required=false，空体/非法 JSON 回落 null）。"
							+ "**只读 goods_id 一键**，其余键忽略。"
							+ "**goods_id 缺失/空白/非数字 → 删除条件退化为 goods_id IS NULL**（只删 goods_id 为空的行，**不是清空全部**）；"
							+ "可解析为 long 时按字面等值匹配（**不校验正负**，0/负数同样匹配）。"
							+ "**副作用（@Transactional）**：DELETE FROM popularize_promoter_goods WHERE company_id + user_id + goods_id 条件；"
							+ "**删除全部匹配行**（非 LIMIT 1），无异步/第三方/操作员日志。"
							+ "成功 data 恒 {status:true}（布尔，**删除 0 行也为 true**）。无业务 400/422 分支。",
			operationId = "h5app.wxapp.promoter.relgoods.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除入参（goods_id 单键；同名 body 覆盖 query）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizeFrontDeleteRelGoodsBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-goods",
														summary = "删除指定商品的关联",
														value = "{\"goods_id\":1001}"),
												@ExampleObject(
														name = "body-null-goods",
														summary = "省略 goods_id（只删 goods_id IS NULL 的行）",
														value = "{}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data 恒 {status:true}（布尔；删除 0 行同样为 true）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PopularizeFrontDeleteRelGoodsSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 缺失或非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/promoter/relgoods", name = "删关联商品", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteRelPromoterGoods(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String userIdStr = Objects.toString(claims.get("user_id"), "").trim();
		if (!StringUtils.hasText(userIdStr)) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		long userId;
		try {
			userId = Long.parseLong(userIdStr);
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("还未授权，请授权手机号");
		}
		Map<String, Object> input = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			input.putAll(body);
		}
		Object goodsIdRaw = input.get("goods_id");
		promoterRelGoodsService.deleteRelPromoterGoods(companyId, userId, goodsIdRaw);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static int parsePositiveIntDefault(String raw, int defaultValue) {
		if (!StringUtils.hasText(raw)) {
			return defaultValue;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return defaultValue;
		}
		try {
			int v = Integer.parseInt(t);
			if (v <= 0) {
				return defaultValue;
			}
			return v;
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	@Operation(
			summary = "推广员信息",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]；匿名可访问但须能解析 company_id）。"
							+ "公司解析链（FrontNoAuthInterceptor）：Bearer H5 JWT（**不检查 disabled**，无效静默降级匿名）→ query appid / header authorizer-appid"
							+ "（有值但查不到公司 → 401）→ 固定系统公司（默认 system-companys-id=1）→ query company_id → Origin 域名；"
							+ "全失败 → 类级 unauthorized=true → **真实 401 Dingo 401001**（固定英文文案）。无 body。"
							+ "**user_id 决定查询对象与响应形状**（真值判定不 trim：null/空串/字面 \"0\" → 查本人；其余 → 查他人）："
							+ "查本人 → 完整宽行（会员宽切片 35 键 ∪ 推广员 23 键 ∪ 富化 9 键）+ selfInfo=null，nickname/mobile 先被 JWT claims 覆盖；"
							+ "查他人 → **仅 11 键白名单**（user_id/is_promoter/disabled/grade_level/shop_name/brief/shop_pic/headimgurl/username/nickname/mobile）"
							+ "+ selfInfo/parentInfo 嵌套（本人有推广员行时）。"
							+ "目标 id ≤0（含非数字）或无推广员行 → **data=[]**。"
							+ "country_code 可选（缺省/空白 → zh-CN），仅用于取微信门店设置的 headquarters_logo。"
							+ "**is_valid 判定含源码拼写 \"fasle\"**（isOpenPopularize 字面 \"fasle\" 才关闭；isOpenShop 用 \"false\"）。"
							+ "脱敏：顶层 mobile/pmobile 手机脱敏、username/nickname 姓名脱敏（空值置 \"\"）；parent_info 内同规则；**顶层 region_mobile 不脱敏**。"
							+ "**password 键随会员宽切片原样透传（代码现状，本端未剔除）**。type_promoter 服务写死「商家业务员」。"
							+ "副作用：无（只读 SELECT + Redis 配置）；无业务 400/422 分支。",
			operationId = "h5app.wxapp.promoter.info",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "查询对象会员 ID（可选；null/空串/字面 \"0\" → 查本人并返回完整宽行；其他值 → 查他人并返回 11 键白名单；非数字/≤0 → data=[]）",
						schema = @Schema(type = "string"), example = "105"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "微信门店设置的国家/语言码（可选；缺省或空白 → zh-CN；仅影响 headquarters_logo）",
						schema = @Schema(type = "string", defaultValue = "zh-CN"), example = "zh-CN"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司解析①：小程序授权方 appid（缺省读 header authorizer-appid；有值但查不到公司 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数；appid 与固定系统公司均未命中时读取）",
						example = "38", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult；data 为宽行对象（查本人完整宽行 / 查他人 11 键白名单 + 嵌套 + 配置标志键），"
								+ "目标 id ≤0 或无推广员行时为 **[]**。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PopularizeFrontPromoterInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-self",
											summary = "查本人（宽行节选；完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":\"102\",\"company_id\":\"38\","
															+ "\"grade_id\":\"1\",\"id\":\"2\",\"promoter_id\":\"2\",\"identity_id\":\"0\","
															+ "\"is_subordinates\":0,\"pid\":0,\"pmobile\":\"\",\"pname\":null,"
															+ "\"shop_name\":\"张三的小店\",\"alipay_name\":\"张三\",\"brief\":\"好物精选\","
															+ "\"shop_pic\":null,\"alipay_account\":null,\"grade_level\":1,\"is_promoter\":1,"
															+ "\"shop_status\":1,\"reason\":null,\"disabled\":0,\"is_buy\":1,"
															+ "\"promoter_name\":null,\"regions_id\":null,\"address\":null,\"created\":1765123200,"
															+ "\"mobile\":\"138******0000\",\"username\":\"*三\",\"nickname\":\"**昵称\","
															+ "\"headimgurl\":\"https://cdn.example.com/h.jpg\",\"children_count\":3,"
															+ "\"bind_date\":\"2026-12-07\",\"promoter_grade_name\":\"初级推广员\","
															+ "\"is_open_promoter_grade\":\"true\",\"region_mobile\":\"86-13800000000\","
															+ "\"updated\":\"1765123200\",\"created_date\":\"2026-12-07 20:00:00\","
															+ "\"parent_info\":{\"mobile\":\"\",\"region_mobile\":\"\",\"username\":\"\",\"nickname\":\"\"},"
															+ "\"selfInfo\":null,\"isOpenShop\":true,\"isOpenPopularize\":true,"
															+ "\"qrcode_bg_img\":\"\",\"is_valid\":true,\"type_promoter\":\"商家业务员\"}}"),
									@ExampleObject(
											name = "success-others",
											summary = "查他人（11 键白名单 + selfInfo/parentInfo + 配置标志键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":\"105\",\"is_promoter\":1,"
															+ "\"disabled\":0,\"grade_level\":1,\"shop_name\":\"李四的小店\",\"brief\":null,"
															+ "\"shop_pic\":null,\"headimgurl\":\"\",\"username\":\"*四\",\"nickname\":\"\","
															+ "\"mobile\":\"139******0000\",\"selfInfo\":{\"user_id\":\"102\",\"is_valid\":true},"
															+ "\"parentInfo\":{\"user_id\":101,\"is_valid\":true},"
															+ "\"isOpenShop\":true,\"isOpenPopularize\":true,\"qrcode_bg_img\":\"\","
															+ "\"is_valid\":true,\"parent_info\":{\"mobile\":\"\",\"region_mobile\":\"\","
															+ "\"username\":\"\",\"nickname\":\"\"},\"type_promoter\":\"商家业务员\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "目标非推广员 / user_id 非数字（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败（或 appid 查不到公司）直写，或方法内 company 属性/claims/query 均非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@GetMapping(value = "/promoter/info", name = "推广员信息", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getPromoterInfo(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyIdForFrontNoAuth(request, claims);
		long selfId = parsePositiveLongOrZero(claims.get("user_id"));
		String userIdParam = request.getParameter("user_id");
		String country = WxShopsBaseInfoService.resolveCountryCodeForWxSetting(request);
		Object body =
				promoterFrontGetPromoterInfoService.getPromoterInfo(
						companyId, selfId, userIdParam, claims, country);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(body));
	}

	@Operation(
			summary = "关联商品列表",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]；匿名可访问但须能解析 company_id）。"
							+ "公司解析链（FrontNoAuthInterceptor）：Bearer H5 JWT（不检查 disabled，无效静默降级匿名）→ query appid / header authorizer-appid"
							+ "（有值但查不到公司 → 401）→ 固定系统公司（默认 system-companys-id=1）→ query company_id → Origin 域名；"
							+ "全失败 → 真实 401 Dingo 401001（固定英文文案）。无 body。"
							+ "**user_id 决定查询对象**：非 null/非空串/非字面 \"0\" 且能解析为正 long → 用该值；否则回退 claims.user_id（匿名时为 0 → 结果为 []）。"
							+ "goods_id 可选（trim 后正 long 才生效，否则忽略该过滤条件）。"
							+ "page 缺省 1、pageSize 缺省 20（空白/非整数/≤0 → 回落缺省，**不报错、无上限**）。"
							+ "查询：popularize_promoter_goods 基线计数 ≤0 → 直接 []；否则 LEFT JOIN items 分页取 goods_id，"
							+ "**公司配置 goods 非「全部商品」模式时追加 items.rebate=1 过滤**；ORDER BY pg.id ASC；"
							+ "**分页后再 LinkedHashSet 去重保序**（单页实际条数可能少于 pageSize）。"
							+ "data 恒 1 键 {goods_id:[Long]}（**无 total_count、无商品详情**）。副作用：无（只读）。无业务 400/422 分支。",
			operationId = "h5app.wxapp.promoter.relgoods",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（可选；缺省 1；空白/非整数/≤0 → 1）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（可选；缺省 20；空白/非整数/≤0 → 20；**无上限**）",
						schema = @Schema(type = "string", defaultValue = "20"), example = "20"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "查询对象会员 ID（可选；非空且非 \"0\" 且解析为正 long 时生效，否则回退 claims.user_id）",
						example = "102", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "goods_id", required = false,
						description = "商品 ID 过滤（可选；trim 后为正 long 才生效，否则不加该条件）",
						example = "1001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司解析①：小程序授权方 appid（缺省读 header authorizer-appid；有值但查不到公司 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数；appid 与固定系统公司均未命中时读取）",
						example = "38", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 {goods_id:[商品 ID]}（无关联/匿名无 user_id → []）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PopularizeFrontRelGoodsListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"goods_id\":[1001,1002]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无关联商品 / 匿名无 user_id",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"goods_id\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败（或 appid 查不到公司）直写，或方法内 company 属性/claims/query 均非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@GetMapping(value = "/promoter/relgoods", name = "关联商品列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getPromoterGoods(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", required = false) String page,
			@RequestParam(value = "pageSize", required = false) String pageSize,
			@RequestParam(value = "user_id", required = false) String userId,
			@RequestParam(value = "goods_id", required = false) String goodsId) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyIdForFrontNoAuth(request, claims);
		long filterUserId;
		if (PopularizeQueryFlagTruthy.isTruthyForH5QueryFlag(userId)) {
			String t = userId == null ? "" : userId.strip();
			long parsedFromParam;
			try {
				parsedFromParam = Long.parseLong(t);
			} catch (NumberFormatException e) {
				parsedFromParam = 0L;
			}
			if (parsedFromParam > 0L) {
				filterUserId = parsedFromParam;
			} else {
				filterUserId = parsePositiveLongOrZero(claims.get("user_id"));
			}
		} else {
			filterUserId = parsePositiveLongOrZero(claims.get("user_id"));
		}
		Long goodsIdLongOrNull = parsePositiveGoodsIdOrNull(goodsId);
		int pageInt = parsePositiveIntDefault(page, 1);
		int pageSizeInt = parsePositiveIntDefault(pageSize, 20);
		Map<String, Object> cfg = popularizeSettingSaveService.getMergedPopularizeConfig(companyId);
		Object goodsRaw = cfg.get("goods");
		List<Long> ids =
				promoterFrontGetPromoterGoodsService.getPromoterGoods(
						companyId, filterUserId, goodsIdLongOrNull, pageInt, pageSizeInt, goodsRaw);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("goods_id", ids);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(body));
	}

	private static Long parsePositiveGoodsIdOrNull(String goodsId) {
		if (!StringUtils.hasText(goodsId)) {
			return null;
		}
		String t = goodsId.trim();
		if (t.isEmpty()) {
			return null;
		}
		try {
			long v = Long.parseLong(t);
			if (v > 0L) {
				return v;
			}
		} catch (NumberFormatException ignored) {
			return null;
		}
		return null;
	}

	@Operation(
			summary = "店招封面",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]；匿名可访问但须能解析 company_id）。"
							+ "公司解析链（FrontNoAuthInterceptor，order 15 先于 FrontAuth 20）："
							+ "Bearer H5 JWT（HS256+iss+时间+必需 claims 校验；**不检查 disabled**，无效静默降级匿名）→ query appid / header authorizer-appid"
							+ "（wx 前缀查微信授权方，否则支付宝小程序；**有值但查不到公司 → 401**）→ 固定系统公司"
							+ "（common.system-is-saas=false 时取 system-companys-id，默认 1；saas 时取 system-main-companys-id）→ query company_id → Origin 域名；"
							+ "全失败 → 类级 unauthorized=true → **真实 401 Dingo 401001**（固定英文文案，「无权访问该API,非法访问！」不透出）。"
							+ "**无业务入参**（appid/company_id/open_id/union_id 仅参与匿名身份解析，不影响返回内容）。"
							+ "查询：Redis popularizeConfig:{companyId} 的 banner_img（缺失/解析失败 → 默认配置空串），**只读不回写**。"
							+ "**跨租户兜底**：本租户 banner_img 为 null/空白且 companyId != 1 → 再读 company_id=1 的配置，仅覆盖 banner_img（仍无 → 空串）。"
							+ "data 恒 1 键 {banner_img}（**恒字符串**）。无写库/异步/第三方副作用；无业务 400/422 分支。",
			operationId = "h5app.wxapp.promoter.banner",
			parameters = {
				@io.swagger.v3.oas.annotations.Parameter(
						name = "appid", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "匿名公司解析①：小程序授权方 appid（缺省读 header authorizer-appid；有值但查不到公司 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@io.swagger.v3.oas.annotations.Parameter(
						name = "company_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "匿名公司解析③：公司 id 兜底（正整数；appid 与固定系统公司均未命中时读取）",
						example = "38", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data 恒 1 键 {banner_img}（字符串；未配置 → 空串）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PopularizeFrontPromoterBannerSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置店招",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"banner_img\":\"https://cdn.example.com/promoter-banner.jpg\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "本租户与兜底租户均未配置（空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"banner_img\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败（或 appid 查不到公司）直写，或方法内 company 属性/claims/query 均非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@GetMapping(value = "/promoter/banner", name = "店招封面", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getPromoterBanner(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyIdForFrontNoAuth(request, claims);
		Map<String, Object> data = popularizeSettingSaveService.getPromoterBanner(companyId);
		if (!hasNonEmptyBannerImg(data)
				&& companyId != DEFAULT_FALLBACK_PROMOTER_BANNER_COMPANY_ID) {
			Map<String, Object> fallback =
					popularizeSettingSaveService.getPromoterBanner(DEFAULT_FALLBACK_PROMOTER_BANNER_COMPANY_ID);
			data = new LinkedHashMap<>(data);
			Object fb = fallback.get("banner_img");
			data.put("banner_img", fb == null ? "" : String.valueOf(fb));
		}
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "虚拟店首页",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]；匿名可访问但须能解析 company_id）。"
							+ "公司解析链（FrontNoAuthInterceptor，order 15 先于 FrontAuth 20）："
							+ "Bearer H5 JWT（HS256+iss+时间+必需 claims 校验；**不检查 disabled**，无效静默降级匿名）→ query appid / header authorizer-appid"
							+ "（wx 前缀查微信授权方，否则支付宝小程序；**有值但查不到公司 → 401**）→ 固定系统公司"
							+ "（common.system-is-saas=false 时取 system-companys-id，默认 1；saas 时取 system-main-companys-id）→ query company_id → Origin 域名；"
							+ "全失败 → 类级 unauthorized=true → **真实 401 Dingo 401001**（固定英文文案）。"
							+ "**无业务入参**（appid/company_id/open_id/union_id 仅参与匿名身份解析，不影响返回内容）。"
							+ "查询：Redis popularizeConfig:{companyId} 的 custompage_template_id（缺失/解析失败 → 默认配置整数 0），**只读不回写**。"
							+ "data 恒 1 键 {custompage_template_id}：**类型随配置而定**（数值/字符串原样；配置缺该键或值 null → 空串）。"
							+ "**无跨租户兜底**（区别于 /promoter/banner）。副作用：无；无业务 400/422 分支。",
			operationId = "h5app.wxapp.promoter.custompage",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司解析①：小程序授权方 appid（缺省读 header authorizer-appid；有值但查不到公司 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数；appid 与固定系统公司均未命中时读取）",
						example = "38", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 1 键 {custompage_template_id}（数值或字符串；未配置 → 空串）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PopularizeFrontPromoterCustompageSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "缺省模板（整数 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"custompage_template_id\":0}}"),
									@ExampleObject(
											name = "success-configured",
											summary = "已配置模板（数值原样）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"custompage_template_id\":12}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "配置值为 null（空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"custompage_template_id\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败（或 appid 查不到公司）直写，或方法内 company 属性/claims/query 均非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@GetMapping(value = "/promoter/custompage", name = "虚拟店首页", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getPromoterCustompage(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyIdForFrontNoAuth(request, claims);
		Map<String, Object> data = popularizeSettingSaveService.getPromoterCustompage(companyId);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "推广码日志",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]）。"
							+ "**本方法不解析 company_id、不读 claims**，因此即使匿名公司解析失败也照常返回成功"
							+ "（FrontNoAuthInterceptor 仍会先跑公司解析链，失败时直写真实 401 Dingo 401001）。"
							+ "**双通道**：inputData = toObjectMap(request) 后 putAll(body) —— 同名 body 覆盖 query；"
							+ "非 JSON CT 走 form/multipart（required=false，空体/非法 JSON 回落 null）。"
							+ "**无固定业务入参**：合并后的任意键值仅整体写一行 DEBUG 日志「推荐关系跟踪 inputData：{}」，"
							+ "**不读取具体键、不校验、不写库、不调第三方**。"
							+ "成功 data 恒 {status:true}（**布尔**，与入参无关）。无业务 400/422 分支。",
			operationId = "h5app.wxapp.promoter.qrcode.log",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "任意键值对象（仅写 DEBUG 日志；示例键非契约，服务端不解析）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizeFrontQrcodeLogBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-track",
														summary = "推荐关系跟踪样例",
														value = "{\"uid\":\"102\",\"dtid\":\"5\",\"qr\":\"1\"}"),
												@ExampleObject(
														name = "body-empty",
														summary = "空对象（同样返回 status=true）",
														value = "{}")
											})))
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data 恒 {status:true}（布尔）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PopularizeFrontQrcodeLogSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuthInterceptor 公司解析链全失败（或 appid 查不到公司）直写 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；"
								+ "**方法体自身不抛 401**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
	@FrontNoAuth
	@PostMapping(value = "/promoter/qrcode/log", name = "推广码日志", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> logPromoterQrcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> inputData = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			inputData.putAll(body);
		}
		log.debug("推荐关系跟踪 inputData：{}", inputData);
		Map<String, Object> payload = Map.of("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "推广码PNG",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]；匿名可访问但须能解析 company_id）。"
							+ "公司解析链（FrontNoAuthInterceptor）：Bearer H5 JWT（不检查 disabled，无效静默降级匿名）→ query appid / header authorizer-appid"
							+ "（有值但查不到公司 → 401）→ 固定系统公司（默认 system-companys-id=1）→ query company_id → Origin 域名；"
							+ "全失败 → 真实 401 Dingo 401001（固定英文文案）。无 body。"
							+ "**company_id 非空白但解析非正 → 嵌入 400「非法的 company_id」**（先于公司解析链）。"
							+ "appid 缺省/空串/\"0\" → 按公司查 yykweishop 授权方；仍空 → 嵌入 400「缺少小程序 appid」；未绑定 → **嵌入 400001**。"
							+ "**scene/page 组装顺序（后覆盖前）**：① 基线 scene=`uid={uid 或 user_id}`（uid trim 后空或 \"0\" 时取 user_id），page=path 或 pages/index；"
							+ "② dtid 有效 → page=subpages/store/index，scene 追加 `&id={dtid}`；"
							+ "③ qr 有效 → page=subpages/store/index，scene 追加 `&qr={qr}`；"
							+ "④ prescription_order_id 非空白 → **写 Redis** 后 scene 整体替换为 `oi={id}&r={4位随机}&t=1`；"
							+ "⑤ page 与 order_id **同时有效** → page=page 值、scene=`oi={order_id}`（覆盖 ④）。最后去掉 page 前导 /。"
							+ "**「有效」判定**：参数键存在 且 值非 null 且 trim 后非空 且不等于 \"0\"（dtid/qr/page/order_id 用此规则；prescription_order_id 仅要求非空白）。"
							+ "**成功为 image/png 二进制流**（微信 getwxacodeunlimit，宽 430px、auto_color、env release），**无 ApiResult 包装**。"
							+ "**副作用**：prescription_order_id 分支写 Redis `dianwu_prescription_order_random:{id}{4位随机}`=1（TTL 1800 秒）；"
							+ "调用微信第三方接口（请求/响应写 INFO 日志）；无写库。"
							+ "微信侧失败 → 嵌入 422（小程序页面尚未发布或未通过审核 / 获取小程序码失败：响应为空 / 获取小程序码失败 / errmsg 原样透传）。",
			operationId = "h5app.wxapp.promoter.qrcode.png",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序授权方 appid（可选；缺省/空串/\"0\" → 按公司查 yykweishop 授权方；未绑定 → 嵌入 400001；同时参与匿名公司解析）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "uid", required = false,
						description = "推广人标识（可选；trim 后非空且非 \"0\" 时用作 scene 的 uid，否则回退 user_id）",
						example = "102", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "推广人会员 ID（可选；uid 无效时的回退值，原样 trim 后拼进 scene）",
						example = "102", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "dtid", required = false,
						description = "门店 ID（可选；有效时 page 改为 subpages/store/index 且 scene 追加 &id={值}）",
						example = "5", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "qr", required = false,
						description = "门店码标识（可选；有效时 page 改为 subpages/store/index 且 scene 追加 &qr={值}）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "prescription_order_id", required = false,
						description = "处方订单号（可选；非空白即生效：写 Redis 随机键 TTL 1800s，scene 替换为 oi={id}&r={4位随机}&t=1）",
						example = "PO202612070001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "path", required = false,
						description = "小程序落地页（可选；缺省 pages/index；会被 dtid/qr/page 分支覆盖；最后去掉前导 /）",
						schema = @Schema(type = "string", defaultValue = "pages/index"), example = "pages/index"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "落地页覆盖（可选；**须与 order_id 同时有效**才生效：page 取本值、scene=oi={order_id}）",
						example = "subpages/order/detail", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_id", required = false,
						description = "订单号（可选；**须与 page 同时有效**才生效，scene=oi={本值}）",
						example = "2026120712345678", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 id（可选；匿名公司解析兜底；**非空白但非正整数 → 嵌入 400「非法的 company_id」**）",
						example = "38", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：image/png 二进制流**（无 ApiResult 包装）。"
								+ "失败走 HTTP 200 application/json（Dingo {data:{message,status_code}}）："
								+ "400（非法的 company_id / 缺少小程序 appid）、**400001**（小程序未绑定，请重新绑定）、"
								+ "422（小程序 AppId 无效 / 小程序码 page 无效 / 小程序码 scene 无效 / 小程序页面尚未发布或未通过审核 / "
								+ "获取小程序码失败：响应为空 / 获取小程序码失败 / 微信 errmsg 动态透传）。",
				content = {
					@Content(
							mediaType = "image/png",
							schema = @Schema(type = "string", format = "binary", description = "小程序推广码 PNG 二进制（宽 430px）")),
					@Content(
							mediaType = "application/json",
							schema = @Schema(oneOf = {
								PopularizeFrontQrcodePngParamFailEnvelopeDoc.class,
								PopularizeFrontQrcodePngBizFailEnvelopeDoc.class
							}),
							examples = {
								@ExampleObject(
										name = "fail-company",
										summary = "company_id 非法（嵌入 400）",
										value = "{\"data\":{\"message\":\"非法的 company_id\",\"status_code\":400}}"),
								@ExampleObject(
										name = "fail-appid",
										summary = "无可用 appid（嵌入 400）",
										value = "{\"data\":{\"message\":\"缺少小程序 appid\",\"status_code\":400}}"),
								@ExampleObject(
										name = "fail-unbound",
										summary = "小程序未绑定（嵌入 400001）",
										value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"status_code\":400001}}"),
								@ExampleObject(
										name = "fail-page",
										summary = "页面未发布（嵌入 422）",
										value = "{\"data\":{\"message\":\"小程序页面尚未发布或未通过审核\",\"status_code\":422}}")
							})
				}),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败（或 appid 查不到公司）直写，或方法内 company 属性/claims/query 均非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@GetMapping(value = "/promoter/qrcode.png", name = "推广码PNG", produces = MediaType.IMAGE_PNG_VALUE)
	public ResponseEntity<byte[]> getPromoterQrcodePng(@Parameter(hidden = true) HttpServletRequest request) {
		Object rawCompany = FlexibleHttpServletParameterMap.toObjectMap(request).get("company_id");
		if (rawCompany != null
				&& StringUtils.hasText(String.valueOf(rawCompany).trim())
				&& parsePositiveLongOrZero(rawCompany) == 0L) {
			throw new BadRequestException("非法的 company_id");
		}
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyIdForFrontNoAuth(request, claims);
		String appidQuery = request.getParameter("appid");
		String uidRaw = request.getParameter("uid");
		String userIdRaw = request.getParameter("user_id");
		boolean dtidPresent = request.getParameterMap().containsKey("dtid");
		String dtidRaw = request.getParameter("dtid");
		boolean qrPresent = request.getParameterMap().containsKey("qr");
		String qrRaw = request.getParameter("qr");
		String prescriptionOrderId = Objects.toString(request.getParameter("prescription_order_id"), "");
		String pathRaw = request.getParameter("path");
		boolean pageOverridePresent = request.getParameterMap().containsKey("page");
		String pageOverrideRaw = request.getParameter("page");
		boolean orderIdPresent = request.getParameterMap().containsKey("order_id");
		String orderIdRaw = request.getParameter("order_id");
		byte[] png =
				promoterFrontQrcodePngService.getPromoterQrcodePng(
						companyId,
						appidQuery,
						uidRaw,
						userIdRaw,
						dtidRaw,
						dtidPresent,
						qrRaw,
						qrPresent,
						prescriptionOrderId,
						pathRaw,
						pageOverrideRaw,
						pageOverridePresent,
						orderIdRaw,
						orderIdPresent);
		return ResponseEntity.ok()
				.contentType(MediaType.IMAGE_PNG)
				.body(png);
	}

	@Operation(
			summary = "邀请码PNG",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]；匿名可访问但须能解析 company_id）。"
							+ "公司解析链（FrontNoAuthInterceptor）：Bearer H5 JWT（不检查 disabled，无效静默降级匿名）→ query appid / header authorizer-appid"
							+ "（有值但查不到公司 → 401）→ 固定系统公司（默认 system-companys-id=1）→ query company_id → Origin 域名；"
							+ "全失败 → 真实 401 Dingo 401001（固定英文文案）。无 body。"
							+ "**company_id 非空白但解析非正 → 嵌入 400「非法的 company_id」**（先于公司解析链）。"
							+ "appid 缺省/空串/字面 \"0\" → 按 company_id 查 yykweishop 授权方 appid；仍为空 → 嵌入 400「缺少小程序 appid」；"
							+ "appid 未绑定到该公司 → **嵌入 400001「小程序未绑定，请重新绑定」**（嵌入码直接作 status_code）。"
							+ "puid 原样拼进 scene（`puid={值}`，缺省空串）；path 缺省 pages/index，trim 后去掉前导 /。"
							+ "**成功为 image/png 二进制流**（微信 getwxacodeunlimit，宽 430px、auto_color、env release），**无 ApiResult 包装**。"
							+ "**第三方副作用**：调用微信接口生成小程序码（请求/响应写 INFO 日志）；无写库。"
							+ "微信侧失败 → 嵌入 422（小程序页面尚未发布或未通过审核 / 获取小程序码失败：响应为空 / 获取小程序码失败 / errmsg 原样透传）。",
			operationId = "h5app.wxapp.promoter.new_qrcode.png",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序授权方 appid（可选；缺省/空串/\"0\" → 按公司查 yykweishop 授权方；未绑定该公司 → 嵌入 400001；同时参与匿名公司解析）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "puid", required = false,
						description = "邀请人标识（可选；原样拼进小程序码 scene=\"puid={值}\"，缺省空串；不做数字校验）",
						example = "102", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "path", required = false,
						description = "小程序落地页（可选；缺省 pages/index；trim 后去掉前导 /；页面未发布 → 嵌入 422）",
						schema = @Schema(type = "string", defaultValue = "pages/index"), example = "pages/index"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 id（可选；匿名公司解析兜底；**非空白但非正整数 → 嵌入 400「非法的 company_id」**）",
						example = "38", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：image/png 二进制流**（无 ApiResult 包装）。"
								+ "失败走 HTTP 200 application/json（Dingo {data:{message,status_code}}）："
								+ "400（非法的 company_id / 缺少小程序 appid）、**400001**（小程序未绑定，请重新绑定）、"
								+ "422（小程序 AppId 无效 / 小程序码 page 无效 / 小程序码 scene 无效 / 小程序页面尚未发布或未通过审核 / "
								+ "获取小程序码失败：响应为空 / 获取小程序码失败 / 微信 errmsg 动态透传）。",
				content = {
					@Content(
							mediaType = "image/png",
							schema = @Schema(type = "string", format = "binary", description = "小程序邀请码 PNG 二进制（宽 430px）")),
					@Content(
							mediaType = "application/json",
							schema = @Schema(oneOf = {
								PopularizeFrontNewQrcodePngParamFailEnvelopeDoc.class,
								PopularizeFrontNewQrcodePngBizFailEnvelopeDoc.class
							}),
							examples = {
								@ExampleObject(
										name = "fail-company",
										summary = "company_id 非法（嵌入 400）",
										value = "{\"data\":{\"message\":\"非法的 company_id\",\"status_code\":400}}"),
								@ExampleObject(
										name = "fail-appid",
										summary = "无可用 appid（嵌入 400）",
										value = "{\"data\":{\"message\":\"缺少小程序 appid\",\"status_code\":400}}"),
								@ExampleObject(
										name = "fail-unbound",
										summary = "小程序未绑定（嵌入 400001）",
										value = "{\"data\":{\"message\":\"小程序未绑定，请重新绑定\",\"status_code\":400001}}"),
								@ExampleObject(
										name = "fail-page",
										summary = "页面未发布（嵌入 422）",
										value = "{\"data\":{\"message\":\"小程序页面尚未发布或未通过审核\",\"status_code\":422}}")
							})
				}),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败（或 appid 查不到公司）直写，或方法内 company 属性/claims/query 均非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
	@FrontNoAuth
	@GetMapping(
			value = "/promoter/new_qrcode.png",
			name = "邀请码PNG",
			produces = MediaType.IMAGE_PNG_VALUE)
	public ResponseEntity<byte[]> getPromoterNewQrcodePng(@Parameter(hidden = true) HttpServletRequest request) {
		Object rawCompany = FlexibleHttpServletParameterMap.toObjectMap(request).get("company_id");
		if (rawCompany != null
				&& StringUtils.hasText(String.valueOf(rawCompany).trim())
				&& parsePositiveLongOrZero(rawCompany) == 0L) {
			throw new BadRequestException("非法的 company_id");
		}
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyIdForFrontNoAuth(request, claims);
		String appidQuery = request.getParameter("appid");
		String puidRaw = request.getParameter("puid");
		String pathRaw = request.getParameter("path");
		byte[] png = promoterFrontNewQrcodePngService.getPromoterNewQrcodePng(companyId, appidQuery, puidRaw, pathRaw);
		return ResponseEntity.ok()
				.contentType(MediaType.IMAGE_PNG)
				.body(png);
	}
}
