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
 * 仅 OpenAPI 文档；会员中心模板响应（**非 ApiResult：{"data":{...}}，无 code/msg**，
 * wechat front WxappController.getPagestemplateMembercenter
 * → WxappMemberCenterSettingService.getPagestemplateMembercenter）。
 *
 * <p>**与 /wxapp/membercenter/setting 的两处差异**：
 * <ul>
 *   <li>**data 直接是合并后的配置对象**（没有 list/params/data 三层包装）</li>
 *   <li>**只查两个页面**：member_center_setting / member_center_redirect_setting
 *       （setting 端点查三个，含 menu）；但**缺菜单默认值时同样补 9 个布尔开关**</li>
 * </ul>
 *
 * <p>合并按 sort_by → id 升序，同名键后者覆盖；各页面 params 写入的 user_id/distributor_id/e_activity_id
 * **不出现在 data 中**（只合并 params.data）。
 *
 * <p>template_name 缺省/未知 → 嵌入 400「小程序模板不存在」；params 解码非对象 → 422「装修配置格式无效」。
 * version 缺省 v1.0.0；country_code 缺省 zh-CN。
 *
 * <p>副作用：无（只读 SELECT + 语言分表读）。
 */
@Schema(
		name = "WechatFrontPagestemplateMembercenterBody",
		description = "会员中心模板响应（裸 {data}；data 直接是合并配置，无 list 包装）")
public class WechatFrontPagestemplateMembercenterBodyDoc {

	@Schema(
			description = "合并后的会员中心配置（**直接平铺，无 list/params 包装**；缺省菜单开关见 schema）")
	public WechatFrontMemberCenterSettingBodyDoc.WechatFrontMemberCenterSettingMergedDoc data;
}
