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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取外部小程序配置路径列表成功信封，对应
 * {@code ApiResult.ok(WxExternalConfigRoutesListService.getConfigRoutesList(...))}（:46-78）+
 * {@code WxExternalRoutesMapper.xml}（config RIGHT JOIN routes，config.company_id 过滤，
 * app_id 精确、route_info LIKE 转义模糊，routes.wx_external_routes_id 升序）。
 * data 恒 2 键 total_count + list；total_count=0 → list=[]。
 * **page_size ≤0 → 不分页返回全部行**（ps>0 才 LIMIT/OFFSET）。
 * 行恒 8 键（ROUTE_ROW_KEYS:29-38，mapRouteRow 全部字符串化，null 保留；**无时间字段**）。
 */
@Schema(name = "CompanysWxExternalConfigRoutesListSuccessEnvelope")
public class CompanysWxExternalConfigRoutesListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public CompanysWxExternalConfigRoutesListDataDoc data;

	@Schema(name = "CompanysWxExternalConfigRoutesListData")
	public static class CompanysWxExternalConfigRoutesListDataDoc {

		@Schema(description = "总条数（company_id + app_id 精确 + route_info 模糊后的计数）", example = "1")
		public Long total_count;

		@Schema(description = "路径行（wx_external_routes_id 升序；page_size≤0 时全部；total_count=0 时 []）")
		public List<CompanysWxExternalConfigRoutesListRowDoc> list;
	}

	@Schema(
			name = "CompanysWxExternalConfigRoutesListRow",
			description = "配置 + 路径联合行（恒 8 键，全部字符串化，null 保留；无时间字段）")
	public static class CompanysWxExternalConfigRoutesListRowDoc {

		@Schema(description = "配置 id（字符串；可 null）", example = "1")
		public String wx_external_config_id;

		@Schema(description = "小程序 APPID（可 null）", example = "wx1234567890abcdef")
		public String app_id;

		@Schema(description = "小程序名称（可 null）", example = "示例小程序")
		public String app_name;

		@Schema(description = "配置描述（可 null）", example = "外部小程序描述")
		public String app_desc;

		@Schema(description = "路径 id（字符串；可 null）", example = "10")
		public String wx_external_routes_id;

		@Schema(description = "页面名称（可 null）", example = "首页")
		public String route_name;

		@Schema(description = "页面路径（可 null）", example = "pages/index/index")
		public String route_info;

		@Schema(description = "路径描述（可 null）", example = "小程序首页")
		public String route_desc;
	}
}