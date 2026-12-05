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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 兑换券锁定商品入参（front UserDiscountController.exchangeCard，@FlexibleBody）。
 * 证据：mergeExchangeCardInput——Content-Type 含 application/json → query 参数 map 先铺底、body 同名键覆盖；
 * 非 JSON → **仅 body**（FlexibleBody 解析 form）。三键均必填：
 * user_card_id/item_id 缺失/null/宽松 Long ≤0 → Resource「参数错误」；
 * distributor_id 键缺失/null → 「参数错误」；宽松 Long 失败回落 -1 → <0 → 「参数错误」（**0 合法=平台**）。
 */
@Schema(name = "KaquanFrontExchangeCardBody", description = "兑换券锁定商品入参（3 必填键）")
public class KaquanFrontExchangeCardBodyDoc {

	@Schema(description = "用户券记录 ID（kaquan_user_discount.id；必填正整数；缺失/非法 → 嵌入 422 参数错误；查无 → 兑换券不存在）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
	public Long user_card_id;

	@Schema(description = "兑换目标商品 SKU ID（必填正整数；模板 use_bound≠0 时须在适用商品/分类树/标签/品牌范围内）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "6938")
	public Long item_id;

	@Schema(description = "店铺 ID（必填；0=平台；>0 须存在且在模板店铺白名单（库 \",id,\" 串）内；负数/非整数 → 嵌入 422 参数错误）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
	public Long distributor_id;
}