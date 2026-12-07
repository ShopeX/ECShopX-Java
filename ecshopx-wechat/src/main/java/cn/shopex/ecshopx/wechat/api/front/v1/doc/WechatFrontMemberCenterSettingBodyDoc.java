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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；会员中心参数响应（**非 ApiResult：控制器直接返回 {"data":{...}}，无 code/msg**，
 * wechat front WxappController.getMemberCenterParamByTempName
 * → WxappMemberCenterSettingService.getMemberCenterParamByTempName）。
 *
 * <p>**data 恒 1 键 {list}，list 恒 1 元素，元素恒 1 键 {params}，params 恒 1 键 {data}**；
 * 最内层 data 是**三个页面配置的 data 对象按查询顺序合并**的结果（同名键后者覆盖）：
 * member_center_setting → member_center_redirect_setting → member_center_menu_setting
 * （查询按 sort_by → id 升序，页面名固定这三个）。
 *
 * <p>**缺少 member_center_menu_setting 行时补默认菜单开关**（9 个布尔全 true，见 DataDoc）。
 *
 * <p>各页面 params 在合并前会被写入 user_id（claims）/distributor_id=0/e_activity_id 缺省 0，
 * 但**这些键不在最内层 data 中**（只合并 params.data）。
 *
 * <p>template_name 缺省或未知 → 嵌入 400「小程序模板不存在」；params 解码非对象 → 嵌入 422「装修配置格式无效」。
 *
 * <p>副作用：无（只读 SELECT + 语言分表读）。
 */
@Schema(
		name = "WechatFrontMemberCenterSettingBody",
		description = "会员中心参数响应（裸 {data}；data.list 恒 1 元素，最内层为合并后的配置）")
public class WechatFrontMemberCenterSettingBodyDoc {

	@Schema(description = "会员中心参数（恒 1 键 list）")
	public WechatFrontMemberCenterSettingDataDoc data;

	@Schema(name = "WechatFrontMemberCenterSettingData", description = "会员中心参数（list 恒 1 元素）")
	public static class WechatFrontMemberCenterSettingDataDoc {

		@Schema(description = "**恒 1 元素**（三页面配置合并后的单一包装）")
		public List<WechatFrontMemberCenterSettingItemDoc> list;
	}

	@Schema(name = "WechatFrontMemberCenterSettingItem", description = "合并结果包装（恒 1 键 params）")
	public static class WechatFrontMemberCenterSettingItemDoc {

		@Schema(description = "参数包装（恒 1 键 data）")
		public WechatFrontMemberCenterSettingParamsDoc params;
	}

	@Schema(name = "WechatFrontMemberCenterSettingParams", description = "参数包装（恒 1 键 data）")
	public static class WechatFrontMemberCenterSettingParamsDoc {

		@Schema(description = "合并后的会员中心配置（动态键；缺省菜单开关见下）")
		public WechatFrontMemberCenterSettingMergedDoc data;
	}

	@Schema(
			name = "WechatFrontMemberCenterSettingMerged",
			description = "合并后的会员中心配置（**动态键**：三页面 data 合并；下列 9 键为菜单默认值）")
	public static class WechatFrontMemberCenterSettingMergedDoc {

		@Schema(description = "自提订单入口（**菜单行缺失时默认 true**）", example = "true")
		public Boolean ziti_order;

		@Schema(description = "扩展信息入口（默认 true）", example = "true")
		public Boolean ext_info;

		@Schema(description = "拼团入口（默认 true）", example = "true")
		public Boolean group;

		@Schema(description = "助力活动入口（默认 true）", example = "true")
		public Boolean boost_activity;

		@Schema(description = "助力订单入口（默认 true）", example = "true")
		public Boolean boost_order;

		@Schema(description = "投诉入口（默认 true）", example = "true")
		public Boolean complaint;

		@Schema(description = "活动入口（默认 true）", example = "true")
		public Boolean activity;

		@Schema(description = "充值入口（默认 true）", example = "true")
		public Boolean recharge;

		@Schema(description = "会员码入口（默认 true）", example = "true")
		public Boolean member_code;
	}
}
