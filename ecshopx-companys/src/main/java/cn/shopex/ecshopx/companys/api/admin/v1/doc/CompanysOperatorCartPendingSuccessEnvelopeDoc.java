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
 * 仅 OpenAPI 文档；管理员购物车挂单成功信封，对应
 * {@code ApiResult.ok(OperatorPendingOrderService.toPendingResultMap(inserted))}：
 * data 恒 9 键。pending_data 为购物车快照 JSON 数组<b>字符串</b>（未解析），
 * 每行 10 键来自 {@code snapshotCurrentCartAsPendingIfNonEmpty} 的 cartRowsAsListOfMaps。
 */
@Schema(name = "CompanysOperatorCartPendingSuccessEnvelope")
public class CompanysOperatorCartPendingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建挂单行（恒 9 键）")
	public CompanysOperatorCartPendingDataDoc data;

	@Schema(name = "CompanysOperatorCartPendingData")
	public static class CompanysOperatorCartPendingDataDoc {

		@Schema(description = "挂单 ID（operator_pending_order 自增主键，插入后回填）", example = "1")
		public Long pending_id;

		@Schema(description = "租户 ID（JWT company_id）", example = "100")
		public Long company_id;

		@Schema(description = "店铺 ID（入参 distributor_id，缺省 0=总部）", example = "0")
		public Long distributor_id;

		@Schema(description = "操作员 ID（JWT 当前 acting operator_id）", example = "1")
		public Long operator_id;

		@Schema(description = "会员 ID（入参 user_id，缺省 0；仅落库归属，不参与购物车定位）", example = "5")
		public Long user_id;

		@Schema(description = "挂单类型，本接口固定 cart", example = "cart")
		public String pending_type;

		@Schema(
				description =
						"购物车快照 JSON 数组字符串（未解析为数组）。每行 10 键：cart_id（购物车行 ID）、"
								+ "company_id、distributor_id、operator_id、item_id（货品 ID）、num（数量）、"
								+ "is_checked（0/1，源布尔归一）、special_type（商品特殊类型，原样）、"
								+ "shop_id（=distributor_id）、shop_type（固定 shop_offline）",
				example =
						"[{\"cart_id\":10,\"company_id\":100,\"distributor_id\":0,\"operator_id\":1,"
								+ "\"item_id\":1001,\"num\":2,\"is_checked\":1,\"special_type\":\"normal\","
								+ "\"shop_id\":0,\"shop_type\":\"shop_offline\"}]")
		public String pending_data;

		@Schema(description = "创建时间（Unix 秒，插入时当前时间）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，与 created 同值）", example = "1700000000")
		public Integer updated;
	}
}