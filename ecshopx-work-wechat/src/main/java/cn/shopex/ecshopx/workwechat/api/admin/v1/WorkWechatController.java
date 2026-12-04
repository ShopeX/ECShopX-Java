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

package cn.shopex.ecshopx.workwechat.api.admin.v1;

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
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatConfigGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatConfigGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatConfigGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatConfigSetBodyDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatConfigSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatConfigSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatConfigSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatJsConfigBodyDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatJsConfigSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatJsConfigBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatJsConfigActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatDomainVerifyBodyDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatDomainVerifySuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatDomainVerifyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatDomainVerifyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatRelListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatRelListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatRelLogsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatRelLogsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatReportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatReportBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatReportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatReportUsersSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatReportUsersBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatReportUsersActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatSyncDistributorBodyDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatSyncDistributorSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatSyncDistributorParamFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatSyncDistributorBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatSyncDistributorActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatSyncSalespersonBodyDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatSyncSalespersonSuccessEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatSyncSalespersonParamFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatSyncSalespersonBizFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatSyncSalespersonActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.workwechat.api.admin.v1.doc.WorkWechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.common.wechat.WorkWechatDistributorDepartmentSyncPort;
import cn.shopex.ecshopx.common.wechat.WorkWechatSalespersonSyncPort;
import cn.shopex.ecshopx.workwechat.service.WorkWechatConfigService;
import cn.shopex.ecshopx.workwechat.service.WorkWechatCorpUserApiService;
import cn.shopex.ecshopx.workwechat.service.WorkWechatDepartmentTreeService;
import cn.shopex.ecshopx.workwechat.service.WorkWechatDistributorJsSdkService;
import cn.shopex.ecshopx.workwechat.service.WorkWechatRelListService;
import cn.shopex.ecshopx.workwechat.service.WorkWechatRelLogsListService;
import cn.shopex.ecshopx.workwechat.service.WorkWechatReportUserListService;
import cn.shopex.ecshopx.workwechat.service.WorkWechatVerifyDomainFileService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-企业微信", description = "企业微信配置与组织同步（workwechat）")
@RestController("workWechatAdminV1WorkWechat")
@RequestMapping("/api/v1/workwechat")
public class WorkWechatController {

	private static final Pattern VERIFY_DOMAIN_FILENAME = Pattern
			.compile("^([a-zA-Z0-9_]{10,50})\\.txt$");

	private final WorkWechatConfigService workWechatConfigService;
	private final WorkWechatDistributorJsSdkService workWechatDistributorJsSdkService;
	private final WorkWechatVerifyDomainFileService workWechatVerifyDomainFileService;
	private final WorkWechatDistributorDepartmentSyncPort workWechatDistributorDepartmentSyncPort;
	private final WorkWechatSalespersonSyncPort workWechatSalespersonSyncPort;
	private final WorkWechatCorpUserApiService workWechatCorpUserApiService;
	private final WorkWechatRelListService workWechatRelListService;
	private final WorkWechatRelLogsListService workWechatRelLogsListService;
	private final WorkWechatDepartmentTreeService workWechatDepartmentTreeService;
	private final WorkWechatReportUserListService workWechatReportUserListService;
	private final ObjectMapper objectMapper;
	private final LangueProperties langueProperties;

