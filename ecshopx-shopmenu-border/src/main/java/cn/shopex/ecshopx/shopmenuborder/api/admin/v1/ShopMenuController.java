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

package cn.shopex.ecshopx.shopmenuborder.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.shopmenuborder.service.ShopMenuCreateService;
import cn.shopex.ecshopx.shopmenuborder.service.ShopMenuDeleteService;
import cn.shopex.ecshopx.shopmenuborder.service.ShopMenuExportService;
import cn.shopex.ecshopx.shopmenuborder.service.ShopMenuQueryService;
import cn.shopex.ecshopx.shopmenuborder.service.ShopMenuUpdateService;
import cn.shopex.ecshopx.shopmenuborder.service.ShopMenuUploadService;
import cn.shopex.ecshopx.shopmenuborder.service.dto.BorderShopMenuCreateInput;
import cn.shopex.ecshopx.shopmenuborder.service.dto.BorderShopMenuUpdateInput;
import cn.shopex.ecshopx.shopmenuborder.service.dto.ShopMenuCreateAuditContext;
import cn.shopex.ecshopx.superadmin.domain.ShopMenu;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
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
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderAddBodyDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderAddBizFailEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderUpdateBodyDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderDownSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderDownActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderUploadBodyDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderUploadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderUploadBizFailEnvelopeDoc;
import cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc.ShopmenuBorderUploadActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-平台菜单", description = "平台级 shop_menu 管理（shopmenu-border：查询/增改删/导入导出）")
@RestController("shopmenuBorderAdminV1")
@RequestMapping("/api/v1")
public class ShopMenuController {

	private final ShopMenuUploadService shopMenuUploadService;
	private final ShopMenuCreateService shopMenuCreateService;
	private final ShopMenuDeleteService shopMenuDeleteService;
	private final ShopMenuUpdateService shopMenuUpdateService;
	private final ShopMenuQueryService shopMenuQueryService;
	private final ShopMenuExportService shopMenuExportService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;
	private final LangueProperties langueProperties;

