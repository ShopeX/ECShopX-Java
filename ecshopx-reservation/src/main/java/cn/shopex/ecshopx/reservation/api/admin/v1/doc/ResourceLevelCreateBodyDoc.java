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
 * 仅 OpenAPI 文档；新增资源位请求体（@FlexibleBody(required=false) Map；JSON 请求 query 同名键合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。校验批 shopId→name→description→materialIds，多错误全角「，」连接（无尾逗号）。
 * **与更新不同：name ≤10 字、description ≤100 字（Java length 计数）**；shopId 必填且须可 parse Long（服务层无条件 parse，非数字 → 真实 500 回滚）。
 */
@Schema(name = "ResourceLevelCreateBody")
public class ResourceLevelCreateBodyDoc {

	@Schema(description = "门店 ID（**必填非空**；缺失 → 批内「门店必选」；**服务层无条件 Long.parseLong——非数字 → 真实 500（事务回滚）**）",
			example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object shopId;

	@Schema(description = "资源位名称（**必填非空且 ≤10 字**（trim 后 String.length）；缺失 → 批内「资源位名称必填」；超长 → 「最多10字」）",
			example = "包厢A", requiredMode = Schema.RequiredMode.REQUIRED)
	public String name;

	@Schema(description = "简介（**必填非空且 ≤100 字**；缺失 → 批内「简介必填」；超长 → 「最多100字」）",
			example = "可容纳 6 人", requiredMode = Schema.RequiredMode.REQUIRED)
	public String description;

	@Schema(description = "服务项目 ID 数组（**必填键且为数组/集合**；缺失/null/空白字符串/非数组 → 批内「服务项目必填」；"
			+ "元素 null/非整数 → 批内「服务项目格式错误」；空数组合法 → 不建关联）",
			example = "[10,11]", requiredMode = Schema.RequiredMode.REQUIRED)
	public java.util.List<Object> materialIds;

	@Schema(description = "门店名（可选；落库 shop_name 快照）", example = "示例门店")
	public String shopName;

	@Schema(description = "图片 URL（可选；trim 空白/缺省 → null）", example = "https://cdn.example.com/room.jpg")
	public String imageUrl;
}
