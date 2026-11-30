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
 * 仅 OpenAPI 文档；失效购物车行。{@code OperatorCartHandleValidCartService.handle} 中
 * 未通过校验的行按原样进入 invalid_cart：仅含基础 10 键
 * （{@code operatorCartEntityToRowMap}），在 sale_price 写入之后才判失效的分支
 * （num≤0 且库存≤0 / type=1 跨境）另含 sale_price。失效行不参与促销/券/积分覆盖；
 * 格式化后仍失效的行由 {@code OperatorCartCleanupService.deleteByCartIds} 删除。
 */
@Schema(name = "CompanysOperatorCartListInvalidRow", description = "失效购物车行（基础 10 键，部分分支另含 sale_price）")
public class CompanysOperatorCartListInvalidRowDoc {

	@Schema(description = "购物车行 ID", example = "632")
	public Long cart_id;

	@Schema(description = "租户 ID（落库 company_id）", example = "38")
	public Long company_id;

	@Schema(description = "操作员 ID（落库 operator_id）", example = "21")
	public Long operator_id;

	@Schema(description = "店铺 ID（落库 distributor_id）", example = "129")
	public Long distributor_id;

	@Schema(description = "货品 ID", example = "7667")
	public Long item_id;

	@Schema(description = "数量（null→1；库存不足分支可能已被内存钳制为剩余库存）", example = "1")
	public Long num;

	@Schema(description = "是否勾选", example = "true")
	public Boolean is_checked;

	@Schema(description = "商品特殊类型（null→normal）", example = "normal")
	public String special_type;

	@Schema(description = "行店铺类型（空值补 shop_offline）", example = "shop_offline")
	public String shop_type;

	@Schema(description = "分桶店铺 ID（=distributor_id，null→0）", example = "129")
	public Long shop_id;

	@Schema(description = "销售单价（分；仅 num≤0 且库存≤0 / type=1 分支的失效行携带）", example = "19900")
	public Long sale_price;
}