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

package cn.shopex.ecshopx.pointsmall.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 积分商城模板设置成功信封（标准 ApiResult，pointsmall front SettingController.getSetting →
 * PointsmallFrontSettingReadService.getH5MergedSetting）。
 * 证据：data 恒 **3 键** {pc_banner,screen,entrance}：
 * pc_banner=模板层 Redis pointsmall_template_setting 覆盖默认 3 张 CDN 图（字符串数组）；
 * screen=模板层筛选开关（默认 brand_openstatus=true/cat_openstatus=true/point_openstatus=false/point_section=[]，
 * 存储覆盖透传）；entrance=基础层 Redis pointsmall_setting 归一化 **恒 2 布尔键**
 * {mobile_openstatus〔mobile_openstatus||mobileterminal_openstatus truthy〕,pc_openstatus}。
 * 副作用：无（只读 Redis）。
 */
@Schema(name = "PointsmallFrontSettingSuccessEnvelope")
public class PointsmallFrontSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "模板设置（恒 3 键）")
	public PointsmallFrontSettingDataDoc data;

	@Schema(name = "PointsmallFrontSettingData")
	public static class PointsmallFrontSettingDataDoc {

		@Schema(
				description = "PC 轮播图（字符串数组；默认 3 张 CDN 图，模板层存储覆盖）",
				example = "[\"https://b-img-cdn.yuanyuanke.cn/image/21/2021/03/05/f9d2d5928c7c9ec97f4b1e2a473f44078PjR2ONSsqs5xTza01jT53e437T35ILB\"]")
		public List<String> pc_banner;

		@Schema(description = "筛选开关（模板层覆盖默认）")
		public PointsmallFrontScreenDoc screen;

		@Schema(description = "入口开关（基础层归一化，恒 2 布尔键）")
		public PointsmallFrontEntranceDoc entrance;
	}

	@Schema(name = "PointsmallFrontScreen", description = "筛选开关（默认值如下；存储覆盖键透传）")
	public static class PointsmallFrontScreenDoc {

		@Schema(description = "品牌筛选开关（默认 true）", example = "true")
		public Boolean brand_openstatus;

		@Schema(description = "分类筛选开关（默认 true）", example = "true")
		public Boolean cat_openstatus;

		@Schema(description = "积分区间筛选开关（默认 false）", example = "false")
		public Boolean point_openstatus;

		@Schema(description = "积分区间段（默认 []；存储覆盖透传）", example = "[]")
		public List<Object> point_section;
	}

	@Schema(name = "PointsmallFrontEntrance")
	public static class PointsmallFrontEntranceDoc {

		@Schema(description = "移动端入口（mobile_openstatus 或 mobileterminal_openstatus truthy → true；默认 false）", example = "false")
		public Boolean mobile_openstatus;

		@Schema(description = "PC 入口（pc_openstatus truthy → true；默认 false）", example = "false")
		public Boolean pc_openstatus;
	}
}