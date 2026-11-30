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
 * 仅 OpenAPI 文档；店务立即购买（云仓分桶）请求体（4 键），对应
 * {@code OperatorCartController.cartFastBuyAdd} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后实际读取的全部 key。query 与 JSON body 双通道，同名键 body 覆盖 query；
 * {@code @FlexibleBody(required=false)}：空体/非法 JSON/非对象根静默忽略，纯 query 亦可。
 * 无键存在校验（均按值归一）：distributor_id/item_id/num ≤0 分别报
 * 店铺信息有误 / 购物车商品有误 / 购买数量有误；无 is_checked 入参（桶内恒勾选）。
 */
@Schema(
		name = "CompanysOperatorCartFastBuyAddBody",
		description =
				"店务立即购买请求体（4 键；query 与 body 双通道等价合并，同名键 body 优先；body 可整体省略）")
public class CompanysOperatorCartFastBuyAddBodyDoc {

	@Schema(
			description =
					"货品 ID（弱类型 long，缺省 0）。Number 取 longValue（小数截断）或数字字符串 trim 后解析，非数值归 0；"
							+ "≤0 报「购物车商品有误」；不存在报「商品不存在」；不属于该店铺报「无效商品」",
			example = "1001")
	public Long item_id;

	@Schema(
			description = "数量（弱类型 long，缺省 0）。≤0 报「购买数量有误」；大于云仓可售库存报「库存不足」",
			example = "2")
	public Long num;

	@Schema(
			description =
					"店铺 ID（弱类型 long，缺省 0；必须为有效店铺，不支持平台池 0）。≤0 报「店铺信息有误」；"
							+ "店铺不存在报「无效店铺」；非总部发货 SKU 且店铺未开启云仓可购买报「该店铺未开启云仓可购买」；"
							+ "门店有库存报「当前商品门店有库存，请从收银加购」",
			example = "129")
	public Long distributor_id;

	@Schema(
			description =
					"数量是否累加（可选，缺省 true）。仅 Redis 桶内已有同一 item_id 时累加原数量；"
							+ "不同货品直接覆盖整桶。Boolean 原样；\"false\"（忽略大小写）/\"0\" → false（覆盖数量）；"
							+ "其他值（含空串）→ true",
			example = "true")
	public Boolean is_accumulate;
}