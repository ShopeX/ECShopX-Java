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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；微信模板编辑成功 data（更新后重查行，恒 13 键）。
 * domain：DB 列空白/JSON null → null；对象 → Map；数组 → List；标量/非法 JSON → {}。其余键 DB 行值原样（可能 null）。
 */
@Schema(name = "WechatWxappTemplateWxappData")
public class WechatWxappTemplateWxappDataDoc {

	@Schema(description = "模板行 id", example = "3")
	public Long id;

	@Schema(description = "模板 key", example = "yykweishop")
	public String key_name;

	@Schema(description = "模板显示名", example = "默认商城模板")
	public String name;

	@Schema(description = "模板标签", example = "default")
	public String tag;

	@Schema(description = "微信模板ID", example = "12")
	public Integer template_id;

	@Schema(description = "微信模板ID2", example = "0")
	public Integer template_id_2;

	@Schema(description = "模板版本", example = "v1.0.1")
	public String version;

	@Schema(description = "是否独占", example = "false")
	public Boolean is_only;

	@Schema(description = "模板描述", example = "默认模板")
	public String description;

	@Schema(description = "是否禁用", example = "false")
	public Boolean is_disabled;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Integer created;

	@Schema(description = "更新时间秒（缺省自动当前秒）", example = "1767225600")
	public Integer updated;

	@Schema(description = "域名（DB JSON 解码：对象 Map / 数组 List / 空白・null → null / 标量・非法 → {}）", example = "{\"requestdomain\":[\"https://api.example.com\"]}")
	public Object domain;
}
