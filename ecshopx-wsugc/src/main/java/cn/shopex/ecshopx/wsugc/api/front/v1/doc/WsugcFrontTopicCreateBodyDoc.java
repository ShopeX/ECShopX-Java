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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建话题请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则按 Content-Type 分支**：JSON 下 body 覆盖同名 query/form；非 JSON 只用 body。
 * **只提取 topic_id / topic_name / user_id / company_id 四键**（其余忽略）。
 *
 * <p>**topic_name 必填**（trim 后非空）；**topic_id 虽被提取但服务侧不读取**（本端点只新建）；
 * user_id 仅 local profile 下作会员兜底。
 *
 * <p>**company_id 只影响同名校验范围，不影响写库公司**：写库公司恒取 claims.company_id（缺省 1）；
 * 同名校验用入参 company_id（缺失/null/空白/非数字 → **按 company_id IS NULL 查重**）。
 */
@Schema(
		name = "WsugcFrontTopicCreateBody",
		description = "创建话题请求体（topic_name 必填；topic_id 提取但不使用；company_id 仅决定查重范围）")
public class WsugcFrontTopicCreateBodyDoc {

	@Schema(
			description = "话题名称（**必填**；null 或 trim 后空白 → 嵌入 422「话题名称不能为空」；"
					+ "按 company_id 范围内同名已存在 → 422「同名话题已存在」）",
			example = "夏日穿搭")
	public Object topic_name;

	@Schema(description = "话题 ID（**被提取但服务侧不读取**，本端点只新建）", example = "0")
	public Object topic_id;

	@Schema(
			description = "会员 ID（**仅 local profile 且 claims 无有效 user_id 时生效**）",
			example = "102")
	public Object user_id;

	@Schema(
			description = "公司 ID（**只用于同名校验范围，不改变写库公司**；"
					+ "缺失/null/空白/非数字 → 查重条件为 **company_id IS NULL**）",
			example = "38")
	public Object company_id;
}