	public ShopMenuController(
			ShopMenuUploadService shopMenuUploadService,
			ShopMenuCreateService shopMenuCreateService,
			ShopMenuDeleteService shopMenuDeleteService,
			ShopMenuUpdateService shopMenuUpdateService,
			ShopMenuQueryService shopMenuQueryService,
			ShopMenuExportService shopMenuExportService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper,
			LangueProperties langueProperties) {
		this.shopMenuUploadService = shopMenuUploadService;
		this.shopMenuCreateService = shopMenuCreateService;
		this.shopMenuDeleteService = shopMenuDeleteService;
		this.shopMenuUpdateService = shopMenuUpdateService;
		this.shopMenuQueryService = shopMenuQueryService;
		this.shopMenuExportService = shopMenuExportService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "获取平台菜单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **unaut"
					+ "horized=true → 真实 401 包装 code=401001**）。只读，无写副作用。**version 经 request.getParameter 读取（不在签"
					+ "名）**：键缺失 → 1；显式空白/非整数 → **200 成功 {tree:[],list:[]}**（非报错）。country_code 决定名称译文语言（缺失回退请求语言"
					+ "/默认，clamp 到支持语言）。数据源 shop_menu：**company_id=0（平台级）** AND disabled=false AND version=? OR"
					+ "DER BY pid,sort **LIMIT 1000**。成功为标准 ApiResult {code:200,msg:success,data:{tree,list}}：t"
					+ "ree 仅 is_show 真值行（children 自相似结构，menu_type 仅深度≤2 节点）；list 恒 20 键（含 parent_name/isChildre"
					+ "nMenu/level/menu_type；is_show=false 行仍在 list）；name 请求语言译文覆盖并附条件键 name_lang；menu_type 值域 "
					+ "all/b2c/platform/standard/in_purchase（无关联默认 [\"all\"]）。@Activated(super.admin.shopmenu.g"
					+ "et) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "super.admin.shopmenu.get",
			parameters = {
				@Parameter(name = "version", in = ParameterIn.QUERY,
						description = "菜单版本（**键缺失 → 1**；显式空白/非整数 → 200 空结果 {tree:[],list:[]}）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "名称译文语言（如 zh-CN/en-US；clamp 到支持语言；缺失回退请求语言/默认）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={tree,list}"
								+ "（version 显式非法或无匹配行时两者均 []）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShopmenuBorderGetSuccessEnvelopeDoc.class,
													ShopmenuBorderGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两级菜单（tree 含 children；list 两行）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tree\":[{\"shopmenu_id\":101,\"company_id"
													+ "\":0,\"name\":\"商品管理\",\"url\":\"/goods\",\"sort\":1,\"is_menu\":true,\"pid\":0,\"apis\""
													+ ":\"goods.list,goods.get\",\"icon\":\"goods\",\"is_show\":true,\"alias_name\":\"goods.man"
													+ "age\",\"version\":1,\"disabled\":false,\"created\":1700000000,\"updated\":1700000000,\"n"
													+ "ame_lang\":{\"zh-CN\":\"商品管理\"},\"level\":1,\"isChildrenMenu\":true,\"menu_type\":[\"all"
													+ "\"],\"children\":[{\"shopmenu_id\":102,\"company_id\":0,\"name\":\"商品列表\",\"url\":\"/goo"
													+ "ds/list\",\"sort\":1,\"is_menu\":true,\"pid\":101,\"apis\":\"goods.list\",\"icon\":\"\","
													+ "\"is_show\":true,\"alias_name\":\"goods.list\",\"version\":1,\"disabled\":false,\"create"
													+ "d\":1700000000,\"updated\":1700000000,\"level\":2,\"isChildrenMenu\":false,\"menu_type\""
													+ ":[\"all\"]}]}],\"list\":[{\"shopmenu_id\":101,\"company_id\":0,\"name\":\"商品管理\",\"url\""
													+ ":\"/goods\",\"sort\":1,\"is_menu\":true,\"pid\":0,\"apis\":\"goods.list,goods.get\",\"ic"
													+ "on\":\"goods\",\"is_show\":true,\"alias_name\":\"goods.manage\",\"version\":1,\"disabled"
													+ "\":false,\"created\":1700000000,\"updated\":1700000000,\"name_lang\":{\"zh-CN\":\"商品管理\""
													+ "},\"level\":1,\"parent_name\":\"无\",\"isChildrenMenu\":true,\"menu_type\":[\"all\"]},{\""
													+ "shopmenu_id\":102,\"company_id\":0,\"name\":\"商品列表\",\"url\":\"/goods/list\",\"sort\":1,"
													+ "\"is_menu\":true,\"pid\":101,\"apis\":\"goods.list\",\"icon\":\"\",\"is_show\":true,\"al"
													+ "ias_name\":\"goods.list\",\"version\":1,\"disabled\":false,\"created\":1700000000,\"upda"
													+ "ted\":1700000000,\"level\":2,\"parent_name\":\"商品管理\",\"isChildrenMenu\":false,\"menu_ty"
													+ "pe\":[\"all\"]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "version 非法/无匹配（空结果）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"tree\":[],\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【super.admin.shopmenu.get】\",\"status_code\":500,\"code"
													+ "\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案「未登录」被替换）。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（译文读失败静默）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "super.admin.shopmenu.get")
	@GetMapping("/shopmenu")
	public ResponseEntity<ApiResult<Map<String, Object>>> getShopMenu(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		// Default version=1 only applies when the key is absent; explicit empty or non-int yields no rows.
		String versionRaw = request.getParameter("version");
		int version;
		if (versionRaw == null) {
			version = 1;
		} else {
			String trimmed = versionRaw.trim();
			if (!StringUtils.hasText(trimmed)) {
				return ResponseEntity.ok(ApiResult.ok(Map.of("tree", List.of(), "list", List.of())));
			}
			try {
				version = Integer.parseInt(trimmed);
			} catch (NumberFormatException e) {
				return ResponseEntity.ok(ApiResult.ok(Map.of("tree", List.of(), "list", List.of())));
			}
		}
		String requestLang =
				RequestCountryCode.resolve(langueProperties, request.getParameter("country_code"));
		Map<String, Object> result = shopMenuQueryService.getBorderShopMenu(version, requestLang);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "新增平台菜单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → unautho"
					+ "rized=true → 真实 401 包装 code=401001）。**@FlexibleBody(required=false) Map；JSON 请求 = 非空 que"
					+ "ry 单值 + body（body 覆盖同名 query）；非 JSON 仅 body**；company_id 恒强制 0（平台级）。alias_name 必填非空（422「"
					+ "菜单唯一标识不能为空」）；同 version+alias 且类型集合相交（任一侧含 all 即相交）→ 422「已经相同的菜单唯一标识」；pid≠0 时父须存在且为菜单项、子类"
					+ "型须在父范围内（各 422 文案见 BizFailData）；menu_type 须 JSON 字符串数组（否则 422）；shopmenu_id 可选指定主键（非整数 → 4"
					+ "22「shopmenu_id 格式错误」；缺省自增 max+1）。is_menu/is_show 缺省 true（真值 true/非零/1/yes）；disabled 缺省 f"
					+ "alse（**仅 trim 后字符串 true 才禁用**）；name 键存在即写多语言表，**仅默认语种写主表 name**。**业务失败经控制器 catch → HTTP "
					+ "200 {data:{message,status_code:422}}**（区别拦截器/校验失败）。成功为标准 ApiResult {code:200,msg:success"
					+ ",data}（新增行恒 15 键）。副作用（TransactionTemplate）：INSERT shop_menu + 逐类型 INSERT rel_type + name"
					+ " 多语言 UPSERT；is_show 显式假值追加隐藏审计日志文件；成功后写操作员日志（均失败静默）。POST 触发 @ShopLog。@Activated(super.ad"
					+ "min.shopmenu.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "super.admin.shopmenu.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ShopmenuBorderAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add-body",
															summary = "新增顶级菜单（键亦可走 query，body 优先）",
													value =
													"{\"alias_name\":\"goods.manage\",\"name\":\"商品管理\",\"url\":\"/goods\",\"pid\":0,\"sort\""
													+ ":1,\"version\":1,\"menu_type\":[\"all\"],\"apis\":\"goods.list,goods.get\",\"icon\":\"go"
													+ "ods\",\"is_show\":\"true\",\"is_menu\":\"true\",\"disabled\":\"false\",\"country_code\":"
													+ "\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 15 键新增行。"
								+ "业务/参数失败（控制器 catch）：{data:{message,status_code:422}}。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShopmenuBorderAddSuccessEnvelopeDoc.class,
													ShopmenuBorderAddBizFailEnvelopeDoc.class,
													ShopmenuBorderAddActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（15 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"shopmenu_id\":101,\"company_id\":0,\"name"
													+ "\":\"商品管理\",\"url\":\"/goods\",\"sort\":1,\"is_menu\":true,\"pid\":0,\"apis\":\"goods.li"
													+ "st,goods.get\",\"icon\":\"goods\",\"is_show\":true,\"alias_name\":\"goods.manage\",\"ver"
													+ "sion\":1,\"disabled\":false,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-alias",
											summary = "alias 冲突（嵌入 422）",
											value = "{\"data\":{\"message\":\"已经相同的菜单唯一标识\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "alias_name 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"菜单唯一标识不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【super.admin.shopmenu.add】\",\"status_code\":500,\"code"
													+ "\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → unauthorized=true 包装 "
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；指定 shopmenu_id 主键重复等 DB 异常（事务回滚后）走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "super.admin.shopmenu.add")
	@PostMapping("/shopmenu")
	public ResponseEntity<?> addShopMenu(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeAddShopMenuInput(request, body);

		Object rawJwt = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		Object verObj = merged.get("version");
		int versionDefault = 1;
		if (verObj instanceof Number n) {
			versionDefault = n.intValue();
		} else if (verObj != null && StringUtils.hasText(verObj.toString())) {
			try {
				versionDefault = Integer.parseInt(verObj.toString().trim());
			} catch (NumberFormatException ignored) {
			}
		}
		merged.put("version", versionDefault);
		merged.put("company_id", 0);

		try {
			List<String> menuTypeNames = parseMenuTypeNames(merged.get("menu_type"));

			Long shopmenuId = parseOptionalLongKey(merged, "shopmenu_id");
			Long pid = parseLongWithDefault(merged, "pid", 0L);
			Integer sort = parseIntegerWithDefault(merged, "sort", 1);

			String aliasName = stringVal(merged.get("alias_name"));

			BorderShopMenuCreateInput input = new BorderShopMenuCreateInput(
					shopmenuId,
					0,
					pid,
					sort,
					versionDefault,
					aliasName,
					menuTypeNames,
					merged.containsKey("name"),
					stringVal(merged.get("name")),
					merged.containsKey("url"),
					stringVal(merged.get("url")),
					merged.containsKey("apis"),
					merged.get("apis") != null ? merged.get("apis").toString() : null,
					merged.containsKey("icon"),
					stringVal(merged.get("icon")),
					merged.containsKey("is_show"),
					merged.get("is_show"),
					merged.containsKey("is_menu"),
					merged.get("is_menu"),
					merged.containsKey("disabled"),
					merged.get("disabled"),
					RequestCountryCode.resolve(langueProperties, merged));

			String userId = ud.get("operator_id") != null ? String.valueOf(ud.get("operator_id")) : "";
			Map<String, Object> requestSnapshot = new LinkedHashMap<>(merged);
			ShopMenuCreateAuditContext ctx =
					new ShopMenuCreateAuditContext(clientIp(request), userId, requestSnapshot);

			ShopMenu created = shopMenuCreateService.createFromBorderRequest(input, ctx);
			Map<String, Object> menuMap = shopMenuToSnakeMap(created);

			appendOperatorLog(request, ud, merged, "/api/v1/shopmenu", "新增菜单");

			return ResponseEntity.ok(ApiResult.ok(menuMap));
		} catch (ResourceException e) {
			return dingoStyleFromResourceException(e);
		} catch (BadRequestException e) {
			return dingoStyleFromBadRequestAddShopMenu(e);
		}
	}

	private static Map<String, Object> shopMenuToSnakeMap(ShopMenu m) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("shopmenu_id", m.getShopmenuId());
		map.put("company_id", m.getCompanyId());
		map.put("name", m.getName());
		map.put("url", m.getUrl());
		map.put("sort", m.getSort());
		map.put("is_menu", m.getIsMenu());
		map.put("pid", m.getPid());
		map.put("apis", m.getApis());
		map.put("icon", m.getIcon());
		map.put("is_show", m.getIsShow());
		map.put("alias_name", m.getAliasName());
		map.put("version", m.getVersion());
		map.put("disabled", m.getDisabled());
		map.put("created", m.getCreated());
		map.put("updated", m.getUpdated());
		return map;
	}

	private void appendOperatorLog(
			HttpServletRequest request,
			Map<?, ?> ud,
			Map<String, Object> merged,
			String requestUri,
			String operatorName) {
		long companyId = toLong(ud.get("company_id"));
		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", requestUri);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", request.getQueryString() != null ? request.getQueryString() : "");
		}
		logCtx.put("operator_name", operatorName);
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			try {
				logCtx.put(
						"merchant_id",
						merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
			} catch (Exception ignored) {
			}
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}
	}

