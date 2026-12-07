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

/**
 * 仅 OpenAPI 文档；首页配置响应（**非 ApiResult：控制器直接返回 {"data":{...}}，无 code/msg**，
 * wechat front WxappController.getCommonSetting → WxappCommonSettingFacadeImpl.getCommonSetting）。
 *
 * <p>**data 恒 10 键**，聚合客服、库存/白名单开关、分享参数、存储驱动、积分名称、分类样式、CRM 开关与默认货币。
 * 多数子块来自 Redis，读失败或非法 JSON 时各自回落默认值（不抛错）。
 *
 * <p>**副作用**：多数子块只读 Redis/DB；**默认货币查无时会 INSERT 一条 CNY 汇率行**。
 */
@Schema(
		name = "WechatFrontCommonSettingBody",
		description = "首页配置响应（裸 {data}，无 code/msg；data 恒 10 键）")
public class WechatFrontCommonSettingBodyDoc {

	@Schema(description = "首页通用配置（恒 10 键）")
	public WechatFrontCommonSettingDataDoc data;

	@Schema(name = "WechatFrontCommonSettingData", description = "首页通用配置（10 键）")
	public static class WechatFrontCommonSettingDataDoc {

		@Schema(description = "美洽客服配置（4 固定键）")
		public WechatFrontCommonSettingMeiqiaDoc meiqia;

		@Schema(description = "一洽客服配置（2 固定键）")
		public WechatFrontCommonSettingEchatDoc echat;

		@Schema(description = "无库存商品隐藏开关（布尔；读取异常回落 false）", example = "false")
		public Boolean nostores_status;

		@Schema(description = "白名单开关（布尔；配置缺失 → false）", example = "false")
		public Boolean whitelist_status;

		@Schema(description = "分享携带门店参数开关（布尔；true 或字符串 \"true\" 为真）", example = "false")
		public Boolean distributor_param_status;

		@Schema(
				description = "存储驱动（DISK_DRIVER 环境变量优先，其次 storage.driver，最后 local）",
				example = "local")
		public String disk_driver;

		@Schema(description = "积分名称（按 country_code 取语言覆盖；缺省「积分」）", example = "积分")
		public String point_rule_name;

		@Schema(description = "分类页样式（配置缺失/异常 → category）", example = "category")
		public String category_style;

		@Schema(description = "DM CRM 积分打通开关（布尔；配置缺失/异常 → false）", example = "false")
		public Boolean dmcrm_is_open;

		@Schema(description = "默认货币（最多 8 键，null 字段省略）")
		public WechatFrontCommonSettingCurrencyDoc currency;
	}
}
