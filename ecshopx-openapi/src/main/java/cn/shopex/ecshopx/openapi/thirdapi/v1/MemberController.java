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

package cn.shopex.ecshopx.openapi.thirdapi.v1;

import cn.shopex.ecshopx.common.annotation.OpenapiResponse;
import cn.shopex.ecshopx.common.openapi.OpenapiEnvelope;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberAssignMemberToSalespersonPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberNotifyBecomeFriendPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberBasicInfoPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberBrowseHistoryListPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberBrowseHistoryPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberCreatePort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberFrequentItemsPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberInfoListPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberCardGradesPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberTagLibraryPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberTagLibraryPushPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberTagRelationPushPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberListPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberOrderListPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberQueryPort;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.openapi.thirdapi.OpenapiBaseController;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberAssignToSalespersonBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberAssignToSalespersonSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberBasicInfoBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberBasicInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberBrowserHistoryBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberBrowserHistoryListBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberBrowserHistoryListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberBrowserHistorySuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberCardGradesBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberCardGradesSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberCreateBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberFrequentItemsBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberFrequentItemsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberListBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberListFpBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberListFpSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberNotifyBecomeFriendBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberNotifyBecomeFriendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberOrderListBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberOrderListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberQueryBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberQuerySuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberTagRelationPushBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberTagRelationPushSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberTagLibrarySuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberTagLibraryPushBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v1.doc.EcxMemberTagLibraryPushSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** OpenAPI v1 handler scaffold — methods added during migration. */
@Tag(name = "开放接口-会员V1")
@OpenapiResponse
@RestController("openapiV1Member")
@RequestMapping("/api/openapi/internal/v1")
public class MemberController extends OpenapiBaseController {

	private final OpenapiMemberQueryPort memberQueryPort;
	private final OpenapiMemberCreatePort memberCreatePort;
	private final OpenapiMemberBasicInfoPort memberBasicInfoPort;
	private final OpenapiMemberOrderListPort memberOrderListPort;
	private final OpenapiMemberBrowseHistoryListPort memberBrowseHistoryListPort;
	private final OpenapiMemberListPort memberListPort;
	private final OpenapiMemberInfoListPort memberInfoListPort;
	private final OpenapiMemberFrequentItemsPort memberFrequentItemsPort;
	private final OpenapiMemberBrowseHistoryPort memberBrowseHistoryPort;
	private final OpenapiMemberAssignMemberToSalespersonPort assignMemberToSalespersonPort;
	private final OpenapiMemberNotifyBecomeFriendPort notifyBecomeFriendPort;
	private final OpenapiMemberCardGradesPort memberCardGradesPort;
	private final OpenapiMemberTagLibraryPort memberTagLibraryPort;
	private final OpenapiMemberTagLibraryPushPort memberTagLibraryPushPort;
	private final OpenapiMemberTagRelationPushPort memberTagRelationPushPort;

	public MemberController(
			OpenapiMemberQueryPort memberQueryPort,
			OpenapiMemberCreatePort memberCreatePort,
			OpenapiMemberBasicInfoPort memberBasicInfoPort,
			OpenapiMemberOrderListPort memberOrderListPort,
			OpenapiMemberBrowseHistoryListPort memberBrowseHistoryListPort,
			OpenapiMemberListPort memberListPort,
			OpenapiMemberInfoListPort memberInfoListPort,
			OpenapiMemberFrequentItemsPort memberFrequentItemsPort,
			OpenapiMemberBrowseHistoryPort memberBrowseHistoryPort,
			OpenapiMemberAssignMemberToSalespersonPort assignMemberToSalespersonPort,
			OpenapiMemberNotifyBecomeFriendPort notifyBecomeFriendPort,
			OpenapiMemberCardGradesPort memberCardGradesPort,
			OpenapiMemberTagLibraryPort memberTagLibraryPort,
			OpenapiMemberTagLibraryPushPort memberTagLibraryPushPort,
			OpenapiMemberTagRelationPushPort memberTagRelationPushPort) {
		this.memberQueryPort = memberQueryPort;
		this.memberCreatePort = memberCreatePort;
		this.memberBasicInfoPort = memberBasicInfoPort;
		this.memberOrderListPort = memberOrderListPort;
		this.memberBrowseHistoryListPort = memberBrowseHistoryListPort;
		this.memberListPort = memberListPort;
		this.memberInfoListPort = memberInfoListPort;
		this.memberFrequentItemsPort = memberFrequentItemsPort;
		this.memberBrowseHistoryPort = memberBrowseHistoryPort;
		this.assignMemberToSalespersonPort = assignMemberToSalespersonPort;
		this.notifyBecomeFriendPort = notifyBecomeFriendPort;
		this.memberCardGradesPort = memberCardGradesPort;
		this.memberTagLibraryPort = memberTagLibraryPort;
		this.memberTagLibraryPushPort = memberTagLibraryPushPort;
		this.memberTagRelationPushPort = memberTagRelationPushPort;
	}