	private Map<String, Object> mergeAddShopMenuInput(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToSingleValues(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static List<String> parseMenuTypeNames(Object raw) {
		if (raw == null) {
			return List.of();
		}
		if (!(raw instanceof List<?> list)) {
			throw new BadRequestException("menu_type 须为 JSON 字符串数组");
		}
		List<String> out = new ArrayList<>();
		for (Object el : list) {
			if (!(el instanceof String s)) {
				throw new BadRequestException("menu_type 须为 JSON 字符串数组");
			}
			out.add(s);
		}
		return out;
	}

	private static Long parseOptionalLongKey(Map<String, Object> merged, String key) {
		if (!merged.containsKey(key)) {
			return null;
		}
		Object v = merged.get(key);
		if (v == null) {
			return null;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		String s = v.toString().trim();
		if (!StringUtils.hasText(s)) {
			return null;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			throw new BadRequestException(key + " 格式错误");
		}
	}

	private static long parseRequiredShopmenuId(Map<String, Object> merged) {
		if (!merged.containsKey("shopmenu_id")) {
			throw new BadRequestException("缺少必填字段: shopmenu_id");
		}
		Object v = merged.get("shopmenu_id");
		if (v == null) {
			throw new BadRequestException("缺少必填字段: shopmenu_id");
		}
		long id;
		if (v instanceof Number n) {
			id = n.longValue();
		} else {
			String s = v.toString().trim();
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException("缺少必填字段: shopmenu_id");
			}
			try {
				id = Long.parseLong(s);
			} catch (NumberFormatException e) {
				throw new BadRequestException("缺少必填字段: shopmenu_id");
			}
		}
		if (id <= 0L) {
			throw new BadRequestException("缺少必填字段: shopmenu_id");
		}
		return id;
	}

	private static Integer parseOptionalIntegerKey(Map<String, Object> merged, String key) {
		if (!merged.containsKey(key)) {
			return null;
		}
		Object v = merged.get(key);
		if (v == null) {
			return null;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		String s = v.toString().trim();
		if (!StringUtils.hasText(s)) {
			return null;
		}
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException e) {
			throw new BadRequestException(key + " 格式错误");
		}
	}

	private static long parseLongWithDefault(Map<String, Object> merged, String key, long def) {
		if (!merged.containsKey(key) || merged.get(key) == null) {
			return def;
		}
		Object v = merged.get(key);
		if (v instanceof Number n) {
			return n.longValue();
		}
		String s = v.toString().trim();
		if (!StringUtils.hasText(s)) {
			return def;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static Integer parseIntegerWithDefault(Map<String, Object> merged, String key, int def) {
		if (!merged.containsKey(key) || merged.get(key) == null) {
			return def;
		}
		Object v = merged.get(key);
		if (v instanceof Number n) {
			return n.intValue();
		}
		String s = v.toString().trim();
		if (!StringUtils.hasText(s)) {
			return def;
		}
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static String stringVal(Object o) {
		if (o == null) {
			return null;
		}
		return o.toString();
	}

	@Operation(
			summary = "更新平台菜单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → unautho"
					+ "rized=true → 真实 401 包装 code=401001）。**@FlexibleBody(required=false) Map；合并规则同新增（JSON que"
					+ "ry+body，body 优先）**；company_id 恒强制 0。shopmenu_id 必填>0（否则 422「缺少必填字段: shopmenu_id」）；**逐键 h"
					+ "as-key 语义：键存在才更新对应列**，updated 恒置 now。**alias_name 非空白时**：version 键必填（422「缺少必填字段: version"
					+ "」）、alias 冲突校验（排除自身）、记录不存在 → 422「无此菜单可更改」、rel_type **先删后插整体重建**、新类型须在父范围内且覆盖全部子级类型；alias "
					+ "空白时不校验冲突/不重建类型。**pid 更新不校验新父存在性/类型（实现如此）**。name 键存在即写多语言表，仅默认语种同时更新主表。is_show 由显示改隐藏追加审计"
					+ "日志文件。**业务失败经控制器 catch → HTTP 200 {data:{message,status_code:422}}**；行不存在 → 422「未查询到更新数据」"
					+ "。成功为标准 ApiResult {code:200,msg:success,data}（更新后重查行恒 15 键）。PUT 触发 @ShopLog；成功后写操作员日志（失败静"
					+ "默）。@Activated(super.admin.shopmenu.update) 失败 → HTTP 200 + data.status_code=500 + data.c"
					+ "ode（400500/400002/42014）。",
			operationId = "super.admin.shopmenu.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ShopmenuBorderUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "仅改名/URL/排序（其余键不传保留原值）",
													value =
													"{\"shopmenu_id\":101,\"name\":\"商品管理（改）\",\"url\":\"/goods-v2\",\"sort\":2,\"country_cod"
													+ "e\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 15 键更新后行。"
								+ "业务/参数失败（控制器 catch）：{data:{message,status_code:422}}（文案清单见 ShopmenuBorderUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShopmenuBorderUpdateSuccessEnvelopeDoc.class,
													ShopmenuBorderUpdateBizFailEnvelopeDoc.class,
													ShopmenuBorderUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（15 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"shopmenu_id\":101,\"company_id\":0,\"name"
													+ "\":\"商品管理（改）\",\"url\":\"/goods-v2\",\"sort\":2,\"is_menu\":true,\"pid\":0,\"apis\":\"go"
													+ "ods.list\",\"icon\":\"goods-new\",\"is_show\":true,\"alias_name\":\"goods.manage\",\"ver"
													+ "sion\":1,\"disabled\":false,\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "菜单不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-version",
											summary = "alias 非空白但缺 version（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少必填字段: version\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【super.admin.shopmenu.update】\",\"status_code\":500,\"co"
													+ "de\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → unauthorized=true 包装 "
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "super.admin.shopmenu.update")
	@PutMapping("/shopmenu")
	public ResponseEntity<?> updateShopMenu(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeAddShopMenuInput(request, body);

		Object rawJwt = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		merged.put("company_id", 0);

		try {
			long shopmenuId = parseRequiredShopmenuId(merged);

			boolean aliasTruthy =
					merged.containsKey("alias_name")
							&& StringUtils.hasText(stringVal(merged.get("alias_name")));
			if (aliasTruthy) {
				Object ver = merged.get("version");
				if (!merged.containsKey("version")
						|| ver == null
						|| (ver instanceof String sv && !StringUtils.hasText(sv.trim()))) {
					throw new BadRequestException("缺少必填字段: version");
				}
			}
			List<String> menuTypeNames =
					aliasTruthy ? parseMenuTypeNames(merged.get("menu_type")) : List.of();

			BorderShopMenuUpdateInput input = new BorderShopMenuUpdateInput(
					shopmenuId,
					merged.containsKey("name"),
					stringVal(merged.get("name")),
					merged.containsKey("url"),
					stringVal(merged.get("url")),
					merged.containsKey("sort"),
					parseOptionalIntegerKey(merged, "sort"),
					merged.containsKey("pid"),
					parseOptionalLongKey(merged, "pid"),
					merged.containsKey("alias_name"),
					stringVal(merged.get("alias_name")),
					merged.containsKey("version"),
					parseOptionalIntegerKey(merged, "version"),
					menuTypeNames,
					merged.containsKey("apis"),
					merged.get("apis") != null ? merged.get("apis").toString() : null,
					merged.containsKey("icon"),
					stringVal(merged.get("icon")),
					merged.containsKey("is_show"),
					merged.get("is_show"),
					merged.containsKey("is_menu"),
					merged.get("is_menu"),
					merged.containsKey("disabled"),
					merged.get("disabled"),
					RequestCountryCode.resolve(langueProperties, merged));

			String userId = ud.get("operator_id") != null ? String.valueOf(ud.get("operator_id")) : "";
			Map<String, Object> requestSnapshot = new LinkedHashMap<>(merged);
			ShopMenuCreateAuditContext ctx =
					new ShopMenuCreateAuditContext(clientIp(request), userId, requestSnapshot);

			ShopMenu updated = shopMenuUpdateService.updateFromBorderRequest(input, ctx);
			Map<String, Object> menuMap = shopMenuToSnakeMap(updated);

			appendOperatorLog(request, ud, merged, "/api/v1/shopmenu", "更新菜单");

			return ResponseEntity.ok(ApiResult.ok(menuMap));
		} catch (ResourceException e) {
			return dingoStyleFromResourceException(e);
		} catch (BadRequestException e) {
			return dingoStyleFromBadRequestAddShopMenu(e);
		}
	}

	@Operation(
			summary = "删除平台菜单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → unautho"
					+ "rized=true → 真实 401 包装 code=401001）。路径 shopmenuId trim 后空白/\"0\" → **控制器 catch → HTTP 20"
					+ "0 {data:{message:\"参数错误\",status_code:422}}**；**非数字文本不校验**（直接作为查询值，通常无匹配仍返回成功）。存在未禁用子菜单（"
					+ "**pid=ID AND disabled=false，不带公司过滤**）→ 200 嵌入 422「当前菜单还有子菜单，不可删除」。副作用（TransactionTemplat"
					+ "e）：DELETE shop_menu_rel_type + shop_menu（**均按 ID 直删不带公司过滤（实现如此）**）；**不校验菜单存在性——ID 不存在也返回"
					+ "成功**。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}。成功后写操作员日志（失败静默）。DELETE 触发"
					+ " @ShopLog。@Activated(super.admin.shopmenu.del) 失败 → HTTP 200 + data.status_code=500 + da"
					+ "ta.code（400500/400002/42014）。",
			operationId = "super.admin.shopmenu.del",
			parameters = {
				@Parameter(name = "shopmenuId", in = ParameterIn.PATH, required = true,
						description = "菜单ID（trim 后空白/\"0\" → 200 嵌入 422「参数错误」；非数字不校验；不存在也返回成功）",
						example = "101", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（含 ID 不存在场景）。"
								+ "业务/参数失败（控制器 catch）：{data:{message,status_code:422}}（参数错误 / 当前菜单还有子菜单，不可删除）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShopmenuBorderDeleteSuccessEnvelopeDoc.class,
													ShopmenuBorderDeleteBizFailEnvelopeDoc.class,
													ShopmenuBorderDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-children",
											summary = "存在未禁用子菜单（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前菜单还有子菜单，不可删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "路径 ID 为 0/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【super.admin.shopmenu.del】\",\"status_code\":500,\"code"
													+ "\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → unauthorized=true 包装 "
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "super.admin.shopmenu.del")
	@DeleteMapping("/shopmenu/{shopmenuId}")
	public ResponseEntity<?> deleteShopMenu(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("shopmenuId") String shopmenuIdRaw) {
		Object rawJwt = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		try {
			if (shopmenuIdRaw == null) {
				throw new ResourceException("参数错误");
			}
			String trimmed = shopmenuIdRaw.trim();
			if (!StringUtils.hasText(trimmed) || "0".equals(trimmed)) {
				throw new ResourceException("参数错误");
			}

			Map<String, Object> data = shopMenuDeleteService.deleteMenus(trimmed);

			Map<String, Object> logMerged = Map.of("shopmenu_id", trimmed);
			appendOperatorLog(request, ud, logMerged, "/api/v1/shopmenu", "删除菜单");

			return ResponseEntity.ok(ApiResult.ok(data));
		} catch (ResourceException e) {
			return dingoStyleFromResourceException(e);
		} catch (BadRequestException e) {
			return dingoStyleFromBadRequestAddShopMenu(e);
		}
	}

	@Operation(
			summary = "导出平台菜单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → unautho"
					+ "rized=true → 真实 401 包装 code=401001）。只读，无写副作用。**version 经 request.getParameter 读取**：缺失/空白"
					+ "/0 → 不限版本；非零整数 → 限定版本；非数字 → 空导出。数据源 shop_menu：disabled=false AND is_show=true（**无 compan"
					+ "y_id 过滤（实现如此）**）ORDER BY pid,sort LIMIT 1000。**成功直接返回 {\"data\":{name,file}}（无 code/msg "
					+ "包装）**：name=菜单-yyyy-MM-dd.json（服务器默认时区当日）；file=data:text/plain;base64,{Base64(平铺行数组 JSON)"
					+ "}——每行=查询平铺 20 键，name 重置为主表原值，name_lang 覆盖为**全部配置语言键**（默认 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/r"
					+ "u-RU，缺失译文为空串）。@Activated(super.admin.shopmenu.down) 失败 → HTTP 200 + data.status_code=500"
					+ " + data.code（400500/400002/42014）。",
			operationId = "super.admin.shopmenu.down",
			parameters = {
				@Parameter(name = "version", in = ParameterIn.QUERY,
						description = "菜单版本（缺失/空白/0 → 不限版本；非零整数 → 限定；非数字 → 空导出 file=Base64([])）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{\"data\":{name,file}}（无 code/msg 包装）**；file 为 Base64 数据 URI（解码即平铺行数组 JSON）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShopmenuBorderDownSuccessEnvelopeDoc.class,
													ShopmenuBorderDownActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行导出（file 解码后见 decoded-file 说明；name_lang 含全部配置语言）",
													value =
													"{\"data\":{\"name\":\"菜单-2026-12-04.json\",\"file\":\"data:text/plain;base64,W3sic2hvcG1"
													+ "lbnVfaWQiOjEwMSwiY29tcGFueV9pZCI6MCwibmFtZSI6IuWVhuWTgeeuoeeQhiIsInVybCI6Ii9nb29kcyIsInN"
													+ "vcnQiOjEsImlzX21lbnUiOnRydWUsInBpZCI6MCwiYXBpcyI6Imdvb2RzLmxpc3QiLCJpY29uIjoiZ29vZHMiLCJ"
													+ "pc19zaG93Ijp0cnVlLCJhbGlhc19uYW1lIjoiZ29vZHMubWFuYWdlIiwidmVyc2lvbiI6MSwiZGlzYWJsZWQiOmZ"
													+ "hbHNlLCJjcmVhdGVkIjoxNzAwMDAwMDAwLCJ1cGRhdGVkIjoxNzAwMDAwMDAwLCJuYW1lX2xhbmciOnsiemgtQ04"
													+ "iOiLllYblk4HnrqHnkIYiLCJlbi1DTiI6Ikdvb2RzIiwiYXItU0EiOiIiLCJ6aC1UVyI6IuWVhuWTgeeuoeeQhiI"
													+ "sImphLUpQIjoiIiwicnUtUlUiOiIifSwibGV2ZWwiOjEsInBhcmVudF9uYW1lIjoi5pegIiwiaXNDaGlsZHJlbk1"
													+ "lbnUiOmZhbHNlLCJtZW51X3R5cGUiOlsiYWxsIl19XQ==\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "version 非数字/无匹配（file=W10= 即 []）",
											value = "{\"data\":{\"name\":\"菜单-2026-12-04.json\",\"file\":\"data:text/plain;base64,W10=\"}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【super.admin.shopmenu.down】\",\"status_code\":500,\"code"
													+ "\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → unauthorized=true 包装 "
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/序列化异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "super.admin.shopmenu.down")
	@GetMapping("/shopmenu/down")
	public ResponseEntity<Map<String, Object>> downShopMenu(
			@Parameter(hidden = true) HttpServletRequest request)
			throws JsonProcessingException {
		Object rawJwt = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, String> inner = shopMenuExportService.exportDownShopMenu(request);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", inner);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
	}

	@Operation(
			summary = "上传菜单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。**multipart file part 必填**（缺失/空"
					+ "/无文件名 → 200 嵌入 422「请上传菜单文件」）；文件须为 **JSON 对象数组**（非法 JSON/根非数组 → 控制器直接 200 嵌入 422 各文案；行非对象"
					+ " → 422「菜单数据须为 JSON 对象数组」）。行读取 14 键（见 ShopmenuBorderUploadFileRow）：alias_name 必填（422「{nam"
					+ "e}菜单唯一标识不能为空」）；**is_show/is_menu/disabled 真值 true/非零/1/yes，缺省均 false**；sort/version 仅 JS"
					+ "ON 数字生效；name_lang 仅配置语言键生效（非对象 → 422）。**副作用（@Transactional）：文件中出现的 version 集合先整版删除（compa"
					+ "ny_id=0 主表+rel_type+全部语言译文）再重插**；新 ID=全表 max+1（跨公司取最大），pid 按文件内 ID 映射（映射不到 → 0）；**不做 ali"
					+ "as 冲突/父子类型校验**；is_show 假值行追加隐藏审计日志；成功后写操作员日志（失败静默）。成功为标准 ApiResult {code:200,msg:success"
					+ ",data:{status:true}}（空数组文件亦 true）。POST 触发 @ShopLog。@Activated(super.admin.shopmenu.uploa"
					+ "d) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "super.admin.shopmenu.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = ShopmenuBorderUploadBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。"
								+ "业务/参数失败：{data:{message,status_code:422}}（文案清单见 ShopmenuBorderUploadBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShopmenuBorderUploadSuccessEnvelopeDoc.class,
													ShopmenuBorderUploadBizFailEnvelopeDoc.class,
													ShopmenuBorderUploadActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导入完成（整版重建）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-file",
											summary = "file 缺失/空（嵌入 422）",
											value = "{\"data\":{\"message\":\"请上传菜单文件\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-root",
											summary = "JSON 根非数组（嵌入 422）",
											value = "{\"data\":{\"message\":\"菜单文件 JSON 根节点须为 JSON 数组\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【super.admin.shopmenu.upload】\",\"status_code\":500,\"co"
													+ "de\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "服务内 UnauthorizedException（本方法无此路径）→ unauthorized=true 包装 code=401001。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；服务内一般异常已包装为 ResourceException（200 嵌入 422 原文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "super.admin.shopmenu.upload")
	@PostMapping(value = "/shopmenu/upload", name = "上传菜单")
	public ResponseEntity<?> uploadMenu(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "file", required = false) MultipartFile file) {
		if (file == null || file.isEmpty() || !StringUtils.hasText(file.getOriginalFilename())) {
			throw new BadRequestException("请上传菜单文件");
		}

		JsonNode root;
		try {
			root = objectMapper.readTree(file.getBytes());
		} catch (JsonProcessingException e) {
			return dingoStyleDataError(
					422, "菜单文件不是合法 JSON，无法解析为数组");
		} catch (Exception e) {
			return dingoStyleDataError(
					422, "菜单文件不是合法 JSON，无法解析为数组");
		}
		if (root == null || !root.isArray()) {
			return dingoStyleDataError(
					422, "菜单文件 JSON 根节点须为 JSON 数组");
		}

		List<JsonNode> rows = new ArrayList<>();
		for (JsonNode node : root) {
			rows.add(node);
		}

		shopMenuUploadService.uploadMenus(rows);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = 0L;
		long operatorId = 0L;
		if (raw instanceof Map<?, ?> ud) {
			companyId = toLong(ud.get("company_id"));
			operatorId = toLong(ud.get("operator_id"));
		}

		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/shopmenu/upload");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(parameterMapToSingleValues(request)));
		} catch (Exception e) {
			logCtx.put("params", request.getQueryString() != null ? request.getQueryString() : "");
		}
		logCtx.put("operator_name", "上传菜单");
		logCtx.put("log_type", "operator");
		if (raw instanceof Map<?, ?> ud) {
			Object merchantId = ud.get("merchant_id");
			if (merchantId != null) {
				logCtx.put(
						"merchant_id",
						merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
			}
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	/**
	 * 返回 HTTP 200，响应体为 {@code { "data": { "message", "status_code" } }}；{@code status_code} 为业务语义码（非 HTTP 状态码）。
	 * 与 {@link #uploadMenu} 错误体结构一致，供 upload 入参错误与 addShopMenu 业务/校验错误使用。
	 */
	private static ResponseEntity<Map<String, Object>> dingoStyleDataError(int statusCode, String message) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	private static ResponseEntity<Map<String, Object>> dingoStyleFromResourceException(ResourceException e) {
		int code = e.getEmbeddedStatusCode() != null ? e.getEmbeddedStatusCode() : 422;
		return dingoStyleDataError(code, e.getMessage());
	}

	/**
	 * addShopMenu 的 {@link BadRequestException} 映射：{@code data.status_code} 取自异常的嵌入状态码，未设置时默认为 422。
	 * 非法 {@code menu_type} 类型在 {@link #parseMenuTypeNames} 处以嵌入码 500 抛出。
	 */
	private static ResponseEntity<Map<String, Object>> dingoStyleFromBadRequestAddShopMenu(BadRequestException e) {
		int code = e.getEmbeddedStatusCode() != null ? e.getEmbeddedStatusCode() : 422;
		return dingoStyleDataError(code, e.getMessage());
	}

	private static Map<String, Object> parameterMapToSingleValues(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}
}
