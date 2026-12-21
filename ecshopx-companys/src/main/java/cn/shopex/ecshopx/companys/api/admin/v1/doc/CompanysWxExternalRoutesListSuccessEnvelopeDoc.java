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
 * 仅 OpenAPI 文档；获取外部小程序路径列表成功信封，对应
 * {@code ApiResult.ok(WxExternalRoutesListService.getWxExternalRoutesList(...))}。
 * data 恒 2 键 total_count + list；行恒 8 键，时间为 yyyy-MM-dd HH:mm:ss 字符串，ID 为字符串。
 */
@Schema(name = "CompanysWxExternalRoutesListSuccessEnvelope")
public class CompanysWxExternalRoutesListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public CompanysWxExternalRoutesListDataDoc data;

	@Schema(name = "CompanysWxExternalRoutesListData")
	public static class CompanysWxExternalRoutesListDataDoc {

		@Schema(description = "总条数", example = "1")
		public Long total_count;

		@Schema(description = "当前页路径行（created_at 倒序；total_count=0 时 []）")
		public List<CompanysWxExternalRoutesListRowDoc> list;
	}

	@Schema(name = "CompanysWxExternalRoutesListRow", description = "外部小程序路径行（恒 8 键）")
	public static class CompanysWxExternalRoutesListRowDoc {

		@Schema(description = "路径 id（字符串）", example = "12")
		public String wx_external_routes_id;

		@Schema(description = "公司 id（字符串）", example = "127")
		public String company_id;

		@Schema(description = "外部小程序配置 id（字符串）", example = "5")
		public String wx_external_config_id;

		@Schema(description = "页面名称", example = "首页")
		public String route_name;

		@Schema(description = "页面路径", example = "pages/index/index")
		public String route_info;

		@Schema(description = "描述（可 null）", example = "小程序首页")
		public String route_desc;

		@Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss 字符串）", example = "2026-12-21 10:30:05")
		public String created_at;

		@Schema(description = "更新时间（yyyy-MM-dd HH:mm:ss 字符串）", example = "2026-12-21 11:00:00")
		public String updated_at;
	}
}
