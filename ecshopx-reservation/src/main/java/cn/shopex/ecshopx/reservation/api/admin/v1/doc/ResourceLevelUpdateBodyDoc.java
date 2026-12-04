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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新资源位请求体（@FlexibleBody(required=false) Map；JSON 请求 query 同名键合并，body 覆盖 query；非 JSON CT 仅 body）。
 * company_id 以 Operator JWT 覆盖。校验批 name→description→materialIds，多错误全角「，」连接（**无尾逗号**）。
 * status 强制 active；imageUrl 缺省置 null（**每次更新覆盖**）。
 */
@Schema(name = "ResourceLevelUpdateBody")
public class ResourceLevelUpdateBodyDoc {

	@Schema(description = "资源位 ID（缺失/null/空白 → 不报错 status=false；非数字 → 422「resourceLevelId 格式错误」；id+company 查无 → status=false）",
			example = "3")
	public Object resourceLevelId;

	@Schema(description = "资源位名称（**必填非空**（trim）；否则批内「资源位名称必填」；无长度上限）",
			example = "包厢A", requiredMode = Schema.RequiredMode.REQUIRED)
	public String name;

	@Schema(description = "简介（**必填非空**（trim）；否则批内「简介必填」；无长度上限）",
			example = "可容纳 6 人", requiredMode = Schema.RequiredMode.REQUIRED)
	public String description;

	@Schema(description = "服务项目 ID 数组（**必填键且为数组/集合**；缺失/null/空白字符串/非数组 → 批内「服务项目必填」；"
			+ "元素 null/非整数 → 批内「服务项目格式错误」；空数组合法 → 清空关联；**非空时 shopId 须可 parse Long 否则真实 500**）",
			example = "[10,11]", requiredMode = Schema.RequiredMode.REQUIRED)
	public java.util.List<Object> materialIds;

	@Schema(description = "门店 ID（字符串；trim 后作为 **UPDATE WHERE shop_id 精确匹配**（空串匹配空串行）；缺省空串；"
			+ "materialIds 非空时须可 parse Long（重建关联行 shop_id），否则真实 500）",
			example = "5")
	public Object shopId;

	@Schema(description = "门店名（可选；**仅入操作日志，不落库**）", example = "示例门店")
	public String shopName;

	@Schema(description = "图片 URL（可选；trim 空白 → null；**缺省也置 null（覆盖旧值）**）", example = "https://cdn.example.com/room.jpg")
	public String imageUrl;
}
