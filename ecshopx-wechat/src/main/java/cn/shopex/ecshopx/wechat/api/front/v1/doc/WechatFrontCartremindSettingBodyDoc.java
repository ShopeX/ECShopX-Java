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
 * 仅 OpenAPI 文档；购物车提醒设置响应（**非 ApiResult：控制器直接返回 {"data":{...}}，无 code/msg**，
 * wechat front WxappController.getCartremindSetting → WxaCartremindSettingService.getCartremindSetting）。
 *
 * <p>数据源 **Redis Hash wxaCartremind:{company_id} 的 field {company_id}**（shared 连接）。
 * 键/字段缺失、空白或非法 JSON → **默认 {is_open:false, remind_content:""}**。
 *
 * <p>**归一**：is_open 恒布尔（数字非 0、字符串 true/1/yes 为真，其余 false）；
 * remind_content 恒字符串（null → 空串）。**保存端写入的其它键会原样透传**（当前保存端只写这两键）。
 *
 * <p>副作用：无（只读 Redis）。
 */
@Schema(
		name = "WechatFrontCartremindSettingBody",
		description = "购物车提醒设置响应（裸 {data}，无 code/msg；data 至少 2 键）")
public class WechatFrontCartremindSettingBodyDoc {

	@Schema(description = "提醒设置（is_open/remind_content 恒在；保存端其它键透传）")
	public WechatFrontCartremindSettingDataDoc data;

	@Schema(name = "WechatFrontCartremindSettingData", description = "购物车提醒设置（2 固定键）")
	public static class WechatFrontCartremindSettingDataDoc {

		@Schema(
				description = "是否开启提醒（**恒布尔**；缺省 false；数字非 0 / 字符串 true|1|yes 视为真）",
				example = "false")
		public Boolean is_open;

		@Schema(
				description = "提醒文案（**恒字符串**；缺省空串；保存端限制 UTF-8 最多 100 字节）",
				example = "您有商品还未结算哦")
		public String remind_content;
	}
}
