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
 * 仅 OpenAPI 文档；店务立即购买（云仓分桶）成功信封，对应
 * {@code ApiResult.ok(OperatorCartFastBuyFacadeImpl.addFastBuyCartData(...))}：data 恒 8 键。
 * 立即购买不落 companys_operator_cart：行写入 Redis 单桶
 * {@code shop_fastbuy:sha1(companyId:operatorId:distributorId)}（TTL 600 秒），
 * cart_id 恒 0、is_checked 恒 true；同货品且 is_accumulate=true 时 num 累加，否则覆盖。
 */
@Schema(name = "CompanysOperatorCartFastBuyAddSuccessEnvelope")
public class CompanysOperatorCartFastBuyAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "立即购买桶行（恒 8 键，CompanysOperatorCartFastBuyAddData）")
	public CompanysOperatorCartFastBuyAddDataDoc data;

	@Schema(name = "CompanysOperatorCartFastBuyAddData")
	public static class CompanysOperatorCartFastBuyAddDataDoc {

		@Schema(description = "租户 ID（JWT company_id）", example = "100")
		public Long company_id;

		@Schema(
				description = "操作员 ID（JWT 当前 acting：Operator operator_id / POS pos_store_account_id，回退 id）",
				example = "1")
		public Long operator_id;

		@Schema(description = "店铺 ID（入参 distributor_id，必须 >0）", example = "129")
		public Long distributor_id;

		@Schema(description = "货品 ID（入参 item_id）", example = "1001")
		public Long item_id;

		@Schema(description = "是否勾选，恒 true（无 is_checked 入参）", example = "true")
		public Boolean is_checked;

		@Schema(
				description = "商品特殊类型（items.special_type 原样，空白归 normal；已知 normal 普通 / drug 处方药，非封闭枚举）",
				example = "normal")
		public String special_type;

		@Schema(description = "数量（同货品且 is_accumulate=true 时为桶内原数量+入参 num，否则为入参 num）", example = "2")
		public Long num;

		@Schema(description = "购物车行 ID，恒 0（Redis 桶，无数据库行）", example = "0")
		public Long cart_id;
	}
}