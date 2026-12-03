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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取模板设置成功信封（**标准 ApiResult**，SettingController.getTemplateSetting:193）。
 * data = 缺省模板 + Redis pointsmall_template_setting hash（field=companyId）JSON putAll 覆盖
 * （PointsmallFrontSettingReadService.getAdminTemplateSetting:50-53 + defaultTemplateSetting:90-108）。
 * 固定键 2：pc_banner（缺省 3 个官方 CDN 图 URL 数组）/screen（缺省 4 键：brand_openstatus true/cat_openstatus true/
 * point_openstatus false/point_section []；保存端 3 开关 toString 严格 "true" 归一 Boolean，
 * point_section 归一二元组数组〔List≥2 取前 2 / Map 双槽键转对〕，其余键原样）。Redis 覆盖可含额外键（不列契约）。
 * 副作用：无（Redis 读）；GET 不触发 @ShopLog。@Activated(routeAlias="pointsmall.template.setting.get")。
 */
@Schema(name = "PointsmallTemplateSettingGetSuccessEnvelope")
public class PointsmallTemplateSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "模板设置（缺省 + Redis 覆盖）")
	public PointsmallTemplateSettingGetDataDoc data;

	@Schema(name = "PointsmallTemplateSettingGetData")
	public static class PointsmallTemplateSettingGetDataDoc {

		@Schema(description = "PC 轮播图 URL 数组（缺省 3 个官方 CDN 图；保存端非集合归 []）",
				example = "[\"https://b-img-cdn.yuanyuanke.cn/image/21/2021/03/05/f9d2d5928c7c9ec97f4b1e2a473f44078PjR2ONSsqs5xTza01jT53e437T35ILB\"]")
		public List<String> pc_banner;

		@Schema(description = "首页栏目开关（缺省 4 键；保存端归一）")
		public PointsmallTemplateScreenDoc screen;
	}

	@Schema(name = "PointsmallTemplateScreen", description = "栏目开关（恒含 4 键；其余存储键透传）")
	public static class PointsmallTemplateScreenDoc {

		@Schema(description = "品牌栏目开关（缺省 true；保存端 toString 严格 \"true\" 归一 Boolean）", example = "true")
		public Boolean brand_openstatus;

		@Schema(description = "分类栏目开关（缺省 true；同归一）", example = "true")
		public Boolean cat_openstatus;

		@Schema(description = "积分栏目开关（缺省 false；同归一）", example = "false")
		public Boolean point_openstatus;

		@Schema(description = "积分区间数组（缺省 []；保存端归一二元组：List≥2 取前 2 元素 / Map 双槽键 0・1 转对；其他元素原样）",
				example = "[[0,100]]")
		public List<Object> point_section;
	}
}