	public WorkWechatController(
			WorkWechatConfigService workWechatConfigService,
			WorkWechatDistributorJsSdkService workWechatDistributorJsSdkService,
			WorkWechatVerifyDomainFileService workWechatVerifyDomainFileService,
			WorkWechatDistributorDepartmentSyncPort workWechatDistributorDepartmentSyncPort,
			WorkWechatSalespersonSyncPort workWechatSalespersonSyncPort,
			WorkWechatCorpUserApiService workWechatCorpUserApiService,
			WorkWechatRelListService workWechatRelListService,
			WorkWechatRelLogsListService workWechatRelLogsListService,
			WorkWechatDepartmentTreeService workWechatDepartmentTreeService,
			WorkWechatReportUserListService workWechatReportUserListService,
			ObjectMapper objectMapper,
			LangueProperties langueProperties) {
		this.workWechatConfigService = workWechatConfigService;
		this.workWechatDistributorJsSdkService = workWechatDistributorJsSdkService;
		this.workWechatVerifyDomainFileService = workWechatVerifyDomainFileService;
		this.workWechatDistributorDepartmentSyncPort = workWechatDistributorDepartmentSyncPort;
		this.workWechatSalespersonSyncPort = workWechatSalespersonSyncPort;
		this.workWechatCorpUserApiService = workWechatCorpUserApiService;
		this.workWechatRelListService = workWechatRelListService;
		this.workWechatRelLogsListService = workWechatRelLogsListService;
		this.workWechatDepartmentTreeService = workWechatDepartmentTreeService;
		this.workWechatReportUserListService = workWechatReportUserListService;
		this.objectMapper = objectMapper;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "获取企业微信配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **Unauth"
					+ "orizedException「未登录」→ 真实 401**；company_id 缺失/非数字 → **BadRequest「company_id 缺失或无效」→ 嵌入 42"
					+ "2**；类级 DINGO/DINGO_422/unauthorized=true）。无显式入参。"
					+ "data 来源 Redis workwechat:config:{sha1(companyId)}：缺失 → 默认空结构（avatar_url/bg_avatar_url/corp"
					+ "id 空串 + agents.app 5 键/customer 3 键/report 3 键/dianwu 2 键）；非法 JSON → {} 再补 dianwu 占位与 avatar 默认；配置其余键透传。"
					+ "服务端补键：customer.URL=/workwechat/customer/notify/{corpid}（控制器拼当前请求 host 为绝对 URL）；customer.token/aes_ke"
					+ "y 空白 → **每次响应随机生成（9-13 位/43 位字母数字，仅回显不落库）**；dianwu.h5_url=配置 base-uri?company_id=当前公司、h5_host="
					+ "base-uri host[:port]、verify_file_name=最新校验文件 basename+.txt（无 → 空串）。"
					+ "只读，无写副作用；GET 不触发类级 @ShopLog。@Activated(workwechat.config.info) 失败 → HTTP 200 + data.sta"
					+ "tus_code=500 + data.code（400500/400002/42014）。",
			operationId = "workwechat.config.info"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=配置结构（未配置返回默认空结构，不报错）。参数失败：data.status_code=422（company_id 缺失或无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatConfigGetSuccessEnvelopeDoc.class,
													WorkWechatConfigGetBizFailEnvelopeDoc.class,
													WorkWechatConfigGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置 corpid（secret 空串；token/aes_key 随机回显示例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"avatar_url\":\"\",\"bg_avatar_url\":\"\","
													+ "\"corpid\":\"ww1234567890abcdef\",\"agents\":{\"app\":{\"appid\":\"\",\"agent_id\":\"100"
													+ "0002\",\"secret\":\"\",\"token\":\"\",\"aes_key\":\"\"},\"customer\":{\"secret\":\"\",\""
													+ "token\":\"aB3xY9kQ2\",\"aes_key\":\"abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMN012\",\"URL"
													+ "\":\"https://admin.example.com/workwechat/customer/notify/ww1234567890abcdef\"},\"report"
													+ "\":{\"secret\":\"\",\"token\":\"\",\"aes_key\":\"\"},\"dianwu\":{\"agent_id\":\"\",\"sec"
													+ "ret\":\"\",\"h5_url\":\"https://h5.example.com/workwechat?company_id=1\",\"h5_host\":\"h"
													+ "5.example.com\",\"verify_file_name\":\"\"}}}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（默认空结构；URL corpid 段为空）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"avatar_url\":\"\",\"bg_avatar_url\":\"\","
													+ "\"corpid\":\"\",\"agents\":{\"app\":{\"appid\":\"\",\"agent_id\":\"\",\"secret\":\"\",\""
													+ "token\":\"\",\"aes_key\":\"\"},\"customer\":{\"secret\":\"\",\"token\":\"aB3xY9kQ2\",\"a"
													+ "es_key\":\"abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMN012\",\"URL\":\"https://admin.example"
													+ ".com/workwechat/customer/notify/\"},\"report\":{\"secret\":\"\",\"token\":\"\",\"aes_key"
													+ "\":\"\"},\"dianwu\":{\"agent_id\":\"\",\"secret\":\"\",\"h5_url\":\"https://h5.example.c"
													+ "om/workwechat?company_id=1\",\"h5_host\":\"h5.example.com\",\"verify_file_name\":\"\"}}}"
													+ "}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 缺失或无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【workwechat.config.info】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 属性非 Map（UnauthorizedException「未登录」，unauthorized=true 文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.config.info")
	@GetMapping(value = "/config", name = "获取企业微信配置")
	public ApiResult<Map<String, Object>> getConfig(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> result = workWechatConfigService.getViewConfig(companyId);

		Object agentsObj = result.get("agents");
		if (agentsObj instanceof Map<?, ?> agents) {
			Object customerObj = agents.get("customer");
			if (customerObj instanceof Map<?, ?> customerRaw && customerRaw.containsKey("URL")) {
				@SuppressWarnings("unchecked")
				Map<String, Object> customer = (Map<String, Object>) customerRaw;
				Object urlObj = customer.get("URL");
				String relativeUrl = urlObj == null ? "" : String.valueOf(urlObj);
				String fullUrl = request.getRequestURL().toString();
				int idx = fullUrl.indexOf("/workwechat/config");
				if (idx >= 0) {
					customer.put("URL", fullUrl.substring(0, idx) + relativeUrl);
				}
			}
		}

		return ApiResult.ok(result);
	}

