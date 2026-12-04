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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；复制大转盘活动请求体（@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。仅读取 activity_id（回退 id）/country_code，其余键忽略。
 */
@Schema(name = "PromotionsTurntableCopyBody")
public class PromotionsTurntableCopyBodyDoc {

	@Schema(description = "源活动 ID（**必填正整数**；缺失时回退 id 键；String.valueOf 后 trim 解析："
			+ "缺失/空白/0/≤0 → 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」；id+company 查无 → 422「未查询到更新数据」）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object activity_id;

	@Schema(description = "源活动 ID 备用键（仅 activity_id 缺失（null）时读取；校验同上）", example = "1")
	public Object id;

	@Schema(description = "多语言语言标签（可选；非空优先于请求头语言；决定副本 activity_name/intro 多语言写表后缀）", example = "zh-CN")
	public String country_code;
}
