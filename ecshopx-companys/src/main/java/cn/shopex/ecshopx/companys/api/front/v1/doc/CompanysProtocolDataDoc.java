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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；站点协议 data（恒 5 键全字符串：type/title/content/update_date/take_effect_date；type 空白或无该协议 → 全空串；命中 → coalesceString 规范化；Redis 缺失 DB 回填缓存为副作用）。
 */
@Schema(name = "CompanysProtocolData")
public class CompanysProtocolDataDoc {

	@Schema(description = "协议类型（回显；无 → 空串）", example = "member_register")
	public String type;

	@Schema(description = "标题（缺省标题按类型；无 → 空串）", example = "会员注册协议")
	public String title;

	@Schema(description = "正文 HTML（无 → 空串）", example = "")
	public String content;

	@Schema(description = "更新日期（无 → 空串）", example = "")
	public String update_date;

	@Schema(description = "生效日期（无 → 空串）", example = "")
	public String take_effect_date;
}