	@Operation(
			summary = "保存企业微信配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401；"
					+ "company_id 缺失/非数字 → 嵌入 422「company_id 缺失或无效」；类级 DINGO/DINGO_422/unauthorized=true）。"
					+ "**@FlexibleBody(required=false) Map，仅 body 无 query 合并**；JSON body 非法 → 真实 400「请求体格式错误」。"
					+ "corpid 必填（trim 空白 → 422「企业微信corpid必填」；他企占用 → 422「该企业微信corpid已被其他企业使用」）；agents.app.app"
					+ "id 非空且他企占用 → 422「该企业微信appid已被其他企业使用」。**show 白名单保留但落库恒 1（输入被忽略，代码原样）**；agents 4 子对象字段缺席/null"
					+ " → 空串落库（String 化 trim）；avatar_url 等其余键不入库。"
					+ "副作用：写 3 个 Redis 键（config:{sha1(companyId)}/configcropid:{corpid}/configappid:{appid}=co"
					+ "mpanyId）+ corpid 变更时删除本企旧 corpid 索引；无 DB 写。"
					+ "成功 data=落库结构+补键（show/corpid/company_id/agents；**无 avatar 双键**；customer.URL 相对路径不拼 host；token/a"
					+ "es_key 空白随机回显；dianwu h5 三键）。POST 触发类级 @ShopLog。"
					+ "@Activated(workwechat.config.save) 失败 → HTTP 200 + data.status_code=500 + data.code（4005"
					+ "00/400002/42014）。",
			operationId = "workwechat.config.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "仅 body；corpid 必填；agents 4 子对象可缺席（空串落库）；show 输入被忽略",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WorkWechatConfigSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "config-save-body",
															summary = "保存 corpid + app/dianwu 应用",
															value =
													"{\"corpid\":\"ww1234567890abcdef\",\"show\":\"1\",\"agents\":{\"app\":{\"appid\":\"wx123"
													+ "4567890abcdef\",\"agent_id\":\"1000002\",\"secret\":\"app-secret\"},\"dianwu\":{\"agent_"
													+ "id\":\"1000003\",\"secret\":\"dianwu-secret\"}}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=落库结构+补键。参数/占用失败：data.status_code=422（company_id 缺失或无效 / corpid必填 / corpid・appid 他企占用 / 保存失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatConfigSetSuccessEnvelopeDoc.class,
													WorkWechatConfigSetBizFailEnvelopeDoc.class,
													WorkWechatConfigSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（落库结构 + 补键；URL 相对路径）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"show\":\"1\",\"corpid\":\"ww1234567890abcd"
													+ "ef\",\"company_id\":1,\"agents\":{\"app\":{\"appid\":\"wx1234567890abcdef\",\"agent_id\""
													+ ":\"1000002\",\"secret\":\"app-secret\",\"token\":\"\",\"aes_key\":\"\"},\"customer\":{\""
													+ "secret\":\"\",\"token\":\"aB3xY9kQ2\",\"aes_key\":\"abcdefghijklmnopqrstuvwxyzABCDEFGHIJ"
													+ "KLMN012\",\"URL\":\"/workwechat/customer/notify/ww1234567890abcdef\"},\"report\":{\"secr"
													+ "et\":\"\",\"token\":\"\",\"aes_key\":\"\"},\"dianwu\":{\"agent_id\":\"1000003\",\"secret"
													+ "\":\"dianwu-secret\",\"h5_url\":\"https://h5.example.com/workwechat?company_id=1\",\"h5_"
													+ "host\":\"h5.example.com\",\"verify_file_name\":\"\"}}}}"),
									@ExampleObject(
											name = "fail-corpid",
											summary = "corpid 必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业微信corpid必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-corpid-occupied",
											summary = "corpid 他企占用（嵌入 422）",
											value = "{\"data\":{\"message\":\"该企业微信corpid已被其他企业使用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【workwechat.config.save】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 属性非 Map（UnauthorizedException「未登录」，文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.config.save")
	@PostMapping(value = "/config", name = "保存企业微信配置")
	public ApiResult<Map<String, Object>> setConfig(@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> fullRequestBody = body == null ? Collections.emptyMap() : body;
		Map<String, Object> result = workWechatConfigService.saveWorkWechatConfig(companyId, fullRequestBody);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "获取企业微信通讯录",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map/company_id 缺"
					+ "失/非数字 → 真实 401「未登录」包装；类级 DINGO/DINGO_422/unauthorized=true）。无显式入参。"
					+ "配置校验：未配置 → 422「您还没有配置企业微信信息！」；corpid/agents.app/agent_id/secret 缺失各有专属 422 文案（**校验的是导购小程序"
					+ " app 而非 report**，代码原样）。企微 access_token 不可用 → 422「企业微信 access_token 不可用，请检查配置」。"
					+ "副作用：企微 department/list 只读查询（errcode 非 0 → 422「企业微信错误: errcode=..., errmsg=...」原文拼接；传输/JSON 异常 → 42"
					+ "2「企业微信接口调用失败」）；无本地写库。"
					+ "data=部门树数组：企微 department 行透传（固定可证键 id/parentid；其余键企微定义），按 id/parentid 组树，**children 条件键**（有子才出现）；无部门 →"
					+ " []。GET 不触发类级 @ShopLog。@Activated(workwechat.report.info) 失败 → HTTP 200 + data.status_co"
					+ "de=500 + data.code（400500/400002/42014）。",
			operationId = "workwechat.report.info"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=部门树数组（id/parentid/children 条件键 + 企微其余键透传；无部门 → []）。失败：data.status_code=422（配置系/token/企微错误原文）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatReportSuccessEnvelopeDoc.class,
													WorkWechatReportBizFailEnvelopeDoc.class,
													WorkWechatReportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "部门树（示例仅 id/parentid/children；企微其余键透传）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":1,\"parentid\":0,\"children\":[{\"id\":2,\"parentid\":1}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无部门（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-token",
											summary = "access_token 不可用（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业微信 access_token 不可用，请检查配置\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx",
											summary = "企微业务失败原文拼接（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业微信错误: errcode=60011, errmsg=no privilege\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【workwechat.report.info】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 缺失/company_id 缺失・非数字（UnauthorizedException「未登录」，文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.report.info")
	@GetMapping(value = "/report", name = "获取企业微信通讯录")
	public ApiResult<List<Map<String, Object>>> getReport(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		List<Map<String, Object>> tree = workWechatDepartmentTreeService.getDepartmentTree(companyId);
		return ApiResult.ok(tree);
	}

