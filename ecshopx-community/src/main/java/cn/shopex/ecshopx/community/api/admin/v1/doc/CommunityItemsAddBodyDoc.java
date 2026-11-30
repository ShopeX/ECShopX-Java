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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加社区商品请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CommunityItemsController.createItems} → {@code CommunityItemsCreateService.batchInsert}
 * （逐 goods 校验 SKU 审核/上架 → 事务内幂等插入 community_items）。
 */
@Schema(
		name = "CommunityItemsAddBody",
		description =
				"添加商品请求体（2 个被读取键；goods_id 必填；JSON 时同名 query 与 body 等价、body 优先）")
public class CommunityItemsAddBodyDoc {

	@Schema(
			description =
					"产品 id（单值数字/数字字符串、数组或**逗号分隔字符串**；仅保留 >0 整数，非法元素静默剔除；"
							+ "结果为空报 The given data was invalid. + errors.goods_id=[validation.required]"
							+ "（HTTP 200+422）；逐个校验：无 SKU 报「ID为{id}的商品不存在」、任一 SKU 未审核通过报"
							+ "「商品{名称}还未审核通过」、无 onsale SKU 报「商品{名称}还未上架」；已存在幂等跳过）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[2001,2002]")
	public Object goods_id;

	@Schema(
			description =
					"店铺 id（仅 distributor JWT 生效：query → Activated 属性 → JWT distributor_id 依次兜底，"
							+ "宽松解析缺省 0；非 distributor 恒 0 平台商品池；决定 SKU 校验与插入归属）",
			example = "12")
	public Object distributor_id;
}