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
 * 仅 OpenAPI 文档；批量角标请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；form：合并后 post_id/post_id[] 可解析 long 去重覆盖 + badges/badges[] 原始串去重覆盖为数组）。
 * badges：必填非空（缺席/null/空集合 → 422「badges参数不能为空」）；元素 truthy 且可解析整数才建关联（0/false/空白/非整数跳过）；**post.badges 列存全部元素逗号串（含无效段，代码原样）**。
 * post_id：必填（缺席/null → 422「post_id参数不能为空」）；标量/数组元素须可解析整数（否则 422「post_id 格式无效」）。
 * **双维度拒绝式租户守卫**：post 无行/行数不匹配/他租户 → 422「无权访问该笔记」；可解析 badge id 无行/他租户 → 422「无权访问该角标」。
 * 副作用：逐 post 重建 post_badge 关联 + UPDATE post.badges/updated。
 */
@Schema(name = "WsugcPostSetBadgesBody")
public class WsugcPostSetBadgesBodyDoc {

	@Schema(description = "笔记 id（标量或数组；元素须可解析整数）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[10,11]")
	public Object post_id;

	@Schema(description = "角标 id 列表（非空；truthy 可解析元素建关联；列存全部逗号串）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1,2]")
	public Object badges;
}
