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
 * 仅 OpenAPI 文档；管理员购物车更新请求体（5 键），对应
 * {@code OperatorCartController.updateCartData} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后实际读取的全部 key。query 与 JSON body 双通道，同名键 body 覆盖 query；
 * {@code @FlexibleBody(required=false)}：空体/非法 JSON/非对象根静默忽略，纯 query 亦可。
 * item_id 为「键必填」（containsKey 判定）；distributorIdPresent 恒 true（无键存在校验，缺省 0）；
 * 非 JSON 通道 distributor_id 缺键时可由 {@code @Activated} 店铺上下文回填
 * （{@code FlexibleHttpServletParameterMap.mergeActivatedAttributes}，仅 distributor 账号已选店铺）。
 */
@Schema(
		name = "CompanysOperatorCartUpdateBody",
		description = "管理员购物车更新请求体（5 键；query 与 body 双通道等价合并，同名键 body 优先；body 可整体省略）")
public class CompanysOperatorCartUpdateBodyDoc {

	@Schema(
			description =
					"购物车行 ID（弱类型 long，缺省 0）。与 JWT company_id/operator_id + 入参 distributor_id/item_id"
							+ " 五元组定位行；0/无匹配行报「更新购物车的数据有误」",
			example = "10")
	public Long cart_id;

	@Schema(
			description =
					"货品 ID（键必填）。Number 取 longValue（小数截断）或数字字符串 trim 后解析，非数值归 0；"
							+ "键缺失报「购物车商品有误」；0/不存在报「商品不存在」；不属于该店铺报「无效商品」",
			example = "1001",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Long item_id;

	@Schema(
			description =
					"数量（弱类型 long，缺省 0；覆盖原数量，不累加）。≤0 报「更新购物车的数据有误」；"
							+ "大于可售库存报「库存不足」",
			example = "3")
	public Long num;

	@Schema(
			description =
					"店铺 ID（弱类型 long，缺省 0=平台池/总部；无键存在校验）。参与行定位与 SKU 解析；"
							+ "非 JSON 通道缺键时可由 @Activated 店铺上下文回填（distributor 账号已选店铺）；"
							+ "staff 越权店铺报「您没有权限管理此店铺」（HTTP 200 + status_code=500 + code=400002）",
			example = "0")
	public Long distributor_id;

	@Schema(
			description =
					"是否勾选（可选，缺省 true）。Boolean 原样；字符串 \"0\"/\"false\"（忽略大小写）→ false；"
							+ "null/空串/其他值 → true",
			example = "true")
	public Boolean is_checked;
}