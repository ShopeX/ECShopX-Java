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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；模板基础信息响应（**非 ApiResult：{"data":{...}}，无 code/msg**，
 * wechat front WxappController.getPagestemplateBaseinfo → WxappPagestemplateBaseinfoService）。
 *
 * <p>组装三部分：
 * <ul>
 *   <li>**color_style 恒在**：内部以 name=""、page_name=color_style 调页面参数配置（聚合模式），
 *       取 list[0].params.data[0] 的 primary/accent/marketing；任一层缺失 → **三键空串**</li>
 *   <li>**模板设置行（条件展开）**：按 (company_id, regionauth_id, pages_template_id=0) 命中时，
 *       把设置行的 **11 键 + 条件 tab_bar_lang 直接平铺进 data**（id/company_id/regionauth_id/index_type/
 *       pages_template_id/is_enforce_sync/is_open_recommend/is_open_wechatapp_location/is_open_scan_qrcode/
 *       tab_bar/is_open_official_account）；查无则这些键不出现</li>
 *   <li>**title 恒在**：微信小店品牌名（wx_shops 设置 brand_name，缺失 → 空串）</li>
 * </ul>
 *
 * <p>regionauth_id 非数字/≤0 归 0；country_code 缺省 zh-CN；version 透传给页面参数配置（缺省 v1.0.0）。
 * template_name 缺省/未知 → 嵌入 400「小程序模板不存在」（由内部页面参数配置抛出）。
 *
 * <p>副作用：无（只读 SELECT/Redis + 语言分表读）。
 */
@Schema(
		name = "WechatFrontPagestemplateBaseinfoBody",
		description = "模板基础信息响应（裸 {data}；color_style/title 恒在 + 设置行条件平铺）")
public class WechatFrontPagestemplateBaseinfoBodyDoc {

	@Schema(description = "模板基础信息（2 固定键 + 设置行条件平铺键）")
	public WechatFrontPagestemplateBaseinfoDataDoc data;

	@Schema(
			name = "WechatFrontPagestemplateBaseinfoData",
			description = "模板基础信息（color_style/title 恒在；设置行命中时平铺 11 键 + 条件 tab_bar_lang）")
	public static class WechatFrontPagestemplateBaseinfoDataDoc {

		@Schema(description = "主题色（恒 3 键，缺失为空串）")
		public WechatFrontPagestemplateColorStyleDoc color_style;

		@Schema(description = "站点标题（微信小店 brand_name；缺失 → 空串）", example = "示例商城")
		public String title;

		@Schema(description = "**条件平铺**：模板设置行 ID", example = "7")
		public Long id;

		@Schema(description = "**条件平铺**：公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "**条件平铺**：区域 ID", example = "0")
		public Long regionauth_id;

		@Schema(description = "**条件平铺**：首页类型", example = "1")
		public Integer index_type;

		@Schema(description = "**条件平铺**：模板 ID（本查询恒 0）", example = "0")
		public Long pages_template_id;

		@Schema(description = "**条件平铺**：强制同步", example = "2")
		public Integer is_enforce_sync;

		@Schema(description = "**条件平铺**：开启推荐", example = "2")
		public Integer is_open_recommend;

		@Schema(description = "**条件平铺**：开启小程序定位", example = "1")
		public Integer is_open_wechatapp_location;

		@Schema(description = "**条件平铺**：开启扫码", example = "2")
		public Integer is_open_scan_qrcode;

		@Schema(
				description = "**条件平铺**：底部导航 JSON 文本（非默认语种取语言分表值；可 null）",
				example = "{\"list\":[]}")
		public String tab_bar;

		@Schema(description = "**条件平铺**：开启公众号", example = "2")
		public Integer is_open_official_account;

		@Schema(
				description = "**条件平铺 + 条件键**：底部导航语言映射（非默认语种分表命中时才有）",
				example = "{\"en-US\":\"{\\\"list\\\":[]}\"}")
		public Map<String, Object> tab_bar_lang;
	}

	@Schema(name = "WechatFrontPagestemplateColorStyle", description = "主题色（恒 3 键）")
	public static class WechatFrontPagestemplateColorStyleDoc {

		@Schema(description = "主色（缺失 → 空串）", example = "#FF6600")
		public String primary;

		@Schema(description = "强调色（缺失 → 空串）", example = "#00A0E9")
		public String accent;

		@Schema(description = "营销色（缺失 → 空串）", example = "#E4393C")
		public String marketing;
	}
}
