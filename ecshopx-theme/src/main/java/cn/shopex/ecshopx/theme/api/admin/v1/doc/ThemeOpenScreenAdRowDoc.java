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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；开屏广告设置行（OpenScreenAdColumnNamesDataMapper 15 键；getInfo 对 ad_url 二次处理：
 * **非空 JSON 文本解析为任意 JSON 值（对象/数组等，保存端写入请求 ad_url 的序列化）；解析失败 → null；空白保留原值**）。
 * 每公司至多一行。start_time/end_time 缺省 0 / 2147483647（保存端不再要求展示窗口）。
 */
@Schema(name = "ThemeOpenScreenAdRow")
public class ThemeOpenScreenAdRowDoc {

	@Schema(description = "配置ID", example = "1")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "广告素材 URL", example = "https://cdn.example.com/ad/splash.jpg")
	public String ad_material;

	@Schema(description = "是否启用（0/1；默认 0）", example = "1")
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

	@Schema(description = "跳转配置（**JSON 解析后的任意值**（保存端 ad_url 序列化）；解析失败 null；空白保留原文）",
			example = "{\"type\":\"goods\",\"id\":3001}")
	public Object ad_url;

	@Schema(description = "应用端（字符串原值；默认 \"0\"）", example = "0")
	public String app;

	@Schema(description = "展示开始（Unix 秒；缺省 0）", example = "0")
	public Long start_time;

	@Schema(description = "展示结束（Unix 秒；缺省 2147483647）", example = "2147483647")
	public Long end_time;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;
}
