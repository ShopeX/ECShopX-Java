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
 * 仅 OpenAPI 文档；C 端开屏广告成功信封（**标准 ApiResult**，theme front
 * OpenScreenAdController.getInfo → OpenScreenAdWxappGetInfoService.getInfo）。
 *
 * <p>**data 双形态**：命中 → **15 键对象**；无启用且在展示窗口内的配置 → **空数组 []**（仍成功）。
 * 命中规则：company_id 匹配 + is_enable=1 + start_time ≤ now ≤ end_time，**按 id 倒序取最新一条**。
 *
 * <p>ad_url 由 DB JSON 文本解码为任意 JSON 值；**空白/null/非法 JSON → null**（后管端点是保留原文，此处不同）。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "ThemeFrontOpenScreenAdSuccessEnvelope",
		description = "开屏广告成功信封（标准 ApiResult；data 为 15 键对象或空数组 []）")
public class ThemeFrontOpenScreenAdSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "开屏广告配置（命中 → 15 键对象；无有效配置 → **空数组 []**）",
			oneOf = {ThemeFrontOpenScreenAdDataDoc.class, List.class})
	public Object data;

	@Schema(name = "ThemeFrontOpenScreenAdData", description = "开屏广告配置（恒 15 键）")
	public static class ThemeFrontOpenScreenAdDataDoc {

		@Schema(description = "配置ID", example = "1")
		public Long id;

		@Schema(description = "公司ID", example = "1")
		public Long company_id;

		@Schema(description = "广告素材 URL", example = "https://cdn.example.com/ad/splash.jpg")
		public String ad_material;

		@Schema(description = "是否启用（**本端点只查 is_enable=1 的行，故恒 1**）", example = "1")
		public Integer is_enable;

		@Schema(description = "曝光时间（always=每次 / first=仅首次；默认 first）", example = "first")
		public String show_time;

		@Schema(description = "位置（字符串原值；默认 \"0\"）", example = "0")
		public String position;

		@Schema(description = "是否跳转（0/1；默认 0）", example = "1")
		public Integer is_jump;

		@Schema(description = "素材类型（默认 1）", example = "1")
		public Integer material_type;

		@Schema(description = "等待秒数（默认 0）", example = "3")
		public Integer waiting_time;

		@Schema(
				description = "跳转配置（**JSON 解析后的任意值**（保存端 ad_url 序列化）；"
						+ "**空白/null/解析失败一律为 null**，与后管端点保留原文的行为不同）",
				example = "{\"type\":\"goods\",\"id\":3001}",
				nullable = true)
		public Object ad_url;

		@Schema(description = "应用端（字符串原值；默认 \"0\"）", example = "0")
		public String app;

		@Schema(description = "展示开始（Unix 秒；缺省 0；**本端点要求 ≤ now**）", example = "0")
		public Long start_time;

		@Schema(description = "展示结束（Unix 秒；缺省 2147483647；**本端点要求 ≥ now**）", example = "2147483647")
		public Long end_time;

		@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
		public Integer updated;

	}
}
