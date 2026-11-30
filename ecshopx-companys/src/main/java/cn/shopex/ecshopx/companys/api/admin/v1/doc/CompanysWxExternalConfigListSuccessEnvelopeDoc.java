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
 * 仅 OpenAPI 文档；获取外部小程序配置列表成功信封，对应
 * {@code ApiResult.ok(WxExternalConfigListService.getWxExternalConfigList(...))}（:40-82）。
 * data 恒 2 键 total_count + list；按 company_id 过滤、app_name 模糊（escapeLike）、
 * created_at 倒序；total_count=0 时 list=[]。
 * 行恒 7 键；**时间为 "yyyy-MM-dd HH:mm:ss" 字符串**（formatDateTimeString:84-97，
 * 与创建/更新接口的 Carbon 嵌套对象不同）；id/company_id 为字符串。
 */
@Schema(name = "CompanysWxExternalConfigListSuccessEnvelope")
public class CompanysWxExternalConfigListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public CompanysWxExternalConfigListDataDoc data;

	@Schema(name = "CompanysWxExternalConfigListData")
	public static class CompanysWxExternalConfigListDataDoc {

		@Schema(description = "总条数（company_id 过滤 + app_name 模糊后的计数）", example = "1")
		public Long total_count;

		@Schema(description = "当前页配置行（created_at 倒序；total_count=0 时 []）")
		public List<CompanysWxExternalConfigListRowDoc> list;
	}

	@Schema(name = "CompanysWxExternalConfigListRow", description = "配置行（恒 7 键）")
	public static class CompanysWxExternalConfigListRowDoc {

		@Schema(description = "配置 id（**字符串**；null 时输出 null）", example = "1")
		public String wx_external_config_id;

		@Schema(description = "公司 id（**字符串**）", example = "100")
		public String company_id;

		@Schema(description = "小程序 APPID", example = "wx1234567890abcdef")
		public String app_id;

		@Schema(description = "小程序名称（可 null）", example = "示例小程序")
		public String app_name;

		@Schema(description = "描述（可 null）", example = "外部小程序描述")
		public String app_desc;

		@Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss 字符串；可 null）", example = "2026-01-01 12:00:00")
		public String created_at;

		@Schema(description = "更新时间（yyyy-MM-dd HH:mm:ss 字符串；可 null）", example = "2026-01-01 12:00:00")
		public String updated_at;
	}
}