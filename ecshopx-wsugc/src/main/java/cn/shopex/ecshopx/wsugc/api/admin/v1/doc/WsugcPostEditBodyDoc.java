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
 * 仅 OpenAPI 文档；笔记编辑请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；否则仅 body）。
 * **仅编辑 topics/badges/is_top/p_order/operator_id**（title/content 等其余键被忽略，与发布端点不同）。
 * post_id：必填正整数（缺席/null/空白/≤0 → 422「post_id不能为空」；非整数 → 422「post_id 格式无效」）；无行 → 422「未查询到更新数据」；他租户 → 422「无权访问该笔记」。
 * topics/badges：**有效值才更新**（逗号拼接；topics 有效才重建关联，badges 有效才重建；空值不触碰）。
 * **p_order/is_top 恒写入**：缺省 p_order=0/is_top=0（会重置既有值，代码原样）；is_top=1 → 落库 0/p_order=0 并触发置顶上限 2 篇淘汰。
 */
@Schema(name = "WsugcPostEditBody")
public class WsugcPostEditBodyDoc {

	@Schema(description = "笔记 id（必填正整数）", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
	public Object post_id;

	@Schema(description = "话题 id 列表（有效值才更新并重建关联；逗号拼接）", example = "[1,2]")
	public Object topics;

	@Schema(description = "角标 id 列表（有效值才更新并重建关联；非法段跳过）", example = "[1]")
	public Object badges;

	@Schema(description = "是否置顶（1 触发置顶上限淘汰；**恒写入，缺省 0 重置**）", example = "0")
	public Object is_top;

	@Schema(description = "排序（**恒写入，缺省 0 重置**；整数宽松解析）", example = "0")
	public Object p_order;

	@Schema(description = "操作人 id 兜底（仅 local profile 且 JWT operator_id 为 0 时生效）", example = "1001")
	public Object user_id;
}
