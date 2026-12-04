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
 * 仅 OpenAPI 文档；秒杀状态（结束活动）请求体（@FlexibleBody(required=false) Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖（请求传值无效）。仅读取 seckill_id/country_code 两键，其余键忽略。
 */
@Schema(name = "PromotionsSeckillUpdateStatusBody")
public class PromotionsSeckillUpdateStatusBodyDoc {

	@Schema(description = "秒杀活动 ID（**必填正整数**；Number 或可 parse 字符串 trim；缺失/非法/≤0 → 422「秒杀活动 ID 必填」；"
			+ "id+company 查无 / UPDATE 0 行 → 422「未查询到更新数据」）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object seckill_id;

	@Schema(description = "多语言语言标签（可选；非空优先于请求头语言；决定多语言 updateForSeckill 写表后缀）", example = "zh-CN")
	public String country_code;
}
