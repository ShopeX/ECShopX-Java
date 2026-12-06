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

package cn.shopex.ecshopx.kujiale.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.H5KujialeLikeAuthAttributes;
import cn.shopex.ecshopx.kujiale.api.front.v1.request.KujialeDesignLikeRequest;
import cn.shopex.ecshopx.kujiale.api.front.v1.request.KujialeDesginWorkDetailRequest;
import cn.shopex.ecshopx.kujiale.api.front.v1.request.KujialeDesginWorkListRequest;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerTagsH5ListService;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerWorksDetailService;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerWorksH5ListService;
import cn.shopex.ecshopx.kujiale.integration.KujialeH5CitiesClient;
import cn.shopex.ecshopx.kujiale.service.KujialeH5ProductListByPicIdService;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerWorksLikeSaveService;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontDesignDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontDesignListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontDesignListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontTagsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontDesignerPicSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontCitiesSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontCitiesBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontProductListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontLikeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontLikeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontViewcountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontViewcountBizFailEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@Tag(name = "H5-酷家乐设计", description = "设计师方案/渲染图/标签/城市（kujiale front）")
@RestController("kujialeKuFrontV1")
@RequestMapping("/api/v1/h5app")
public class KuController {

	private final KujialeDesignerWorksDetailService kujialeDesignerWorksDetailService;
	private final KujialeDesignerWorksH5ListService kujialeDesignerWorksH5ListService;
	private final KujialeDesignerWorksLikeSaveService kujialeDesignerWorksLikeSaveService;
	private final KujialeDesignerTagsH5ListService kujialeDesignerTagsH5ListService;
	private final KujialeH5CitiesClient kujialeH5CitiesClient;
	private final KujialeH5ProductListByPicIdService kujialeH5ProductListByPicIdService;

	public KuController(
			KujialeDesignerWorksDetailService kujialeDesignerWorksDetailService,
			KujialeDesignerWorksH5ListService kujialeDesignerWorksH5ListService,
			KujialeDesignerWorksLikeSaveService kujialeDesignerWorksLikeSaveService,
			KujialeDesignerTagsH5ListService kujialeDesignerTagsH5ListService,
			KujialeH5CitiesClient kujialeH5CitiesClient,
			KujialeH5ProductListByPicIdService kujialeH5ProductListByPicIdService) {
		this.kujialeDesignerWorksDetailService = kujialeDesignerWorksDetailService;
		this.kujialeDesignerWorksH5ListService = kujialeDesignerWorksH5ListService;
		this.kujialeDesignerWorksLikeSaveService = kujialeDesignerWorksLikeSaveService;
		this.kujialeDesignerTagsH5ListService = kujialeDesignerTagsH5ListService;
		this.kujialeH5CitiesClient = kujialeH5CitiesClient;
		this.kujialeH5ProductListByPicIdService = kujialeH5ProductListByPicIdService;
	}

