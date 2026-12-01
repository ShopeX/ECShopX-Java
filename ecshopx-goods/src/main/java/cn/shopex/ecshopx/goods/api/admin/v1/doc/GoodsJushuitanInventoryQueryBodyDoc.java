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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；聚水潭库存查询请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code JushuitanController.queryInventory}：AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver
 * （application/json 时 query + body 合并，body 覆盖；非 JSON 有 body 取 body、无 body 取 query；Activated 选店 distributor_id 注入，本端点不读取）；
 * item_id 无有效值（ValuePresence：null/空串/"0"/数值 0/false/空集合 → 无效）时回落 query item_id（trim）。
 * {@code JushuitanQueryInventoryOrchestratorService.run}：item_id 有效 → parsePositiveLong（数字/数字串；非数字 → NumberFormatException → 真实 500）
 * 过滤单 SKU；缺省 → 全公司 item_type=normal + audit_status=approved 商品；按 100/页 item_id 倒序逐页派发聚水潭库存查询异步任务。
 */
@Schema(
		name = "GoodsJushuitanInventoryQueryBody",
		description = "聚水潭库存查询请求体（item_id 可选；缺省查全公司已审核普通商品；JSON 时同名 query 键被 body 覆盖）")
public class GoodsJushuitanInventoryQueryBodyDoc {

	@Schema(
			description =
					"商品 SKU ID（可选；数字/数字串；有效值判定 ValuePresence：null/空串/\"0\"/数值 0/false/空集合 → 无效并回落 query item_id；"
							+ "有效 → 仅查该 SKU（本公司 normal+approved 过滤）；非数字 → 真实 500；缺省 → 全公司 normal+approved 商品逐页派发）",
			example = "101")
	public Object item_id;
}