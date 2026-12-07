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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；会员中心分享设置成功信封（**标准 ApiResult**，theme front
 * MemberCenterShareController.getInfo → MemberCenterShareSetService.getInfo）。
 *
 * <p>**data 是联合形态**：命中配置 → **8 键对象**；
 * **未命中 / 匿名且 company_id ≤0 或非数字 → 空数组 []**（不是 {}，也不报错）。
 *
 * <p>company_id 来源分两路：**有 H5 claims 时取 H5_COMPANY_ID 属性**（缺失/非数字/≤0 → 嵌入 400「缺少company_id」）；
 * **无 claims（匿名）时取 query company_id**（缺省/空白 → **嵌入 422**「缺少company_id」）。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "ThemeFrontMemberCenterShareSuccessEnvelope",
		description = "会员中心分享成功信封（标准 ApiResult；data 为 8 键对象或空数组 []）")
public class ThemeFrontMemberCenterShareSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "分享设置（命中 → 8 键对象；未命中/非法 company_id → **空数组 []**）",
			oneOf = {ThemeFrontMemberCenterShareDataDoc.class, List.class})
	public Object data;

	@Schema(name = "ThemeFrontMemberCenterShareData", description = "会员中心分享设置（恒 8 键）")
	public static class ThemeFrontMemberCenterShareDataDoc {

		@Schema(description = "分享设置主键", example = "3")
		public Long theme_member_center_share_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "分享标题（页面名称）", example = "会员中心")
		public String share_title;

		@Schema(description = "分享描述", example = "快来看看我的会员权益")
		public String share_description;

		@Schema(description = "小程序分享图（null 归一空串）", example = "https://cdn.example.com/share/wxapp.png")
		public String share_pic_wechatapp;

		@Schema(description = "H5 分享图（null 归一空串）", example = "https://cdn.example.com/share/h5.png")
		public String share_pic_h5;

		@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1764892800")
		public Integer updated;
	}
}