	@Operation(
			summary = "部门成员列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401；"
					+ "company_id 缺失/非数字 → 嵌入 422「company_id 缺失或无效」；类级 DINGO/DINGO_422/unauthorized=true）。"
					+ "路径 department_id：trim 后 Long 解析（**非整数 → 422「参数格式错误」**）。配置校验同通讯录端点（**校验导购小程序 app**，代码原样）。"
					+ "副作用：企微 user/list（department_id&**fetch_child=0 不含子部门**）只读查询；errcode 非 0 → 422「企业微信错误: errcode=."
					+ ".., errmsg=...」原文拼接；无本地写库。"
					+ "data=成员行数组：企微 userlist 行透传（固定可证键 userid）+ **恒追加 id=userid 同值重复键（代码原样）**；无成员 → []。GET 不触发类级 @ShopL"
					+ "og。@Activated(workwechat.report.userlists) 失败 → HTTP 200 + data.status_code=500 + data"
					+ ".code（400500/400002/42014）。",
			operationId = "workwechat.report.userlists",
			parameters = {
				@Parameter(name = "department_id", in = ParameterIn.PATH, required = true,
						description = "部门 id（trim 后须整数，否则 422「参数格式错误」）",
						example = "2", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=成员行数组（userid/id 重复键 + 企微其余键透传；无成员 → []）。失败：data.status_code=422（参数格式错误 / 配置系 / token / 企微错误原文）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatReportUsersSuccessEnvelopeDoc.class,
													WorkWechatReportUsersBizFailEnvelopeDoc.class,
													WorkWechatReportUsersActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "成员行（示例仅 userid/id；企微其余键透传）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"userid\":\"WangWu\",\"id\":\"WangWu\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无成员（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-param",
											summary = "department_id 非整数（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【workwechat.report.userlists】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 属性非 Map（UnauthorizedException「未登录」，文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.report.userlists")
	@GetMapping(value = "/report/{department_id}", name = "部门成员列表")
	public ApiResult<List<Map<String, Object>>> getReportUserLists(@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("department_id") String departmentIdRaw) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long departmentId;
		try {
			departmentId = Long.parseLong(departmentIdRaw == null ? "" : departmentIdRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数格式错误");
		}
		List<Map<String, Object>> data = workWechatReportUserListService.listUsersForDepartment(companyId,
				departmentId);
		return ApiResult.ok(data);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true
	)
	@Operation(
			summary = "同步部门到店铺",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map/company_id 缺"
					+ "失/非数字 → 真实 401「未登录」包装）。**方法级 DINGO/DINGO_400**（BadRequest → 嵌入 400；ResourceException → 嵌入"
					+ " 422）。@RequestParam 双参（form/query）：department_id **JSON 数组字符串**（空白 → 422「请至少选择一个部门」；对象形态 → 空列表；标"
					+ "量/非法 JSON/元素非对象 → 400「参数格式错误」；元素 id 须正整数否则 400「部门 id 无效」）；distributor_id 缺省 0（非整数 → 400）。"
					+ "**双分支**：distributor_id=0 → 按部门新建店铺（已绑定同部门的跳过；is_ziti=true/is_valid=true/占位 mobile {id}-{parentid}"
					+ "-{order}）；非 0 → 先解绑原店铺再把部门改绑到指定店铺。副作用：distribution 店铺 INSERT/UPDATE + 事件；data=各处理部门的店铺服务行数组（键随店铺详情服务；无处理"
					+ " → []）。POST 触发类级 @ShopLog。@Activated(workwechat.report.distributor.sync) 失败 → HTTP 200 + d"
					+ "ata.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "workwechat.report.distributor.sync",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "form/query 双参：distributor_id + department_id（部门对象 JSON 数组字符串）",
							content =
									@Content(
											mediaType = "application/x-www-form-urlencoded",
											schema = @Schema(implementation = WorkWechatSyncDistributorBodyDoc.class),
											examples =
													@ExampleObject(
															name = "sync-distributor-body",
															summary = "按部门新建店铺（department_id 为 JSON 数组字符串）",
															value =
													"{\"distributor_id\": \"0\", \"department_id\": \"[{\\\"id\\\": 2, \\\"parentid\\\": 1, "
													+ "\\\"order\\\": 100, \\\"name\\\": \\\"示例门店\\\"}]\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=店铺服务行数组（无处理 → []）。参数失败：data.status_code=400（参数格式错误 / 部门 id 无效）。业务失败：data.status_code=422（请至少选择一个部门 / 店铺服务校验文案）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatSyncDistributorSuccessEnvelopeDoc.class,
													WorkWechatSyncDistributorParamFailEnvelopeDoc.class,
													WorkWechatSyncDistributorBizFailEnvelopeDoc.class,
													WorkWechatSyncDistributorActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-skipped",
											summary = "部门已绑定跳过（data=[]；命中时为店铺详情行数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-param",
											summary = "参数格式错误（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数格式错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-dept-id",
											summary = "部门 id 无效（嵌入 400）",
											value = "{\"data\":{\"message\":\"部门 id 无效\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-empty-dept",
											summary = "请至少选择一个部门（嵌入 422）",
											value = "{\"data\":{\"message\":\"请至少选择一个部门\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【workwechat.report.distributor.sync】\",\"status_code\":5"
													+ "00,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 缺失/company_id 缺失・非数字（UnauthorizedException「未登录」，文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.report.distributor.sync")
	@PostMapping(value = "/report/syncDistributor", name = "同步部门到店铺")
	public ApiResult<List<Map<String, Object>>> syncDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "department_id", required = false, defaultValue = "") String departmentIdJson) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readCompanyId(ud);
		String requestLangTag = RequestLangTag.current(langueProperties);

		String deptTrimmed = departmentIdJson == null ? "" : departmentIdJson.trim();
		if (!StringUtils.hasText(deptTrimmed)) {
			throw new ResourceException("请至少选择一个部门");
		}

		List<Map<String, Object>> departments;
		try {
			JsonNode root = objectMapper.readTree(deptTrimmed);
			if (root == null) {
				throw new BadRequestException("参数格式错误");
			}
			if (root.isObject()) {
				departments = new ArrayList<>();
			} else if (root.isArray()) {
				departments = new ArrayList<>();
				for (JsonNode n : root) {
					if (n == null || !n.isObject()) {
						throw new BadRequestException("参数格式错误");
					}
					@SuppressWarnings("unchecked")
					Map<String, Object> m = objectMapper.convertValue(n, Map.class);
					departments.add(m);
				}
			} else {
				throw new BadRequestException("参数格式错误");
			}
		} catch (JsonProcessingException e) {
			throw new BadRequestException("参数格式错误");
		}

		String didRaw = distributorIdRaw == null ? "" : distributorIdRaw.trim();
		long distributorId = 0L;
		if (StringUtils.hasText(didRaw) && !"0".equals(didRaw)) {
			try {
				distributorId = Long.parseLong(didRaw);
			} catch (NumberFormatException e) {
				throw new BadRequestException("参数格式错误");
			}
		}

		List<Map<String, Object>> result;
		if (distributorId != 0L) {
			result = workWechatDistributorDepartmentSyncPort.updateDepartmentToDistributor(
					companyId, departments, distributorId, requestLangTag);
		} else {
			result = workWechatDistributorDepartmentSyncPort.syncDepartmentToDistributor(
					companyId, departments, requestLangTag);
		}
		return ApiResult.ok(result);
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true
	)
	@Operation(
			summary = "同步成员到导购",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map/company_id 缺"
					+ "失/非数字 → 真实 401「未登录」包装）。**方法级 DINGO/DINGO_400**（BadRequest → 嵌入 400；ResourceException → 嵌入"
					+ " 422）。@RequestParam 双参（form/query）：**user_ids 非空优先**（企微 userid 字符串 JSON 数组，逐个调企微 user/get；元素非字符串/非法"
					+ " → 400「参数格式错误」；对象形态 → 空列表）；空白走 department_id（Long 解析非整数 → 400；企微 user/list fetch_child=0）。"
					+ "同步规则：成员 mobile 空白跳过；main_department 未绑定店铺 → 422「企微成员{name}所属主部门尚未绑定店铺，无法同步」；手机号已绑管理员/核销员/其他类型 → 专属 422 文案（「已经已」"
					+ "拼写原样）；status=2 → is_valid=delete 否则 true。副作用：加密手机号匹配 upsert shop_salesperson（shopping_guide）+ 重建店铺关联（事务）。"
					+ "成功 data 恒 2 键：**update_salesperson_reulst（拼写原样 reulst）/create_salesperson_result**，元素恒 23 键（name/mob"
					+ "ile 解密明文）。POST 触发类级 @ShopLog。@Activated(workwechat.report.salesperson.sync) 失败 → HTTP 200"
					+ " + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "workwechat.report.salesperson.sync",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "form/query 双参：user_ids（JSON 字符串数组，优先）或 department_id",
							content =
									@Content(
											mediaType = "application/x-www-form-urlencoded",
											schema = @Schema(implementation = WorkWechatSyncSalespersonBodyDoc.class),
											examples =
													@ExampleObject(
															name = "sync-salesperson-body",
															summary = "按企微 userid 同步导购",
															value = "{\"department_id\": \"2\", \"user_ids\": \"[\\\"WangWu\\\"]\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={update_salesperson_reulst,create_salesperson_result}（元素 23 键）。参数失败：data.status_code=400（参数格式错误）。业务失败：data.status_code=422（主部门未绑定 / 手机号占用系 / 企微错误原文）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatSyncSalespersonSuccessEnvelopeDoc.class,
													WorkWechatSyncSalespersonParamFailEnvelopeDoc.class,
													WorkWechatSyncSalespersonBizFailEnvelopeDoc.class,
													WorkWechatSyncSalespersonActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-created",
											summary = "新建导购（23 键行；键名 reulst 拼写原样）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"update_salesperson_reulst\":[],\"create_sa"
													+ "lesperson_result\":[{\"salesperson_id\":\"12\",\"name\":\"王五\",\"mobile\":\"13700137000"
													+ "\",\"created_time\":\"1767225600\",\"salesperson_type\":\"shopping_guide\",\"company_id"
													+ "\":\"1\",\"user_id\":\"0\",\"child_count\":0,\"is_valid\":\"true\",\"shop_id\":\"5\",\"s"
													+ "hop_name\":\"示例门店\",\"number\":\"\",\"friend_count\":0,\"avatar\":null,\"work_userid\":"
													+ "\"WangWu\",\"work_configid\":null,\"work_qrcode_configid\":null,\"role\":\"\",\"salesper"
													+ "son_job\":\"\",\"employee_status\":1,\"created\":1767225600,\"updated\":1767225600,\"wor"
													+ "k_clear_userid\":null}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "成员均无手机号跳过（双空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"update_salesperson_reulst\":[],\"create_salesperson_result\":[]}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "参数格式错误（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数格式错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-mobile-bound",
											summary = "手机号已绑管理员（嵌入 422；文案原样）",
											value = "{\"data\":{\"message\":\"当前手机号已经已绑定为管理员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【workwechat.report.salesperson.sync】\",\"status_code\":5"
													+ "00,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 缺失/company_id 缺失・非数字（UnauthorizedException「未登录」，文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.report.salesperson.sync")
	@PostMapping(value = "/report/syncSalesperson", name = "同步成员到导购")
	public ApiResult<Map<String, Object>> syncSalesperson(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "department_id", required = false, defaultValue = "0") String departmentIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "user_ids", required = false, defaultValue = "") String userIdsJson) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readCompanyId(ud);

		String idsTrim = userIdsJson == null ? "" : userIdsJson.trim();
		List<Map<String, Object>> userData = new ArrayList<>();

		if (StringUtils.hasText(idsTrim)) {
			JsonNode root;
			try {
				root = objectMapper.readTree(idsTrim);
			} catch (JsonProcessingException e) {
				throw new BadRequestException("参数格式错误");
			}
			if (root == null) {
				throw new BadRequestException("参数格式错误");
			}
			if (root.isArray()) {
				for (JsonNode n : root) {
					if (n == null || !n.isTextual()) {
						throw new BadRequestException("参数格式错误");
					}
					String uid = n.asText();
					Map<String, Object> userArr = workWechatCorpUserApiService.getUser(companyId, uid);
					if (userArr != null && !userArr.isEmpty()) {
						userData.add(userArr);
					}
				}
			} else if (!root.isObject()) {
				throw new BadRequestException("参数格式错误");
			}
		} else {
			long departmentId;
			try {
				departmentId = Long.parseLong(departmentIdRaw == null ? "0" : departmentIdRaw.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("参数格式错误");
			}
			userData.addAll(workWechatCorpUserApiService.getDetailedDepartmentUsers(companyId, departmentId));
		}

		Map<String, Object> result = workWechatSalespersonSyncPort.syncUserToSalesperson(companyId, userData);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "导购企微关联",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；类级 DINGO/DINGO_422/unauthorized=true"
					+ "）。**本方法不读取 JWT company_id，查询不过滤公司（salespersonId 直查 work_wechat_rel，代码原样）**。"
					+ "path salespersonId / query page・page_size・is_friend・is_bind 均**宽松整数解析（非法 → 0）**；page_size>0 分页（id"
					+ " 倒序）否则全量；is_friend/is_bind truthy（非空白非 0）时按整数值过滤（非法 → 0 匹配 false）。"
					+ "data 恒 2 键 total_count/list（total=0 → list=[]）。行恒 13 键：is_friend/is_bind Boolean→1/0；work_userid"
					+ " 取导购信息；**user_info（45 键，含 password 列原样透出、nickname 恒空串、mobile/username 解密明文）/salesperson_info（24 键，n"
					+ "ame 与 salesman_name 重复键）无匹配 → []**。批量 members LIMIT 100。只读；GET 不触发类级 @ShopLog。"
					+ "@Activated(workwechat.rel.list) 失败 → HTTP 200 + data.status_code=500 + data.code（40050"
					+ "0/400002/42014）。",
			operationId = "workwechat.rel.list",
			parameters = {
				@Parameter(name = "salespersonId", in = ParameterIn.PATH, required = true,
						description = "导购 id（宽松解析：非整数 → 0 参与查询）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；非整数 → 0）", example = "1",
						schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "page_size", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；≤0 → 全量不分页）", example = "20",
						schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(name = "is_friend", in = ParameterIn.QUERY,
						description = "好友过滤（缺省 0=不过滤；truthy 时按整数值匹配，非法 → 0）", example = "0",
						schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "is_bind", in = ParameterIn.QUERY,
						description = "绑定过滤（缺省 0=不过滤；truthy 时按整数值匹配）", example = "0",
						schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行 13 键 + user_info 45 键/salesperson_info 24 键或 []）。无业务失败形态。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatRelListSuccessEnvelopeDoc.class,
													WorkWechatRelListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行 13 键 + 双信息子对象全量键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"comp"
													+ "any_id\":1,\"work_userid\":\"WangWu\",\"salesperson_id\":12,\"external_userid\":\"wmAbCd"
													+ "EfGh\",\"unionid\":\"oUnion123\",\"user_id\":1001,\"is_friend\":1,\"is_bind\":0,\"bound_"
													+ "time\":0,\"add_friend_time\":1767225600,\"user_info\":{\"user_id\":1001,\"company_id\":1"
													+ ",\"grade_id\":1,\"mobile\":\"13800138000\",\"user_card_code\":null,\"authorizer_appid\":"
													+ "null,\"wxa_appid\":null,\"source_id\":null,\"monitor_id\":null,\"latest_source_id\":null"
													+ ",\"latest_monitor_id\":null,\"created\":\"1767225600\",\"updated\":null,\"created_year\""
													+ ":2026,\"created_month\":12,\"created_day\":4,\"offline_card_code\":null,\"inviter_id\":n"
													+ "ull,\"source_from\":null,\"password\":null,\"disabled\":\"false\",\"use_point\":0,\"rema"
													+ "rks\":null,\"third_data\":null,\"region_mobile\":null,\"mobile_country_code\":null,\"reg"
													+ "_distributor\":null,\"reg_salesperson\":null,\"fp_salesperson\":null,\"has_fp\":\"false"
													+ "\",\"op_distributor\":null,\"username\":\"user1001\",\"name\":null,\"sex\":0,\"birthday"
													+ "\":null,\"address\":null,\"email\":null,\"industry\":null,\"income\":null,\"edu_backgrou"
													+ "nd\":null,\"habbit\":null,\"avatar\":null,\"unionid\":\"oUnion123\",\"open_id\":\"\",\"n"
													+ "ickname\":\"\"},\"salesperson_info\":{\"salesperson_id\":12,\"company_id\":1,\"shop_id\""
													+ ":\"5\",\"shop_name\":\"示例门店\",\"name\":\"王五\",\"mobile\":\"13700137000\",\"salesperson_t"
													+ "ype\":\"shopping_guide\",\"created_time\":\"1767225600\",\"user_id\":1001,\"child_count"
													+ "\":0,\"is_valid\":\"true\",\"role\":\"1\",\"number\":\"\",\"friend_count\":3,\"avatar\":"
													+ "null,\"work_userid\":\"WangWu\",\"work_clear_userid\":null,\"work_configid\":null,\"work"
													+ "_qrcode_configid\":null,\"salesperson_job\":\"\",\"employee_status\":1,\"created\":17672"
													+ "25600,\"updated\":null,\"salesman_name\":\"王五\"}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无关联（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【workwechat.rel.list】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。本方法不读 JWT 业务键。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.rel.list")
	@GetMapping(value = "/rellist/{salespersonId}", name = "导购企微关联")
	public ApiResult<Map<String, Object>> getWorkWechatList(
			@Parameter(hidden = true) @PathVariable("salespersonId") String salespersonId,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String page,
			@Parameter(hidden = true) @RequestParam(value = "page_size", required = false, defaultValue = "20") String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "is_friend", required = false, defaultValue = "0") String isFriend,
			@Parameter(hidden = true) @RequestParam(value = "is_bind", required = false, defaultValue = "0") String isBind) {
		Map<String, Object> data = workWechatRelListService.getWorkWechatRelList(salespersonId, page, pageSize, isFriend,
				isBind);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "导购企微关联日志",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；类级 DINGO/DINGO_422/unauthorized=true"
					+ "）。**本方法不读取 JWT company_id，查询不过滤公司（userId 直查 work_wechat_rel_logs，代码原样）**。"
					+ "path userId / query page・page_size・is_friend 均宽松整数解析（非法 → 0）；page_size>0 分页（id 倒序）否则全量；is_fr"
					+ "iend truthy 时按整数值过滤。data 恒 2 键 total_count/list（total=0 → list=[]）。"
					+ "行恒 10 键 + 条件键 log_type：**原 remarks 含冒号 → 首段 log_type、第 2 段 remarks（其余段丢弃，代码原样）**；无冒号 → remarks 原样无 l"
					+ "og_type。is_friend Boolean→1/0；salesperson_info 复用关联列表 24 键行（无匹配 → []）。只读；GET 不触发类级 @ShopLog。"
					+ "@Activated(workwechat.rel.log) 失败 → HTTP 200 + data.status_code=500 + data.code（400500"
					+ "/400002/42014）。",
			operationId = "workwechat.rel.log",
			parameters = {
				@Parameter(name = "userId", in = ParameterIn.PATH, required = true,
						description = "会员 id（宽松解析：非整数 → 0 参与查询）",
						example = "1001", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；非整数 → 0）", example = "1",
						schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "page_size", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；≤0 → 全量不分页）", example = "20",
						schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(name = "is_friend", in = ParameterIn.QUERY,
						description = "好友过滤（缺省 0=不过滤；truthy 时按整数值匹配）", example = "0",
						schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行 10 键+条件 log_type + salesperson_info 24 键或 []）。无业务失败形态。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatRelLogsSuccessEnvelopeDoc.class,
													WorkWechatRelLogsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（remarks 冒号拆分出 log_type；示例值为构造样例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"comp"
													+ "any_id\":1,\"work_userid\":\"WangWu\",\"salesperson_id\":12,\"external_userid\":\"wmAbCd"
													+ "EfGh\",\"unionid\":\"oUnion123\",\"user_id\":1001,\"is_friend\":1,\"created\":1767225600"
													+ ",\"remarks\":\"导购员外部联系人添加好友关系\",\"log_type\":\"add_friend\",\"salesperson_info\":{\"sale"
													+ "sperson_id\":12,\"company_id\":1,\"shop_id\":\"5\",\"shop_name\":\"示例门店\",\"name\":\"王五"
													+ "\",\"mobile\":\"13700137000\",\"salesperson_type\":\"shopping_guide\",\"created_time\":"
													+ "\"1767225600\",\"user_id\":1001,\"child_count\":0,\"is_valid\":\"true\",\"role\":\"1\","
													+ "\"number\":\"\",\"friend_count\":3,\"avatar\":null,\"work_userid\":\"WangWu\",\"work_cle"
													+ "ar_userid\":null,\"work_configid\":null,\"work_qrcode_configid\":null,\"salesperson_job"
													+ "\":\"\",\"employee_status\":1,\"created\":1767225600,\"updated\":null,\"salesman_name\":"
													+ "\"王五\"}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无日志（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【workwechat.rel.log】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。本方法不读 JWT 业务键。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.rel.log")
	@GetMapping(value = "/rellogs/{userId}", name = "导购企微关联日志")
	public ApiResult<Map<String, Object>> getWorkWechatLogsList(
			@Parameter(hidden = true) @PathVariable("userId") String userId,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String page,
			@Parameter(hidden = true) @RequestParam(value = "page_size", required = false, defaultValue = "20") String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "is_friend", required = false, defaultValue = "0") String isFriend) {
		return ApiResult.ok(
				workWechatRelLogsListService.getWorkWechatRelLogsList(userId, page, pageSize, isFriend));
	}

	@Operation(
			summary = "JsSDK",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401；"
					+ "company_id 缺失/非数字 → 嵌入 422「company_id 缺失或无效」；类级 DINGO/DINGO_422/unauthorized=true）。"
					+ "**@FlexibleBody(required=false) Map，仅读 body.url（无 query 合并）**：String 化 trim 空白 → 422「当前页面url必填」；"
					+ "JSON body 非法 → 真实 400。配置校验：未配置 → 422「您还没有配置企业微信信息！」；corpid/agents.dianwu/agent_id/secret 缺"
					+ "失各有专属 422 文案。副作用：企微 gettoken + get_jsapi_ticket（**ticket Redis 缓存 7000 秒**，键 sha1(corpid|agentI"
					+ "d)）；企微调用异常统一 422「企业微信接口调用失败」；无 DB 写。"
					+ "成功 data=wx.config 参数恒 9 键：beta/debug 恒 false、jsApiList/openTagList 恒空数组、appId=corpid、nonceSt"
					+ "r 随机 16 位、timestamp 当前秒、url 回显、signature=SHA1(jsapi_ticket&noncestr&timestamp&url)。"
					+ "POST 触发类级 @ShopLog。@Activated(workwechat.distributor.js.config) 失败 → HTTP 200 + data.st"
					+ "atus_code=500 + data.code（400500/400002/42014）。",
			operationId = "workwechat.distributor.js.config",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "仅 body.url（当前页面完整 URL，参与签名）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WorkWechatJsConfigBodyDoc.class),
											examples =
													@ExampleObject(
															name = "js-config-body",
															summary = "为当前页面生成 wx.config",
															value = "{\"url\":\"https://h5.example.com/workwechat?company_id=1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=wx.config 参数（恒 9 键）。参数/配置/企微失败：data.status_code=422（url必填 / 配置缺失系文案 / 企业微信接口调用失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatJsConfigSuccessEnvelopeDoc.class,
													WorkWechatJsConfigBizFailEnvelopeDoc.class,
													WorkWechatJsConfigActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "wx.config 参数（signature 为构造样例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"beta\":false,\"debug\":false,\"jsApiList\""
													+ ":[],\"openTagList\":[],\"appId\":\"ww1234567890abcdef\",\"nonceStr\":\"aB3xY9kQ2mNpLwRt"
													+ "\",\"timestamp\":1767225600,\"url\":\"https://h5.example.com/workwechat?company_id=1\","
													+ "\"signature\":\"0f9de62fce790f9a083d5c99e95740ceb90c27ed\"}}"),
									@ExampleObject(
											name = "fail-url",
											summary = "当前页面url必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前页面url必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-config",
											summary = "未配置企业微信（嵌入 422）",
											value = "{\"data\":{\"message\":\"您还没有配置企业微信信息！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【workwechat.distributor.js.config】\",\"status_code\":500"
													+ ",\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 属性非 Map（UnauthorizedException「未登录」，文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.distributor.js.config")
	@PostMapping(value = "/distributor/js/config", name = "JsSDK")
	public ApiResult<Map<String, Object>> getDistributorJsConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Object urlObj = body == null ? null : body.get("url");
		String url = urlObj == null ? "" : String.valueOf(urlObj).trim();
		if (!StringUtils.hasText(url)) {
			throw new BadRequestException("当前页面url必填");
		}
		Map<String, Object> result = workWechatDistributorJsSdkService.buildDistributorJsConfig(companyId, url);
		return ApiResult.ok(result);
	}

	@Operation(
			summary = "校验域名文件",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401；"
					+ "company_id/operator_id 缺失/非数字 → 嵌入 422「{key} 缺失或无效」；类级 DINGO/DINGO_422/unauthorized=true）。"
					+ "**multipart file part**（@RequestParam MultipartFile，无 consumes 限定）：缺失/空 → 422「请选择上传文件」；扩展名须 txt"
					+ "（大小写不敏感）；**>5000 字节 → 422「上传文件过大」**；文件名须 ^[a-zA-Z0-9_]{10,50}\\.txt$（否则 422「不允许的文件名」）；UTF-8"
					+ " 读取失败 → 422「读取上传文件失败」。"
					+ "副作用：按文件名 stem **全局唯一 upsert work_wechat_verify_domain_file**（他企同名 → 422「验证文件名已被占用」；本企已有 →"
					+ " 更新 contents/updated，0 行 → 422「未查询到更新数据」；否则插入）；内容供域名校验文件下载与 JsSDK verify_file_name 展示。"
					+ "成功为标准 ApiResult {code:200,msg:success,data:{status:true}}。POST 触发类级 @ShopLog。"
					+ "@Activated(workwechat.domain.verify) 失败 → HTTP 200 + data.status_code=500 + data.code（4005"
					+ "00/400002/42014）。",
			operationId = "workwechat.domain.verify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "multipart file part（企微域名校验 txt；文件名 [a-zA-Z0-9_]{10,50}.txt；≤5000 字节）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = WorkWechatDomainVerifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "verify-file-body",
															summary = "上传企微域名校验 txt（file 为二进制 part）",
															value = "{\"file\":\"(binary)\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/占用失败：data.status_code=422（JWT 键缺失 / 文件系文案 / 验证文件名已被占用 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WorkWechatDomainVerifySuccessEnvelopeDoc.class,
													WorkWechatDomainVerifyBizFailEnvelopeDoc.class,
													WorkWechatDomainVerifyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-filename",
											summary = "不允许的文件名（嵌入 422）",
											value = "{\"data\":{\"message\":\"不允许的文件名\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-occupied",
											summary = "验证文件名他企占用（嵌入 422）",
											value = "{\"data\":{\"message\":\"验证文件名已被占用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【workwechat.domain.verify】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器或 JWT 属性非 Map（UnauthorizedException「未登录」，文案不透传）→ Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WorkWechatAuthFailDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = WorkWechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "workwechat.domain.verify")
	@PostMapping(value = "/domain/verify", name = "校验域名文件")
	public ApiResult<Map<String, Object>> verifyDomain(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "file", required = false) MultipartFile file) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long operatorId = readRequiredLong(ud, "operator_id");

		if (file == null || file.isEmpty()) {
			throw new BadRequestException("请选择上传文件");
		}
		String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
		if (ext == null || !"txt".equalsIgnoreCase(ext)) {
			throw new BadRequestException("上传文件只支持 txt 格式");
		}
		if (file.getSize() > 5000) {
			throw new BadRequestException("上传文件过大");
		}
		String fileName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
		Matcher matcher = VERIFY_DOMAIN_FILENAME.matcher(fileName);
		if (!matcher.matches()) {
			throw new BadRequestException("不允许的文件名");
		}
		String stem = matcher.group(1);
		String contents;
		try {
			contents = new String(file.getBytes(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new BadRequestException("读取上传文件失败");
		}

		workWechatVerifyDomainFileService.saveVerifyInfo(companyId, operatorId, stem, contents);
		return ApiResult.ok(Map.of("status", true));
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

	private static long readCompanyId(Map<?, ?> ud) {
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("未登录");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

}
