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
 * 仅 OpenAPI 文档；管理员购物车新增成功信封，对应
 * {@code ApiResult.ok(OperatorCartAddDataService.toColumnMap(row))}：data 恒 8 键。
 * num≤0 命中已有行时删除该行，Service 返回空 Map，控制器改回
 * {@code ApiResult.ok(Collections.emptyList())} → data 为空数组 []。
 */
@Schema(name = "CompanysOperatorCartAddSuccessEnvelope")
public class CompanysOperatorCartAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"新增/更新后的购物车行（恒 8 键，CompanysOperatorCartAddData）；"
							+ "num≤0 删除已有行时为空数组 []（CompanysOperatorCartAddEmptyData）",
			oneOf = {CompanysOperatorCartAddDataDoc.class, CompanysOperatorCartAddEmptyDataDoc.class})
	public Object data;

	@Schema(name = "CompanysOperatorCartAddData")
	public static class CompanysOperatorCartAddDataDoc {

		@Schema(description = "购物车行 ID（companys_operator_cart 自增主键，新增回填；更新沿用原值）", example = "10")
		public Long cart_id;

		@Schema(description = "租户 ID（JWT company_id）", example = "100")
		public Long company_id;

		@Schema(description = "店铺 ID（入参 distributor_id，0=平台池/总部）", example = "0")
		public Long distributor_id;

		@Schema(
				description = "操作员 ID（JWT 当前 acting：Operator operator_id / POS pos_store_account_id，回退 id）",
				example = "1")
		public Long operator_id;

		@Schema(description = "货品 ID（入参 item_id）", example = "1001")
		public Long item_id;

		@Schema(description = "数量（is_accumulate=true 时为入参 num+原数量，否则为入参 num）", example = "2")
		public Long num;

		@Schema(description = "是否勾选（入参 is_checked 弱类型归一后的布尔）", example = "true")
		public Boolean is_checked;

		@Schema(
				description = "商品特殊类型（items.special_type 原样，空白归 normal；已知 normal 普通 / drug 处方药，非封闭枚举）",
				example = "normal")
		public String special_type;
	}

	@Schema(
			name = "CompanysOperatorCartAddEmptyData",
			description = "空数组 []（无元素）：num≤0 命中已有购物车行，删除该行后的成功返回")
	public static class CompanysOperatorCartAddEmptyDataDoc extends java.util.ArrayList<Object> {}
}