	@Operation(
			summary = "设计师方案列表",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；本方法不读 company/claims，匿名直接可访问；平台级作品表无 company 过滤）。"
							+ "入参为**类型化 @FlexibleBody DTO**（KujialeDesginWorkListRequest，未知键忽略；body 缺失按全缺省处理）。"
							+ "page<1 归一 1；pageSize 缺省/＜1 → **50（无上限截断）**；keywords trim → design_name LIKE；"
							+ "tags_params：**JSON 数组**逐元素 {tag_category_id,tag_id} 查 design_id **交集**（交集空 → design_id='' 恒空结果；"
							+ "**非数组且非空对象 → 嵌入 422 参数无效**；空对象 {} 视为未传）；"
							+ "city_id：标量 → city LIKE %值%，数组 → 多 city LIKE OR（空白元素剔除，全空视为未传）；"
							+ "sort：hot → view_count DESC / latest → ku_created DESC / 其他 → 无排序。"
							+ "data 恒 2 键 total_count（Long）+ list（26 键行：24 库列 + **is_like 恒 false** + taginfo 9 键标签数组；"
							+ "无 design_mesh_url/pano 替换，区别详情端）。只读，无副作用。",
			operationId = "h5app.wxapp.kujiale.designlist")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={total_count,list}（行 26 键，example 节选）；tags_params 形状非法 → {data:{message:参数无效,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KujialeFrontDesignListSuccessEnvelopeDoc.class,
													KujialeFrontDesignListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"design_name\":\"现代简约三居\",\"cover_pic\":\"https://cdn.example.com/cover.jpg\","
															+ "\"is_origin\":1,\"is_excellent\":1,\"is_real_excellent\":0,\"is_top\":0,"
															+ "\"design_id\":\"D123\",\"plan_id\":\"P456\",\"comm_name\":\"某某小区\",\"city\":\"上海\","
															+ "\"name\":\"张设计\",\"tag_id\":\",1,\",\"design_pano_url\":\"https://www.kujiale.com/pano/D123\","
															+ "\"user_avatar\":null,\"email\":null,\"user_name\":\"designer1\",\"user_id\":\"U1\","
															+ "\"organization_id\":\"O1\",\"created\":1780848000,\"updated\":1780848000,"
															+ "\"view_count\":10,\"like_count\":2,\"ku_created\":1780848000,\"is_like\":false,"
															+ "\"taginfo\":[{\"id\":1,\"tag_category_id\":\"C1\",\"tag_category_name\":\"风格\","
															+ "\"tag_id\":\"T1\",\"tag_name\":\"现代简约\",\"design_id\":\"D123\",\"plan_id\":\"P456\","
															+ "\"created\":1780848000,\"updated\":1780848000}]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中（空列表）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-tags-shape",
											summary = "tags_params 非数组（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(value = "/wxapp/kujiale/desginList", name = "设计师方案列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> desginWorkList(
			@Parameter(hidden = true) @FlexibleBody KujialeDesginWorkListRequest body) {
		Map<String, Object> data =
				kujialeDesignerWorksH5ListService.getDesignerWorksList(
						body != null ? body : new KujialeDesginWorkListRequest());
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "方案标签列表",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；**方法无参数**，不读 company/claims，匿名直接可访问；平台级标签表无 company 过滤）。"
							+ "查询：kujiale_designer_tags WHERE is_disabled=0，tag_category_id ASC, id ASC；按类目分组——"
							+ "组头 8 键取该类目**首行**库值（id/tag_category_id/tag_category_name/type/is_multiple_selected/is_disabled 恒 0/created/updated），"
							+ "tags=组内全部标签 {tag_id,tag_name} 数组。**data 直接为分组数组**（无标签 → []）。只读，无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.kujiale.designtagslist")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult **data=类目分组数组**（组头 8 键 + tags 2 键项；无标签 → []）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = KujialeFrontTagsListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（两组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":["
															+ "{\"id\":1,\"tag_category_id\":\"C1\",\"tag_category_name\":\"风格\",\"type\":1,"
															+ "\"is_multiple_selected\":1,\"is_disabled\":0,\"created\":1780848000,\"updated\":1780848000,"
															+ "\"tags\":[{\"tag_id\":\"T1\",\"tag_name\":\"现代简约\"},{\"tag_id\":\"T2\",\"tag_name\":\"北欧\"}]},"
															+ "{\"id\":3,\"tag_category_id\":\"C2\",\"tag_category_name\":\"户型\",\"type\":1,"
															+ "\"is_multiple_selected\":0,\"is_disabled\":0,\"created\":1780848000,\"updated\":null,"
															+ "\"tags\":[{\"tag_id\":\"T3\",\"tag_name\":\"三居\"}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无标签（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/wxapp/kujiale/desginTagsList", name = "方案标签列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getDesginTagsList() {
		List<Map<String, Object>> list = kujialeDesignerTagsH5ListService.getTagsListTree();
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	@Operation(
			summary = "设计师方案详情",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；本方法不读 company/claims，**匿名直接可访问**，公司解析失败才由拦截器 401）。"
							+ "类级 @DingoResponse 仅设 resource=DINGO（unauthorized 缺省 false → 拦截器 401 为 plain {code:401,msg}，本方法无会话校验不触发）。"
							+ "入参为**类型化 @FlexibleBody DTO**（KujialeDesginWorkDetailRequest，@JsonProperty design_id/plan_id，未知键忽略）；"
							+ "body 缺失或 design_id/plan_id 空白 → Resource「参数错误」→ HTTP 200 嵌入 422。"
							+ "查询：kujiale_designer_works WHERE design_id+plan_id；**查无 → data={basicInfo:[],levelinfo:[],picinfo:[]}（200 空形态非错误）**。"
							+ "命中：basicInfo 25 键（design_mesh_url 派生：design_pano_url 非空 → pano572 展示链接否则空串）；"
							+ "levelinfo/picinfo/taginfo 各 id 升序数组；picinfo 非空 → 另附 web_view_url=false，"
							+ "首个 pano_link 非空且 pic_type 非 0 的图片链接替换 www.kujiale.com → pano53.p.kujiale.com（回写首行与 basicInfo.design_pano_url）。"
							+ "**副作用：命中时 view_count+1（UPDATE；异常仅记日志；返回读值为更新前）**。",
			operationId = "h5app.wxapp.kujiale.designdetail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：命中 → 标准 ApiResult data=详情（example 节选）；查无 → data 三键空数组；参数缺失 → {data:{message:参数错误,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = KujialeFrontDesignDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（各层节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"basicInfo\":{\"id\":1,\"design_name\":\"现代简约三居\",\"cover_pic\":\"https://cdn.example.com/cover.jpg\","
															+ "\"is_origin\":1,\"is_excellent\":1,\"is_real_excellent\":0,\"is_top\":0,"
															+ "\"design_id\":\"D123\",\"plan_id\":\"P456\",\"comm_name\":\"某某小区\",\"city\":\"上海\","
															+ "\"name\":\"张设计\",\"tag_id\":\",1,\",\"design_pano_url\":\"https://pano53.p.kujiale.com/pano/D123\","
															+ "\"user_avatar\":null,\"email\":null,\"user_name\":\"designer1\",\"user_id\":\"U1\","
															+ "\"organization_id\":\"O1\",\"created\":1780848000,\"updated\":1780848000,"
															+ "\"view_count\":10,\"like_count\":2,\"ku_created\":1780848000,"
															+ "\"design_mesh_url\":\"https://pano572.p.kujiale.com/design/D123/show\"},"
															+ "\"levelinfo\":[{\"id\":1,\"design_id\":\"D123\",\"plan_id\":\"P456\",\"spec_name\":\"三室两厅\","
															+ "\"src_area\":\"120\",\"area\":\"120\",\"real_area\":\"100\",\"plan_pic\":\"https://cdn.example.com/plan.jpg\","
															+ "\"created\":1780848000,\"updated\":1780848000}],"
															+ "\"picinfo\":[{\"id\":1,\"pic_id\":\"PIC1\",\"pic_type\":\"1\",\"pic_detail_type\":1,"
															+ "\"room_name\":\"客厅\",\"img\":\"https://cdn.example.com/pic.jpg\","
															+ "\"pano_link\":\"https://pano53.p.kujiale.com/pano/D123\",\"design_id\":\"D123\",\"plan_id\":\"P456\","
															+ "\"level\":\"1\",\"created\":1780848000,\"updated\":1780848000}],"
															+ "\"taginfo\":[{\"id\":1,\"tag_category_id\":\"C1\",\"tag_category_name\":\"风格\","
															+ "\"tag_id\":\"T1\",\"tag_name\":\"现代简约\",\"design_id\":\"D123\",\"plan_id\":\"P456\","
															+ "\"created\":1780848000,\"updated\":1780848000}],"
															+ "\"web_view_url\":false}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "查无方案（三键空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"basicInfo\":[],\"levelinfo\":[],\"picinfo\":[]}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "design_id/plan_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（view_count 更新异常已内部吞掉）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(value = "/wxapp/kujiale/desginDetail", name = "设计师方案详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> desginWorkDetail(
			@Parameter(hidden = true) @FlexibleBody KujialeDesginWorkDetailRequest body) {
		if (body == null
				|| !StringUtils.hasText(body.getDesignId())
				|| !StringUtils.hasText(body.getPlanId())) {
			throw new ResourceException("参数错误");
		}
		return ResponseEntity.ok(
				ApiResult.ok(kujialeDesignerWorksDetailService.getDetail(body.getDesignId(), body.getPlanId())));
	}

	@Operation(
			summary = "设计师方案浏览量",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；不读 company/claims，匿名直接可访问）。"
							+ "入参为类型化 @FlexibleBody DTO（design_id/plan_id 必填；body 缺失/空白 → 嵌入 422 参数错误）。"
							+ "**显式浏览量上报**（@Transactional）：WHERE design_id+plan_id（trim 后）查无 → 嵌入 422 未查询到更新数据"
							+ "（**区别详情端查无返回空形态**）；命中 → view_count+1 UPDATE。"
							+ "成功 data=更新后的方案基础行 **24 键**（worksToSnakeMap；**view_count 为 +1 后值**；"
							+ "**无 design_mesh_url 派生/pano 域名替换**，区别详情端 basicInfo）。"
							+ "副作用：UPDATE view_count（详情端点也会隐式 +1，本端点为显式上报通道）。",
			operationId = "h5app.wxapp.kujiale.viewcount")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=24 键基础行（view_count 已 +1，example 节选）；"
								+ "参数/查无 → {data:{message,status_code:422}}（参数错误/未查询到更新数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KujialeFrontViewcountSuccessEnvelopeDoc.class,
													KujialeFrontViewcountBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（节选；view_count=11 为 +1 后值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"design_name\":\"现代简约三居\","
															+ "\"cover_pic\":\"https://cdn.example.com/cover.jpg\",\"is_origin\":1,\"is_excellent\":1,"
															+ "\"is_real_excellent\":0,\"is_top\":0,\"design_id\":\"D123\",\"plan_id\":\"P456\","
															+ "\"comm_name\":\"某某小区\",\"city\":\"上海\",\"name\":\"张设计\",\"tag_id\":\",1,\","
															+ "\"design_pano_url\":\"https://www.kujiale.com/pano/D123\",\"user_avatar\":null,\"email\":null,"
															+ "\"user_name\":\"designer1\",\"user_id\":\"U1\",\"organization_id\":\"O1\","
															+ "\"created\":1780848000,\"updated\":1780848000,\"view_count\":11,\"like_count\":2,"
															+ "\"ku_created\":1780848000}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "必填缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "方案查无（嵌入 422，区别详情端空形态）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@PostMapping(value = "/wxapp/kujiale/viewcount", name = "设计师方案浏览量")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateDesignViewCount(
			@Parameter(hidden = true) @FlexibleBody KujialeDesginWorkDetailRequest body) {
		if (body == null
				|| !StringUtils.hasText(body.getDesignId())
				|| !StringUtils.hasText(body.getPlanId())) {
			throw new ResourceException("参数错误");
		}
		Map<String, Object> row =
				kujialeDesignerWorksDetailService.updateViewCountReturningRow(
						body.getDesignId().trim(), body.getPlanId().trim());
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "获取渲染图商品列表",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；不读 claims，匿名直接可访问）。"
							+ "pic_id 可选（未传 → 无关联 → goods_list=[]、pic_info=[]）；**company_id 可选 Long**（未传 → approved 商品匹配恒失败 → goods_list=[]，不报错；非数值 → 框架 400）。"
							+ "链路：pic_id → goods_rel.obs_brand_good_id → designer_goods.brand_good_code → items（item_bn+company_id+audit_status=approved）→ "
							+ "goods 详情门面 getDetailForH5Kujiale（**与 goods 详情同源载荷**，allOf GoodsItemsDetailRow；"
							+ "合成 jwt 仅 company → 店铺 merge 分支恒不触发；operate_source=supplier 且 page_from 空 → supplier 核心（补 cross_border_tax=0），否则 platform 核心；"
							+ "attribute_ids CSV/多值 → item_params_list/item_spec_list；platform → tagList；**无 wxapp 后置活动/cur 等覆盖键**）。"
							+ "**单行降级**：详情异常/null/含 status_code → 该元素置 []（不中断整表；门面异常统一转 商品详情数据不完整 被捕获）。"
							+ "pic_info=渲染图 12 键（pano_link 非空时 www.kujiale.com → pano53.p.kujiale.com 替换）；查无 → []。"
							+ "透传 query：distributor_id（本路径 merge 不触发，仅 attribute 富化用）/operate_source/page_from/attribute_ids。只读。",
			operationId = "h5app.wxapp.kujiale.productlist",
			parameters = {
				@Parameter(name = "pic_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "渲染图 ID（可选；未传/查无 → goods_list=[]、pic_info=[]）", example = "PIC1",
						schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "公司 ID（可选 Long；未传 → 商品匹配恒失败 goods_list=[]；非数值 → 框架 400）", example = "38",
						schema = @Schema(type = "integer", format = "int64")),
				@Parameter(name = "operate_source", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "详情来源（缺省 platform；supplier 且 page_from 空 → supplier 核心）", example = "platform",
						schema = @Schema(type = "string")),
				@Parameter(name = "page_from", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页面来源（非空时抑制 supplier 分支）", schema = @Schema(type = "string")),
				@Parameter(name = "attribute_ids", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "属性 ID（CSV 或重复参数多值；触发 item_params_list/item_spec_list 富化）", example = "1,2",
						schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 ID（本路径店铺 merge 恒不触发；仅 attribute 富化透传）", example = "0",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={goods_list,pic_info}（goods_list 元素双形态：详情对象或 []；example 节选）。无关联/未传 → 两键空形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = KujialeFrontProductListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（详情行节选 + 单行降级 []）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"goods_list\":["
															+ "{\"item_id\":6938,\"goods_id\":500,\"item_name\":\"北欧沙发\",\"price\":9900,\"store\":10,"
															+ "\"type\":\"0\",\"company_id\":38,\"item_bn\":\"BN-6938\",\"data_source\":\"\","
															+ "\"type_labels\":[],\"spec_items\":[],\"spec_pics\":\"\",\"brand_id\":3,\"goods_brand\":\"某品牌\","
															+ "\"brand_logo\":\"\",\"attribute_ids\":[],\"attr_values_custom\":{},\"item_spec_desc\":\"\","
															+ "\"spec_images\":[],\"item_category\":[12],\"item_category_info\":[],\"intro\":\"\","
															+ "\"distributor_sale_status\":true,\"item_total_store\":10,\"item_total_sales\":0,"
															+ "\"distributor_info\":{},\"origincountry_name\":\"\",\"origincountry_img_url\":\"\","
															+ "\"templates_name\":\"\",\"tagList\":[]},[]],"
															+ "\"pic_info\":{\"id\":1,\"pic_id\":\"PIC1\",\"pic_type\":\"1\",\"pic_detail_type\":1,"
															+ "\"room_name\":\"客厅\",\"img\":\"https://cdn.example.com/pic.jpg\","
															+ "\"pano_link\":\"https://pano53.p.kujiale.com/pano/D123\",\"design_id\":\"D123\",\"plan_id\":\"P456\","
															+ "\"level\":\"1\",\"created\":1780848000,\"updated\":1780848000}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未传/查无（两键空形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"goods_list\":[],\"pic_info\":[]}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（详情门面异常已单行降级）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/wxapp/kujiale/getProductList", name = "获取渲染图商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getProductListByPicId(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "pic_id", required = false) String picId,
			@Parameter(hidden = true) @RequestParam(value = "company_id", required = false) Long companyId) {
		Map<String, Object> data =
				kujialeH5ProductListByPicIdService.build(picId, companyId, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取渲染图详情",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；不读 company/claims，匿名直接可访问）。"
							+ "query pic_id 可选（未传/空白 → 查无 → data=[]）。"
							+ "查询：kujiale_designer_works_pic WHERE pic_id LIMIT 1（**无 company 过滤**）；"
							+ "**查无 → data=[]（HTTP 200 空形态非错误）**；命中 → 12 键渲染图行（picToSnakeMap；"
							+ "**pano_link 库值原样不做域名替换**，区别方案详情端）。只读，无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.kujiale.designerpic.get",
			parameters = {
				@Parameter(name = "pic_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "渲染图 ID（可选；未传/查无 → data=[]）", example = "PIC1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功双形态：命中 → 标准 ApiResult data=12 键渲染图行；查无/未传 → data=[]。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = KujialeFrontDesignerPicSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"pic_id\":\"PIC1\",\"pic_type\":\"1\","
															+ "\"pic_detail_type\":1,\"room_name\":\"客厅\",\"img\":\"https://cdn.example.com/pic.jpg\","
															+ "\"pano_link\":\"https://www.kujiale.com/pano/D123\",\"design_id\":\"D123\",\"plan_id\":\"P456\","
															+ "\"level\":\"1\",\"created\":1780848000,\"updated\":1780848000}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "查无/未传（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/wxapp/kujiale/getDesignerDetail", name = "获取渲染图详情")
	public ResponseEntity<ApiResult<Object>> getDesignerPicById(
			@Parameter(hidden = true) @RequestParam(value = "pic_id", required = false) String picId) {
		Object data = kujialeDesignerWorksDetailService.getDesignerPicByPicId(picId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取城市列表",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；**方法无参数**，匿名直接可访问）。"
							+ "**第三方透传**：GET https://qhstatic-cos.kujiale.com/openapi/cities.json（10s 连接/读取超时；"
							+ "ecshopx.kujiale.cities-json.insecure-tls 可选跳过证书校验）→ JSON 解析为 Object **原样透传 data**。"
							+ "**data=省份对象数组原样透传**（2026-12-06 授权抓取远端样例：31 省元素恒 {province,cities}，cities 元素恒 {name,cityid}；远端变更需同步 schema）。"
							+ "失败（嵌入 422）：远端非 200/空 body → 获取城市列表失败；JSON 非法 → 解析JSON数据失败；"
							+ "网络异常 → 获取城市列表失败: {异常消息}。副作用：每次请求实时外呼第三方（无缓存）。",
			operationId = "h5app.wxapp.kujiale.locationlist")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=省份数组（cities.json 原样透传，example 为真实抓取节选）；"
								+ "失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KujialeFrontCitiesSuccessEnvelopeDoc.class,
													KujialeFrontCitiesBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "成功（真实远端样例节选：北京/上海）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":["
															+ "{\"province\":\"北京\",\"cities\":[{\"name\":\"北京\",\"cityid\":36}]},"
															+ "{\"province\":\"上海\",\"cities\":[{\"name\":\"上海\",\"cityid\":39}]}]}"),
									@ExampleObject(
											name = "fail-fetch",
											summary = "远端非 200/空 body（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取城市列表失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-parse",
											summary = "JSON 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"解析JSON数据失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-network",
											summary = "网络异常（嵌入 422，动态后缀）",
											value = "{\"data\":{\"message\":\"获取城市列表失败: connect timed out\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；客户端已知异常均已转 422，此形态罕见。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/wxapp/kujiale/getLocationList", name = "获取城市列表")
	public ResponseEntity<ApiResult<Object>> getLocationList() {
		return ResponseEntity.ok(ApiResult.ok(kujialeH5CitiesClient.fetchCities()));
	}

	@Operation(
			summary = "设计师方案点赞",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken）+ **专属过滤器 H5KujialeLikeJwtAuthenticationFilter（仅本路由）**："
							+ "JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001（直写）。"
							+ "控制器再校验专属 claims 属性（缺失/user_id 非正 Int → UnauthorizedException → 类级 Dingo 仅 resource=DINGO、unauthorized 缺省 false "
							+ "→ **真实 401 plain {code:401,msg:无权访问该API,非法访问！}**，区别过滤器 Dingo 形态）。"
							+ "入参为类型化 @FlexibleBody DTO（design_id/plan_id/is_like 三键必填字符串；空白 → 嵌入 422 参数错误）。"
							+ "**is_like 字面 \"true\" → like，其余一律 unlike**。"
							+ "副作用：like 无记录 → INSERT 点赞行 + 方案 like_count+1；unlike 有记录 → DELETE + like_count−1（无记录静默成功）。"
							+ "**重复点赞/任何内部异常统一转 422 点赞异常**（内层「已经点赞过」不透出）。成功恒 data={status:true}。",
			operationId = "h5app.wxapp.kujiale.like")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={status:true}；参数/点赞失败 → {data:{message,status_code:422}}（参数错误/点赞异常）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KujialeFrontLikeSuccessEnvelopeDoc.class,
													KujialeFrontLikeBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "点赞/取消成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "必填缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "重复点赞/内部异常（嵌入 422，统一文案）",
											value = "{\"data\":{\"message\":\"点赞异常\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：专属过滤器 JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；"
								+ "控制器 claims 属性缺失/user_id 非正 → **plain {code:401,msg:无权访问该API,非法访问！}**（unauthorized 缺省 false）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc.class,
													cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontLikeUnauthorizedPlainDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"无权访问该API,非法访问！\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（专属过滤器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常已被 saveLike 转 422，此形态罕见。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(value = "/wxapp/kujiale/like", name = "设计师方案点赞")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateDesignLikeCount(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) KujialeDesignLikeRequest body) {
		@SuppressWarnings("unchecked")
		Map<String, Object> claims =
				(Map<String, Object>) request.getAttribute(H5KujialeLikeAuthAttributes.JWT_CLAIMS);
		if (claims == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		int userId = parseUserIdOrUnauthorized(claims.get("user_id"));
		if (body == null
				|| !StringUtils.hasText(body.getDesignId())
				|| !StringUtils.hasText(body.getPlanId())
				|| !StringUtils.hasText(body.getIsLike())) {
			throw new ResourceException("参数错误");
		}
		String type = "true".equals(body.getIsLike()) ? "like" : "unlike";
		kujialeDesignerWorksLikeSaveService.saveLike(
				body.getDesignId().trim(), body.getPlanId().trim(), userId, type);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static int parseUserIdOrUnauthorized(Object raw) {
		if (raw == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		int id;
		if (raw instanceof Number n) {
			id = n.intValue();
		} else {
			try {
				id = Integer.parseInt(raw.toString().trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		}
		if (id <= 0) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return id;
	}
}
