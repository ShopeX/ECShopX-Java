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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；笔记详情 badges 展开元素（角标列表行裁剪，仅 status=1 本租户命中；按原逗号串顺序）。
 * 固定键 badge_id/badge_name/badge_memo/created/status + created_text/status_text 派生 + badge_name_lang/badge_memo_lang 条件键（存在才保留）。
 */
@Schema(name = "WsugcPostDetailBadgeRow")
public class WsugcPostDetailBadgeRowDoc {

	@Schema(description = "角标 id", example = "1")
	public Object badge_id;

	@Schema(description = "角标名称（可被语言切片覆盖）", example = "新品")
	public Object badge_name;

	@Schema(description = "角标备注", example = "新品上架角标")
	public Object badge_memo;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Object created;

	@Schema(description = "创建时间文本（created>0）", example = "2026-01-01 00:00:00")
	public Object created_text;

	@Schema(description = "状态（恒 1，查询已过滤）", example = "1")
	public Object status;

	@Schema(description = "状态文案", example = "审核通过")
	public Object status_text;

	@Schema(description = "名称语言切片（条件键）", example = "{\"zh-CN\":\"新品\"}")
	public java.util.Map<String, String> badge_name_lang;

	@Schema(description = "备注语言切片（条件键）", example = "{\"zh-CN\":\"新品上架角标\"}")
	public java.util.Map<String, String> badge_memo_lang;
}
