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
 * 仅 OpenAPI 文档；删除满减满折请求体（MarketingActivityController.deleteMarketingActivity，@FlexibleBody required=false）。
 * **双通道 mergeInput：query 首个非空白值先取，body 同名键覆盖**。读取 marketing_id/isEnd/country_code 三键。
 * marketing_id 必填正整数（缺失/非数字/≤0 → 422「marketing_id 必填」）。
 * **isEnd 分支**：合并值缺失/null/false/0/空串/字符串 0 或 false → 物理删除；
 * 或 query 阶段 isEnd 恰为字符串 false → 也物理删除（即使 body 覆盖为真值）；其余 → 提前结束。
 */
@Schema(name = "PromotionsMarketingDeleteBody")
public class PromotionsMarketingDeleteBodyDoc {

	@Schema(description = "活动 ID（**必填正整数**；query 空白时取 body；缺失/非数字/≤0 → 422「marketing_id 必填」）", example = "1")
	public Object marketing_id;

	@Schema(description = "是否提前结束（缺失/false/0/空串/0串/false串 → 物理删除分支；真值 → 提前结束；**query isEnd=false 强制物理删除**）", example = "true")
	public Object isEnd;

	@Schema(description = "国家码（决定多语言翻译与错误文案语言；缺省配置默认 zh-CN）", example = "CN")
	public String country_code;

}
