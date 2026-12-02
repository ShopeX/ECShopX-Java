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

package cn.shopex.ecshopx.members.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersSubscribeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersSubscribeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.service.admin.MembersSubscribeNoticeListService;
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
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-会员订阅", description = "会员订阅通知列表（members subscribe notice）")
@RestController("membersAdminV1Subscribe")
@RequestMapping("/api/v1/members/subscribe")
public class MembersSubscribeController {

	private final MembersSubscribeNoticeListService membersSubscribeNoticeListService;

	public MembersSubscribeController(MembersSubscribeNoticeListService membersSubscribeNoticeListService) {
		this.membersSubscribeNoticeListService = membersSubscribeNoticeListService;
	}

	@Operation(
			summary = "订阅列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **仅 Operator JWT**（OPERATOR_JWT_USER_DATA 属性缺失/非 Map，或 company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "query 7 键（均可选）：time_start_begin/time_start_end（宽松数字/MySQL 前导数字解析为 Unix 秒；"
							+ "**begin 有效而 end 缺失/无效 → created<=NULL 恒空结果**）、sub_type（缺省 goods）、"
							+ "rel_id（前导数字 ≠0 → 精确）、sub_status（键存在且非空 → 精确 NO/SUCCESS/ERROR）、"
							+ "page（looseInt 缺省 1，非数字 → 0）、pageSize（looseInt 缺省 20，非数字 → 0；≤0 → 返回全部）。"
							+ "排序 created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（int）/list；"
							+ "行 13 基础键 + username（user_id≠0：members_info 优先/members 兜底/\"匿名\"，库内原值）+ item_name（仅 goods：商品名多语言，查无 \"\"）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读）。"
							+ "@Activated(member.subscribe.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.subscribe.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 15 schema 键）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersSubscribeListSuccessEnvelopeDoc.class,
													MembersSubscribeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（行键节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"sub_id\":1,\"company_id\":1,"
															+ "\"user_id\":1001,\"open_id\":\"\",\"rel_id\":1,\"sub_type\":\"goods\",\"remarks\":\"\","
															+ "\"sub_status\":\"NO\",\"err_reason\":\"\",\"updated\":1700000000,\"created\":1700000000,"
															+ "\"source\":\"wechat\",\"distributor_id\":0,\"username\":\"张三\",\"item_name\":\"示例商品\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据/begin 有效 end 缺失（list 恒 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.subscribe.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id null/非数字抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "创建开始（Unix 秒；宽松数字/前导数字解析；有效而 end 缺失/无效 → 恒空结果）",
			schema = @Schema(type = "string"), example = "1700000000")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "创建结束（Unix 秒；仅 begin 有效时生效；缺失/无效 → created<=NULL 恒空）",
			schema = @Schema(type = "string"), example = "1800000000")
	@Parameter(in = ParameterIn.QUERY, name = "sub_type", required = false,
			description = "订阅类型（缺省 goods；精确匹配）",
			schema = @Schema(type = "string", defaultValue = "goods"), example = "goods")
	@Parameter(in = ParameterIn.QUERY, name = "rel_id", required = false,
			description = "关联 ID（前导数字解析 ≠0 → 精确；goods 时为商品 ID）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "sub_status", required = false,
			description = "通知状态（键存在且非空 → 精确：NO/SUCCESS/ERROR）",
			schema = @Schema(type = "string"), example = "NO")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（looseInt 缺省 1；非数字 → 0；OFFSET=max(0,(page-1)*pageSize)）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（looseInt 缺省 20；非数字 → 0；≤0 → 返回全部）",
			schema = @Schema(type = "integer", defaultValue = "20"), example = "20")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.subscribe.list")
	@GetMapping(value = "/list", name = "订阅列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getLists(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> map = (Map<?, ?>) attr;
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> body = membersSubscribeNoticeListService.getLists(companyId, request);
		return ResponseEntity.ok(ApiResult.ok(body));
	}
}
