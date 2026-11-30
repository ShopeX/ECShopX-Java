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

package cn.shopex.ecshopx.openapi.thirdapi.v2.member;

import cn.shopex.ecshopx.common.annotation.OpenapiResponse;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberCardGradeBatchSavePort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberCardGradeCreatePort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberCardGradeDeletePort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberCardGradeDetailPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberCardGradeListPort;
import cn.shopex.ecshopx.common.openapi.OpenapiMemberCardGradeUpdatePort;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.openapi.thirdapi.OpenapiBaseController;
import cn.shopex.ecshopx.openapi.thirdapi.v1.OpenapiRequestParams;
import cn.shopex.ecshopx.openapi.thirdapi.v2.orders.OpenapiThirdApiV2ShippingTemplatesListParams;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxCardGradeBatchSaveBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxCardGradeBatchSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxMemberCardGradeCreateBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxMemberCardGradeCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxMemberCardGradeDeleteBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxMemberCardGradeDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxMemberCardGradeDetailBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxMemberCardGradeDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxMemberCardGradeListBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxMemberCardGradeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxMemberCardGradeUpdateBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.member.doc.EcxMemberCardGradeUpdateSuccessEnvelopeDoc;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** OpenAPI v2 handler scaffold — methods added during migration. */
@Tag(name = "开放接口-会员卡等级V2")
@OpenapiResponse
@RestController("openapiV2MemberCardGrade")
@RequestMapping("/api/openapi/internal/v2")
public class MemberCardGradeController extends OpenapiBaseController {

	private final OpenapiMemberCardGradeListPort memberCardGradeListPort;
	private final OpenapiMemberCardGradeDetailPort memberCardGradeDetailPort;
	private final OpenapiMemberCardGradeCreatePort memberCardGradeCreatePort;
	private final OpenapiMemberCardGradeUpdatePort memberCardGradeUpdatePort;
	private final OpenapiMemberCardGradeDeletePort memberCardGradeDeletePort;
	private final OpenapiMemberCardGradeBatchSavePort memberCardGradeBatchSavePort;

	public MemberCardGradeController(
			OpenapiMemberCardGradeListPort memberCardGradeListPort,
			OpenapiMemberCardGradeDetailPort memberCardGradeDetailPort,
			OpenapiMemberCardGradeCreatePort memberCardGradeCreatePort,
			OpenapiMemberCardGradeUpdatePort memberCardGradeUpdatePort,
			OpenapiMemberCardGradeDeletePort memberCardGradeDeletePort,
			OpenapiMemberCardGradeBatchSavePort memberCardGradeBatchSavePort) {
		this.memberCardGradeListPort = memberCardGradeListPort;
		this.memberCardGradeDetailPort = memberCardGradeDetailPort;
		this.memberCardGradeCreatePort = memberCardGradeCreatePort;
		this.memberCardGradeUpdatePort = memberCardGradeUpdatePort;
		this.memberCardGradeDeletePort = memberCardGradeDeletePort;
		this.memberCardGradeBatchSavePort = memberCardGradeBatchSavePort;
	}

