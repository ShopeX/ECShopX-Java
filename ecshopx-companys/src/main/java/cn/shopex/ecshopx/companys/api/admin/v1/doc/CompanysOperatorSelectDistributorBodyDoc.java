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
 * 仅 OpenAPI 文档；店铺端选择店铺请求体（1 键），对应
 * {@code OperatorsController.shopLoginSelectShopId} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后读取的 set_distributor_id（原始 Object 透传）。query 与 JSON body 双通道，同名键 body 覆盖 query；
 * {@code @FlexibleBody} 缺省 required=true：空体报「请求体不能为空」。
 * persistSelection 无校验：null→"0"，其他→String.valueOf 原样写入 Redis。
 */
@Schema(
		name = "CompanysOperatorSelectDistributorBody",
		description = "店铺端选择店铺请求体（1 键；query 与 body 双通道等价合并，同名键 body 优先）")
public class CompanysOperatorSelectDistributorBodyDoc {

	@Schema(
			description =
					"选中店铺 ID（原始透传，无校验）：null→\"0\"，其他→String.valueOf 写入 Redis "
							+ "select_distributor{operatorId}-{companyId}（无 TTL）；读取侧仅正整数生效",
			example = "129")
	public Object set_distributor_id;
}