	@Operation(
			summary = "开放接口会员信息创建",
			description =
					"按签名鉴权租户 company_id 用手机号创建会员（事务内）：手机号加密存储、"
							+ " 分配会员卡号、随机 10 位明文密码、默认等级（存在时），写 members 与 members_info（sex=0）。"
							+ " 不做手机号格式正则校验；重复会员报「当前手机号已经是会员」。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member.create, version=1.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " mobile 双通道：body 含键取原始值（null 不回退 query），否则 query 原样。"
							+ " 副作用：写库插入 members 与 members_info 各一行；无异步/第三方调用。",
			operationId = "ecx.member.create.v1",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；mobile 与 query 同名双通道，body 含键时取原始值"
											+ "（null 视为未提供且不回退 query）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(implementation = EcxMemberCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "member-create",
															summary = "body 通道示例（值取自字段 example）",
															value = "{\"mobile\":\"13800000000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 含 mobile（原样回显）与 uid；"
								+ " 业务失败：status=fail, code=E0001（手机号必填/当前手机号已经是会员/保存数据错误），data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberCreateFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberCreateSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"mobile\":\"13800000000\",\"uid\":5}}"),
									@ExampleObject(
											name = "fail-already-member",
											summary = "手机号已是会员",
											value =
													"{\"status\":\"fail\",\"code\":\"E0001\","
															+ "\"message\":\"当前手机号已经是会员\",\"data\":null}"),
									@ExampleObject(
											name = "fail-missing-mobile",
											summary = "手机号缺失",
											value =
													"{\"status\":\"fail\",\"code\":\"E0001\",\"message\":\"手机号必填\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.create", name = "开放接口会员信息创建")
	public OpenapiEnvelope memberCreate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "手机号；必填非空；不做格式正则校验；已是会员报错（body 同名键优先，原样不 trim）",
							required = true,
							example = "13800000000")
					@RequestParam(name = "mobile", required = false)
					String mobileParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		String mobileOriginal = OpenapiRequestParams.originalString(mobileParam, body, "mobile");
		Map<String, Object> data = memberCreatePort.memberCreate(companyId, mobileOriginal);
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口查询会员信息",
			description =
					"按签名鉴权租户 company_id 查询会员身份（4 键：is_member/mobile/unionid/uid）。"
							+ " mobile PHP-truthy 优先按手机号（解密返回，unionid 查无关联时为布尔 false）；"
							+ " 否则按 unionid（wechat 关联，手机号取 region_mobile 优先否则解密 mobile）。"
							+ " 二选一必填（PHP-empty 视为未提供）；查无会员返回成功信封 is_member=N、"
							+ " mobile/unionid/uid 均为空串（PHP 旧契约，非失败）。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member.query, version=1.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 参数双通道（body 含键优先）；body unionid 须为字符串。只读，无写库/异步/第三方副作用。",
			operationId = "ecx.member.query",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；字段与 query 同名双通道，body 含键时优先；unionid 须为字符串类型",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(implementation = EcxMemberQueryBodyDoc.class),
											examples =
													@ExampleObject(
															name = "member-query",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"mobile\":\"13800000000\",\"unionid\":\"union-test\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 见 EcxMemberQueryDataDoc"
								+ "（查无会员 is_member=N，三键空串）；"
								+ " 校验失败：status=fail, code=E0001（请填写unionid/请填写正确的手机号/"
								+ "unionid或者手机号必填），data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberQueryFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberQuerySuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-member",
											summary = "是会员",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"is_member\":\"Y\",\"mobile\":\"13800000000\","
															+ "\"unionid\":\"union-test\",\"uid\":5}}"),
									@ExampleObject(
											name = "success-not-member",
											summary = "非会员（成功信封，三键空串）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"is_member\":\"N\",\"mobile\":\"\",\"unionid\":\"\",\"uid\":\"\"}}"),
									@ExampleObject(
											name = "success-no-unionid",
											summary = "mobile 分支查无 unionid（unionid 为布尔 false）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"is_member\":\"Y\",\"mobile\":\"13800000000\","
															+ "\"unionid\":false,\"uid\":5}}"),
									@ExampleObject(
											name = "fail-missing-identifier",
											summary = "两个定位参数均未提供",
											value =
													"{\"status\":\"fail\",\"code\":\"E0001\","
															+ "\"message\":\"unionid或者手机号必填\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.query", name = "开放接口查询会员信息")
	public OpenapiEnvelope memberInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "手机号；提供时须匹配 ^1[3-9]\\d{9}$；与 unionid 二选一，PHP-truthy 优先（body 同名键优先）",
							example = "13800000000")
					@RequestParam(name = "mobile", required = false)
					String mobileParam,
			@Parameter(
							description = "微信 unionid（wechat 关联）；body 中须为字符串；查无返回 is_member=N（body 同名键优先）",
							example = "union-test")
					@RequestParam(name = "unionid", required = false)
					String unionidParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		boolean mobilePresent = OpenapiMemberQueryParams.isParamPresent(mobileParam, body, "mobile");
		boolean unionidPresent = OpenapiMemberQueryParams.isParamPresent(unionidParam, body, "unionid");
		String mobileRaw = OpenapiRequestParams.mergeString(mobileParam, body, "mobile");
		String unionidRaw = OpenapiRequestParams.mergeString(unionidParam, body, "unionid");
		boolean mobileTruthy = OpenapiMemberQueryParams.isPhpTruthy(mobileRaw);
		boolean unionidTruthy = OpenapiMemberQueryParams.isPhpTruthy(unionidRaw);
		Map<String, Object> data =
				memberQueryPort.memberInfo(
						companyId,
						mobileParam,
						unionidParam,
						body,
						mobilePresent,
						mobileRaw,
						mobileTruthy,
						unionidPresent,
						unionidRaw,
						unionidTruthy);
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口会员基础信息",
			description =
					"按签名鉴权租户 company_id 查询单个会员基础信息（7 键：user_id/mobile/username/birthday/"
							+ "create_time/gradeInfo/vipgrade）。mobile/username 解密返回；gradeInfo 为会员卡等级"
							+ " 9 键子集（zh-CN 分表覆盖）；vipgrade 为付费会员状态（svip 优先，形态随开通/持有变化）。"
							+ " 定位优先级：mobile 或 external_member_id PHP-truthy 时按其（可联合）查询，"
							+ " 否则按 unionid（wechat 关联）。三选一必填（PHP-empty 视为未提供）。"
							+ " 查无会员返回成功信封且 data=[]（非失败）。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member.basicInfo, version=1.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 参数双通道（body 含键优先）；body 的 unionid/external_member_id 须为字符串类型。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "ecx.member.basicInfo",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；字段与 query 同名双通道，body 含键时优先；"
											+ "unionid/external_member_id 须为字符串类型",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberBasicInfoBodyDoc.class),
											examples =
													@ExampleObject(
															name = "member-basic-info",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"mobile\":\"13800000000\",\"unionid\":\"union-test\","
																			+ "\"external_member_id\":\"5\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 见 EcxMemberBasicInfoDataDoc"
								+ "（查无会员时 data=[]）；"
								+ " 参数校验失败：status=fail, code=E0001（请填写unionid/会员id/请填写正确的手机号/"
								+ "unionid或者手机号或会员id必填），data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberBasicInfoFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberBasicInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（未开通付费会员）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"user_id\":5,\"mobile\":\"13800000000\",\"username\":\"u1\","
															+ "\"birthday\":\"2000-01-02\",\"create_time\":1764115200,"
															+ "\"gradeInfo\":{\"grade_id\":1,\"company_id\":\"100\","
															+ "\"grade_name\":\"普通会员\",\"default_grade\":true,"
															+ "\"background_pic_url\":null,\"promotion_condition\":[],"
															+ "\"privileges\":{},\"description\":null,\"grade_background\":null},"
															+ "\"vipgrade\":{\"is_open\":false,\"is_vip\":false,\"is_had_vip\":false}}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "查无会员（成功信封，data 为空数组）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-missing-identifier",
											summary = "三个定位参数均未提供",
											value =
													"{\"status\":\"fail\",\"code\":\"E0001\","
															+ "\"message\":\"unionid或者手机号或会员id必填\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.basicInfo", name = "开放接口会员基础信息")
	public OpenapiEnvelope basicInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "手机号；提供时须匹配 ^1[3-9]\\d{9}$；与 unionid/external_member_id 三选一（body 同名键优先）",
							example = "13800000000")
					@RequestParam(name = "mobile", required = false)
					String mobileParam,
			@Parameter(
							description = "微信 unionid（wechat 关联定位）；body 中须为字符串；查无关联 data=[]（body 同名键优先）",
							example = "union-test")
					@RequestParam(name = "unionid", required = false)
					String unionidParam,
			@Parameter(
							description = "会员 ID（user_id）；body 中须为字符串；与 mobile 同时提供时联合定位（body 同名键优先）",
							example = "5")
					@RequestParam(name = "external_member_id", required = false)
					String externalMemberIdParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		boolean mobilePresent = OpenapiMemberQueryParams.isParamPresent(mobileParam, body, "mobile");
		boolean unionidPresent = OpenapiMemberQueryParams.isParamPresent(unionidParam, body, "unionid");
		boolean externalMemberIdPresent =
				OpenapiMemberQueryParams.isParamPresent(externalMemberIdParam, body, "external_member_id");
		String mobileRaw = OpenapiRequestParams.mergeString(mobileParam, body, "mobile");
		String unionidRaw = OpenapiRequestParams.mergeString(unionidParam, body, "unionid");
		String externalMemberIdRaw =
				OpenapiRequestParams.mergeString(externalMemberIdParam, body, "external_member_id");
		boolean mobileTruthy = OpenapiMemberQueryParams.isPhpTruthy(mobileRaw);
		boolean externalMemberIdTruthy = OpenapiMemberQueryParams.isPhpTruthy(externalMemberIdRaw);
		Object data =
				memberBasicInfoPort.basicInfo(
						companyId,
						mobileParam,
						unionidParam,
						externalMemberIdParam,
						body,
						mobilePresent,
						mobileRaw,
						mobileTruthy,
						externalMemberIdPresent,
						externalMemberIdRaw,
						externalMemberIdTruthy,
						unionidPresent,
						unionidRaw);
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口会员订单列表",
			description =
					"按签名鉴权租户 company_id 查询会员订单分页：固定过滤 order_type=normal 且"
							+ " order_status 不为 NOTPAY/CANCEL，可选 order_class 筛选，create_time 倒序。"
							+ " data 含 pager（count/page_no/page_size/total_amount 按 user_id 分组映射）、list"
							+ "（每单裁剪 11 键，items 仅首条订单行 12 键）、total_count、total_amount（分）、"
							+ " avg_amount（分，向下取整）。pay_time 实为订单 create_time 格式化（PHP 旧契约）。"
							+ " 定位优先级：external_member_id PHP-truthy 直接作为 user_id（跳过其余校验）；"
							+ " 否则 mobile（优先）/unionid 二选一，查无会员报「会员信息获取失败」。"
							+ " 分页：page 缺省 1、page_size 缺省 10，非整数回退默认。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member.orderList, version=1.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 参数双通道（body 含键优先）；body unionid 须为字符串。只读，无写库/异步/第三方副作用。",
			operationId = "ecx.member.orderList",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；字段与 query 同名双通道，body 含键时优先；unionid 须为字符串类型",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberOrderListBodyDoc.class),
											examples =
													@ExampleObject(
															name = "member-order-list",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"mobile\":\"13800000000\",\"unionid\":\"union-test\","
																			+ "\"external_member_id\":\"5\",\"page\":\"1\","
																			+ "\"page_size\":\"10\",\"order_class\":\"normal\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 见 EcxMemberOrderListDataDoc"
								+ "（无订单时 count=0、list=[]、total_amount/avg_amount=0）；"
								+ " 业务失败：status=fail, code=E0001（请填写unionid/请填写正确的手机号/"
								+ "unionid或者手机号必填/会员信息获取失败），data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberOrderListFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberOrderListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"pager\":{\"count\":1,\"page_no\":1,\"page_size\":10,"
															+ "\"total_amount\":{\"5\":9900}},\"list\":[{\"order_id\":10001,"
															+ "\"order_status\":\"DONE\",\"order_status_msg\":\"已完成\","
															+ "\"order_status_des\":null,\"pay_status\":\"PAYED\","
															+ "\"total_fee\":\"9900\",\"user_id\":5,"
															+ "\"pay_time\":\"2026-11-26 12:00:00\",\"buy_num\":1,"
															+ "\"gift\":\"normal\",\"items\":[{\"id\":20001,\"order_id\":10001,"
															+ "\"user_id\":5,\"item_id\":1001,\"item_bn\":\"A1\","
															+ "\"item_name\":\"示例商品\",\"pic\":\"https://example.test/key.jpg\","
															+ "\"num\":1,\"price\":9900,\"item_fee\":9900,"
															+ "\"order_item_type\":\"normal\",\"item_spec\":\"红\"}]}],"
															+ "\"total_count\":1,\"total_amount\":9900,\"avg_amount\":9900}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无订单",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"pager\":{\"count\":0,\"page_no\":1,\"page_size\":10,"
															+ "\"total_amount\":{}},\"list\":[],\"total_count\":0,"
															+ "\"total_amount\":0,\"avg_amount\":0}}"),
									@ExampleObject(
											name = "fail-member-not-found",
											summary = "查无会员",
											value =
													"{\"status\":\"fail\",\"code\":\"E0001\","
															+ "\"message\":\"会员信息获取失败\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.orderList", name = "开放接口会员订单列表")
	public OpenapiEnvelope getMemberOrderLists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "手机号；提供时须匹配 ^1[3-9]\\d{9}$；与 unionid 二选一（body 同名键优先）",
							example = "13800000000")
					@RequestParam(name = "mobile", required = false)
					String mobileParam,
			@Parameter(
							description = "微信 unionid（wechat 关联）；body 中须为字符串（body 同名键优先）",
							example = "union-test")
					@RequestParam(name = "unionid", required = false)
					String unionidParam,
			@Parameter(
							description = "会员 ID（user_id）；PHP-truthy 时最高优先，直接按其查询（跳过其余校验）（body 同名键优先）",
							example = "5")
					@RequestParam(name = "external_member_id", required = false)
					String externalMemberIdParam,
			@Parameter(description = "页码，从 1 起；非整数/缺省按 1（body 同名键优先）", example = "1")
					@RequestParam(name = "page", required = false)
					String pageParam,
			@Parameter(description = "每页条数；非整数/缺省按 10（body 同名键优先）", example = "10")
					@RequestParam(name = "page_size", required = false)
					String pageSizeParam,
			@Parameter(
							description =
									"订单种类：normal/groups/community/bargain/seckill/shopguide/pointsmall/excard；"
											+ "空/\"0\" 不过滤（body 同名键优先）",
							example = "normal")
					@RequestParam(name = "order_class", required = false)
					String orderClassParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		boolean mobilePresent = OpenapiMemberQueryParams.isParamPresent(mobileParam, body, "mobile");
		boolean unionidPresent = OpenapiMemberQueryParams.isParamPresent(unionidParam, body, "unionid");
		boolean externalMemberIdPresent =
				OpenapiMemberQueryParams.isParamPresent(externalMemberIdParam, body, "external_member_id");
		String mobileRaw = OpenapiRequestParams.mergeString(mobileParam, body, "mobile");
		String unionidRaw = OpenapiRequestParams.mergeString(unionidParam, body, "unionid");
		String externalMemberIdRaw =
				OpenapiRequestParams.mergeString(externalMemberIdParam, body, "external_member_id");
		String orderClassRaw = OpenapiRequestParams.mergeString(orderClassParam, body, "order_class");
		boolean mobileTruthy = OpenapiMemberQueryParams.isPhpTruthy(mobileRaw);
		boolean externalMemberIdTruthy = OpenapiMemberQueryParams.isPhpTruthy(externalMemberIdRaw);
		int page = OpenapiMemberOrderListParams.resolvePage(pageParam, body);
		int pageSize = OpenapiMemberOrderListParams.resolvePageSize(pageSizeParam, body);
		String orderClassForService =
				OpenapiMemberQueryParams.isPhpTruthy(orderClassRaw) ? orderClassRaw : null;
		Map<String, Object> data =
				memberOrderListPort.getMemberOrderLists(
						companyId,
						mobileParam,
						unionidParam,
						externalMemberIdParam,
						orderClassParam,
						body,
						mobilePresent,
						mobileRaw,
						mobileTruthy,
						externalMemberIdPresent,
						externalMemberIdRaw,
						externalMemberIdTruthy,
						unionidPresent,
						unionidRaw,
						orderClassForService,
						page,
						pageSize);
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口获取会员卡等级列表",
			description =
					"按签名鉴权租户 company_id 返回全部会员卡等级精简列表（data 为数组，每项仅"
							+ " grade_id（字符串）与 grade_name），grade_name 按 country_code 语言分表覆盖。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member.cardGrades, version=1.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " country_code 双通道：body 含键时以 body 为准（null/空白不回退 query），否则读 query；"
							+ " 均缺省 zh-CN。查询异常返回 E9999 且 data=[]。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "ecx.member.cardGrades",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；仅读取 country_code。含该键时优先于 query"
											+ "（值为 null/空白视为未提供且不回退 query，最终默认 zh-CN）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberCardGradesBodyDoc.class),
											examples =
													@ExampleObject(
															name = "member-card-grades",
															summary = "body 通道示例",
															value = "{\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 为数组（每项 grade_id/grade_name，"
								+ " 无等级时 []）；"
								+ " 查询异常：status=fail, code=E9999, message=获取会员卡等级列表失败：{异常信息}, data=[]；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberCardGradesFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberCardGradesSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":[{\"grade_id\":\"1\",\"grade_name\":\"普通会员\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无等级配置",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-system-error",
											summary = "查询异常（E9999，data 为空数组）",
											value =
													"{\"status\":\"fail\",\"code\":\"E9999\","
															+ "\"message\":\"获取会员卡等级列表失败：数据库连接失败\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.cardGrades", name = "开放接口获取会员卡等级列表")
	public OpenapiEnvelope getMemberCardGrades(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description =
									"语言/国家码，默认 zh-CN；body 含 country_code 键时以 body 为准，"
											+ " body 无该键时才使用本 query 参数",
							example = "zh-CN")
					@RequestParam(name = "country_code", required = false)
					String countryCodeParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		String lang = OpenapiPaginationParams.mergeCountryCode(countryCodeParam, body);
		if (lang == null) {
			lang = "zh-CN";
		}
		List<Map<String, Object>> data =
				memberCardGradesPort.getCompanyGradeSimpleList(companyId, lang);
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口获取标签库",
			description =
					"按签名鉴权租户 company_id 返回本地会员标签库（data 为标签组数组，组内 taglist 11 键/标签）。"
							+ " 仅返回本地标签组与标签（wechat_group_id/wechat_tag_id 为 null 或空的行，企微同步的排除）；"
							+ " 未分组标签归入虚拟组 group_id=0「未分组」；self_tag_count 为实时联表 COUNT 有效会员数。"
							+ " 无入参。鉴权面 openapi sign：公网经 /api/openapi/{method}"
							+ "（method=ecx.member.tagLibrary, version=1.0）签名校验后转发；"
							+ " 直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 只读，无写库/异步/第三方副作用；无业务校验失败分支。",
			operationId = "ecx.member.tagLibrary")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 为标签组数组"
								+ "（组 6 键 + taglist 标签 11 键，见 EcxMemberTagLibraryGroupDoc；无数据时 []）；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberTagLibraryFailEnvelopeDoc。"
								+ " 本接口无业务校验失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberTagLibrarySuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（含虚拟未分组组）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":[{\"group_id\":0,\"group_name\":\"未分组\","
															+ "\"description\":\"未分配到任何标签组的标签\",\"created\":\"\","
															+ "\"updated\":\"\",\"taglist\":[{\"tag_id\":20,\"tag_name\":\"t1\","
															+ "\"description\":\"\",\"tag_color\":\"#ff1939\","
															+ "\"font_color\":\"#ffffff\",\"tag_icon\":\"\","
															+ "\"tag_status\":\"online\",\"source\":\"self\","
															+ "\"self_tag_count\":3,\"created\":\"2026-11-26 12:00:00\","
															+ "\"updated\":\"2026-11-26 12:00:00\"}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无本地标签",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.tagLibrary", name = "开放接口获取标签库")
	public OpenapiEnvelope tagLibrary(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requireCompanyId(request);
		List<Map<String, Object>> data = memberTagLibraryPort.tagLibrary(companyId);
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口推送标签库",
			description =
					"企微标签库全量同步：按签名鉴权租户 company_id 逐组 upsert（事务内）。"
							+ " 组按 wechat_group_id 命中更新否则新建（group_name PHP-empty 计 fail_count 跳过）；"
							+ " 标签按 wechat_tag_id 命中更新否则新建（tag_name PHP-empty 跳过），"
							+ " 缺省 tag_color=#3e7bff、source=wechat；组内清理未包含的旧关系。"
							+ " 推送后删除本次未包含的企微来源组/标签（wechat_group_id/wechat_tag_id 非空且不在推送集），"
							+ " 连带删除组关系与会员打标关系（deleted_groups/deleted_tags）。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}"
							+ "（method=ecx.member.tagLibrary.push, version=1.0）签名校验后转发；"
							+ " 直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " tag_library 仅 body 通道，须非空对象数组（否则 E1001 data=[]）；系统异常 E9999 data=[]。"
							+ " 副作用：写库 upsert members_tags/members_tag_group 及关系表，删除多余企微组/标签"
							+ "（含 members_rel_tags）；无异步/第三方调用。",
			operationId = "ecx.member.tagLibrary.push",
			requestBody =
					@RequestBody(
							description =
									"JSON body；tag_library 数组仅经 body 提供，须非空且元素为对象。"
											+ " 组/标签字段与缺省值见 schema",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberTagLibraryPushBodyDoc.class),
											examples =
													@ExampleObject(
															name = "tag-library-push",
															summary = "body 示例（取自 schema example）",
															value =
																	"{\"tag_library\":[{\"group_name\":\"t1\",\"description\":\"\","
																			+ "\"wechat_group_id\":\"wx-1\",\"taglist\":[{\"tag_name\":\"t1\","
																			+ "\"wechat_tag_id\":\"wx-1\",\"tag_color\":\"#3e7bff\","
																			+ "\"font_color\":\"#ffffff\",\"tag_status\":\"online\","
																			+ "\"source\":\"wechat\"}]}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 为 8 键统计"
								+ "（success/fail/created/updated/deleted 组与标签，组级失败计入 fail_count）；"
								+ " 入参非法：status=fail, code=E1001 标签库数据不能为空，data=[]；"
								+ " 系统异常：status=fail, code=E9999 标签库推送失败：{异常信息}，data=[]；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。"
								+ " 见 EcxMemberTagLibraryPushFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberTagLibraryPushSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "推送成功",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"success_count\":1,\"fail_count\":0,"
															+ "\"created_groups\":1,\"updated_groups\":0,"
															+ "\"created_tags\":1,\"updated_tags\":0,"
															+ "\"deleted_groups\":0,\"deleted_tags\":0}}"),
									@ExampleObject(
											name = "fail-empty-library",
											summary = "tag_library 缺失/空/非对象数组（data 为空数组）",
											value =
													"{\"status\":\"fail\",\"code\":\"E1001\","
															+ "\"message\":\"标签库数据不能为空\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-system",
											summary = "系统异常（E9999，data 为空数组）",
											value =
													"{\"status\":\"fail\",\"code\":\"E9999\","
															+ "\"message\":\"标签库推送失败：数据库连接失败\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.tagLibrary.push", name = "开放接口推送标签库")
	public OpenapiEnvelope tagLibraryPush(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		Object tagLibraryRaw = body != null ? body.get("tag_library") : null;
		if (OpenapiTagLibraryPushParams.isInvalidTagLibrary(tagLibraryRaw)) {
			return OpenapiEnvelope.fail("E1001", "标签库数据不能为空", List.of());
		}
		List<Map<String, Object>> tagLibrary = OpenapiTagLibraryPushParams.resolveTagLibrary(body);
		Map<String, Object> data = memberTagLibraryPushPort.pushTagLibrary(companyId, tagLibrary);
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口推送会员标签关系",
			description =
					"按签名鉴权租户 company_id 批量写入会员标签关系（整体替换语义）。两种模式："
							+ " relations 非空数组 → 正常模式：按 user_id 分组（PHP-empty 行跳过），"
							+ " 每组定位会员（user_id 优先，mobile 兜底），标签按 wechat_tag_id 优先否则 tag_id 匹配，"
							+ " 事务内先删后插（保留系统标签，维护 self_tag_count），行级失败计入 fail_count 不中断；"
							+ " relations 缺失/空/非数组且 action=clear → 清空模式：须 user_id（否则 E1001），"
							+ " 删除该会员全部非系统标签关系。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}"
							+ "（method=ecx.member.tag.relation.push, version=1.0）签名校验后转发；"
							+ " 直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " action/user_id/mobile 双通道（body 含键优先）；relations 仅 body 通道。"
							+ " 失败：E1001（入参/未找到会员）、E9999（系统异常），data=[]。"
							+ " 副作用：写库删除/插入 members_rel_tags 并更新 members_tags.self_tag_count；"
							+ " 不回推导购平台；无异步/第三方调用。",
			operationId = "ecx.member.tag.relation.push",
			requestBody =
					@RequestBody(
							description =
									"JSON body；relations 数组仅经 body 提供；action/user_id/mobile 与 query 同名双通道，"
											+ "body 含键时优先。行字段与两种模式语义见 schema",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberTagRelationPushBodyDoc.class),
											examples =
													@ExampleObject(
															name = "tag-relation-push",
															summary = "body 示例（取自 schema example）",
															value =
																	"{\"relations\":[{\"user_id\":\"10\",\"mobile\":\"13900000001\","
																			+ "\"tag_id\":\"20\",\"wechat_tag_id\":\"wx-1\"}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 为 4 键统计"
								+ "（success_count/fail_count/processed_members/processed_tags；行级失败计入 fail_count）；"
								+ " 业务失败：status=fail（E1001 清空模式需要提供 user_id/标签关系数据不能为空/未找到会员；"
								+ "E9999 标签关系推送失败：{异常信息}/清空会员标签失败：{异常信息}），data=[]；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。"
								+ " 见 EcxMemberTagRelationPushFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberTagRelationPushSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-normal",
											summary = "正常模式推送成功",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"success_count\":1,\"fail_count\":0,"
															+ "\"processed_members\":1,\"processed_tags\":1}}"),
									@ExampleObject(
											name = "success-clear",
											summary = "清空模式成功（固定统计）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"success_count\":1,\"fail_count\":0,"
															+ "\"processed_members\":1,\"processed_tags\":0}}"),
									@ExampleObject(
											name = "fail-empty-relations",
											summary = "relations 缺失/空且非 clear（data 为空数组）",
											value =
													"{\"status\":\"fail\",\"code\":\"E1001\","
															+ "\"message\":\"标签关系数据不能为空\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.tag.relation.push", name = "开放接口推送会员标签关系")
	public OpenapiEnvelope tagRelationPush(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "动作；\"clear\" 且 relations 缺失/空/非数组时进入清空模式（body 同名键优先）",
							example = "clear")
					@RequestParam(name = "action", required = false)
					String actionParam,
			@Parameter(
							description = "会员 ID（清空模式必填，PHP-truthy；缺失报 E1001）（body 同名键优先）",
							example = "10")
					@RequestParam(name = "user_id", required = false)
					String userIdParam,
			@Parameter(description = "手机号（清空模式 user_id 查无会员时兜底定位）（body 同名键优先）", example = "13900000001")
					@RequestParam(name = "mobile", required = false)
					String mobileParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		Object relationsRaw = body != null ? body.get("relations") : null;
		String action = OpenapiTagRelationPushParams.mergeAction(actionParam, body);

		if (OpenapiTagRelationPushParams.isClearMode(action, relationsRaw)) {
			if (OpenapiTagRelationPushParams.isClearModeUserIdMissing(userIdParam, body)) {
				return OpenapiEnvelope.fail("E1001", "清空模式需要提供 user_id", List.of());
			}
			String userId = OpenapiTagRelationPushParams.mergeUserId(userIdParam, body);
			String mobile = OpenapiTagRelationPushParams.mergeMobile(mobileParam, body);
			Map<String, Object> data =
					memberTagRelationPushPort.pushTagRelations(
							companyId, action, userId, mobile, List.of());
			return new OpenapiEnvelope("success", "E0000", "操作成功", data);
		}

		if (OpenapiTagRelationPushParams.isRelationsEmptyOrNotArray(relationsRaw)) {
			return OpenapiEnvelope.fail("E1001", "标签关系数据不能为空", List.of());
		}
		List<Map<String, Object>> relations = OpenapiTagRelationPushParams.resolveRelations(body);
		Map<String, Object> data =
				memberTagRelationPushPort.pushTagRelations(companyId, action, null, null, relations);
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口会员常购清单",
			description =
					"按签名鉴权租户 company_id 统计会员时间段内已支付订单的商品聚合（buy_num=订单行数 COUNT、"
							+ " sales_num=SUM(num)），关联商品行（item_name 默认语言覆盖、price 分转元、pic 首图），"
							+ " 按 item_id 倒序输出 list 与 count（返回条数）。"
							+ " 定位优先级：mobile > external_member_id > unionid（均 PHP-truthy 判断），查无会员报「参数无效」。"
							+ " timeRange 必填：0 近一年 / 1 近半年 / 2 近三个月；其他值返回 status=fail 且 code=E0000"
							+ "「时间段值无效」（PHP 旧契约）。聚合结果 Redis 缓存 1 小时。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member.frequentItems, version=1.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 参数双通道（body 含键优先）；body unionid/timeRange 须为字符串。"
							+ " 副作用：写 Redis 聚合缓存（1 小时 TTL）；无写库/异步/第三方调用。",
			operationId = "ecx.member.frequentItems",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；字段与 query 同名双通道，body 含键时优先；"
											+ "unionid/timeRange 须为字符串类型",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberFrequentItemsBodyDoc.class),
											examples =
													@ExampleObject(
															name = "member-frequent-items",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"mobile\":\"13800000000\",\"unionid\":\"union-test\","
																			+ "\"external_member_id\":\"5\",\"timeRange\":\"2\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 含 list（5 字段/条）与 count"
								+ "（无购买记录时 count=0、list=[]）；"
								+ " 校验失败：status=fail, code=E0001（请填写unionid/请填写正确的手机号/请填写时间段/"
								+ "unionid或者手机号必填/参数无效），data=null；"
								+ " 时间段值无效：status=fail 且 code=E0000，data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberFrequentItemsFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberFrequentItemsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"list\":[{\"item_name\":\"示例商品\",\"price\":\"99.00\","
															+ "\"buy_num\":3,\"pic\":\"https://example.test/key.jpg\","
															+ "\"sales_num\":6}],\"count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无购买记录",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-bad-time-range",
											summary = "时间段值无效（PHP 旧契约：code=E0000 但 status=fail）",
											value =
													"{\"status\":\"fail\",\"code\":\"E0000\",\"message\":\"时间段值无效\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.frequentItems", name = "开放接口会员常购清单")
	public OpenapiEnvelope frequentItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "手机号；提供时须匹配 ^1[3-9]\\d{9}$；定位最高优先（body 同名键优先）",
							example = "13800000000")
					@RequestParam(name = "mobile", required = false)
					String mobileParam,
			@Parameter(
							description = "微信 unionid（wechat 关联）；body 中须为字符串；定位最低优先（body 同名键优先）",
							example = "union-test")
					@RequestParam(name = "unionid", required = false)
					String unionidParam,
			@Parameter(description = "会员 ID（user_id）；mobile 未提供时其次优先（body 同名键优先）", example = "5")
					@RequestParam(name = "external_member_id", required = false)
					String externalMemberIdParam,
			@Parameter(
							description = "统计时间段；必填：0 近一年 / 1 近半年 / 2 近三个月；其他值报时间段值无效（body 同名键优先）",
							required = true,
							schema = @Schema(allowableValues = {"0", "1", "2"}),
							example = "2")
					@RequestParam(name = "timeRange", required = false)
					String timeRangeParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		boolean mobilePresent = OpenapiMemberQueryParams.isParamPresent(mobileParam, body, "mobile");
		boolean unionidPresent = OpenapiMemberQueryParams.isParamPresent(unionidParam, body, "unionid");
		boolean externalMemberIdPresent =
				OpenapiMemberQueryParams.isParamPresent(externalMemberIdParam, body, "external_member_id");
		boolean timeRangePresent = OpenapiMemberQueryParams.isParamPresent(timeRangeParam, body, "timeRange");
		String mobileRaw = OpenapiRequestParams.mergeString(mobileParam, body, "mobile");
		String unionidRaw = OpenapiRequestParams.mergeString(unionidParam, body, "unionid");
		String externalMemberIdRaw =
				OpenapiRequestParams.mergeString(externalMemberIdParam, body, "external_member_id");
		String timeRangeRaw = OpenapiRequestParams.mergeString(timeRangeParam, body, "timeRange");
		boolean mobileTruthy = OpenapiMemberQueryParams.isPhpTruthy(mobileRaw);
		boolean externalMemberIdTruthy = OpenapiMemberQueryParams.isPhpTruthy(externalMemberIdRaw);
		Map<String, Object> data =
				memberFrequentItemsPort.frequentItems(
						companyId,
						mobileParam,
						unionidParam,
						externalMemberIdParam,
						timeRangeParam,
						body,
						mobilePresent,
						mobileRaw,
						mobileTruthy,
						externalMemberIdPresent,
						externalMemberIdRaw,
						externalMemberIdTruthy,
						unionidPresent,
						unionidRaw,
						timeRangePresent,
						timeRangeRaw);
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口会员浏览足迹",
			description =
					"按签名鉴权租户 company_id 查询会员商品浏览足迹：按 updated 倒序取页后关联商品行"
							+ "（item_name 默认语言分表覆盖，price 分转元两位小数，pic 取首图），"
							+ " 输出 list（updated 倒序）与 count（本页条数，非总数）。"
							+ " 定位：mobile PHP-truthy 优先按手机号，否则 unionid（wechat 关联）；二选一必填；"
							+ " 查无会员报「参数无效」。"
							+ " 分页：page PHP-falsy 时固定 page=1/page_size=10；page 有效且 page_size 键存在才按其分页，"
							+ " page_size 非整数/≤0 返回全部足迹。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member.browserHistory, version=1.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 参数双通道（body 含键优先）；body unionid 须为字符串。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "ecx.member.browserHistory",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；字段与 query 同名双通道，body 含键时优先；unionid 须为字符串类型",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberBrowserHistoryBodyDoc.class),
											examples =
													@ExampleObject(
															name = "member-browser-history",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"mobile\":\"13800000000\",\"unionid\":\"union-test\","
																			+ "\"page\":\"1\",\"page_size\":\"10\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 含 list（5 字段/条）与 count"
								+ "（无足迹时 count=0、list=[]）；"
								+ " 业务失败：status=fail, code=E0001（请填写unionid/请填写正确的手机号/"
								+ "unionid或者手机号必填/参数无效），data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberBrowserHistoryFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberBrowserHistorySuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"list\":[{\"item_id\":1001,\"item_name\":\"示例商品\","
															+ "\"price\":\"99.00\",\"updated\":1764115200,"
															+ "\"pic\":\"https://example.test/key.jpg\"}],\"count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无足迹",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-member-not-found",
											summary = "查无会员（参数无效）",
											value =
													"{\"status\":\"fail\",\"code\":\"E0001\",\"message\":\"参数无效\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.browserHistory", name = "开放接口会员浏览足迹")
	public OpenapiEnvelope browseHistory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "手机号；提供时须匹配 ^1[3-9]\\d{9}$；与 unionid 二选一（body 同名键优先）",
							example = "13800000000")
					@RequestParam(name = "mobile", required = false)
					String mobileParam,
			@Parameter(
							description = "微信 unionid（wechat 关联）；body 中须为字符串；查无关联报参数无效（body 同名键优先）",
							example = "union-test")
					@RequestParam(name = "unionid", required = false)
					String unionidParam,
			@Parameter(
							description = "页码，从 1 起；空/\"0\" 时整体回退 page=1/page_size=10（body 同名键优先）",
							example = "1")
					@RequestParam(name = "page", required = false)
					String pageParam,
			@Parameter(
							description = "每页条数；仅 page 有效且本键存在时生效；非整数/≤0 返回全部（body 同名键优先）",
							example = "10")
					@RequestParam(name = "page_size", required = false)
					String pageSizeParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		boolean mobilePresent = OpenapiMemberQueryParams.isParamPresent(mobileParam, body, "mobile");
		boolean unionidPresent = OpenapiMemberQueryParams.isParamPresent(unionidParam, body, "unionid");
		String mobileRaw = OpenapiRequestParams.mergeString(mobileParam, body, "mobile");
		String unionidRaw = OpenapiRequestParams.mergeString(unionidParam, body, "unionid");
		boolean mobileTruthy = OpenapiMemberQueryParams.isPhpTruthy(mobileRaw);
		OpenapiMemberBrowseHistoryParams.BrowseHistoryPagination pagination =
				OpenapiMemberBrowseHistoryParams.resolveBrowseHistoryPagination(
						pageParam, pageSizeParam, body);
		Map<String, Object> data =
				memberBrowseHistoryPort.browseHistory(
						companyId,
						mobileParam,
						unionidParam,
						body,
						mobilePresent,
						mobileRaw,
						mobileTruthy,
						unionidPresent,
						unionidRaw,
						pagination.page(),
						pagination.pageSize());
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口会员浏览足迹列表",
			description =
					"按签名鉴权租户 company_id 分页查询会员浏览足迹原始记录：total_count 为总数，"
							+ " list 每行含 history_id/company_id/user_id/item_id/created/updated/create_time"
							+ " 与 itemData（商品 5 键子集：item_id/item_bn/item_name/pics/price，price 为分未转元；"
							+ " 商品缺失时 itemData=[]），按 updated 倒序。"
							+ " 定位优先级：external_member_id PHP-truthy 时直接作为 user_id（跳过其余校验与会员存在性检查）；"
							+ " 否则 mobile（优先）/unionid 二选一，查无会员报「会员信息获取失败」。"
							+ " 分页：page 缺省 1、page_size 缺省 10，非整数回退默认。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}"
							+ "（method=ecx.member.browserHistoryList, version=1.0）签名校验后转发；"
							+ " 直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 参数双通道（body 含键优先）；body unionid 须为字符串。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "ecx.member.browserHistoryList",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；字段与 query 同名双通道，body 含键时优先；unionid 须为字符串类型",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberBrowserHistoryListBodyDoc.class),
											examples =
													@ExampleObject(
															name = "member-browser-history-list",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"mobile\":\"13800000000\",\"unionid\":\"union-test\","
																			+ "\"external_member_id\":\"5\",\"page\":\"1\","
																			+ "\"page_size\":\"10\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 含 total_count 与 list"
								+ "（行 8 键含 itemData 5 键子集）；"
								+ " 业务失败：status=fail, code=E0001（请填写unionid/请填写正确的手机号/"
								+ "unionid或者手机号必填/会员信息获取失败），data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。"
								+ " 见 EcxMemberBrowserHistoryListFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberBrowserHistoryListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"total_count\":1,\"list\":[{\"history_id\":9,"
															+ "\"company_id\":100,\"user_id\":5,\"item_id\":1001,"
															+ "\"created\":1764115200,\"updated\":1764115200,"
															+ "\"create_time\":\"2026-11-26 12:00:00\","
															+ "\"itemData\":{\"item_id\":1001,\"item_bn\":\"A1\","
															+ "\"item_name\":\"示例商品\","
															+ "\"pics\":[\"https://example.test/key.jpg\"],\"price\":9900}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无足迹",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-member-not-found",
											summary = "查无会员",
											value =
													"{\"status\":\"fail\",\"code\":\"E0001\","
															+ "\"message\":\"会员信息获取失败\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.browserHistoryList", name = "开放接口会员浏览足迹列表")
	public OpenapiEnvelope geMembertBrowseList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "手机号；提供时须匹配 ^1[3-9]\\d{9}$；与 unionid 二选一（body 同名键优先）",
							example = "13800000000")
					@RequestParam(name = "mobile", required = false)
					String mobileParam,
			@Parameter(
							description = "微信 unionid（wechat 关联）；body 中须为字符串（body 同名键优先）",
							example = "union-test")
					@RequestParam(name = "unionid", required = false)
					String unionidParam,
			@Parameter(
							description = "会员 ID（user_id）；PHP-truthy 时最高优先，直接按其查询（跳过其余校验）（body 同名键优先）",
							example = "5")
					@RequestParam(name = "external_member_id", required = false)
					String externalMemberIdParam,
			@Parameter(description = "页码，从 1 起；非整数/缺省按 1（body 同名键优先）", example = "1")
					@RequestParam(name = "page", required = false)
					String pageParam,
			@Parameter(description = "每页条数；非整数/缺省按 10（body 同名键优先）", example = "10")
					@RequestParam(name = "page_size", required = false)
					String pageSizeParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		boolean mobilePresent = OpenapiMemberQueryParams.isParamPresent(mobileParam, body, "mobile");
		boolean unionidPresent = OpenapiMemberQueryParams.isParamPresent(unionidParam, body, "unionid");
		boolean externalMemberIdPresent =
				OpenapiMemberQueryParams.isParamPresent(externalMemberIdParam, body, "external_member_id");
		String mobileRaw = OpenapiRequestParams.mergeString(mobileParam, body, "mobile");
		String unionidRaw = OpenapiRequestParams.mergeString(unionidParam, body, "unionid");
		String externalMemberIdRaw =
				OpenapiRequestParams.mergeString(externalMemberIdParam, body, "external_member_id");
		boolean mobileTruthy = OpenapiMemberQueryParams.isPhpTruthy(mobileRaw);
		boolean externalMemberIdTruthy = OpenapiMemberQueryParams.isPhpTruthy(externalMemberIdRaw);
		int page = OpenapiMemberOrderListParams.resolvePage(pageParam, body);
		int pageSize = OpenapiMemberOrderListParams.resolvePageSize(pageSizeParam, body);
		Map<String, Object> data =
				memberBrowseHistoryListPort.geMembertBrowseList(
						companyId,
						mobileParam,
						unionidParam,
						externalMemberIdParam,
						body,
						mobilePresent,
						mobileRaw,
						mobileTruthy,
						externalMemberIdPresent,
						externalMemberIdRaw,
						externalMemberIdTruthy,
						unionidPresent,
						unionidRaw,
						page,
						pageSize);
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口会员基础信息列表",
			description =
					"按签名鉴权租户 company_id 与 unionid（逗号分隔多个，wechat 关联）批量查询会员资料："
							+ " data.count 为匹配总数，data.list 按 user_id 倒序固定取前 100 条（不随入参翻页），"
							+ " 每行含资料 19 键 + total_amount（累计消费分）+ unionid + 条件性最近浏览 4 键"
							+ "（browse_count/browse_time/browse_item_name/browse_item_id，仅有足迹时）。"
							+ " page/page_size 仅作用于 unionid 关联分页：page PHP-falsy 固定 (1,10)；"
							+ " page_size 非整数/≤0 关联不分页。"
							+ " unionid 键必填（缺失 E0001「unionid必填」；值非字符串非数字 E0001「请填写unionid」）；"
							+ " 值为空/无匹配返回成功信封且 data=[]。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member.list, version=1.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 参数双通道（body 含键优先）。只读，无写库/异步/第三方副作用。",
			operationId = "ecx.member.list.v1",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；字段与 query 同名双通道，body 含键时优先；"
											+ "unionid 值须为字符串或数字类型",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(implementation = EcxMemberListBodyDoc.class),
											examples =
													@ExampleObject(
															name = "member-list",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"unionid\":\"union-test\",\"page\":\"1\","
																			+ "\"page_size\":\"10\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 含 count 与 list"
								+ "（行字段见 EcxMemberListDataDoc；unionid 空/无匹配时 data=[]）；"
								+ " 校验失败：status=fail, code=E0001（unionid必填/请填写unionid），data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberListFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（字段节选，完整字段见 schema）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"count\":1,\"list\":[{\"user_id\":5,\"company_id\":100,"
															+ "\"username\":\"u1\",\"name\":null,\"avatar\":null,\"sex\":0,"
															+ "\"birthday\":\"2000-01-02\",\"address\":null,\"email\":null,"
															+ "\"industry\":null,\"income\":null,\"edu_background\":null,"
															+ "\"habbit\":[],\"created\":1764115200,\"updated\":1764115200,"
															+ "\"have_consume\":false,\"other_params\":\"[]\","
															+ "\"dm_member_id\":null,\"dm_card_no\":null,\"total_amount\":9900,"
															+ "\"unionid\":\"union-test\",\"browse_count\":3,"
															+ "\"browse_time\":\"2026-11-26 12:00:00\","
															+ "\"browse_item_name\":\"示例商品\",\"browse_item_id\":1001}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "unionid 空或无匹配（data 为空数组）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-missing-unionid",
											summary = "unionid 键缺失",
											value =
													"{\"status\":\"fail\",\"code\":\"E0001\",\"message\":\"unionid必填\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.list", name = "开放接口会员基础信息列表")
	public OpenapiEnvelope memberInfoList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description =
									"微信 unionid，逗号分隔多个；键必填（缺失报错）；值须为字符串或数字；空值返回 data=[]（body 同名键优先）",
							required = true,
							example = "union-test")
					@RequestParam(name = "unionid", required = false)
					String unionidParam,
			@Parameter(
							description = "页码（关联分页），从 1 起；空/\"0\" 时整体回退 page=1/page_size=10（body 同名键优先）",
							example = "1")
					@RequestParam(name = "page", required = false)
					String pageParam,
			@Parameter(
							description = "每页条数（关联分页）；仅 page 有效且本键存在时生效；非整数/≤0 关联不分页（body 同名键优先）",
							example = "10")
					@RequestParam(name = "page_size", required = false)
					String pageSizeParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		boolean unionidPresent = OpenapiMemberQueryParams.isParamPresent(unionidParam, body, "unionid");
		String unionidRaw = OpenapiRequestParams.mergeString(unionidParam, body, "unionid");
		OpenapiMemberInfoListParams.AssociationsPagination pagination =
				OpenapiMemberInfoListParams.resolveAssociationsPagination(pageParam, pageSizeParam, body);
		Object data =
				memberInfoListPort.memberInfoList(
						companyId,
						unionidParam,
						body,
						unionidPresent,
						unionidRaw,
						pagination.page(),
						pagination.pageSize());
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口分配客户回调通知",
			description =
					"企微分配客户回调：按签名鉴权租户 company_id 与 unionid（members_associations，user_type=wechat）"
							+ " 定位会员，将其归属导购更新为 employee_number（members.fp_salesperson，has_fp=true）。"
							+ " 幂等：已分配相同导购且 has_fp=true 时不重复写库，直接返回成功。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}"
							+ "（method=ecx.member.assignMemberToSalesperson, version=1.0）签名校验后转发；"
							+ " 直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 参数双通道：body 含键取原始值（null 不回退 query），否则 query 原样。"
							+ " 失败码为接口自定义语义：E4003 缺参、E4002 会员不存在、E5001 系统错误。"
							+ " 副作用：写库更新 members 归属导购字段；无异步/第三方调用。",
			operationId = "ecx.member.assignMemberToSalesperson",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；字段与 query 同名双通道，body 含键时取原始值"
											+ "（null 视为未提供且不回退 query）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberAssignToSalespersonBodyDoc.class),
											examples =
													@ExampleObject(
															name = "assign-to-salesperson",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"employee_number\":\"E9\",\"unionid\":\"union-test\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=分配成功，data 回显 employee_number/unionid"
								+ " 并附 assign_time；"
								+ " 业务失败：status=fail（E4003 请填写导购员工编号/请填写会员unionid；E4002 会员不存在；"
								+ "E5001 系统错误：{异常信息}），data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。"
								+ " 见 EcxMemberAssignToSalespersonFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberAssignToSalespersonSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "分配成功",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"分配成功\","
															+ "\"data\":{\"employee_number\":\"E9\",\"unionid\":\"union-test\","
															+ "\"assign_time\":\"2026-11-26 12:00:00\"}}"),
									@ExampleObject(
											name = "fail-member-not-found",
											summary = "会员不存在（E4002，接口自定义语义）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4002\",\"message\":\"会员不存在\",\"data\":null}"),
									@ExampleObject(
											name = "fail-missing-employee",
											summary = "缺导购员工编号（E4003）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4003\","
															+ "\"message\":\"请填写导购员工编号\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.assignMemberToSalesperson", name = "开放接口分配客户回调通知")
	public OpenapiEnvelope assignMemberToSalesperson(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "导购员工编号（写入 members.fp_salesperson）；必填非空（body 同名键优先）",
							required = true,
							example = "E9")
					@RequestParam(name = "employee_number", required = false)
					String employeeNumberParam,
			@Parameter(
							description = "会员微信 unionid（租户内 wechat 关联定位）；必填非空（body 同名键优先）",
							required = true,
							example = "union-test")
					@RequestParam(name = "unionid", required = false)
					String unionidParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		String employeeNumber =
				OpenapiRequestParams.originalString(employeeNumberParam, body, "employee_number");
		String unionid = OpenapiRequestParams.originalString(unionidParam, body, "unionid");
		Map<String, Object> data =
				assignMemberToSalespersonPort.assignMemberToSalesperson(
						companyId, employeeNumber, unionid);
		return new OpenapiEnvelope("success", "E0000", "分配成功", data);
	}

	@Operation(
			summary = "开放接口导购通知加好友",
			description =
					"企微加好友回调：按签名鉴权租户 company_id 与 unionid（wechat 关联）定位会员，"
							+ " 校验其归属导购与 salesperson_code 一致（has_fp=true 且 fp_salesperson 相等），"
							+ " 将 members.is_become_friend 置 true。幂等：已是好友状态直接返回成功。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}"
							+ "（method=ecx.member.notifyBecomeFriend, version=1.0）签名校验后转发；"
							+ " 直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 参数双通道：body 含键取原始值（null 不回退 query），否则 query 原样。"
							+ " is_become_friend 必须为 \"1\"。失败码为接口自定义语义：E0001 缺参/标记非法、"
							+ " E4002 会员不存在、E4004 该会员未分配给该导购、E5001 系统错误。"
							+ " 成功 data 恒为空数组 []。副作用：写库更新 members.is_become_friend；无异步/第三方调用。",
			operationId = "ecx.member.notifyBecomeFriend",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；字段与 query 同名双通道，body 含键时取原始值"
											+ "（null 视为未提供且不回退 query）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberNotifyBecomeFriendBodyDoc.class),
											examples =
													@ExampleObject(
															name = "notify-become-friend",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"unionid\":\"union-test\",\"salesperson_code\":\"E9\","
																			+ "\"is_become_friend\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=success，data 恒为 []；"
								+ " 业务失败：status=fail（E0001 请填写会员unionid/请填写导购编号/is_become_friend必须为1；"
								+ "E4002 会员不存在；E4004 该会员未分配给该导购；E5001 系统错误：{异常信息}），data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。"
								+ " 见 EcxMemberNotifyBecomeFriendFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberNotifyBecomeFriendSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "通知成功（data 恒为空数组）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-not-assigned",
											summary = "会员未分配给该导购（E4004，业务语义）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\","
															+ "\"message\":\"该会员未分配给该导购\",\"data\":null}"),
									@ExampleObject(
											name = "fail-bad-flag",
											summary = "is_become_friend 非 1",
											value =
													"{\"status\":\"fail\",\"code\":\"E0001\","
															+ "\"message\":\"is_become_friend必须为1\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.notifyBecomeFriend", name = "开放接口导购通知加好友")
	public OpenapiEnvelope notifyBecomeFriend(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "会员微信 unionid（租户内 wechat 关联定位）；必填非空（body 同名键优先）",
							required = true,
							example = "union-test")
					@RequestParam(name = "unionid", required = false)
					String unionidParam,
			@Parameter(
							description = "导购编号；必填非空；须与会员归属导购一致（body 同名键优先）",
							required = true,
							example = "E9")
					@RequestParam(name = "salesperson_code", required = false)
					String salespersonCodeParam,
			@Parameter(
							description = "加好友标记；必须为 \"1\"（body 同名键优先）",
							required = true,
							schema = @Schema(allowableValues = {"1"}),
							example = "1")
					@RequestParam(name = "is_become_friend", required = false)
					String isBecomeFriendParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		String unionid = OpenapiRequestParams.originalString(unionidParam, body, "unionid");
		String salespersonCode =
				OpenapiRequestParams.originalString(salespersonCodeParam, body, "salesperson_code");
		String isBecomeFriendRaw =
				OpenapiRequestParams.originalString(isBecomeFriendParam, body, "is_become_friend");
		notifyBecomeFriendPort.notifyBecomeFriend(
				companyId, unionid, salespersonCode, isBecomeFriendRaw);
		return new OpenapiEnvelope("success", "E0000", "success", List.of());
	}

	@Operation(
			summary = "开放接口会员列表查询（增强版）",
			description =
					"按签名鉴权租户 company_id 多条件查询会员。scope=fp（默认）：分页返回 {count,list}，"
							+ " 每行 55 键（members+members_info 联查 48 列，mobile/username 解密、nickname 恒空串、"
							+ " unionid/open_id 子查询、total_amount 累计消费分、浏览 4 键），user_id 倒序；"
							+ " 筛选：生日区间/tag_id 数组/type 分配状态/salesperson_code/store_bn/积分区间/grade_id/keyword 手机号模糊。"
							+ " scope=customer：salesperson_code 必填，经第三方营销中心签名接口"
							+ "（basics.salesperson.getBindMemberUnionids）取导购绑定客户 unionid，本地按 grade_id/积分/buy 区间过滤后"
							+ " 返回 unionid 字符串数组（第三方失败/errcode≠0 时返回空数组）。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member.listFp, version=1.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 参数双通道（body 含键取原始值优先）；各键提供时严格校验（E0001），customer 系统异常 E9999 且 data=[]。"
							+ " 副作用：fp 只读；customer 发起第三方 HTTP 调用；无写库/异步。",
			operationId = "ecx.member.listFp",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；字段与 query 同名双通道，body 含键时取原始值优先；"
											+ "tag_id 在 body 中须为整数数组",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(implementation = EcxMemberListFpBodyDoc.class),
											examples =
													@ExampleObject(
															name = "member-list-fp",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"scope\":\"fp\",\"page\":\"1\",\"page_size\":\"10\","
																			+ "\"birthday_start\":\"2000-01-01\",\"birthday_end\":\"2000-12-31\","
																			+ "\"tag_id\":[1],\"type\":\"assign\",\"salesperson_code\":\"E9\","
																			+ "\"store_bn\":\"S001\",\"point_start\":\"0\",\"point_end\":\"1000\","
																			+ "\"grade_id\":\"1\",\"buy_start\":\"0\",\"buy_end\":\"100000\","
																			+ "\"keyword\":\"13800000000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功；scope=fp 时 data={count,list}"
								+ "（行字段见 EcxMemberListFpDataDoc），scope=customer 时 data 为 unionid 字符串数组；"
								+ " 参数校验失败：status=fail, code=E0001（文案见 EcxMemberListFpFailEnvelopeDoc），data=null；"
								+ " customer 系统异常：status=fail, code=E9999，data=[]；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberListFpSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-fp",
											summary = "scope=fp（字段节选，完整 55 键见 schema）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"count\":1,\"list\":[{\"user_id\":5,\"company_id\":100,"
															+ "\"grade_id\":1,\"mobile\":\"13800000000\",\"user_card_code\":null,"
															+ "\"created\":1764115200,\"updated\":1764115200,"
															+ "\"fp_salesperson\":\"E9\",\"has_fp\":true,\"op_distributor\":0,"
															+ "\"username\":\"u1\",\"name\":null,\"sex\":0,"
															+ "\"birthday\":\"2000-01-02\",\"habbit\":null,"
															+ "\"unionid\":\"union-test\",\"open_id\":null,\"nickname\":\"\","
															+ "\"total_amount\":9900,\"browse_count\":3,"
															+ "\"browse_time\":\"2026-11-26 12:00:00\","
															+ "\"browse_item_name\":\"示例商品\",\"browse_item_id\":1001}]}}"),
									@ExampleObject(
											name = "success-customer",
											summary = "scope=customer（data 为 unionid 数组）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":[\"union-test\"]}"),
									@ExampleObject(
											name = "fail-bad-scope",
											summary = "scope 非法",
											value =
													"{\"status\":\"fail\",\"code\":\"E0001\","
															+ "\"message\":\"scope参数错误，应为fp或customer\",\"data\":null}"),
									@ExampleObject(
											name = "fail-customer-system",
											summary = "customer 系统异常（E9999，data 为空数组）",
											value =
													"{\"status\":\"fail\",\"code\":\"E9999\","
															+ "\"message\":\"获取导购客户unionid列表失败：连接超时\",\"data\":[]}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member.listFp", name = "开放接口会员列表查询（增强版）")
	public OpenapiEnvelope memberList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "查询范围：fp（默认，会员分页列表）/ customer（导购客户 unionid 数组）（body 同名键优先）",
							schema = @Schema(allowableValues = {"fp", "customer"}),
							example = "fp")
					@RequestParam(name = "scope", required = false)
					String scopeParam,
			@Parameter(description = "页码；提供时须为正整数；缺省 1（body 同名键优先）", example = "1")
					@RequestParam(name = "page", required = false)
					String pageParam,
			@Parameter(description = "每页条数；提供时须为整数；缺省/小于 1 按 10（body 同名键优先）", example = "10")
					@RequestParam(name = "page_size", required = false)
					String pageSizeParam,
			@Parameter(description = "生日开始日期 YYYY-MM-DD（body 同名键优先）", example = "2000-01-01")
					@RequestParam(name = "birthday_start", required = false)
					String birthdayStartParam,
			@Parameter(description = "生日结束日期 YYYY-MM-DD（body 同名键优先）", example = "2000-12-31")
					@RequestParam(name = "birthday_end", required = false)
					String birthdayEndParam,
			@Parameter(
							description = "会员标签 ID（query 可重复传参；body 中须为整数数组）；命中任一标签（body 同名键优先）",
							example = "1")
					@RequestParam(name = "tag_id", required = false)
					List<String> tagIdQueryList,
			@Parameter(
							description = "分配状态：noassign 未分配 / assign 已分配且未加好友（body 同名键优先）",
							schema = @Schema(allowableValues = {"noassign", "assign"}),
							example = "assign")
					@RequestParam(name = "type", required = false)
					String typeParam,
			@Parameter(description = "导购编号（fp_salesperson 精确匹配）；scope=customer 时必填（body 同名键优先）", example = "E9")
					@RequestParam(name = "salesperson_code", required = false)
					String salespersonCodeParam,
			@Parameter(description = "门店编号（shop_code→op_distributor）；查无门店返回空列表（body 同名键优先）", example = "S001")
					@RequestParam(name = "store_bn", required = false)
					String storeBnParam,
			@Parameter(description = "积分下限（含）；非负整数（body 同名键优先）", example = "0")
					@RequestParam(name = "point_start", required = false)
					String pointStartParam,
			@Parameter(description = "积分上限（含）；非负整数（body 同名键优先）", example = "1000")
					@RequestParam(name = "point_end", required = false)
					String pointEndParam,
			@Parameter(description = "会员卡等级 ID；正整数（body 同名键优先）", example = "1")
					@RequestParam(name = "grade_id", required = false)
					String gradeIdParam,
			@Parameter(description = "累计购买金额下限（含，分）；非负整数（body 同名键优先）", example = "0")
					@RequestParam(name = "buy_start", required = false)
					String buyStartParam,
			@Parameter(description = "累计购买金额上限（含，分）；非负整数（body 同名键优先）", example = "100000")
					@RequestParam(name = "buy_end", required = false)
					String buyEndParam,
			@Parameter(description = "关键词（手机号模糊查询）（body 同名键优先）", example = "13800000000")
					@RequestParam(name = "keyword", required = false)
					String keywordParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		Map<String, Object> mergedParams =
				OpenapiMemberListParams.buildMergedParams(
						body,
						tagIdQueryList,
						scopeParam,
						pageParam,
						pageSizeParam,
						birthdayStartParam,
						birthdayEndParam,
						typeParam,
						salespersonCodeParam,
						storeBnParam,
						pointStartParam,
						pointEndParam,
						gradeIdParam,
						buyStartParam,
						buyEndParam,
						keywordParam);
		Object data = memberListPort.memberList(companyId, mergedParams);
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}
}
