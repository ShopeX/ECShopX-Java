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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；扫条形码加入购物车成功信封，对应
 * {@code ApiResult.ok(OperatorCartAddDataService.addCartData(..., num=1, isChecked=true, accumulate=true, ...))}：
 * data 恒 8 键（与购物车新增同形）。扫码 num 恒 1：无行 INSERT、有行累加 UPDATE，不会返回空数组。
 */
@Schema(name = "CompanysOperatorScanAddCartSuccessEnvelope")
public class CompanysOperatorScanAddCartSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "加购后的购物车行（恒 8 键，CompanysOperatorScanAddCartData）")
	public CompanysOperatorScanAddCartDataDoc data;

	@Schema(name = "CompanysOperatorScanAddCartData")
	public static class CompanysOperatorScanAddCartDataDoc {

		@Schema(description = "购物车行 ID（新增回填；累加沿用原值）", example = "10")
		public Long cart_id;

		@Schema(description = "租户 ID（JWT company_id）", example = "100")
		public Long company_id;

		@Schema(description = "店铺 ID（入参 distributor_id，0=平台池/总部）", example = "0")
		public Long distributor_id;

		@Schema(
				description = "操作员 ID（JWT 当前 acting：Operator operator_id / POS pos_store_account_id，回退 id）",
				example = "1")
		public Long operator_id;

		@Schema(description = "货品 ID（条码解析结果）", example = "1001")
		public Long item_id;

		@Schema(description = "数量（新增 1；累加为原数量+1）", example = "1")
		public Long num;

		@Schema(description = "是否勾选，扫码恒 true", example = "true")
		public Boolean is_checked;

		@Schema(
				description = "商品特殊类型（items.special_type 原样，空白归 normal；已知 normal / drug，非封闭枚举）",
				example = "normal")
		public String special_type;
	}
}