	@Operation(
			summary = "开放接口查询会员卡等级列表",
			description =
					"按签名鉴权租户 company_id 分页查询会员卡等级：4 键双通道（body 含键优先、值 null 视为未传；"
							+ " page/page_size/grade_id 不 trim，country_code trim）。"
							+ " GET 不输出 requestBody：body 键与同名 query 等价，文档以 query 参数表达。"
							+ " page 默认 1、page_size 默认 20（PHP 式解析），page_size 原始解析 ≥500 报"
							+ " E0001「每页的大小最大为500！」（复用运费模板分页解析器，ResourceException 通道，"
							+ " 区别于会员域列表的 E5002；500 本身也报错），钳制后 page≥1、page_size∈[20,499]"
							+ "（另两条分页文案分支不可达）。"
							+ " grade_id 过滤按 PHP isset 非空语义（null/空串忽略，\"0\" 参与）：可 parseLong → 等值；"
							+ " 非数字 → 按 grade_id=-1 过滤（恒空结果，不报错）。"
							+ " country_code 空白默认 zh-CN，按语言分表覆盖 grade_name/description/"
							+ " background_pic_url/grade_background（分表缺失/查询异常静默跳过）。"
							+ " data 键序 total_count/is_last_page(0|1)/pager{page,page_size}/list；"
							+ " 行 9 键（同 create：grade_id/is_default(0|1)/grade_name/discount/total_consumption/"
							+ " background_pic_url/external_id/created/updated）；无显式排序（库默认行序）。"
							+ " Advice 包装 message 固定「成功」。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member_card_grade.list,"
							+ " version=2.0）签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "ecx.member_card_grade.list.v2")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态（Advice 自动包装）。"
								+ " 成功：status=success, code=E0000, message=成功，data 见 EcxMemberCardGradeListDataDoc；"
								+ " 业务失败：status=fail, code=E0001 每页的大小最大为500！，data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberCardGradeListFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberCardGradeListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表查询成功（时间/URL 为格式演示值）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\","
															+ "\"data\":{\"total_count\":1,\"is_last_page\":1,"
															+ "\"pager\":{\"page\":1,\"page_size\":20},"
															+ "\"list\":[{\"grade_id\":1,\"is_default\":1,"
															+ "\"grade_name\":\"普通会员\",\"discount\":\"10\","
															+ "\"total_consumption\":\"0\","
															+ "\"background_pic_url\":\"https://example.test/key.jpg\","
															+ "\"external_id\":\"1\",\"created\":\"2026-01-01 00:00:00\","
															+ "\"updated\":\"2026-01-01 00:00:00\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "grade_id 过滤无匹配（含非数字恒空场景）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\","
															+ "\"data\":{\"total_count\":0,\"is_last_page\":1,"
															+ "\"pager\":{\"page\":1,\"page_size\":20},\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page-size",
											summary = "page_size 原始解析值 ≥500（E0001 通道）",
											value =
													"{\"status\":\"fail\",\"code\":\"E0001\","
															+ "\"message\":\"每页的大小最大为500！\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@GetMapping(value = "/ecx.member_card_grade.list", name = "开放接口查询会员卡等级列表")
	public Map<String, Object> list(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "页码，默认 1；PHP 式解析后 max(…,1)，负数/0/非法按 1",
							example = "1")
					@RequestParam(name = "page", required = false)
					String pageParam,
			@Parameter(
							description = "每页数量，默认 20；原始解析值 ≥500 报 E0001「每页的大小最大为500！」；钳制后生效 [20,499]",
							example = "20")
					@RequestParam(name = "page_size", required = false)
					String pageSizeParam,
			@Parameter(
							description = "等级 ID 过滤；null/空串忽略（\"0\" 参与过滤）；非数字按 -1 过滤恒空结果，不报错",
							example = "1")
					@RequestParam(name = "grade_id", required = false)
					String gradeIdParam,
			@Parameter(
							description = "多语言代码（如 zh-CN/en-US）；trim，空白默认 zh-CN；按语言分表覆盖等级展示字段",
							example = "zh-CN")
					@RequestParam(name = "country_code", required = false)
					String countryCodeParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		OpenapiThirdApiV2ShippingTemplatesListParams.PageSpec pageSpec =
				OpenapiThirdApiV2ShippingTemplatesListParams.resolve(pageParam, pageSizeParam, body);
		String gradeIdRaw = OpenapiRequestParams.originalString(gradeIdParam, body, "grade_id");
		String langRaw = OpenapiRequestParams.mergeString(countryCodeParam, body, "country_code");
		return memberCardGradeListPort.list(
				companyId, pageSpec.page(), pageSpec.pageSize(), gradeIdRaw, langRaw);
	}

	@Operation(
			summary = "开放接口查询会员关联等级信息",
			description =
					"按签名鉴权租户 company_id 以手机号查询会员当前关联的会员卡等级："
							+ " mobile 必填（originalString 双通道，body 含键优先、值 null 视为未传；服务内 trim 后须"
							+ " ^1[3456789][0-9]{9}$，缺失/空白/格式错统一 E5001「缺少参数」）。"
							+ " 会员按固定加密 mobile 等值定位（LIMIT 1），查无 E5501「会员找不到」。"
							+ " 会员 grade_id 为 null 按 0 查 membercard_grade；等级行查无不报错，"
							+ " 返回占位行（grade_id=0、discount/total_consumption=\"0\"、其余字符串键空串）。"
							+ " data 8 固定键：grade_id(整型)/grade_name/discount/total_consumption/"
							+ " background_pic_url/external_id/created/updated（格式化时间，查无空串）；"
							+ " 无 is_default 键（区别于 create/update 行格式）。Advice 包装 message 固定「成功」。"
							+ " GET 不输出 requestBody：body 键与同名 query 等价，文档以 query 参数表达。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member_card_grade.detail,"
							+ " version=2.0）签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "ecx.member_card_grade.detail.v2")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态（Advice 自动包装）。"
								+ " 成功：status=success, code=E0000, message=成功，data 见 EcxMemberCardGradeDetailDataDoc"
								+ "（等级查无为占位行，仍 success）；"
								+ " 业务失败：status=fail, code=E5001 缺少参数 / E5501 会员找不到，data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberCardGradeDetailFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberCardGradeDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（时间/URL 为格式演示值）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\","
															+ "\"data\":{\"grade_id\":1,\"grade_name\":\"普通会员\","
															+ "\"discount\":\"10\",\"total_consumption\":\"0\","
															+ "\"background_pic_url\":\"https://example.test/key.jpg\","
															+ "\"external_id\":\"1\",\"created\":\"2026-01-01 00:00:00\","
															+ "\"updated\":\"2026-01-01 00:00:00\"}}"),
									@ExampleObject(
											name = "success-grade-missing",
											summary = "会员存在但等级行查无（占位行，仍 success）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\","
															+ "\"data\":{\"grade_id\":0,\"grade_name\":\"\","
															+ "\"discount\":\"0\",\"total_consumption\":\"0\","
															+ "\"background_pic_url\":\"\",\"external_id\":\"\","
															+ "\"created\":\"\",\"updated\":\"\"}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "mobile 缺失/空白/格式错",
											value =
													"{\"status\":\"fail\",\"code\":\"E5001\",\"message\":\"缺少参数\",\"data\":null}"),
									@ExampleObject(
											name = "fail-member-not-found",
											summary = "mobile 查无会员",
											value =
													"{\"status\":\"fail\",\"code\":\"E5501\",\"message\":\"会员找不到\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@GetMapping(value = "/ecx.member_card_grade.detail", name = "开放接口查询会员关联等级信息")
	public Map<String, Object> detail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "会员手机号（明文）；必填，trim 后须 ^1[3456789][0-9]{9}$；缺失/格式错 E5001「缺少参数」；查无会员 E5501",
							required = true,
							example = "13800138000")
					@RequestParam(name = "mobile", required = false)
					String mobileParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		String mobileRaw = OpenapiRequestParams.originalString(mobileParam, body, "mobile");
		return memberCardGradeDetailPort.getGradeDetailByMobile(companyId, mobileRaw);
	}

	@Operation(
			summary = "开放接口创建会员卡等级",
			description =
					"按签名鉴权租户 company_id 创建会员卡等级（5 键双通道，body 含键优先、值 null 视为未传）："
							+ " grade_name 必填非空（原样不 trim，E5001「未填写等级名称」）；"
							+ " discount 必填（E5001「未填写会员折扣」），须可 parseDouble 且 1≤值≤10（否则 E5001「请求参数错误」），"
							+ " 原样存 privileges.discount_desc、另存 privileges.discount=100-(int)(值*10)（小数截断）；"
							+ " total_consumption 必填（E5001「未填写升级条件」），须可 parseDouble 且 ≥0"
							+ "（否则 E5001「请求参数错误」），原样存 promotion_condition.total_consumption；"
							+ " background_pic_url/external_id 可选（mergeString trim，null 按空串）。"
							+ " 租户等级计数 ≥6 拒绝（E5530「最多只能创建5个会员等级」，实际含默认等级共 6 上限）。"
							+ " 新建恒非默认（default_grade=false）。JSON 序列化异常 E0001「等级数据序列化失败」。"
							+ " 成功 data 为新建等级 9 键行（grade_id/is_default(0)/grade_name/discount/total_consumption/"
							+ " background_pic_url/external_id/created/updated 格式化时间，回显入参原样字符串）。"
							+ " Advice 包装 message 固定「成功」。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member_card_grade.create,"
							+ " version=2.0）签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 副作用：事务内 INSERT membercard_grade + zh-CN 多语言分表 upsert"
							+ "（grade_name/description/background_pic_url/grade_background）；无异步、无第三方调用。",
			operationId = "ecx.member_card_grade.create.v2",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；5 键与 query 同名双通道（body 含键优先，值 null 视为未传）；"
											+ "前三键不 trim、后两键 trim；语义见 schema",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberCardGradeCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "card-grade-create",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"grade_name\":\"普通会员\",\"discount\":\"10\","
																			+ "\"total_consumption\":\"0\","
																			+ "\"background_pic_url\":\"https://example.test/key.jpg\","
																			+ "\"external_id\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态（Advice 自动包装）。"
								+ " 成功：status=success, code=E0000, message=成功，data 见 EcxMemberCardGradeCreateDataDoc；"
								+ " 业务失败：status=fail, code=E5001 未填写等级名称·未填写会员折扣·未填写升级条件·请求参数错误 /"
								+ " E5530 最多只能创建5个会员等级 / E0001 等级数据序列化失败，data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberCardGradeCreateFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberCardGradeCreateSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（discount=10 无折扣；时间/URL 为格式演示值）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\","
															+ "\"data\":{\"grade_id\":1,\"is_default\":0,\"grade_name\":\"普通会员\","
															+ "\"discount\":\"10\",\"total_consumption\":\"0\","
															+ "\"background_pic_url\":\"https://example.test/key.jpg\","
															+ "\"external_id\":\"1\",\"created\":\"2026-01-01 00:00:00\","
															+ "\"updated\":\"2026-01-01 00:00:00\"}}"),
									@ExampleObject(
											name = "fail-missing-name",
											summary = "grade_name 缺失/空串",
											value =
													"{\"status\":\"fail\",\"code\":\"E5001\","
															+ "\"message\":\"未填写等级名称\",\"data\":null}"),
									@ExampleObject(
											name = "fail-discount-range",
											summary = "discount 越界/非数字",
											value =
													"{\"status\":\"fail\",\"code\":\"E5001\",\"message\":\"请求参数错误\",\"data\":null}"),
									@ExampleObject(
											name = "fail-upper-limit",
											summary = "租户等级数量达上限",
											value =
													"{\"status\":\"fail\",\"code\":\"E5530\","
															+ "\"message\":\"最多只能创建5个会员等级\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.member_card_grade.create", name = "开放接口创建会员卡等级")
	public Map<String, Object> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "等级名称；必填非空（不 trim），否则 E5001「未填写等级名称」",
							required = true,
							example = "普通会员")
					@RequestParam(name = "grade_name", required = false)
					String gradeNameParam,
			@Parameter(
							description = "会员折扣（折）；必填，1≤值≤10（可小数）；10=无折扣；越界/非数字 E5001「请求参数错误」",
							required = true,
							example = "10")
					@RequestParam(name = "discount", required = false)
					String discountParam,
			@Parameter(
							description = "升级条件（累计消费门槛）；必填，数值 ≥0；非法 E5001「请求参数错误」",
							required = true,
							example = "0")
					@RequestParam(name = "total_consumption", required = false)
					String totalConsumptionParam,
			@Parameter(
							description = "会员卡背景图 URL；可选，trim 后落库，null 按空串（示例为格式演示值）",
							example = "https://example.test/key.jpg")
					@RequestParam(name = "background_pic_url", required = false)
					String backgroundPicUrlParam,
			@Parameter(
							description = "外部等级唯一标识；可选，trim 后落库，null 按空串，不校验唯一性",
							example = "1")
					@RequestParam(name = "external_id", required = false)
					String externalIdParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		return memberCardGradeCreatePort.create(
				companyId,
				OpenapiRequestParams.originalString(gradeNameParam, body, "grade_name"),
				OpenapiRequestParams.originalString(discountParam, body, "discount"),
				OpenapiRequestParams.originalString(totalConsumptionParam, body, "total_consumption"),
				OpenapiRequestParams.mergeString(backgroundPicUrlParam, body, "background_pic_url"),
				OpenapiRequestParams.mergeString(externalIdParam, body, "external_id"));
	}

	@Operation(
			summary = "开放接口修改会员卡等级",
			description =
					"按签名鉴权租户 company_id 局部更新会员卡等级（6 键双通道，body 含键优先）："
							+ " grade_id 必填非空（originalString 不 trim；缺失 E5001「请求参数错误」），"
							+ " 原样字符串等值定位，查无 E5531「会员等级找不到」。"
							+ " 其余 5 键走 presentOptionalString 按键存在性 PATCH："
							+ " grade_name/background_pic_url/external_id 键存在即原样写入（空串可清空）；"
							+ " discount 键存在且非空须 1≤值≤10（否则 E5001），空串跳过不更新，"
							+ " 生效时整体重建 privileges（discount_desc 原样 + discount=100-(int)(值*10)）；"
							+ " total_consumption 键存在且非空须 ≥0（否则 E5001），空串跳过不更新，"
							+ " 生效时整体重建 promotion_condition。"
							+ " 5 键全缺席/均无可生效值 → 无操作成功 data=null（等级存在性仍先校验）。"
							+ " 有更新时 data 为更新后 9 键行（同 create 格式）。序列化异常 E0001「等级数据序列化失败」。"
							+ " 注意：PATCH 键传 JSON null 走 Optional.of(null) 存在 NPE 风险 → HTTP 500 ApiResult（非信封）。"
							+ " Advice 包装 message 固定「成功」。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member_card_grade.update,"
							+ " version=2.0）签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 副作用：事务内 UPDATE membercard_grade（present 列 + updated）+ zh-CN 多语言分表 upsert；"
							+ " 无异步、无第三方调用。",
			operationId = "ecx.member_card_grade.update.v2",
			requestBody =
					@RequestBody(
							description =
									"可选 JSON body；6 键与 query 同名双通道（body 含键优先）；"
											+ "5 个 PATCH 键按键存在性生效；null 值风险与空串语义见 schema",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberCardGradeUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "card-grade-update",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"grade_id\":\"1\",\"grade_name\":\"普通会员\","
																			+ "\"discount\":\"10\",\"total_consumption\":\"0\","
																			+ "\"background_pic_url\":\"https://example.test/key.jpg\","
																			+ "\"external_id\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态（Advice 自动包装）。"
								+ " 成功：status=success, code=E0000, message=成功，data 为更新后 9 键行"
								+ "（无操作成功时 data=null）；"
								+ " 业务失败：status=fail, code=E5001 请求参数错误 / E5531 会员等级找不到 /"
								+ " E0001 等级数据序列化失败，data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberCardGradeUpdateFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberCardGradeUpdateSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（返回更新后等级行；时间/URL 为格式演示值）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\","
															+ "\"data\":{\"grade_id\":1,\"is_default\":0,\"grade_name\":\"普通会员\","
															+ "\"discount\":\"10\",\"total_consumption\":\"0\","
															+ "\"background_pic_url\":\"https://example.test/key.jpg\","
															+ "\"external_id\":\"1\",\"created\":\"2026-01-01 00:00:00\","
															+ "\"updated\":\"2026-01-01 00:00:00\"}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "PATCH 键全缺席（无操作成功，data=null）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\",\"data\":null}"),
									@ExampleObject(
											name = "fail-grade-not-found",
											summary = "grade_id 查无",
											value =
													"{\"status\":\"fail\",\"code\":\"E5531\","
															+ "\"message\":\"会员等级找不到\",\"data\":null}"),
									@ExampleObject(
											name = "fail-param",
											summary = "grade_id 缺失或 discount/total_consumption 非法",
											value =
													"{\"status\":\"fail\",\"code\":\"E5001\",\"message\":\"请求参数错误\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PatchMapping(value = "/ecx.member_card_grade.update", name = "开放接口修改会员卡等级")
	public Map<String, Object> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "等级 ID；必填非空（E5001）；原样字符串等值匹配，查无 E5531「会员等级找不到」",
							required = true,
							example = "1")
					@RequestParam(name = "grade_id", required = false)
					String gradeIdParam,
			@Parameter(
							description = "新等级名称；键存在即更新（原样不 trim，空串可清空）",
							example = "普通会员")
					@RequestParam(name = "grade_name", required = false)
					String gradeNameParam,
			@Parameter(
							description = "新会员折扣（折）；键存在且非空须 1≤值≤10（否则 E5001）；空串跳过不更新",
							example = "10")
					@RequestParam(name = "discount", required = false)
					String discountParam,
			@Parameter(
							description = "新升级条件（累计消费门槛）；键存在且非空须 ≥0（否则 E5001）；空串跳过不更新",
							example = "0")
					@RequestParam(name = "total_consumption", required = false)
					String totalConsumptionParam,
			@Parameter(
							description = "新会员卡背景图 URL；键存在即更新（空串可清空；示例为格式演示值）",
							example = "https://example.test/key.jpg")
					@RequestParam(name = "background_pic_url", required = false)
					String backgroundPicUrlParam,
			@Parameter(
							description = "新外部等级唯一标识；键存在即更新（空串可清空），不校验唯一性",
							example = "1")
					@RequestParam(name = "external_id", required = false)
					String externalIdParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		return memberCardGradeUpdatePort.update(
				companyId,
				OpenapiRequestParams.originalString(gradeIdParam, body, "grade_id"),
				OpenapiRequestParams.presentOptionalString(gradeNameParam, body, "grade_name"),
				OpenapiRequestParams.presentOptionalString(discountParam, body, "discount"),
				OpenapiRequestParams.presentOptionalString(totalConsumptionParam, body, "total_consumption"),
				OpenapiRequestParams.presentOptionalString(backgroundPicUrlParam, body, "background_pic_url"),
				OpenapiRequestParams.presentOptionalString(externalIdParam, body, "external_id"));
	}

	@Operation(
			summary = "开放接口批量设置会员卡等级（数云）",
			description =
					"按签名鉴权租户 company_id 全量覆盖会员卡等级（数云对接）："
							+ " grade_info 必填非空 JSON 数组（元素含 grade_id→external_id、grade_name、grade_level），"
							+ " 解析失败 E5001「请求参数错误」。全部行按 grade_level 升序排序（非法按 0），"
							+ " 最小行置默认等级（复用既有默认等级行），其余按 external_id 匹配既有非默认等级更新、无匹配新建；"
							+ " 每行 privileges 固定折扣 10（无折扣）、promotion_condition.total_consumption=grade_level。"
							+ " 本次未保留的既有等级将被删除；其中仍有会员在用的等级阻止整个请求"
							+ "（E5530「{external_id}-{等级名}[;…]，已有会员在使用，不能变更。」）。"
							+ " 成功 data 为保存后回读租户全量等级（zh-CN 分表覆盖）的数云 5 字段数组"
							+ "（grade_id 实为 external_id、grade_level 字符串、created/updated 格式化时间）；回读为空 data=null。"
							+ " grade_info 双通道（body 含键取原始值，可直接传数组）。返回由 Advice 包装（message 固定「成功」）。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.card_grade.batch_save, version=2.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 副作用：事务内 DELETE/INSERT/UPDATE membercard_grade + zh-CN 多语言分表写 +"
							+ " 删除旧等级卡券包触发绑定（card_package trigger）；无第三方调用、无异步。",
			operationId = "ecx.card_grade.batch_save.v2",
			requestBody =
					@RequestBody(
							description = "可选 JSON body；grade_info 与 query 同名双通道（取原始值）；元素键与覆盖语义见 schema",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxCardGradeBatchSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "card-grade-batch-save",
															summary = "body 通道示例（值取自 query 参数 example）",
															value =
																	"{\"grade_info\":[{\"grade_id\":\"1\",\"grade_name\":\"普通会员\","
																			+ "\"grade_level\":0}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态（Advice 自动包装）。"
								+ " 成功：status=success, code=E0000, message=成功，data 为全量等级数组（见 EcxCardGradeBatchSaveRowDoc）；"
								+ " 业务失败：status=fail, code=E5001 请求参数错误 / E5530 已有会员在使用不能变更 /"
								+ " E0001 要删除的等级不存在或已变更·要更新的等级不存在·等级保存失败，data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxCardGradeBatchSaveFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxCardGradeBatchSaveSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "覆盖保存成功（返回租户全量等级）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\","
															+ "\"data\":[{\"grade_id\":\"1\",\"grade_name\":\"普通会员\","
															+ "\"grade_level\":\"0\",\"created\":\"2020-09-13 20:26:40\","
															+ "\"updated\":\"2023-11-15 06:13:21\"}]}"),
									@ExampleObject(
											name = "fail-param",
											summary = "grade_info 缺失/非数组/空",
											value =
													"{\"status\":\"fail\",\"code\":\"E5001\",\"message\":\"请求参数错误\",\"data\":null}"),
									@ExampleObject(
											name = "fail-grade-in-use",
											summary = "待删除等级仍有会员在用",
											value =
													"{\"status\":\"fail\",\"code\":\"E5530\","
															+ "\"message\":\"1-普通会员，已有会员在使用，不能变更。\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.card_grade.batch_save", name = "开放接口批量设置会员卡等级（数云）")
	public Object batchSave(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description =
									"等级数组 JSON 字符串 [{grade_id, grade_name, grade_level}]；必填非空数组"
											+ "（body 同名键优先，可直接传数组）",
							required = true,
							example = "[{\"grade_id\":\"1\",\"grade_name\":\"普通会员\",\"grade_level\":0}]")
					@RequestParam(name = "grade_info", required = false)
					String gradeInfoParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		String gradeInfoRaw = OpenapiRequestParams.originalString(gradeInfoParam, body, "grade_info");
		List<Map<String, Object>> items =
				OpenapiMemberCardGradeV2BatchSaveParams.parseGradeInfoArray(gradeInfoRaw);
		List<Map<String, Object>> result = memberCardGradeBatchSavePort.batchSave(companyId, items);
		return (result == null || result.isEmpty()) ? null : result;
	}

	@Operation(
			summary = "开放接口删除会员卡等级",
			description =
					"按签名鉴权租户 company_id 删除会员卡等级：grade_id 必填非空（originalString 双通道，"
							+ " body 含键优先、值 null 视为未传、不 trim；缺失 E5001「请求参数错误」）。"
							+ " 先查关联会员：members.grade_id 等值（grade_id trim+parseLong，非法按 0），"
							+ " 计数 >0 报 E5533「会员等级无法删除，该会员等级下扔存在关联的会员」（源码原文含错字「扔」）。"
							+ " 再按原样字符串等值定位 membercard_grade（company_id+grade_id），查无报"
							+ " E0000+status=fail「$entity must be an object, NULL given.」（PHP 旧契约零码失败）。"
							+ " 不校验是否默认等级。成功恒 data=null，Advice 包装 message 固定「成功」。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.member_card_grade.delete,"
							+ " version=2.0）签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 副作用：事务内 DELETE membercard_grade 单行；不清理 zh-CN 多语言分表、"
							+ " 不触发卡券包删除绑定；无异步、无第三方调用。",
			operationId = "ecx.member_card_grade.delete.v2",
			requestBody =
					@RequestBody(
							description = "可选 JSON body；grade_id 与 query 同名双通道（body 含键优先，值 null 视为未传）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxMemberCardGradeDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "card-grade-delete",
															summary = "body 通道示例（值取自字段 example）",
															value = "{\"grade_id\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态（Advice 自动包装）。"
								+ " 成功：status=success, code=E0000, message=成功, data 恒 null；"
								+ " 业务失败：status=fail, code=E5001 请求参数错误 / E5533 存在关联会员 /"
								+ " E0000（status=fail，PHP 零码契约）$entity must be an object, NULL given.，data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxMemberCardGradeDeleteFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxMemberCardGradeDeleteSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（无返回体）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\",\"data\":null}"),
									@ExampleObject(
											name = "fail-grade-in-use",
											summary = "等级下仍有关联会员（文案原文含错字「扔」）",
											value =
													"{\"status\":\"fail\",\"code\":\"E5533\","
															+ "\"message\":\"会员等级无法删除，该会员等级下扔存在关联的会员\",\"data\":null}"),
									@ExampleObject(
											name = "fail-not-found-zero-code",
											summary = "等级查无（PHP 旧契约：code=E0000 但 status=fail）",
											value =
													"{\"status\":\"fail\",\"code\":\"E0000\","
															+ "\"message\":\"$entity must be an object, NULL given.\",\"data\":null}"),
									@ExampleObject(
											name = "fail-param",
											summary = "grade_id 缺失/空串",
											value =
													"{\"status\":\"fail\",\"code\":\"E5001\",\"message\":\"请求参数错误\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@DeleteMapping(value = "/ecx.member_card_grade.delete", name = "开放接口删除会员卡等级")
	public Void delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description =
									"等级 ID；必填非空（E5001）；原样字符串等值匹配，查无 E0000+fail；"
											+ "关联会员检查 trim+parseLong（非法按 0），有关联会员 E5533",
							required = true,
							example = "1")
					@RequestParam(name = "grade_id", required = false)
					String gradeIdParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		memberCardGradeDeletePort.delete(
				companyId,
				OpenapiRequestParams.originalString(gradeIdParam, body, "grade_id"));
		return null;
	}
}
